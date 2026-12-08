import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class Testing {
    private static final String JAVA =
        Paths.get(System.getProperty("java.home"), "bin", "java").toString();
    private static final String[] MODES = {"cv", "sem"};
    private static final String[] CASES = {"public", "tiny_buffer", "no_work", "few_jobs", "personal_workload"};
    private static final String[] INVALID = {
        "invalid_missing", "invalid_duplicate", "invalid_integer", "invalid_capacity"};
    private static final int STRESS_RUNS = 5;
    private static final int TIMEOUT_SECONDS = 120;

    private static final List<String> index = new ArrayList<>();
    private static int failures = 0;

    public static void main(String[] args) throws IOException, InterruptedException {
        List<Path> targets = new ArrayList<>();
        for (String mode : MODES) {
            for (String name : CASES) targets.add(Paths.get("traces", mode, name));
            for (int r = 1; r <= STRESS_RUNS; r++) {
                targets.add(Paths.get("traces", mode, "stress", "run" + r));
            }
        }
        for (String name : INVALID) targets.add(Paths.get("traces", "invalid-input", name));
        targets.add(Paths.get("traces", "INDEX.txt"));
        for (Path p : targets) {
            if (Files.exists(p)) {
                System.err.println("Already exists, move or rename it first: " + p);
                System.exit(2);
            }
        }

        for (String mode : MODES) {
            for (String name : CASES) {
                validRun(mode, name, Paths.get("traces", mode, name));
            }
            for (int r = 1; r <= STRESS_RUNS; r++) {
                validRun(mode, "stress", Paths.get("traces", mode, "stress", "run" + r));
            }
        }
        for (String name : INVALID) {
            for (String mode : MODES) {
                invalidRun(mode, name, Paths.get("traces", "invalid-input", name, mode));
            }
        }

        index.add("failures=" + failures);
        Files.write(Paths.get("traces", "INDEX.txt"), index);
        System.out.println("failures=" + failures);
        System.exit(failures == 0 ? 0 : 1);
    }

    private static void validRun(String mode, String name, Path folder)
            throws IOException, InterruptedException {
        Files.createDirectories(folder);
        Path config = folder.resolve("config.cfg");
        Files.copy(Paths.get("config", name + ".cfg"), config,
                   StandardCopyOption.REPLACE_EXISTING);

        int runExit = launch(folder.resolve("run_output.txt"),
            "-cp", "out", "ProcessMain", mode, config.toString(), folder.toString());
        int checkExit = launch(folder.resolve("checker.txt"),
            "-cp", "out-checker", "TraceChecker",
            config.toString(), folder.resolve("events.csv").toString());

        boolean agree = false;
        Path summary = folder.resolve("summary.txt");
        if (runExit == 0 && checkExit == 0 && Files.exists(summary)) {
            List<String> checked = Files.readAllLines(folder.resolve("checker.txt"));
            List<String> reported = Files.readAllLines(summary);
            agree = true;
            for (String line : checked) {
                String key = line.split("=")[0];
                if (Arrays.asList("jobs", "produced", "dequeued", "completed", "result_sum")
                        .contains(key)) {
                    agree = agree && reported.contains(line);
                }
            }
        }
        append(folder.resolve("run_output.txt"), "exit=" + runExit);
        append(folder.resolve("checker.txt"), "exit=" + checkExit);
        report(agree, folder, "queue_exit=" + runExit + " checker_exit=" + checkExit);
    }

    private static void invalidRun(String mode, String name, Path folder)
            throws IOException, InterruptedException {
        Files.createDirectories(folder);
        Path config = folder.resolve("config.cfg");
        Files.copy(Paths.get("config", name + ".cfg"), config,
                   StandardCopyOption.REPLACE_EXISTING);

        Path output = folder.resolve("rejection.txt");
        int exit = launch(output,
            "-cp", "out", "ProcessMain", mode, config.toString(), folder.toString());
        boolean rejected = exit == 2
            && !Files.exists(folder.resolve("events.csv"))
            && String.join("\n", Files.readAllLines(output)).contains("Error:");
        append(output, "exit=" + exit);
        report(rejected, folder, "exit=" + exit + " (rejection expected)");
    }

    private static int launch(Path output, String... arguments)
            throws IOException, InterruptedException {
        List<String> command = new ArrayList<>();
        command.add(JAVA);
        command.addAll(Arrays.asList(arguments));
        File file = output.toFile();
        Process process = new ProcessBuilder(command)
            .redirectErrorStream(true)
            .redirectOutput(file)
            .start();
        if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            process.waitFor();
            append(output, "TIMEOUT after " + TIMEOUT_SECONDS + " seconds");
            return -1;
        }
        return process.exitValue();
    }

    private static void append(Path file, String line) throws IOException {
        Files.write(file, Arrays.asList(line), StandardOpenOption.APPEND);
    }

    private static void report(boolean ok, Path folder, String detail) {
        if (!ok) failures++;
        String line = (ok ? "OK   " : "FAIL ") + folder.toString().replace('\\', '/')
            + " " + detail;
        index.add(line);
        System.out.println(line);
    }
}