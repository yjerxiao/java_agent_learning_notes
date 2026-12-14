# 连接redis向量数据库时报错找不到redisConnectionFactory
## 问题描述
项目启动失败，报错：
Parameter 2 of method vectorStore in org.springframework.ai.vectorstore.redis.autoconfigure.RedisVectorStoreAutoConfiguration required a bean of type 'org.springframework.data.redis.connection.jedis.JedisConnectionFactory' that could not be found.
## 问题分析
1. 项目redis向量库引用如下：
```xml
        <dependency>
            <groupId>org.springframework.ai</groupId><artifactId>spring-ai-starter-vector-store-redis</artifactId>
        </dependency>
```
2. spring-ai-starter-vector-store-redis强依赖了spring-boot-starter-data-redis  
当spring-boot-starter-data-redis在spring中默认使用Lettuce
3. spring-ai-starter-vector-store-redis又强依赖使用jedis客户端，所以才报错jedis.JedisConnectionFactory找不到
## 解决方案
显性引入spring-boot-starter-data-redis依赖，并且在依赖中排掉Lettuce，再引入jedis
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
    <exclusions>
        <exclusion>
            <groupId>io.lettuce</groupId>
            <artifactId>lettuce-core</artifactId>
        </exclusion>
    </exclusions>
</dependency>
<dependency>
    <groupId>redis.clients</groupId>
    <artifactId>jedis</artifactId>
</dependency>
```
## 拓展1：jedis客户端多线程存在多线程不安全的问题
Spring Data Redis 的 JedisConnectionFactory 虽然底层基于 Jedis，但它自身管理着连接池。官方文档也明确指出，在多线程环境下，应该通过连接池来配置使用，而不是共享单个连接。

当你通过 Spring AI 自动配置的 RedisVectorStore 操作 Redis 时，它内部获取连接、归还连接的过程是由工厂和连接池管理的。只要你不把底层的 Jedis 实例或 RedisConnection 对象手动暴露给多个线程共享，多线程并发调用 VectorStore 的方法（如 add、search）是安全的。
## 拓展2：为什么redis向量数据库要强依赖jedis，而不是Lettuce
因为向量数据库核心相似性搜索底层依赖RedisSearch API，Lettuce当时没有原生可靠的RedisSearch API，所以Spring AI选择使用jedis客户端。但是高并发场景，仍然要关注jedis客户端的线程性能问题，可能需要针对性调优。
