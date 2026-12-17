package bst;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

/**
 * Klasyczne drzewo czerwono-czarne (nie LLRB), przechowujace unikalne int. API
 * add/remove/contains jest zgodne z przykladem AVL.java. Duplikat i usuniecie
 * nieobecnego klucza nie zmieniaja drzewa. Operacje slownika: O(log n);
 * toList/checkInvariants: O(n). Implementacja dydaktyczna, bez synchronizacji
 * wielowatkowej. Kompilacja: javac RBT.java Test: java RBT
 */
public final class RBT {

    public void add(int key) {
        Node parent = NIL, x = root;
        while (x != NIL) {
            parent = x;
            if (key == x.key) {
                return;
            }
            x = key < x.key ? x.left : x.right;
        }
        Node z = new Node(key, RED);
        z.left = z.right = NIL;
        z.parent = parent;
        if (parent == NIL) {
            root = z;
        } else if (key < parent.key) {
            parent.left = z;
        } else {
            parent.right = z;
        }
        size++;
        insertFixup(z);
    }

    public void remove(int key) {
        Node z = find(key);
        if (z == NIL) {
            return;
        }
        Node y = z, x;
        boolean removedColor = y.color;
        if (z.left == NIL) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == NIL) {
            x = z.left;
            transplant(z, z.left);
        } else {
            // Nastepnik jest przenoszony w miejsce z, wraz z polaczeniami.
            y = minimum(z.right);
            removedColor = y.color; // kolor z jego STAREGO polozenia
            x = y.right;
            if (y.parent == z) {
                x.parent = y; // niezbedne rowniez, gdy x == NIL
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }
        size--;
        if (removedColor == BLACK) {
            deleteFixup(x);
        }
        // Tymczasowy rodzic NIL byl potrzebny tylko podczas naprawy.
        NIL.parent = NIL;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean contains(int key) {
        return find(key) != NIL;
    }

    private static final boolean RED = true, BLACK = false;

    private static final class Node {

        int key;
        boolean color;
        Node left, right, parent;

        Node(int key, boolean color) {
            this.key = key;
            this.color = color;
        }
    }

    // Jeden czarny wartownik zamiast wszystkich brakujacych dzieci.
    // Jego key nie ma znaczenia; moze wystepowac tez jako zwykly klucz.
    private final Node NIL = new Node(0, BLACK);
    private Node root;
    private int size;

    public RBT() {
        NIL.left = NIL.right = NIL.parent = NIL;
        root = NIL;
    }

    private Node find(int key) {
        Node x = root;
        while (x != NIL && x.key != key) {
            x = key < x.key ? x.left : x.right;
        }
        return x;
    }

    // Rotacje zmieniaja polaczenia i ewentualnie root; nie zmieniaja kolorow.
    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != NIL) {
            y.left.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == NIL) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        if (x.right != NIL) {
            x.right.parent = y;
        }
        x.parent = y.parent;
        if (y.parent == NIL) {
            root = x;
        } else if (y == y.parent.left) {
            y.parent.left = x;
        } else {
            y.parent.right = x;
        }
        x.right = y;
        y.parent = x;
    }

    private void insertFixup(Node z) {
        while (z.parent.color == RED) {
            if (z.parent == z.parent.parent.left) {
                Node uncle = z.parent.parent.right;
                if (uncle.color == RED) {
                    // Czerwony wuj: zmiana kolorow; konflikt wedruje w gore.
                    z.parent.color = BLACK;
                    uncle.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        // Trojkat LR -> linia LL.
                        z = z.parent;
                        rotateLeft(z);
                    }
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rotateRight(z.parent.parent);
                }
            } else {
                // Lustrzane przypadki: zamieniamy left/right.
                Node uncle = z.parent.parent.left;
                if (uncle.color == RED) {
                    z.parent.color = BLACK;
                    uncle.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rotateLeft(z.parent.parent);
                }
            }
        }
        root.color = BLACK;
    }

    private Node minimum(Node x) {
        while (x.left != NIL) {
            x = x.left;
        }
        return x;
    }

    // Zastepuje poddrzewo u poddrzewem v. Ustawia parent TAKZE dla NIL:
    // deleteFixup potrzebuje rodzica brakujacego dziecka z deficytem czerni.
    private void transplant(Node u, Node v) {
        if (u.parent == NIL) {
            root = v;
        } else if (u == u.parent.left) {
            u.parent.left = v;
        } else {
            u.parent.right = v;
        }
        v.parent = u.parent;
    }

    private void deleteFixup(Node x) {
        // Deficyt czerni jest stanem algorytmu, nie trzecim kolorem wezla.
        while (x != root && x.color == BLACK) {
            if (x == x.parent.left) {
                Node w = x.parent.right; // brat
                if (w.color == RED) {
                    // 1. Czerwony brat -> czarny brat.
                    w.color = BLACK;
                    x.parent.color = RED;
                    rotateLeft(x.parent);
                    w = x.parent.right;
                }
                if (w.left.color == BLACK && w.right.color == BLACK) {
                    // 2. Obaj bratankowie czarni: deficyt przechodzi do ojca.
                    w.color = RED;
                    x = x.parent;
                } else {
                    if (w.right.color == BLACK) {
                        // 3. Bliski czerwony, daleki czarny -> przypadek 4.
                        w.left.color = BLACK;
                        w.color = RED;
                        rotateRight(w);
                        w = x.parent.right;
                    }
                    // 4. Daleki bratanek czerwony: usuwamy deficyt.
                    w.color = x.parent.color;
                    x.parent.color = BLACK;
                    w.right.color = BLACK;
                    rotateLeft(x.parent);
                    x = root;
                }
            } else {
                // Dokladnie te same cztery przypadki w odbiciu lustrzanym.
                Node w = x.parent.left;
                if (w.color == RED) {
                    w.color = BLACK;
                    x.parent.color = RED;
                    rotateRight(x.parent);
                    w = x.parent.left;
                }
                if (w.right.color == BLACK && w.left.color == BLACK) {
                    w.color = RED;
                    x = x.parent;
                } else {
                    if (w.left.color == BLACK) {
                        w.right.color = BLACK;
                        w.color = RED;
                        rotateLeft(w);
                        w = x.parent.left;
                    }
                    w.color = x.parent.color;
                    x.parent.color = BLACK;
                    w.left.color = BLACK;
                    rotateRight(x.parent);
                    x = root;
                }
            }
        }
        x.color = BLACK; // czerwony x pochlania deficyt; korzen tez jest czarny
    }

    /**
     * Uporzadkowana kopia kluczy, niezalezna od pozniejszych zmian drzewa.
     */
    public List<Integer> toList() {
        List<Integer> result = new ArrayList<>();
        inorder(root, result);
        return result;
    }

    private void inorder(Node x, List<Integer> result) {
        if (x == NIL) {
            return;
        }
        inorder(x.left, result);
        result.add(x.key);
        inorder(x.right, result);
    }

    /**
     * Diagnostyka O(n), nie jest czescia zwyklego add/remove.
     */
    public void checkInvariants() {
        require(NIL.color == BLACK, "NIL must be black");
        require(NIL.left == NIL && NIL.right == NIL && NIL.parent == NIL,
                "NIL links");
        require(root != null && root.parent == NIL, "root parent");
        require(root.color == BLACK, "root must be black");
        Set<Node> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        check(root, NIL, Long.MIN_VALUE, Long.MAX_VALUE, seen);
        require(seen.size() == size, "size");
    }

    // Zwraca liczbe czarnych wezlow od x WLACZNIE do NIL WLACZNIE.
    // To licznik pomocniczy: wykladowe bh(x) wyklucza sam wezel x.
    private int check(Node x, Node parent, long lo, long hi, Set<Node> seen) {
        require(x != null, "null instead of NIL");
        if (x == NIL) {
            return 1;
        }
        require(seen.add(x), "cycle or shared node");
        require(x.parent == parent, "parent link");
        require(lo < x.key && x.key < hi, "BST order");
        require(x.left != null && x.right != null, "null child");
        if (x.color == RED) {
            require(x.left.color == BLACK && x.right.color == BLACK,
                    "red parent and red child");
        }
        int left = check(x.left, x, lo, x.key, seen);
        int right = check(x.right, x, x.key, hi, seen);
        require(left == right, "unequal black heights");
        return left + (x.color == BLACK ? 1 : 0);
    }

    private static void require(boolean condition, String message) {
        // Dziala takze bez opcji JVM -ea.
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void verify(RBT tree, TreeSet<Integer> reference) {
        tree.checkInvariants();
        require(tree.size() == reference.size(), "reference size");
        require(tree.isEmpty() == reference.isEmpty(), "reference empty");
        require(tree.toList().equals(new ArrayList<>(reference)), "reference keys");
        for (int key : reference) {
            require(tree.contains(key), "contains");
        }
    }

    /**
     * Testy deterministyczne i losowe wzgledem java.util.TreeSet.
     */
    public static void main(String[] args) {
        RBT tree = new RBT();
        TreeSet<Integer> ref = new TreeSet<>();
        verify(tree, ref);
        int[] special = {0, Integer.MIN_VALUE, Integer.MAX_VALUE, -1, 1};
        for (int key : special) {
            tree.add(key);
            ref.add(key);
            verify(tree, ref);
            tree.add(key);
            verify(tree, ref); // duplikat
        }
        for (int key : special) {
            tree.remove(key);
            ref.remove(key);
            verify(tree, ref);
            tree.remove(key);
            verify(tree, ref); // nieobecny
        }
        // Rosnace i malejace ciagi, usuwanie w obu kierunkach.
        for (int variant = 0; variant < 4; variant++) {
            for (int i = 0; i < 300; i++) {
                int key = (variant & 1) == 0 ? i : 299 - i;
                tree.add(key);
                ref.add(key);
                verify(tree, ref);
            }
            for (int i = 0; i < 300; i++) {
                int key = (variant & 2) == 0 ? i : 299 - i;
                tree.remove(key);
                ref.remove(key);
                verify(tree, ref);
            }
        }
        for (int seed = 0; seed < 10; seed++) {
            Random random = new Random(seed);
            for (int i = 0; i < 3000; i++) {
                int key = random.nextInt(501) - 250;
                if (random.nextBoolean()) {
                    tree.add(key);
                    ref.add(key);
                } else {
                    tree.remove(key);
                    ref.remove(key);
                }
                verify(tree, ref);
                int query = random.nextInt();
                require(tree.contains(query) == ref.contains(query), "lookup");
            }
            List<Integer> remaining = new ArrayList<>(ref);
            Collections.shuffle(remaining, random);
            for (int key : remaining) {
                tree.remove(key);
                ref.remove(key);
                verify(tree, ref);
            }
        }
        System.out.println("RBT Java: OK (30000 mixed operations + edge cases)");
    }
}
