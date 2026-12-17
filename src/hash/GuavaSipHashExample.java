package hash;

/**
 *
 * @author Google AI
 */
import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hashing;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

public class GuavaSipHashExample {
    public static void main(String[] args) {
        // Generowanie bezpiecznego 128-bitowego klucza (dwie liczby 64-bitowe)
        SecureRandom random = new SecureRandom();
        long k0 = random.nextLong();
        long k1 = random.nextLong();

        // Inicjalizacja funkcji SipHash-2-4
        HashFunction sipHash = Hashing.sipHash24(k0, k1);

        // Obliczenie skrótu
        String input = "Przykładowy tekst do zahashowania";
        HashCode hash = sipHash.hashString(input, StandardCharsets.UTF_8);

        System.out.println("Tekst: " + input);
        System.out.println("Skrót (hex): " + hash.toString());
        System.out.println("Skrót (long): " + hash.asLong());
    }
}

