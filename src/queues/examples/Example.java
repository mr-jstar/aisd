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

    private static void runTest(HandlePriorityQueue<String> q) {
        Queue<String> standardView = q;
        standardView.offer("Ala");
        standardView.offer("ma");
        HandlePriorityQueue.Handle<String> h = q.insert("qota");
        q.decreaseKey(h, "kota");
        System.out.print(q.getClass().getSimpleName() + ": ");
        while (!q.isEmpty()) {
            System.out.print(q.poll() + " ");
        }
        System.out.print("\n");
    }
}
