package com.felix.translate.core.resolver;

import java.util.Objects;
import java.util.function.Function;

@FunctionalInterface
public interface MappingResolver<S, T> extends Function<S, T> {

    @Override
    default T apply(S source) {
        if (Objects.isNull(source)) {
            return null;
        }
        return resolve(source);
    }

    T resolve(S source);
}
