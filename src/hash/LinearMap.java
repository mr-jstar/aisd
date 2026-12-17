package hash;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 *
 * @author jstar
 * 
 * Przyklad dydaktyczny: unikalne int, wartosci String, bez null.
 * Nie implementuja calego java.util.Map. Brak synchronizacji.
 * 
 */
public class LinearMap implements IntMap {

    private static final byte EMPTY = 0, FULL = 1, DELETED = 2;
    private int[] keys = new int[11];
    private String[] values = new String[11];
    private byte[] state = new byte[11];
    private int size, used; // used = FULL + DELETED

    private int index(int key) {
        return Math.floorMod(key, keys.length);
    }

    private int next(int i) {
        return (i + 1) % keys.length;
    }

    public int size() {
        return size;
    }

    private int find(int key) {
        int i = index(key);
        for (int probes = 0; probes < keys.length; probes++, i = next(i)) {
            if (state[i] == EMPTY) {
                return -1;
            }
            if (state[i] == FULL && keys[i] == key) {
                return i;
            }
        }
        return -1;
    }

    public String get(int key) {
        int i = find(key);
        return i < 0 ? null : values[i];
    }

    public String put(int key, String value) {
        Objects.requireNonNull(value);
        int existing = find(key);
        if (existing >= 0) {
            String old = values[existing];
            values[existing] = value;
            return old;
        }
        // Wzrost przy duzej liczbie zywych wpisow, czyszczenie nagrobkow
        // przy duzej liczbie komorek uzytych. Prog 1/2 jest celowy.
        if (2L * (used + 1) > keys.length) {
            rebuild(2L * (size + 1) > keys.length ? 2 * keys.length + 1 : keys.length);
        }
        insertAbsent(key, value); // po find wiemy, ze klucza nie ma
        return null;
    }

    private void insertAbsent(int key, String value) {
        int i = index(key);
        for (int probes = 0; probes < keys.length; probes++, i = next(i)) {
            if (state[i] != FULL) {
                if (state[i] == EMPTY) {
                    used++;
                }
                state[i] = FULL;
                keys[i] = key;
                values[i] = value;
                size++;
                return;
            }
        }
        throw new IllegalStateException("No free slot");
    }

    public String remove(int key) {
        int i = find(key);
        if (i < 0) {
            return null;
        }
        String old = values[i];
        state[i] = DELETED;
        values[i] = null;
        size--;
        return old;
    }

    private void rebuild(int capacity) {
        int[] oldKeys = keys;
        String[] oldValues = values;
        byte[] oldState = state;
        keys = new int[capacity];
        values = new String[capacity];
        state = new byte[capacity];
        size = used = 0;
        for (int i = 0; i < oldKeys.length; i++) {
            if (oldState[i] == FULL) {
                insertAbsent(oldKeys[i], oldValues[i]);
            }
        }
    }

    public void checkInvariants() {
        int count = 0, occupied = 0;
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < keys.length; i++) {
            require(state[i] >= EMPTY && state[i] <= DELETED, "state");
            if (state[i] != EMPTY) {
                occupied++;
            }
            if (state[i] == FULL) {
                require(values[i] != null && seen.add(keys[i]), "entry");
                require(find(keys[i]) == i, "reachability");
                count++;
            } else {
                require(values[i] == null, "unused value");
            }
        }
        require(count == size && occupied == used, "counters");
    }

    private static void require(boolean ok, String message) {
        if (!ok) {
            throw new AssertionError(message);
        }
    }
}
