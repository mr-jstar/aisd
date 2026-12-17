package queues;

/**
 *
 * @author jstar
 */
import java.util.Queue;

/**
 * Min-priority Queue with natural ordering. 
 * Keys must not be mutated externally. 
 * No nulls, 
 * duplicate priorities allowed, 
 * no tie stability, 
 * not thread-safe.
 */
public interface HandlePriorityQueue<T extends Comparable<? super T>> extends Queue<T> {

    interface Handle<T> {
        T value();
    }

    Handle<T> insert(T key);

    void decreaseKey(Handle<T> handle, T newKey);

    T delete(Handle<T> handle);

    /**
     * Destructive merge, same concrete implementation only; self-merge is
     * illegal. Donor becomes empty and reusable. ALL donor handles become
     * invalid, even if it is empty; existing receiver handles remain valid.
     * This explicit contract permits O(1) ownership checks and O(1) Fibonacci
     * meld.
     */
    void meld(HandlePriorityQueue<T> donor);
}
