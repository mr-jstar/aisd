package queues;

/**
 *
 * @author jstar
 */
import java.util.*;

/**
 * Fibonacci min heap with actual cascading cuts and validated handles.
 */
public final class FibonacciHeapQueue<T extends Comparable<? super T>>
        extends AbstractHeapQueue<T> {

    private static final class Node<T> extends Entry<T> {

        int degree;
        Node<T> parent, child, left = this, right = this;
        boolean mark;

        Node(T key, Object epoch) {
            super(key, epoch);
        }
    }
    private Node<T> min;
    private int n;

    @Override
    public int size() {
        return n;
    }

    @Override
    public T peek() {
        return min == null ? null : min.key;
    }

    /**
     * Insert key into the root ring
     */
    @Override
    public Handle<T> insert(T key) {
        Objects.requireNonNull(key);
        int newSize = Math.addExact(n, 1);  // safe n+1
        Node<T> x = new Node<>(key, epoch);
        addRoot(x);
        n = newSize;
        return x;
    }

    /**
     * Detach x from its current ring; afterwards x is a singleton ring.
     */
    private static <T> void detach(Node<T> x) {
        x.left.right = x.right;
        x.right.left = x.left;
        x.left = x.right = x;
    }

    /**
     * Insert a singleton x immediately after an existing ring node a.
     */
    private static <T> void insertAfter(Node<T> a, Node<T> x) {
        x.left = a;
        x.right = a.right;
        a.right.left = x;
        a.right = x;
    }

    /**
     * Install x into the root ring, after min
     */
    private void addRoot(Node<T> x) {
        x.parent = null;
        x.mark = false;
        if (min == null) {
            min = x;
        } else {
            insertAfter(min, x);
            if (x.key.compareTo(min.key) < 0) {
                min = x;
            }
        }
    }

    /**
     * Save references to the ring nodes into an ArrayList
     */
    private static <T> List<Node<T>> ring(Node<T> start) {
        List<Node<T>> result = new ArrayList<>();
        if (start != null) {
            Node<T> x = start;
            do {
                result.add(x);
                x = x.right;
            } while (x != start);
        }
        return result;
    }

    @Override
    public T poll() {
        Node<T> z = min;
        if (z == null) {
            return null;
        }
        // Snapshot only the child ring, because addRoot changes circular links.
        for (Node<T> x : ring(z.child)) {
            detach(x);
            addRoot(x);
        }
        z.child = null;
        z.degree = 0;
        Node<T> next = z.right;
        boolean alone = next == z;
        detach(z);
        n--;
        z.alive = false;
        min = alone ? null : next;
        if (min != null) {
            consolidate();
        }
        return z.key;
    }

    /**
     * Both arguments are detached roots; y becomes a child of x.
     */
    private void link(Node<T> y, Node<T> x) {
        y.parent = x;
        y.mark = false;
        if (x.child == null) {
            x.child = y;
        } else {
            insertAfter(x.child, y);
        }
        x.degree++;
    }

    /**
     * Consolidate trees in the root ring
     */
    private void consolidate() {
        List<Node<T>> roots = ring(min);   // Temporal list of all root nodes
        // Detach ALL roots before rebuilding; no traversal over changing rings.
        for (Node<T> x : roots) {
            x.left = x.right = x;
        }
        min = null;
        ArrayList<Node<T>> byDegree = new ArrayList<>(); // Temporal array of nodes by degree
        for (Node<T> root : roots) {
            Node<T> x = root;
            int d = x.degree;
            // check if another node of d-degree was already registered
            for (;;) {
                while (byDegree.size() <= d) {
                    byDegree.add(null);
                }
                Node<T> y = byDegree.get(d);  // check
                if (y == null) {
                    break;  // no such node before - break and save x as the first such node
                }
                if (x.key.compareTo(y.key) > 0) { // x and y are of degree d - choose that with the smaller key
                    Node<T> temp = x;
                    x = y;
                    y = temp;
                }
                byDegree.set(d, null);  // clear beDegree[d]
                link(y, x); // add y as a child of x
                d++;  // x has got an additional child -> repeat the loop
            }
            byDegree.set(d, x);
        }
        for (Node<T> x : byDegree) { // build new root ring
            if (x != null) {
                addRoot(x);
            }
        }
    }

    /**
     * Remove x from parent's childrens list
     */
    private void cut(Node<T> x, Node<T> parent) {
        if (parent.child == x) {
            parent.child = x.right == x ? null : x.right;  // if x was the only child, parent gets no children
        }
        detach(x);  // detach x from ring
        parent.degree--;
        addRoot(x); // add x to the root ring
    }

    /**
     * Cascading cut - used after cut to decide wheter parent who lost a child needs to be cut as well
     */
    private void cascadingCut(Node<T> x) {
        while (x.parent != null) { // go up the tree
            Node<T> p = x.parent;
            if (!x.mark) {  // if x is not marked - mark it
                x.mark = true;
                return;
            }
            cut(x, p);  // otherwise cut it and serve it's parent
            x = p;
        }
    }

    /**
     * Decrease key of a node, eventually move the node to the ring
     */
    @Override
    public void decreaseKey(Handle<T> h, T newKey) {
        Objects.requireNonNull(newKey);
        Node<T> x = (Node<T>) checked(h);
        if (newKey.compareTo(x.key) > 0) {
            throw new IllegalArgumentException("key increased");
        }
        x.key = newKey;
        Node<T> p = x.parent;
        if (p != null && x.key.compareTo(p.key) < 0) {
            cut(x, p);
            cascadingCut(p);
        }
        if (x.key.compareTo(min.key) < 0) {
            min = x;
        }
    }

    /**
     * Remove entry
     */
    @Override
    protected T removeEntry(Entry<T> entry) {
        Node<T> x = (Node<T>) entry;
        // Generic deletion without inventing a -infinity value for T.
        if (x.parent != null) {
            Node<T> p = x.parent;
            cut(x, p);
            cascadingCut(p);
        }
        min = x;
        return poll(); // Removing this designated root leaves all other trees valid.
    }

    /**
     * Merges the other queue with this
     */
    @Override
    public void meld(HandlePriorityQueue<T> donor) {
        if (donor == this || !(donor instanceof FibonacciHeapQueue<?>)) {
            throw new IllegalArgumentException("need a different FibonacciHeapQueue");
        }
        FibonacciHeapQueue<T> other = (FibonacciHeapQueue<T>) donor;
        int newSize = Math.addExact(n, other.n);  // safe n+other.n
        if (min == null) {
            min = other.min;
        } else if (other.min != null) {
            Node<T> aNext = min.right, bLast = other.min.left;
            min.right = other.min;
            other.min.left = min;
            bLast.right = aNext;
            aNext.left = bLast;
            if (other.min.key.compareTo(min.key) < 0) {
                min = other.min;
            }
        }
        n = newSize;
        other.min = null;
        other.n = 0;
        other.epoch = new Object();
    }

    /**
     * Returns a List of all nodes (unordered) 
     */
    @Override
    protected List<Node<T>> entries() {
        List<Node<T>> result = new ArrayList<>(n);
        ArrayDeque<Node<T>> todo = new ArrayDeque<>(ring(min));
        while (!todo.isEmpty()) {
            Node<T> x = todo.removeLast();
            result.add(x);
            for (Node<T> c : ring(x.child)) {
                todo.addLast(c);
            }
        }
        return result;
    }

    /**
     * Removes everithing
     */
    @Override
    public void clear() {
        for (Node<T> x : entries()) {
            x.alive = false;
            x.parent = x.child = null;
            x.left = x.right = x;
            x.degree = 0;
            x.mark = false;
        }
        min = null;
        n = 0;
        epoch = new Object();
    }

    /**
     * Diagnostic procedure -- not to be used in normal operation
     */
    @Override
    public void checkInvariants() {
        if ((min == null) != (n == 0)) {
            throw new AssertionError("empty/min");
        }
        if (min == null) {
            return;
        }
        Set<Node<T>> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        ArrayDeque<Node<T>> todo = new ArrayDeque<>();
        // Explicit ring bounds make broken cycles fail instead of looping forever.
        Node<T> r = min;
        int roots = 0;
        do {
            if (++roots > n || r.parent != null || r.mark) {
                throw new AssertionError("root");
            }
            todo.add(r);
            r = r.right;
        } while (r != min);
        while (!todo.isEmpty()) {
            Node<T> x = todo.removeLast();
            if (!seen.add(x) || !x.alive || x.left.right != x || x.right.left != x) {
                throw new AssertionError("links/liveness");
            }
            if (min.key.compareTo(x.key) > 0) {
                throw new AssertionError("minimum");
            }
            int degree = 0;
            if (x.child != null) {
                Node<T> c = x.child;
                do {
                    if (++degree > n || c.parent != x || x.key.compareTo(c.key) > 0) {
                        throw new AssertionError("child/order");
                    }
                    todo.add(c);
                    c = c.right;
                } while (c != x.child);
            }
            if (degree != x.degree) {
                throw new AssertionError("degree");
            }
        }
        if (seen.size() != n) {
            throw new AssertionError("size");
        }
    }
}
