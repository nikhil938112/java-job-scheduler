package com.nikhil.scheduler;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;

/**
 * A feature-rich Job Scheduler using Java's concurrency utilities.
 *
 * Demonstrates:
 *  - ScheduledExecutorService for timed/recurring tasks
 *  - PriorityBlockingQueue for priority-ordered job execution
 *  - ThreadPoolExecutor for bounded thread pool
 *  - AtomicInteger for thread-safe counters
 *  - Future for cancellable tasks
 */
public class JobScheduler {

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final ScheduledExecutorService scheduler;
    private final ThreadPoolExecutor        workerPool;
    private final Map<String, Job>          jobRegistry;
    private final Map<String, ScheduledFuture<?>> scheduledFutures;

    public JobScheduler(int poolSize) {
        this.scheduler        = Executors.newScheduledThreadPool(2);
        // PriorityBlockingQueue ensures high-priority jobs run first when threads are free
        this.workerPool       = new ThreadPoolExecutor(
                poolSize, poolSize * 2,
                60L, TimeUnit.SECONDS,
                new PriorityBlockingQueue<>()
        );
        this.jobRegistry      = new ConcurrentHashMap<>();
        this.scheduledFutures = new ConcurrentHashMap<>();

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.printf ("║  Job Scheduler started | Pool size: %-7d║%n", poolSize);
        System.out.println("╚══════════════════════════════════════════════╝");
    }

    // ── Submission ────────────────────────────────────────────────────────────

    /** Submit a job for immediate execution. */
    public void submit(Job job) {
        jobRegistry.put(job.getId(), job);
        workerPool.execute(job);
        System.out.printf("[%s] ✚ Submitted: '%s' [%s]%n", now(), job.getName(), job.getId());
    }

    /** Schedule a one-time job with a delay. */
    public void scheduleOnce(Job job, long delay, TimeUnit unit) {
        jobRegistry.put(job.getId(), job);
        ScheduledFuture<?> future = scheduler.schedule(() -> workerPool.execute(job), delay, unit);
        scheduledFutures.put(job.getId(), future);
        System.out.printf("[%s] ⏰ Scheduled (once): '%s' in %d %s%n",
                now(), job.getName(), delay, unit.toString().toLowerCase());
    }

    /** Schedule a recurring job (fixed-rate). */
    public void scheduleRecurring(Job job, long initialDelay, long period, TimeUnit unit) {
        jobRegistry.put(job.getId(), job);
        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(() -> {
            job.resetStatus();
            workerPool.execute(job);
        }, initialDelay, period, unit);
        scheduledFutures.put(job.getId(), future);
        System.out.printf("[%s] 🔄 Scheduled (recurring): '%s' every %d %s%n",
                now(), job.getName(), period, unit.toString().toLowerCase());
    }

    /** Cancel a scheduled or running job. */
    public boolean cancel(String jobId) {
        ScheduledFuture<?> future = scheduledFutures.get(jobId);
        if (future != null) {
            future.cancel(false);
            scheduledFutures.remove(jobId);
            Job job = jobRegistry.get(jobId);
            if (job != null) {
                System.out.printf("[%s] ✕ Cancelled: '%s' [%s]%n", now(), job.getName(), jobId);
                return true;
            }
        }
        System.out.println("  ✗ Job not found or not cancellable: " + jobId);
        return false;
    }

    // ── Status ────────────────────────────────────────────────────────────────

    public void printAllJobs() {
        System.out.println("\n  ── Registered Jobs ──");
        if (jobRegistry.isEmpty()) { System.out.println("  (none)"); return; }
        jobRegistry.values().stream()
                .sorted()
                .forEach(System.out::println);

        System.out.printf("%n  Pool: active=%d, completed=%d, queue=%d%n",
                workerPool.getActiveCount(),
                workerPool.getCompletedTaskCount(),
                workerPool.getQueue().size());
    }

    public Job getJob(String id) { return jobRegistry.get(id); }

    public void shutdown() {
        System.out.println("[" + now() + "] Shutting down scheduler...");
        scheduler.shutdown();
        workerPool.shutdown();
        try {
            if (!workerPool.awaitTermination(5, TimeUnit.SECONDS)) workerPool.shutdownNow();
        } catch (InterruptedException e) { workerPool.shutdownNow(); }
        System.out.println("[" + now() + "] Scheduler stopped.");
    }

    private String now() { return LocalDateTime.now().format(DT_FMT); }
}
