package com.felix.translate.autoconfigure;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.classreading.MetadataReaderFactory;
import org.springframework.core.type.classreading.SimpleMetadataReaderFactory;

import com.felix.translate.core.annotation.TranslateMapper;

public class TranslateMapperRegistrarImportSelector
        implements org.springframework.context.annotation.ImportBeanDefinitionRegistrar {

    private static final Set<String> REGISTERED = new HashSet<>();

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata,
                                        BeanDefinitionRegistry registry) {
        Map<String, Object> attrs = importingClassMetadata
                .getAnnotationAttributes(EnableTranslateMapper.class.getName());
        AnnotationAttributes ann = attrs != null ? new AnnotationAttributes(attrs) : null;

        Set<String> mapperClasses = new LinkedHashSet<>();
        List<String> packages = new ArrayList<>();
        if (ann != null) {
            for (Class<?> c : ann.getClassArray("basePackageClasses")) {
                mapperClasses.add(c.getName());
                packages.add(c.getPackage().getName());
            }
            for (String p : ann.getStringArray("basePackages")) packages.add(p);
        }
        if (packages.isEmpty() && mapperClasses.isEmpty()) {
            String selfPkg = importingClassMetadata.getClassName();
            int idx = selfPkg.lastIndexOf('.');
            if (idx > 0) packages.add(selfPkg.substring(0, idx));
        }

        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        MetadataReaderFactory readerFactory = new SimpleMetadataReaderFactory();
        for (String pkg : packages) {
            findMapperClassesInPackage(resolver, readerFactory, pkg, mapperClasses);
        }

        for (String className : mapperClasses) {
            registerMapper(registry, className);
        }
    }

    private void findMapperClassesInPackage(ResourcePatternResolver resolver,
                                           MetadataReaderFactory readerFactory,
                                           String basePkg,
                                           Set<String> collector) {
        String pattern = "classpath*:" + basePkg.replace('.', '/') + "/**/*.class";
        Resource[] resources;
        try {
            resources = resolver.getResources(pattern);
        } catch (IOException e) {
            return;
        }
        for (Resource r : resources) {
            if (!r.isReadable()) continue;
            try {
                MetadataReader reader = readerFactory.getMetadataReader(r);
                AnnotationMetadata am = reader.getAnnotationMetadata();
                if (!am.isInterface()) continue;
                if (!am.hasAnnotation(TranslateMapper.class.getName())) continue;
                collector.add(am.getClassName());
            } catch (IOException ignored) {}
        }
    }

    private void registerMapper(BeanDefinitionRegistry registry, String className) {
        if (REGISTERED.contains(className)) return;
        Class<?> mapperClass;
        try {
            mapperClass = Class.forName(className);
        } catch (ClassNotFoundException e) {
            return;
        }
        if (!mapperClass.isInterface()) return;
        if (!mapperClass.isAnnotationPresent(TranslateMapper.class)) return;

        String beanName = mapperClass.getSimpleName();
        if (!beanName.isEmpty()) {
            beanName = Character.toLowerCase(beanName.charAt(0))
                    + (beanName.length() > 1 ? beanName.substring(1) : "");
        }
        if (registry.containsBeanDefinition(beanName)) {
            beanName = mapperClass.getName().replace('.', '_');
        }

        BeanDefinitionBuilder builder = BeanDefinitionBuilder
                .genericBeanDefinition(MapperFactoryBean.class);
        builder.addConstructorArgValue(mapperClass);
        builder.addConstructorArgReference("mapperRegistry");
        builder.setLazyInit(false);
        registry.registerBeanDefinition(beanName, builder.getBeanDefinition());
        REGISTERED.add(className);
    }
}
