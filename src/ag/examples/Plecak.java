package ag.examples;

import ag.FunkcjaCelu;
import ag.Ograniczenie;
import java.util.*;

/** Model problemu. Nie zna populacji, selekcji ani sposobu krzyżowania. */
public final class Plecak implements FunkcjaCelu<boolean[]>, Ograniczenie<boolean[]> {
    private final int[] masy, wartosci;
    private final int limit;

    public Plecak(int[] masy, int[] wartosci, int limit) {
        if (masy.length == 0 || masy.length != wartosci.length || limit < 0)
            throw new IllegalArgumentException("Dane plecaka");
        for (int m : masy) if (m < 0) throw new IllegalArgumentException("Ujemna masa");
        this.masy = masy.clone();
        this.wartosci = wartosci.clone();
        this.limit = limit;
    }

    public int liczbaPrzedmiotow() { return masy.length; }

    private long suma(boolean[] x, int[] dane) {
        if (x.length != dane.length) throw new IllegalArgumentException("Długość chromosomu");
        long s = 0;
        for (int i = 0; i < x.length; i++) {
            if (x[i]) s += dane[i];
        }
        return s;
    }

    @Override
    public double wartosc(boolean[] x) {
        return suma(x, wartosci);
    }

    public long masa(boolean[] x) {
        return suma(x, masy);
    }

    @Override
    public double naruszenie(boolean[] x) {
        return Math.max(0, masa(x) - limit);
    }

    // W przykładzie NSGA-II usuwamy losowe przedmioty aż do spełnienia limitu.
    public boolean[] napraw(boolean[] x, Random r) {
        boolean[] y = x.clone();
        long m = masa(y);
        List<Integer> wybrane = new ArrayList<>();
        for (int i = 0; i < y.length; i++) if (y[i]) wybrane.add(i);
        while (m > limit) {
            int i = wybrane.remove(r.nextInt(wybrane.size()));
            y[i] = false;
            m -= masy[i];
        }
        return y;
    }
}
