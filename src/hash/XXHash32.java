package hash;

/**
 *
 * @author jstar  - https://github.com/Cyan4973/xxHash
 */
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

public class XXHash32 {

    // Stałe pierwsze zdefiniowane w specyfikacji xxHash
    private static final int PRIME32_1 = 0x9E3779B1;  // 2654435761
    private static final int PRIME32_2 = 0x85EBCA77;  // 2246822519
    private static final int PRIME32_3 = 0xC2B2AE3D;  // 3266489917
    private static final int PRIME32_4 = 0x27D4EB2F;  //  668265263
    private static final int PRIME32_5 = 0x165667B1;  //  374761393

    public static int hash(String input, int seed) {
        byte[] data = input.getBytes(StandardCharsets.UTF_8);
        int len = data.length;
        int index = 0;
        int h32;

        // ByteBuffer w trybie LITTLE_ENDIAN ułatwia szybki odczyt 4-bajtowych liczb całkowitych
        ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);

        // 1. Przetwarzanie bloków po 16 bajtów (4 niezależne akumulatory)
        if (len >= 16) {
            int v1 = seed + PRIME32_1 + PRIME32_2;
            int v2 = seed + PRIME32_2;
            int v3 = seed;
            int v4 = seed - PRIME32_1;

            int limit = len - 16;
            while (index <= limit) {
                v1 = round(v1, buffer.getInt(index));
                v2 = round(v2, buffer.getInt(index + 4));
                v3 = round(v3, buffer.getInt(index + 8));
                v4 = round(v4, buffer.getInt(index + 12));
                index += 16;
            }

            // 2. Łączenie stanu akumulatorów
            h32 = Integer.rotateLeft(v1, 1)
                + Integer.rotateLeft(v2, 7)
                + Integer.rotateLeft(v3, 12)
                + Integer.rotateLeft(v4, 18);
        } else {
            // Dla małych danych pomijamy pętlę akumulatorów
            h32 = seed + PRIME32_5;
        }

        h32 += len;

        // 3. Przetwarzanie pozostałych bajtów w paczkach po 4 bajty
        while (index <= len - 4) {
            h32 += buffer.getInt(index) * PRIME32_3;
            h32 = Integer.rotateLeft(h32, 17) * PRIME32_4;
            index += 4;
        }

        // 4. Przetwarzanie ostatnich pojedynczych bajtów (0-3 bajty)
        while (index < len) {
            h32 += (data[index] & 0xFF) * PRIME32_5;
            h32 = Integer.rotateLeft(h32, 11) * PRIME32_1;
            index++;
        }

        // 5. Finalizacja (efekt lawinowy)
        h32 ^= h32 >>> 15;
        h32 *= PRIME32_2;
        h32 ^= h32 >>> 13;
        h32 *= PRIME32_3;
        h32 ^= h32 >>> 16;

        return h32;
    }

    // Pojedyncza runda mieszająca dla akumulatora
    private static int round(int acc, int input) {
        acc += input * PRIME32_2;
        acc = Integer.rotateLeft(acc, 13);
        acc *= PRIME32_1;
        return acc;
    }

    public static void main(String[] args) {
        String input = "Przykładowy tekst do zahashowania";
        int seed = 0;
        
        int hash = hash(input, seed);
        System.out.println("Tekst: " + input);
        System.out.println("Hash (int): " + hash);
        System.out.println("Hash (hex): " + Integer.toHexString(hash));
        System.out.println("Hash (unsigned long): " + Integer.toUnsignedLong(hash));
    }
}
