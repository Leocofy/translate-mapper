package com.felix.example.resolver;

import com.felix.example.dto.UserSourceDto;
import com.felix.translate.core.resolver.MappingResolver;
import org.springframework.stereotype.Component;

@Component("vipLevelResolverBean")
public class VipLevelResolver implements MappingResolver<UserSourceDto, String> {

    @Override
    public String resolve(UserSourceDto source) {
        Boolean vip = source.getVip();
        if (Boolean.TRUE.equals(vip)) {
            Double balance = source.getBalance();
            if (balance != null && balance >= 10000) return "PLATINUM";
            if (balance != null && balance >= 1000) return "GOLD";
            return "SILVER";
        }
        return "NONE";
    }
}
