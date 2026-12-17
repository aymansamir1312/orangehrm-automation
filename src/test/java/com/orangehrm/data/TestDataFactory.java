package com.orangehrm.data;

import java.util.concurrent.ThreadLocalRandom;

/** Generates unique test data at runtime. */
public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static Employee newEmployee() {
        String suffix = uniqueSuffix();
        return new Employee(suffix, "Automation", "Test", "User" + suffix);
    }

    /** The same employee with a first and last name that differ from the original. */
    public static Employee editedCopyOf(Employee original) {
        return original.withName("Edited", "Changed" + uniqueSuffix());
    }

    /** Timestamp plus two random characters: exactly 10 characters, the Employee Id limit. */
    private static String uniqueSuffix() {
        String timestamp = Long.toString(System.currentTimeMillis(), 36);
        int random = ThreadLocalRandom.current().nextInt(36, 36 * 36);
        return timestamp + Integer.toString(random, 36);
    }
}
