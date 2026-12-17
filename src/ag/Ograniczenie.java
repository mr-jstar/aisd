package ag;

@FunctionalInterface
public interface Ograniczenie<T> {
    // Zero oznacza rozwiązanie dopuszczalne. Im większa liczba, tym gorzej.
    double naruszenie(T x);
}
