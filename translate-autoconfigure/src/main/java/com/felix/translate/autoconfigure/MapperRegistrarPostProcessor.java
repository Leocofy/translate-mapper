package com.felix.translate.autoconfigure;

import com.felix.translate.core.annotation.TranslateMapper;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;

import java.util.*;

public class MapperRegistrarPostProcessor implements BeanDefinitionRegistryPostProcessor {

    private final MapperRegistry registry;
    private final Set<String> scannedPackages = new LinkedHashSet<>();
    private final Set<String> registered = new HashSet<>();

    public MapperRegistrarPostProcessor(MapperRegistry registry) {
        this.registry = registry;
    }

    public void addPackage(String pkg) {
        if (pkg != null && !pkg.trim().isEmpty()) {
            scannedPackages.add(pkg.trim());
        }
    }

    public void addPackages(String... pkgs) {
        if (pkgs == null) return;
        for (String p : pkgs) addPackage(p);
    }

    public void addPackages(Collection<String> pkgs) {
        if (pkgs == null) return;
        for (String p : pkgs) addPackage(p);
    }

    @Override
    public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) {
        if (scannedPackages.isEmpty()) return;

        ClassPathScanningCandidateComponentProvider scanner =
                new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(TranslateMapper.class, true));

        for (String basePkg : scannedPackages) {
            scanAndRegister(scanner, registry, basePkg);
        }
    }

    private void scanAndRegister(ClassPathScanningCandidateComponentProvider scanner,
                                 BeanDefinitionRegistry registry, String basePkg) {
        Set<BeanDefinition> candidates;
        try {
            candidates = scanner.findCandidateComponents(basePkg);
        } catch (Exception e) {
            return;
        }
        for (BeanDefinition bd : candidates) {
            if (!(bd instanceof AnnotatedBeanDefinition)) continue;
            AnnotatedBeanDefinition abd = (AnnotatedBeanDefinition) bd;
            String className = abd.getMetadata().getClassName();
            if (registered.contains(className)) continue;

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
            builder.addConstructorArgValue(this.registry);
            builder.setLazyInit(false);
            registry.registerBeanDefinition(beanName, builder.getBeanDefinition());
            registered.add(className);
        }
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) {
    }
}
