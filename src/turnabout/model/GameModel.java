package turnabout.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Owns the rules, the turn order, the deck, and the players, and decides
 * whether a move is legal. It has no printing or input code and no
 * reference to any view: it only talks to GameListener.
 *
 * Turn order: current is the player whose turn it is; waiting holds
 * everyone else in order. Passing the turn puts current at the back of
 * waiting, then takes the front player as the new current, so
 * waiting.peek() is always the next player.
 *
 * @author Raul (GenAI-assisted, see README)
 * @version Dec 2026
 */
public class GameModel
{
    /** Fewest players a game can start with. */
    public static final int MIN_PLAYERS = 2;

    /** Most players a game can have. */
    public static final int MAX_PLAYERS = 6;

    /** Longest allowed player name, after trimming. */
    public static final int MAX_NAME_LENGTH = 20;

    /** Cards dealt to each player at the start. */
    public static final int HAND_SIZE = 5;

    private final Deck deck;
    private final List<Player> players = new ArrayList<>();
    private final LinkedQueue<Player> waiting = new LinkedQueue<>();
    private final List<GameListener> listeners = new ArrayList<>();
    private Player current;
    private boolean active;
    private String winnerName;

    /**
     * Creates a game in setup mode, using the given deck.
     *
     * @param deck the deck to deal from
     * @throws IllegalArgumentException if deck is null
     */
    public GameModel(Deck deck)
    {
        if (deck == null)
        {
            throw new IllegalArgumentException("Deck cannot be null");
        }
        this.deck = deck;
    }

    /**
     * Registers a view (or a test) to be told after every accepted change.
     *
     * @param l the listener to add
     * @throws IllegalArgumentException if l is null
     */
    public void addListener(GameListener l)
    {
        if (l == null)
        {
            throw new IllegalArgumentException("Listener cannot be null");
        }
        listeners.add(l);
    }

    /**
     * Trims the name and adds the player. This is setup, not a move, so bad
     * names are reported with an exception whose message the controller
     * shows to the user.
     *
     * @param name the new player's name
     * @throws IllegalStateException if the game has started or there are
     *         already MAX_PLAYERS players
     * @throws IllegalArgumentException if the name is null, blank, longer
     *         than MAX_NAME_LENGTH, or already taken (ignoring case)
     */
    public void addPlayer(String name)
    {
        if (hasStarted())
        {
            throw new IllegalStateException("Cannot add players after the game has started");
        }
        if (players.size() >= MAX_PLAYERS)
        {
            throw new IllegalStateException("At most " + MAX_PLAYERS + " players");
        }
        if (name == null || name.trim().isEmpty())
        {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH)
        {
            throw new IllegalArgumentException(
                "Name must be at most " + MAX_NAME_LENGTH + " characters");
        }
        for (Player p : players)
        {
            if (p.getName().equalsIgnoreCase(trimmed))
            {
                throw new IllegalArgumentException(
                    "Name \"" + trimmed + "\" is already taken");
            }
        }
        players.add(new Player(trimmed));
    }

    /**
     * Deals HAND_SIZE cards to each player one at a time, flips the
     * starting card, gives the first turn to the first player added, and
     * notifies listeners. A Reverse or Skip flipped as the starting card is
     * a normal top card; it has no effect on the turn order.
     *
     * @throws IllegalStateException if the game has already started or
     *         there are fewer than MIN_PLAYERS players
     */
    public void startGame()
    {
        if (hasStarted())
        {
            throw new IllegalStateException("The game has already started");
        }
        if (players.size() < MIN_PLAYERS)
        {
            throw new IllegalStateException("Need at least " + MIN_PLAYERS + " players");
        }
        for (int round = 0; round < HAND_SIZE; round++)
        {
            for (Player p : players)
            {
                p.addCard(deck.draw());
            }
        }
        deck.discard(deck.draw());
        current = players.get(0);
        for (int i = 1; i < players.size(); i++)
        {
            waiting.enqueue(players.get(i));
        }
        active = true;
        notifyListeners();
    }

    /**
     * Plays the card at cardIndex from playerName's hand. Checks, in order:
     * GAME_NOT_ACTIVE, NOT_YOUR_TURN, BAD_INDEX, ILLEGAL_PLAY. A rejected
     * move changes nothing, sends no notification, and never throws.
     *
     * If the card was the player's last one, they win (WON) and the order
     * is not changed. Otherwise a Reverse card reverses the waiting players,
     * then the current player is re-enqueued at the back and the front
     * player becomes current (REVERSED). A Skip card passes the turn twice,
     * so the next player loses their turn (SKIPPED); with 2 players the
     * same player goes again. Any other card just passes the turn (PLAYED).
     *
     * @param playerName the player trying to play; null is NOT_YOUR_TURN
     * @param cardIndex the 0-based position of the card in the hand
     * @return PLAYED, REVERSED, SKIPPED, WON, or the reason the move was
     *         rejected
     */
    public MoveResult playCard(String playerName, int cardIndex)
    {
        if (!active)
        {
            return MoveResult.GAME_NOT_ACTIVE;
        }
        if (!isCurrentPlayer(playerName))
        {
            return MoveResult.NOT_YOUR_TURN;
        }
        List<Card> hand = current.getHand();
        if (cardIndex < 0 || cardIndex >= hand.size())
        {
            return MoveResult.BAD_INDEX;
        }
        if (!hand.get(cardIndex).matches(deck.topCard()))
        {
            return MoveResult.ILLEGAL_PLAY;
        }

        Card played = current.removeCard(cardIndex);
        deck.discard(played);
        if (current.getHand().isEmpty())
        {
            winnerName = current.getName();
            active = false;
            notifyListeners();
            return MoveResult.WON;
        }
        if (played.isReverse())
        {
            waiting.reverse();
            advanceTurn();
            notifyListeners();
            return MoveResult.REVERSED;
        }
        if (played.isSkip())
        {
            advanceTurn();
            advanceTurn();
            notifyListeners();
            return MoveResult.SKIPPED;
        }
        advanceTurn();
        notifyListeners();
        return MoveResult.PLAYED;
    }

    /**
     * playerName draws one card and the turn passes. A rejected move
     * changes nothing, sends no notification, and never throws.
     *
     * @param playerName the player trying to draw; null is NOT_YOUR_TURN
     * @return DREW; NOTHING_TO_DRAW if no cards are left anywhere (the turn
     *         still passes); or GAME_NOT_ACTIVE or NOT_YOUR_TURN, in which
     *         case nothing changes
     */
    public MoveResult drawCard(String playerName)
    {
        if (!active)
        {
            return MoveResult.GAME_NOT_ACTIVE;
        }
        if (!isCurrentPlayer(playerName))
        {
            return MoveResult.NOT_YOUR_TURN;
        }
        Card drawn = deck.draw();
        if (drawn != null)
        {
            current.addCard(drawn);
        }
        advanceTurn();
        notifyListeners();
        if (drawn == null)
        {
            return MoveResult.NOTHING_TO_DRAW;
        }
        return MoveResult.DREW;
    }

    /**
     * Builds a read-only copy of the current state. The current name, next
     * name, top card and hand are never null once the game has started,
     * including after a win.
     *
     * @return a new snapshot
     * @throws IllegalStateException if the game has not started
     */
    public GameSnapshot getSnapshot()
    {
        if (!hasStarted())
        {
            throw new IllegalStateException("The game has not started");
        }
        return new GameSnapshot(current.getName(), waiting.peek().getName(),
            deck.topCard(), current.getHand(), winnerName);
    }

    /**
     * Checks whether moves are being accepted.
     *
     * @return true between startGame() and a win
     */
    public boolean isActive()
    {
        return active;
    }

    /**
     * Checks whether a player count is allowed.
     *
     * @param count the number of players
     * @return true if count is between MIN_PLAYERS and MAX_PLAYERS, inclusive
     */
    public static boolean isValidPlayerCount(int count)
    {
        return count >= MIN_PLAYERS && count <= MAX_PLAYERS;
    }

    /**
     * Gets how many players have been added so far.
     *
     * @return the number of players
     */
    public int getPlayerCount()
    {
        return players.size();
    }

    /**
     * Checks whether someone has won.
     *
     * @return true once someone has won
     */
    public boolean isGameOver()
    {
        return winnerName != null;
    }

    /**
     * Gets the winner's name.
     *
     * @return the winner's name, or null if nobody has won yet
     */
    public String getWinnerName()
    {
        return winnerName;
    }

    /**
     * Checks whether startGame() has run.
     *
     * @return true once the game has started
     */
    private boolean hasStarted()
    {
        return current != null;
    }

    /**
     * Checks whether a name belongs to the current player.
     *
     * @param playerName the name to check; may be null
     * @return true if it is the current player's name
     */
    private boolean isCurrentPlayer(String playerName)
    {
        return playerName != null && playerName.equals(current.getName());
    }

    /**
     * Passes the turn: current goes to the back of the line and the front
     * of the line becomes current.
     */
    private void advanceTurn()
    {
        waiting.enqueue(current);
        current = waiting.dequeue();
    }

    /** Sends a new snapshot to every listener. */
    private void notifyListeners()
    {
        GameSnapshot snapshot = getSnapshot();
        for (GameListener l : new ArrayList<>(listeners))
        {
            l.gameChanged(snapshot);
        }
    }
}
