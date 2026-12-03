package turnabout.model;

/**
 * One immutable playing card. A card is a number card (a color and a
 * number from 0 to 9), a Reverse card, or a Skip card (a color and no
 * number).
 *
 * @author Ruhaan Singh
 * @version Nov 2026
 */
public class Card
{
    /** The value getNumber() returns for a Reverse or Skip card. */
    private static final int NO_NUMBER = -1;

    private final CardColor color;
    private final int number;
    private final boolean reverse;
    private final boolean skip;

    /**
     * Creates a number card.
     *
     * @param color the card's color
     * @param number the card's number, 0 to 9
     * @throws IllegalArgumentException if color is null or number is not
     *         0 to 9
     */
    public Card(CardColor color, int number)
    {
        if (color == null)
        {
            throw new IllegalArgumentException("Color must not be null");
        }
        if (number < 0 || number > 9)
        {
            throw new IllegalArgumentException("Number must be 0 to 9");
        }
        this.color = color;
        this.number = number;
        this.reverse = false;
        this.skip = false;
    }

    /**
     * Builds a Reverse or Skip card. Only reached through the reverse and
     * skip factories, which have already checked the color.
     *
     * @param color the card's color, not null
     * @param reverse true for a Reverse card, false for a Skip card
     */
    private Card(CardColor color, boolean reverse)
    {
        this.color = color;
        this.number = NO_NUMBER;
        this.reverse = reverse;
        this.skip = !reverse;
    }

    /**
     * Creates a Reverse card of the given color.
     *
     * @param color the card's color
     * @return a new Reverse card
     * @throws IllegalArgumentException if color is null
     */
    public static Card reverse(CardColor color)
    {
        if (color == null)
        {
            throw new IllegalArgumentException("Color must not be null");
        }
        return new Card(color, true);
    }

    /**
     * Creates a Skip card of the given color.
     *
     * @param color the card's color
     * @return a new Skip card
     * @throws IllegalArgumentException if color is null
     */
    public static Card skip(CardColor color)
    {
        if (color == null)
        {
            throw new IllegalArgumentException("Color must not be null");
        }
        return new Card(color, false);
    }

    /**
     * Gets the color of this card.
     *
     * @return the card's color
     */
    public CardColor getColor()
    {
        return color;
    }

    /**
     * Gets the number on this card.
     *
     * @return the card's number, or -1 for a Reverse or Skip card
     */
    public int getNumber()
    {
        return number;
    }

    /**
     * Tells whether this is a Reverse card.
     *
     * @return true for a Reverse card, false otherwise
     */
    public boolean isReverse()
    {
        return reverse;
    }

    /**
     * Tells whether this is a Skip card.
     *
     * @return true for a Skip card, false otherwise
     */
    public boolean isSkip()
    {
        return skip;
    }

    /**
     * Checks whether this card can be played on another card. Cards match
     * if they have the same color. Two Reverse cards always match, and so
     * do two Skip cards. Two number cards also match if they have the same
     * number. Otherwise cards of different colors do not match (for
     * example a Reverse and a Skip, or a Skip and a number card).
     *
     * @param other the card to compare against
     * @return true if the cards match, false if not or if other is null
     */
    public boolean matches(Card other)
    {
        if (other == null)
        {
            return false;
        }
        if (color == other.color)
        {
            return true;
        }
        if (reverse || other.reverse)
        {
            return reverse && other.reverse;
        }
        if (skip || other.skip)
        {
            return skip && other.skip;
        }
        return number == other.number;
    }

    /**
     * Returns readable text for this card, such as "RED 7",
     * "RED REVERSE" or "RED SKIP".
     *
     * @return the card as text
     */
    @Override
    public String toString()
    {
        if (reverse)
        {
            return color + " REVERSE";
        }
        if (skip)
        {
            return color + " SKIP";
        }
        return color + " " + number;
    }
}
