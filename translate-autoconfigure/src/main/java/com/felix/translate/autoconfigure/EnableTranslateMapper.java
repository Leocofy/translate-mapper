package com.felix.translate.autoconfigure;

import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(TranslateMapperRegistrarImportSelector.class)
public @interface EnableTranslateMapper {

    String[] basePackages() default {};

    Class<?>[] basePackageClasses() default {};
}
