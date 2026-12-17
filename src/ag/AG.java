package ag;

import java.util.*;
import ag.Operatory.*;

/** Generacyjny algorytm genetyczny. T to dowolny typ chromosomu. */
public final class AG<T> {
    public enum Kierunek { MINIMUM, MAKSIMUM }

    public record Osobnik<T>(T chromosom, double cel, double naruszenie) {
        public boolean dopuszczalny() { return naruszenie == 0; }
    }

    private final FunkcjaCelu<T> cel;
    private final List<Ograniczenie<T>> ograniczenia;
    private final Generator<T> generator;
    private final Selekcja<Osobnik<T>> selekcja;
    private final Krzyzowanie<T> krzyzowanie;
    private final Mutacja<T> mutacja;
    private final Promocja<Osobnik<T>> promocja;
    private final Comparator<Osobnik<T>> porzadek;

    public AG(FunkcjaCelu<T> cel, Kierunek kierunek, List<Ograniczenie<T>> ograniczenia,
              Generator<T> generator, Selekcja<Osobnik<T>> selekcja,
              Krzyzowanie<T> krzyzowanie, Mutacja<T> mutacja,
              Promocja<Osobnik<T>> promocja) {
        this.cel = cel;
        this.ograniczenia = List.copyOf(ograniczenia);
        this.generator = generator;
        this.selekcja = selekcja;
        this.krzyzowanie = krzyzowanie;
        this.mutacja = mutacja;
        this.promocja = promocja;
        this.porzadek = (a, b) -> {
            // Dopuszczalny wygrywa z niedopuszczalnym. Dla dwóch
            // niedopuszczalnych porównujemy tylko sumy naruszeń.
            if (!a.dopuszczalny() || !b.dopuszczalny())
                return Double.compare(a.naruszenie(), b.naruszenie());
            return kierunek == Kierunek.MAKSIMUM
                    ? Double.compare(b.cel(), a.cel())
                    : Double.compare(a.cel(), b.cel());
        };
    }

    public Osobnik<T> ocen(T x) {
        double suma = 0;
        for (Ograniczenie<T> g : ograniczenia) {
            double v = g.naruszenie(x);
            if (v < 0 || !Double.isFinite(v))
                throw new IllegalArgumentException("Niepoprawne naruszenie");
            suma += v;
        }
        double f = cel.wartosc(x);
        if (!Double.isFinite(f) || !Double.isFinite(suma))
            throw new IllegalArgumentException("Nieskończona ocena lub NaN");
        return new Osobnik<>(x, f, suma);
    }

    public List<Osobnik<T>> pokolenie(List<Osobnik<T>> p, Random r) {
        List<Osobnik<T>> dzieci = new ArrayList<>();
        for (int i = 0; i < p.size(); i++) {
            T a = selekcja.wybierz(p, porzadek, r).chromosom();
            T b = selekcja.wybierz(p, porzadek, r).chromosom();
            T x = krzyzowanie.krzyzuj(a, b, r);
            x = mutacja.mutuj(x, r);
            dzieci.add(ocen(x));
        }
        List<Osobnik<T>> wynik = promocja.nastepne(p, dzieci, porzadek, r);
        if (wynik.size() != p.size()) throw new IllegalStateException("Zły rozmiar populacji");
        return List.copyOf(wynik);
    }

    /** Najlepszy z populacji początkowej i kolejnych populacji po promocji. */
    public Osobnik<T> uruchom(int n, int pokolenia, long ziarno) {
        if (n < 1 || pokolenia < 0) throw new IllegalArgumentException("Parametry AG");
        Random r = new Random(ziarno);
        List<Osobnik<T>> p = new ArrayList<>();
        for (int i = 0; i < n; i++) p.add(ocen(generator.losuj(r)));
        Osobnik<T> najlepszy = Collections.min(p, porzadek);
        for (int t = 0; t < pokolenia; t++) {
            p = pokolenie(p, r);
            Osobnik<T> lider = Collections.min(p, porzadek);
            if (porzadek.compare(lider, najlepszy) < 0) najlepszy = lider;
        }
        return najlepszy;
    }
}
