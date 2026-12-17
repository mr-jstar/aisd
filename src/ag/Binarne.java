package ag;

import ag.Operatory.*;

public final class Binarne {
    private Binarne() {}

    public static Generator<boolean[]> generator(int n) {
        if (n < 1) throw new IllegalArgumentException("Długość chromosomu");
        return r -> {
            boolean[] x = new boolean[n];
            for (int i = 0; i < n; i++) x[i] = r.nextBoolean();
            return x;
        };
    }

    public static Krzyzowanie<boolean[]> jednopunktowe(double pc) {
        if (!(pc >= 0 && pc <= 1)) throw new IllegalArgumentException("pc");
        return (a, b, r) -> {
            if (a.length != b.length) throw new IllegalArgumentException("Różne długości");
            boolean[] x = a.clone();
            if (x.length > 1 && r.nextDouble() < pc) {
                int k = 1 + r.nextInt(x.length - 1);
                for (int i = k; i < x.length; i++) x[i] = b[i];
            }
            return x;
        };
    }

    public static Mutacja<boolean[]> odwracanieBitow(double pm) {
        if (!(pm >= 0 && pm <= 1)) throw new IllegalArgumentException("pm");
        return (a, r) -> {
            boolean[] x = a.clone();
            for (int i = 0; i < x.length; i++) {
                if (r.nextDouble() < pm) x[i] = !x[i];
            }
            return x;
        };
    }
}
