package hash;

/**
 *
 * @author jstar
 */
import java.security.SecureRandom;
import java.util.Objects;

public class UniversalHashing {

    // Liczba pierwsza Mersenne'a p = 2^61 - 1 (większa niż maksymalny unsigned int 2^32 - 1)
    private static final long P = (1L << 61) - 1;

    private final long a;
    private final long b;
    private final int m;

    /**
     * Inicjalizuje losową funkcję haszującą z rodziny uniwersalnej.
     * @param m rozmiar tablicy haszującej (m > 0)
     */
    public UniversalHashing(int m) {
        if (m <= 0) {
            throw new IllegalArgumentException("Rozmiar tablicy m musi być dodatni.");
        }
        this.m = m;

        SecureRandom random = new SecureRandom();
        // Losujemy 1 <= a < P
        this.a = 1L + nextRandomLong(random, P - 1);
        // Losujemy 0 <= b < P
        this.b = nextRandomLong(random, P);
    }

    /**
     * Oblicza skrót h_{a,b}(k) = ((a * k + b) mod p) mod m
     * dla zupełnie dowolnego obiektu x (w tym null).
     */
    public int hash(Object x) {
        // 1. Zamiana dowolnego obiektu na k w zakresie [0, 2^32 - 1]
        // Objects.hashCode(null) bezpiecznie zwraca 0
        long k = Integer.toUnsignedLong(Objects.hashCode(x));

        // 2. Obliczenie (a * k) mod P bez przepełnienia typu long
        long akModP = multiplyModP(a, k);

        // 3. Dodanie b i redukcja modulo P (suma dwóch liczb < P jest < 2^62, więc mieści się w long)
        long sum = akModP + b;
        if (sum >= P) {
            sum -= P;
        }

        // 4. Ostateczne rzutowanie na indeks tablicy [0, m - 1]
        return (int) (sum % m);
    }

    /**
     * Bezpieczne mnożenie (a * k) mod P, gdzie a < 2^61 oraz k < 2^32.
     * Rozbija a = aHigh * 2^30 + aLow, dzięki czemu każdy iloczyn pośredni jest < 2^62.
     */
    private static long multiplyModP(long a, long k) {
        long aHigh = a >>> 30;          // starsze 31 bitów (< 2^31)
        long aLow = a & ((1L << 30) - 1); // młodsze 30 bitów (< 2^30)

        // aHigh * k < 2^31 * 2^32 = 2^63 (mieści się w dodatnim long!)
        long highPart = (aHigh * k) % P;

        // Przesunięcie o 30 bitów w lewo modulo P (2^30 * highPart < 2^61 * 2^30 -> robimy w 2 krokach po 15 bitów)
        highPart = ((highPart << 15) % P);
        highPart = ((highPart << 15) % P);

        // aLow * k < 2^30 * 2^32 = 2^62
        long lowPart = (aLow * k) % P;

        long result = highPart + lowPart;
        return (result >= P) ? (result - P) : result;
    }

    /**
     * Generuje równomiernie rozłożoną liczbę losową z przedziału [0, bound - 1].
     */
    private static long nextRandomLong(SecureRandom random, long bound) {
        long r;
        do {
            // Generujemy 61-bitową liczbę nieujemną
            r = random.nextLong() & P;
        } while (r >= bound);
        return r;
    }

    public static void main(String[] args) {
        int tableSize = 100; // m = 100
        UniversalHashing hasher = new UniversalHashing(tableSize);

        System.out.println("Hash dla String (\"Przykładowy tekst do zahashowania\"):  " + hasher.hash("Przykładowy tekst do zahashowania"));
        System.out.println("Hash dla Integer (-42): " + hasher.hash(-42));
        System.out.println("Hash dla Double (-42.0): " + hasher.hash(-42.0));
        System.out.println("Hash dla null:    " + hasher.hash(null));
        System.out.println("Hash dla obiektu (new Object()): " + hasher.hash(new Object()));
    }
}

