package dynamiczne;

/**
 *
 * @author jstar
 */
public class LCS {

    // LCSubstring
    static String longestCommonSubstring(String a, String b) {
        int[][] d = new int[a.length() + 1][b.length() + 1];
        int bestLength = 0;
        int bestEnd = 0;

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    d[i][j] = d[i - 1][j - 1] + 1;

                    if (d[i][j] > bestLength) {
                        bestLength = d[i][j];
                        bestEnd = i;
                    }
                } else {
                    d[i][j] = 0;
                }
            }
        }

        return a.substring(bestEnd - bestLength, bestEnd);
    }
    
    
    // LCSequence
    static String longestCommonSequence(String a, String b ) {
        int[][] d = lcsTable(a, b);
        return restoreLcs(a, b, d);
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
    
    public static void main( String [] args) {
        String a = args.length > 1 ? args[0] : "ABCBDAB";
        String b = args.length > 2 ? args[1] : "BDCABA";
        System.out.println(a + "  &   " + b );
        System.out.println( "Longest Common Sequence:  " + longestCommonSequence(a, b) );
        System.out.println( "Longest Common Substring: " + longestCommonSubstring(a, b) );
    }

}
