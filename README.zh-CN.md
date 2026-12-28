# heartbeat-spring-boot-starter

[English](README.md) | 中文

给 Spring Boot 的定时任务加一个“心跳”：方法正常跑完后自动上报一次，没有按时上报由 Heartbeat 服务端判定失联并告警。

> 配套服务：https://heartbeat.songshukeshi.cn （手机号登录即可，免费版 3 个监控项）

## 用法

### 1. 加依赖

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>cn.songshukeshi</groupId>
    <artifactId>heartbeat-spring-boot-starter</artifactId>
    <version>v0.1.0</version>
</dependency>
```

> 坐标以 JitPack 构建页面上实际给出的为准。

### 2. 配置

`application.yml`：

```yaml
heartbeat:
  base-url: https://heartbeat.songshukeshi.cn
  checks:
    nightly-backup: <监控项的 token>
```

### 3. 贴注解

```java
@Heartbeat("nightly-backup")
@Scheduled(cron = "0 0 3 * * ?")
public void backup() {
    // 业务逻辑
}
```

名字 = `heartbeat.checks` 里的 key；token 在 Heartbeat 控制台监控项的 ping 地址里。

## 配置项

| key | 默认 | 说明 |
|---|---|---|
| `heartbeat.enabled` | `true` | 总开关，`false` 时整个 starter 不加载 |
| `heartbeat.base-url` | `http://localhost:8080` | Heartbeat 服务地址 |
| `heartbeat.checks.<name>` | - | 监控项名 → ping token |

## 行为

- 方法**正常返回**才上报；抛异常不上报（等失联判定）
- 上报是**异步**的（单线程后台执行器），任何失败只打日志，绝不影响业务任务
- 名字在 `checks` 里找不到时打一条 warn 并跳过
- 请求超时：连接 2s / 请求 3s

## 注意

- 同类内部自调用（`this.method()`）不会被切面拦截 —— Spring AOP 代理的限制
- 建议把 `@Heartbeat` 贴在外层 `@Scheduled` 方法上

## 本地构建

```bash
mvn -B package
```
