package grafy;

import java.io.*;
import java.util.*;

/**
 * Zapis/odczyt do/z pliku
 *
 * @author jstar/chatgpt
 */
class GraphIO {

    static void write(Graph g, File file) throws IOException {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(file))) {
            out.write("GRAPH 1\n" + g.directed + " " + g.n() + " " + g.edges.size() + "\n");
            for (Vertex v : g.vertices) {
                out.write(v.x() + " " + v.y() + "\n");
            }
            for (Edge e : g.edges) {
                out.write(e.u() + " " + e.v() + " " + e.w() + "\n");
            }
        }
    }

    static void writeEdgeList(Graph g, File file) throws IOException {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(file))) {
            out.write(g.edges.size() + "\n");
            for (Edge e : g.edges) {
                out.write(e.u() + "-" + e.v() + " " + e.u() + " " + e.v() + " " + e.w() + "\n");
            }
        }
    }

    static Graph read(File file) throws IOException {
        try (Scanner in = new Scanner(file)) {
            in.useLocale(Locale.US);
            if (!in.next().equals("GRAPH") || in.nextInt() != 1) {
                throw new IOException("Nieznany format grafu");
            }
            boolean directed = in.nextBoolean();
            int n = in.nextInt(), m = in.nextInt();
            if (n < 5 || n > 20 || m < 0 || m > n * (n - 1) / (directed ? 1 : 2)) {
                throw new IOException("Niepoprawny rozmiar grafu");
            }
            Vertex[] vertices = new Vertex[n];
            for (int i = 0; i < n; i++) {
                double x = in.nextDouble(), y = in.nextDouble();
                if (!(x >= 0 && x <= 1 && y >= 0 && y <= 1)) {
                    throw new IOException("Niepoprawne współrzędne");
                }
                vertices[i] = new Vertex(x, y);
            }
            Graph g = new Graph(vertices, directed);
            for (int i = 0; i < m; i++) {
                int u = in.nextInt(), v = in.nextInt();
                double w = in.nextDouble();
                if (u < 0 || u >= n || v < 0 || v >= n || u == v || !Double.isFinite(w) || g.edge(u, v) != null) {
                    throw new IOException("Niepoprawna krawędź");
                }
                g.edges.add(new Edge(u, v, w));
            }
            if (in.hasNext()) {
                throw new IOException("Nadmiarowe dane");
            }
            return g;
        } catch (NoSuchElementException e) {
            throw new IOException("Niepoprawny format grafu", e);
        }
    }

    static Graph readEdges(File file) throws IOException {
        Random r = new Random();
        try (Scanner in = new Scanner(file)) {
            in.useLocale(Locale.US);
            int m = in.nextInt();
            HashMap<String, Integer> vs = new HashMap<>();
            Graph g = new Graph();
            for (int i = 0; i < m; i++) {
                String name = in.next(), u = in.next(), v = in.next();
                double w = in.nextDouble();
                if (!vs.containsKey(u)) {
                    vs.put(u, vs.size());
                }
                if (!vs.containsKey(v)) {
                    vs.put(v, vs.size());
                }
                g.edges.add(new Edge(vs.get(u), vs.get(v), w));
            }
            if (in.hasNext()) {
                throw new IOException("Nadmiarowe dane");
            }
            Vertex[] vertices = new Vertex[vs.size()];
            for (int i = 0; i < vertices.length; i++) {
                vertices[i] = new Vertex(r.nextDouble(), r.nextDouble());
            }
            g.setVertices(vertices);
            return g;
        } catch (Exception e) {
            throw new IOException("Niepoprawny format listy krawędzi", e);
        }
    }

    static boolean connected(Graph g) {
        for (int start = 0; start < (g.directed ? g.n() : 1); start++) {
            boolean[] seen = new boolean[g.n()];
            Queue<Integer> q = new ArrayDeque<>();
            q.add(start);
            seen[start] = true;
            while (!q.isEmpty()) {
                int u = q.remove();
                for (Edge e : g.from(u)) {
                    int v = e.other(u);
                    if (!seen[v]) {
                        seen[v] = true;
                        q.add(v);
                    }
                }
            }
            for (boolean b : seen) {
                if (!b) {
                    return false;
                }
            }
        }
        return true;
    }
}
