package hash;

/**
 *
 * @author jstar
 */
public interface IntMap {

    String get(int key);

    String put(int key, String value);

    String remove(int key);

    int size();

    void checkInvariants();
}
