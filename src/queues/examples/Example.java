package queues.examples;

/**
 *
 * @author jstar
 */
import java.util.Queue;
import queues.BinaryHeapQueue;
import queues.FibonacciHeapQueue;
import queues.HandlePriorityQueue;

public final class Example {

    public static void main(String[] args) {
        runTest(new BinaryHeapQueue<>());
        runTest(new FibonacciHeapQueue<>());
    }

    private static void runTest(HandlePriorityQueue<Integer> q) {
        Queue<Integer> standardView = q;
        standardView.offer(8);
        standardView.offer(3);
        HandlePriorityQueue.Handle h = q.insert(10);
        q.decreaseKey(h, 1);
        System.out.print(q.getClass().getSimpleName() + ": ");
        while (!q.isEmpty()) {
            System.out.print(q.poll() + " ");
        }
        System.out.println(); // 1 3 8
    }
}
