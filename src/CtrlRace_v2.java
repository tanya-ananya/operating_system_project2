
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class CtrlRace_v2 {
    private static final AtomicInteger counter = new AtomicInteger(0);
    private static final CyclicBarrier barrier = new CyclicBarrier(2);
    private static final ReentrantLock mutex = new ReentrantLock();
    private static int step = 0;
    
    public static void main(String[] args) throws InterruptedException {
        Runnable forcedVersion = () -> {
            int temp = read();
            try {
                barrier.await();
            } catch (InterruptedException | BrokenBarrierException e) {
                throw new IllegalStateException("Barrier failed", e);
            }
            int newVal = temp + 1;
            write(temp, newVal);
        };

        Runnable repairedVersion = () -> {
            mutex.lock();
            try {
                int temp = read();
                int newVal = temp + 1; 
                write(temp, newVal);
            } finally {
                mutex.unlock();
            }
        };

        Runnable task;
        if (args[0].equals("forced")) {
            task = forcedVersion;
        } else {
            task = repairedVersion;
        }

        Thread first = new Thread(task, "first_worker");
        Thread second = new Thread(task, "second_worker");

        print("counter = " + counter.get());
        first.start();
        second.start();
        first.join();
        second.join();
        print("final counter = " + counter.get());
    }

    private static synchronized int read() {
        int temp = counter.get();
        print(Thread.currentThread().getName() + ": READ counter = " + temp + " | private temp = " + temp);
        return temp;
    }

    private static synchronized void write(int temp, int newVal) {
        counter.set(newVal);
        print(Thread.currentThread().getName() + ": WRITE private temp = " + temp + " | private newValue = " + newVal + " | counter = " + counter.get());
    }

    private static synchronized void print(String message) {
    step++;
    System.out.println(step + ". " + message);
}
}