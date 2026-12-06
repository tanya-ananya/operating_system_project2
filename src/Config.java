import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Config {
    private static final String[] KEYS = {"seed", "jobs", "producers", "consumers", "capacity", "delay_ms"};
    private static final int[] MIN = {0, 0, 1, 1, 1, 0};
    private static final int[] MAX = {9999, 10000, 8, 8, 64, 10};

    public int seed, jobs, producers, consumers, capacity, delayMs;

    private Config(Map<String, Integer> x) {
        seed = x.get("seed");
        jobs = x.get("jobs");
        producers = x.get("producers");
        consumers = x.get("consumers");
        capacity = x.get("capacity");
        delayMs = x.get("delay_ms");
    }

    public static Config load(String fileName) throws IOException {
        Path path = Paths.get(fileName);
        List<String> lines = Files.readAllLines(path);
        Map<String, Integer> values = new HashMap<>();

        for (int x = 0; x < lines.size(); x++) {
            String line = lines.get(x).trim();

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            int equalPosition = line.indexOf("=");
            if (equalPosition < 0) {
                throw new IllegalArgumentException("Please enter correct key and value");
            }

            String key = line.substring(0, equalPosition).trim();
            String value = line.substring(equalPosition + 1).trim();

            int index = -1;
            for (int i = 0; i < KEYS.length; i++) {
                if (KEYS[i].equals(key)) {
                    index = i;
                }
            }
            if (index == -1) {
                throw new IllegalArgumentException("Unknown key: " + key);
            }
            if (values.containsKey(key)) {
                throw new IllegalArgumentException("Duplicate key: " + key);
            }

            int val;
            try {
                val = Integer.parseInt(value);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(key + " must be an integer");
            }

            if (val < MIN[index] || val > MAX[index]) {
                throw new IllegalArgumentException(key + " is out of range: " + value);
            }

            values.put(key, val);
        }
        for (String key : KEYS) {
            if (!values.containsKey(key)) {
                throw new IllegalArgumentException("Missing key '" + key + "'");
            }
        }
        return new Config(values);
    }
}