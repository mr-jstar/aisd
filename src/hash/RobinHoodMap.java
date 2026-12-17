package hash;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 *
 * @author jstar
 *
 * Przyklad dydaktyczny: unikalne klucze int, wartosci String, bez null.
 * Nie implementuje calego java.util.Map. Brak synchronizacji.
 */
public class RobinHoodMap implements IntMap {

    private int[] keys = new int[11];
    private String[] values = new String[11];

    // Odleglosc od pozycji poczatkowej; istotna tylko dla zajetych komorek.
    // values[i] == null oznacza pusta komorke.
    private int[] distance = new int[11];

    private int size;

    private int index(int key) {
        return Math.floorMod(key, keys.length);
    }

    private int next(int i) {
        return (i + 1) % keys.length;
    }

    @Override
    public int size() {
        return size;
    }

    private int find(int key) {
        int i = index(key);

        for (int d = 0; d < keys.length; d++, i = next(i)) {
            if (values[i] == null) {
                return -1;
            }

            /*
             * Gdyby szukany klucz byl dalej, podczas wstawiania
             * wyparlby tego mieszkanca: jego odleglosc bylaby wieksza.
             */
            if (distance[i] < d) {
                return -1;
            }

            if (keys[i] == key) {
                return i;
            }
        }

        return -1;
    }

    @Override
    public String get(int key) {
        int i = find(key);
        return i < 0 ? null : values[i];
    }

    @Override
    public String put(int key, String value) {
        Objects.requireNonNull(value);

        // Aktualizacja wartosci nie zmienia polozenia wpisu.
        int existing = find(key);

        if (existing >= 0) {
            String old = values[existing];
            values[existing] = value;
            return old;
        }

        // Tak jak w LinearMap: zapelnienie nie wieksze niz 1/2.
        if (2L * (size + 1L) > keys.length) {
            rebuild(grownCapacity());
        }

        insertAbsent(key, value);
        return null;
    }

    /*
     * Wywolywane tylko wtedy, gdy klucza nie ma
     * i w tablicy istnieje wolna komorka.
     */
    private void insertAbsent(int key, String value) {
        int i = index(key);
        int d = 0;

        for (int probes = 0;
                probes < keys.length;
                probes++, i = next(i), d++) {

            if (values[i] == null) {
                keys[i] = key;
                values[i] = value;
                distance[i] = d;
                size++;
                return;
            }

            /*
             * Robin Hood:
             * przybysz przebyl dluzsza droge niz obecny mieszkaniec,
             * wiec zajmuje jego miejsce.
             */
            if (d > distance[i]) {
                int displacedKey = keys[i];
                String displacedValue = values[i];
                int displacedDistance = distance[i];

                keys[i] = key;
                values[i] = value;
                distance[i] = d;

                // Dalej szukamy miejsca dla wypartego wpisu.
                key = displacedKey;
                value = displacedValue;
                d = displacedDistance;

                // Aktualizacja petli przesunie i oraz zwiekszy d.
            }
        }

        throw new IllegalStateException("No free slot");
    }

    @Override
    public String remove(int key) {
        int hole = find(key);

        if (hole < 0) {
            return null;
        }

        String old = values[hole];
        int j = next(hole);

        /*
         * Przesuwamy wpisy wstecz, dopoki kolejny wpis:
         * - istnieje,
         * - nie stoi na swojej pozycji poczatkowej.
         */
        while (values[j] != null && distance[j] > 0) {
            keys[hole] = keys[j];
            values[hole] = values[j];
            distance[hole] = distance[j] - 1;

            hole = j;
            j = next(j);
        }

        // Ostatnia dziura staje sie rzeczywiscie pusta komorka.
        keys[hole] = 0;
        values[hole] = null;
        distance[hole] = 0;

        size--;
        return old;
    }

    private int grownCapacity() {
        long capacity = 2L * keys.length + 1;

        if (capacity > Integer.MAX_VALUE - 8L) {
            throw new IllegalStateException("Map is too large");
        }

        return (int) capacity;
    }

    private void rebuild(int capacity) {
        int[] oldKeys = keys;
        String[] oldValues = values;

        // Najpierw alokujemy wszystkie nowe tablice.
        int[] newKeys = new int[capacity];
        String[] newValues = new String[capacity];
        int[] newDistance = new int[capacity];

        keys = newKeys;
        values = newValues;
        distance = newDistance;
        size = 0;

        for (int i = 0; i < oldKeys.length; i++) {
            if (oldValues[i] != null) {
                insertAbsent(oldKeys[i], oldValues[i]);
            }
        }
    }

    public void checkInvariants() {
        require(keys.length == values.length
                && keys.length == distance.length, "array lengths");

        int count = 0;
        Set<Integer> seen = new HashSet<>();

        for (int i = 0; i < keys.length; i++) {
            if (values[i] == null) {
                require(distance[i] == 0, "empty distance");
                continue;
            }

            require(seen.add(keys[i]), "duplicate key");

            int expectedDistance =
                    Math.floorMod(i - index(keys[i]), keys.length);

            require(distance[i] == expectedDistance, "distance");

            /*
             * Sprawdza tez, czy wyszukiwanie nie zatrzyma sie
             * przedwczesnie na pustej komorce albo mniejszym distance.
             */
            require(find(keys[i]) == i, "reachability");

            count++;
        }

        require(count == size, "size");
        require(2L * size <= keys.length, "load factor");
    }

    private static void require(boolean ok, String message) {
        if (!ok) {
            throw new AssertionError(message);
        }
    }
}
