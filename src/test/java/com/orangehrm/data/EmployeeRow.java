package com.orangehrm.data;

/** An employee as shown in the employee list, where first and middle name share one column. */
public class EmployeeRow {

    private final String id;
    private final String firstAndMiddleName;
    private final String lastName;

    public EmployeeRow(String id, String firstAndMiddleName, String lastName) {
        this.id = id;
        this.firstAndMiddleName = firstAndMiddleName;
        this.lastName = lastName;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return firstAndMiddleName + " " + lastName;
    }

    /** True when ID and name are filled in and the name has only letters and single spaces. */
    public boolean isSearchable() {
        return !id.isEmpty() && getFullName().matches("\\p{L}+( \\p{L}+)+");
    }

    @Override
    public String toString() {
        return id + " - " + getFullName();
    }
}
