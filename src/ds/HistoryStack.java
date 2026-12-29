public class HistoryStack {
    private Node stackTop;
    private int size;

    public HistoryStack() {
        stackTop = null;
        size = 0;
    }

    public boolean isEmpty(){
        return size == 0;
    }

    //Push onto top of stack (LIFO)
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

    //Pop and return item
    public Object pop() {   
        if (isEmpty()) {
            return null;
        }

        Object removedData = stackTop.data;
        stackTop = stackTop.next;
        size--;
        return removedData;
    }

    //View top item without removing it
    public Object peek() {
        if (isEmpty()) {
            return null;
        }

        return stackTop.data;
    }

    public int getSize() {
        return size;
    }

    //clear entire stack 
    public void clear() {
        stackTop = null;
        size = 0;
    }
}
