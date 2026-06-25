package com.felix.example.resolver;

import com.felix.example.dto.UserSourceDto;
import com.felix.translate.core.resolver.MappingResolver;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class GenderTextResolver implements MappingResolver<UserSourceDto, String> {

    private static final Map<String, String> TABLE = new HashMap<>();

    static {
        TABLE.put("M", "男性");
        TABLE.put("F", "女性");
        TABLE.put("m", "男");
        TABLE.put("f", "女");
    }

    @Override
    public String resolve(UserSourceDto source) {
        String code = source.getGenderCode();
        if (code == null) return null;
        if (TABLE.containsKey(code)) return TABLE.get(code);
        return "未知(" + code + ")";
    }
}
