package com.nikhil.scheduler;

import java.util.Scanner;
import java.util.concurrent.TimeUnit;

/**
 * Entry point — Job Scheduler demo + interactive CLI.
 */
public class Main {

    private static final JobScheduler scheduler = new JobScheduler(4);
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) throws InterruptedException {
        // ── Demo: Submit some jobs ────────────────────────────────────────────
        System.out.println("\n  ── Demo: Submitting sample jobs ──\n");

        Job emailJob = new Job("Send Welcome Email", () -> {
            sleep(500);
            System.out.println("    📧 Email sent to user@example.com");
        }, Job.Priority.HIGH);

        Job reportJob = new Job("Generate Monthly Report", () -> {
            sleep(1500);
            System.out.println("    📊 Report generated: sales_report.pdf");
        }, Job.Priority.MEDIUM);

        Job cleanupJob = new Job("Database Cleanup", () -> {
            sleep(800);
            System.out.println("    🗑️  Old records purged successfully.");
        }, Job.Priority.LOW);

        Job backupJob = new Job("Backup Filesystem", () -> {
            sleep(1000);
            System.out.println("    💾 Backup completed to /backups/2024/");
        }, Job.Priority.HIGH);

        // Immediate execution
        scheduler.submit(emailJob);
        scheduler.submit(backupJob);

        // Delayed (one-time)
        scheduler.scheduleOnce(reportJob, 2, TimeUnit.SECONDS);

        // Recurring every 3 seconds
        scheduler.scheduleRecurring(cleanupJob, 1, 5, TimeUnit.SECONDS);

        // ── Interactive CLI ───────────────────────────────────────────────────
        Thread.sleep(500);
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> addJob();
                case "2" -> scheduler.printAllJobs();
                case "3" -> cancelJob();
                case "0" -> { running = false; }
                default  -> System.out.println("  ✗ Invalid option.");
            }
        }

        scheduler.shutdown();
        System.out.println("\n  👋 Goodbye!");
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("""
                
                ┌──────────────────────────────────────────┐
                │  1. Submit New Job     3. Cancel Job     │
                │  2. List All Jobs      0. Exit           │
                └──────────────────────────────────────────┘
                  Enter choice: """);
    }

    private static void addJob() {
        System.out.print("  Job name    : "); String name = scanner.nextLine().trim();
        System.out.print("  Priority (HIGH/MEDIUM/LOW) [MEDIUM]: ");
        String pStr = scanner.nextLine().trim().toUpperCase();
        Job.Priority priority;
        try { priority = Job.Priority.valueOf(pStr); }
        catch (Exception e) { priority = Job.Priority.MEDIUM; }

        System.out.print("  Type — [1] Immediate  [2] Delayed  [3] Recurring : ");
        String type = scanner.nextLine().trim();

        final String jobName = name;
        final Job.Priority p = priority;
        Job job = new Job(jobName, () -> System.out.println("    ▶ Executing: " + jobName), p);

        switch (type) {
            case "2" -> {
                System.out.print("  Delay (seconds): ");
                long delay = readLong();
                scheduler.scheduleOnce(job, delay, TimeUnit.SECONDS);
            }
            case "3" -> {
                System.out.print("  Period (seconds): ");
                long period = readLong();
                scheduler.scheduleRecurring(job, 0, period, TimeUnit.SECONDS);
            }
            default  -> scheduler.submit(job);
        }

        System.out.println("  Job ID: " + job.getId());
    }

    private static void cancelJob() {
        System.out.print("  Job ID to cancel: ");
        scheduler.cancel(scanner.nextLine().trim());
    }

    private static long readLong() {
        try { return Long.parseLong(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return 1; }
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
