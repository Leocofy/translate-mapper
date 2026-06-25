package com.felix.translate.autoconfigure;

import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(TranslateMapperProperties.class)
@ConditionalOnProperty(prefix = "translate.mapper", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TranslateAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "mapperRegistry")
    public MapperRegistry mapperRegistry(ListableBeanFactory beanFactory) {
        return new MapperRegistry(beanFactory);
    }

    @Bean
    public static MapperRegistrarPostProcessor mapperRegistrarPostProcessor(MapperRegistry registry,
                                                                               TranslateMapperProperties props) {
        MapperRegistrarPostProcessor pp = new MapperRegistrarPostProcessor(registry);
        if (props != null && props.getBasePackages() != null && props.getBasePackages().length > 0) {
            pp.addPackages(props.getBasePackages());
        }
        return pp;
    }
}
