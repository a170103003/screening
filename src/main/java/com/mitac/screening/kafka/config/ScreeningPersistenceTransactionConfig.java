package com.mitac.screening.kafka.config;

import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Provides a dedicated JDBC DataSource/TxManager for screening persistence writes.
 */
@Configuration
@EnableTransactionManagement
public class ScreeningPersistenceTransactionConfig {

    @Bean(name = "screeningPersistenceDataSource")
    public DataSource screeningPersistenceDataSource(
            @Value("${screening.persistence.jdbc.url:}") String url,
            @Value("${screening.persistence.jdbc.username:}") String username,
            @Value("${screening.persistence.jdbc.password:}") String password,
            @Value("${screening.persistence.jdbc.driver-class-name:}") String driverClassName) {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        if (!isBlank(driverClassName)) {
            dataSource.setDriverClassName(driverClassName.trim());
        }
        return dataSource;
    }

    @Bean(name = "screeningPersistenceTxManager")
    public PlatformTransactionManager screeningPersistenceTxManager(DataSource screeningPersistenceDataSource) {
        return new DataSourceTransactionManager(screeningPersistenceDataSource);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
