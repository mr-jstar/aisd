package kompresja;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Random;

/**
 *
 * @author jstar
 *
 * Uruchomienie nie wymaga opcji -ea ani biblioteki JUnit.
 */
public class Demo {

    private static int count;

    private static void equal(byte[] expected, byte[] actual, String algorithm) {
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError(algorithm);
        }
    }

    private static void test(byte[] data) {
        equal(data, Huffman_idea.decode(Huffman_idea.encode(data)), "Huffman");
        equal(data, LZW_idea.decode(LZW_idea.encode(data)), "LZW");
        equal(data, BurrowsWheeler.decode(BurrowsWheeler.encode(data)), "BWT");
        equal(data, MTF.decode(MTF.encode(data)), "MTF");
        BurrowsWheeler.Encoded bwt = BurrowsWheeler.encode(data);
        byte[] column = MTF.decode(MTF.encode(bwt.lastColumn));
        equal(data, BurrowsWheeler.decode(
                new BurrowsWheeler.Encoded(column, bwt.primaryIndex)), "BWT -> MTF");
        count++;
    }

    public static void main(String[] args) {
        for (String s : new String[]{"", "A", "AAAAAAA", "ABABABA", "BANANA$",
            "Zażółć gęślą jaźń — 🐈"}) {
            test(s.getBytes(StandardCharsets.UTF_8));
        }
        byte[] alphabet = new byte[256];
        for (int i = 0; i < 256; i++) {
            alphabet[i] = (byte) i;
        }
        test(alphabet);
        // Wszystkie ciągi binarne długości 0..8: także rotacje okresowe.
        for (int n = 0; n <= 8; n++) {
            for (int mask = 0; mask < (1 << n); mask++) {
                byte[] data = new byte[n];
                for (int i = 0; i < n; i++) {
                    data[i] = (byte) ((mask >> i) & 1);
                }
                test(data);
            }
        }
        Random random = new Random(12345);
        for (int k = 0; k < 100; k++) {
            byte[] data = new byte[random.nextInt(100)];
            random.nextBytes(data);
            test(data);
        }
        Huffman_idea.Encoded h = Huffman_idea.encode("AAAAAAAABBBBCCDD".getBytes(StandardCharsets.UTF_8));
        if (h.bits.length() != 28) {
            throw new AssertionError("Huffman: 28 bitów");
        }
        if (!Arrays.equals(LZW_idea.encode("ABABABA".getBytes(StandardCharsets.UTF_8)),
                new int[]{65, 66, 256, 258})) {
            throw new AssertionError("Kody LZW");
        }
        BurrowsWheeler.Encoded b = BurrowsWheeler.encode("BANANA$".getBytes(StandardCharsets.UTF_8));
        equal("ANNB$AA".getBytes(StandardCharsets.UTF_8), b.lastColumn, "Kolumna BWT");
        if (b.primaryIndex != 4) {
            throw new AssertionError("Indeks BWT");
        }
        System.out.println("OK: " + count + " wejść dla każdego z czterech algorytmów.");
    }
}
