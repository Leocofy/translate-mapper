package com.felix.example.mapper;

import java.util.Map;

import com.felix.example.dto.TargetAlarmDto;
import com.felix.example.dto.UserSourceDto;
import com.felix.example.dto.UserTargetDto;
import com.felix.translate.core.annotation.FieldMapping;
import com.felix.translate.core.annotation.TranslateMapper;

@TranslateMapper
public interface UserMapper {

    @FieldMapping(targetField = "age")
    @FieldMapping(targetField = "regionLabel", sourceField = "province")
    UserTargetDto toTarget(UserSourceDto source);
}
