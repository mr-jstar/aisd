package hash;

/**
 *
 * @author jstar
 */
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

public class SipHash24 {

    public static long hash(byte[] key, byte[] data) {
        if (key.length != 16) {
            throw new IllegalArgumentException("Klucz musi mieć dokładnie 16 bajtów (128 bitów).");
        }

        // Odczyt klucza w formacie Little-Endian
        ByteBuffer keyBuf = ByteBuffer.wrap(key).order(ByteOrder.LITTLE_ENDIAN);
        long k0 = keyBuf.getLong();
        long k1 = keyBuf.getLong();

        // Inicjalizacja wektora stanu (stałe ze specyfikacji SipHash)
        long v0 = 0x736f6d6570736575L ^ k0;
        long v1 = 0x646f72616e646f6dL ^ k1;
        long v2 = 0x6c7967656e657261L ^ k0;
        long v3 = 0x7465646279746573L ^ k1;

        int len = data.length;
        int blocks = len / 8;
        ByteBuffer dataBuf = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);

        // Przetwarzanie pełnych bloków 8-bajtowych (2 rundy kompresji)
        for (int i = 0; i < blocks; i++) {
            long m = dataBuf.getLong();
            v3 ^= m;
            for (int r = 0; r < 2; r++) {
                long[] state = sipRound(v0, v1, v2, v3);
                v0 = state[0]; v1 = state[1]; v2 = state[2]; v3 = state[3];
            }
            v0 ^= m;
        }

        // Przetwarzanie ostatnich bajtów oraz długości wiadomości
        long lastBlock = ((long) (len & 0xff)) << 56;
        int remaining = len % 8;
        int offset = blocks * 8;

        for (int i = 0; i < remaining; i++) {
            lastBlock |= ((long) (data[offset + i] & 0xff)) << (i * 8);
        }

        v3 ^= lastBlock;
        for (int r = 0; r < 2; r++) {
            long[] state = sipRound(v0, v1, v2, v3);
            v0 = state[0]; v1 = state[1]; v2 = state[2]; v3 = state[3];
        }
        v0 ^= lastBlock;

        // Finalizacja (4 rundy)
        v2 ^= 0xff;
        for (int r = 0; r < 4; r++) {
            long[] state = sipRound(v0, v1, v2, v3);
            v0 = state[0]; v1 = state[1]; v2 = state[2]; v3 = state[3];
        }

        return v0 ^ v1 ^ v2 ^ v3;
    }

    private static long[] sipRound(long v0, long v1, long v2, long v3) {
        v0 += v1;
        v1 = Long.rotateLeft(v1, 13);
        v1 ^= v0;
        v0 = Long.rotateLeft(v0, 32);

        v2 += v3;
        v3 = Long.rotateLeft(v3, 16);
        v3 ^= v2;

        v0 += v3;
        v3 = Long.rotateLeft(v3, 21);
        v3 ^= v0;

        v2 += v1;
        v1 = Long.rotateLeft(v1, 17);
        v1 ^= v2;
        v2 = Long.rotateLeft(v2, 32);

        return new long[]{v0, v1, v2, v3};
    }

    public static void main(String[] args) {
        byte[] key = new byte[16]; // Przykładowy pusty klucz 128-bitowy
        
        String input = "Przykładowy tekst do zahashowania";
        byte[] data = input.getBytes(StandardCharsets.UTF_8);

        long result = hash(key, data);
        
        System.out.println("Tekst: " + input);
        System.out.printf("Hash (hex): %016x%n", result);
    }
}

