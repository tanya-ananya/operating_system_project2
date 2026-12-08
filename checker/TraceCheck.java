import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TraceCheck {

    private static class Failure extends Exception {
        private static final long serialVersionUID = 1L;
        Failure(String message) {
            super(message);
        }
    }

    private int seed, jobs, producers, consumers, capacity;

    private final ArrayDeque<String> queue = new ArrayDeque<>();
    private final Set<Integer> enqueued = new HashSet<>();
    private final Set<Integer> done = new HashSet<>();
    private final Map<String, Integer> working = new HashMap<>();
    private final Set<String> stopsEnqueued = new HashSet<>();
    private final Set<String> stoppedConsumers = new HashSet<>();
    private int dequeued;
    private long resultSum;

    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Use: java -cp out-checker TraceCheck <config-file> <events.csv>");
            System.exit(2);
        }
        TraceCheck checker = new TraceCheck();

        try {
            checker.readConfig(Files.readAllLines(Paths.get(args[0])));
        } catch (IOException e) {
            System.out.println("FAIL event 0 (config): cannot read " + args[0]);
            System.exit(2);
        } catch (Failure e) {
            System.out.println("FAIL event 0 (config): " + e.getMessage());
            System.exit(2);
        }

        List<String> lines = null;
        try {
            lines = Files.readAllLines(Paths.get(args[1]));
        } catch (IOException e) {
            System.out.println("FAIL event 0 (trace file): cannot read " + args[1]);
            System.exit(2);
        }

        if (lines.isEmpty() || !lines.get(0).equals("seq,actor,event,job_id,occupancy,result")) {
            System.out.println("FAIL event 0 (header): missing or wrong CSV header");
            System.exit(1);
        }

        for (int n = 1; n < lines.size(); n++) {
            try {
                checker.checkEvent(n, lines.get(n));
            } catch (Failure e) {
                System.out.println("FAIL event " + n + ": " + e.getMessage());
                System.exit(1);
            }
        }

        try {
            checker.checkEnd();
        } catch (Failure e) {
            System.out.println("FAIL EOF: " + e.getMessage());
            System.exit(1);
        }
        checker.printPass(lines.size() - 1);
    }

    private static void require(boolean ok, String reason) throws Failure {
        if (!ok) {
            throw new Failure(reason);
        }
    }

    private void readConfig(List<String> lines) throws Failure {
        Map<String, Integer> values = new HashMap<>();
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split("=", -1);
            require(parts.length == 2, "expected key=value: " + line);
            String key = parts[0].trim();
            require(!values.containsKey(key), "duplicate key " + key);
            try {
                values.put(key, Integer.parseInt(parts[1].trim()));
            } catch (NumberFormatException e) {
                throw new Failure("noninteger value for " + key);
            }
        }
        seed = take(values, "seed", 0, 9999);
        jobs = take(values, "jobs", 0, 10000);
        producers = take(values, "producers", 1, 8);
        consumers = take(values, "consumers", 1, 8);
        capacity = take(values, "capacity", 1, 64);
        take(values, "delay_ms", 0, 10);
        require(values.isEmpty(), "unknown keys " + values.keySet());
    }

    private int take(Map<String, Integer> values, String key, int min, int max) throws Failure {
        Integer value = values.remove(key);
        require(value != null, "missing key " + key);
        require(value >= min && value <= max, key + " out of range");
        return value;
    }

    private void checkEvent(int n, String line) throws Failure {
        String[] f = line.split(",", -1);
        require(f.length == 6, "row must have 6 fields");
        String seq = f[0], actor = f[1], event = f[2], id = f[3];
        String occupancy = f[4], result = f[5];

        require(seq.equals(Integer.toString(n)), "expected sequence number " + n);

        boolean isMain = actor.equals("MAIN");
        boolean isProducer = isName(actor, 'P', producers);
        boolean isConsumer = isName(actor, 'C', consumers);
        require(isMain || isProducer || isConsumer, "invalid actor " + actor);

        if (!event.equals("DONE")) {
            require(result.equals("-"), "result must be - for " + event);
        }

        switch (event) {
            case "ENQ": {
                require(isProducer, "only producers may ENQ");
                int job = realJob(id);
                int owner = (job - 1) % producers;
                require(actor.equals("P" + owner), "job " + job + " belongs to P" + owner);
                require(enqueued.add(job), "job " + job + " enqueued twice");
                append(id);
                break;
            }
            case "STOP_ENQ": {
                require(isMain, "only MAIN may STOP_ENQ");
                checkStopId(id);
                require(enqueued.size() == jobs, "STOP enqueued before all real jobs");
                require(stopsEnqueued.add(id), id + " enqueued twice");
                append(id);
                break;
            }
            case "DEQ": {
                require(isConsumer, "only consumers may DEQ");
                int job = realJob(id);
                checkReady(actor);
                removeHead(id);
                working.put(actor, job);
                dequeued++;
                break;
            }
            case "STOP_GET": {
                require(isConsumer, "only consumers may STOP_GET");
                checkStopId(id);
                checkReady(actor);
                removeHead(id);
                stoppedConsumers.add(actor);
                break;
            }
            case "DONE": {
                require(isConsumer, "only consumers may DONE");
                int job = realJob(id);
                require(!stoppedConsumers.contains(actor), actor + " already stopped");
                Integer current = working.get(actor);
                require(current != null && current == job,
                    actor + " is not processing job " + job);
                long expected = resultOf(job);
                require(result.equals(Long.toString(expected)),
                    "wrong result for job " + job + ", expected " + expected);
                working.remove(actor);
                require(done.add(job), "job " + job + " done twice");
                resultSum += expected;
                break;
            }
            default:
                throw new Failure("unknown event " + event);
        }

        require(occupancy.equals(Integer.toString(queue.size())),
            "occupancy should be " + queue.size() + ", trace says " + occupancy);
    }

    private boolean isName(String actor, char letter, int count) {
        for (int i = 0; i < count; i++) {
            if (actor.equals(letter + Integer.toString(i))) {
                return true;
            }
        }
        return false;
    }

    private int realJob(String id) throws Failure {
        require(id.matches("[1-9][0-9]{0,4}"), "invalid job ID " + id);
        int job = Integer.parseInt(id);
        require(job <= jobs, "job ID " + job + " is larger than jobs=" + jobs);
        return job;
    }

    private void checkStopId(String id) throws Failure {
        for (int i = 1; i <= consumers; i++) {
            if (id.equals("STOP" + i)) {
                return;
            }
        }
        throw new Failure("invalid STOP ID " + id);
    }

    private void checkReady(String consumer) throws Failure {
        require(!stoppedConsumers.contains(consumer), consumer + " already stopped");
        require(!working.containsKey(consumer),
            consumer + " took a record before finishing its job");
    }

    private void append(String id) throws Failure {
        require(queue.size() < capacity, "queue exceeds capacity " + capacity);
        queue.addLast(id);
    }

    private void removeHead(String id) throws Failure {
        require(!queue.isEmpty(), "removal from an empty queue");
        require(queue.peekFirst().equals(id),
            "FIFO broken: head is " + queue.peekFirst() + ", not " + id);
        queue.removeFirst();
    }

    private long resultOf(int j) {
        long payload = (37L * j + 11L * seed) % 1000;
        long units = 1 + ((j + seed) % 5);
        return payload * units + j;
    }

    private void checkEnd() throws Failure {
        require(enqueued.size() == jobs,
            "only " + enqueued.size() + " of " + jobs + " jobs enqueued");
        require(working.isEmpty(), "unfinished consumer jobs " + working);
        require(done.size() == jobs, "only " + done.size() + " of " + jobs + " jobs completed");
        require(stopsEnqueued.size() == consumers, "not every STOP was enqueued");
        require(stoppedConsumers.size() == consumers, "not every consumer stopped");
        require(queue.isEmpty(), "queue not empty");

        long expectedSum = 0;
        for (int j = 1; j <= jobs; j++) {
            expectedSum += resultOf(j);
        }
        require(resultSum == expectedSum, "result_sum should be " + expectedSum);
    }

    private void printPass(int events) {
        System.out.println("PASS");
        System.out.println("jobs=" + jobs);
        System.out.println("produced=" + enqueued.size());
        System.out.println("dequeued=" + dequeued);
        System.out.println("completed=" + done.size());
        System.out.println("result_sum=" + resultSum);
        System.out.println("stops=" + stoppedConsumers.size());
        System.out.println("events=" + events);
    }
}