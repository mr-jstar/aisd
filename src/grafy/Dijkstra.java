package grafy;

import java.util.*;

/**
 * Algorytm Dijkstry - szuka najkrótszych scieżek
 *
 * @author jstar/chatgpt
 */
public class Dijkstra extends GraphAlgorithm {

    public static void main(String[] args) {
        launch(Dijkstra::new);
    }

    void run(int s) throws InterruptedException {
        if (g.edges.stream().anyMatch(e -> e.w() < 0)) {
            step("Dijkstra wymaga wag nieujemnych");
            return;
        }
        PriorityQueue<Integer> q = new PriorityQueue<>(Comparator.comparingDouble(v -> d[v]));
        d[s] = 0;
        vertexState[s] = VertexState.DISCOVERED;
        q.add(s);
        while (!q.isEmpty()) {
            int u = q.remove();
            vertexState[u] = VertexState.FINISHED;
            current = u;
            active = null;
            info = "PQ: " + q;
            step("Ustalono odległość " + u);
            for (Edge e : g.from(u)) {
                int v = e.other(u);
                examine(u, e);
                if (vertexState[v] != VertexState.FINISHED && d[u] + e.w() < d[v]) {
                    q.remove(v);
                    d[v] = d[u] + e.w();
                    parent[v] = u;
                    vertexState[v] = VertexState.DISCOVERED;
                    q.add(v);
                    parents();
                    highlight = EdgeState.ACCEPTED;
                    info = "PQ: " + q;
                    step("Relaksacja " + v);
                }
            }
        }
    }
}
