package com.oneboi.websockettest.lock;

import com.oneboi.websockettest.factory.LoggerFactory;
import org.slf4j.Logger;

import java.util.Date;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * LockService 是一个基于自定义锁的管理服务。
 * 该类提供了锁的尝试获取、释放和批量释放的功能，
 * 并维护每个线程持有的锁集合，防止锁的遗漏释放。
 */
public class LockService implements ILockService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LockService.class);

    /**
     * 存储每个锁对应的过期时间戳，使用线程安全的 ConcurrentHashMap。
     */
    private final ConcurrentHashMap<String, Long> lockMap = new ConcurrentHashMap<>();

    /**
     * 维护每个线程所持有的锁集合，使用 ThreadLocal 进行线程隔离。
     */
    private final InheritableThreadLocal<Set<String>> threadLocks = new InheritableThreadLocal<>() {
        @Override
        protected Set<String> initialValue() {
            return new HashSet<>();
        }
    };

    /**
     * 定时调度线程池，用于自动释放过期的锁。
     */
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    /**
     * 获取指定 key 的锁，等待指定的最长时间，并设置锁的有效期。
     *
     * @param key 锁的唯一标识。
     * @param waitTime 获取锁的最长等待时间。
     * @param leaseTime 锁的有效期。
     * @param unit 时间单位。
     */
    @Override
    public boolean acquireLock(String key, long waitTime, long leaseTime, TimeUnit unit) {
        long expiryTime = System.currentTimeMillis() + unit.toMillis(leaseTime);
        long endTime = System.currentTimeMillis() + unit.toMillis(waitTime);
        LOGGER.debug(Thread.currentThread().getName() + " 尝试获取锁: " + key);
        // 打印锁的时间转换成日期格式
        LOGGER.debug("等待获取锁的过期时间：" + new Date(expiryTime));
        LOGGER.debug("等待获取锁的等待时间：" + new Date(endTime));

        while (System.currentTimeMillis() < endTime) {
            // putIfAbsent 方法的作用是将指定的键值对放入 lockMap 中，前提是该键在映射中尚不存在。
            // 如果键已经存在，则不会进行任何操作，并且方法会返回与该键关联的现有值；如果键不存在，则插入新的键值对并返回 null
            if (lockMap.putIfAbsent(key, expiryTime) == null) {
                threadLocks.get().add(key);
                LOGGER.debug(Thread.currentThread().getName() + " 获取锁: " + key);
                scheduleLockExpiry(key, leaseTime, unit);
                return true;
            }
            // 短暂休眠，避免高频尝试
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        LOGGER.debug(Thread.currentThread().getName() + " 等待获取锁超时: " + key);
        return false;
    }

    /**
     * 调度锁的自动释放任务。
     *
     * @param key 锁的唯一标识。
     * @param leaseTime 锁的有效期。
     * @param unit 时间单位。
     */
    private void scheduleLockExpiry(String key, long leaseTime, TimeUnit unit) {
        scheduler.schedule(() -> {
            if (lockMap.remove(key) != null) {
                threadLocks.get().remove(key);
                LOGGER.debug("自动释放锁: " + key);
            }
        }, leaseTime, unit);
    }

    /**
     * 释放指定 key 的锁。
     *
     * @param key 锁的唯一标识。
     */
    @Override
    public void purgeLock(String key) {
        if (lockMap.remove(key) != null) {
            threadLocks.get().remove(key);
            LOGGER.debug(Thread.currentThread().getName() + " 释放锁: " + key);
        }
    }

    /**
     * 释放当前线程及子线程持有的所有锁。
     * 适用于批量释放锁的场景，确保线程在退出前释放所有持有的锁。
     */
    @Override
    public void releaseCurrentThreadAllLocks() {
        Set<String> locksHeldByThread = threadLocks.get();
        for (String key : locksHeldByThread) {
            if (lockMap.remove(key) != null) {
                LOGGER.debug(Thread.currentThread().getName() + " 释放锁: " + key);
            }
        }
        locksHeldByThread.clear();
    }

    /**
     * 释放当前线程及子线程对指定 key 的锁。
     *
     * @param key 锁的唯一标识。
     */
    @Override
    public void releaseCurrentThreadLock(String key) {
        if (lockMap.remove(key) != null) {
            threadLocks.get().remove(key);
            LOGGER.debug(Thread.currentThread().getName() + " 释放当前线程锁: " + key);
        } else {
            LOGGER.debug(Thread.currentThread().getName() + " 没有持有锁: " + key + "，无法释放");
        }
    }

    /**
     * 获取当前所有锁及其对应的过期时间。
     *
     * @return 包含所有锁及其过期时间的 Map。
     */
    @Override
    public Map<String, Long> getAllLocks() {
        return new ConcurrentHashMap<>(lockMap);
    }
}
