package com.meeting.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 用户行为追踪注解
 * 标记需要记录用户行为的方法
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface TrackUserBehavior {
    /**
     * 操作类型描述
     */
    String value() default "";
    
    /**
     * 是否记录详细信息
     */
    boolean detail() default false;
}
