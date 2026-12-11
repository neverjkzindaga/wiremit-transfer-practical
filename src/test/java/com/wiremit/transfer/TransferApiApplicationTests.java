package com.wiremit.transfer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class TransferApiApplicationTests {

    @Autowired
    private ApplicationContext applicationContext;

    /** Confirms Spring can construct the application context and its beans. */
    @Test
    void applicationContextStarts() {
        // Spring injects this only after it has built the application's context.
        assertNotNull(applicationContext);
    }
}
