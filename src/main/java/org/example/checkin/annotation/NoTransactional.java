package org.example.checkin.annotation;


import java.lang.annotation.*;

/**
 * 排除事务注解
 * 标记在Service的public方法上，该方法不启用默认事务（如纯查询方法）
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface NoTransactional {
}