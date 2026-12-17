package ag;

import java.util.*;

public final class Operatory {
    private Operatory() {}

    @FunctionalInterface
    public interface Generator<T> {
        T losuj(Random r);
    }

    // Operatory nie mogą zmieniać chromosomów rodziców.
    @FunctionalInterface
    public interface Krzyzowanie<T> {
        T krzyzuj(T a, T b, Random r);
    }

    @FunctionalInterface
    public interface Mutacja<T> {
        T mutuj(T x, Random r);
    }

    // S oznacza ocenionego osobnika. Komparator ustawia lepszego na początku.
    @FunctionalInterface
    public interface Selekcja<S> {
        S wybierz(List<S> populacja, Comparator<S> porzadek, Random r);
    }

    @FunctionalInterface
    public interface Promocja<S> {
        List<S> nastepne(List<S> rodzice, List<S> dzieci, Comparator<S> porzadek, Random r);
    }

    public static <S> Selekcja<S> turniej(int k) {
        if (k < 1) throw new IllegalArgumentException("Rozmiar turnieju");
        return (p, porzadek, r) -> {
            S najlepszy = p.get(r.nextInt(p.size()));
            for (int i = 1; i < k; i++) {
                S kandydat = p.get(r.nextInt(p.size()));
                if (porzadek.compare(kandydat, najlepszy) < 0) najlepszy = kandydat;
            }
            return najlepszy;
        };
    }

    // e najlepszych rodziców oraz N-e najlepszych dzieci.
    public static <S> Promocja<S> elitaryzm(int e) {
        return (rodzice, dzieci, porzadek, r) -> {
            int n = rodzice.size();
            if (e < 0 || e > n) throw new IllegalArgumentException("Rozmiar elity");
            List<S> p = new ArrayList<>(rodzice);
            List<S> q = new ArrayList<>(dzieci);
            p.sort(porzadek);
            q.sort(porzadek);
            List<S> wynik = new ArrayList<>(p.subList(0, e));
            wynik.addAll(q.subList(0, n - e));
            return wynik;
        };
    }

    // Alternatywa: konkurują wszyscy rodzice i wszystkie dzieci.
    public static <S> Promocja<S> najlepsiZObu() {
        return (rodzice, dzieci, porzadek, r) -> {
            List<S> razem = new ArrayList<>(rodzice);
            razem.addAll(dzieci);
            razem.sort(porzadek);
            return new ArrayList<>(razem.subList(0, rodzice.size()));
        };
    }
}
