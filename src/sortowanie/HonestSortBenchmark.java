package sortowanie;

import java.util.Random;

/**
 * Środowisko testowania algorytmów sortowania.
 */
public class HonestSortBenchmark {

    public static void main(String[] args) {
        int n = args.length > 0 ? Integer.parseInt(args[0]) : 1000;
        if (n < 0) {
            throw new IllegalArgumentException("n must be >= 0");
        }
        SortAlgorithm[] algorithms = {
            new InsertionSort(), new SelectionSort(),
            new BadHeapSort(), new HeapSort(),
            new QuickSort(), new IterativeQuickSort(), new HybridQuickSort(),
            new MergeSort(), new IterativeMergeSort(), new OptimizedMergeSort()
        };

        // Rozgrzewka JVM
        int[] input = new Random(42).ints(n, 0, 10000).toArray();
        for (int k = 0; k < 10; k++) {
            for (SortAlgorithm algorithm : algorithms) {
                algorithm.run(input);
            }
        }

        // Testy
        input = new Random(42).ints(n, 0, 10000).toArray();
        System.out.printf("n=%d\n", n);
        for (SortAlgorithm algorithm : algorithms) {
            Result r = algorithm.run(input);
            System.out.printf(
                    "%25s: n=%6d ops=%10d cmp=%10d read=%10d write=%10d time=%6.3f ms ok=%b%n",
                    r.algorithm(), r.size(), r.ops(), r.comparisons(), r.reads(),
                    r.writes(), r.nanoseconds() / 1e6, r.sorted());
        }

        n *= 2;
        input = new Random(42).ints(n, 0, 10000).toArray();
        System.out.printf("n=%d\n", n);
        for (SortAlgorithm algorithm : algorithms) {
            Result r = algorithm.run(input);
            System.out.printf(
                    "%25s: n=%6d ops=%10d cmp=%10d read=%10d write=%10d time=%6.3f ms ok=%b%n",
                    r.algorithm(), r.size(), r.ops(), r.comparisons(), r.reads(),
                    r.writes(), r.nanoseconds() / 1e6, r.sorted());
        }

        n *= 2;
        input = new Random(42).ints(n, 0, 10000).toArray();
        System.out.printf("n=%d\n", n);
        for (SortAlgorithm algorithm : algorithms) {
            Result r = algorithm.run(input);
            System.out.printf(
                    "%25s: n=%6d ops=%10d cmp=%10d read=%10d write=%10d time=%6.3f ms ok=%b%n",
                    r.algorithm(), r.size(), r.ops(), r.comparisons(), r.reads(),
                    r.writes(), r.nanoseconds() / 1e6, r.sorted());
        }
    }
}

record Result(String algorithm, int size, long ops, long comparisons,
        long reads, long writes, long nanoseconds, boolean sorted) {

}

abstract class SortAlgorithm {

    private int[] data;
    private long comparisons, reads, writes;

    protected final int size() {
        return data.length;
    }

    protected final int read(int i) {
        reads++;
        return data[i];
    }

    protected final void write(int i, int value) {
        writes++;
        data[i] = value;
    }

    // Dostep do bufora pomocniczego rowniez jest zliczany.
    protected final int readTemp(int[] buffer, int i) {
        reads++;
        return buffer[i];
    }

    protected final void writeTemp(int[] buffer, int i, int value) {
        writes++;
        buffer[i] = value;
    }

    protected final int compare(int a, int b) {
        comparisons++;
        return Integer.compare(a, b);
    }

    protected final void swap(int i, int j) {
        int a = read(i), b = read(j);
        write(i, b);
        write(j, a);
    }

    protected abstract void doSort();

    public final Result run(int[] input) {
        data = input.clone();
        comparisons = reads = writes = 0;
        long start = System.nanoTime();
        doSort();
        long elapsed = System.nanoTime() - start;
        boolean ok = isSorted(data);
        return new Result(getClass().getSimpleName(), data.length,
                comparisons+reads+writes, comparisons, reads, writes, elapsed, ok);
    }

    private static boolean isSorted(int[] a) {
        for (int i = 1; i < a.length; i++) {
            if (a[i - 1] > a[i]) {
                return false;
            }
        }
        return true;
    }
}

final class InsertionSort extends SortAlgorithm {

    @Override
    protected void doSort() {
        for (int i = 1; i < size(); i++) {
            int key = read(i);
            int j = i - 1;
            while (j >= 0) {
                int x = read(j);
                if (compare(x, key) <= 0) {
                    break;
                }
                write(j + 1, x);
                j--;
            }
            write(j + 1, key);
        }
    }
}

final class SelectionSort extends SortAlgorithm {

    @Override
    protected void doSort() {
        for (int i = 0; i < size() - 1; i++) {
            int min = i;
            for (int j = i + 1; j < size(); j++) {
                if (compare(read(j), read(min)) < 0) {
                    min = j;
                }
            }
            if (min != i) {
                swap(i, min);
            }
        }
    }
}

final class HeapSort extends SortAlgorithm {

    @Override
    protected void doSort() {
        int n = size();
        for (int i = n / 2 - 1; i >= 0; i--) {
            siftDown(i, n);
        }
        for (int end = n - 1; end > 0; end--) {
            swap(0, end);
            siftDown(0, end);
        }
    }

    private void siftDown(int root, int heapSize) {
        while (2 * root + 1 < heapSize) {
            int child = 2 * root + 1;
            if (child + 1 < heapSize
                    && compare(read(child), read(child + 1)) < 0) {
                child++;
            }
            if (compare(read(root), read(child)) >= 0) {
                return;
            }
            swap(root, child);
            root = child;
        }
    }
}

final class BadHeapSort extends SortAlgorithm {

    @Override
    protected void doSort() {
        int n = size();

        // Budowanie kopca przez kolejne wstawianie
        for (int i = 1; i < n; i++) {
            siftUp(i);
        }

        // Właściwe sortowanie
        for (int end = n - 1; end > 0; end--) {
            swap(0, end);
            siftDown(0, end);
        }
    }

    private void siftUp(int child) {
        while (child > 0) {
            int parent = (child - 1) / 2;

            if (compare(read(parent), read(child)) >= 0) {
                return;
            }

            swap(parent, child);
            child = parent;
        }
    }

    private void siftDown(int root, int heapSize) {
        while (2 * root + 1 < heapSize) {
            int child = 2 * root + 1;

            if (child + 1 < heapSize
                    && compare(read(child), read(child + 1)) < 0) {
                child++;
            }

            if (compare(read(root), read(child)) >= 0) {
                return;
            }

            swap(root, child);
            root = child;
        }
    }
}

final class QuickSort extends SortAlgorithm {

    @Override
    protected void doSort() {
        quickSort(0, size() - 1);
    }

    private void quickSort(int left, int right) {
        if (left >= right) {
            return;
        }

        int pivotIndex = partition(left, right);

        quickSort(left, pivotIndex - 1);
        quickSort(pivotIndex + 1, right);
    }

    private int partition(int left, int right) {
        int pivot = read(right);
        int i = left;

        for (int j = left; j < right; j++) {
            if (compare(read(j), pivot) <= 0) {
                if (i != j) {
                    swap(i, j);
                }
                i++;
            }
        }

        if (i != right) {
            swap(i, right);
        }
        return i;
    }
}

final class IterativeQuickSort extends SortAlgorithm {

    @Override
    protected void doSort() {
        int n = size();
        if (n < 2) {
            return;
        }

        // Własny stos przedziałów [left, right]
        int[] leftStack = new int[n];
        int[] rightStack = new int[n];
        int top = -1;

        int left = 0;
        int right = n - 1;

        while (true) {

            while (left < right) {
                int pivot = partition(left, right);

                int leftSize = pivot - left;
                int rightSize = right - pivot;

                if (leftSize < rightSize) {
                    // Większy prawy przedział na stos
                    if (pivot + 1 < right) {
                        ++top;
                        leftStack[top] = pivot + 1;
                        rightStack[top] = right;
                    }

                    // Mniejszy lewy przedział bezpośrednio
                    right = pivot - 1;

                } else {
                    // Większy lewy przedział na stos
                    if (left < pivot - 1) {
                        ++top;
                        leftStack[top] = left;
                        rightStack[top] = pivot - 1;
                    }

                    // Mniejszy prawy przedział bezpośrednio
                    left = pivot + 1;
                }
            }

            // Brak kolejnych przedziałów
            if (top < 0) {
                break;
            }

            // Pobranie przedziału ze stosu
            left = leftStack[top];
            right = rightStack[top];
            top--;
        }
    }

    private int partition(int left, int right) {
        int pivot = read(right);
        int i = left;

        for (int j = left; j < right; j++) {
            if (compare(read(j), pivot) <= 0) {
                if (i != j) {
                    swap(i, j);
                }
                i++;
            }
        }

        if (i != right) {
            swap(i, right);
        }
        return i;
    }
}

final class HybridQuickSort extends SortAlgorithm {

    private static final int THRESH = 8;

    @Override
    protected void doSort() {
        quickSort(0, size() - 1);
    }

    private void quickSort(int left, int right) {
        if (right - left + 1 <= THRESH) {
            insertionSort(left, right);
            return;
        }

        int pivot = partition(left, right);

        quickSort(left, pivot - 1);
        quickSort(pivot + 1, right);
    }

    private int partition(int left, int right) {
        int pivot = read(right);
        int i = left;

        for (int j = left; j < right; j++) {
            if (compare(read(j), pivot) <= 0) {
                if (i != j) {
                    swap(i, j);
                }
                i++;
            }
        }

        if (i != right) {
            swap(i, right);
        }
        return i;
    }

    private void insertionSort(int left, int right) {
        for (int i = left + 1; i <= right; i++) {
            int value = read(i);
            int j = i - 1;

            while (j >= left
                    && compare(read(j), value) > 0) {
                write(j + 1, read(j));
                j--;
            }

            write(j + 1, value);
        }
    }
}

final class MergeSort extends SortAlgorithm {

    private int[] temp;

    @Override
    protected void doSort() {
        temp = new int[size()];
        mergeSort(0, size());
        temp = null;
    }

    // Sortuje przedział [left, right)
    private void mergeSort(int left, int right) {
        if (right - left <= 1) return;

        int mid = left + (right - left) / 2;

        mergeSort(left, mid);
        mergeSort(mid, right);
        merge(left, mid, right);
    }

    // Scala dwa uporządkowane przedziały
    // [left, mid) oraz [mid, right)
    private void merge(int left, int mid, int right) {
        int i = left;
        int j = mid;
        int k = left;

        while (i < mid && j < right) {
            if (compare(read(i), read(j)) <= 0) {
                writeTemp(temp, k++, read(i++));
            } else {
                writeTemp(temp, k++, read(j++));
            }
        }

        while (i < mid) {
            writeTemp(temp, k++, read(i++));
        }

        while (j < right) {
            writeTemp(temp, k++, read(j++));
        }

        for (k = left; k < right; k++) {
            write(k, readTemp(temp, k));
        }
    }
}

final class IterativeMergeSort extends SortAlgorithm {

    private int[] temp;

    @Override
    protected void doSort() {
        int n = size();
        temp = new int[n];

        // Kolejne długości scalanych bloków: 1, 2, 4, 8...
        for (int width = 1; width < n; ) {

            for (int left = 0; left < n; left += 2 * width) {
                int mid = Math.min(left + width, n);
                int right = Math.min(left + 2 * width, n);

                if (mid < right) {
                    merge(left, mid, right);
                }
            }

            // Zabezpieczenie przed przepełnieniem int
            if (width > n / 2) break;
            width *= 2;
        }

        temp = null;
    }

    // Scala uporządkowane przedziały
    // [left, mid) i [mid, right)
    private void merge(int left, int mid, int right) {
        int i = left;
        int j = mid;
        int k = left;

        while (i < mid && j < right) {
            if (compare(read(i), read(j)) <= 0) {
                writeTemp(temp, k++, read(i++));
            } else {
                writeTemp(temp, k++, read(j++));
            }
        }

        while (i < mid) {
            writeTemp(temp, k++, read(i++));
        }

        while (j < right) {
            writeTemp(temp, k++, read(j++));
        }

        for (k = left; k < right; k++) {
            write(k, readTemp(temp, k));
        }
    }
}

final class OptimizedMergeSort extends SortAlgorithm {
    private int[] temp;

    @Override
    protected void doSort() {
        int n = size();
        if (n < 2) return;

        temp = new int[n];
        try {
            boolean fromData = true;
            for (long width = 1; width < n; width *= 2) {
                for (long start = 0; start < n; start += 2 * width) {
                    int left = (int) start;
                    int mid = (int) Math.min(start + width, n);
                    int right = (int) Math.min(start + 2 * width, n);
                    merge(left, mid, right, fromData);
                }
                fromData = !fromData;
            }

            // Po nieparzystej liczbie przebiegow wynik jest w temp.
            if (!fromData) {
                for (int i = 0; i < n; i++) write(i, readTemp(temp, i));
            }
        } finally {
            temp = null;
        }
    }

    private int get(int i, boolean fromData) {
        return fromData ? read(i) : readTemp(temp, i);
    }

    private void put(int i, int value, boolean toData) {
        if (toData) write(i, value);
        else writeTemp(temp, i, value);
    }

    // Scala [left, mid) i [mid, right), piszac do drugiego bufora.
    // Dziala takze dla mid == right (kopiowanie niesparowanego bloku).
    private void merge(int left, int mid, int right, boolean fromData) {
        int i = left, j = mid, k = left;
        boolean toData = !fromData;

        while (i < mid && j < right) {
            int a = get(i, fromData);
            int b = get(j, fromData);
            if (compare(a, b) <= 0) {
                put(k++, a, toData);
                i++;
            } else {
                put(k++, b, toData);
                j++;
            }
        }
        while (i < mid) put(k++, get(i++, fromData), toData);
        while (j < right) put(k++, get(j++, fromData), toData);
    }
}


