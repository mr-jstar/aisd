package sortowanie;

/**
 *
 * @author jstar
 */
public class ParallelQ {
    private Object [] q = new Object[1000];
    private int n = 0;
    
    public boolean empty() {
        return n == 0;
    }
    
    public synchronized void add( Object o ) {
        if( n == q.length )
            doubleSize();
        q[n++] = o;
        notify();
    }
    
    public synchronized Object get() throws InterruptedException {
        while( n == 0 )
            wait();
        return q[--n];
    }
    
    private void doubleSize() {
        Object [] nq = new Object[q.length*2];
        System.arraycopy(q, 0, nq, 0, n);
        q = nq;
    }

}
