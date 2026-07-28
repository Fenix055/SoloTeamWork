package SoloTeamWork.recommendations.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import liquibase.integration.spring.SpringLiquibase;


@Configuration
public class DataSource {

    @Value("${spring.datasource.url}")
    private String memUrl;

    @Value("${spring.datasource.driver-class-name}")
    private String memDriver;

    @Value("${spring.datasource.rules.url}")
    private String fileUrl;

    @Value("${spring.datasource.rules.driver-class-name}")
    private String fileDriver;

    @Value("${spring.datasource.username}")
    private String memUsername;

    @Value("${spring.datasource.password}")
    private String memPassword;

    @Value("${spring.liquibase.change-log}")
    private String changeLogPath;

    @Bean(name = "rules_database")
    @Primary
    public javax.sql.DataSource rulesDataSource() {
        return org.springframework.boot.jdbc.DataSourceBuilder.create()
                .url(memUrl)
                .driverClassName(memDriver)
                .username(memUsername)
                .password(memPassword)
                .build();
    }

    @Bean(name = "bankDataSource")
    public javax.sql.DataSource bankDataSource() {
        return org.springframework.boot.jdbc.DataSourceBuilder.create()
                .url(fileUrl)
                .driverClassName(fileDriver)
                .username("")
                .password("")
                .build();
    }

    @Bean
    public JdbcTemplate bankJdbcTemplate() {
        return new JdbcTemplate(bankDataSource());
    }

    @Bean
    public SpringLiquibase liquibase() {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(rulesDataSource());
        liquibase.setChangeLog(changeLogPath);
        return liquibase;
    }

}
