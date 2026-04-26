package inventory;

import java.util.EmptyStackException;

public class ActionStack<T> {

    private Object[] data;
    private int      top;
    private static final int INITIAL_CAPACITY = 8;

    public ActionStack() {
        data = new Object[INITIAL_CAPACITY];
        top  = -1;
    }

    public void push(T item) {
        if (top + 1 == data.length) resize();
        data[++top] = item;
    }

    @SuppressWarnings("unchecked")
    public T pop() {
        if (isEmpty()) throw new EmptyStackException();
        T item      = (T) data[top];
        data[top--] = null;
        return item;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) throw new EmptyStackException();
        return (T) data[top];
    }

    public boolean isEmpty() { return top == -1; }
    public int     size()    { return top + 1; }

    private void resize() {
        Object[] bigger = new Object[data.length * 2];
        System.arraycopy(data, 0, bigger, 0, data.length);
        data = bigger;
    }
}