package com.felix.example.resolver;

import com.felix.translate.core.resolver.MappingResolver;

public class AgeGroupResolver implements MappingResolver<Integer, String> {

    @Override
    public String resolve(Integer source) {
        if (source == null)
            return null;
        if (source < 18)
            return "MINOR";
        if (source < 30)
            return "YOUTH";
        if (source < 50)
            return "ADULT";
        return "SENIOR";
    }
}
