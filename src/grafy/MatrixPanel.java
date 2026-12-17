package grafy;

import javax.swing.*;
import java.awt.*;

/**
 * Panel wyświetlający macierz w alg. Floyda-Warshalla
 *
 * @author jstar/chatgpt
 */
class MatrixPanel extends JPanel {

    AlgorithmState state;
    double scale = 1;
    boolean negative;

    MatrixPanel() {
        setPreferredSize(new Dimension(520, 440));
    }

    protected void paintComponent(Graphics raw) {
        super.paintComponent(raw);
        if (state == null || state.matrix == null) {
            return;
        }
        Graphics2D g = (Graphics2D) raw.create();
        g.setFont(getFont());
        int n = state.matrix.length, w = Math.max(1, Math.min((getWidth() - 30) / n, (getHeight() - 55) / n));
        for (int i = 0; i < n; i++) {
            g.setColor(GraphColors.MATRIX_TEXT);
            g.drawString("" + i, 5, 30 + i * w + w / 2);
            g.drawString("" + i, 25 + i * w + w / 2, 18);
            for (int j = 0; j < n; j++) {
                double d = state.matrix[i][j], t = Math.min(1, Math.abs(d) / scale);
                int x = 25 + j * w, y = 25 + i * w;
                g.setColor(GraphColors.matrix(d, t));
                g.fillRect(x, y, w, w);
                g.setColor(GraphColors.MATRIX_GRID);
                g.drawRect(x, y, w, w);
                int inset = 1;
                boolean[] roles = {i == state.i && j == state.k, i == state.k && j == state.j, i == state.i && j == state.j};
                Color[] colors = {GraphColors.MATRIX_FIRST, GraphColors.MATRIX_SECOND, GraphColors.edge(state.highlight)};
                for (int r = 0; r < 3; r++) {
                    if (roles[r]) {
                        g.setColor(colors[r]);
                        g.setStroke(new BasicStroke(2));
                        g.drawRect(x + inset, y + inset, w - 2 * inset, w - 2 * inset);
                        inset += 3;
                    }
                }
                g.setColor(GraphColors.MATRIX_TEXT);
                String s = GraphAlgorithm.fmt(d);
                g.drawString(s, x + (w - g.getFontMetrics().stringWidth(s)) / 2, y + w / 2 + g.getFontMetrics().getAscent() / 3);
            }
        }
        g.setColor(GraphColors.MATRIX_TEXT);
        g.drawString("Skala: " + (negative ? GraphAlgorithm.fmt(-scale) : "0") + " … " + GraphAlgorithm.fmt(scale) + "; szary: ∞", 25, 40 + n * w);
        g.dispose();
    }
}
