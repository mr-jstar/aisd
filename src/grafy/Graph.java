package grafy;

import java.util.*;

/**
 * Reprezentacja grafu na płaszczyźnie
 *
 * @author jstar/chatgpt
 */
record Vertex(double x, double y) {

}

record Edge(int u, int v, double w) {

    int other(int a) {
        return a == u ? v : u;
    }
}

class Graph {

    Vertex[] vertices;
    boolean directed;
    List<Edge> edges = new ArrayList<>();
    
    Graph() {
    }

    Graph(Vertex[] v, boolean d) {
        vertices = v;
        directed = d;
    }
    
    void setVertices( Vertex [] vs ) {
        vertices = vs;
    }

    int n() {
        return vertices.length;
    }

    List<Edge> from(int u) {
        return edges.stream().filter(e -> e.u() == u || !directed && e.v() == u).toList();
    }

    Edge edge(int u, int v) {
        return from(u).stream().filter(e -> e.other(u) == v).findFirst().orElse(null);
    }

    // Mowing vertex: return a new graph so a cancelled worker cannot see edited weights.
    Graph moved(int v, double x, double y) {
        Vertex[] points = vertices.clone();
        points[v] = new Vertex(x, y);
        Graph result = new Graph(points, directed);
        for (Edge e : edges) {
            if (e.u() == v || e.v() == v) {
                Vertex a = points[e.u()], b = points[e.v()];
                double w = Math.hypot(a.x() - b.x(), a.y() - b.y());
                result.edges.add(new Edge(e.u(), e.v(), Math.copySign(w, e.w())));
            } else {
                result.edges.add(e);
            }
        }
        return result;
    }

    // Adding new edge: return a new graph so a cancelled worker cannot see edited weights.
    Graph withEdge(int u, int v) {
        if (u == v || edge(u, v) != null) {
            return this;
        }

        Vertex a = vertices[u];
        Vertex b = vertices[v];

        double w = Math.hypot(a.x() - b.x(),
                a.y() - b.y());

        Graph result = new Graph(vertices.clone(), directed);
        result.edges.addAll(edges);
        result.edges.add(new Edge(u, v, w));

        return result;
    }

    // Adding new edge: return a new graph so a cancelled worker cannot see edited weights.
    Graph withoutEdge(int e) {
        Graph result = new Graph(vertices.clone(), directed);
        for (int i = 0; i < edges.size(); i++) {
            if (i != e) {
                result.edges.add(edges.get(i));
            }
        }

        return result;
    }

    double scale() {
        return Math.max(.01, edges.stream().map(e -> Math.abs(e.w())).sorted(Comparator.reverseOrder()).limit(n() - 1).mapToDouble(Double::doubleValue).sum());
    }
}

class GraphGenerator {

    static Graph generate(int n, int density, boolean connected, boolean directed, boolean negative, long seed) {
        Random r = new Random(seed);
        Vertex[] v = new Vertex[n];
        for (int i = 0; i < n; i++) {
            for (int t = 0;; t++) {
                Vertex p = new Vertex(r.nextDouble(), r.nextDouble());
                boolean ok = true;
                for (int j = 0; j < i; j++) {
                    if (Math.hypot(p.x() - v[j].x(), p.y() - v[j].y()) < .09) {
                        ok = false;
                    }
                }
                if (ok || t == 1000) {
                    v[i] = p;
                    break;
                }
            }
        }
        Graph g = new Graph(v, directed);
        List<int[]> pairs = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j && (directed || i < j)) {
                    pairs.add(new int[]{i, j});
                }
            }
        }
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            order.add(i);
        }
        Collections.shuffle(order, r);
        if (connected) {
            for (int i = 1; i < n; i++) {
                add(g, order.get(directed ? i - 1 : r.nextInt(i)), order.get(i), negative, r);
            }
            if (directed) {
                add(g, order.get(n - 1), order.get(0), negative, r);
            }
        }
        Collections.shuffle(pairs, r);
        int target = Math.max(g.edges.size(), (int) Math.round(pairs.size() * density / 100.0));
        for (int[] p : pairs) {
            if (g.edges.size() >= target) {
                break;
            }
            if (g.edge(p[0], p[1]) == null) {
                add(g, p[0], p[1], negative, r);
            }
        }
        return g;
    }

    static void add(Graph g, int u, int v, boolean neg, Random r) {
        Vertex a = g.vertices[u], b = g.vertices[v];
        double w = Math.hypot(a.x() - b.x(), a.y() - b.y());
        g.edges.add(new Edge(u, v, neg && r.nextDouble() < .25 ? -w : w));
    }
}
