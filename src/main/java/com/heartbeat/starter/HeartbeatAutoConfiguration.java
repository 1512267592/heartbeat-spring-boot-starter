package com.heartbeat.starter;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 自动装配：用户应用启动时由 Spring Boot 自动加载。
 *
 * <p>三件事：
 *   1. 把 HeartbeatProperties 注册成 bean 并绑定 heartbeat.* 配置
 *   2. 创建 HeartbeatClient
 *   3. 创建 HeartbeatAspect（带一个后台单线程执行器）
 */
@AutoConfiguration
@EnableConfigurationProperties(HeartbeatProperties.class)
@ConditionalOnProperty(prefix = "heartbeat", name = "enabled", havingValue = "true", matchIfMissing = true)
public class HeartbeatAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public HeartbeatClient heartbeatClient(HeartbeatProperties properties) {
        return new HeartbeatClient(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public HeartbeatAspect heartbeatAspect(HeartbeatClient client) {
        ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "heartbeat-ping");
            t.setDaemon(true);
            return t;
        });
        return new HeartbeatAspect(client, executor);
    }
}