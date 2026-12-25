package com.heartbeat.starter;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

@ConfigurationProperties(prefix = "heartbeat")
public class HeartbeatProperties {

    private boolean enabled = true;

    /** 服务地址，例如 https://heartbeat.songshukeshi.cn */
    private String baseUrl = "http://localhost:8080";

    /** 监控项名 → ping token */
    private Map<String, String> checks = new HashMap<>();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

    public Map<String, String> getChecks() { return checks; }
    public void setChecks(Map<String, String> checks) { this.checks = checks; }
}