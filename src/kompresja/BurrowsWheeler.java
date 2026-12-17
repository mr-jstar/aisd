package kompresja;

import java.util.Arrays;

/**
 *
 * @author jstar
 */
/**
 * Wersja dydaktyczna: sortowanie rotacji, dekodowanie przez odbudowę tabeli.
 */
public class BurrowsWheeler {

    public static class Encoded {

        public final byte[] lastColumn;
        public final int primaryIndex;

        public Encoded(byte[] lastColumn, int primaryIndex) {
            this.lastColumn = lastColumn;
            this.primaryIndex = primaryIndex;
        }
    }

    public static Encoded encode(byte[] input) {
        int n = input.length;
        if (n == 0) {
            return new Encoded(new byte[0], 0);
        }
        Integer[] starts = new Integer[n];
        for (int i = 0; i < n; i++) {
            starts[i] = i;
        }
        // Przechowujemy indeksy początków rotacji zamiast kopii całych wierszy.
        Arrays.sort(starts, (a, b) -> {
            for (int k = 0; k < n; k++) {
                int x = input[(a + k) % n] & 255;
                int y = input[(b + k) % n] & 255;
                if (x != y) {
                    return Integer.compare(x, y);
                }
            }
            return 0;
        });
        byte[] last = new byte[n];
        int primary = 0;
        for (int row = 0; row < n; row++) {
            last[row] = input[(starts[row] + n - 1) % n];
            if (starts[row] == 0) {
                primary = row;
            }
        }
        return new Encoded(last, primary);
    }

    public static byte[] decode(Encoded encoded) {
        int n = encoded.lastColumn.length;
        if (n == 0) {
            return new byte[0];
        }
        String[] rows = new String[n];
        Arrays.fill(rows, "");
        for (int step = 0; step < n; step++) {
            for (int row = 0; row < n; row++) {
                char symbol = (char) (encoded.lastColumn[row] & 255);
                rows[row] = symbol + rows[row];
            }
            Arrays.sort(rows);
        }
        String original = rows[encoded.primaryIndex];
        byte[] result = new byte[n];
        for (int i = 0; i < n; i++) {
            result[i] = (byte) original.charAt(i);
        }
        return result;
    }

    public static void main(String[] args) {
        byte[] data = "BANANA$".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        Encoded result = encode(data);
        System.out.println("Ostatnia kolumna: " + new String(result.lastColumn,
                java.nio.charset.StandardCharsets.UTF_8));
        System.out.println("Indeks oryginalnego wiersza: " + result.primaryIndex);
        System.out.println(new String(decode(result), java.nio.charset.StandardCharsets.UTF_8));
    }
}
