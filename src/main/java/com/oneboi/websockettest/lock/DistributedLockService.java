package com.oneboi.websockettest.lock;

import com.oneboi.websockettest.factory.LoggerFactory;
import com.oneboi.websockettest.factory.RedissonClientFactory;
import org.redisson.api.RBucket;
import org.redisson.api.RKeys;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 使用 Redisson 实现的分布式锁服务。
 * 本类实现了 ILockService 接口，提供分布式锁的获取、释放和管理功能。
 * 通过 Redisson 客户端来管理分布式锁，并使用 ThreadLocal 维护每个线程所持有的锁集合，以确保线程安全。
 */
public class DistributedLockService implements ILockService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DistributedLockService.class);

    // Redisson 客户端，用于操作分布式锁
    private final RedissonClient redissonClient;

    // Redis 锁的前缀
    private static final String LOCK_PREFIX = "bos:lock:";
    /**
     * 维护每个线程所持有的锁集合，使用 ThreadLocal 进行线程隔离。
     * 使用 InheritableThreadLocal 确保子线程可以继承父线程持有的锁集合。
     */
    private final InheritableThreadLocal<Set<String>> threadLocks = new InheritableThreadLocal<>() {
        @Override
        protected Set<String> initialValue() {
            return new HashSet<>();
        }
    };

    /**
     * 初始化 Redisson 客户端。
     * 通过调用 RedissonClientFactory 获取 Redisson 客户端实例。
     */
    public DistributedLockService() {
        this.redissonClient = RedissonClientFactory.getRedissonClient();
    }

    /**
     * 尝试获取指定 key 的锁。
     * 在指定的等待时间内尝试获取锁，并设置锁的有效期。如果获取成功，将锁的 key 加入当前线程的锁集合。
     *
     * @param key       锁的唯一标识。
     * @param waitTime  获取锁的最长等待时间。
     * @param leaseTime 锁的有效期（在该时间后自动释放）。
     * @param unit      时间单位，例如 TimeUnit.SECONDS。
     * @return 如果获取锁成功，返回 true；否则返回 false。
     */
    @Override
    public boolean acquireLock(String key, long waitTime, long leaseTime, TimeUnit unit) {
        RLock lock = redissonClient.getLock(LOCK_PREFIX + key);
        try {
            boolean acquired;
            acquired = lock.tryLock(waitTime, leaseTime, unit);
            if (acquired) { // 获取锁成功，则将锁的 key 添加到当前线程的锁集合中
                threadLocks.get().add(key);
                LOGGER.debug(Thread.currentThread().getName() + " 获取锁: " + key);
            }
            return acquired;
        } catch (InterruptedException e) {
            // 如果线程被中断，则重新设置中断状态并返回 false
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 释放指定 key 的锁。
     * 如果当前线程持有该锁，则释放它，并将其从线程的锁集合中移除。
     *
     * @param key 锁的唯一标识。
     */
    @Override
    public void purgeLock(String key) {
        key = key.trim().indexOf(LOCK_PREFIX) == 0  ? key.replace(LOCK_PREFIX, "") :   key;
        RLock lock = redissonClient.getLock(LOCK_PREFIX + key);
        if (lock.isLocked()) {
            lock.forceUnlock();
        }
        threadLocks.get().remove(key);
        LOGGER.debug(Thread.currentThread().getName() + " 释放锁: " + key);
    }

    /**
     * 释放当前线程及其子线程持有的所有锁。
     * 遍历线程的锁集合，逐一释放当前线程持有的所有锁。
     */
    @Override
    public void releaseCurrentThreadAllLocks() {
        Set<String> locksHeldByThread = threadLocks.get();
        for (String key : locksHeldByThread) {
            RLock lock = redissonClient.getLock(LOCK_PREFIX + key);
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                LOGGER.debug(Thread.currentThread().getName() + " 释放锁: " + key);
            }
        }
        // 清空线程的锁集合
        locksHeldByThread.clear();
    }

    /**
     * 释放当前线程对指定 key 的锁。
     * 如果当前线程持有该锁，则释放它；否则打印相应提示信息。
     *
     * @param key 锁的唯一标识。
     */
    @Override
    public void releaseCurrentThreadLock(String key) {
        RLock lock = redissonClient.getLock(LOCK_PREFIX + key);
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
            threadLocks.get().remove(key);
            LOGGER.debug(Thread.currentThread().getName() + " 释放当前线程锁: " + key);
        } else {
            LOGGER.debug(Thread.currentThread().getName() + " 没有持有锁: " + key + "，无法释放");
        }
    }

    /**
     * 获取当前所有锁及其对应的过期时间。
     * 由于 Redisson 不直接支持获取所有锁及其过期时间，此方法抛出不支持操作的异常。
     *
     * @return 包含所有锁及其过期时间的 Map。
     * @throws UnsupportedOperationException Redisson 不支持此功能。
     */
    @Override
    public Map<String, Long> getAllLocks() {
        Map<String, Long> lockMap = new HashMap<>();

        // 使用 RKeys 的 getKeysByPattern 方法获取符合模式的锁键
        RKeys keys = redissonClient.getKeys();
        Iterable<String> keysIterator = keys.getKeysByPattern(LOCK_PREFIX + "*");

        for (String lockKey : keysIterator) {
            RBucket<Object> bucket = redissonClient.getBucket(lockKey);
            // 使用 Redis TTL 命令获取键的剩余过期时间
            long ttl = redissonClient.getKeys().remainTimeToLive(lockKey);
            lockMap.put(lockKey, ttl);
        }
        return lockMap;
    }
}
