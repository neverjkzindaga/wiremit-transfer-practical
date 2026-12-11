package com.wiremit.transfer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Starts the API. Spring also scans this package and its children for application components.
 */
@SpringBootApplication
public class TransferApiApplication {

    /** Starts the Spring application and its embedded HTTP server. */
    public static void main(String[] args) {
        SpringApplication.run(TransferApiApplication.class, args);
    }
}
