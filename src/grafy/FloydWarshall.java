package grafy;

import java.util.*;
/**
 * Algorytm Floyda-Warshalla - dynamiczne poszukiwanie wszystkich najkrótszych scieżek także z grafami z ujemnymi wagami
 *
 * @author jstar/chatgpt
 */
public class FloydWarshall extends GraphAlgorithm {

    public static void main(String[] args) {
        launch(FloydWarshall::new);
    }

    void run(int s) throws InterruptedException {
        int n = g.n();
        matrix = new double[n][n];
        for (int a = 0; a < n; a++) {
            Arrays.fill(matrix[a], Double.POSITIVE_INFINITY);
            matrix[a][a] = 0;
            for (Edge e : g.from(a)) {
                matrix[a][e.other(a)] = e.w();
            }
        }
        step("Macierz początkowa");
        for (int b = 0; b < n; b++) {
            for (int a = 0; a < n; a++) {
                for (int c = 0; c < n; c++) {
                    k = b;
                    i = a;
                    j = c;
                    double old = matrix[i][j], x = matrix[i][k], y = matrix[k][j];
                    boolean change = x + y < old;
                    matrix[i][j] = Math.min(old, x + y);
                    highlight = change ? EdgeState.ACCEPTED : EdgeState.UNCHANGED;
                    if (mode == 0 || mode == 1 && change) {
                        step("d[" + i + "][" + j + "] = min(" + fmt(old) + ", " + fmt(x) + " + " + fmt(y) + ") = " + fmt(matrix[i][j]));
                    }
                }
            }
            if (mode == 2) {
                step("Koniec iteracji k=" + b);
            }
        }
        i = j = k = -1;
        boolean neg = false;
        for (int a = 0; a < n; a++) {
            neg |= matrix[a][a] < 0;
        }
        step(neg ? "Wykryto ujemny cykl — macierz nie przedstawia poprawnych odległości dla wszystkich par" : "Koniec");
    }
}
