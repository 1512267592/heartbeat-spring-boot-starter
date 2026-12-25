package com.heartbeat.starter;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executor;

/**
 * 拦截标了 @Heartbeat 的方法：
 * 方法正常返回后，异步上报一次心跳；抛异常则原样抛出去（不上报）。
 */
@Aspect
public class HeartbeatAspect {

    private static final Logger log = LoggerFactory.getLogger(HeartbeatAspect.class);

    private final HeartbeatClient client;
    private final Executor executor;

    public HeartbeatAspect(HeartbeatClient client, Executor executor) {
        this.client = client;
        this.executor = executor;
    }

    @Around("@annotation(heartbeat)")
    public Object around(ProceedingJoinPoint pjp, Heartbeat heartbeat) throws Throwable {
        // ① 先执行真正的业务方法。它抛异常会原样冒出去（这里不 catch）
        Object result = pjp.proceed();

        // ② 方法正常返回 → 异步上报，绝不能拖慢/影响业务
        try {
            String name = heartbeat.value();
            executor.execute(() -> client.ping(name));
        } catch (Exception e) {
            log.warn("提交心跳上报失败", e);
        }

        // ③ 把业务方法的返回值原样返回
        return result;
    }
}