package com.felix.example.resolver;

import com.felix.example.dto.UserSourceDto;
import com.felix.translate.core.resolver.MappingResolver;
import org.springframework.stereotype.Component;

@Component
public class FullNameResolver implements MappingResolver<UserSourceDto, String> {

    @Override
    public String resolve(UserSourceDto source) {
        String f = source.getFirstName() == null ? "" : source.getFirstName().trim();
        String l = source.getLastName() == null ? "" : source.getLastName().trim();
        if (f.isEmpty() && l.isEmpty()) return null;
        if (f.isEmpty()) return l;
        if (l.isEmpty()) return f;
        return f + " " + l;
    }
}
