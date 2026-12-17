package queues;

/**
 *
 * @author jstar
 */
import java.util.*;

/**
 * Shared Queue adapters; optional iterator mutation is unsupported.
 */
public abstract class AbstractHeapQueue<T extends Comparable<? super T>>
        extends AbstractQueue<T> implements HandlePriorityQueue<T> {

    protected Object epoch = new Object();

    protected static class Entry<T> implements Handle<T> {

        T key;
        final Object epoch;
        boolean alive = true;

        Entry(T key, Object epoch) {
            this.key = key;
            this.epoch = epoch;
        }

        @Override
        public T value() {
            return key;
        }
    }

    protected abstract List<? extends Entry<T>> entries();

    protected abstract T removeEntry(Entry<T> entry);

    protected final Entry<T> checked(Handle<T> h) {
        if (!(h instanceof Entry<?>)) {
            throw new IllegalArgumentException("foreign handle");
        }
        Entry<?> e = (Entry<?>) h;
        if (!e.alive || e.epoch != epoch) {
            throw new IllegalArgumentException("stale or foreign handle");
        }
        @SuppressWarnings("unchecked")
        Entry<T> result = (Entry<T>) e;
        return result;
    }

    @Override
    public final boolean offer(T key) {
        insert(key);
        return true;
    }

    @Override
    public final T delete(Handle<T> h) {
        return removeEntry(checked(h));
    }

    @Override
    public final boolean remove(Object key) {
        for (Entry<T> e : entries()) {
            if (Objects.equals(key, e.key)) {
                removeEntry(e);
                return true;
            }
        }
        return false;
    }

    @Override
    public final Iterator<T> iterator() {
        List<T> snapshot = new ArrayList<>(size());
        for (Entry<T> e : entries()) {
            snapshot.add(e.key);
        }
        return Collections.unmodifiableList(snapshot).iterator();
    }

    // removeAll, retainAll and removeIf may throw UnsupportedOperationException
    // when they need Iterator.remove. They are optional Collection operations.
    public abstract void checkInvariants(); // Test-only O(n) validation, outside benchmarks.
}
