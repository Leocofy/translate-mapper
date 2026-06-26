package com.felix.example.resolver;

import com.felix.translate.core.resolver.MappingResolver;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class GenderTextResolver implements MappingResolver<String, String> {

    private static final Map<String, String> TABLE = new HashMap<>();

    static {
        TABLE.put("M", "男性");
        TABLE.put("F", "女性");
        TABLE.put("m", "男");
        TABLE.put("f", "女");
    }

    @Override
    public String resolve(String source) {
        if (source == null) return null;
        if (TABLE.containsKey(source)) return TABLE.get(source);
        return "未知(" + source + ")";
    }
}
