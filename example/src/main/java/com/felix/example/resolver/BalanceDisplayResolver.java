package com.felix.example.resolver;

import com.felix.translate.core.resolver.MappingResolver;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class BalanceDisplayResolver implements MappingResolver<Double, String> {

    @Override
    public String resolve(Double source) {
        if (source == null) return "¥0.00";
        return String.format(Locale.CHINA, "¥%.2f", source);
    }
}
