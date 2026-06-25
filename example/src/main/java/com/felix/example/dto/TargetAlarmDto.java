package com.felix.example.dto;

import com.felix.translate.core.annotation.FieldMapping;
import com.felix.example.resolver.AlarmEventTypeResolver;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TargetAlarmDto {

    @FieldMapping(resolverClass = AlarmEventTypeResolver.class)
    private String eventType;

    @FieldMapping(sourceField = "deviceId")
    private String deviceCode;
}
