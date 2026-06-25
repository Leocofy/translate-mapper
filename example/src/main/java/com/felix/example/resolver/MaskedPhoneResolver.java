package com.felix.example.resolver;

import com.felix.example.dto.UserSourceDto;
import com.felix.translate.core.resolver.MappingResolver;
import org.springframework.stereotype.Component;

@Component
public class MaskedPhoneResolver implements MappingResolver<UserSourceDto, String> {

    @Override
    public String resolve(UserSourceDto source) {
        String phone = source.getPhone();
        if (phone == null || phone.length() < 7) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
