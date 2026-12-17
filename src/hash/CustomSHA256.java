package hash;

/**
 *
 * @author Google AI
 */
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public class CustomSHA256 {

    // Początkowe wartości skrótu (pierwsze 32 bity części ułamkowych pierwiastków kwadratowych z pierwszych 8 liczb pierwszych)
    private static final int[] H_INIT = {
        0x6a09e667, 0xbb67ae85, 0x3c6ef372, 0xa54ff53a,
        0x510e527f, 0x9b05688c, 0x1f83d9ab, 0x5be0cd19
    };

    // Stałe rund (pierwsze 32 bity części ułamkowych pierwiastków sześciennych z pierwszych 64 liczb pierwszych)
    private static final int[] K = {
        0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5,
        0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174,
        0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
        0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967,
        0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85,
        0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070,
        0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
        0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2
    };

    public static String hash(String input) {
        byte[] message = input.getBytes(StandardCharsets.UTF_8);
        
        // 1. Wyrównanie danych (Padding)
        byte[] paddedMessage = padMessage(message);
        
        // Kopiowanie wartości początkowych H0..H7
        int[] h = H_INIT.clone();
        
        // 2. Przetwarzanie wiadomości w blokach po 512 bitów (64 bajty)
        int numBlocks = paddedMessage.length / 64;
        ByteBuffer buffer = ByteBuffer.wrap(paddedMessage);
        
        for (int i = 0; i < numBlocks; i++) {
            int[] w = new int[64];
            
            // Pierwsze 16 słów (po 32 bity) bezpośrednio z aktualnego bloku
            for (int t = 0; t < 16; t++) {
                w[t] = buffer.getInt();
            }
            
            // Rozszerzenie do 64 słów (harmonogram wiadomości)
            for (int t = 16; t < 64; t++) {
                int s0 = Integer.rotateRight(w[t - 15], 7) ^ Integer.rotateRight(w[t - 15], 18) ^ (w[t - 15] >>> 3);
                int s1 = Integer.rotateRight(w[t - 2], 17) ^ Integer.rotateRight(w[t - 2], 19) ^ (w[t - 2] >>> 10);
                w[t] = w[t - 16] + s0 + w[t - 7] + s1;
            }
            
            // Inicjalizacja zmiennych roboczych dla tego bloku
            int a = h[0], b = h[1], c = h[2], d = h[3];
            int e = h[4], f = h[5], g = h[6], hh = h[7];
            
            // 3. Główna pętla kompresji (64 rundy)
            for (int t = 0; t < 64; t++) {
                int S1 = Integer.rotateRight(e, 6) ^ Integer.rotateRight(e, 11) ^ Integer.rotateRight(e, 25);
                int ch = (e & f) ^ ((~e) & g);
                int temp1 = hh + S1 + ch + K[t] + w[t];
                
                int S0 = Integer.rotateRight(a, 2) ^ Integer.rotateRight(a, 13) ^ Integer.rotateRight(a, 22);
                int maj = (a & b) ^ (a & c) ^ (b & c);
                int temp2 = S0 + maj;
                
                hh = g;
                g = f;
                f = e;
                e = d + temp1;
                d = c;
                c = b;
                b = a;
                a = temp1 + temp2;
            }
            
            // Aktualizacja stanu skrótu
            h[0] += a; h[1] += b; h[2] += c; h[3] += d;
            h[4] += e; h[5] += f; h[6] += g; h[7] += hh;
        }
        
        // 4. Konwersja końcowych wartości H0..H7 na ciąg szesnastkowy
        StringBuilder hexString = new StringBuilder();
        for (int val : h) {
            hexString.append(String.format("%08x", val));
        }
        
        return hexString.toString();
    }

    private static byte[] padMessage(byte[] message) {
        long bitLength = (long) message.length * 8;
        
        // Całkowita długość musi być wielokrotnością 64 bajtów (512 bitów),
        // zostawiając miejsce na 1 bajt (0x80) i 8 bajtów na długość wiadomości
        int paddingLength = 64 - ((message.length + 9) % 64);
        if (paddingLength == 64) {
            paddingLength = 0;
        }
        
        int totalLength = message.length + 1 + paddingLength + 8;
        ByteBuffer padded = ByteBuffer.allocate(totalLength);
        
        padded.put(message);
        padded.put((byte) 0x80); // Bit '1' na początku dopełnienia (10000000 binarnie)
        padded.put(new byte[paddingLength]); // Zera
        padded.putLong(bitLength); // Pierwotna długość w bitach (64-bit Big Endian)
        
        return padded.array();
    }

    public static void main(String[] args) {
        String input = "Przykładowy tekst do zahashowania";
        String hash = hash(input);
        System.out.println("Tekst: " + input);
        System.out.println("Hash: " + hash);
    }
}

