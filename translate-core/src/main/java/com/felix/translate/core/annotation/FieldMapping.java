package com.felix.translate.core.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Repeatable(FieldMappings.class)
public @interface FieldMapping {

    String targetField() default "";

    /**
     * 未指定默认使用字段注释字段名
     */
    String sourceField() default "";

    /**
     * must be implements MappingResolver OR Function
     *
     * @see java.util.function.Function
     * @see com.felix.translate.core.resolver.MappingResolver
     */
    Class<?> resolverClass() default Void.class;

    /**
     * see resolverClass
     */
    String resolverBeanName() default "";

    /**
     * 当映射结果为 null 时使用的默认值。
     * 支持简单字面量（字符串/数字/布尔），按目标字段类型自动转换：
     * target 字段是 String  → 原样使用
     * target 字段是 int/Integer/Long/Double 等 → NumberUtils.parseNumber
     * target 字段是 boolean/Boolean → Boolean.parseBoolean
     * target 字段是枚举(Enum) → Enum.valueOf(enumClass, defaultValue)
     * 空字符串 "" 表示不填默认值。
     */
    String defaultValue() default "";
}
