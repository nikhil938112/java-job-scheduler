package com.nikhil.scheduler;

/**
 * Represents the lifecycle state of a Job.
 */
public enum JobStatus {
    PENDING,    // Submitted but not yet started
    RUNNING,    // Currently executing
    COMPLETED,  // Finished successfully
    FAILED,     // Threw an exception
    CANCELLED   // Cancelled before execution
}
