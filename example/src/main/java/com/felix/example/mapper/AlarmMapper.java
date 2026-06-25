package com.felix.example.mapper;

import com.felix.translate.core.annotation.TranslateMapper;
import com.felix.example.dto.SourceAlarmDto;
import com.felix.example.dto.TargetAlarmDto;

@TranslateMapper
public interface AlarmMapper {

    TargetAlarmDto toTarget(SourceAlarmDto source);
}
