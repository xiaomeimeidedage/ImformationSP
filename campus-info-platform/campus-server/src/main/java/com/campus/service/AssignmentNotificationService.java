package com.campus.service;

import com.campus.entity.Assignment;
import com.campus.entity.Course;

public interface AssignmentNotificationService {
    /**
     * Notify students about a newly published assignment
     */
    void notifyNewAssignment(Assignment assignment, Course course);

    /**
     * Scheduled task to send reminders for assignments due in 24 hours
     */
    void send24HourReminders();

    /**
     * Scheduled task to send reminders for assignments due in 1 hour
     */
    void send1HourReminders();

    /**
     * Scheduled task to notify teachers about assignments that have just passed the deadline
     */
    void notifyDeadlineReached();
}
