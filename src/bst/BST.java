package bst;

import java.util.Random;
import java.util.TreeSet;

public final class BST {

    public void add(int key) {
        root = insert(root, key);
    }

    public void remove(int key) {
        root = erase(root, key);
    }

    public boolean contains(int key) {
        Node t = root;
        while (t != null && t.key != key) {
            t = key < t.key ? t.left : t.right;
        }
        return t != null;
    }

    static final class Node {

        int key;
        Node left, right;

        Node(int key) {
            this.key = key;
        }
    }
    private Node root;

    static Node insert(Node t, int key) {
        if (t == null) {
            return new Node(key);
        }
        if (key < t.key) {
            t.left = insert(t.left, key);
        } else if (key > t.key) {
            t.right = insert(t.right, key);
        }
        return t;
    }

    static Node minimum(Node t) {
        while (t.left != null) {
            t = t.left;
        }
        return t;
    }

    static Node erase(Node t, int key) {
        if (t == null) {
            return null;
        }
        if (key < t.key) {
            t.left = erase(t.left, key);
        } else if (key > t.key) {
            t.right = erase(t.right, key);
        } else {
            if (t.left == null) {
                return t.right;
            }
            if (t.right == null) {
                return t.left;
            }
            Node s = minimum(t.right);
            t.key = s.key;
            t.right = erase(t.right, s.key);
        }
        return t;
    }

    static boolean valid(Node t, long lo, long hi) {
        return t == null || (lo < t.key && t.key < hi
                && valid(t.left, lo, t.key)
                && valid(t.right, t.key, hi));
    }

    static int count(Node t) {
        return t == null ? 0 : 1 + count(t.left) + count(t.right);
    }

    public static void main(String[] args) {
        BST t = new BST();
        TreeSet<Integer> ref = new TreeSet<>();
        int[] keys = {40, 20, 60, 10, 30, 50, 70, 55, Integer.MIN_VALUE, Integer.MAX_VALUE};
        for (int k : keys) {
            t.add(k);
            ref.add(k);
        }
        t.add(40);
        t.remove(40);
        ref.remove(40);
        if (!valid(t.root, Long.MIN_VALUE, Long.MAX_VALUE) || count(t.root) != ref.size()) {
            throw new AssertionError("initial deletion");
        }
        Random r = new Random(1234567);
        for (int j = 0; j < 5000; j++) {
            int k = r.nextInt(101);
            if (r.nextBoolean()) {
                t.add(k);
                ref.add(k);
            } else {
                t.remove(k);
                ref.remove(k);
            }
            if (!valid(t.root, Long.MIN_VALUE, Long.MAX_VALUE) || count(t.root) != ref.size()) {
                throw new AssertionError("structure");
            }
            for (int i = 0; i < 101; i++) {
                if (t.contains(i) != ref.contains(i)) {
                    throw new AssertionError("content");
                }
            }
        }
        for (int k : new TreeSet<>(ref)) {
            t.remove(k);
        }
        if (t.root != null) {
            throw new AssertionError("empty");
        }
        System.out.println("BST Java: OK (5000 mixed operations)");
    }
}
