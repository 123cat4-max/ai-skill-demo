package com.example.myproject.config;

import org.springframework.boot.autoconfigure.jdbc.DataSourceBuilder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

/**
 * @author zhouxy
 * @date 2025年05月19日 18:53
 */
@Configuration
public class DataSourceConfig {
    @Bean(name = "testTicketDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.test-ticket")
    public DataSource testTicketDataSource() {
        return DataSourceBuilder.create().build();
    }
}
