package kompresja;

import java.io.*;
import java.nio.file.*;
import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * Dydaktyczny Huffman dla plików. Nagłówek zawiera tablicę: symbol, długość
 * kodu, upakowany kod. Dane są ciągiem kodów upakowanych w bajtach.
 */
public class Huffman {

    private static class Node {

        int symbol = -1;
        int frequency;
        int smallestSymbol;

        Node left, right;

        // Pusty węzeł do odtwarzania drzewa z tablicy kodów.
        Node() {
        }

        Node(int symbol, int frequency) {
            this.symbol = symbol;
            this.frequency = frequency;
            smallestSymbol = symbol;
        }

        Node(Node left, Node right) {
            this.left = left;
            this.right = right;
            frequency = left.frequency + right.frequency;
            smallestSymbol
                    = Math.min(left.smallestSymbol, right.smallestSymbol);
        }

        boolean isLeaf() {
            return symbol >= 0;
        }
    }

    private static Node buildTree(int[] frequencies) {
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

        return queue.poll();
    }

    private static void buildCodes(
            Node node, String prefix, String[] codes) {

        if (node.isLeaf()) {
            codes[node.symbol] = prefix.isEmpty() ? "0" : prefix;
        } else {
            buildCodes(node.left, prefix + "0", codes);
            buildCodes(node.right, prefix + "1", codes);
        }
    }

    public static void compress(Path source, Path target)
            throws IOException {

        // Dydaktyczne uproszczenie: cały plik wejściowy w pamięci.
        byte[] data = Files.readAllBytes(source);

        int[] frequencies = new int[256];
        for (byte b : data) {
            frequencies[b & 0xFF]++;
        }

        String[] codes = new String[256];
        Node root = buildTree(frequencies);

        if (root != null) {
            buildCodes(root, "", codes);
        }

        int count = 0;
        for (String code : codes) {
            if (code != null) {
                count++;
            }
        }

        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(
                        Files.newOutputStream(target)))) {

            // Nagłówek.
            out.writeInt(data.length);
            out.writeShort(count);

            for (int symbol = 0; symbol < 256; symbol++) {
                if (codes[symbol] == null) {
                    continue;
                }

                out.writeByte(symbol);
                out.writeByte(codes[symbol].length());

                // Każdy kod nagłówka zajmuje całkowitą liczbę bajtów.
                BitWriter bits = new BitWriter(out);
                bits.write(codes[symbol]);
                bits.finish();
            }

            // Dane: kody kolejnych symboli bez wyrównywania między nimi.
            BitWriter bits = new BitWriter(out);

            for (byte b : data) {
                bits.write(codes[b & 0xFF]);
            }

            bits.finish();
        }
    }

    /**
     * Wstawia kod symbolu do drzewa dekodującego. 0 oznacza przejście w lewo, 1
     * — w prawo.
     */
    private static void addCode(
            Node root, int symbol, String code) throws IOException {

        Node node = root;

        for (int i = 0; i < code.length(); i++) {
            if (node.isLeaf()) {
                throw new IOException(
                        "Istniejący kod jest prefiksem nowego");
            }

            if (code.charAt(i) == '0') {
                if (node.left == null) {
                    node.left = new Node();
                }
                node = node.left;
            } else {
                if (node.right == null) {
                    node.right = new Node();
                }
                node = node.right;
            }
        }

        if (node.isLeaf() || node.left != null || node.right != null) {
            throw new IOException("Powtórzony kod lub konflikt prefiksów");
        }

        node.symbol = symbol;
    }

    public static void decompress(Path source, Path target)
            throws IOException {

        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(
                        Files.newInputStream(source)))) {

            int originalSize = in.readInt();
            int count = in.readUnsignedShort();

            if (originalSize < 0 || count > 256
                    || (originalSize == 0) != (count == 0)) {
                throw new IOException("Niepoprawny nagłówek");
            }

            Node root = new Node();
            boolean[] seen = new boolean[256];

            // Odczytaj tablicę kodów i zbuduj drzewo.
            for (int i = 0; i < count; i++) {
                int symbol = in.readUnsignedByte();
                int length = in.readUnsignedByte();

                if (length == 0 || seen[symbol]) {
                    throw new IOException(
                            "Niepoprawna długość lub powtórzony symbol");
                }

                seen[symbol] = true;

                BitReader bits = new BitReader(in);
                StringBuilder code = new StringBuilder();

                for (int j = 0; j < length; j++) {
                    code.append(bits.read() == 0 ? '0' : '1');
                }

                // Niewykorzystane bity ostatniego bajtu zostają
                // w obiekcie bits i są odrzucane wraz z nim.
                addCode(root, symbol, code.toString());
            }

            try (OutputStream out = new BufferedOutputStream(
                    Files.newOutputStream(target))) {

                BitReader bits = new BitReader(in);

                // Znamy liczbę symboli, więc nie dekodujemy dopełnienia.
                for (int i = 0; i < originalSize; i++) {
                    Node node = root;

                    while (!node.isLeaf()) {
                        node = bits.read() == 0
                                ? node.left : node.right;

                        if (node == null) {
                            throw new IOException(
                                    "Kod nie występuje w drzewie");
                        }
                    }

                    out.write(node.symbol);
                }
            }
        }
    }

    /**
     * Zapis bitów od najstarszego do najmłodszego. Nie zamyka strumienia, z
     * którego korzysta.
     */
    private static class BitWriter {

        private final OutputStream out;
        private int buffer;
        private int used;

        BitWriter(OutputStream out) {
            this.out = out;
        }

        void write(String code) throws IOException {
            for (int i = 0; i < code.length(); i++) {
                int bit = code.charAt(i) - '0';

                buffer = (buffer << 1) | bit;
                used++;

                if (used == 8) {
                    out.write(buffer);
                    buffer = 0;
                    used = 0;
                }
            }
        }

        void finish() throws IOException {
            if (used > 0) {
                // Zera dopełnienia zajmują najmłodsze bity.
                out.write(buffer << (8 - used));
                buffer = 0;
                used = 0;
            }
        }
    }

    /**
     * Odczyt bitów od najstarszego do najmłodszego.
     */
    private static class BitReader {

        private final InputStream in;
        private int buffer;
        private int remaining;

        BitReader(InputStream in) {
            this.in = in;
        }

        int read() throws IOException {
            if (remaining == 0) {
                buffer = in.read();

                if (buffer < 0) {
                    throw new EOFException("Urwany strumień bitów");
                }

                remaining = 8;
            }

            remaining--;
            return (buffer >>> remaining) & 1;
        }
    }

    public static void printCodeTable(Path source) throws IOException {
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(source)))) {

            int originalSize = in.readInt();
            int count = in.readUnsignedShort();

            if (originalSize < 0 || count > 256
                    || (originalSize == 0) != (count == 0)) {
                throw new IOException("Niepoprawny nagłówek");
            }

            System.out.println("Plik: " + source);
            System.out.println("Rozmiar oryginału: " + originalSize + " bajtów");
            System.out.println("Liczba kodów: " + count);
            System.out.println();

            System.out.printf("%5s  %4s  %-10s  %7s  %s%n",
                    "DEC", "HEX", "Symbol", "Długość", "Kod");

            boolean[] seen = new boolean[256];

            for (int i = 0; i < count; i++) {
                int symbol = in.readUnsignedByte();
                int length = in.readUnsignedByte();

                if (length == 0 || seen[symbol]) {
                    throw new IOException(
                            "Niepoprawna długość lub powtórzony symbol");
                }
                seen[symbol] = true;

                BitReader bits = new BitReader(in);
                StringBuilder code = new StringBuilder();

                for (int j = 0; j < length; j++) {
                    code.append(bits.read() == 0 ? '0' : '1');
                }

                // Pozostałe bity dopełnienia odrzucamy razem z BitReader.
                System.out.printf("%5d  %04X  %-10s  %7d  %s%n",
                        symbol, symbol, symbolLabel(symbol), length, code);
            }
        }
    }

    private static String symbolLabel(int symbol) {
        switch (symbol) {
            case 0:
                return "NUL";
            case 9:
                return "\\t";
            case 10:
                return "\\n";
            case 13:
                return "\\r";
            case 32:
                return "SPACJA";
            default:
                if (symbol >= 33 && symbol <= 126) {
                    return "'" + (char) symbol + "'";
                }
                return String.format("\\x%02X", symbol);
        }
    }

    public static void main(String[] args) throws IOException {
        if (args.length == 2 && args[0].equals("-t")) {
            Huffman.printCodeTable(Paths.get(args[1]));
            return;
        }

        if (args.length == 3 && (args[0].equals("-c") || args[0].equals("-d"))) {
            Path source = Paths.get(args[1]);
            Path target = Paths.get(args[2]);

            // Plik wynikowy musi być inny niż wejściowy.
            if (source.toAbsolutePath().normalize()
                    .equals(target.toAbsolutePath().normalize())
                    || (Files.exists(target) && Files.isSameFile(source, target))) {
                throw new IOException("Wejście i wyjście muszą być różnymi plikami");
            }

            if (args[0].equals("-c")) {
                compress(source, target);
            } else {
                decompress(source, target);
            }
            return;
        }

        System.out.println(
                "Kompresja:   java kompresja.Huffman -c <wejście> <wynik>");
        System.out.println(
                "Dekompresja: java kompresja.Huffman -d <wejście> <wynik>");
        System.out.println(
                "Kody:        java kompresja.Huffman -t <wejście>");
    }
}
