package datastructures;

import model.Reservation;

public class ReservationQueue {
    private final Reservation[] queue;
    private int front;
    private int rear;
    private int size;

    public ReservationQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Queue capacity must be positive.");
        queue = new Reservation[capacity];
        front = 0;
        rear = -1;
        size = 0;
    }

    public boolean enqueue(Reservation reservation) {
        if (reservation == null || isFull()) return false;
        rear = (rear + 1) % queue.length;
        queue[rear] = reservation;
        size++;
        return true;
    }

    public Reservation dequeue() {
        if (isEmpty()) return null;
        Reservation result = queue[front];
        queue[front] = null;
        front = (front + 1) % queue.length;
        size--;
        if (size == 0) { front = 0; rear = -1; }
        return result;
    }

    public Reservation peek() { return isEmpty() ? null : queue[front]; }
    public boolean isEmpty() { return size == 0; }
    public boolean isFull() { return size == queue.length; }
    public int getSize() { return size; }
    public int getCapacity() { return queue.length; }

    public boolean removeReservation(String reservationId) {
        if (reservationId == null || isEmpty()) return false;
        Reservation[] kept = new Reservation[queue.length];
        int keptCount = 0;
        boolean removed = false;
        while (!isEmpty()) {
            Reservation current = dequeue();
            if (!removed && current.getReservationId().equalsIgnoreCase(reservationId.trim())) {
                removed = true;
            } else {
                kept[keptCount++] = current;
            }
        }
        for (int i = 0; i < keptCount; i++) enqueue(kept[i]);
        return removed;
    }

    public void displayQueue() {
        for (int i = 0; i < size; i++) {
            Reservation item = queue[(front + i) % queue.length];
            if (item != null) item.displayReservation();
        }
    }
}

