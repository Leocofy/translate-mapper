package com.felix.translate.autoconfigure;

import com.felix.translate.core.annotation.TranslateMapper;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.core.type.filter.AnnotationTypeFilter;

import java.util.*;

public class TranslateMapperRegistrarImportSelector
        implements org.springframework.context.annotation.ImportBeanDefinitionRegistrar {

    private static final Set<String> REGISTERED = new HashSet<>();

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata,
                                        BeanDefinitionRegistry registry) {
        Map<String, Object> attrs = importingClassMetadata
                .getAnnotationAttributes(EnableTranslateMapper.class.getName());
        AnnotationAttributes ann = attrs != null ? new AnnotationAttributes(attrs) : null;

        List<String> packages = new ArrayList<>();
        if (ann != null) {
            for (String p : ann.getStringArray("basePackages")) packages.add(p);
            for (Class<?> c : ann.getClassArray("basePackageClasses")) {
                packages.add(c.getPackage().getName());
            }
        }
        if (packages.isEmpty()) {
            String selfPkg = importingClassMetadata.getClassName();
            int idx = selfPkg.lastIndexOf('.');
            if (idx > 0) packages.add(selfPkg.substring(0, idx));
        }

        ClassPathScanningCandidateComponentProvider scanner =
                new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(TranslateMapper.class, true));

        for (String basePkg : packages) {
            registerFromPackage(scanner, registry, basePkg);
        }
    }

    private void registerFromPackage(ClassPathScanningCandidateComponentProvider scanner,
                                     BeanDefinitionRegistry registry, String basePkg) {
        Set<BeanDefinition> candidates;
        try {
            candidates = scanner.findCandidateComponents(basePkg);
        } catch (Exception e) {
            return;
        }
        for (BeanDefinition bd : candidates) {
            String className = bd.getBeanClassName();
            if (className == null || REGISTERED.contains(className)) continue;

            Class<?> mapperClass;
            try {
                mapperClass = Class.forName(className);
            } catch (ClassNotFoundException e) {
                continue;
            }
            if (!mapperClass.isInterface()) continue;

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
}
