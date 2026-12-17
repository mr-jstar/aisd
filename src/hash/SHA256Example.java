package hash;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 *
 * @author jstar
 */


public class SHA256Example {

    public static String hash(String input) {
        try {
            // 1. Pobranie instancji algorytmu SHA-256
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            
            // 2. Obliczenie skrótu w postaci tablicy bajtów (32 bajty)
            byte[] encodedHash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            
            // 3. Konwersja tablicy bajtów na czytelny tekst szesnastkowy (od Javy 17+)
            return HexFormat.of().formatHex(encodedHash);
            
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Błąd: algorytm SHA-256 nie jest dostępny", e);
        }
    }

    public static void main(String[] args) {
        String input = "Przykładowy tekst do zahashowania";
        String hash = hash(input);
        System.out.println("Tekst: " + input);
        System.out.println("Hash: " + hash);
    }
}
