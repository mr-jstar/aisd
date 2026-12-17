package bst;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

/**
 * Drzewo 2-3: zbior unikalnych kluczy int, takze MIN_VALUE i MAX_VALUE. Wezel
 * ma 1 albo 2 klucze; wewnetrzny ma odpowiednio 2 albo 3 dzieci. Wszystkie
 * liscie leza na tym samym poziomie. Puste drzewo: root == null. Chwilowo
 * podczas naprawy dopuszczamy 3 klucze (nadmiar) albo 0 (niedomiar).
 * add/remove/contains: O(log n). toList/checkInvariants: O(n). Listy w wezle
 * maja staly maksymalny rozmiar; ich przesuwanie kosztuje O(1). Metody
 * algorytmu sa instancyjne; static dotyczy klas pomocniczych i testow.
 */
public final class Tree23 {

    public void add(int key) {
        if (root == null) {
            root = new Node();
            root.keys.add(key);
            size = 1;
            return;
        }
        // Osobne szukanie upraszcza obsluge duplikatow. Nadal O(log n).
        if (contains(key)) {
            return;
        }
        Split split = insert(root, key);
        if (split != null) {
            // Jedyny przypadek zwiekszenia wysokosci drzewa.
            root = new Node();
            root.keys.add(split.middle);
            root.children.add(split.left);
            root.children.add(split.right);
        }
        size++;
    }

    public void remove(int key) {
        if (root == null || !contains(key)) {
            return;
        }
        erase(root, key);
        size--;
        if (root.keys.isEmpty()) {
            // Pusty korzen: jedyne dziecko przejmuje jego role.
            // Gdy korzen byl lisciem, drzewo staje sie puste.
            root = root.isLeaf() ? null : root.children.get(0);
        }
    }

    public boolean contains(int key) {
        Node node = root;
        while (node != null) {
            int i = position(node, key);
            if (i < node.keys.size() && node.keys.get(i) == key) {
                return true;
            }
            node = node.isLeaf() ? null : node.children.get(i);
        }
        return false;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
    
    public List<Integer> toList() {
        List<Integer> result = new ArrayList<>();
        if (root != null) {
            inorder(root, result);
        }
        return result;
    }

    private static final class Node {

        final List<Integer> keys = new ArrayList<>(3);
        final List<Node> children = new ArrayList<>(4);

        boolean isLeaf() {
            return children.isEmpty();
        }
    }

    private static final class Split {

        final int middle;
        final Node left, right;

        Split(int middle, Node left, Node right) {
            this.middle = middle;
            this.left = left;
            this.right = right;
        }
    }

    private Node root;
    private int size;

    // Pierwszy klucz >= key, a zarazem indeks dziecka dla dalszego szukania.
    private int position(Node node, int key) {
        int i = 0;
        while (i < node.keys.size() && node.keys.get(i) < key) {
            i++;
        }
        return i;
    }

    // null oznacza brak podzialu; Split przekazuje podzial do rodzica.
    private Split insert(Node node, int key) {
        int i = position(node, key);
        if (node.isLeaf()) {
            node.keys.add(i, key);
        } else {
            Split split = insert(node.children.get(i), key);
            if (split != null) {
                node.keys.add(i, split.middle);
                node.children.set(i, split.left);
                node.children.add(i + 1, split.right);
            }
        }
        if (node.keys.size() <= 2) {
            return null;
        }
        // [a,b,c] -> [a], b do rodzica, [c]. Dzieci dzielimy po dwa.
        Node left = new Node(), right = new Node();
        left.keys.add(node.keys.get(0));
        right.keys.add(node.keys.get(2));
        if (!node.isLeaf()) {
            left.children.addAll(node.children.subList(0, 2));
            right.children.addAll(node.children.subList(2, 4));
        }
        return new Split(node.keys.get(1), left, right);
    }

    // Klucz istnieje. Niedomiar jest naprawiany przy powrocie z rekurencji.
    private void erase(Node node, int key) {
        int i = position(node, key);
        if (node.isLeaf()) {
            node.keys.remove(i);
            return;
        }
        if (i < node.keys.size() && node.keys.get(i) == key) {
            // Klucz wewnetrzny zastepujemy nastepnikiem z prawego poddrzewa.
            Node successor = node.children.get(i + 1);
            while (!successor.isLeaf()) {
                successor = successor.children.get(0);
            }
            int replacement = successor.keys.get(0);
            node.keys.set(i, replacement);
            erase(node.children.get(i + 1), replacement);
            repairUnderflow(node, i + 1);
        } else {
            erase(node.children.get(i), key);
            repairUnderflow(node, i);
        }
    }

    private void repairUnderflow(Node parent, int i) {
        Node node = parent.children.get(i);
        if (!node.keys.isEmpty()) {
            return;
        }
        Node left = i > 0 ? parent.children.get(i - 1) : null;
        Node right = i + 1 < parent.children.size() ? parent.children.get(i + 1) : null;

        if (left != null && left.keys.size() == 2) {
            // Pozyczka od lewego brata PRZEZ rodzica:
            // separator schodzi, najwiekszy klucz brata wchodzi na jego miejsce.
            node.keys.add(parent.keys.get(i - 1));
            parent.keys.set(i - 1, left.keys.remove(1));
            if (!left.isLeaf()) {
                node.children.add(0, left.children.remove(left.children.size() - 1));
            }
        } else if (right != null && right.keys.size() == 2) {
            // Symetryczna pozyczka od prawego brata.
            node.keys.add(parent.keys.get(i));
            parent.keys.set(i, right.keys.remove(0));
            if (!right.isLeaf()) {
                node.children.add(right.children.remove(0));
            }
        } else if (left != null) {
            // Bracia maja tylko po jednym kluczu: scalamy z lewym bratem.
            // Jeden klucz brata + separator + zero kluczy node = dwa klucze.
            left.keys.add(parent.keys.remove(i - 1));
            left.children.addAll(node.children);
            parent.children.remove(i);
        } else {
            // Brak lewego brata: scalamy z prawym.
            node.keys.add(parent.keys.remove(i));
            node.keys.addAll(right.keys);
            node.children.addAll(right.children);
            parent.children.remove(i + 1);
        }
        // Scalenie moglo oproznic parent. Jego rodzic naprawi go poziom wyzej.
    }

    private void inorder(Node node, List<Integer> result) {
        for (int i = 0; i < node.keys.size(); i++) {
            if (!node.isLeaf()) {
                inorder(node.children.get(i), result);
            }
            result.add(node.keys.get(i));
        }
        if (!node.isLeaf()) {
            inorder(node.children.get(node.keys.size()), result);
        }
    }

    /**
     * Diagnostyka: porzadek, liczba kluczy/dzieci, poziom lisci i rozmiar.
     */
    public void checkInvariants() {
        if (root == null) {
            require(size == 0, "empty size");
            return;
        }
        Set<Node> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        int[] leafDepth = {-1};
        int counted = check(root, Long.MIN_VALUE, Long.MAX_VALUE, 0, leafDepth, visited);
        require(counted == size, "size");
    }

    private int check(Node node, long lo, long hi, int depth,
            int[] leafDepth, Set<Node> visited) {
        require(node != null && visited.add(node), "null/cycle/shared node");
        int n = node.keys.size();
        require(n == 1 || n == 2, "number of keys");
        long previous = lo;
        for (int key : node.keys) {
            require(previous < key && key < hi, "key order/range");
            previous = key;
        }
        if (node.isLeaf()) {
            if (leafDepth[0] == -1) {
                leafDepth[0] = depth;
            }
            require(leafDepth[0] == depth, "different leaf depths");
            return n;
        }
        require(node.children.size() == n + 1, "number of children");
        int count = n;
        for (int i = 0; i <= n; i++) {
            long lower = i == 0 ? lo : node.keys.get(i - 1);
            long upper = i == n ? hi : node.keys.get(i);
            count += check(node.children.get(i), lower, upper, depth + 1, leafDepth, visited);
        }
        return count;
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message); // nie wymaga -ea
        }
    }

    private static void verify(Tree23 tree, TreeSet<Integer> reference) {
        tree.checkInvariants();
        require(tree.size() == reference.size(), "reference size");
        require(tree.isEmpty() == reference.isEmpty(), "reference empty");
        require(tree.toList().equals(new ArrayList<>(reference)), "reference keys");
        for (int key : reference) {
            require(tree.contains(key), "contains");
        }
    }

    public static void main(String[] args) {
        Tree23 tree = new Tree23();
        TreeSet<Integer> ref = new TreeSet<>();
        verify(tree, ref);
        int[] special = {0, Integer.MIN_VALUE, Integer.MAX_VALUE, -1, 1};
        for (int key : special) {
            tree.add(key);
            ref.add(key);
            verify(tree, ref);
            tree.add(key);
            verify(tree, ref);
        }
        for (int key : special) {
            tree.remove(key);
            ref.remove(key);
            verify(tree, ref);
            tree.remove(key);
            verify(tree, ref);
        }
        // Rosnace/malejace wstawianie i usuwanie w obu kierunkach.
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
        System.out.println("Tree23 Java: OK (30000 mixed operations + edge cases)");
    }
}
