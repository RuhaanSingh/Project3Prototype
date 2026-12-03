package turnabout.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Holds one player's name and hand. Name rules are checked by GameModel.
 *
 * @author Raul (GenAI-assisted, see README)
 * @version Dec 2026
 */
public class Player
{
    private final String name;
    private final List<Card> hand = new ArrayList<>();

    /**
     * Creates a player with an empty hand.
     *
     * @param name the player's name
     */
    public Player(String name)
    {
        this.name = name;
    }

    /**
     * Gets the player's name.
     *
     * @return the name
     */
    public String getName()
    {
        return name;
    }

    /**
     * Gets a read-only view of the hand; only Player's own methods can
     * change it.
     *
     * @return the hand, in order, as an unmodifiable list
     */
    public List<Card> getHand()
    {
        return Collections.unmodifiableList(hand);
    }

    /**
     * Adds a card to the end of the hand.
     *
     * @param c the card to add
     * @throws IllegalArgumentException if c is null
     */
    public void addCard(Card c)
    {
        if (c == null)
        {
            throw new IllegalArgumentException("Cannot add a null card");
        }
        hand.add(c);
    }

    /**
     * Removes and returns the card at an index.
     *
     * @param index the 0-based position in the hand
     * @return the card that was removed
     * @throws IndexOutOfBoundsException if index is outside the hand
     */
    public Card removeCard(int index)
    {
        if (index < 0 || index >= hand.size())
        {
            throw new IndexOutOfBoundsException("No card at index " + index);
        }
        return hand.remove(index);
    }
}
