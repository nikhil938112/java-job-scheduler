# Job Scheduler with Concurrency ⚙️

A production-grade job scheduling system built in **Java 21** using advanced concurrency utilities.

## Features

- ⚡ Submit jobs for immediate execution
- ⏰ Schedule one-time delayed jobs
- 🔄 Schedule recurring (fixed-rate) jobs
- 🎯 Priority-based execution (HIGH > MEDIUM > LOW)
- ✕ Cancel any scheduled job
- 📊 Real-time job status dashboard
- 🔒 Thread-safe with `ConcurrentHashMap`

## Key Concepts Demonstrated

| Concept | Where Used |
|---|---|
| **ScheduledExecutorService** | Delayed and recurring job scheduling |
| **ThreadPoolExecutor** | Bounded thread pool for job execution |
| **PriorityBlockingQueue** | Priority-based job ordering |
| **Callable / Future** | Cancellable task references |
| **Enum** | `JobStatus`, `Job.Priority` |
| **UUID** | Unique job identification |
| **AtomicInteger** | Thread-safe run counter |

## Project Structure

```
src/com/nikhil/scheduler/
├── Job.java           # Runnable job with priority + status
├── JobStatus.java     # Lifecycle enum (PENDING/RUNNING/COMPLETED/FAILED/CANCELLED)
├── JobScheduler.java  # Core scheduler (ScheduledExecutor + PriorityQueue)
└── Main.java          # Demo + interactive CLI
```

## How to Run

```bash
# Compile
javac -d out src/com/nikhil/scheduler/*.java

# Run
java -cp out com.nikhil.scheduler.Main
```

## Architecture

```
User/App
   │
   ▼
JobScheduler
   ├── ScheduledExecutorService (2 threads) ──► Timed triggers
   │                                              │
   └── ThreadPoolExecutor (4-8 threads) ◄─────────┘
              │
        PriorityBlockingQueue
              │
         Job (Runnable)
```

## Sample Output

```
[14:35:01] ✚ Submitted: 'Send Welcome Email' [A3F7B2C1]
[14:35:01] ▶ Job 'Send Welcome Email' [A3F7B2C1] started (run #1)
    📧 Email sent to user@example.com
[14:35:01] ✓ Job 'Send Welcome Email' completed
[14:35:03] ⏰ Scheduled (once): 'Generate Monthly Report' in 2 seconds
[14:35:06] 🔄 Recurring: 'Database Cleanup' every 5 seconds
```

---
*Built by [Nikhil Kumar](https://github.com/nikhil938112) for job portfolio*
