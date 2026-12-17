package hash;

/**
 *
 * @author jstar - https://github.com/aappleby/smhasher
 */
import java.nio.charset.StandardCharsets;

public class MurmurHash3 {

    private static final int C1 = 0xcc9e2d51;
    private static final int C2 = 0x1b873593;
    private static final int R1 = 15;
    private static final int R2 = 13;
    private static final int M = 5;
    private static final int N = 0xe6546b64;

    /**
     * Oblicza 32-bitowy skrót MurmurHash3 dla tablicy bajtów.
     *
     * @param data tablica bajtów wejściowych
     * @param seed ziarno (wartość początkowa) funkcji skrótu
     * @return 32-bitowy hash jako int
     */
    public static int hash32(byte[] data, int seed) {
        int hash = seed;
        final int length = data.length;
        final int nBlocks = length >> 2; // Dzielenie przez 4 (liczba pełnych bloków 32-bitowych)

        // 1. Przetwarzanie pełnych bloków po 4 bajty (Little-Endian)
        for (int i = 0; i < nBlocks; i++) {
            int index = i << 2;
            int k = (data[index] & 0xff)
                  | ((data[index + 1] & 0xff) << 8)
                  | ((data[index + 2] & 0xff) << 16)
                  | ((data[index + 3] & 0xff) << 24);

            k *= C1;
            k = Integer.rotateLeft(k, R1);
            k *= C2;

            hash ^= k;
            hash = Integer.rotateLeft(hash, R2);
            hash = hash * M + N;
        }

        // 2. Przetwarzanie pozostałych bajtów (ogon: 1, 2 lub 3 bajty)
        int tailIndex = nBlocks << 2;
        int k1 = 0;

        switch (length & 3) {
            case 3:
                k1 ^= (data[tailIndex + 2] & 0xff) << 16;
                // celowy brak break (fall-through)
            case 2:
                k1 ^= (data[tailIndex + 1] & 0xff) << 8;
                // celowy brak break (fall-through)
            case 1:
                k1 ^= (data[tailIndex] & 0xff);
                k1 *= C1;
                k1 = Integer.rotateLeft(k1, R1);
                k1 *= C2;
                hash ^= k1;
        }

        // 3. Finalizacja (efekt lawinowy - fmix32)
        hash ^= length;
        hash ^= (hash >>> 16);
        hash *= 0x85ebca6b;
        hash ^= (hash >>> 13);
        hash *= 0xc2b2ae35;
        hash ^= (hash >>> 16);

        return hash;
    }

    /**
     * Metoda pomocnicza dla ciągów znaków (UTF-8).
     */
    public static int hash32(String text, int seed) {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        return hash32(bytes, seed);
    }

    // Przykład użycia
    public static void main(String[] args) {
        String input = "Przykładowy tekst do zahashowania";
        int seed = 42;

        int hash = hash32(input, seed);
        
        System.out.println("Tekst: " + input);
        System.out.println("Hash (int): " + hash);
        System.out.println("Hash (hex): " + Integer.toHexString(hash));
        System.out.println("Hash (unsigned long): " + Integer.toUnsignedLong(hash));
    }
}
