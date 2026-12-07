import java.util.concurrent.Semaphore; 

public class SemaphoreQueue extends Queue {
    private final Semaphore empty;
    private final Semaphore full;

    public SemaphoreQueue(int capacity) {
        super(capacity);
        empty = new Semaphore(capacity);
        full = new Semaphore(0);
    }

    public void put(Jobs job, String actor) throws InterruptedException {
        empty.acquire();
        mutex.lock();
        try {
            enqueue(job, actor);
        } finally {
            mutex.unlock();
        }
        full.release();
    }

    public Jobs get(String actor) throws InterruptedException {
        Jobs job;
        full.acquire();
        mutex.lock();
        try {
            job = dequeue(actor);
        } finally {
            mutex.unlock();
        }
        empty.release();
        return job;
    }
}