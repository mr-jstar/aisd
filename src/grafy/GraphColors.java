package grafy;

import java.awt.Color;

/**
 * Mapowanie stanu węzła/krawędzi na kolory
 * @author jstar/chatgpt
 */
class GraphColors {
    static final Color DISTANCE   = new Color(200, 0, 100);
    static final Color WEIGHT     = Color.DARK_GRAY;
    static final Color BACKGROUND_WEIGHT     = Color.LIGHT_GRAY;
    static final Color TREE       = new Color(30, 90, 200);
    static final Color CANDIDATE  = Color.ORANGE;
    static final Color ACCEPTED   = new Color(0, 150, 0);
    static final Color REJECTED   = Color.RED;
    static final Color UNVISITED  = Color.BLACK;
    static final Color DISCOVERED = Color.GRAY;
    static final Color FINISHED   = Color.WHITE;
    static final Color CURRENT    = Color.ORANGE;
    static final Color EDGE       = Color.GRAY;
    static final Color UNCHANGED = Color.GRAY;
    static final Color BACKGROUND = Color.WHITE;
    static final Color BACKGROUND_EDGE = Color.LIGHT_GRAY;
    static final Color OUTLINE = Color.BLACK;
    static final Color LIGHT_LABEL = Color.WHITE;
    static final Color DARK_LABEL = Color.BLACK;
    static final Color EDIT_SELECTED = Color.GREEN;
    static final Color MATRIX_TEXT = Color.BLACK;
    static final Color MATRIX_GRID = Color.GRAY;
    static final Color MATRIX_FIRST = Color.BLUE;
    static final Color MATRIX_SECOND = Color.ORANGE;
    static final Color MATRIX_INFINITY = new Color(200, 200, 200);

    static Color edge(EdgeState state) {
        return switch (state) {
            case CANDIDATE -> CANDIDATE;
            case ACCEPTED -> ACCEPTED;
            case REJECTED -> REJECTED;
            case UNCHANGED -> UNCHANGED;
        };
    }

    static Color vertex(VertexState state) {
        return switch (state) {
            case UNVISITED -> UNVISITED;
            case DISCOVERED -> DISCOVERED;
            case FINISHED -> FINISHED;
        };
    }

    static Color component(int id) {
        return Color.getHSBColor(id * .618f % 1, .5f, .95f);
    }

    static Color matrix(double d, double t) {
        if (Double.isInfinite(d)) return MATRIX_INFINITY;
        return d < 0 ? new Color(255, (int) (255 - 160 * t), (int) (255 - 160 * t))
                : new Color((int) (255 - 160 * t), (int) (255 - 100 * t), 255);
    }
}
