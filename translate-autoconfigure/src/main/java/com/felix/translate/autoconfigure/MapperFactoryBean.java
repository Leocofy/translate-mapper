package com.felix.translate.autoconfigure;

import org.springframework.beans.factory.FactoryBean;

public class MapperFactoryBean<T> implements FactoryBean<T> {

    private final Class<T> mapperInterface;
    private final MapperRegistry registry;

    public MapperFactoryBean(Class<T> mapperInterface, MapperRegistry registry) {
        this.mapperInterface = mapperInterface;
        this.registry = registry;
    }

    @Override
    public T getObject() {
        return registry.getMapper(mapperInterface);
    }

    @Override
    public Class<?> getObjectType() {
        return mapperInterface;
    }

    @Override
    public boolean isSingleton() {
        return true;
    }
}
