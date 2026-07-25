package SoloTeamWork.recommendations.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;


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

    @Bean(name = "rules_database")
    @Primary
    public javax.sql.DataSource rulesDataSource() {
        return org.springframework.boot.jdbc.DataSourceBuilder.create()
                .url(memUrl)
                .driverClassName(memDriver)
                .build();
    }

    @Bean(name = "bankDataSource")
    public javax.sql.DataSource bankDataSource() {
        return org.springframework.boot.jdbc.DataSourceBuilder.create()
                .url(fileUrl)
                .driverClassName(fileDriver)
                .build();
    }

    @Bean
    public JdbcTemplate bankJdbcTemplate() {
        return new JdbcTemplate(bankDataSource());
    }

}
