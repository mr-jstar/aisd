package ag.examples;

import ag.AG;
import ag.FunkcjaCelu;
import ag.Ograniczenie;
import ag.Operatory;
import java.util.List;

/** Ten sam AG dla liczby rzeczywistej. Minimum (x-3)^2 na [0,2] jest w x=2. */
public class Minimum {
    public static void main(String[] args) {
        FunkcjaCelu<Double> f = x -> (x - 3) * (x - 3);
        Ograniczenie<Double> dol = x -> Math.max(0, -x);
        Ograniczenie<Double> gora = x -> Math.max(0, x - 2);

        AG<Double> ag = new AG<Double>(
                f, AG.Kierunek.MINIMUM, List.of(dol, gora),
                r -> 4 * r.nextDouble() - 1,
                Operatory.turniej(3),
                (a, b, r) -> (a + b) / 2,
                (x, r) -> x + 0.1 * r.nextGaussian(),
                Operatory.najlepsiZObu()
        );
        System.out.println(ag.uruchom(40, 100, 7));
    }
}
