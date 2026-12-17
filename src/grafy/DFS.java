package grafy;

import java.util.*;

/**
 * Depth First Search
 *
 * @author jstar/chatgpt
 */
public class DFS extends GraphAlgorithm {

    int time;
    int[] finish;
    Deque<Integer> stack = new ArrayDeque<>();

    public static void main(String[] args) {
        launch(DFS::new);
    }

    void run(int s) throws InterruptedException {
        finish = new int[g.n()];
        visit(s);
    }

    void details() {
        info = "Stos: " + stack + "\nf = " + Arrays.toString(finish);
    }

    void visit(int u) throws InterruptedException {
        vertexState[u] = VertexState.DISCOVERED;
        d[u] = ++time;
        stack.push(u);
        current = u;
        active = null;
        details();
        step("Discover " + u);
        for (Edge e : g.from(u)) {
            examine(u, e);
            int v = e.other(u);
            if (vertexState[v] == VertexState.UNVISITED) {
                parent[v] = u;
                parents();
                visit(v);
            } else if (vertexState[v] == VertexState.DISCOVERED && (g.directed || parent[u] != v)) {
                highlight = EdgeState.REJECTED;
                step("Krawędź powrotna");
            }
        }
        vertexState[u] = VertexState.FINISHED;
        finish[u] = ++time;
        stack.pop();
        current = u;
        active = null;
        details();
        step("Finish " + u);
    }
}
