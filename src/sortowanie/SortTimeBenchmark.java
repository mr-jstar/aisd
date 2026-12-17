package sortowanie;

import java.util.Arrays;
import java.util.Random;

/**
 * Środowisko porównania szybkich algorytmów sortowania.
 */
public class SortTimeBenchmark {
    interface Sorter {
        String name();
        void sort(double[] a);
    }

    static final class BadHeapSort implements Sorter {
        public String name() { return "BadHeapSort"; }
        public void sort(double[] a) {
            int n = a.length;
            for (int i = 1; i < n; i++) siftUp(a, i);
            for (int end = n - 1; end > 0; end--) {
                swap(a, 0, end);
                siftDown(a, 0, end);
            }
        }
        private void siftUp(double[] a, int i) {
            while (i > 0) {
                int p = (i - 1) >>> 1;
                if (a[p] >= a[i]) break;
                swap(a, p, i);
                i = p;
            }
        }
    }

    static final class HeapSort implements Sorter {
        public String name() { return "HeapSort"; }
        public void sort(double[] a) {
            int n = a.length;
            for (int i = n / 2 - 1; i >= 0; i--) siftDown(a, i, n);
            for (int end = n - 1; end > 0; end--) {
                swap(a, 0, end);
                siftDown(a, 0, end);
            }
        }
    }

    private static void siftDown(double[] a, int root, int end) {
        while (root < end / 2) {
            int child = 2 * root + 1;
            if (child >= end) break;
            if (child + 1 < end && a[child] < a[child + 1]) child++;
            if (a[root] >= a[child]) break;
            swap(a, root, child);
            root = child;
        }
    }
    private static void swap(double[] a, int i, int j) {
        double t = a[i]; a[i] = a[j]; a[j] = t;
    }
    private static int partition(double[] a, int left, int right) {
        double pivot = a[right];
        int i = left;
        for (int j = left; j < right; j++) {
            if (a[j] <= pivot) {
                if (i != j) swap(a, i, j);
                i++;
            }
        }
        if (i != right) swap(a, i, right);
        return i;
    }

    static final class QuickSort implements Sorter {
        public String name() { return "QuickSort"; }
        public void sort(double[] a) { quick(a, 0, a.length - 1); }
        private void quick(double[] a, int l, int r) {
            if (l >= r) return;
            int p = partition(a, l, r);
            quick(a, l, p - 1);
            quick(a, p + 1, r);
        }
    }

    static final class IterativeQuickSort implements Sorter {
        public String name() { return "IterativeQuickSort"; }
        public void sort(double[] a) {
            int n = a.length;
            if (n < 2) return;
            int[] ls = new int[n], rs = new int[n];
            int top = -1, l = 0, r = n - 1;
            while (true) {
                while (l < r) {
                    int p = partition(a, l, r);
                    if (p - l < r - p) {
                        if (p + 1 < r) { ++top; ls[top] = p + 1; rs[top] = r; }
                        r = p - 1;
                    } else {
                        if (l < p - 1) { ++top; ls[top] = l; rs[top] = p - 1; }
                        l = p + 1;
                    }
                }
                if (top < 0) break;
                l = ls[top]; r = rs[top--];
            }
        }
    }

    static final class HybridQuickSort implements Sorter {
        private static final int THRESH = 8;
        public String name() { return "HybridQuickSort"; }
        public void sort(double[] a) { quick(a, 0, a.length - 1); }
        private void quick(double[] a, int l, int r) {
            if (r - l + 1 <= THRESH) { insertion(a, l, r); return; }
            int p = partition(a, l, r);
            quick(a, l, p - 1);
            quick(a, p + 1, r);
        }
        private void insertion(double[] a, int l, int r) {
            for (int i = l + 1; i <= r; i++) {
                double v = a[i]; int j = i - 1;
                while (j >= l && a[j] > v) { a[j + 1] = a[j]; j--; }
                a[j + 1] = v;
            }
        }
    }

    static final class MergeSort implements Sorter {
        public String name() { return "MergeSort"; }
        public void sort(double[] a) {
            double[] tmp = new double[a.length];
            sortRange(a, tmp, 0, a.length);
        }
        private void sortRange(double[] a, double[] tmp, int l, int r) {
            if (r - l <= 1) return;
            int m = l + (r - l) / 2;
            sortRange(a, tmp, l, m);
            sortRange(a, tmp, m, r);
            mergeToTemp(a, tmp, l, m, r);
            System.arraycopy(tmp, l, a, l, r - l);
        }
    }

    static final class IterativeMergeSort implements Sorter {
        public String name() { return "IterativeMergeSort"; }
        public void sort(double[] a) {
            int n = a.length;
            double[] tmp = new double[n];
            for (long width = 1; width < n; width *= 2) {
                for (long left = 0; left < n; left += 2 * width) {
                    int l = (int) left;
                    int m = (int) Math.min(left + width, n);
                    int r = (int) Math.min(left + 2 * width, n);
                    if (m < r) {
                        mergeToTemp(a, tmp, l, m, r);
                        System.arraycopy(tmp, l, a, l, r - l);
                    }
                }
            }
        }
    }

    static final class OptimizedMergeSort implements Sorter {
        public String name() { return "OptimizedMergeSort"; }
        public void sort(double[] a) {
            int n = a.length;
            double[] tmp = new double[n];
            double[] src = a, dst = tmp;
            for (long width = 1; width < n; width *= 2) {
                for (long left = 0; left < n; left += 2 * width) {
                    int l = (int) left;
                    int m = (int) Math.min(left + width, n);
                    int r = (int) Math.min(left + 2 * width, n);
                    if (m == r) System.arraycopy(src, l, dst, l, r - l);
                    else mergeTo(src, dst, l, m, r);
                }
                double[] t = src; src = dst; dst = t;
            }
            if (src != a) System.arraycopy(src, 0, a, 0, n);
        }
    }

    private static void mergeToTemp(double[] a, double[] tmp, int l, int m, int r) {
        mergeTo(a, tmp, l, m, r);
    }
    private static void mergeTo(double[] src, double[] dst, int l, int m, int r) {
        int i = l, j = m, k = l;
        while (i < m && j < r) {
            if (src[i] <= src[j]) dst[k++] = src[i++];
            else dst[k++] = src[j++];
        }
        while (i < m) dst[k++] = src[i++];
        while (j < r) dst[k++] = src[j++];
    }

    private static boolean sorted(double[] a) {
        for (int i = 1; i < a.length; i++) if (a[i - 1] > a[i]) return false;
        return true;
    }

    public static void main(String[] args) {
        int n = args.length > 0 ? Integer.parseInt(args[0]) : 5000_000;
        int warmups = args.length > 1 ? Integer.parseInt(args[1]) : 3;
        int repetitions = args.length > 2 ? Integer.parseInt(args[2]) : 10;
        if (n < 0 || warmups < 0 || repetitions < 1)
            throw new IllegalArgumentException("Usage: java SortTimeBenchmark [n>=0] [warmups>=0] [repetitions>=1]");
        Sorter[] sorters = {
            new BadHeapSort(), new HeapSort(), new QuickSort(),
            new IterativeQuickSort(), new HybridQuickSort(),
            new MergeSort(), new IterativeMergeSort(), new OptimizedMergeSort()
        };
        double[] input = new Random(42).doubles(n).toArray();
        double[] work = new double[n];
        System.out.printf("n=%d warmups=%d repetitions=%d (times in ms)%n", n, warmups, repetitions);
        for (Sorter sorter : sorters) {
            for (int k = 0; k < warmups; k++) {
                System.arraycopy(input, 0, work, 0, n);
                sorter.sort(work);
            }
            long[] times = new long[repetitions];
            boolean ok = true;
            for (int k = 0; k < repetitions; k++) {
                System.arraycopy(input, 0, work, 0, n);
                long start = System.nanoTime();
                sorter.sort(work);
                times[k] = System.nanoTime() - start;
                ok &= sorted(work);
            }
            Arrays.sort(times);
            double median = repetitions % 2 == 1
                ? times[repetitions / 2] / 1e6
                : (times[repetitions / 2 - 1] / 2.0 + times[repetitions / 2] / 2.0) / 1e6;
            System.out.printf("%24s: median=%9.3f min=%9.3f ms ok=%b%n",
                sorter.name(), median, times[0] / 1e6, ok);
        }
    }
}
