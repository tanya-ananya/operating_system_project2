import java.util.concurrent.locks.Condition;

public class CvQueue extends Queue {
    private final Condition empty = mutex.newCondition();
    private final Condition full = mutex.newCondition();

    public CvQueue(int capacity) {
        super(capacity);
    }

    public void put(Jobs job, String actor) throws InterruptedException {
        mutex.lock();
        try {
            while (size() == capacity) {
                full.await();
            }
            enqueue(job, actor);
            empty.signal();
        } finally {
            mutex.unlock();
        }
    }

    public Jobs get(String actor) throws InterruptedException {
        mutex.lock();
        try {
            while (size() == 0) {
                empty.await();
            }
            Jobs job = dequeue(actor);
            full.signal();
            return job;
        } finally {
            mutex.unlock();
        }
    }
}