package com.felix.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SourceAlarmDto {

    private Boolean alarmStatus;
    private String alarmMsg;
    private String deviceId;
}
