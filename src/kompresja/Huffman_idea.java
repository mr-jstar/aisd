package kompresja;

import java.util.Comparator;
import java.util.PriorityQueue;

/**
 *
 * @author jstar
 */
/**
 * Dydaktyczny Huffman dla bajtów. Bity zapisujemy jako napis, nie pakujemy ich.
 *
 *
 */
public class Huffman_idea {

    private static class Node {

        int symbol, frequency, smallestSymbol;
        Node left, right;

        Node(int symbol, int frequency) {
            this.symbol = symbol;
            this.frequency = frequency;
            smallestSymbol = symbol;
        }

        Node(Node left, Node right) {
            this.left = left;
            this.right = right;
            frequency = left.frequency + right.frequency;
            smallestSymbol = Math.min(left.smallestSymbol, right.smallestSymbol);
        }

        boolean isLeaf() {
            return left == null;
        }
    }

    /**
     * Częstości są metadanymi niezbędnymi do odtworzenia drzewa.
     */
    public static class Encoded {

        public final int[] frequencies;
        public final String bits;

        private Encoded(int[] frequencies, String bits) {
            this.frequencies = frequencies;
            this.bits = bits;
        }
    }

    private static Node buildTree(int[] frequencies) {
        // Drugie kryterium zapewnia identyczne drzewo przy remisach.
        PriorityQueue<Node> queue = new PriorityQueue<>(
                Comparator.comparingInt((Node n) -> n.frequency)
                        .thenComparingInt(n -> n.smallestSymbol));
        for (int s = 0; s < 256; s++) {
            if (frequencies[s] > 0) {
                queue.add(new Node(s, frequencies[s]));
            }
        }
        while (queue.size() > 1) {
            Node left = queue.remove();
            Node right = queue.remove();
            queue.add(new Node(left, right));
        }
        return queue.poll(); // null dla pustego wejścia
    }

    private static void buildCodes(Node node, String prefix, String[] codes) {
        if (node.isLeaf()) {
            codes[node.symbol] = prefix.isEmpty() ? "0" : prefix;
        } else {
            buildCodes(node.left, prefix + "0", codes);
            buildCodes(node.right, prefix + "1", codes);
        }
    }

    public static Encoded encode(byte[] input) {
        int[] frequencies = new int[256];
        for (byte b : input) {
            frequencies[b & 255]++;
        }
        Node root = buildTree(frequencies);
        if (root == null) {
            return new Encoded(frequencies, "");
        }
        String[] codes = new String[256];
        buildCodes(root, "", codes);
        StringBuilder bits = new StringBuilder();
        for (byte b : input) {
            bits.append(codes[b & 255]);
        }
        return new Encoded(frequencies, bits.toString());
    }

    public static byte[] decode(Encoded encoded) {
        Node root = buildTree(encoded.frequencies);
        if (root == null) {
            return new byte[0];
        }
        byte[] output = new byte[root.frequency];
        if (root.isLeaf()) {
            java.util.Arrays.fill(output, (byte) root.symbol);
            return output;
        }
        Node node = root;
        int position = 0;
        for (int i = 0; i < encoded.bits.length(); i++) {
            node = encoded.bits.charAt(i) == '0' ? node.left : node.right;
            if (node.isLeaf()) {
                output[position++] = (byte) node.symbol;
                node = root;
            }
        }
        return output;
    }

    public static void main(String[] args) {
        byte[] data = "AAAAAAAABBBBCCDD".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        Encoded result = encode(data);
        System.out.println("Bity: " + result.bits);
        System.out.println("Liczba bitów: " + result.bits.length());
        System.out.println(new String(decode(result), java.nio.charset.StandardCharsets.UTF_8));
    }
}
