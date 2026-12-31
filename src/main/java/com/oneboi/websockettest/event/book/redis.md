Redisson 的配置信息不在 Spring 的 RedissonAutoConfiguration 里，而是放在 web3 各环境的 application-*.properties 中，启动时转存为 JVM 系统属性，RedissonClientFactory 再从 System.getProperty 手动读取并创建客户端。
1. 配置写在哪些文件
   web3/src/main/resources/application-*.properties 下的自定义 redis.* 配置：
   redis.address=host:port            # 必需，多个节点用逗号分隔
   redis.password=...                 # 可选
   redis.database=0                   # 默认 0
   redis.master=...                   # 哨兵模式时必填
   redis.timeout=...                  # 默认 2000
   redis.connectTimeout=...           # 默认 2000
   redis.connectionPoolSize=...       # 默认 32
   redis.connectionMinimumIdleSize=... # 默认 5
   redis.retryAttempts=...            # 默认 5
   redis.retryInterval=...            # 默认 1500
   redis.pingConnectionInterval=...   # 默认 60000
   各 profile 均有：application-dev.properties:14-16、application-test.properties:15-17、application-uat.properties:15-17、application-prod.properties:13-15、application-home.properties、application-me.properties。注意这些是项目自定义 key，不是 Spring Boot 官方 spring.data.redis.*。
2. 配置如何进入系统属性
1. Spring Boot 按 spring.profiles.active 加载 application.properties 和对应 application-{profile}.properties 到 Environment。
2. web3/src/main/resources/META-INF/spring.factories 注册了：
   org.springframework.context.ApplicationContextInitializer=\
   com.resolution.web.initialize.ConfigPropertiesInitializer
3. Spring 启动早期调用 ConfigPropertiesInitializer.initialize()：
- 先遍历所有 MapPropertySource，把每个 key/value System.setProperty(key, value.toString())（ConfigPropertiesInitializer.java:49-60）。
- 再根据 spring.profiles.active 找到名称包含该 profile 的 PropertySource，把其中配置再次写入系统属性（第 28-45 行），覆盖通用配置。
4. PropertyUtil 读的就是 System.getProperty(...)（bos-utils/.../PropertyUtil.java）。它初始化时还把 System.getProperties() 替换成代理对象以支持属性变更监听，但读写仍走系统属性。
   所以顺序是：properties 文件 → Spring Environment → ConfigPropertiesInitializer 写入 System properties → PropertyUtil 读取。
3. Redisson 是如何被初始化的
   调用链：
   EventPublisher.broadcast / EventListener @PostConstruct
   -> RedisFactory.getInstance()                    // 静态内部类 Holder 单例
   -> RedisService 构造器
   -> RedissonClientFactory.getRedissonClient()
   -> 读 PropertyUtil(System.getProperty)
   -> 构造 Redisson Config
   -> Redisson.create(config)
- RedisFactory（bos-spring-boot3/.../factory/RedisFactory.java:14-24）用 Holder 实现懒加载单例，继承 RedisService。
- RedisService 构造器（bos-base/.../service/RedisService.java:31）调用 RedissonClientFactory.getRedissonClient()。
- RedissonClientFactory（bos-base/.../factory/RedissonClientFactory.java）使用 volatile + 双重检查锁懒加载单例：
- getAddress()：PropertyUtil.getRequiredProperty("redis.address")，缺失直接抛 IllegalArgumentException("缺少必需的系统属性 redis.address")。
- getNodes()：按逗号拆分 address。
- 其他配置走 PropertyUtil.getProperty/getInteger，未配置用默认值。
- 根据节点数量决定模式（第 56-63 行）：
- nodeSize <= 1 → 单机 redissonSingle()
- nodeSize > 1 且 redis.master 非空 → 哨兵 redissonSentinel()
- 否则 → 集群 redissonCluster()
- 地址统一拼接 redis:// 前缀（配置里写 host:port，不要带协议）。
- 三种模式都设置编解码器 config.setCodec(new CustomJacksonCodec())（CustomJacksonCodec 继承 JsonJacksonCodec，支持 Java 8 时间、全字段可见、关闭默认类型信息）。
- 最后 Redisson.create(config) 创建 RedissonClient。
4. 注意点
- 配置读取不依赖 Spring 的 @Value/@ConfigurationProperties，而是依赖 ConfigPropertiesInitializer 先把配置写入 System properties；如果直接 new 或用测试上下文，需要像测试里那样手动 System.setProperty("redis.address", ...)。
- RedissonClientFactory.getRedissonClient() 初始化失败只记录 error，redissonClient 保持 null，后续使用会 NPE；并不会自动重试（再次调用会重新尝试创建）。
- PropertyUtil.getRequiredProperty("redis.address") 在 getNodes() 中调用，所以 redis.address 必须存在，否则在创建阶段就抛异常。
- redis.address、redis.password 等包含真实环境连接信息，整理或输出时不要复制具体值。