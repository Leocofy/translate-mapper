package com.felix.translate.autoconfigure;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "translate.mapper")
public class TranslateMapperProperties {

    private boolean enabled = true;

    private String[] basePackages = {};
}
