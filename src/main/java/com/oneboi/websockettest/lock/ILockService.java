package com.oneboi.websockettest.lock;

import java.util.Map;
import java.util.concurrent.TimeUnit;

public interface ILockService {
    /**
     * 尝试获取指定 key 的锁，等待指定的最长时间，并设置锁的有效期。(同一线程可重入获取同一把锁)
     *
     * @param key 锁的唯一标识。
     * @param waitTime 获取锁的最长等待时间。
     * @param leaseTime 锁的有效期。
     * @param unit 时间单位。
     */
    boolean acquireLock(String key, long waitTime, long leaseTime, TimeUnit unit);
    /**
     * 在有效期后清除锁。
     * @param key 锁的唯一标识。
     */
    void purgeLock(String key);
    /**
     * 释放当前线程及子线程所有锁。
     */
    void releaseCurrentThreadAllLocks();
    /**
     * 释放当前线程及子线程指定锁。
     * @param key 锁的唯一标识。
     */
    void releaseCurrentThreadLock(String key);

    /**
     * 获取当前所有锁及其对应的过期时间。
     *
     * @return 包含所有锁及其过期时间的 Map。
     */
    public Map<String, Long> getAllLocks();
}
