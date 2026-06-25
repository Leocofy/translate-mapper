package com.felix.example.mapper;

import com.felix.example.dto.SourceAlarmDto;
import com.felix.example.dto.TargetAlarmDto;

public interface AlarmMapper {

    TargetAlarmDto toTarget(SourceAlarmDto source);
}
