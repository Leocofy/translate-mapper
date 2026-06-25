package com.felix.example.resolver;

import com.felix.example.dto.SourceAlarmDto;
import com.felix.translate.core.resolver.MappingResolver;
import org.springframework.stereotype.Component;

@Component
public class AlarmEventTypeResolver implements MappingResolver<SourceAlarmDto, String> {

    @Override
    public String resolve(SourceAlarmDto source) {
        boolean isFire = Boolean.TRUE.equals(source.getAlarmStatus())
                && "火警".equals(source.getAlarmMsg());
        return isFire ? "FIRE" : "NORMAL";
    }
}
