package dynamiczne;

import java.util.Arrays;

/**
 * Educational examples. Fibonacci: 0 <= n <= 92.
 * Greedy: positive denominations in descending order, amount >= 0. Text
 * examples use Java char (UTF-16 code units). No null arguments; small enough
 * arrays to fit in memory.
 */
public class DpExamples {

// greedy
    static int greedyCount(int[] descendingCoins, int amount) {
        int count = 0;
        for (int coin : descendingCoins) {
            count += amount / coin;
            amount %= coin;
        }
        return amount == 0 ? count : -1;
    }

// naive
    static long fibRecursive(int n) {
        if (n < 2) {
            return n;
        }
        return fibRecursive(n - 1) + fibRecursive(n - 2);
    }

// memo
    static long fibMemo(int n, long[] memo) {
        if (memo[n] != -1) {
            return memo[n];
        }
        if (n < 2) {
            return memo[n] = n;
        }
        return memo[n] = fibMemo(n - 1, memo)
                + fibMemo(n - 2, memo);
    }

// tab
    static long fibTable(int n) {
        long[] f = new long[n + 1];
        if (n >= 1) {
            f[1] = 1;
        }
        for (int i = 2; i <= n; i++) {
            f[i] = f[i - 1] + f[i - 2];
        }
        return f[n];
    }

// constant
    static long fibConstant(int n) {
        if (n == 0) {
            return 0;
        }
        long previous = 0, current = 1;
        for (int i = 2; i <= n; i++) {
            long next = previous + current;
            previous = current;
            current = next;
        }
        return current;
    }

// coins
    static CoinResult change(int[] coins, int amount) {
        int INF = Integer.MAX_VALUE / 4;
        if (amount < 0 || amount >= INF) {
            throw new IllegalArgumentException("amount");
        }
        for (int c : coins) {
            if (c <= 0) {
                throw new IllegalArgumentException("coin");
            }
        }
        int[] d = new int[amount + 1];
        int[] last = new int[amount + 1];
        Arrays.fill(d, INF);
        d[0] = 0;
        for (int s = 1; s <= amount; s++) {
            for (int c : coins) {
                if (c <= s && d[s - c] != INF
                        && d[s - c] + 1 < d[s]) {
                    d[s] = d[s - c] + 1;
                    last[s] = c;
                }
            }
        }
        if (d[amount] == INF) {
            return new CoinResult(-1, new int[0]);
        }
        int[] chosen = new int[d[amount]];
        for (int s = amount, k = 0; s > 0; k++) {
            chosen[k] = last[s];
            s -= last[s];
        }
        return new CoinResult(d[amount], chosen);
    }

// lcs
    static int[][] lcsTable(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] d = new int[m + 1][n + 1];
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    d[i][j] = d[i - 1][j - 1] + 1;
                } else {
                    d[i][j] = Math.max(d[i - 1][j], d[i][j - 1]);
                }
            }
        }
        return d;
    }

// lcsback
    static String restoreLcs(String a, String b, int[][] d) {
        StringBuilder result = new StringBuilder();
        int i = a.length(), j = b.length();
        while (i > 0 && j > 0) {
            if (a.charAt(i - 1) == b.charAt(j - 1)) {
                result.append(a.charAt(i - 1));
                i--;
                j--;
            } else if (d[i - 1][j] >= d[i][j - 1]) {
                i--;
            } else {
                j--;
            }
        }
        return result.reverse().toString();
    }

// matrix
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

    static final class CoinResult {

        final int count;
        final int[] coins;

        CoinResult(int count, int[] coins) {
            this.count = count;
            this.coins = coins;
        }
    }

    static final class MatrixResult {

        final long cost;
        final int[][] split;

        MatrixResult(long cost, int[][] split) {
            this.cost = cost;
            this.split = split;
        }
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
}
