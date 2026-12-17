package com.orangehrm.data;

import java.time.LocalDate;

/** Data for a leave request. */
public class LeaveRequest {

    private final String leaveType;
    private final LocalDate from;
    private final LocalDate to;
    private final String comment;

    public LeaveRequest(String leaveType, LocalDate from, LocalDate to, String comment) {
        this.leaveType = leaveType;
        this.from = from;
        this.to = to;
        this.comment = comment;
    }

    public String getLeaveType() {
        return leaveType;
    }

    public LocalDate getFrom() {
        return from;
    }

    public LocalDate getTo() {
        return to;
    }

    public String getComment() {
        return comment;
    }

    @Override
    public String toString() {
        return leaveType + ", " + from + " to " + to;
    }
}
