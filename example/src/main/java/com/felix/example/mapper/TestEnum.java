package com.felix.example.mapper;

import com.felix.example.dto.SourceAlarmDto;
import com.felix.translate.core.resolver.MappingResolver;

public enum TestEnum implements MappingResolver<SourceAlarmDto, String> {
    ;

    @Override
    public String resolve(SourceAlarmDto source) {
        return "";
    }
}
