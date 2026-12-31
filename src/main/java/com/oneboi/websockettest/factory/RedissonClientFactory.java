package com.oneboi.websockettest.factory;

import com.oneboi.websockettest.utils.IsUtil;
import com.oneboi.websockettest.utils.PropertyUtil;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.ClusterServersConfig;
import org.redisson.config.Config;
import org.redisson.config.SentinelServersConfig;
import org.slf4j.Logger;

import java.util.Arrays;
import java.util.List;

public class RedissonClientFactory {
    private static final Logger LOGGER = LoggerFactory.getLogger(RedissonClientFactory.class);
    // 单例 RedissonClient 实例，使用 volatile 保证线程可见性和安全性
    static volatile RedissonClient redissonClient;

    private static final String ADDRESS_PREFIX = "redis://";

    /**
     * 私有构造函数，防止外部实例化
     */
    private RedissonClientFactory() {
    }

    /**
     * 获取单例 RedissonClient 实例
     * <p>
     * 如果实例不存在，则创建一个新的 RedissonClient 实例。使用系统属性进行动态配置。
     * </p>
     *
     * @return RedissonClient 单例实例
     */
    public static RedissonClient getRedissonClient() {
        LOGGER.info("RedissonClient 开始初始化");

        if (redissonClient == null) {
            synchronized (RedissonClientFactory.class) {
                if (redissonClient == null) {
                    int nodeSize = getNodes().size();
                    try {
                        if (nodeSize <= 1) {
                            redissonClient = redissonSingle();
                        } else if (IsUtil.isNotEmpty(getMaster())) {
                            redissonClient = redissonSentinel();
                        } else {
                            redissonClient = redissonCluster();
                        }
                    } catch (Exception e) {
                        LOGGER.error("RedissonClient 初始化失败", e);
                    }
                }
            }
        }
        return redissonClient;
    }

    /**
     * 关闭 RedissonClient 实例
     * <p>
     * 释放 Redisson 客户端资源，并将实例置为 null。
     * </p>
     */
    public static void shutdown() {
        if (redissonClient != null) {
            redissonClient.shutdown();
            redissonClient = null;
            LOGGER.info("RedissonClient 实例已关闭");
        }
    }


    static String getAddress() {
        return PropertyUtil.getRequiredProperty("redis.address");
    }

    static String getPassword() {
        return PropertyUtil.getProperty("redis.password", null);
    }

    static int getDatabase() {
        return PropertyUtil.getInteger("redis.database", 0);
    }

    static String getMaster() {
        return PropertyUtil.getProperty("redis.master", null);
    }

    static List<String> getNodes() {
        return Arrays.stream(getAddress().split(",")).toList();
    }

    static int getTimeout() {
        return PropertyUtil.getInteger("redis.timeout", 2000);
    }

    static int getConnectTimeout() {
        return PropertyUtil.getInteger("redis.connectTimeout", 2000);
    }

    static int getConnectionPoolSize() {
        return PropertyUtil.getInteger("redis.connectionPoolSize", 32);
    }

    static int getConnectionMinimumIdleSize() {
        return PropertyUtil.getInteger("redis.connectionMinimumIdleSize", 5);
    }

    static int getRetryAttempts() {
        return PropertyUtil.getInteger("redis.retryAttempts", 5);
    }

    static int getRetryInterval() {
        return PropertyUtil.getInteger("redis.retryInterval", 1500);
    }

    static int getPingConnectionInterval() {
        return PropertyUtil.getInteger("redis.pingConnectionInterval", 60000);
    }

    /**
     * 单机模式
     */
    private static RedissonClient redissonSingle() {
        // 从系统属性获取 Redis 地址（必需配置）
        String redisAddress = getAddress();
        // 从系统属性获取 Redis 密码（可选配置）
        String redisPassword = getPassword();
        int database = getDatabase();

        // 从系统属性获取其他配置，如果没有提供则使用默认值
        // 连接池最小空闲连接数
        int connectionMinimumIdleSize = getConnectionMinimumIdleSize();
        // 连接池最大连接数
        int connectionPoolSize = getConnectionPoolSize();
        // 连接超时时间（毫秒）
        int connectTimeout = getConnectTimeout();
        // 命令等待超时时间（毫秒）
        int timeout = getTimeout();
        // 命令失败重试次数
        int retryAttempts = getRetryAttempts();
        // 命令重试间隔时间（毫秒）
        int retryInterval = getRetryInterval();

        // 配置 Redisson 客户端
        Config config = new Config();
        config.setCodec(new CustomJacksonCodec());
        LOGGER.info("RedissonClientFactory: {}", RedissonClientFactory.class.getClassLoader());
        config.useSingleServer()
                .setDatabase(database)
                .setAddress(ADDRESS_PREFIX + redisAddress)                          // Redis 服务器地址
                .setConnectionMinimumIdleSize(connectionMinimumIdleSize)  // 连接池最小空闲连接数
                .setConnectionPoolSize(connectionPoolSize)                // 连接池最大连接数
                .setConnectTimeout(connectTimeout)                        // 连接超时时间（毫秒）
                .setTimeout(timeout)                                       // 命令等待超时时间（毫秒）
                .setRetryAttempts(retryAttempts)                          // 命令失败重试次数
                .setRetryInterval(retryInterval)                         // 命令重试间隔时间（毫秒）
                .setPingConnectionInterval(getPingConnectionInterval())   // ping 连接间隔时间（毫秒）
        ;

        if (redisPassword != null) config.useSingleServer().setPassword(redisPassword);
        LOGGER.info("RedissonClient 已读取配置：单机模式");
        // 创建 Redisson 客户端实例
        redissonClient = Redisson.create(config);
        LOGGER.info("RedissonClient 实例创建成功。");
        return redissonClient;
    }

    /**
     * 哨兵模式
     */
    private static RedissonClient redissonSentinel() {
        // mymaster
        String masterName = getMaster();
        // 127.0.0.1:26389,127.0.0.1:26379
        List<String> nodes = getNodes();
        String password = getPassword();
        // 声明一个配置类
        Config config = new Config();
        config.setCodec(new CustomJacksonCodec());
        SentinelServersConfig sentinelServersConfig = config.useSentinelServers();
        sentinelServersConfig.setDatabase(getDatabase());
        sentinelServersConfig.setTimeout(getTimeout());
        sentinelServersConfig.setConnectTimeout(getConnectTimeout());
        sentinelServersConfig.setMasterConnectionPoolSize(getConnectionPoolSize());
        sentinelServersConfig.setSlaveConnectionPoolSize(getConnectionPoolSize());
        sentinelServersConfig.setMasterConnectionMinimumIdleSize(getConnectionMinimumIdleSize());
        sentinelServersConfig.setSlaveConnectionMinimumIdleSize(getConnectionMinimumIdleSize());
        // 扫描间隔
        sentinelServersConfig.setScanInterval(2000);
        // 判断密码
        if (!IsUtil.isEmpty(password)) {
            sentinelServersConfig.setPassword(password);
        }
        sentinelServersConfig.setMasterName(masterName);
        String[] nodesArray = nodes.toArray(new String[0]);
        for (int i = 0; i < nodes.size(); i++) {
            nodesArray[i] = ADDRESS_PREFIX + nodes.get(i);
        }
        // 添加redis节点
        sentinelServersConfig.addSentinelAddress(nodesArray);
        LOGGER.info("RedissonClient 已读取配置：哨兵模式");
        redissonClient = Redisson.create(config);
        LOGGER.info("RedissonClient 实例创建成功。");
        return redissonClient;
    }

    /**
     * 集群模式
     */
    private static RedissonClient redissonCluster() {
        // 192.168.116.156:1901,192.168.116.156:1902
        List<String> nodes = getNodes();
        String password = getPassword();
        // 设置超时时间
        int timeout = getTimeout();
        // 声明一个配置类
        Config config = new Config();
        config.setCodec(new CustomJacksonCodec());
        ClusterServersConfig clusterServersConfig = config.useClusterServers();

        // 扫描间隔
        clusterServersConfig.setScanInterval(2000);
        // 判断密码
        if (!IsUtil.isEmpty(password)) {
            clusterServersConfig.setPassword(password);
        }
        // 添加redis节点
        for (String node : nodes) {
            clusterServersConfig.addNodeAddress(ADDRESS_PREFIX + node);
        }
        LOGGER.info("RedissonClient 已读取配置：集群模式");
        redissonClient = Redisson.create(config);
        LOGGER.info("RedissonClient 实例创建成功。");
        return redissonClient;
    }
}