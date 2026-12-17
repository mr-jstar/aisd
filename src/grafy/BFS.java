package grafy;

import java.util.*;

/**
 * Bread First Search
 *
 * @author jstar/chatgpt
 */
public class BFS extends GraphAlgorithm {

    public static void main(String[] args) {
        launch(BFS::new);
    }

    void run(int s) throws InterruptedException {
        Queue<Integer> q = new ArrayDeque<>();
        vertexState[s] = VertexState.DISCOVERED;
        d[s] = 0;
        q.add(s);
        info = "FIFO: " + q;
        step("Start");
        while (!q.isEmpty()) {
            int u = q.remove();
            current = u;
            info = "FIFO: " + q;
            step("Dequeue " + u);
            for (Edge e : g.from(u)) {
                examine(u, e);
                int v = e.other(u);
                if (vertexState[v] == VertexState.UNVISITED) {
                    vertexState[v] = VertexState.DISCOVERED;
                    d[v] = d[u] + 1;
                    parent[v] = u;
                    q.add(v);
                    parents();
                    info = "FIFO: " + q;
                    highlight = EdgeState.ACCEPTED;
                    step("Discover " + v);
                }
            }
            vertexState[u] = VertexState.FINISHED;
            active = null;
            step("Finish " + u);
        }
    }
}
