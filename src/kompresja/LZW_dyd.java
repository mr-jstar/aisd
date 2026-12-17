package kompresja;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
/*  jstar
*/
/**
 * Dydaktyczne LZW:
 * - stałe kody 12-bitowe,
 * - reset słownika po zapełnieniu,
 * - dwa kody pakowane w trzy bajty.
 *
 * Własny format, niezgodny z formatem GIF.
 */
public class LZW_dyd {

    private static final int CLEAR = 256;
    private static final int END = 257;
    private static final int FIRST = 258;
    private static final int LIMIT = 4096;

    // Para: kod prefiksu i kolejny bajt.
    private static long pair(int prefix, int symbol) {
        return ((long) prefix << 8) | (symbol & 0xFFL);
    }

    public static byte[] encode(byte[] input) {
        Map<Long, Integer> dictionary = new HashMap<>();
        CodeWriter output = new CodeWriter();

        int nextCode = FIRST;
        output.write(CLEAR);

        if (input.length > 0) {
            int prefix = input[0] & 0xFF;

            for (int i = 1; i < input.length; i++) {
                int symbol = input[i] & 0xFF;
                long key = pair(prefix, symbol);

                Integer code = dictionary.get(key);

                if (code != null) {
                    // Znamy rozszerzenie aktualnej frazy.
                    prefix = code;
                } else {
                    // Wypisz aktualną frazę.
                    output.write(prefix);

                    // Dodaj jej rozszerzenie do słownika.
                    dictionary.put(key, nextCode++);

                    if (nextCode == LIMIT) {
                        // Słownik został zapełniony.
                        // Jawnie informujemy dekoder o resecie.
                        output.write(CLEAR);
                        dictionary.clear();
                        nextCode = FIRST;
                    }

                    // Nowa fraza zaczyna się od bieżącego bajtu.
                    prefix = symbol;
                }
            }

            output.write(prefix);
        }

        output.write(END);
        return output.finish();
    }

    public static byte[] decode(byte[] input) {
        CodeReader source = new CodeReader(input);
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        // Fraza o kodzie k = fraza(prefix[k]) + suffix[k].
        int[] prefix = new int[LIMIT];
        byte[] suffix = new byte[LIMIT];

        // Bajty frazy zbieramy od końca, potem wypisujemy odwrotnie.
        byte[] stack = new byte[LIMIT];

        int nextCode = FIRST;
        int previous = -1;

        if (source.read() != CLEAR) {
            throw new IllegalArgumentException("Brak początkowego CLEAR");
        }

        while (true) {
            int code = source.read();

            if (code < 0) {
                throw new IllegalArgumentException("Brak END");
            }

            if (code == END) {
                return output.toByteArray();
            }

            if (code == CLEAR) {
                // Nie trzeba zerować tablic:
                // stare wpisy od FIRST wzwyż przestają być dostępne.
                nextCode = FIRST;
                previous = -1;
                continue;
            }

            if (previous == -1) {
                // Pierwsza fraza po resecie musi być pojedynczym bajtem.
                if (code >= 256) {
                    throw new IllegalArgumentException(
                            "Pierwszy kod po CLEAR nie jest bajtem");
                }

                output.write(code);
                previous = code;
                continue;
            }

            if (code > nextCode || code >= LIMIT) {
                throw new IllegalArgumentException(
                        "Niepoprawny kod LZW: " + code);
            }

            // Szczególny przypadek:
            // bieżąca fraza = poprzednia + pierwszy bajt poprzedniej.
            boolean special = code == nextCode;
            int current = special ? previous : code;

            int length = 0;

            // Przechodzimy po prefiksach, zbierając kolejne sufiksy.
            while (current >= FIRST) {
                stack[length++] = suffix[current];
                current = prefix[current];
            }

            // Na końcu łańcucha jest kod pojedynczego bajtu.
            int firstByte = current;
            stack[length++] = (byte) firstByte;

            // Wypisz frazę we właściwej kolejności.
            for (int i = length - 1; i >= 0; i--) {
                output.write(stack[i] & 0xFF);
            }

            if (special) {
                output.write(firstByte);
            }

            // Nowy wpis: poprzednia fraza + pierwszy bajt bieżącej.
            if (nextCode < LIMIT) {
                prefix[nextCode] = previous;
                suffix[nextCode] = (byte) firstByte;
                nextCode++;
            }

            previous = code;
        }
    }

    /**
     * Pakuje dwa kody 12-bitowe w trzy bajty.
     */
    private static class CodeWriter {

        private final ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        private int pending = -1;

        void write(int code) {
            if (pending < 0) {
                // Pierwszy kod pary czeka na drugi.
                pending = code;
            } else {
                // Pierwsze 8 bitów pierwszego kodu.
                output.write(pending >>> 4);

                // Pozostałe 4 bity pierwszego kodu
                // oraz pierwsze 4 bity drugiego.
                output.write(
                        ((pending & 0x0F) << 4) | (code >>> 8));

                // Pozostałe 8 bitów drugiego kodu.
                output.write(code & 0xFF);

                pending = -1;
            }
        }

        byte[] finish() {
            if (pending >= 0) {
                // Ostatni rzeczywisty kod to END.
                // Dopełnienie nie zostanie zdekodowane.
                write(0);
            }

            return output.toByteArray();
        }
    }

    /**
     * Odczytuje dwa kody 12-bitowe z każdych trzech bajtów.
     */
    private static class CodeReader {

        private final byte[] input;
        private int position;
        private int pending = -1;

        CodeReader(byte[] input) {
            if (input.length % 3 != 0) {
                throw new IllegalArgumentException(
                        "Długość strumienia musi być podzielna przez 3");
            }

            this.input = input;
        }

        int read() {
            if (pending >= 0) {
                // Drugi kod z wcześniej odczytanej trójki bajtów.
                int result = pending;
                pending = -1;
                return result;
            }

            if (position == input.length) {
                return -1;
            }

            int a = input[position++] & 0xFF;
            int b = input[position++] & 0xFF;
            int c = input[position++] & 0xFF;

            pending = ((b & 0x0F) << 8) | c;

            return (a << 4) | (b >>> 4);
        }
    }

    public static void main(String[] args) {
        byte[] data = "ABABABA".getBytes(StandardCharsets.UTF_8);

        byte[] compressed = encode(data);
        byte[] restored = decode(compressed);

        System.out.println("Wejście: " + data.length + " bajtów");
        System.out.println("Wynik:   " + compressed.length + " bajtów");

        System.out.print("Zapis szesnastkowy: ");
        for (byte b : compressed) {
            System.out.printf("%02X ", b & 0xFF);
        }
        System.out.println();

        System.out.println(
                new String(restored, StandardCharsets.UTF_8));

        System.out.println(
                "Poprawne odtworzenie: " + Arrays.equals(data, restored));
    }
}
