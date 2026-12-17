package com.orangehrm.data;

/** Employee test data. Immutable, so the original values stay available after an edit. */
public class Employee {

    private final String id;
    private final String firstName;
    private final String middleName;
    private final String lastName;

    public Employee(String id, String firstName, String middleName, String lastName) {
        this.id = id;
        this.firstName = firstName;
        this.middleName = middleName;
        this.lastName = lastName;
    }

    /** Same employee (same ID and middle name) with a different first and last name. */
    public Employee withName(String newFirstName, String newLastName) {
        return new Employee(id, newFirstName, middleName, newLastName);
    }

    public String getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return firstName + " " + middleName + " " + lastName;
    }

    @Override
    public String toString() {
        return getFullName() + " (" + id + ")";
    }
}
