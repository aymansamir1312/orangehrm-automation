package com.orangehrm.data;

/** A leave request as shown in the My Leave list. */
public class LeaveRow {

    private final String employeeName;
    private final String leaveType;
    private final String status;
    private final String comment;

    public LeaveRow(String employeeName, String leaveType, String status, String comment) {
        this.employeeName = employeeName;
        this.leaveType = leaveType;
        this.status = status;
        this.comment = comment;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getLeaveType() {
        return leaveType;
    }

    public String getStatus() {
        return status;
    }

    public String getComment() {
        return comment;
    }
}
