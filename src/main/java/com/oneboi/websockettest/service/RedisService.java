package com.oneboi.websockettest.service;

import com.oneboi.websockettest.factory.RedissonClientFactory;
import lombok.Getter;
import org.redisson.api.*;
import org.redisson.api.options.KeysScanOptions;
import org.redisson.client.codec.Codec;
import org.redisson.client.codec.StringCodec;
import org.redisson.client.protocol.ScoredEntry;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 通用 Redis 操作类，基于 Redisson 实现
 */
public class RedisService {

    protected final RedissonClient redissonClient;

    @Getter
    private static final RedisService instance = new RedisService();

    // 单例模式：确保每次获取到的是同一个实例
    protected RedisService() {
        this.redissonClient = RedissonClientFactory.getRedissonClient();
    }

    /**
     * 设置字符串键值
     *
     * @param key     键
     * @param value   值
     * @param timeout 超时时间（秒），如果为 null 或小于等于 0，则不过期
     */
    public <T> void set(String key, T value, Long timeout) {
        RBucket<T> bucket = redissonClient.getBucket(key);
        if (timeout != null && timeout > 0) {
            bucket.set(value, timeout, TimeUnit.SECONDS);
        } else {
            bucket.set(value);
        }
    }

    public <T> void set(String key, T value, Long timeout, TimeUnit timeUnit) {
        RBucket<T> bucket = redissonClient.getBucket(key);
        if (timeout != null && timeout > 0) {
            bucket.set(value, timeout, timeUnit);
        } else {
            bucket.set(value);
        }
    }

    /**
     * 获取字符串键值
     *
     * @param key 键
     * @return 值
     */
    public <T> T get(String key) {
        RBucket<T> bucket = redissonClient.getBucket(key);
        return bucket.get();
    }


    /**
     * 安全获取字符串值（使用StringCodec避免JSON反序列化问题）
     *
     * @param key 键
     * @return 字符串值，如果不存在或解析失败则返回null
     */
    public String getAsString(String key) {
        try {
            RBucket<String> bucket = redissonClient.getBucket(key, StringCodec.INSTANCE);
            return bucket.get();
        } catch (Exception e) {
            // 如果使用StringCodec失败，尝试使用默认编解码器
            try {
                RBucket<Object> bucket = redissonClient.getBucket(key);
                Object value = bucket.get();
                return value != null ? value.toString() : null;
            } catch (Exception ex) {
                // 记录错误但不抛出异常，返回null表示获取失败
                return null;
            }
        }
    }

    /**
     * 删除键
     *
     * @param key 键
     * @return 是否删除成功
     */
    public boolean delete(String key) {
        RBucket<Object> bucket = redissonClient.getBucket(key);
        return bucket.delete();
    }

    /**
     * 根据模式删除键
     *
     * @param pattern 键的模式（支持通配符）
     * @return 删除的键数量
     */
    public long deleteByPattern(String pattern) {
        // 获取匹配模式的所有键
        Set<String> keysToDelete = this.keys(pattern);

        long deletedCount = 0;
        for (String key : keysToDelete) {
            if (this.delete(key)) {
                // 如果删除成功，计数器加一
                deletedCount++;
            }
        }

        return deletedCount;
    }

    /**
     * 检查键是否存在
     *
     * @param key 键
     * @return 是否存在
     */
    public boolean exists(String key) {
        RBucket<Object> bucket = redissonClient.getBucket(key);
        return bucket.isExists();
    }

    /**
     * 检查Hash是否存在
     *
     * @param mapName 键
     * @return 是否存在
     */
    public boolean existsMap(String mapName) {
        RMap<Object, Object> map = redissonClient.getMap(mapName);
        return map.isExists();
    }

    /**
     * 检查Set是否存在
     *
     * @param setName 键
     * @return 是否存在
     */
    public boolean existsSet(String setName) {
        RSet<Object> set = redissonClient.getSet(setName);
        return set.isExists();
    }

    /**
     * 通用键存在检查 - 检查键是否存在，无论其类型
     *
     * @param key 键
     * @return 是否存在
     */
    public boolean keyExists(String key) {
        RKeys keys = redissonClient.getKeys();
        return keys.countExists(key) > 0;
    }

    /**
     * 设置哈希表值
     *
     * @param mapName 哈希表名称
     * @param key     哈希键
     * @param value   值
     */
    public <K, V> void putHash(String mapName, K key, V value) {
        RMap<K, V> map = redissonClient.getMap(mapName);
        map.put(key, value);
    }

    /**
     * 获取哈希表值
     *
     * @param mapName 哈希表名称
     * @param key     哈希键
     * @return 值
     */
    public <K, V> V getHash(String mapName, K key) {
        RMap<K, V> map = redissonClient.getMap(mapName);
        return map.get(key);
    }

    /**
     * 获取哈希表值
     *
     * @param mapName 哈希表名称
     * @return 值
     */
    public <K, V> Map<K, V> getHashAll(String mapName) {
        RMap<K, V> map = redissonClient.getMap(mapName);
        return map.readAllMap();
    }

    /**
     * 删除哈希表键
     *
     * @param mapName 哈希表名称
     * @param key     哈希键
     * @return 是否删除成功
     */
    public <K> boolean deleteHash(String mapName, K key) {
        RMap<K, ?> map = redissonClient.getMap(mapName);
        return map.remove(key) != null;
    }

    /**
     * 批量设置哈希表字段并设置过期时间
     *
     * @param mapName 哈希表名称
     * @param values  字段值映射
     * @param timeout 超时时间（秒），如果为 null 或小于等于 0，则不过期
     */
    public <K, V> void hashPut(String mapName, Map<K, V> values, Long timeout) {
        RMap<K, V> map = redissonClient.getMap(mapName);
        map.putAll(values);
        if (timeout != null && timeout > 0) {
            // 使用新的过期时间设置方法
            map.expireAsync(Duration.ofSeconds(timeout));
        }
    }

    /**
     * 获取哈希表的所有字段和值
     *
     * @param mapName 哈希表名称
     * @return 所有字段和值的映射
     */
    public Map<String, String> hashGetAll(String mapName) {
        RMap<String, String> map = redissonClient.getMap(mapName);
        return map.readAllMap();
    }

    /**
     * 向集合中添加元素并设置过期时间
     *
     * @param setName 集合名称
     * @param value   要添加的值
     * @param timeout 超时时间（秒），如果为 null 或小于等于 0，则不过期
     * @return 是否添加成功
     */
    public <T> boolean setAdd(String setName, T value, Long timeout) {
        RSet<T> set = redissonClient.getSet(setName);
        boolean result = set.add(value);
        if (result && timeout != null && timeout > 0) {
            // 使用新的过期时间设置方法
            set.expireAsync(Duration.ofSeconds(timeout));
        }
        return result;
    }

    /**
     * 从集合中移除元素
     *
     * @param setName 集合名称
     * @param value   要移除的值
     * @return 是否移除成功
     */
    public <T> boolean setRemove(String setName, T value) {
        RSet<T> set = redissonClient.getSet(setName);
        return set.remove(value);
    }

    /**
     * 获取集合中的所有成员
     *
     * @param setName 集合名称
     * @return 集合中所有成员的Set
     */
    public <T> Set<T> setMembers(String setName) {
        RSet<T> set = redissonClient.getSet(setName);
        return new HashSet<>(set.readAll());
    }

    /**
     * 按模式扫描键
     *
     * @param pattern 键名模式，支持通配符 * 和 ?
     * @return 匹配的键名集合
     */
    public Set<String> keys(String pattern) {
        RKeys keys = redissonClient.getKeys();
        Set<String> result = new HashSet<>();
        KeysScanOptions options = KeysScanOptions.defaults().pattern(pattern);
        Iterable<String> keysByPattern = keys.getKeys(options);
        for (String key : keysByPattern) {
            result.add(key);
        }
        return result;
    }

    /**
     * 设置锁
     *
     * @param lockName 锁名称
     * @param timeout  超时时间（秒），超过后自动释放锁
     * @return 是否加锁成功
     */
    public boolean tryLock(String lockName, long timeout) {
        RLock lock = redissonClient.getLock(lockName);
        try {
            return lock.tryLock(timeout, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 释放锁
     *
     * @param lockName 锁名称
     */
    public void unlock(String lockName) {
        RLock lock = redissonClient.getLock(lockName);
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }

    // ==================== ZSet (有序集合) 操作 ====================

    /**
     * 向有序集合添加元素
     *
     * @param key   有序集合的键
     * @param value 要添加的值
     * @param score 分数（排序依据）
     * @return 是否添加成功（如果元素已存在，则更新分数并返回false）
     */
    public <T> boolean zsetAdd(String key, T value, double score) {
        RScoredSortedSet<T> zset = redissonClient.getScoredSortedSet(key);
        return zset.add(score, value);
    }

    /**
     * 原子性地从有序集合中弹出最小分数的元素（优先级最高）
     * 这是实现无重复消费的关键方法
     *
     * @param key 有序集合的键
     * @return 弹出的元素，如果集合为空则返回null
     */
    public <T> T zsetPopMin(String key) {
        RScoredSortedSet<T> zset = redissonClient.getScoredSortedSet(key);
        return zset.pollFirst();
    }

    /**
     * 原子性地从有序集合中弹出最大分数的元素
     *
     * @param key 有序集合的键
     * @return 弹出的元素，如果集合为空则返回null
     */
    public <T> T zsetPopMax(String key) {
        RScoredSortedSet<T> zset = redissonClient.getScoredSortedSet(key);
        return zset.pollLast();
    }

    /**
     * 原子性地从有序集合中弹出指定数量的最小分数元素
     *
     * @param key   有序集合的键
     * @param count 要弹出的元素数量
     * @return 弹出的元素集合（按分数升序）
     */
    public <T> Set<T> zsetPopMin(String key, int count) {
        RScoredSortedSet<T> zset = redissonClient.getScoredSortedSet(key);
        Set<T> result = new HashSet<>();
        for (int i = 0; i < count; i++) {
            T element = zset.pollFirst();
            if (element == null) break;
            result.add(element);
        }
        return result;
    }

    /**
     * 获取有序集合中指定范围的元素（不移除）
     *
     * @param key   有序集合的键
     * @param start 起始索引
     * @param end   结束索引
     * @return 指定范围的元素集合
     */
    public <T> Set<T> zsetRange(String key, int start, int end) {
        RScoredSortedSet<T> zset = redissonClient.getScoredSortedSet(key);
        return new HashSet<>(zset.valueRange(start, end));
    }

    /**
     * 获取有序集合中指定范围的元素及其分数（不移除）
     *
     * @param key   有序集合的键
     * @param start 起始索引
     * @param end   结束索引
     * @return 包含元素和分数的映射
     */
    public <T> Map<T, Double> zsetRangeWithScores(String key, int start, int end) {
        RScoredSortedSet<T> zset = redissonClient.getScoredSortedSet(key);
        return zset.entryRange(start, end).stream()
                .collect(java.util.stream.Collectors.toMap(
                        ScoredEntry::getValue,
                        ScoredEntry::getScore
                ));
    }

    /**
     * 从有序集合中移除指定元素
     *
     * @param key   有序集合的键
     * @param value 要移除的元素
     * @return 是否移除成功
     */
    public <T> boolean zsetRemove(String key, T value) {
        RScoredSortedSet<T> zset = redissonClient.getScoredSortedSet(key);
        return zset.remove(value);
    }

    /**
     * 获取有序集合的大小
     *
     * @param key 有序集合的键
     * @return 集合大小
     */
    public int zsetSize(String key) {
        RScoredSortedSet<Object> zset = redissonClient.getScoredSortedSet(key);
        return zset.size();
    }

    /**
     * 检查有序集合中是否存在指定元素
     *
     * @param key   有序集合的键
     * @param value 要检查的元素
     * @return 是否存在
     */
    public <T> boolean zsetContains(String key, T value) {
        RScoredSortedSet<T> zset = redissonClient.getScoredSortedSet(key);
        return zset.contains(value);
    }

    /**
     * 获取指定元素在有序集合中的分数
     *
     * @param key   有序集合的键
     * @param value 要查询的元素
     * @return 元素的分数，如果元素不存在则返回null
     */
    public <T> Double zsetScore(String key, T value) {
        RScoredSortedSet<T> zset = redissonClient.getScoredSortedSet(key);
        return zset.getScore(value);
    }

    // ==================== 分布式锁增强方法 ====================

    /**
     * 尝试获取锁并执行操作（模板方法）
     *
     * @param lockName 锁名称
     * @param timeout  锁超时时间（秒）
     * @param action   要执行的操作
     * @return 操作结果，如果获取锁失败返回null
     */
    public <T> T executeWithLock(String lockName, long timeout, Supplier<T> action) {
        RLock lock = redissonClient.getLock(lockName);
        try {
            if (lock.tryLock(timeout, TimeUnit.SECONDS)) {
                return action.get();
            }
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    // ==================== 分布式限流操作 ====================

    /**
     * 初始化限流器（只在第一次设置成功，已存在配置则不覆盖）。
     *
     * @param limiterKey   限流器唯一键
     * @param rateType     限流类型（OVERALL 全局；PER_CLIENT 单客户端）
     * @param rate         周期内允许的请求数
     * @param rateInterval 周期长度
     * @return true 表示初始化成功；false 表示限流规则已存在
     */
    public boolean initRateLimiter(String limiterKey,
                                   RateType rateType,
                                   long rate,
                                   Duration rateInterval) {
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(limiterKey);
        return rateLimiter.trySetRate(rateType, rate, rateInterval);
    }

    /**
     * 便捷初始化：按秒限流，使用 OVERALL（全局）模式。
     *
     * @param limiterKey       限流器唯一键
     * @param permitsPerSecond 每秒允许的请求数
     * @return true 表示初始化成功；false 表示限流规则已存在
     */
    public boolean initRateLimiter(String limiterKey, long permitsPerSecond) {
        return initRateLimiter(limiterKey, RateType.OVERALL, permitsPerSecond, Duration.ofSeconds(1));
    }

    /**
     * 强制更新限流规则（会覆盖现有规则）。
     *
     * @param limiterKey   限流器唯一键
     * @param rateType     限流类型
     * @param rate         周期内允许的请求数
     * @param rateInterval 周期长度
     */
    public void updateRateLimiter(String limiterKey,
                                  RateType rateType,
                                  long rate,
                                  Duration rateInterval) {
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(limiterKey);
        rateLimiter.setRate(rateType, rate, rateInterval);
    }

    /**
     * 尝试获取一个许可（非阻塞）。
     *
     * @param limiterKey 限流器唯一键
     * @return true 获取成功，false 表示被限流
     */
    public boolean tryAcquireRateLimit(String limiterKey) {
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(limiterKey);
        return rateLimiter.tryAcquire();
    }

    /**
     * 尝试获取多个许可（非阻塞）。
     *
     * @param limiterKey 限流器唯一键
     * @param permits    许可数量
     * @return true 获取成功，false 表示被限流
     */
    public boolean tryAcquireRateLimit(String limiterKey, long permits) {
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(limiterKey);
        return rateLimiter.tryAcquire(permits);
    }

    /**
     * 尝试在超时时间内获取许可。
     *
     * @param limiterKey 限流器唯一键
     * @param permits    许可数量
     * @param timeout    等待时长
     * @param unit       时间单位
     * @return true 获取成功；false 超时
     */
    public boolean tryAcquireRateLimit(String limiterKey, long permits, long timeout, TimeUnit unit) {
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(limiterKey);
        return rateLimiter.tryAcquire(permits, Duration.ofMillis(unit.toMillis(timeout)));
    }

    /**
     * 查询当前可用许可数。
     *
     * @param limiterKey 限流器唯一键
     * @return 当前可用许可数
     */
    public long availableRateLimitPermits(String limiterKey) {
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(limiterKey);
        return rateLimiter.availablePermits();
    }

    /**
     * 删除限流器。
     *
     * @param limiterKey 限流器唯一键
     * @return true 删除成功
     */
    public boolean deleteRateLimiter(String limiterKey) {
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(limiterKey);
        return rateLimiter.delete();
    }

    /**
     * 执行Lua脚本（用于复杂的原子性操作）
     *
     * @param script     Lua脚本内容
     * @param returnType 返回值类型
     * @param keys       脚本中使用的Redis键
     * @param values     脚本中使用的参数值
     * @return 脚本执行结果
     */
    public <T> T evalScript(String script, RScript.ReturnType returnType, List<Object> keys, Object... values) {
        RScript rScript = redissonClient.getScript();
        return rScript.eval(RScript.Mode.READ_WRITE, script, returnType, keys, values);
    }

    /**
     * 执行Lua脚本（用于复杂的原子性操作，支持自定义编解码器）
     *
     * @param script     Lua脚本内容
     * @param returnType 返回值类型
     * @param codec      编解码器
     * @param keys       脚本中使用的Redis键
     * @param values     脚本中使用的参数值
     * @return 脚本执行结果
     */
    public <T> T evalScript(String script, RScript.ReturnType returnType, Codec codec, List<Object> keys, Object... values) {
        RScript rScript = redissonClient.getScript(codec);
        return rScript.eval(RScript.Mode.READ_WRITE, script, returnType, keys, values);
    }
}
