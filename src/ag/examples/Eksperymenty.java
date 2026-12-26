package ag.examples;

import ag.*;
import ag.Operatory.*;
import java.util.*;

/** Odtworzenie doświadczeń z wykładu dla ustalonych danych. */
public class Eksperymenty {
    static final Plecak P = Main.dane();
    static final int L = P.liczbaPrzedmiotow();
    static final int PROBY = 100;
    static final AG<boolean[]> algorytm = Main.algorytm(P);
    static final Generator<boolean[]> generator = Binarne.generator(L);

    static int test(int ziarno, boolean genetyczny) {
        if (genetyczny) {
            var wynik = algorytm.uruchom(8, 4, ziarno);
            return wynik.dopuszczalny() ? (int) wynik.cel() : -(int) P.masa(wynik.chromosom());
        }
        Random r = new Random(ziarno);
        int najlepszy = Integer.MIN_VALUE;
        for (int i = 0; i < 40; i++) {
            boolean[] x = generator.losuj(r);
            int ocena = P.naruszenie(x) == 0 ? (int) P.wartosc(x) : -(int) P.masa(x);
            najlepszy = Math.max(najlepszy, ocena);
        }
        return najlepszy;
    }

    // Osobny przykład dwukryterialny: minimalizacja masy i maksymalizacja wartości.
    record Punkt(int masa, int wartosc) {
        boolean dominuje(Punkt inny) {
            return masa <= inny.masa && wartosc >= inny.wartosc
                    && (masa < inny.masa || wartosc > inny.wartosc);
        }

        public String toString() {
            return "(" + masa + "," + wartosc + ")";
        }
    }

    static class Osobnik {
        final boolean[] geny;
        final Punkt punkt;
        int ranga;
        double odleglosc;  // crowding distance w obrębie jednej warstwy

        Osobnik(boolean[] x) {
            geny = x;
            punkt = new Punkt((int) P.masa(x), (int) P.wartosc(x));
        }
    }

    static final Selekcja<Osobnik> selekcja = Operatory.turniej(2);
    static final Krzyzowanie<boolean[]> krzyzowanie = Binarne.jednopunktowe(0.8);
    static final Mutacja<boolean[]> mutacja = Binarne.odwracanieBitow(1.0 / L);

    static Osobnik dziecko(List<Osobnik> p, Random r) {
        boolean[] a = selekcja.wybierz(p, NSGA, r).geny;
        boolean[] b = selekcja.wybierz(p, NSGA, r).geny;
        boolean[] x = krzyzowanie.krzyzuj(a, b, r);
        return new Osobnik(P.napraw(mutacja.mutuj(x, r), r));
    }

    static final Comparator<Osobnik> NSGA =
            Comparator.comparingInt((Osobnik x) -> x.ranga)
                      .thenComparingDouble(x -> -x.odleglosc);

    static List<Osobnik> pierwszaWarstwa(List<Osobnik> p) {
        List<Osobnik> front = new ArrayList<>();
        for (Osobnik x : p) {
            boolean zdominowany = false;
            for (Osobnik y : p) {
                if (y.punkt.dominuje(x.punkt)) {
                    zdominowany = true;
                    break;
                }
            }
            if (!zdominowany) front.add(x);
        }
        return front;
    }

    static void dodajOdleglosci(List<Osobnik> front,
                                java.util.function.ToIntFunction<Punkt> cel) {
        List<Osobnik> s = new ArrayList<>(front);
        s.sort(Comparator.comparingInt(x -> cel.applyAsInt(x.punkt)));
        int k = s.size() - 1;
        double zakres = cel.applyAsInt(s.get(k).punkt) - cel.applyAsInt(s.get(0).punkt);
        if (zakres == 0) return;
        s.get(0).odleglosc = s.get(k).odleglosc = Double.POSITIVE_INFINITY;
        for (int i = 1; i < k; i++) {
            int lewy = cel.applyAsInt(s.get(i - 1).punkt);
            int prawy = cel.applyAsInt(s.get(i + 1).punkt);
            s.get(i).odleglosc += (prawy - lewy) / zakres;
        }
    }

    // Prosty dydaktyczny podział na warstwy przez kolejne usuwanie frontów.
    static void ranking(List<Osobnik> p) {
        List<Osobnik> pozostali = new ArrayList<>(p);
        int ranga = 1;
        while (!pozostali.isEmpty()) {
            List<Osobnik> front = pierwszaWarstwa(pozostali);
            for (Osobnik x : front) {
                x.ranga = ranga;
                x.odleglosc = 0;
            }
            dodajOdleglosci(front, Punkt::masa);
            dodajOdleglosci(front, Punkt::wartosc);
            pozostali.removeAll(front);
            ranga++;
        }
    }

    static List<Punkt> punktyFrontu(List<Osobnik> p) {
        return pierwszaWarstwa(p).stream().map(x -> x.punkt).distinct()
                .sorted(Comparator.comparingInt(Punkt::masa)).toList();
    }

    static List<List<Punkt>> nsga(int ziarno) {
        List<List<Punkt>> historia = new ArrayList<>();
        Random r = new Random(ziarno);
        int n = 16;
        List<Osobnik> p = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            p.add(new Osobnik(P.napraw(generator.losuj(r), r)));
        }
        for (int t = 0; t <= 20; t++) {
            // Kopiujemy tylko niezmienne punkty, nie osobniki zmieniane przez ranking.
            List<Punkt> front = punktyFrontu(p);
            historia.add(front);
            if (t == 0 || t == 2 || t == 20) {
                System.out.println("Pokolenie " + t + ": " + front);
            }
            if (t == 20) break;
            ranking(p);
            List<Osobnik> razem = new ArrayList<>(p);
            for (int i = 0; i < n; i++) {
                razem.add(dziecko(p, r));
            }
            // Promocja z połączonej populacji rodziców i dzieci.
            ranking(razem);
            razem.sort(NSGA);
            p = new ArrayList<>(razem.subList(0, n));
        }
        return historia;
    }

    static List<Osobnik> pelnyPrzeglad() {
        List<Osobnik> p = new ArrayList<>();
        for (int maska = 0; maska < (1 << L); maska++) {
            boolean[] geny = new boolean[L];
            for (int i = 0; i < L; i++) {
                geny[i] = (maska & (1 << i)) != 0;
            }
            Osobnik x = new Osobnik(geny);
            if (P.naruszenie(geny) == 0) p.add(x);
        }
        return p;
    }

    static void eksperyment(boolean genetyczny, int optimum) {
        int[] wynik = new int[PROBY];
        int trafienia = 0;
        for (int i = 0; i < PROBY; i++) {
            wynik[i] = test(i, genetyczny);
            if (wynik[i] == optimum) trafienia++;
        }
        Arrays.sort(wynik);
        double mediana = (wynik[(PROBY - 1) / 2] + wynik[PROBY / 2]) / 2.0;
        System.out.printf("%s: mediana %.1f, optimum %d/%d%n",
                genetyczny ? "AG" : "Losowanie", mediana, trafienia, PROBY);
    }

    public static void main(String[] args) {
        List<Osobnik> p = pelnyPrzeglad();
        int optimum = p.stream().mapToInt(x -> x.punkt.wartosc()).max().orElseThrow();
        System.out.println("Dopuszczalne: " + p.size() + ", optimum: " + optimum);
        System.out.println("Dokładny front: " + punktyFrontu(p));
        eksperyment(true, optimum);
        eksperyment(false, optimum);
        List<List<Punkt>> historia = nsga(7);
        List<Punkt> wszystkie = p.stream().map(x -> x.punkt).distinct().toList();
        List<Punkt> dokladny = punktyFrontu(p);
        if (!java.awt.GraphicsEnvironment.isHeadless()) {
            javax.swing.SwingUtilities.invokeLater(() ->
                    WykresPareto.pokaz(wszystkie, dokladny, historia));
        }
    }
}
