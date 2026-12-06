
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicInteger;

public class CtrlRace {
    private static AtomicInteger counter = new AtomicInteger(0);
    private static CyclicBarrier barrier = new CyclicBarrier(2);
    
    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> {
            int temp = counter.get();
            try {
                barrier.await();
            } catch (InterruptedException | BrokenBarrierException e) {
                throw new IllegalStateException("Barrier failed", e);
            }
            int newVal = temp + 1;
            counter.set(newVal);
        };

        Thread first = new Thread(task, "first_worker");
        Thread second = new Thread(task, "second_worker");

        first.start();
        second.start();
        first.join();
        second.join();

        System.out.println("Current counter is " + counter.get());
    }
    
}
