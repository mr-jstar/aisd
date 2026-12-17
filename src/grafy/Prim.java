package grafy;

import java.util.*;

/**
 * Algorytm Prima - wyznacza MST
 *
 * @author jstar/chatgpt
 */
public class Prim extends GraphAlgorithm {

    public static void main(String[] args) {
        launch(Prim::new);
    }

    void run(int s) throws InterruptedException {
        PriorityQueue<Integer> q = new PriorityQueue<>(Comparator.comparingDouble(v -> d[v]));
        d[s] = 0;
        q.add(s);
        double sum = 0;
        while (!q.isEmpty()) {
            int u = q.remove();
            vertexState[u] = VertexState.FINISHED;
            current = u;
            active = parent[u] < 0 ? null : g.edge(parent[u], u);
            if (active != null) {
                tree.add(active);
                candidates.remove(active);
                sum += active.w();
            }
            highlight = EdgeState.ACCEPTED;
            info = "PQ: " + q + "\nSuma: " + fmt(sum);
            step("Do drzewa: " + u);
            for (Edge e : g.from(u)) {
                int v = e.other(u);
                examine(u, e);
                if (vertexState[v] != VertexState.FINISHED && e.w() < d[v]) {
                    q.remove(v);
                    if (parent[v] >= 0) {
                        candidates.remove(g.edge(parent[v], v));
                    }
                    d[v] = e.w();
                    parent[v] = u;
                    candidates.add(e);
                    q.add(v);
                    info = "PQ: " + q + "\nSuma: " + fmt(sum);
                    step("Nowy kandydat " + v);
                }
            }
        }
    }
}
