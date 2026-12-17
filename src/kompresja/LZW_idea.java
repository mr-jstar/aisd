package kompresja;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author jstar
 */
/**
 * LZW Słownik bez limitu i resetowania. Kody przechowujemy w int[], nie
 * pakujemy.
 *
 *
 */
public class LZW_idea {

    public static int[] encodeNaive(byte[] input) {
        Map<String, Integer> dictionary = new HashMap<>();
        for (int i = 0; i < 256; i++) {
            dictionary.put("" + (char) i, i);
        }
        List<Integer> codes = new ArrayList<>();
        String word = "";
        for (byte b : input) {
            char symbol = (char) (b & 255);
            String longer = word + symbol;
            if (dictionary.containsKey(longer)) {
                word = longer;
            } else {
                codes.add(dictionary.get(word));
                dictionary.put(longer, dictionary.size());
                word = "" + symbol;
            }
        }
        if (!word.isEmpty()) {
            codes.add(dictionary.get(word));
        }
        int[] result = new int[codes.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = codes.get(i);
        }
        return result;
    }

    public static int[] encode(byte[] input) {
        // Klucz to para <Kod,Byte> kodowana w Long przez funkcję pair (Kod << 8 | 0xFFL & Byte)
        Map<Long, Integer> dictionary = new HashMap<>();
        int nextCode = 256;

        // Liczba kodów wyjściowych nie przekroczy liczby bajtów wejścia.
        int[] output = new int[input.length];
        int count = 0;

        // Kody 0..255 oznaczają pojedyncze bajty.
        // Nie trzeba umieszczać ich w mapie.
        int prefixCode = input[0] & 0xFF;

        for (int i = 1; i < input.length; i++) {
            int nextByte = input[i] & 0xFF;
            long key = pair(prefixCode, nextByte);

            Integer longerCode = dictionary.get(key);

            if (longerCode != null) {
                // Rozszerzona fraza już istnieje.
                prefixCode = longerCode;
            } else {
                // Wypisz dotychczasową frazę i zapamiętaj jej rozszerzenie.
                output[count++] = prefixCode;
                dictionary.put(key, nextCode++);

                // Rozpocznij nową frazę od bieżącego bajtu.
                prefixCode = nextByte;
            }
        }

        output[count++] = prefixCode;
        return Arrays.copyOf(output, count);
    }

    private static long pair(int prefixCode, int nextByte) {
        return ((long) prefixCode << 8) | (nextByte & 0xFFL);
    }

    public static byte[] decode(int[] codes) {
        if (codes.length == 0) {
            return new byte[0];
        }
        List<String> dictionary = new ArrayList<>();
        for (int i = 0; i < 256; i++) {
            dictionary.add("" + (char) i);
        }
        if (codes[0] < 0 || codes[0] >= 256) {
            throw new IllegalArgumentException("Niepoprawny pierwszy kod");
        }
        String word = dictionary.get(codes[0]);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        write(output, word);
        for (int i = 1; i < codes.length; i++) {
            int code = codes[i];
            String entry;
            if (code >= 0 && code < dictionary.size()) {
                entry = dictionary.get(code);
            } else if (code == dictionary.size()) {
                // Jedyny dopuszczalny jeszcze nieznany kod: w + pierwszy(w).
                entry = word + word.charAt(0);
            } else {
                throw new IllegalArgumentException("Niepoprawny kod LZW: " + code);
            }
            write(output, entry);
            dictionary.add(word + entry.charAt(0));
            word = entry;
        }
        return output.toByteArray();
    }

    private static void write(ByteArrayOutputStream output, String word) {
        // Każdy char w słowniku reprezentuje jeden bajt 0..255, nie tekst UTF-8.
        for (int i = 0; i < word.length(); i++) {
            output.write(word.charAt(i));
        }
    }

    public static void main(String[] args) {
        byte[] data = "ABABABA".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        int[] codes = encode(data);
        System.out.println(java.util.Arrays.toString(codes));
        System.out.println(new String(decode(codes), java.nio.charset.StandardCharsets.UTF_8));
    }
}
