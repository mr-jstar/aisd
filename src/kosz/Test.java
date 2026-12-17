package kosz;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author jstar
 */
public class Test {

    public static void main(String[] args) {
        Map<String, Integer> count = new HashMap<>();
        List<String> l = List.of("kot", "pies", "kot");
        for (String word : l) {  // kot -> 1, pies -> 1
            count.put(word, 1);
        }
        for (Map.Entry<String, Integer> e : count.entrySet()) {
            System.out.println(e.getKey() + ": " + e.getValue());
        }
        count.clear();
        for (String word : l) {  // kot -> 2, pies -> 1
            count.merge(word, 1, Integer::sum);
        }
        for (Map.Entry<String, Integer> e : count.entrySet()) {
            System.out.println(e.getKey() + ": " + e.getValue());
        }

        String a = new String("kot");
        String b = new String("kot");
        System.out.println(a == b); // false
        System.out.println(a.equals(b)); // true
        Map<String, Integer> m = new HashMap<>();
        m.put(a, 1);
        m.put(b, 2);
        System.out.println(m.get(a));
    }

}
