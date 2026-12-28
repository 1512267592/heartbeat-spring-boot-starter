# heartbeat-spring-boot-starter

English | [中文](README.zh-CN.md)

Add a heartbeat to Spring Boot scheduled jobs: after a job finishes normally, the starter sends a ping to Heartbeat. When pings stop arriving, Heartbeat marks the monitor as down and alerts you.

> Companion service: https://heartbeat.songshukeshi.cn (free plan: 3 monitors)

## Usage

### 1. Add the dependency (JitPack)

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

> Use the coordinates shown on the JitPack build page if they differ.

### 2. Configure

`application.yml`:

```yaml
heartbeat:
  base-url: https://heartbeat.songshukeshi.cn
  checks:
    nightly-backup: <token of the monitor>
```

### 3. Annotate the scheduled method

```java
@Heartbeat("nightly-backup")
@Scheduled(cron = "0 0 3 * * ?")
public void backup() {
    // your job
}
```

The annotation value is the key in `heartbeat.checks`; the token is the last path segment of the monitor's ping URL in the Heartbeat console.

## Configuration

| Key | Default | Description |
|---|---|---|
| `heartbeat.enabled` | `true` | Master switch. When `false`, the starter does not activate |
| `heartbeat.base-url` | `http://localhost:8080` | Heartbeat server base URL |
| `heartbeat.checks.<name>` | – | Monitor name → ping token |

## Behavior

- A ping is sent only when the method **returns normally**; if it throws, no ping is sent (the monitor will go down)
- Pings are **asynchronous** (single background thread); failures are only logged and never affect the business job
- If the name is not found in `checks`, a warning is logged and the ping is skipped
- Timeouts: connect 2s / request 3s

## Notes

- Self-invocation (`this.method()`) is not intercepted by the AOP aspect — a Spring AOP limitation
- Put `@Heartbeat` on the outer `@Scheduled` method

## Build

```bash
mvn -B package
```
