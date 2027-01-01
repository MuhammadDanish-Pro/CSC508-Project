package ds;

import model.PrintJob;

import java.util.ArrayList;
import java.util.List;

public class HistoryStack {
    private Node stackTop;
    private int size;

    public HistoryStack() {
        stackTop = null;
        size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // Push onto top of stack (LIFO)
    public void push(Object data) {
        Node newNode = new Node(data);
        if (isEmpty()) {
            stackTop = newNode;
        } else {
            newNode.next = stackTop;
            stackTop = newNode;
        }
        size++;
    }

    // Pop and return item
    public Object pop() {
        if (isEmpty()) {
            return null;
        }

        Object removedData = stackTop.data;
        stackTop = stackTop.next;
        size--;
        return removedData;
    }

    // View top item without removing it
    public Object peek() {
        if (isEmpty()) {
            return null;
        }

        return stackTop.data;
    }

    public int getSize() {
        return size;
    }

    // Clear entire stack
    public void clear() {
        stackTop = null;
        size = 0;
    }

    // Return all items from top to bottom (LIFO order)
    public List<Object> toList() {
        List<Object> list = new ArrayList<>();
        Node current = stackTop;

        while (current != null) {
            list.add(current.data);
            current = current.next;
        }

        return list;
    }

    // Find a PrintJob in history by its Job ID (case-insensitive)
    public Object findById(String id) {
        if (id == null) {
            return null;
        }

        Node current = stackTop;
        while (current != null) {
            if (current.data instanceof PrintJob) {
                PrintJob job = (PrintJob) current.data;
                if (id.equalsIgnoreCase(job.getJobId())) {
                    return job;
                }
            }
            current = current.next;
        }

        return null;
    }
}
