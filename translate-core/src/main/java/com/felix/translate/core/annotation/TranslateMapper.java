package com.felix.translate.core.annotation;

import java.lang.annotation.*;

/**
 * 标记一个接口为映射器（Mapper）。
 * <p>
 * 可选，目的：
 *   1) 给工具/AOP/扫描器一个明确的识别标记；
 *   2) 当 Mapper 接口方法签名里拿不到目标/源类型时（比如 Map 入参），提供兜底；
 *   3) 允许一个 Mapper 接口同时映射多种 Source/Target（按方法分组）。
 * <p>
 * 若不标注，引擎会自动从方法签名推断：
 *   targetClass = 方法返回类型；
 *   sourceClass = 方法第一个参数类型。
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface TranslateMapper {

    /** 缺省时从方法返回类型推断。 */
    Class<?> targetClass() default Void.class;

    /** 缺省时从方法第一个参数类型推断。 */
    Class<?> sourceClass() default Void.class;
}
