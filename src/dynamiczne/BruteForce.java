package dynamiczne;

import java.util.Arrays;
import java.util.Random;

/**
 * Independent small-instance checks against exhaustive search.
 */
public class BruteForce {

    static void check(boolean ok) {
        if (!ok) {
            throw new AssertionError();
        }
    }

    static int bruteCoins(int[] c, int i, int s) {
        if (s == 0) {
            return 0;
        }
        if (i == c.length) {
            return 100000;
        }
        int best = 100000;
        for (int k = 0; k <= s / c[i]; k++) {
            best = Math.min(best, k + bruteCoins(c, i + 1, s - k * c[i]));
        }
        return best;
    }

    static boolean subsequence(String s, String t) {
        int k = 0;
        for (int i = 0; i < t.length() && k < s.length(); i++) {
            if (s.charAt(k) == t.charAt(i)) {
                k++;
            }
        }
        return k == s.length();
    }

    static int bruteLcs(String a, String b) {
        int best = 0;
        for (int mask = 0; mask < (1 << a.length()); mask++) {
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < a.length(); i++) {
                if ((mask & (1 << i)) != 0) {
                    s.append(a.charAt(i));
                }
            }
            if (subsequence(s.toString(), b)) {
                best = Math.max(best, s.length());
            }
        }
        return best;
    }

    static long bruteMatrix(int[] p, int i, int j) {
        if (i == j) {
            return 0;
        }
        long best = Long.MAX_VALUE;
        for (int k = i; k < j; k++) {
            best = Math.min(best, bruteMatrix(p, i, k) + bruteMatrix(p, k + 1, j)
                    + (long) p[i - 1] * p[k] * p[j]);
        }
        return best;
    }

    static long routeCost(long[][] a, long[][] t, long[] e, long[] x, int[] path) {
        int n = path.length;
        long result = e[path[0]] + x[path[n - 1]];
        for (int j = 0; j < n; j++) {
            result += a[path[j]][j];
            if (j > 0 && path[j] != path[j - 1]) {
                result += t[path[j - 1]][j - 1];
            }
        }
        return result;
    }

    static String randomText(Random r, int n) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < n; i++) {
            s.append((char) ('A' + r.nextInt(3)));
        }
        return s.toString();
    }

    public static void main(String[] args) {
        for (int n = 0; n <= 92; n++) {
            long[] memo = new long[n + 1];
            Arrays.fill(memo, -1);
            check(DpExamples.fibMemo(n, memo) == DpExamples.fibTable(n));
            check(DpExamples.fibConstant(n) == DpExamples.fibTable(n));
            if (n <= 20) {
                check(DpExamples.fibRecursive(n) == DpExamples.fibTable(n));
            }
        }
        for (int mask = 1; mask < 32; mask++) {
            int[] c = new int[Integer.bitCount(mask)];
            for (int b = 0, k = 0; b < 5; b++) {
                if ((mask & (1 << b)) != 0) {
                    c[k++] = b + 1;
                }
            }
            for (int s = 0; s <= 24; s++) {
                DpExamples.CoinResult result = DpExamples.change(c, s);
                int expected = bruteCoins(c, 0, s);
                check(result.count == (expected == 100000 ? -1 : expected));
                if (result.count >= 0) {
                    check(result.coins.length == result.count);
                    check(Arrays.stream(result.coins).sum() == s);
                    for (int coin : result.coins) {
                        check(Arrays.stream(c).anyMatch(v -> v == coin));
                    }
                }
            }
        }
        Random r = new Random(2026);
        for (int trial = 0; trial < 200; trial++) {
            String a = randomText(r, r.nextInt(8)), b = randomText(r, r.nextInt(8));
            int[][] d = DpExamples.lcsTable(a, b);
            String s = DpExamples.restoreLcs(a, b, d);
            check(d[a.length()][b.length()] == bruteLcs(a, b));
            check(s.length() == d[a.length()][b.length()] && subsequence(s, a) && subsequence(s, b));
            int n = 1 + r.nextInt(6);
            int[] p = new int[n + 1];
            for (int i = 0; i <= n; i++) {
                p[i] = 1 + r.nextInt(20);
            }
            DpExamples.MatrixResult m = DpExamples.matrixChain(p);
            check(m.cost == bruteMatrix(p, 1, n));
            long[][] times = new long[2][n], transfer = new long[2][n - 1];
            long[] e = {r.nextInt(5), r.nextInt(5)}, x = {r.nextInt(5), r.nextInt(5)};
            for (int line = 0; line < 2; line++) {
                for (int j = 0; j < n; j++) {
                    times[line][j] = r.nextInt(10);
                }
                for (int j = 0; j < n - 1; j++) {
                    transfer[line][j] = r.nextInt(5);
                }
            }
            DpExamples.LineResult l = DpExamples.assembly(times, transfer, e, x);
            long best = Long.MAX_VALUE;
            for (int mask = 0; mask < (1 << n); mask++) {
                int[] path = new int[n];
                for (int j = 0; j < n; j++) {
                    path[j] = (mask >> j) & 1;
                }
                best = Math.min(best, routeCost(times, transfer, e, x, path));
            }
            check(l.time == best && routeCost(times, transfer, e, x, l.path) == best);
        }
        check(DpExamples.greedyCount(new int[]{4, 3, 1}, 6) == 3);
        check(DpExamples.greedyCount(new int[]{4, 3}, 6) == -1);
        System.out.println("All checks passed: Fibonacci, coins, LCS, matrix chains, assembly lines.");
    }
}
