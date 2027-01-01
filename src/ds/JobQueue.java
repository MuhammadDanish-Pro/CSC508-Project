package ds;

import model.PrintJob;

import java.util.ArrayList;
import java.util.List;

public class JobQueue {
    private Node front, rear;
    private int size;

    public JobQueue() {
        front = rear = null;
        size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    //Insert at rear
    public void enqueue(Object obj) {
        Node newNode = new Node(obj);

        if (isEmpty()) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }

        size++;
    }

    //Remove from front
    public Object dequeue() {
        if (isEmpty()) {
            return null;
        }

        Object removedData = front.data;
        front = front.next;
        size--;

        //To reset the rear if the queue becomes empty after removal
        if (isEmpty()) {
            rear = null;
        }

        return removedData;
    }

    //Return front data without removing it
    public Object getFirst() {
        if (isEmpty()) {
            return null;
        }

        return front.data;
    }

    //Return rear data without removing it
    public Object getLast() {
        if (isEmpty()) {
            return null;
        }

        return rear.data;
    }

    public int getSize() {
        return size;
    }

    public void clear() {
        front = rear = null;
        size = 0;
    }

    public boolean contains(Object obj) {
        Node current = front;

        while (current != null) {
            if (obj == null ? current.data == null : obj.equals(current.data)) {
                return true;
            }

            current = current.next;
        }

        return false;
    }

    //Return all items in FIFO order
    public List<Object> toList() {
        List<Object> list = new ArrayList<>();
        Node current = front;

        while (current != null) {
            list.add(current.data);
            current = current.next;
        }

        return list;
    }

    //Find a queued PrintJob by its Job ID (case-insensitive)
    public Object findById(String id) {
        if (id == null) {
            return null;
        }

        Node current = front;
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

    //Remove a queued PrintJob by its Job ID (case-insensitive)
    public boolean removeById(String id) {
        if (isEmpty() || id == null) {
            return false;
        }

        Node current = front;
        Node previous = null;

        while (current != null) {
            if (current.data instanceof PrintJob) {
                PrintJob job = (PrintJob) current.data;
                if (id.equalsIgnoreCase(job.getJobId())) {
                    if (previous == null) {
                        // Removing the front node
                        front = current.next;
                        if (front == null) {
                            rear = null;
                        }
                    } else {
                        previous.next = current.next;
                        if (current == rear) {
                            rear = previous;
                        }
                    }
                    size--;
                    return true;
                }
            }
            previous = current;
            current = current.next;
        }

        return false;
    }
}
