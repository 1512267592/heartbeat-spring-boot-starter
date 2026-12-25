package com.heartbeat.starter;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 贴在定时任务方法上：方法正常返回后，向 Heartbeat 上报一次心跳。 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Heartbeat {

    /** 监控项名称，对应 heartbeat.checks 里的 key */
    String value();
}
