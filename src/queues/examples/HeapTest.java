package queues.examples;

/**
 *
 * @author jstar
 */
import java.util.*;
import java.util.function.Supplier;
import java.lang.reflect.Field;
import queues.AbstractHeapQueue;
import queues.BinaryHeapQueue;
import queues.FibonacciHeapQueue;
import queues.HandlePriorityQueue;

public final class HeapTest {

    private static int checks;

    private static void check(boolean ok) {
        checks++;
        if (!ok) {
            throw new AssertionError();
        }
    }

    private static void expect(Class<? extends Throwable> type, Runnable f) {
        try {
            f.run();
        } catch (Throwable e) {
            if (type.isInstance(e)) {
                checks++;
                return;
            }
            throw new AssertionError("wrong exception", e);
        }
        throw new AssertionError("expected " + type.getName());
    }

    record Key(int priority, int id) implements Comparable<Key> {

        public int compareTo(Key b) {
            int c = Integer.compare(priority, b.priority);
            return c == 0 ? Integer.compare(id, b.id) : c;
        }
    }

    private static void contracts(Supplier<AbstractHeapQueue<Integer>> factory) {
        AbstractHeapQueue<Integer> q = factory.get(), donor = factory.get();
        check(q.poll() == null && q.peek() == null && q.isEmpty());
        expect(NoSuchElementException.class, q::remove);
        expect(NoSuchElementException.class, q::element);
        expect(NullPointerException.class, () -> q.offer(null));
        var h = q.insert(7);
        expect(NullPointerException.class, () -> q.decreaseKey(h, null));
        expect(IllegalArgumentException.class, () -> q.decreaseKey(h, 8));
        expect(IllegalArgumentException.class, () -> donor.decreaseKey(h, 1));
        q.addAll(List.of(2, 2, -1, 9));
        Iterator<Integer> snapshot = q.iterator();
        q.offer(100);
        int count = 0;
        while (snapshot.hasNext()) {
            snapshot.next();
            count++;
        }
        check(count == 5);
        Iterator<Integer> immutable = q.iterator();
        immutable.next();
        expect(UnsupportedOperationException.class, immutable::remove);
        check(q.contains(9) && !q.contains(null));
        check(q.remove(Integer.valueOf(2)) && q.size() == 5);
        q.decreaseKey(h, -2);
        check(q.poll() == -2);
        expect(IllegalArgumentException.class, () -> q.delete(h));
        int prev = Integer.MIN_VALUE;
        while (!q.isEmpty()) {
            int k = q.poll();
            check(k >= prev);
            prev = k;
        }
        var receiverHandle = q.insert(10);
        var donorHandle = donor.insert(3);
        q.meld(donor);
        check(donor.isEmpty() && q.size() == 2);
        expect(IllegalArgumentException.class, () -> q.decreaseKey(donorHandle, 1));
        expect(IllegalArgumentException.class, () -> donor.decreaseKey(donorHandle, 1));
        q.decreaseKey(receiverHandle, 1);
        check(q.poll() == 1 && q.poll() == 3);
        donor.offer(8);
        q.meld(donor);
        check(q.poll() == 8);
        q.meld(donor);
        check(q.isEmpty());
        expect(IllegalArgumentException.class, () -> q.meld(q));
        expect(IllegalArgumentException.class, () -> q.meld(null));
        var clearHandle = q.insert(4);
        q.clear();
        q.offer(0);
        expect(IllegalArgumentException.class, () -> q.decreaseKey(clearHandle, -1));
        q.checkInvariants();
    }

    private static void random(Supplier<AbstractHeapQueue<Key>> factory) {
        for (int seed = 0; seed < 12; seed++) {
            Random r = new Random(seed);
            AbstractHeapQueue<Key> q = factory.get();
            TreeSet<Key> oracle = new TreeSet<>();
            ArrayList<Integer> ids = new ArrayList<>();
            Map<Integer, HandlePriorityQueue.Handle<Key>> handles = new HashMap<>();
            Map<Integer, Key> current = new HashMap<>();
            int nextId = 0;
            for (int step = 0; step < 4000; step++) {
                int op = r.nextInt(100);
                if (ids.isEmpty() || op < 35) {
                    Key x = new Key(r.nextInt(300), nextId++);
                    handles.put(x.id, q.insert(x));
                    current.put(x.id, x);
                    ids.add(x.id);
                    oracle.add(x);
                } else if (op < 62) {
                    int id = ids.get(r.nextInt(ids.size()));
                    Key old = current.get(id), x = new Key(old.priority - r.nextInt(101), id);
                    q.decreaseKey(handles.get(id), x);
                    oracle.remove(old);
                    oracle.add(x);
                    current.put(id, x);
                } else if (op < 76) {
                    int pos = r.nextInt(ids.size()), id = ids.remove(pos);
                    Key old = current.remove(id);
                    check(q.delete(handles.remove(id)).equals(old));
                    oracle.remove(old);
                } else if (op < 97) {
                    Key wanted = oracle.pollFirst();
                    check(q.poll().equals(wanted));
                    ids.remove(Integer.valueOf(wanted.id));
                    current.remove(wanted.id);
                    var stale = handles.remove(wanted.id);
                    expect(IllegalArgumentException.class, () -> q.decreaseKey(stale, wanted));
                } else {
                    AbstractHeapQueue<Key> other = factory.get();
                    for (int k = 0; k < 5; k++) {
                        Key x = new Key(r.nextInt(300), nextId++);
                        other.offer(x);
                        oracle.add(x);
                        // Donor entries have no usable handles after meld.
                    }
                    q.meld(other);
                    // Drain the merged queue and rebuild valid handles for further random updates.
                    while (!q.isEmpty()) {
                        check(q.poll().equals(oracle.pollFirst()));
                    }
                    ids.clear();
                    current.clear();
                    handles.clear();
                }
                check(q.size() == oracle.size());
                check(Objects.equals(q.peek(), oracle.isEmpty() ? null : oracle.first()));
                if (step % 7 == 0) {
                    q.checkInvariants();
                }
            }
            while (!q.isEmpty()) {
                check(q.poll().equals(oracle.pollFirst()));
            }
            q.checkInvariants();
        }
    }

    private static Object field(Object o, String name) throws ReflectiveOperationException {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    /**
     * Force a non-root to lose two children and verify the cascading cut.
     */
    @SuppressWarnings("unchecked")
    private static void cascadingCuts() throws ReflectiveOperationException {
        FibonacciHeapQueue<Integer> q = new FibonacciHeapQueue<>();
        List<HandlePriorityQueue.Handle<Integer>> hs = new ArrayList<>();
        for (int i = 0; i <= 128; i++) {
            hs.add(q.insert(i));
        }
        check(q.poll() == 0);
        q.checkInvariants();
        Object parent = null;
        for (var h : hs) {
            if (field(h, "parent") != null && (Integer) field(h, "degree") >= 2) {
                parent = h;
                break;
            }
        }
        check(parent != null);
        var first = (HandlePriorityQueue.Handle<Integer>) field(parent, "child");
        var second = (HandlePriorityQueue.Handle<Integer>) field(first, "right");
        q.decreaseKey(first, -1000);
        check((Boolean) field(parent, "mark"));
        check(field(parent, "parent") != null);
        q.decreaseKey(second, -2000);
        check(field(parent, "parent") == null && !(Boolean) field(parent, "mark"));
        q.checkInvariants();
        check(q.poll() == -2000 && q.poll() == -1000);
        q.checkInvariants();
    }

    private static void bulkAndCrossType() {
        List<Integer> values = new ArrayList<>();
        for (int i = 1000; i >= 0; i--) {
            values.add(i % 37);
        }
        BinaryHeapQueue<Integer> q = new BinaryHeapQueue<>(values);
        q.checkInvariants();
        values.sort(null);
        for (int v : values) {
            check(q.poll() == v);
        }
        expect(IllegalArgumentException.class, () -> q.meld(new FibonacciHeapQueue<>()));
        expect(IllegalArgumentException.class, () -> new FibonacciHeapQueue<Integer>().meld(q));
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        contracts(BinaryHeapQueue::new);
        contracts(FibonacciHeapQueue::new);
        random(BinaryHeapQueue::new);
        random(FibonacciHeapQueue::new);
        cascadingCuts();
        bulkAndCrossType();
        System.out.println("PASS: " + checks + " checks; Queue contracts, randomized oracle, meld, handles, forced cascading cuts.");
    }
}
