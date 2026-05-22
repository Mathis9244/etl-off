package fr.sdv.etloff.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(EtlProperties.class)
public class ApplicationConfig {
}
