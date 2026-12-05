public class SmokeTest {
    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> {
            System.out.println("Running thread: " + Thread.currentThread().getName());
        };

        Thread first = new Thread(task, "first_worker");
        Thread second = new Thread(task, "second_worker");

        first.start();
        second.start();
        first.join();
        second.join();

        System.out.println("Final main threads");
    }
}