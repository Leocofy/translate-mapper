package com.felix.example.resolver;

import com.felix.example.dto.UserSourceDto;
import com.felix.translate.core.resolver.MappingResolver;
import org.springframework.stereotype.Component;

@Component
public class AgeGroupResolver implements MappingResolver<UserSourceDto, String> {

    @Override
    public String resolve(UserSourceDto source) {
        Integer age = source.getAge();
        if (age == null) return null;
        if (age < 18) return "MINOR";
        if (age < 30) return "YOUTH";
        if (age < 50) return "ADULT";
        return "SENIOR";
    }
}
