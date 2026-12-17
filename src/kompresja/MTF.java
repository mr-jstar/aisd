package kompresja;

/**
 *
 * @author jstar
 */
/** 
 * Move-To-Front: pozycja symbolu, 
 * następnie przesunięcie go na początek. 
 * 
 **/
public class MTF {
    private static int[] alphabet() {
        int[] symbols = new int[256];
        for (int i = 0; i < symbols.length; i++) symbols[i] = i;
        return symbols;
    }

    private static void moveToFront(int[] symbols, int position) {
        int symbol = symbols[position];
        for (int i = position; i > 0; i--) symbols[i] = symbols[i - 1];
        symbols[0] = symbol;
    }

    public static int[] encode(byte[] input) {
        int[] symbols = alphabet();
        int[] positions = new int[input.length];
        for (int i = 0; i < input.length; i++) {
            int symbol = input[i] & 255;
            int position = 0;
            while (symbols[position] != symbol) position++;
            positions[i] = position;
            moveToFront(symbols, position);
        }
        return positions;
    }

    public static byte[] decode(int[] positions) {
        int[] symbols = alphabet();
        byte[] output = new byte[positions.length];
        for (int i = 0; i < positions.length; i++) {
            int position = positions[i];
            if (position < 0 || position >= 256)
                throw new IllegalArgumentException("Pozycja poza alfabetem");
            output[i] = (byte) symbols[position];
            moveToFront(symbols, position);
        }
        return output;
    }

    public static void main(String[] args) {
        byte[] data = "ANNB$AA".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        int[] positions = encode(data);
        System.out.println(java.util.Arrays.toString(positions));
        System.out.println(new String(decode(positions), java.nio.charset.StandardCharsets.UTF_8));
    }
}

