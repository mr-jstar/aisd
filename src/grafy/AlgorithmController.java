package grafy;

import javax.swing.*;

/**
 * Steruje wykonywaniem kolejnych kroków
 *
 * @author jstar/chatgpt
 */
class AlgorithmController {

    final AlgorithmFrame frame;
    Thread worker;
    boolean running;
    int permits;
    volatile int delay = 2000;  // domyślne opóźnienie - możena je zmniejszać i zwiększać (do nieskończoności)
    int count;

    AlgorithmController(AlgorithmFrame f) {
        frame = f;
    }

    synchronized void start() {
        running = true;
        notifyAll();
    }

    synchronized void pause() {
        running = false;
        permits = 0;
        notifyAll();
    }

    synchronized void next() {
        running = false;
        permits++;
        notifyAll();
    }

    synchronized void speed(int d) {
        delay = d;
        notifyAll();
    }

    void cancel() {
        if (worker != null) {
            worker.interrupt();
        }
    }

    void step(AlgorithmState s) throws InterruptedException {
        synchronized (this) {
            while (permits == 0 && (!running || delay < 0)) {
                wait();
            }
            if (permits > 0) {
                permits--;
            }
        }
        int number = ++count;
        SwingUtilities.invokeLater(() -> {
            if (frame.controller == this) {
                frame.showState(s, number);
            }
        });
        synchronized (this) {
            if (running && delay > 0) {
                wait(delay);
            }
        }
        if (Thread.interrupted()) {
            throw new InterruptedException();
        }
    }
}
