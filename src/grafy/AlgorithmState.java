package grafy;

import java.util.*;

/**
 * Przechowuje kopię stanu algorytmu z określonej chwili
 *
 * @author jstar/chatgpt
 */
class AlgorithmState {

    final VertexState[] vertexState;
    final int[] component; // identyfikatory składowych
    final double[] d;   // odległości
    final Set<Edge> tree, candidates;   // MST
    final Edge active;  // Aktywna krawędź
    final EdgeState highlight;
    final int current, i, j, k; // bieżące węzły (ścieżki)
    final double[][] matrix;   // macierz do F-W
    final String info, msg;
    final boolean backgroundEdges;

    AlgorithmState(GraphAlgorithm a, String m) {
        vertexState = a.vertexState.clone();
        component = a.component.clone();
        d = a.d.clone();
        tree = new HashSet<>(a.tree);
        candidates = new HashSet<>(a.candidates);
        active = a.active;
        highlight = a.highlight;
        current = a.current;
        i = a.i;
        j = a.j;
        k = a.k;
        matrix = a.matrix == null ? null : Arrays.stream(a.matrix).map(double[]::clone).toArray(double[][]::new);
        info = a.info + "\n" + a.arrays();
        msg = m;
        backgroundEdges = a.backgroundEdges;
    }
}
