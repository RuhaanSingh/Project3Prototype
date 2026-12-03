package turnabout.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import student.TestCase;

/**
 * Tests for the Skip rule in GameModel.playCard.
 *
 * Rules tested:
 * - An accepted Skip returns SKIPPED and the next player loses their turn.
 * - With 2 players, the player who played the Skip goes again.
 * - A Skip played as the last card returns WON.
 * - A Skip flipped as the first top card has no effect on the order.
 * - A Skip that doesn't match is rejected and changes nothing.
 *
 * @author Ruhaan Singh
 * @version Dec 2026
 */
public class GameModelSkipTest extends TestCase
{
    /** Saves every snapshot it is sent. */
    private static class Recorder implements GameListener
    {
        private final List<GameSnapshot> snaps = new ArrayList<GameSnapshot>();

        public void gameChanged(GameSnapshot s)
        {
            snaps.add(s);
        }
    }

    private Recorder rec;

    /**
     * Starts a game. hands[i] is player i's 5 cards, dealt the way
     * startGame deals. Players are P0, P1, ... The first card of rest is
     * the starting card.
     */
    private GameModel started(Card[][] hands, Card... rest)
    {
        List<Card> order = new ArrayList<Card>();
        for (int round = 0; round < GameModel.HAND_SIZE; round++)
        {
            for (Card[] hand : hands)
            {
                order.add(hand[round]);
            }
        }
        for (Card c : rest)
        {
            order.add(c);
        }
        GameModel m = new GameModel(new Deck(order, new Random(1)));
        rec = new Recorder();
        m.addListener(rec);
        for (int i = 0; i < hands.length; i++)
        {
            m.addPlayer("P" + i);
        }
        m.startGame();
        return m;
    }

    /** A hand starting with first, then four blue number cards. */
    private static Card[] hand(Card first)
    {
        return new Card[] {first, new Card(CardColor.BLUE, 1),
            new Card(CardColor.BLUE, 2), new Card(CardColor.BLUE, 3),
            new Card(CardColor.BLUE, 4)};
    }

    /**
     * With 3 players, P0's Skip makes P1 lose their turn: P2 goes, then P0.
     */
    public void testSkipThreePlayers()
    {
        GameModel m = started(new Card[][] {
            hand(Card.skip(CardColor.RED)),
            hand(new Card(CardColor.GREEN, 5)),
            hand(new Card(CardColor.GREEN, 6))},
            new Card(CardColor.RED, 9));
        assertEquals(MoveResult.SKIPPED, m.playCard("P0", 0));
        GameSnapshot s = m.getSnapshot();
        assertEquals("P2", s.getCurrentName());
        assertEquals("P0", s.getNextName());
        assertEquals("RED SKIP", s.getTopCard().toString());
        assertEquals(2, rec.snaps.size());
        assertEquals(MoveResult.NOT_YOUR_TURN, m.playCard("P1", 0));
    }

    /**
     * With 4 players the order after the skipped player is unchanged.
     */
    public void testSkipFourPlayersKeepsOrder()
    {
        GameModel m = started(new Card[][] {
            hand(Card.skip(CardColor.RED)),
            hand(new Card(CardColor.GREEN, 5)),
            hand(new Card(CardColor.GREEN, 6)),
            hand(new Card(CardColor.GREEN, 7))},
            new Card(CardColor.RED, 9), new Card(CardColor.YELLOW, 0));
        assertEquals(MoveResult.SKIPPED, m.playCard("P0", 0));
        assertEquals("P2", m.getSnapshot().getCurrentName());
        assertEquals("P3", m.getSnapshot().getNextName());
        assertEquals(MoveResult.DREW, m.drawCard("P2"));
        assertEquals("P3", m.getSnapshot().getCurrentName());
        assertEquals("P0", m.getSnapshot().getNextName());
    }

    /**
     * With 2 players, the player who plays a Skip goes again.
     */
    public void testSkipTwoPlayersGoesAgain()
    {
        GameModel m = started(new Card[][] {
            hand(Card.skip(CardColor.RED)),
            hand(new Card(CardColor.GREEN, 5))},
            new Card(CardColor.RED, 9));
        assertEquals(MoveResult.SKIPPED, m.playCard("P0", 0));
        assertEquals("P0", m.getSnapshot().getCurrentName());
        assertEquals("P1", m.getSnapshot().getNextName());
    }

    /**
     * A Skip played on another color's Skip is legal.
     */
    public void testSkipOnSkip()
    {
        GameModel m = started(new Card[][] {
            hand(Card.skip(CardColor.RED)),
            hand(new Card(CardColor.GREEN, 5))},
            Card.skip(CardColor.YELLOW));
        assertEquals(MoveResult.SKIPPED, m.playCard("P0", 0));
    }

    /**
     * A Skip that doesn't match is rejected, and nothing changes.
     */
    public void testIllegalSkipChangesNothing()
    {
        GameModel m = started(new Card[][] {
            hand(Card.skip(CardColor.RED)),
            hand(new Card(CardColor.GREEN, 5)),
            hand(new Card(CardColor.GREEN, 6))},
            new Card(CardColor.YELLOW, 9));
        assertEquals(MoveResult.ILLEGAL_PLAY, m.playCard("P0", 0));
        assertEquals("P0", m.getSnapshot().getCurrentName());
        assertEquals("P1", m.getSnapshot().getNextName());
        assertEquals(5, m.getSnapshot().getCurrentHand().size());
        assertEquals(1, rec.snaps.size());
    }

    /**
     * A Skip played as the last card wins.
     */
    public void testSkipAsLastCardWins()
    {
        Card[] p0 = {new Card(CardColor.RED, 1), new Card(CardColor.RED, 2),
            new Card(CardColor.RED, 3), new Card(CardColor.RED, 4),
            Card.skip(CardColor.RED)};
        Card[] p1 = {new Card(CardColor.GREEN, 1), new Card(CardColor.GREEN, 2),
            new Card(CardColor.GREEN, 3), new Card(CardColor.GREEN, 4),
            new Card(CardColor.GREEN, 5)};
        GameModel m = started(new Card[][] {p0, p1},
            new Card(CardColor.RED, 9), new Card(CardColor.YELLOW, 0),
            new Card(CardColor.YELLOW, 1), new Card(CardColor.YELLOW, 2),
            new Card(CardColor.YELLOW, 3));
        for (int i = 0; i < 4; i++)
        {
            assertEquals(MoveResult.PLAYED, m.playCard("P0", 0));
            assertEquals(MoveResult.DREW, m.drawCard("P1"));
        }
        assertEquals(MoveResult.WON, m.playCard("P0", 0));
        assertEquals("P0", m.getWinnerName());
        assertFalse(m.isActive());
    }

    /**
     * A Skip flipped as the starting card does not skip anyone.
     */
    public void testSkipAsStartingCard()
    {
        GameModel m = started(new Card[][] {
            hand(new Card(CardColor.GREEN, 4)),
            hand(new Card(CardColor.GREEN, 5)),
            hand(new Card(CardColor.GREEN, 6))},
            Card.skip(CardColor.RED));
        assertEquals("P0", m.getSnapshot().getCurrentName());
        assertEquals("P1", m.getSnapshot().getNextName());
    }
}
