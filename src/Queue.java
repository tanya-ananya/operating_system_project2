import java.util.concurrent.locks.ReentrantLock;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public abstract class Queue {
    protected final ReentrantLock mutex = new ReentrantLock();
    protected final int capacity;

    private final ArrayDeque<Jobs> items = new ArrayDeque<>();
    private final List<String> events = new ArrayList<>();
    private int produced;
    private int dequeued;
    private int maxOccupancy;
    private int completed;
    private int numOfStops;
    private int sum;

    protected Queue(int capacity) {
        this.capacity = capacity;
    }

    public abstract void put(Jobs job, String actor) throws InterruptedException;
    public abstract Jobs get(String actor) throws InterruptedException;

    protected int size() {
        requireMutex();
        return items.size();
    }

    protected void enqueue(Jobs job, String actor) {
        requireMutex();
        if (items.size() >= capacity) {
            throw new IllegalStateException("queue full");
        }
        items.addLast(job);
        maxOccupancy = Math.max(maxOccupancy, items.size());
        if (!job.stopOrNot()) {
            produced++;
        }
        record(actor, job.stopOrNot() ? "STOP_ENQ" : "ENQ", job, "-");
    }

    protected Jobs dequeue(String actor) {
        requireMutex();
        Jobs job = items.removeFirst();
        if (!job.stopOrNot()) {
            dequeued++;
        }
        record(actor, job.stopOrNot() ? "STOP_GET" : "DEQ", job, "-");
        return job;
    }

    private void record(String actor, String event, Jobs job, String result) {
        requireMutex();
        int seq = events.size() + 1;
        events.add(seq + "," + actor + "," + event + "," + job.label()
            + "," + items.size() + "," + result);
    }

    private void requireMutex() {
        if (!mutex.isHeldByCurrentThread()) {
            throw new IllegalStateException("mutex is not currently being held");
        }
    }

    public int maxOccupancy() {
        mutex.lock();
        try {
            return maxOccupancy;
        } finally {
            mutex.unlock();
        }
    }

    public void completeRecord(String actor, Jobs job, int result) {
        mutex.lock();
        try {
            completed++;
            sum += result;
            record(actor, "DONE", job, Integer.toString(result));
        } finally {
            mutex.unlock();
        }
    }

    public List<String> traceLines() {
        mutex.lock();
        try {
            List<String> lines = new ArrayList<>();
            lines.add("seq,actor,event,job_id,occupancy,result");
            lines.addAll(events);
            return lines;
        } finally {
            mutex.unlock();
        }
    }

    public void stopGetRecord() {
        mutex.lock();
        try {
            numOfStops++;
        } finally {
            mutex.unlock();
        }
    }

    public List<String> summary(int jobs, long elapsedMs) {
        mutex.lock();
        try {
            List<String> lines = new ArrayList<>();
            lines.add("jobs=" + jobs);
            lines.add("produced=" + produced);
            lines.add("dequeued=" + dequeued);
            lines.add("completed=" + completed);
            lines.add("result_sum=" + sum);
            lines.add("max_occupancy=" + maxOccupancy);
            lines.add("elapsed_ms=" + elapsedMs);
            return lines;
        } finally {
            mutex.unlock();
        }
    }
}