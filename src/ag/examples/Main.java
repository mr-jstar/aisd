package ag.examples;

import ag.AG;
import ag.Binarne;
import ag.Operatory;
import java.util.List;

public class Main {
    public static Plecak dane() {
        int[] masy =     {2, 3, 4,  5, 1,  6};
        int[] wartosci = {6, 8, 9, 12, 2, 13};
        return new Plecak(masy, wartosci, 10);
    }

    public static AG<boolean[]> algorytm(Plecak p) {
        int n = p.liczbaPrzedmiotow();
        return new AG<boolean[]>(
                p,                         // funkcja celu
                AG.Kierunek.MAKSIMUM,
                List.of(p),                // ograniczenie masy
                Binarne.generator(n),
                Operatory.turniej(2),
                Binarne.jednopunktowe(0.8),
                Binarne.odwracanieBitow(1.0 / n),
                Operatory.elitaryzm(1)
        );
    }

    public static void main(String[] args) {
        Plecak p = dane();
        AG<boolean[]> ag = algorytm(p);
        AG.Osobnik<boolean[]> wynik = ag.uruchom(8, 4, 7);
        if (!wynik.dopuszczalny()) {
            System.out.println("Nie znaleziono dopuszczalnego rozwiązania.");
            return;
        }
        System.out.print("Chromosom: ");
        for (boolean bit : wynik.chromosom()) System.out.print(bit ? 1 : 0);
        System.out.println("\nMasa: " + p.masa(wynik.chromosom()));
        System.out.println("Wartość: " + wynik.cel());
    }
}
