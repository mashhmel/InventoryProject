package inventory;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class ProductLinkedList implements Iterable<Product> {

    private static class Node {
        Product data;
        Node    next;
        Node(Product data) { this.data = data; }
    }

    private Node head;
    private int  size;

    public void addLast(Product p) {
        Node node = new Node(p);
        if (head == null) {
            head = node;
        } else {
            Node cur = head;
            while (cur.next != null) cur = cur.next;
            cur.next = node;
        }
        size++;
    }

    public Product find(String productId) {
        Node cur = head;
        while (cur != null) {
            if (cur.data.getProductId().equals(productId)) return cur.data;
            cur = cur.next;
        }
        return null;
    }

    public boolean remove(String productId) {
        if (head == null) return false;
        if (head.data.getProductId().equals(productId)) {
            head = head.next;
            size--;
            return true;
        }
        Node cur = head;
        while (cur.next != null) {
            if (cur.next.data.getProductId().equals(productId)) {
                cur.next = cur.next.next;
                size--;
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    public int     size()    { return size; }
    public boolean isEmpty() { return size == 0; }

    public void clear() { head = null; size = 0; }

    @Override
    public Iterator<Product> iterator() {
        return new Iterator<>() {
            Node cur = head;
            public boolean hasNext() { return cur != null; }
            public Product next() {
                if (!hasNext()) throw new NoSuchElementException();
                Product p = cur.data;
                cur = cur.next;
                return p;
            }
        };
    }
}