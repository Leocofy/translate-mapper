package com.felix.translate.autoconfigure;

import com.felix.translate.core.engine.MapperInvocationHandler;
import org.springframework.beans.factory.ListableBeanFactory;

import java.lang.reflect.Proxy;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class MapperRegistry {

    private final ListableBeanFactory beanFactory;
    private final ConcurrentMap<Class<?>, Object> proxyCache = new ConcurrentHashMap<>();
    private final ConcurrentMap<Class<?>, Map<String, Object>> beanMapCache = new ConcurrentHashMap<>();

    public MapperRegistry(ListableBeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    @SuppressWarnings("unchecked")
    public <T> T getMapper(Class<T> mapperInterface) {
        Objects.requireNonNull(mapperInterface);
        if (!mapperInterface.isInterface()) {
            throw new IllegalArgumentException("Mapper 必须是接口: " + mapperInterface.getName());
        }
        return (T) proxyCache.computeIfAbsent(mapperInterface, this::buildProxy);
    }

    private Map<String, Object> buildBeanMap() {
        String[] names = beanFactory.getBeanNamesForType(Object.class);
        Map<String, Object> beanMap = new LinkedHashMap<>(names.length * 4 / 3 + 1);
        for (String name : names) {
            try {
                beanMap.put(name, beanFactory.getBean(name));
            } catch (Exception ignored) {}
        }
        return beanMap;
    }

    private Object buildProxy(Class<?> interfaceClazz) {
        MapperInvocationHandler handler = new MapperInvocationHandler(this::buildBeanMap, interfaceClazz);
        return Proxy.newProxyInstance(
                interfaceClazz.getClassLoader(),
                new Class<?>[]{interfaceClazz},
                handler);
    }
}
