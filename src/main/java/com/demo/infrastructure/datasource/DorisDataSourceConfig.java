package com.demo.infrastructure.datasource;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class DorisDataSourceConfig {

    @Value("${doris.datasource.jdbc-url:jdbc:mysql://localhost:9030/demo}")
    private String jdbcUrl;

    @Value("${doris.datasource.username:root}")
    private String username;

    @Value("${doris.datasource.password:}")
    private String password;

    @Value("${doris.datasource.driver-class-name:com.mysql.cj.jdbc.Driver}")
    private String driverClassName;

    @Bean(name = "dorisDataSource")
    public DataSource dorisDataSource() {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(jdbcUrl);
        ds.setUsername(username);
        ds.setPassword(password);
        ds.setDriverClassName(driverClassName);
        ds.setMaximumPoolSize(5);
        ds.setMinimumIdle(2);
        return ds;
    }
}
