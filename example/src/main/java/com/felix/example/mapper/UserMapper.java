package com.felix.example.mapper;

import com.felix.translate.core.annotation.FieldMapping;
import com.felix.example.dto.UserSourceDto;
import com.felix.example.dto.UserTargetDto;

public interface UserMapper {

    @FieldMapping(targetField = "age")
    @FieldMapping(targetField = "regionLabel", sourceField = "province")
    UserTargetDto toTarget(UserSourceDto source);
}
