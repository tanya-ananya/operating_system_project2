package evidence.investigation2;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class CtrlRace_v2 {
    private static AtomicInteger counter = new AtomicInteger(0);
    private static CyclicBarrier barrier = new CyclicBarrier(2);
    private static ReentrantLock mutex = new ReentrantLock();
    
    public static void main(String[] args) throws InterruptedException {
        Runnable forcedVersion = () -> {
            int temp = counter.get();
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

        System.out.println("counter = " + counter.get());
        first.start();
        second.start();
        first.join();
        second.join();
        System.out.println("final counter = " + counter.get());
    }

    private static int read() {
        int temp = counter.get();
        System.out.println(Thread.currentThread().getName() + ": READ counter = " + temp + " | private temp = " + temp);
        return temp;
    }

    private static void write(int temp, int newVal) {
        System.out.println(Thread.currentThread().getName() + ": WRITE private temp = " + temp + " | private newValue = " + newVal + " | counter = " + counter.get());
    }
}