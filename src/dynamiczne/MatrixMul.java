package dynamiczne;

/**
 *
 * @author jstar
 */
public class MatrixMul {

    static final class MatrixResult {

        final long cost;
        final int[][] split;

        MatrixResult(long cost, int[][] split) {
            this.cost = cost;
            this.split = split;
        }
    }

    static MatrixResult matrixChain(int[] p) {
        if (p.length < 2) {
            throw new IllegalArgumentException("p");
        }
        for (int x : p) {
            if (x <= 0) {
                throw new IllegalArgumentException("dimension");
            }
        }
        int n = p.length - 1;
        long[][] cost = new long[n + 1][n + 1];
        int[][] split = new int[n + 1][n + 1];
        for (int len = 2; len <= n; len++) {
            for (int i = 1; i + len - 1 <= n; i++) {
                int j = i + len - 1;
                for (int k = i; k < j; k++) {
                    long product = Math.multiplyExact(
                            Math.multiplyExact((long) p[i - 1], p[k]), p[j]);
                    long candidate = Math.addExact(
                            Math.addExact(cost[i][k], cost[k + 1][j]), product);
                    if (split[i][j] == 0 || candidate < cost[i][j]) {
                        cost[i][j] = candidate;
                        split[i][j] = k;
                    }
                }
            }
        }
        return new MatrixResult(cost[1][n], split);
    }

// matrixback
    static String parenthesize(int[][] split, int i, int j) {
        if (i == j) {
            return "A" + i;
        }
        int k = split[i][j];
        return "(" + parenthesize(split, i, k) + " * "
                + parenthesize(split, k + 1, j) + ")";
    }

    public static void main(String[] args) {
        MatrixResult m = matrixChain(new int[]{10, 30, 5, 60});
        System.out.println("Matrices: " + m.cost + " " + parenthesize(m.split, 1, 3));
    }
}
