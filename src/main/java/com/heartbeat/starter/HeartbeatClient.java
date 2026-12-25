package com.heartbeat.starter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * 发送一次心跳：GET {baseUrl}/ping/{token}。
 * 只管"发一次请求"，不管什么时候发（那是切面的事）。
 * 任何失败只打日志，绝不抛出异常。
 */
public class HeartbeatClient {

    private static final Logger log = LoggerFactory.getLogger(HeartbeatClient.class);

    private final HeartbeatProperties properties;
    private final HttpClient httpClient;

    public HeartbeatClient(HeartbeatProperties properties) {
        this.properties = properties;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
    }

    public void ping(String name) {
        String token = properties.getChecks().get(name);
        if (token == null || token.isBlank()) {
            log.warn("heartbeat.checks 里没有配置 {}，跳过上报", name);
            return;
        }

        String base = properties.getBaseUrl();
        if (base == null || base.isBlank()) {
            log.warn("heartbeat.base-url 未配置，跳过上报");
            return;
        }
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }

        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(base + "/ping/" + token))
                    .timeout(Duration.ofSeconds(3))
                    .header("User-Agent", "heartbeat-spring-boot-starter")
                    .GET()
                    .build();

            HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() != 200) {
                log.warn("上报 {} 失败：HTTP {}", name, response.statusCode());
            }
        } catch (Exception e) {
            log.warn("上报 {} 失败：{}", name, e.toString());
        }
    }
}