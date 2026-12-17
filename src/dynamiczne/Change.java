package dynamiczne;

import java.util.Arrays;

/**
 *
 * @author jstar
 *
 * Problem wydawaiania reszty
 */
public class Change {

    /* Algorytm zachłanny - zwraca liczbę poszczególnych nominałów lub null, jeśli nie uda się rozmienić */
    static int[] greedyChange(int[] descendingCoins, int amount) {
        int[] counts = new int[descendingCoins.length];

        for (int i = 0; i < descendingCoins.length; i++) {
            counts[i] = amount / descendingCoins[i];
            amount %= descendingCoins[i];
        }

        return amount == 0 ? counts : null;
    }

    /* Programowanie dynamiczne - zwraca liczbę poszczególnych nominałów lub null, jeśli nie uda się rozmienić */
    static int[] dpChange(int[] coins, int amount) {  // tablica coins nie musi być posortowana 
        int INF = Integer.MAX_VALUE / 4;

        if (amount < 0 || amount >= INF) {
            throw new IllegalArgumentException("amount too small or too big");
        }
        for (int c : coins) {
            if (c <= 0) {
                throw new IllegalArgumentException("coin < 0");
            }
        }

        int[] d = new int[amount + 1];  // d[s] to inimalna liczba monet dla kwoty s
        int[] last = new int[amount + 1]; // last[s] to indeks monety, która została wybrana jako ostatnia w najlepszej rozmianie s
        Arrays.fill(d, INF);
        d[0] = 0;

        for (int s = 1; s <= amount; s++) {  // dla każdej kwoty s
            for (int i = 0; i < coins.length; i++) { // próbujemy każdgo nominału
                int c = coins[i];
                // jeżeli użyję jednej monety c, to do wydania s potrzebuję tyle monet ile do wydania s-c plus jedna moneta c
                if (c <= s && d[s - c] != INF && d[s - c] + 1 < d[s]) { // jęsli d[s-c] + 1 to mniej niż dotychczasowe d[s], to zastąp
                    d[s] = d[s - c] + 1;
                    last[s] = i;  // indeks ostatniej
                }
            }
        }

        if (d[amount] == INF) {
            return null;
        }

        // obliczamy liczniki
        int[] counts = new int[coins.length];
        for (int s = amount; s > 0;) {
            int i = last[s];
            counts[i]++;
            s -= coins[i];
        }

        return counts;
    }
    
    public static void main(String[] args) {
        int amount = args.length > 1 ? Integer.parseInt(args[0]) : 6;
        int [] coins = args.length > 2 ? new int[args.length-1] : new int [] {1, 3, 5 };
        if( args.length > 2 )
            for( int i= 1; i < args.length; i++ )
                coins[i-1] = Integer.parseInt(args[i]);
        int [] c = dpChange(coins,amount);
        System.out.println("Amount = " + amount + " nominals: " + Arrays.toString(coins) + " counts: " + Arrays.toString(c));
    }

}
