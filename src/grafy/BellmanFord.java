package grafy;

/**
 * Algorytm Bellmana-Forda - szuka najkrótszych scieżek także z grafami z
 * ujemnymi wagami
 *
 * @author jstar/chatgpt
 */
public class BellmanFord extends GraphAlgorithm {

    public static void main(String[] args) {
        launch(BellmanFord::new);
    }

    void run(int s) throws InterruptedException {
        d[s] = 0;
        vertexState[s] = VertexState.DISCOVERED;
        for (int pass = 1; pass < g.n(); pass++) {
            int changes = 0;
            for (int u = 0; u < g.n(); u++) {
                for (Edge e : g.from(u)) {
                    int v = e.other(u);
                    info = "Przebieg: " + pass + "; zmiany: " + changes;
                    examine(u, e);
                    if (d[u] + e.w() < d[v]) {
                        d[v] = d[u] + e.w();
                        parent[v] = u;
                        vertexState[v] = VertexState.DISCOVERED;
                        parents();
                        changes++;
                        highlight = EdgeState.ACCEPTED;
                        info = "Przebieg: " + pass + "; zmiany: " + changes;
                        step("Relaksacja " + v);
                    }
                }
            }
            if (changes == 0) {
                break;
            }
        }
        for (int u = 0; u < g.n(); u++) {
            for (Edge e : g.from(u)) {
                if (d[u] + e.w() < d[e.other(u)]) {
                    active = e;
                    highlight = EdgeState.REJECTED;
                    step("Osiągalny ujemny cykl — brak skończonych odległości dla części wierzchołków");
                    return;
                }
            }
        }
        for (int v = 0; v < g.n(); v++) {
            if (Double.isFinite(d[v])) {
                vertexState[v] = VertexState.FINISHED;
            }
        }
        active = null;
        step("Odległości ustalone");
    }
}
