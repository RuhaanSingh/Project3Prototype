package turnabout.model;

import java.util.NoSuchElementException;

/**
 * Our own singly linked FIFO queue with head and tail references.
 * enqueue, dequeue, peek, isEmpty and size are all O(1); reverse is O(n).
 * The front of the queue is the head; the back is the tail.
 *
 * @param <T> the type of item the queue holds
 * @author Raul (GenAI-assisted, see README)
 * @version Dec 2026
 */
public class LinkedQueue<T>
{
    /**
     * One link in the chain. Private so nothing outside can break the links.
     *
     * @param <T> the type of item the node holds
     */
    private static class Node<T>
    {
        private final T value;
        private Node<T> next;

        /**
         * Creates a node with no next link.
         *
         * @param value the item to hold
         */
        Node(T value)
        {
            this.value = value;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    /**
     * Creates an empty queue.
     */
    public LinkedQueue()
    {
        head = null;
        tail = null;
        size = 0;
    }

    /**
     * Adds an item at the back of the queue.
     *
     * @param item the item to add
     * @throws IllegalArgumentException if item is null
     */
    public void enqueue(T item)
    {
        if (item == null)
        {
            throw new IllegalArgumentException("Cannot enqueue null");
        }
        Node<T> node = new Node<>(item);
        if (tail == null)
        {
            head = node;
        }
        else
        {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    /**
     * Removes and returns the item at the front of the queue. When the last
     * item is removed, tail is cleared too, so the queue can be reused.
     *
     * @return the item that was at the front
     * @throws NoSuchElementException if the queue is empty
     */
    public T dequeue()
    {
        if (head == null)
        {
            throw new NoSuchElementException("Queue is empty");
        }
        T value = head.value;
        head = head.next;
        if (head == null)
        {
            tail = null;
        }
        size--;
        return value;
    }

    /**
     * Returns the item at the front without removing it.
     *
     * @return the item at the front
     * @throws NoSuchElementException if the queue is empty
     */
    public T peek()
    {
        if (head == null)
        {
            throw new NoSuchElementException("Queue is empty");
        }
        return head.value;
    }

    /**
     * Reverses the queue in place, so the back becomes the front. Every item
     * is dequeued onto a LinkedStack, then popped back in, so the last item
     * in comes out first. Only enqueue and dequeue are used, so head, tail
     * and size stay correct. Does nothing on a queue with 0 or 1 items.
     */
    public void reverse()
    {
        if (size < 2)
        {
            return;
        }
        LinkedStack<T> stack = new LinkedStack<>();
        while (!isEmpty())
        {
            stack.push(dequeue());
        }
        while (!stack.isEmpty())
        {
            enqueue(stack.pop());
        }
    }

    /**
     * Checks whether the queue has no items.
     *
     * @return true if the queue is empty
     */
    public boolean isEmpty()
    {
        return size == 0;
    }

    /**
     * Gets the number of items in the queue.
     *
     * @return the number of items
     */
    public int size()
    {
        return size;
    }
}
