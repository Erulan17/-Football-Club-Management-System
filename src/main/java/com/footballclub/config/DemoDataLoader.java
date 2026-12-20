package com.footballclub.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * Loads data.sql (demonstration data) ONLY on the first launch, when the database is empty.
 * <p>
 * Why not let Spring run data.sql every time? Because the database is a persistent file:
 * re-inserting the demo rows on each start would either fail (duplicate keys) or overwrite
 * the changes made in the admin panel. This class uses plain JDBC (JdbcTemplate) for the check.
 */
@Component
public class DemoDataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;
    private final boolean enabled;

    public DemoDataLoader(JdbcTemplate jdbcTemplate, DataSource dataSource,
                          @Value("${app.demo-data.enabled:true}") boolean enabled) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
        this.enabled = enabled;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled) {
            log.info("Demo data loading is disabled");
            return;
        }
        Integer teams = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM teams", Integer.class);
        if (teams != null && teams > 0) {
            log.info("Database already contains {} teams - demo data not loaded", teams);
            return;
        }
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource("data.sql"));
        populator.setSqlScriptEncoding("UTF-8");
        populator.execute(dataSource);
        log.info("Empty database detected - demo data loaded from data.sql");
    }
}
