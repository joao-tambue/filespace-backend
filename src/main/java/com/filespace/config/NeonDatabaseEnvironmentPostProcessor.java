package com.filespace.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.util.StringUtils;









public class NeonDatabaseEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String PROPERTY_SOURCE_NAME = "neonDatabase";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Map<String, Object> properties = new HashMap<>();
        String pooledUrl = environment.getProperty("DATABASE_URL");
        String directUrl = environment.getProperty("DATABASE_URL_UNPOOLED", pooledUrl);

        if (StringUtils.hasText(pooledUrl) && !environment.containsProperty("spring.datasource.url")) {
            PostgresConnectionString pooled = PostgresConnectionString.parse(pooledUrl);
            properties.put("spring.datasource.url", pooled.jdbcUrl());
            properties.put("spring.datasource.username", pooled.username());
            properties.put("spring.datasource.password", pooled.password());
        }
        if (StringUtils.hasText(directUrl) && !environment.containsProperty("spring.flyway.url")) {
            PostgresConnectionString direct = PostgresConnectionString.parse(directUrl);
            properties.put("spring.flyway.url", direct.jdbcUrl());
            properties.put("spring.flyway.user", direct.username());
            properties.put("spring.flyway.password", direct.password());
        }
        if (!properties.isEmpty()) {
            environment.getPropertySources().addLast(new MapPropertySource(PROPERTY_SOURCE_NAME, properties));
        }
    }

    @Override
    public int getOrder() {

        return Ordered.LOWEST_PRECEDENCE - 10;
    }
}
