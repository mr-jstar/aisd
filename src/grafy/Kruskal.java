package grafy;

import java.util.*;

/**
 * Algorytm Kruskala - wyznacza MST
 *
 * @author jstar/chatgpt
 */
public class Kruskal extends GraphAlgorithm {

    public static void main(String[] args) {
        launch(Kruskal::new);
    }

    void run(int s) throws InterruptedException {
        DisjointSet ds = new DisjointSet(g.n());
        List<Edge> sorted = new ArrayList<>(g.edges);
        sorted.sort(Comparator.comparingDouble(Edge::w));
        double sum = 0;
        for (Edge e : sorted) {
            info = "DSU: " + Arrays.toString(ds.parent) + "\nSuma: " + fmt(sum) + "\n" + sorted.stream().map(x -> x.u() + "–" + x.v() + ": " + fmt(x.w())).toList();
            examine(e.u(), e);
            if (ds.union(e.u(), e.v())) {
                tree.add(e);
                sum += e.w();
                highlight = EdgeState.ACCEPTED;
            } else {
                highlight = EdgeState.REJECTED;
            }
            for (int v = 0; v < g.n(); v++) {
                component[v] = ds.find(v);
            }
            info = "DSU: " + Arrays.toString(ds.parent) + "\nSuma: " + fmt(sum);
            step(highlight == EdgeState.ACCEPTED ? "Przyjęta" : "Odrzucona");
            if (tree.size() == g.n() - 1) {
                break;
            }
        }
    }
}
