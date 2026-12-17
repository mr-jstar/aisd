package bst;

import java.util.Random;
import java.util.TreeSet;

public final class AVL {

    public void add(int key) {
        root = insert(root, key);
        size++;
    }

    public void remove(int key) {
        root = erase(root, key);
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean contains(int key) {
        Node t = root;
        while (t != null && t.key != key) {
            t = key < t.key ? t.left : t.right;
        }
        return t != null;
    }

    static final class Node {

        int key, height = 0;
        Node left, right;

        Node(int key) {
            this.key = key;
        }
    }

    private Node root;
    private int size;

    static int h(Node t) {
        return t == null ? -1 : t.height;
    }

    static int bf(Node t) {
        return h(t.left) - h(t.right);
    }

    static void update(Node t) {
        t.height = 1 + Math.max(h(t.left), h(t.right));
    }

    static Node rotateRight(Node y) {
        Node x = y.left;
        Node beta = x.right;
        x.right = y;
        y.left = beta;
        update(y);
        update(x);
        return x;
    }

    static Node rotateLeft(Node x) {
        Node y = x.right;
        Node beta = y.left;
        y.left = x;
        x.right = beta;
        update(x);
        update(y);
        return y;
    }

    static Node balance(Node t) {
        if (t == null) {
            return null;
        }
        update(t);
        if (bf(t) > 1) {
            if (bf(t.left) < 0) {
                t.left = rotateLeft(t.left);
            }
            return rotateRight(t);
        }
        if (bf(t) < -1) {
            if (bf(t.right) > 0) {
                t.right = rotateRight(t.right);
            }
            return rotateLeft(t);
        }
        return t;
    }

    static Node insert(Node t, int key) {
        if (t == null) {
            return new Node(key);
        }
        if (key < t.key) {
            t.left = insert(t.left, key);
        } else if (key > t.key) {
            t.right = insert(t.right, key);
        } else {
            return t;
        }
        return balance(t);
    }

    private Node erase(Node t, int key) {
        if (t == null) {
            return null;
        }
        if (key < t.key) {
            t.left = erase(t.left, key);
        } else if (key > t.key) {
            t.right = erase(t.right, key);
        } else {
            size--;
            if (t.left == null) {
                return t.right;
            }
            if (t.right == null) {
                return t.left;
            }
            Node s = t.right;
            while (s.left != null) {
                s = s.left;
            }
            t.key = s.key;
            t.right = erase(t.right, s.key);
        }
        return balance(t);
    }

    static int check(Node t, long lo, long hi) {
        if (t == null) {
            return -1;
        }
        if (t.key <= lo || t.key >= hi) {
            throw new AssertionError("order");
        }
        int l = check(t.left, lo, t.key), r = check(t.right, t.key, hi);
        if (Math.abs(l - r) > 1 || t.height != 1 + Math.max(l, r)) {
            throw new AssertionError("balance/height");
        }
        return t.height;
    }

    static int count(Node t) {
        return t == null ? 0 : 1 + count(t.left) + count(t.right);
    }

    public static void main(String[] args) {
        AVL a = new AVL();
        TreeSet<Integer> ref = new TreeSet<>();
        Random r = new Random(19);
        for (int j = 0; j < 10000; j++) {
            int k = r.nextInt(501);
            if (r.nextBoolean()) {
                a.add(k);
                ref.add(k);
            } else {
                a.remove(k);
                ref.remove(k);
            }
            check(a.root, Long.MIN_VALUE, Long.MAX_VALUE);
            if (count(a.root) != ref.size()) {
                throw new AssertionError("size");
            }
            for (int i = 0; i < 501; i++) {
                if (a.contains(i) != ref.contains(i)) {
                    throw new AssertionError("content");
                }
            }
        }
        for (int k : new TreeSet<>(ref)) {
            a.remove(k);
        }
        if (a.root != null) {
            throw new AssertionError("empty");
        }
        System.out.println("AVL Java: OK (10000 mixed operations)");
    }
}
