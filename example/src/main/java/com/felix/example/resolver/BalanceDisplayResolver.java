package com.felix.example.resolver;

import com.felix.example.dto.UserSourceDto;
import com.felix.translate.core.resolver.MappingResolver;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class BalanceDisplayResolver implements MappingResolver<UserSourceDto, String> {

    @Override
    public String resolve(UserSourceDto source) {
        Double b = source.getBalance();
        if (b == null) return "¥0.00";
        return String.format(Locale.CHINA, "¥%.2f", b);
    }
}
