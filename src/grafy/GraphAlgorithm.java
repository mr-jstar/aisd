package grafy;

import java.util.*;

/**
 * Przechowuje bieżący, zmieniający się stan algorytmu - bazowa klasa dla
 * algorytmów
 *
 * @author jstar/chatgpt
 */
abstract class GraphAlgorithm {

    Graph g;
    VertexState[] vertexState;
    int[] parent, component;
    double[] d;
    int current = -1, i = -1, j = -1, k = -1;
    Edge active;
    EdgeState highlight = EdgeState.CANDIDATE;
    Set<Edge> tree = new HashSet<>(), candidates = new HashSet<>();
    double[][] matrix;
    String info = "";
    boolean backgroundEdges;
    int mode;
    AlgorithmController controller;

    void init(Graph graph, AlgorithmController c, int m) {
        g = graph;
        controller = c;
        mode = m;
        vertexState = new VertexState[g.n()];
        Arrays.fill(vertexState, VertexState.UNVISITED);
        component = new int[g.n()];
        Arrays.fill(component, -1);
        parent = new int[g.n()];
        Arrays.fill(parent, -1);
        d = new double[g.n()];
        Arrays.fill(d, Double.POSITIVE_INFINITY);
        backgroundEdges = this instanceof Kruskal;
    }

    abstract void run(int source) throws InterruptedException;

    void step(String msg) throws InterruptedException {
        controller.step(new AlgorithmState(this, msg));
    }

    void examine(int u, Edge e) throws InterruptedException {
        current = u;
        active = e;
        highlight = EdgeState.CANDIDATE;
        step("Rozpatrywanie " + u + " → " + e.other(u));
    }

    void parents() {
        tree.clear();
        for (int v = 0; v < g.n(); v++) {
            if (parent[v] >= 0) {
                tree.add(g.edge(parent[v], v));
            }
        }
    }

    String arrays() {
        return "parent = " + Arrays.toString(parent) + "\nvalues = " + Arrays.toString(Arrays.stream(d).mapToObj(GraphAlgorithm::fmt).toArray());
    }

    static String fmt(double x) {
        return Double.isInfinite(x) ? (x < 0 ? "−∞" : "∞") : String.format(Locale.ROOT, "%.2f", x);
    }

    static void launch(java.util.function.Supplier<GraphAlgorithm> s) {
        javax.swing.SwingUtilities.invokeLater(() -> new AlgorithmFrame(s).setVisible(true));
    }
}
