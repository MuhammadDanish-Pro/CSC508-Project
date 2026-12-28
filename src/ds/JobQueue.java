public class JobQueue{
    private Node front, rear;
    private int size;

    public JobQueue(){
        front = rear = null;
        size = 0;
    }

    public boolean isEmpty(){
        return size == 0;
    }

    //Insert at rear
    public void enqueue(Object obj){
        Node newNode = new Node(obj);

        if(isEmpty()){
            front = rear = newNode;
        } else{
            rear.next = newNode;
            rear = newNode;
        }

        size++;
    }

    //Insert at front
    public Object dequeue(){
        if(isEmpty()){
            return null;
        }

        Object removedData = front.data;
        front = front.next;
        size--;

        //To reset the rear if the queue becomes empty after removal
        if(isEmpty()){
            rear = null;
        }

        return removedData;
    }

    //Return front data without removing it
    public Object getFirst(){
        if(isEmpty()){
            return null;
        }

    return front.data;
    }

    //Return rear data without removing it
    public Object getLast(){
        if(isEmpty()){
            return null;
        }

        return rear.data;
    }

    public int getSize(){
        return size;
    }

    public void clear(){
        front = rear = null;
    }

    public boolean contains(Object obj){
        Node current = front;

        while(current != null){
            if(obj == null ? current.data == null : obj.equals(current.data)){
                return true;
            }

            current = current.next;
        }

        return false;
    }
}