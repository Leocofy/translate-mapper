package com.felix.example.mapper;

import java.util.Map;

import com.felix.example.dto.TargetAlarmDto;
import com.felix.translate.core.annotation.TranslateMapper;

@TranslateMapper
public interface OtherMapper {

    TargetAlarmDto toTarget(Map<String, Object> source);

}
