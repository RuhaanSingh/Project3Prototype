package turnabout.model;

import java.util.NoSuchElementException;

/**
 * Our own singly linked LIFO stack. push, pop, peek, isEmpty and size are
 * all O(1). Used by LinkedQueue.reverse().
 *
 * @param <T> the type of item the stack holds
 * @author Raul (GenAI-assisted, see README)
 * @version Dec 2026
 */
public class LinkedStack<T>
{
    /**
     * One link in the chain. Private so nothing outside can break the links.
     *
     * @param <T> the type of item the node holds
     */
    private static class Node<T>
    {
        private final T value;
        private final Node<T> next;

        /**
         * Creates a node.
         *
         * @param value the item to hold
         * @param next the node below this one, or null
         */
        Node(T value, Node<T> next)
        {
            this.value = value;
            this.next = next;
        }
    }

    private Node<T> top;
    private int size;

    /**
     * Creates an empty stack.
     */
    public LinkedStack()
    {
        top = null;
        size = 0;
    }

    /**
     * Puts an item on top of the stack.
     *
     * @param item the item to push
     * @throws IllegalArgumentException if item is null
     */
    public void push(T item)
    {
        if (item == null)
        {
            throw new IllegalArgumentException("Cannot push null");
        }
        top = new Node<>(item, top);
        size++;
    }

    /**
     * Removes and returns the item on top of the stack.
     *
     * @return the item that was on top
     * @throws NoSuchElementException if the stack is empty
     */
    public T pop()
    {
        if (top == null)
        {
            throw new NoSuchElementException("Stack is empty");
        }
        T value = top.value;
        top = top.next;
        size--;
        return value;
    }

    /**
     * Returns the item on top without removing it.
     *
     * @return the item on top
     * @throws NoSuchElementException if the stack is empty
     */
    public T peek()
    {
        if (top == null)
        {
            throw new NoSuchElementException("Stack is empty");
        }
        return top.value;
    }

    /**
     * Checks whether the stack has no items.
     *
     * @return true if the stack is empty
     */
    public boolean isEmpty()
    {
        return size == 0;
    }

    /**
     * Gets the number of items on the stack.
     *
     * @return the number of items
     */
    public int size()
    {
        return size;
    }
}
