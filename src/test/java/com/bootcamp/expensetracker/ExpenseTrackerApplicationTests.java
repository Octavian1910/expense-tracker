package com.bootcamp.expensetracker;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Smoke test: verifies the Spring context loads without errors.
 *
 * This test uses the "test" profile which points at H2 in-memory DB
 * (see src/test/resources/application-test.properties).
 */
@SpringBootTest
@ActiveProfiles("test")
class ExpenseTrackerApplicationTests {

    @Test
    void contextLoads() {
        // If the Spring context starts up without exceptions, this test passes.
    }
}
