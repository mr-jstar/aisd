package dynamiczne;

import java.util.Arrays;

/**
 *
 * @author jstar
 */
public class ProdLines {
// lines
    static LineResult assembly(long[][] a, long[][] t,
            long[] entry, long[] exit) {
        validateLines(a, t, entry, exit);
        int n = a[0].length;
        long[][] f = new long[2][n];
        int[][] previous = new int[2][n];
        for (int line = 0; line < 2; line++) {
            f[line][0] = Math.addExact(entry[line], a[line][0]);
        }
        for (int j = 1; j < n; j++) {
            for (int line = 0; line < 2; line++) {
                int other = 1 - line;
                long stay = f[line][j - 1];
                long move = Math.addExact(f[other][j - 1], t[other][j - 1]);
                previous[line][j] = stay <= move ? line : other;
                f[line][j] = Math.addExact(Math.min(stay, move), a[line][j]);
            }
        }
        long end0 = Math.addExact(f[0][n - 1], exit[0]);
        long end1 = Math.addExact(f[1][n - 1], exit[1]);
        int line = end0 <= end1 ? 0 : 1;
        int[] path = new int[n];
        for (int j = n - 1; j >= 0; j--) {
            path[j] = line;
            if (j > 0) {
                line = previous[line][j];
            }
        }
        return new LineResult(Math.min(end0, end1), path);
    }
    
       static final class LineResult {

        final long time;
        final int[] path;

        LineResult(long time, int[] path) {
            this.time = time;
            this.path = path;
        }
    }

    static void validateLines(long[][] a, long[][] t, long[] e, long[] x) {
        if (a.length != 2 || t.length != 2 || e.length != 2 || x.length != 2) {
            throw new IllegalArgumentException("two lines required");
        }
        int n = a[0].length;
        if (n == 0 || a[1].length != n || t[0].length != n - 1 || t[1].length != n - 1) {
            throw new IllegalArgumentException("dimensions");
        }
        for (long[] row : a) {
            for (long v : row) {
                if (v < 0) {
                    throw new IllegalArgumentException("time");
                }
            }
        }
        for (long[] row : t) {
            for (long v : row) {
                if (v < 0) {
                    throw new IllegalArgumentException("time");
                }
            }
        }
        for (long v : e) {
            if (v < 0) {
                throw new IllegalArgumentException("time");
            }
        }
        for (long v : x) {
            if (v < 0) {
                throw new IllegalArgumentException("time");
            }
        }
    }

    public static void main(String[] args) {
        long [][] lines = new long[][]{{7, 9, 3, 4}, {8, 5, 6, 4}};
        long [][] montage = new long[][]{{2, 3, 1}, {2, 1, 2}};
        long [] move12 = new long[]{2, 4};
        long [] move21 = new long[]{3, 2};
        LineResult l = assembly(lines, montage, move12, move21 );

        System.out.println("Lines (0/1): " + l.time + " " + Arrays.toString(l.path));
    }
}
