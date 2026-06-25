package com.felix.translate.autoconfigure;

import com.felix.translate.core.engine.MapperInvocationHandler;
import org.springframework.beans.factory.ListableBeanFactory;

import java.lang.reflect.Proxy;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class MapperRegistry {

    private final ListableBeanFactory beanFactory;
    private final ConcurrentMap<Class<?>, Object> proxyCache = new ConcurrentHashMap<>();

    public MapperRegistry(ListableBeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    @SuppressWarnings("unchecked")
    public <T> T getMapper(Class<T> mapperInterface) {
        Objects.requireNonNull(mapperInterface);
        if (!mapperInterface.isInterface()) {
            throw new IllegalArgumentException("Mapper 必须是接口: " + mapperInterface.getName());
        }
        Object proxy = proxyCache.computeIfAbsent(mapperInterface, this::buildProxy);
        return (T) proxy;
    }

    private Object buildProxy(Class<?> interfaceClazz) {
        MapperInvocationHandler handler = new MapperInvocationHandler(beanFactory, interfaceClazz);
        return Proxy.newProxyInstance(
                interfaceClazz.getClassLoader(),
                new Class<?>[]{interfaceClazz},
                handler);
    }
}
