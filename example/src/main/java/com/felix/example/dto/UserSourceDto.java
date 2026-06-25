package com.felix.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSourceDto {

    private String firstName;
    private String lastName;
    private Integer age;
    private String phone;
    private String province;
    private LocalDate birthDate;
    private String genderCode;
    private Boolean vip;
    private Double balance;
}
