import java.util.Iterator;

public class List<E> implements Iterable<E>{
    private Node head; // head of list
    private int size;

    /* Linked list Node*/
    class Node<E> {
        E data;
        Node next;

        // Constructor to create a new node
        // Next is by default initialized
        // as null
//        Node(E d) { data = d; }
    }

    public int size() {
        return size;
    }

    public void add(E e) {
        if (e == null)
            return;
        if (head == null) {
            head = new Node();
            head.data = e;
            size++;
            return;
        }
        Node n = head;
        while(n.next != null)
            n = n.next;
        n.next = new Node();
        n.next.data = e;
        size++;
    }

    @Override
    public Iterator<E> iterator() {
        Iterator<E> it = new Iterator<E>() {

            private Node cur = head;

            @Override
            public boolean hasNext() {
                return cur != null;
            }

            @Override
            public E next() {
                E ret = (E) cur.data;
                cur = cur.next;
                return ret;
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
        return it;
    }

    public void clear() {
        head = null;
    }

    public boolean contains(Object o) {
        if (o == null)
            return false;
        if (head == null)
            return false;
        Node n = head;
        if (n.data.equals(o))
            return true;
        while (n != null) {
            if (n.data.equals(o))
                return true;
            n = n.next;
        }
        return false;
    }

    public Object get(int i) {
        if (i < 0)
            return null;
        if (i == 0)
            return head.data;
        int j = 0;
        Node n = head;
        while ((j < i) && (n.next != null)) {
            n = n.next;
            j++;
        }
        if (j == i)
            return n.data;
        return null;
    }

    public int indexOf(E e) {
        if (head == null)
            return -1;
        if (head.data.equals(e))
            return 0;
        int j = 0;
        Node n = head;
        while (n.next != null) {
            j++;
            if (n.next.data.equals(e))
                return j;
            n = n.next;
        }
        return -1;
    }

    public Object remove(int i) {
        if (i < 0)
            return null;
        if (i == 0) {
            if (head == null)
                return null;
            head = head.next;
            size--;
            return head;
        }
        int j = 0;
        Node n = head;
        while (n.next != null) {
            j++;
            if (i == j) {
                Object ret = n.next;
                n.next = n.next.next;
                size--;
                return ret;
            }
            n = n.next;
        }
        return null;
    }


    public Object remove(Object o) {
        if (head.data.equals(o)) {
            head = head.next;
            size--;
            return o;
        }
        Node n = head;
        while (n.next != null) {
            if (n.next.data.equals(o)) {
                n.next = n.next.next;
                size--;
                return o;
            }
        }
        return null;
    }

}