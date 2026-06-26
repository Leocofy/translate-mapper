package com.felix.example.resolver;

import com.felix.translate.core.resolver.MappingResolver;
import org.springframework.stereotype.Component;

@Component
public class MaskedPhoneResolver implements MappingResolver<String, String> {

    @Override
    public String resolve(String source) {
        if (source == null || source.length() < 7) return source;
        return source.substring(0, 3) + "****" + source.substring(source.length() - 4);
    }
}
