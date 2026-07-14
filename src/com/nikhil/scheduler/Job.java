package com.nikhil.scheduler;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a schedulable unit of work.
 * Implements Runnable so it can be submitted to an executor directly.
 */
public class Job implements Runnable, Comparable<Job> {

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");

    public enum Priority { HIGH(1), MEDIUM(5), LOW(10);
        final int weight;
        Priority(int w) { this.weight = w; }
    }

    private final String     id;
    private final String     name;
    private final Runnable   task;
    private final Priority   priority;
    private final LocalDateTime scheduledAt;
    private volatile JobStatus status;
    private volatile String  result;
    private final AtomicInteger runCount = new AtomicInteger(0);

    public Job(String name, Runnable task, Priority priority) {
        this.id          = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.name        = name;
        this.task        = task;
        this.priority    = priority;
        this.scheduledAt = LocalDateTime.now();
        this.status      = JobStatus.PENDING;
    }

    @Override
    public void run() {
        status = JobStatus.RUNNING;
        System.out.printf("[%s] ▶ Job '%s' [%s] started (run #%d)%n",
                LocalDateTime.now().format(DT_FMT), name, id, runCount.incrementAndGet());
        try {
            task.run();
            status = JobStatus.COMPLETED;
            result = "SUCCESS";
            System.out.printf("[%s] ✓ Job '%s' completed%n",
                    LocalDateTime.now().format(DT_FMT), name);
        } catch (Exception e) {
            status = JobStatus.FAILED;
            result = "FAILED: " + e.getMessage();
            System.out.printf("[%s] ✗ Job '%s' failed: %s%n",
                    LocalDateTime.now().format(DT_FMT), name, e.getMessage());
        }
    }

    @Override
    public int compareTo(Job other) {
        // Higher priority (lower weight) runs first
        return Integer.compare(this.priority.weight, other.priority.weight);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String      getId()           { return id; }
    public String      getName()         { return name; }
    public Priority    getPriority()     { return priority; }
    public LocalDateTime getScheduledAt(){ return scheduledAt; }
    public JobStatus   getStatus()       { return status; }
    public String      getResult()       { return result; }
    public int         getRunCount()     { return runCount.get(); }

    public void resetStatus()            { status = JobStatus.PENDING; }

    @Override
    public String toString() {
        return String.format("  [%-8s] %-25s | Priority: %-6s | Status: %-10s | Runs: %d",
                id, name, priority, status, runCount.get());
    }
}
