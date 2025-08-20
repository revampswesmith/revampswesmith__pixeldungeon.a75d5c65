import java.util.Iterator;

public class Map<K, V> implements Iterable<K> {
    private K k1;
    private K k2;
    private V v1;
    private V v2;
    private int freeIdx = 0;
    private static Object PRESENT1 = new Object();
    private static Object PRESENT2 = new Object();


    private List<V> values;

    private int capacity = 0;

    public Map() {
        k1 = (K) PRESENT1;
        k2 = (K) PRESENT2;
    }

    private Map(int capacity) {
        k1 = (K) PRESENT1;
        k2 = (K) PRESENT2;
    }

    public V put(K key, V value) {
        V ret = null;
        if (key == null)
            return ret;
        if (value == null)
            return ret;
        if (key.equals(k1)) {
            ret = v1;
            v1 = value;
        } else if (key.equals(k2)) {
            ret = v2;
            v2 = value;
        } else {
            if (freeIdx == 0) {
                k1 = key;
                v1 = value;
                freeIdx = 1;
            } else {
                k2 = key;
                v2 = value;
                freeIdx = 0;
            }
        }
        return ret;
    }

    public boolean containsKey(Object o) {
        if (o == null)
            return false;
        if (k1.equals(o))
            return true;
        return k2.equals(o);
    }

    @Override
    public Iterator<K> iterator() {
        Iterator<K> it = new Iterator<K>() {

            private K cur = k1;

            @Override
            public boolean hasNext() {
                return false;
            }

            @Override
            public K next() {
                return cur;
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
        return it;
    }

    public V get(K key) {
        if (key == null)
            return null;
        if (k1.equals(key))
            return v1;
        if (k2.equals(key))
            return v2;
        return null;
    }

    public int size() {
        int size = 0;
        if (k1 != (K) PRESENT1)
            size++;
        if (k2 != (K) PRESENT2)
            size++;
        System.out.println("SIZE: " + size);
        return size;
    }


    public Object remove(Object key) {
        if (key == null)
            return null;
        V old = null;
        if (k1.equals(key)) {
            System.out.println("EQUALS K1");
            k1 = (K) PRESENT1;
            old = v1;
            v1 = null;
        } else if (k2.equals(key)) {
            System.out.println("EQUALS K2");
            k2 = (K) PRESENT2;
            old = v2;
            v2 = null;
        }
        return old;
    }
}