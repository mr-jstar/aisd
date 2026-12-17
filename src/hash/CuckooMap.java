package hash;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 *
 * @author jstar
 * 
 * Przyklad dydaktyczny: unikalne int, wartosci String, bez null.
 * Nie implementuja calego java.util.Map. Brak synchronizacji.
 * 
 */

public class CuckooMap implements IntMap {

    private static final int INITIAL_CAPACITY = 11;
    private static final int MAX_DISPLACEMENTS = 64;
    private static final int REHASH_ATTEMPTS = 8;

    /*
     * Każda z dwóch tablic ma capacity komórek.
     * null oznacza pustą komórkę, więc nie potrzebujemy state[].
     */
    private static final class Table {

        final int capacity;
        final int[][] keys;
        final String[][] values;
        final int seed0, seed1;

        Table(int capacity) {
            this.capacity = capacity;
            keys = new int[2][capacity];
            values = new String[2][capacity];

            ThreadLocalRandom random = ThreadLocalRandom.current();
            seed0 = random.nextInt();

            int second;
            do {
                second = random.nextInt();
            } while (second == seed0);

            seed1 = second;
        }

        int index(int key, int side) {
            int seed = side == 0 ? seed0 : seed1;
            return Math.floorMod(mix(key ^ seed), capacity);
        }
    }

    private Table table = new Table(INITIAL_CAPACITY);
    private int size;

    /*
     * Mieszanie bitów liczby całkowitej.
     * Przepełnienie int jest tutaj zamierzone.
     */
    private static int mix(int x) {
        x ^= x >>> 16;
        x *= 0x7feb352d;
        x ^= x >>> 15;
        x *= 0x846ca68b;
        x ^= x >>> 16;
        return x;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public String get(int key) {
        for (int side = 0; side < 2; side++) {
            int i = table.index(key, side);

            if (table.values[side][i] != null
                    && table.keys[side][i] == key) {
                return table.values[side][i];
            }
        }
        return null;
    }

    @Override
    public String put(int key, String value) {
        Objects.requireNonNull(value);

        // Najpierw sprawdzamy, czy aktualizujemy istniejący wpis.
        for (int side = 0; side < 2; side++) {
            int i = table.index(key, side);

            if (table.values[side][i] != null
                    && table.keys[side][i] == key) {
                String old = table.values[side][i];
                table.values[side][i] = value;
                return old;
            }
        }

        /*
         * Łączna liczba komórek wynosi 2 * capacity.
         * Utrzymujemy zapełnienie nie większe niż 40%.
         */
        if (5L * (size + 1L) > 4L * table.capacity) {
            rebuildWith(key, value, grow(table.capacity));
        } else if (!insertAbsent(table, key, value)) {
            // Cykl lub zbyt długa ścieżka: nowe funkcje mieszające.
            rebuildWith(key, value, table.capacity);
        }

        size++;
        return null;
    }

    @Override
    public String remove(int key) {
        for (int side = 0; side < 2; side++) {
            int i = table.index(key, side);

            if (table.values[side][i] != null
                    && table.keys[side][i] == key) {
                String old = table.values[side][i];
                table.values[side][i] = null;
                size--;
                return old;
            }
        }
        return null;
    }

    /*
     * Wstawia klucz, którego jeszcze nie ma.
     *
     * Najpierw szuka ścieżki wypierania prowadzącej do pustej
     * komórki. Dopiero potem przesuwa wpisy, od końca ścieżki.
     *
     * Jeśli zwróci false, tablica pozostaje niezmieniona.
     */
    private static boolean insertAbsent(
            Table t, int key, String value) {

        // Jeśli któreś z dwóch miejsc jest wolne, używamy go od razu.
        for (int side = 0; side < 2; side++) {
            int i = t.index(key, side);

            if (t.values[side][i] == null) {
                t.keys[side][i] = key;
                t.values[side][i] = value;
                return true;
            }
        }

        int[] path = new int[MAX_DISPLACEMENTS];

        // Próbujemy rozpocząć wypieranie z każdej z dwóch tablic.
        for (int startSide = 0; startSide < 2; startSide++) {
            int side = startSide;
            int currentKey = key;
            int length = 0;

            while (length < path.length) {
                int i = t.index(currentKey, side);

                // Ta sama komórka na ścieżce oznacza cykl.
                boolean repeated = false;

                for (int p = 0; p < length; p++) {
                    int previousSide = startSide ^ (p & 1);

                    if (previousSide == side && path[p] == i) {
                        repeated = true;
                        break;
                    }
                }

                if (repeated) {
                    break;
                }

                path[length++] = i;

                if (t.values[side][i] == null) {
                    /*
                     * Znaleźliśmy wolny koniec ścieżki.
                     * Przesuwamy wpisy od końca, aby żadnego
                     * nie nadpisać przed jego przeniesieniem.
                     */
                    for (int p = length - 1; p > 0; p--) {
                        int dstSide = startSide ^ (p & 1);
                        int srcSide = dstSide ^ 1;
                        int dst = path[p];
                        int src = path[p - 1];

                        t.keys[dstSide][dst] = t.keys[srcSide][src];
                        t.values[dstSide][dst] = t.values[srcSide][src];
                    }

                    t.keys[startSide][path[0]] = key;
                    t.values[startSide][path[0]] = value;
                    return true;
                }

                // Obecny mieszkaniec musi przejść do drugiej tablicy.
                currentKey = t.keys[side][i];
                side ^= 1;
            }
        }

        return false;
    }

    /*
     * Buduje nową tablicę zawierającą stare wpisy oraz nowy wpis.
     * Stara tablica pozostaje ważna aż do zakończenia przebudowy.
     */
    private void rebuildWith(int key, String value, int capacity) {
        while (true) {
            for (int attempt = 0; attempt < REHASH_ATTEMPTS; attempt++) {
                Table candidate = new Table(capacity);

                if (copyEntries(table, candidate)
                        && insertAbsent(candidate, key, value)) {
                    table = candidate;
                    return;
                }
            }

            // Same zmiany funkcji nie wystarczyły: powiększamy tablice.
            capacity = grow(capacity);
        }
    }

    private static boolean copyEntries(Table source, Table target) {
        for (int side = 0; side < 2; side++) {
            for (int i = 0; i < source.capacity; i++) {
                String value = source.values[side][i];

                if (value != null
                        && !insertAbsent(
                                target, source.keys[side][i], value)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int grow(int capacity) {
        long next = 2L * capacity + 1;

        if (next > Integer.MAX_VALUE - 8L) {
            throw new IllegalStateException("Map is too large");
        }

        return (int) next;
    }

    public void checkInvariants() {
        require(size >= 0, "negative size");

        int count = 0;
        Set<Integer> seen = new HashSet<>();

        for (int side = 0; side < 2; side++) {
            require(table.keys[side].length == table.capacity,
                    "keys length");
            require(table.values[side].length == table.capacity,
                    "values length");

            for (int i = 0; i < table.capacity; i++) {
                String value = table.values[side][i];

                if (value != null) {
                    int key = table.keys[side][i];

                    require(table.index(key, side) == i,
                            "wrong position");
                    require(seen.add(key), "duplicate key");
                    require(value.equals(get(key)), "reachability");

                    count++;
                }
            }
        }

        require(count == size, "size");
        require(5L * size <= 4L * table.capacity, "load factor");
    }

    private static void require(boolean ok, String message) {
        if (!ok) {
            throw new AssertionError(message);
        }
    }
}