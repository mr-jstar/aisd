package queues.examples;

/**
 *
 * @author jstar
 */
import java.util.*;
import queues.BinaryHeapQueue;
import queues.FibonacciHeapQueue;
import queues.HandlePriorityQueue;

/**
 * Educational timing harness, not a substitute for JMH or independent JVM
 * forks. Usage: java HeapBenchmark [n=10000] [warmups=5] [repetitions=7]
 * [seed=20261020] CSV on stdout; metadata and anti-elimination checksum on
 * stderr.
 */
public final class HeapBenchmark {

    private static volatile long blackhole;

    record Key(long priority, int id) implements Comparable<Key> {

        public int compareTo(Key b) {
            int c = Long.compare(priority, b.priority);
            return c == 0 ? Integer.compare(id, b.id) : c;
        }
    }

    record Sample(long nanos, long checksum) {

    }
    static final String[] IMPLEMENTATIONS = {"binary", "fibonacci", "jdk"};

    static Queue<Key> queue(String kind) {
        return switch (kind) {
            case "binary" ->
                new BinaryHeapQueue<>();
            case "fibonacci" ->
                new FibonacciHeapQueue<>();
            default ->
                new PriorityQueue<>();
        };
    }

    @SuppressWarnings("unchecked")
    static HandlePriorityQueue<Key> addressable(Queue<Key> q) {
        return (HandlePriorityQueue<Key>) q;
    }

    static long consume(long hash, Key x) {
        if (x == null) {
            throw new AssertionError("unexpected empty queue");
        }
        return hash * 31 + x.priority * 17 + x.id;
    }

    static long drain(Queue<Key> q, long hash) {
        Key previous = null;
        while (!q.isEmpty()) {
            Key x = q.poll();
            if (previous != null && previous.compareTo(x) > 0) {
                throw new AssertionError("order");
            }
            hash = consume(hash, x);
            previous = x;
        }
        return hash;
    }

    static Sample batch(String kind, Key[] input) {
        Queue<Key> q = queue(kind);
        long start = System.nanoTime();
        for (Key x : input) {
            q.offer(x);
        }
        long hash = drain(q, 1);
        return new Sample(System.nanoTime() - start, hash);
    }

    static Sample mixed(String kind, Key[] input, Key[] updates) {
        Queue<Key> q = queue(kind);
        for (Key x : input) {
            q.offer(x); // setup excluded
        }
        long hash = 1, start = System.nanoTime();
        for (Key x : updates) {
            hash = consume(hash, q.poll());
            q.offer(x);
        }
        long elapsed = System.nanoTime() - start;
        return new Sample(elapsed, drain(q, hash)); // final verification excluded
    }

    static Sample decreases(String kind, Key[] input, int[] ids, Key[] updates, boolean includeDrain) {
        Queue<Key> q = queue(kind);
        List<HandlePriorityQueue.Handle<Key>> handles = new ArrayList<>(input.length);
        Key[] current = input.clone();
        q.offer(new Key(Long.MIN_VALUE, -1));
        for (Key x : input) {
            if (kind.equals("jdk")) {
                q.offer(x);
            } else {
                handles.add(addressable(q).insert(x));
            }
        }
        if (q.poll().id != -1) {
            throw new AssertionError(); // consolidate Fibonacci heap BEFORE updates
        }
        long start = System.nanoTime();
        for (int k = 0; k < ids.length; k++) {
            int id = ids[k];
            Key x = updates[k];
            if (kind.equals("jdk")) {
                // This baseline performs a linear search. It is not native decreaseKey.
                if (!q.remove(current[id])) {
                    throw new AssertionError("missing old key");
                }
                q.offer(x);
            } else {
                addressable(q).decreaseKey(handles.get(id), x);
            }
            current[id] = x;
        }
        if (includeDrain) {
            long hash = drain(q, 1);
            return new Sample(System.nanoTime() - start, hash);
        }
        long elapsed = System.nanoTime() - start;
        return new Sample(elapsed, drain(q, 1));
    }

    static Sample meld(String kind, Key[] input) {
        int groups = Math.min(32, input.length);
        List<Queue<Key>> qs = new ArrayList<>();
        for (int g = 0; g < groups; g++) {
            qs.add(queue(kind));
        }
        for (int i = 0; i < input.length; i++) {
            qs.get(i % groups).offer(input[i]);
        }
        Queue<Key> receiver = qs.get(0);
        long start = System.nanoTime();
        for (int g = 1; g < groups; g++) {
            if (kind.equals("jdk")) {
                receiver.addAll(qs.get(g));
                qs.get(g).clear();
            } else {
                addressable(receiver).meld(addressable(qs.get(g)));
            }
        }
        long elapsed = System.nanoTime() - start;
        return new Sample(elapsed, drain(receiver, 1));
    }

    public static void main(String[] args) {
        int n = args.length > 0 ? Integer.parseInt(args[0]) : 10000;
        int warmups = args.length > 1 ? Integer.parseInt(args[1]) : 5;
        int repetitions = args.length > 2 ? Integer.parseInt(args[2]) : 7;
        long seed = args.length > 3 ? Long.parseLong(args[3]) : 20261027L;
        
        if (n < 32 || n > 10000000 || warmups < 0 || repetitions < 1) {
            throw new IllegalArgumentException("32 <= n <= 10000000; warmups >= 0; repetitions >= 1");
        }
        
        System.err.printf("java=%s; vm=%s; os=%s; arch=%s; n=%d; warmups=%d; reps=%d; seed=%d%n",
                System.getProperty("java.version"), System.getProperty("java.vm.name"),
                System.getProperty("os.name"), System.getProperty("os.arch"), n, warmups, repetitions, seed);
        
        Random random = new Random(seed);
        Key[] 
                randomKeys = new Key[n], 
                ascending = new Key[n], 
                descending = new Key[n];
        
        for (int i = 0; i < n; i++) {
            randomKeys[i] = new Key(random.nextInt(n * 10), i);
            ascending[i] = new Key(i, i);
            descending[i] = new Key(n - i, i);
        }
        
        Key[] churn = new Key[3 * n];
        for (int i = 0; i < churn.length; i++) {
            churn[i] = new Key(random.nextInt(n * 10), n + i);
        }
        
        int[] ids = new int[4 * n];
        Key[] changed = new Key[4 * n];
        Key[] latest = randomKeys.clone();
        for (int k = 0; k < ids.length; k++) {
            int id = random.nextInt(n);
            ids[k] = id;
            latest[id] = new Key(latest[id].priority - 1L - random.nextInt(n), id);
            changed[k] = latest[id];
        }
        
        String[] cases = {
            "batch-random", 
            "batch-ascending", 
            "batch-descending", 
            "mixed", 
            "decrease", 
            "decrease-and-drain", 
            "meld-only"
        };
        System.out.println("   scenario        ,implementation,   n   ,operations,   median_ms,      min_ms,      max_ms,       checksum");
        for (String scenario : cases) {
            long[][] times = new long[3][repetitions];
            Long expected = null;
            for (int round = -warmups; round < repetitions; round++) {
                // Rotate execution order to reduce systematic warmup/order bias.
                for (int offset = 0; offset < 3; offset++) {
                    int impl = Math.floorMod(round + offset, 3);
                    String kind = IMPLEMENTATIONS[impl];
                    Sample result = switch (scenario) {
                        case "batch-random" ->
                            batch(kind, randomKeys);
                        case "batch-ascending" ->
                            batch(kind, ascending);
                        case "batch-descending" ->
                            batch(kind, descending);
                        case "mixed" ->
                            mixed(kind, randomKeys, churn);
                        case "decrease" ->
                            decreases(kind, randomKeys, ids, changed, false);
                        case "decrease-and-drain" ->
                            decreases(kind, randomKeys, ids, changed, true);
                        default ->
                            meld(kind, randomKeys);
                    };
                    blackhole = result.checksum;
                    if (expected == null) {
                        expected = result.checksum;
                    } else if (expected.longValue() != result.checksum) {
                        throw new AssertionError("different result");
                    }
                    if (round >= 0) {
                        times[impl][round] = result.nanos;
                    }
                }
            }
            long operations = scenario.equals("mixed") ? 6L * n : scenario.equals("decrease") ? 4L * n
                    : scenario.equals("decrease-and-drain") ? 5L * n
                    : scenario.equals("meld-only") ? Math.min(32, n) - 1L : 2L * n;
            for (int impl = 0; impl < 3; impl++) {
                long[] a = times[impl];
                Arrays.sort(a);
                double median = a.length % 2 == 0 ? a[a.length / 2 - 1] / 2.0 + a[a.length / 2] / 2.0 : a[a.length / 2];
                System.out.printf(Locale.ROOT, "%19s,%14s,%7d,%10d,%12.6f,%12.6f,%12.6f, %20d %n", scenario,
                        IMPLEMENTATIONS[impl], n, operations, median / 1e6, a[0] / 1e6, a[a.length - 1] / 1e6, expected);
            }
        }
        System.err.println("checksum=" + blackhole);
    }
}
