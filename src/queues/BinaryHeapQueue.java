package queues;

/**
 *
 * @author jstar
 */
import java.util.*;

/**
 * Array-backed binary min heap with indexed handles.
 */
public final class BinaryHeapQueue<T extends Comparable<? super T>>
        extends AbstractHeapQueue<T> {

    private static final class Node<T> extends Entry<T> {

        int index;

        Node(T key, Object epoch, int index) {
            super(key, epoch);
            this.index = index;
        }
    }
    private final ArrayList<Node<T>> heap = new ArrayList<>();

    public BinaryHeapQueue() {
    }

    /**
     * Bottom-up heap construction: O(n), including node allocation.
     */
    public BinaryHeapQueue(Collection<? extends T> keys) {
        for (T k : keys) {
            heap.add(new Node<>(Objects.requireNonNull(k), epoch, heap.size()));
        }
        heapify();
    }

    @Override
    public int size() {
        return heap.size();
    }

    @Override
    public T peek() {
        return heap.isEmpty() ? null : heap.get(0).key;
    }

    @Override
    public Handle<T> insert(T key) {
        Objects.requireNonNull(key);
        Node<T> x = new Node<>(key, epoch, heap.size());
        heap.add(x);
        siftUp(x.index);
        return x;
    }

    @Override
    public T poll() {
        return heap.isEmpty() ? null : removeEntry(heap.get(0));
    }

    private void swap(int i, int j) {
        Node<T> x = heap.get(i), y = heap.get(j);
        heap.set(i, y);
        y.index = i;
        heap.set(j, x);
        x.index = j;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (heap.get(p).key.compareTo(heap.get(i).key) <= 0) {
                break;
            }
            swap(i, p);
            i = p;
        }
    }

    private void siftDown(int i) {
        // Only internal nodes enter the loop; this also prevents index overflow.
        while (i < heap.size() / 2) {
            int c = 2 * i + 1;
            if (c + 1 < heap.size() && heap.get(c + 1).key.compareTo(heap.get(c).key) < 0) {
                c++;
            }
            if (heap.get(i).key.compareTo(heap.get(c).key) <= 0) {
                break;
            }
            swap(i, c);
            i = c;
        }
    }

    private void heapify() {
        for (int i = heap.size() / 2 - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    @Override
    public void decreaseKey(Handle<T> h, T newKey) {
        Objects.requireNonNull(newKey);
        Node<T> x = (Node<T>) checked(h);
        if (newKey.compareTo(x.key) > 0) {
            throw new IllegalArgumentException("key increased");
        }
        x.key = newKey;
        siftUp(x.index);
    }

    @Override
    protected T removeEntry(Entry<T> entry) {
        Node<T> x = (Node<T>) entry;
        int i = x.index, last = heap.size() - 1;
        swap(i, last);
        heap.remove(last);
        x.alive = false;
        x.index = -1;
        if (i < heap.size()) {
            if (i > 0 && heap.get(i).key.compareTo(heap.get((i - 1) / 2).key) < 0) {
                siftUp(i);
            } else {
                siftDown(i);
            }
        }
        return x.key;
    }

    @Override
    public void meld(HandlePriorityQueue<T> donor) {
        if (donor == this || !(donor instanceof BinaryHeapQueue<?>)) {
            throw new IllegalArgumentException("need a different BinaryHeapQueue");
        }
        BinaryHeapQueue<T> other = (BinaryHeapQueue<T>) donor;
        Math.addExact(heap.size(), other.heap.size());
        heap.addAll(other.heap);
        for (int i = 0; i < heap.size(); i++) {
            heap.get(i).index = i;
        }
        other.heap.clear();
        other.epoch = new Object();
        heapify();
    }

    @Override
    public void clear() {
        for (Node<T> x : heap) {
            x.alive = false;
            x.index = -1;
        }
        heap.clear();
        epoch = new Object();
    }

    @Override
    protected List<Node<T>> entries() {
        return new ArrayList<>(heap);
    }

    @Override
    public void checkInvariants() {
        Set<Node<T>> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (int i = 0; i < heap.size(); i++) {
            Node<T> x = heap.get(i);
            if (!x.alive || x.index != i || !seen.add(x)) {
                throw new AssertionError("node/index");
            }
            if (i > 0 && heap.get((i - 1) / 2).key.compareTo(x.key) > 0) {
                throw new AssertionError("heap order");
            }
        }
    }
}
