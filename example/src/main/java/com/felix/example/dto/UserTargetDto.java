package com.felix.example.dto;

import com.felix.example.resolver.*;
import com.felix.translate.core.annotation.FieldMapping;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserTargetDto {

    @FieldMapping(resolverClass = FullNameResolver.class, defaultValue = "匿名")
    private String fullName;

    @FieldMapping(resolverClass = AgeGroupResolver.class, sourceField = "age", defaultValue = "UNKNOWN")
    private String ageGroup;

    @FieldMapping(defaultValue = "0")
    private Integer age;

    @FieldMapping(resolverClass = MaskedPhoneResolver.class, sourceField = "phone", defaultValue = "********")
    private String maskedPhone;

    @FieldMapping(sourceField = "province", defaultValue = "未知地区")
    private String regionLabel;

    @FieldMapping(resolverClass = GenderTextResolver.class, sourceField = "genderCode", defaultValue = "未指定")
    private String genderText;

    @FieldMapping(resolverBeanName = "vipLevelResolverBean")
    private String vipLevel;

    @FieldMapping(resolverClass = BalanceDisplayResolver.class, sourceField = "balance", defaultValue = "¥0.00")
    private String balanceDisplay;
}
