import java.io.IOException;

public class ProcessMain {
    public static void main(String[] args) {
        if (args.length != 2 || !(args[0].equals("cv") || args[0].equals("sem"))) {
            System.err.println("Use cv or sem");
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

        System.out.println(
            "mode = " + mode + 
            " | seed = " + config.seed +
            " | jobs = " + config.jobs + 
            " | producers = " + config.producers + 
            " | consumers = " + config.consumers + 
            " | capacity = " + config.capacity + 
            " | delay_ms = " + config.delayMs
        );

        for (int p = 0; p < config.producers; p++) {
            for (int id = p + 1; id <= config.jobs; id += config.producers) {
                Jobs job = new Jobs(id, config.seed);
                System.out.println("producer=" + p
                    + " id=" + job.id
                    + " payload=" + job.payload
                    + " units=" + job.units
                    + " result=" + job.result());
            }
        }
    }
}
