package com.orangehrm.data;

import java.time.DayOfWeek;
import java.time.LocalDate;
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
        return new Employee(original.getId(), "Edited", original.getMiddleName(), "Changed" + uniqueSuffix());
    }

    public static UserAccount newAccountFor(Employee employee) {
        return new UserAccount("auto" + employee.getId(), "Auto1!" + uniqueSuffix());
    }

    /**
     * Two consecutive working days, at least a week from today. Two days, because OrangeHRM rejects
     * a request with no working days and a single day could be a public holiday on the site.
     */
    public static LeaveRequest newLeaveRequest(String leaveType, LocalDate firstDay) {
        return new LeaveRequest(leaveType, firstDay, nextWorkingDay(firstDay), "Auto " + uniqueSuffix());
    }

    /** Never the last working day of a year, so the request stays inside one leave period. */
    public static LocalDate firstLeaveDay() {
        LocalDate first = nextWorkingDay(LocalDate.now().plusDays(6));
        LocalDate second = nextWorkingDay(first);
        return first.getYear() == second.getYear() ? first : second;
    }

    private static LocalDate nextWorkingDay(LocalDate date) {
        LocalDate next = date.plusDays(1);
        while (next.getDayOfWeek() == DayOfWeek.SATURDAY || next.getDayOfWeek() == DayOfWeek.SUNDAY) {
            next = next.plusDays(1);
        }
        return next;
    }

    /** Timestamp plus two random characters: exactly 10 characters, the Employee Id limit. */
    private static String uniqueSuffix() {
        String timestamp = Long.toString(System.currentTimeMillis(), 36);
        int random = ThreadLocalRandom.current().nextInt(36, 36 * 36);
        return timestamp + Integer.toString(random, 36);
    }
}
