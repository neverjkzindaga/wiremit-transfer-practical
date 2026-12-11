package com.wiremit.transfer.controller;

import com.wiremit.transfer.dto.response.HealthResponse;
import com.wiremit.transfer.exception.ApiException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Exposes a health check that includes the database connection. */
@RestController
@RequestMapping("/health")
public class HealthController {

    private static final Logger log = LoggerFactory.getLogger(HealthController.class);

    private final JdbcTemplate jdbcTemplate;

    /** Receives the Spring-managed JDBC helper used by the check. */
    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Runs a lightweight query so an unavailable database produces a 503. */
    @GetMapping
    public HealthResponse check() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return new HealthResponse("ok");
        } catch (DataAccessException exception) {
            log.error("Database health check failed.", exception);
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Database is unavailable.");
        }
    }
}
