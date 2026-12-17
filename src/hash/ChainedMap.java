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
public class ChainedMap implements IntMap {

    private static final class Node {

        final int key;
        String value;
        Node next;

        Node(int key, String value, Node next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }
    private Node[] table = new Node[11];
    private int size;

    private int index(int key) {
        return Math.floorMod(key, table.length);
    }

    public int size() {
        return size;
    }

    public String get(int key) {
        for (Node p = table[index(key)]; p != null; p = p.next) {
            if (p.key == key) {
                return p.value;
            }
        }
        return null;
    }

    public String put(int key, String value) {
        Objects.requireNonNull(value);
        int i = index(key);
        for (Node p = table[i]; p != null; p = p.next) {
            if (p.key == key) {
                String old = p.value;
                p.value = value;
                return old;
            }
        }
        table[i] = new Node(key, value, table[i]);
        size++;
        if (size > 0.75 * table.length) {
            resize(2 * table.length + 1);
        }
        return null;
    }

    public String remove(int key) {
        int i = index(key);
        Node previous = null;
        for (Node p = table[i]; p != null; p = p.next) {
            if (p.key == key) {
                if (previous == null) {
                    table[i] = p.next;
                } else {
                    previous.next = p.next;
                }
                size--;
                return p.value;
            }
            previous = p;
        }
        return null;
    }

    private void resize(int capacity) {
        Node[] old = table;
        table = new Node[capacity];
        for (Node head : old) {
            Node p = head;
            while (p != null) {
                Node next = p.next; // zachowaj przed zmiana polaczenia
                int i = index(p.key);
                p.next = table[i];
                table[i] = p;
                p = next;
            }
        }
    }

    public void checkInvariants() {
        Set<Integer> seen = new HashSet<>();
        int count = 0;
        for (int i = 0; i < table.length; i++) {
            for (Node p = table[i]; p != null; p = p.next) {
                require(index(p.key) == i && seen.add(p.key), "chain");
                require(p.value != null, "value");
                count++;
            }
        }
        require(count == size, "size");
    }

    private static void require(boolean ok, String message) {
        if (!ok) {
            throw new AssertionError(message);
        }
    }
}
