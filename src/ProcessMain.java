import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ProcessMain {
    public static void main(String[] args) throws InterruptedException {
        if (args.length < 2 || args.length > 3 || !(args[0].equals("cv") || args[0].equals("sem"))) {
            System.err.println("Use: cv|sem <config-file> [output-folder]");
            System.exit(2);
        }

        String mode = args[0];

        Config config;
        try {
            config = Config.load(args[1]);
        } catch ( IOException e ) {
            System.err.println("Error: can't read file");
            System.exit(2);
            return;
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(2);
            return;
        }

        Path outputFolder = Paths.get(args.length == 3 ? args[2] : ".");
        Queue queue;
        if ("cv".equals(mode)) {
            queue = new CvQueue(config.capacity);
        } else {
            queue = new SemaphoreQueue(config.capacity);
        }

        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            System.err.println("FATAL " + thread.getName() + ": " + error);
            System.exit(1);
        });

        List<Thread> consumers = new ArrayList<>();
        for (int c = 0; c < config.consumers; c++) {
            String name = "C" + c;
            consumers.add(new Thread(() -> consume(queue, config, name), name));
        }
        List<Thread> producers = new ArrayList<>();
        for (int p = 0; p < config.producers; p++) {
            int number = p;
            producers.add(new Thread(() -> produce(queue, config, number), "P" + p));
        }
        
        long startTime = System.nanoTime();
        for (Thread t : consumers) t.start();
        for (Thread t : producers) t.start();
        for (Thread t : producers) t.join();

        for (int s = 1; s <= config.consumers; s++) {
            queue.put(Jobs.stop(s), "MAIN");
        }

        for (Thread t : consumers) {
            t.join();
        }
        
        long elapsedMs = (System.nanoTime() - startTime) / 1_000_000;

        List<String> summary = queue.summary(config.jobs, elapsedMs);
        try {
            Files.createDirectories(outputFolder);
            Files.write(outputFolder.resolve("events.csv"), queue.traceLines());
            Files.write(outputFolder.resolve("summary.txt"), summary);
        } catch (IOException e) {
            System.err.println("Output error: " + e);
            System.exit(1);
        }
        for (String line : summary) {
            System.out.println(line);
        }
    }

    private static void produce(Queue queue, Config config, int p) {
        try {
            for (int id = p + 1; id <= config.jobs; id += config.producers) {
                queue.put(new Jobs(id, config.seed), "P" + p);
            } 
        } catch (InterruptedException e) {
            throw new IllegalStateException("producer interrupted", e);
        }
    }

   private static void consume(Queue queue, Config config, String name) {
        try {
            while (true) {
                Jobs job = queue.get(name);
                if (job.stopOrNot()) {
                    return;
                }
                if (config.delayMs > 0) {
                    Thread.sleep((long) job.units * config.delayMs);
                }
                queue.completeRecord(name, job, job.result());
            }
        } catch (InterruptedException e) {
            throw new IllegalStateException("consumer interrupted", e);
        }
    }
}