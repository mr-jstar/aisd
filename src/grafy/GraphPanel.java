package grafy;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.event.*;

/**
 * Rysuje migawkę grafu w trakcie algorytmu, umożliwia też edycję położenia
 * węzłów
 *
 * @author jstar/chatgpt
 */
class GraphPanel extends JPanel {

    Graph graph;
    AlgorithmState state;

    // Do ruszanie węzłami
    int dragged = -1;

    java.util.function.BooleanSupplier editable = () -> false;

    interface MoveListener {

        void move(int v, double x, double y);
    }
    MoveListener moveListener;

    // Do dodawania krawędzi
    int edgeStart = -1;

    // Usuwanie krawędzi
    int edgeToDelete = -1;

    interface EdgeListener {

        void add(int u, int v);

        void del(int e);
    }
    EdgeListener edgeListener;

    int side() {
        return Math.max(1, Math.min(getWidth(), getHeight()) - 80);
    }

    GraphPanel() {
        setBackground(GraphColors.BACKGROUND);
        MouseAdapter mouse = new MouseAdapter() {

            private int findVertex(MouseEvent e) {
                int side = side();
                int ox = (getWidth() - side) / 2;
                int oy = (getHeight() - side) / 2;

                int found = -1;
                double best = getFont().getSize() + 2;

                for (int v = 0; v < graph.n(); v++) {
                    Vertex p = graph.vertices[v];

                    double d = Math.hypot(
                            e.getX() - ox - side * p.x(),
                            e.getY() - oy - side * (1 - p.y()));

                    if (d <= best) {
                        best = d;
                        found = v;
                    }
                }
                return found;
            }

            private int findEdge(MouseEvent e) {
                int side = side();
                int ox = (getWidth() - side) / 2;
                int oy = (getHeight() - side) / 2;

                int found = -1;
                double best = getFont().getSize() + 2;

                for (int i = 0; i < graph.edges.size(); i++) {
                    Edge edge = graph.edges.get(i);
                    Vertex u = graph.vertices[edge.u()];
                    Vertex v = graph.vertices[edge.v()];
                    Vertex m = new Vertex(0.5 * (u.x() + v.x()), 0.5 * (u.y() + v.y()));
                    double d = Math.hypot(
                            e.getX() - ox - side * m.x(),
                            e.getY() - oy - side * (1 - m.y()));

                    if (d <= best) {
                        best = d;
                        found = i;
                    }
                }
                return found;
            }

            @Override
            public void mousePressed(MouseEvent e) {
                dragged = -1;

                if (graph == null || !editable.getAsBoolean()) {
                    edgeStart = -1;
                    repaint();
                    return;
                }

                int v = findVertex(e);
                int edge = v == -1 ? findEdge(e) : -1;

                if (SwingUtilities.isLeftMouseButton(e)) {
                    edgeStart = -1;
                    dragged = v;
                }

                if (SwingUtilities.isRightMouseButton(e)) {
                    if (v < 0) {
                        edgeStart = -1;
                    } else if (edgeStart < 0) {
                        edgeStart = v;
                    } else {
                        int u = edgeStart;
                        edgeStart = -1;

                        if (u != v && graph.edge(u, v) == null) {
                            edgeListener.add(u, v);
                        }
                    }
                    if (edge < 0) {
                        edgeToDelete = -1;
                    } else if (edge == edgeToDelete) {
                        edgeListener.del(edgeToDelete);
                        edgeToDelete = -1;
                    } else {
                        edgeToDelete = edge;
                    }
                }

                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragged < 0 || !editable.getAsBoolean()) {
                    return;
                }

                int side = side();
                int ox = (getWidth() - side) / 2;
                int oy = (getHeight() - side) / 2;

                double x = Math.max(0,
                        Math.min(1, (e.getX() - ox) / (double) side));

                double y = Math.max(0,
                        Math.min(1, 1 - (e.getY() - oy) / (double) side));

                moveListener.move(dragged, x, y);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                dragged = -1;
            }
        };

        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    protected void paintComponent(Graphics raw) {
        super.paintComponent(raw);
        if (graph == null) {
            return;
        }
        Graphics2D g = (Graphics2D) raw.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setFont(getFont());
        int radius = getFont().getSize() + 2;
        int side = side(), ox = (getWidth() - side) / 2, oy = (getHeight() - side) / 2;
        int n = graph.n();
        double[] x = new double[n], y = new double[n];
        for (int v = 0; v < n; v++) {
            x[v] = ox + side * graph.vertices[v].x();
            y[v] = oy + side * (1 - graph.vertices[v].y());
        }
        for (int i= 0; i < graph.edges.size(); i++ ) {
            Edge e = graph.edges.get(i);
            boolean tree = state != null && state.tree.contains(e);
            boolean active = state != null && e.equals(state.active);
            boolean candidate = (state != null && state.candidates.contains(e)) || i == edgeToDelete;
            boolean background = state != null && state.backgroundEdges && !tree && !active;
            int u = e.u(), v = e.v();
            double dx = x[v] - x[u], dy = y[v] - y[u], len = Math.max(1, Math.hypot(dx, dy)), a = dx / len, b = dy / len;
            double offset = graph.directed && graph.edge(v, u) != null ? 5 : 0;
            double sx = x[u] - b * offset, sy = y[u] + a * offset, ex = x[v] - b * offset - a * (radius + 1), ey = y[v] + a * offset - b * (radius + 1);
            g.setColor(active ? GraphColors.edge(state.highlight) : tree ? GraphColors.TREE : candidate ? GraphColors.CANDIDATE : background ? GraphColors.BACKGROUND_EDGE : GraphColors.EDGE);
            g.setStroke(new BasicStroke(active || tree ? 3 : 1));
            g.draw(new Line2D.Double(sx, sy, ex, ey));
            if (graph.directed) {
                Path2D p = new Path2D.Double();
                p.moveTo(ex, ey);
                p.lineTo(ex - 10 * a + 5 * b, ey - 10 * b - 5 * a);
                p.lineTo(ex - 10 * a - 5 * b, ey - 10 * b + 5 * a);
                p.closePath();
                g.fill(p);
            }
            if (!background) {
                g.setColor(GraphColors.WEIGHT);
            } else {
                g.setColor(GraphColors.BACKGROUND_WEIGHT);
            }
            g.drawString(GraphAlgorithm.fmt(e.w()), (float) ((sx + ex) / 2 - b * 9), (float) ((sy + ey) / 2 + a * 9));
        }
        for (int v = 0; v < n; v++) {
            VertexState c = state == null ? VertexState.UNVISITED : state.vertexState[v];
            int component = state == null ? -1 : state.component[v];
            g.setColor(component >= 0 ? GraphColors.component(component) : GraphColors.vertex(c));
            g.fill(new Ellipse2D.Double(x[v] - radius, y[v] - radius, 2 * radius, 2 * radius));
            if (editable.getAsBoolean() && v == edgeStart) {
                g.setColor(GraphColors.EDIT_SELECTED);
            } else if (state != null && state.current == v) {
                g.setColor(GraphColors.CURRENT);
            } else {
                g.setColor(GraphColors.OUTLINE);
            }
            g.setStroke(new BasicStroke(2));
            g.draw(new Ellipse2D.Double(x[v] - radius, y[v] - radius, 2 * radius, 2 * radius));
            g.setColor(component < 0 && c != VertexState.FINISHED ? GraphColors.LIGHT_LABEL : GraphColors.DARK_LABEL);
            String label = "" + v;
            g.drawString(label, (float) x[v] - g.getFontMetrics().stringWidth(label) / 2f, (float) y[v] + g.getFontMetrics().getAscent() / 3f);
            g.setColor(GraphColors.DISTANCE);
            if (state != null && Double.isFinite(state.d[v])) {
                g.drawString(GraphAlgorithm.fmt(state.d[v]), (float) x[v] + radius + 2, (float) y[v] - radius);
            }
            if (state != null) {
                String roles = (state.i == v ? "i " : "") + (state.j == v ? "j " : "") + (state.k == v ? "k" : "");
                g.drawString(roles, (float) x[v] - 10, (float) y[v] + radius + getFont().getSize() + 3);
            }
        }
        g.dispose();
    }
}
