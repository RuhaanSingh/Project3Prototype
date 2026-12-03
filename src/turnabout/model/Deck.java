package turnabout.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Holds the draw pile and discard pile, shuffles, draws, and reshuffles the
 * discard pile when the draw pile runs out. Both piles keep their top card
 * at the end of the list, so drawing and discarding are O(1).
 *
 * @author Raul (GenAI-assisted, see README)
 * @version Dec 2026
 */
public class Deck
{
    /** Reverse cards of each color in the standard deck. */
    public static final int REVERSES_PER_COLOR = 1;

    /** Skip cards of each color in the standard deck. */
    public static final int SKIPS_PER_COLOR = 1;

    /**
     * Cards in the standard deck: 40 number cards plus 4 Reverse cards and
     * 4 Skip cards.
     */
    public static final int STANDARD_SIZE =
        40 + 4 * REVERSES_PER_COLOR + 4 * SKIPS_PER_COLOR;

    private final List<Card> drawPile = new ArrayList<>();
    private final List<Card> discardPile = new ArrayList<>();
    private final Random rng;

    /**
     * Builds the standard 48-card deck (4 colors x numbers 0-9, plus one
     * Reverse card and one Skip card of each color) and shuffles it. Same
     * as standard(rng).
     *
     * @param rng the random source used to shuffle
     * @throws IllegalArgumentException if rng is null
     */
    public Deck(Random rng)
    {
        if (rng == null)
        {
            throw new IllegalArgumentException("Random cannot be null");
        }
        this.rng = rng;
        for (CardColor color : CardColor.values())
        {
            for (int n = 0; n <= 9; n++)
            {
                drawPile.add(new Card(color, n));
            }
            for (int r = 0; r < REVERSES_PER_COLOR; r++)
            {
                drawPile.add(Card.reverse(color));
            }
            for (int k = 0; k < SKIPS_PER_COLOR; k++)
            {
                drawPile.add(Card.skip(color));
            }
        }
        Collections.shuffle(drawPile, rng);
    }

    /**
     * A deck with a known order, for tests: the first card in the list is
     * drawn first. It is not shuffled; rng is still used if the discard pile
     * is ever reshuffled.
     *
     * @param cardsInDrawOrder the cards, first to be drawn first
     * @param rng the random source used if the discard pile is reshuffled
     * @throws IllegalArgumentException if either argument is null, the list
     *         is empty, or the list contains null
     */
    public Deck(List<Card> cardsInDrawOrder, Random rng)
    {
        if (cardsInDrawOrder == null || cardsInDrawOrder.isEmpty())
        {
            throw new IllegalArgumentException("Card list cannot be null or empty");
        }
        if (rng == null)
        {
            throw new IllegalArgumentException("Random cannot be null");
        }
        this.rng = rng;
        for (int i = cardsInDrawOrder.size() - 1; i >= 0; i--)
        {
            Card c = cardsInDrawOrder.get(i);
            if (c == null)
            {
                throw new IllegalArgumentException("Card list cannot contain null");
            }
            drawPile.add(c);
        }
    }

    /**
     * Builds the standard shuffled 48-card deck.
     *
     * @param rng the random source used to shuffle
     * @return a new standard deck
     * @throws IllegalArgumentException if rng is null
     */
    public static Deck standard(Random rng)
    {
        return new Deck(rng);
    }

    /**
     * Draws the top card. If the draw pile is empty, first shuffles every
     * discard except the top one back into the draw pile.
     *
     * @return the card, or null if there is nothing left to draw at all
     */
    public Card draw()
    {
        if (drawPile.isEmpty())
        {
            reshuffleDiscards();
        }
        if (drawPile.isEmpty())
        {
            return null;
        }
        return drawPile.remove(drawPile.size() - 1);
    }

    /**
     * Puts a card on top of the discard pile.
     *
     * @param c the card to discard
     * @throws IllegalArgumentException if c is null
     */
    public void discard(Card c)
    {
        if (c == null)
        {
            throw new IllegalArgumentException("Cannot discard a null card");
        }
        discardPile.add(c);
    }

    /**
     * Gets the card on top of the discard pile.
     *
     * @return the top card, or null if nothing has been discarded
     */
    public Card topCard()
    {
        if (discardPile.isEmpty())
        {
            return null;
        }
        return discardPile.get(discardPile.size() - 1);
    }

    /**
     * Shuffles every discard except the top one back into the draw pile.
     * Does nothing when only the top card (or nothing) is left, because the
     * top card must stay visible.
     */
    private void reshuffleDiscards()
    {
        if (discardPile.size() <= 1)
        {
            return;
        }
        Card top = discardPile.remove(discardPile.size() - 1);
        drawPile.addAll(discardPile);
        discardPile.clear();
        discardPile.add(top);
        Collections.shuffle(drawPile, rng);
    }
}
