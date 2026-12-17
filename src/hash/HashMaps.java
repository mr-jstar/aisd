package hash;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/**
 *
 * @author jstar
 *
 * Przyklad dydaktyczny: unikalne int, wartosci String, bez null. Nie
 * implementuja calego java.util.Map. Brak synchronizacji.
 *
 */
public class HashMaps {
    static final int NTEST = 240000;

    public static int stringHash(String s) {
        int h = 0;
        for (int i = 0; i < s.length(); i++) {
            h = 31 * h + s.charAt(i);
        }
        return h;
    }

    private static void require(boolean ok, String message) {
        if (!ok) {
            throw new AssertionError(message);
        }
    }

    private static void verify(IntMap map, Map<Integer, String> ref) {
        map.checkInvariants();
        require(map.size() == ref.size(), "size vs reference");
        for (Map.Entry<Integer, String> e : ref.entrySet()) {
            require(Objects.equals(map.get(e.getKey()), e.getValue()), "content");
        }
    }

    private static void test(IntMap map, int seed, int nreps) {
        Map<Integer, String> ref = new HashMap<>();
        int[] special = {0, -1, Integer.MIN_VALUE, Integer.MAX_VALUE, 10, 21, 32, 43, 54, 65, 76};
        for (int k : special) {
            require(Objects.equals(map.put(k, "A"), ref.put(k, "A")), "special insert");
            require(Objects.equals(map.put(k, "B"), ref.put(k, "B")), "update");
            verify(map, ref);
        }
        for (int k : special) {
            require(Objects.equals(map.remove(k), ref.remove(k)), "delete");
            require(map.remove(k) == null, "absent");
            verify(map, ref);
        }
        Random random = new Random(seed);
        for (int i = 0; i < nreps; i++) {
            int k = (random.nextInt(201) - 100) * 11; // kolizje i ujemne klucze
            switch (random.nextInt(3)) {
                case 0:
                    String v = "v" + i;
                    require(Objects.equals(map.put(k, v), ref.put(k, v)), "put return");
                    break;
                case 1:
                    require(Objects.equals(map.remove(k), ref.remove(k)), "remove return");
                    break;
                default:
                    require(Objects.equals(map.get(k), ref.get(k)), "get return");
            }
            verify(map, ref);
        }
        for (int k : new ArrayList<>(ref.keySet())) {
            map.remove(k);
            ref.remove(k);
            verify(map, ref);
        }
    }

    public static void main(String[] args) {
// Rozgrzewka — zakładamy, że test() nic nie wypisuje.
        System.out.println("Warming JVM up.");
        for (int seed = 0; seed < 10; seed++) {
            test(new ChainedMap(), seed, NTEST/10);
            test(new LinearMap(), seed, NTEST/10);
            test(new RobinHoodMap(), seed, NTEST/10);
            test(new CuckooMap(), seed, NTEST/10);
        }

        long time;

        System.out.println("Testing: " + NTEST + " mixed operations, invariants, and edge cases.");
        time = System.nanoTime();
        for (int seed = 0; seed < 5; seed++) {
            test(new ChainedMap(), seed, NTEST);
        }
        time = System.nanoTime() - time;
        System.out.println("Finished ChainedMap in " + time / 1e9 + " seconds.");

        time = System.nanoTime();
        for (int seed = 0; seed < 5; seed++) {
            test(new LinearMap(), seed, NTEST);
        }
        time = System.nanoTime() - time;
        System.out.println("Finished LinearMap in " + time / 1e9 + " seconds.");

        time = System.nanoTime();
        for (int seed = 0; seed < 5; seed++) {
            test(new RobinHoodMap(), seed, NTEST);
        }
        time = System.nanoTime() - time;
        System.out.println("Finished RobinHoodMap in " + time / 1e9 + " seconds.");

        time = System.nanoTime();
        for (int seed = 0; seed < 5; seed++) {
            test(new CuckooMap(), seed, NTEST);
        }
        time = System.nanoTime() - time;
        System.out.println("Finished CuckooMap in " + time / 1e9 + " seconds.");

    }
}
