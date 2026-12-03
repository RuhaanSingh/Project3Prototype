# Turnabout

Turnabout is a pass-and-play card game for 2–6 players sharing one computer.
On your turn you play a card that matches the top card's color or number, or
you draw one. A Reverse card flips the direction of play, and a Skip card
makes the next player lose their turn. The first player to empty their hand wins. Turn order is kept by
our own linked queue: the player who just went moves to the back of the line.

CS 2114 · Project 3 · Final Build (Reverse card and Skip card)
Group: Raul, Ruhaan, Toby

## How to compile and run

Source files are in `src/turnabout/`, split into three packages:
`turnabout.model`, `turnabout.view`, and `turnabout.controller`. Tests are in
`test/turnabout/`. All commands below are run from the project folder (the
one with this README) and were checked from a fresh clone with Java 17 on
macOS.

### Compile and play the game

```
javac -d out $(find src -name "*.java")
java -cp out turnabout.controller.TurnaboutMain
```

Enter the number of players and their names. On your turn, type a card number
to play it, or `D` to draw. Closing input (Ctrl+D) ends the game.

### Compile and run the tests

The tests use the course's `student.TestCase`, which comes in `student.jar`
(it also contains JUnit 4). Copy `student.jar` into the project folder first
(it is not committed), then:

```
javac -d out -cp student.jar $(find src test -name "*.java")
java -cp out:student.jar org.junit.runner.JUnitCore turnabout.model.LinkedQueueTest turnabout.model.DeckTest turnabout.model.PlayerTest turnabout.model.GameModelTest turnabout.model.CardTest turnabout.model.GameSnapshotTest turnabout.view.ConsoleViewTest turnabout.model.LinkedStackTest turnabout.model.LinkedQueueReverseTest turnabout.model.DeckReverseTest turnabout.model.GameModelReverseTest turnabout.model.GameModelSkipTest turnabout.controller.GameControllerTest turnabout.controller.TurnaboutMainTest
```

This runs 136 tests and ends with `OK (136 tests)`. Run the tests on
**Java 17**: on Java 26, `student.jar` fails with "Setting a Security Manager
is not supported". On Java 17 it prints a few `WARNING: ...
setSecurityManager` lines, which can be ignored. On Windows, use `;` instead
of `:` in the `-cp` value.

The tests build a `GameModel` directly, register a recording `GameListener`,
and never create a `ConsoleView`. This shows the model runs on its own.
`ConsoleViewTest` drives the view with a `Scanner` over a fixed string and a
`PrintStream` over a byte buffer.

### Repeatable game

`java -cp out turnabout.controller.TurnaboutMain 291`
(an optional number) seeds the shuffle, so the same game is dealt every time.
`demo/demo-input.txt` is a scripted run of that seeded game:

```
java -cp out turnabout.controller.TurnaboutMain 291 < demo/demo-input.txt
```

See "The 3-minute demo path" under Next Steps.

## Project structure

| Package | Classes |
| --- | --- |
| `turnabout.model` | `LinkedQueue`, `LinkedStack`, `Card`, `CardColor`, `Deck`, `Player`, `GameModel`, `GameSnapshot`, `MoveResult`, `GameListener` |
| `turnabout.view` | `ConsoleView` |
| `turnabout.controller` | `GameController`, `TurnaboutMain` |
| Tests (`test/turnabout/model`) | `LinkedQueueTest`, `LinkedQueueReverseTest`, `LinkedStackTest`, `DeckTest`, `DeckReverseTest`, `PlayerTest`, `GameModelTest`, `GameModelReverseTest`, `GameModelSkipTest`, `CardTest`, `GameSnapshotTest` |
| Tests (`test/turnabout/view`) | `ConsoleViewTest` |
| Tests (`test/turnabout/controller`) | `GameControllerTest`, `TurnaboutMainTest` |
| Other folders | `demo/` (scripted demo input), `writeups/` (one writeup per teammate) |

Nothing in `turnabout.model` imports `turnabout.view` or
`turnabout.controller`, so the model never depends on the view. The view learns about changes
through `GameListener.gameChanged(GameSnapshot)`, and only ever sees a
read-only `GameSnapshot`.

## Reflection
### How did our design absorb the change?

The Reverse card touched six model classes. This list comes from
`git diff 9a7ec49` (the last commit before the Reverse work started) over `src/`:

| Class | Owner | What changed |
| --- | --- | --- |
| `Card` | Ruhaan | `Card.reverse(color)` factory, `isReverse()`, Reverse matching rules, `toString()` like `RED REVERSE` |
| `LinkedStack` | Raul | **New class**: our own linked stack (`push`, `pop`, `peek`, `isEmpty`, `size`) |
| `LinkedQueue` | Raul | New `reverse()`, which pours the queue into a `LinkedStack` and back |
| `MoveResult` | Raul | New value `REVERSED` |
| `Deck` | Raul | Standard deck is 44 cards (one Reverse per color); `Deck.standard(Random)` factory; `REVERSES_PER_COLOR` and `STANDARD_SIZE` constants |
| `GameModel` | Raul | `playCard` reverses the waiting players before passing the turn and returns `REVERSED` |

Unchanged by the Reverse feature: `GameSnapshot`, `GameListener`, `Player`,
`CardColor`, `ConsoleView`. `GameController` and `TurnaboutMain` changed
afterwards (Toby): a message for `REVERSED`, play again, and a seed argument
for the demo.

**Compared with our Deliverable 3 prediction:**

- **Matched:** `LinkedQueue`, `Card`, `Deck`, and `GameModel` changed, as
    predicted. `GameListener`, `GameSnapshot`, `Player`, and `CardColor` did
  not change, as predicted.
- **Did not match:**
    - `GameController` changed; we predicted it wouldn't. It needed a
      message for the new `MoveResult.REVERSED` value. (`TurnaboutMain` also
      changed, but for the demo seed, not for Reverse.)
    - `MoveResult` changed; we predicted it wouldn't. We added `REVERSED`
      so the controller can tell a Reverse apart from a normal play.
    - `LinkedStack` is a new class. The prediction said `reverse()` would use
      "a stack we write" but didn't list it as a class.
    - `ConsoleView` did **not** change; we predicted a small change. It
      prints cards with `toString()`, and `Card.toString()` already returns
      `RED REVERSE`.
    - We predicted the matching rule would change in `GameModel`. It changed
      in `Card.matches()` instead; `GameModel`'s legality check is the same.
- **What surprised the team:** how little of the work was in the view and
  how much was in tests. We expected the console to be the hard part, but a
  Reverse card needed no view change at all, while the 40-to-44 card change
  quietly broke `DeckTest` and had to be caught by running the whole suite.
  We were also surprised that the change we expected to be hardest,
  reversing the queue, turned into about ten lines once we let a
  `LinkedStack` do the work and only used `enqueue`/`dequeue`, so `tail`
  could never go wrong.

### Did the change cross the model/view line?

No. `ConsoleView.java` and `GameSnapshot.java` have no changes since
`9a7ec49` (`git diff` is empty for both). No class in `turnabout.model`
imports or mentions `turnabout.view`, `turnabout.controller`, `ConsoleView`,
or `GameController` (checked with `grep`). The view didn't have to learn
anything new: a Reverse card reaches it as an ordinary `Card` inside the
`GameSnapshot`. The only new thing that leaves the model is the
`MoveResult.REVERSED` value, which goes to the controller, not the view.

(Later, for the final build, `ConsoleView` did change, but not because of
Reverse: it now waits for the controller to call `showBoard()` so the result
message prints above the next board. See "The final build" below.)

### What changed from our Deliverable 3 plan?

- **44-card deck:** one Reverse card per color. The plan didn't fix a number.
- **Reverse cards are made with `Card.reverse(color)`** and checked with
  `isReverse()`.
- **`MoveResult.REVERSED` was added**, although the plan said `MoveResult`
  wouldn't change.
- **With 2 players, a Reverse is played normally and the other player goes
  next.** The plan left open whether it would act as a skip; reversing a line
  of one waiting player changes nothing, so we kept that.
- **A Reverse flipped as the first top card is just a normal top card.** The
  order isn't reversed at the start.
- **A Reverse played as your last card wins** (`WON`), and the order is not
  reversed.
- **`LinkedQueue.reverse()` uses `LinkedStack`:** every item is dequeued onto
  the stack, then popped back in. It only uses `enqueue` and `dequeue`, so
  `head`, `tail`, and `size` stay correct. This answers the unknown we left
  open in Deliverable 3.
- **`Deck.standard(Random)`** was added; the old `Deck(Random)` constructor
  still builds the same 44-card deck, so `TurnaboutMain` didn't change.
- **Tests:** the plan gave the new tests to Toby. Ruhaan wrote
  `LinkedStackTest`, `LinkedQueueReverseTest`, `CardTest`,
  `GameSnapshotTest`, and `ConsoleViewTest`; Raul added `DeckReverseTest`
  and `GameModelReverseTest` for the Deck and `GameModel` changes.



### The final build: Skip card and message order

After Deliverable 4 we added the Skip card stretch goal and fixed the last
known bug. Both followed the same pattern as Reverse:

| Class | What changed |
| --- | --- |
| `Card` | `Card.skip(color)` factory, `isSkip()`, Skip matches its own color or another Skip, `toString()` like `RED SKIP` |
| `Deck` | Standard deck is 48 cards (one Reverse and one Skip per color); `SKIPS_PER_COLOR` constant |
| `MoveResult` | New value `SKIPPED` |
| `GameModel` | `playCard` passes the turn twice for a Skip, so the next player loses their turn; with 2 players the same player goes again |
| `GameController` | Message for `SKIPPED` ("Next player skipped!"); calls `view.showBoard()` before each prompt and once after a win |
| `ConsoleView` | `gameChanged` now only remembers the latest snapshot; the new `showBoard()` prints it once |

`GameSnapshot`, `GameListener`, `Player`, `LinkedQueue`, `LinkedStack`,
`CardColor` and `TurnaboutMain` did not change. The model still never
mentions the view: a Skip reaches `ConsoleView` as an ordinary `Card`.

**The message-order fix.** Before, the model notified the view inside
`playCard`, so the next player's board printed before the controller could
print "Card played.". Now `gameChanged` stores the snapshot, the controller
prints the result message, and then calls `showBoard()`. Each snapshot is
printed at most once, so a rejected move doesn't reprint the board and the
winner is still announced exactly once.

### Did the model really stand alone?

Yes. The model only knows the `GameListener` interface. Nothing in the model
prints, reads input, or refers to `ConsoleView` or `GameController`. Nothing
had to move across the model/view line to make the game run.


### What happened to our unknowns?

| Unknown from our scope | Status |
| --- | --- |
| How does the view learn the model changed? | **Solved:** observer pattern (`GameListener` + `GameSnapshot`). |
| Should the controller or the model decide whether a play is legal? | **Solved:** the model decides and returns a `MoveResult`; the controller only checks that input is a number. |
| How do we test the model with no console? | **Solved:** tests register a recording listener instead of a view. |
| How do we test code that uses randomness? | **Solved:** `Deck(List<Card>, Random)` takes a fixed card order, so tests know every hand. |
| How do we reverse the queue, including the tail reference? | **Solved in Deliverable 4:** `reverse()` dequeues everything onto a `LinkedStack` and pops it back, using only `enqueue`/`dequeue`, so `tail` stays correct. |

### What doesn't work yet?

No known bugs. All 136 tests in `test/` pass, the seeded demo
(`demo/demo-input.txt`) runs to "Ana wins!", and random bad input to
`playCard` and `drawCard` (wrong or null names, negative or huge card
numbers, moves before the start or after a win) never throws. The result
message now prints above the next player's board (fixed in the final build).

Limits we chose to keep:

- Ctrl+D ends the whole game; one player can't leave mid-game.
- No Draw Two card and no Swing view (both dropped, see Stretch goals).
- The game is console only, so players have to look away while others play.

## Next Steps

Written by Toby after running everything, then updated for the final build.

### Where the build stands (facts)

- The game runs from setup to a win and a "Play again?" prompt through
  `TurnaboutMain`, with Reverse and Skip working. A scripted run is in
  `demo/`.
- **136 tests, all pass** (118 after Deliverable 4, plus 18 for the Skip card
  and the message-order fix). Before Toby's changes 1 failed: `DeckTest` still
  expected a 40-card deck, but the deck now has 44 (40 number + 4 Reverse).
  It now checks 44 cards and that the same seed gives the same order.
- `GameController` now has a message for `REVERSED` ("Direction reversed!"),
  prints no second winner line on `WON`, and re-prompts on every bad input:
  letters or blank at a card choice, a number outside the hand, a card that
  doesn't match, a player count that isn't 2 to 6, blank / duplicate /
  over-20-character names, and Ctrl+D (ends with "Goodbye!", no stack trace).
- `LinkedStackTest` and `LinkedQueueReverseTest` moved out of `test-pending/`
  into `test/turnabout/model/`; both pass against Raul's `LinkedStack` and
  `reverse()`.
- **Verified against the real `student.jar`** from a fresh clone on JDK 17:
  `OK (136 tests)`. On Java 26 `student.jar` fails with "Setting a Security
  Manager is not supported" (the JDK removed it), so run the tests on Java 17.
- `PlayerTest` covers the real `Player` API (`addCard`, `removeCard`, and
  `getHand` is read-only). `Player` has no `getCard`, `playCard` or
  `handSize`, so there are no tests for those.

### What is left for the final build, in order

1. ~~Result message prints below the next board.~~ **Done:** the view prints
   the board only when the controller asks for it (`showBoard()`).
2. ~~Skip card stretch goal.~~ **Done:** see "The final build" in the
   Reflection.
3. ~~Finish the attribution table.~~ **Done.**
4. **Final play-test** of the demo path below on the machine we present from.

### Our change feature: the Reverse card

A Reverse card flips the direction of play, so the player who went before
you goes next. It changes model state (the turn order) and logic (a new card
rule), and players reach it through the normal play-a-card input.

How it works: when a Reverse card is played, the model reverses the order of
the waiting players, then puts the current player at the back. With players
A, B, C, D and A playing Reverse: waiting `[B, C, D]` becomes `[D, C, B]`,
then A joins the back: `[D, C, B, A]`, so D goes next. With only 2 players,
reversing leaves the order the same; we will decide in Deliverable 4 whether
Reverse acts as a skip in that case.

**Prediction: classes we expect to change**

| Class | Role | Expected change |
| --- | --- | --- |
| `LinkedQueue` | Model | New `reverse()` method, using a stack we write; must also update `tail`. |
| `Card` | Model | Needs to tell a Reverse card from a number card. |
| `Deck` | Model | Adds Reverse cards when building the deck. |
| `GameModel` | Model | `playCard` reverses the waiting queue when a Reverse card is played; matching rule extended. |
| `ConsoleView` | View | Small change: print a Reverse card differently from a number card. |

**Prediction: classes that should NOT need to change**

`GameController`, `TurnaboutMain`, `GameListener`, `GameSnapshot`,
`MoveResult`, `Player`, `CardColor`. Playing a Reverse card is still
"play the card at index i", so the controller and the snapshot don't change.
If any of these do change, we will explain why in Deliverable 4.

### Stretch goals (from the scope)

| Goal | Proposal | Reason |
| --- | --- | --- |
| Skip card | **Done** | Reuses the turn-passing code: `advanceTurn()` twice. Added `MoveResult.SKIPPED`; `GameControllerTest` checks every result has a message. |
| Draw Two card | Dropped | Needs a draw-penalty rule and another new result; no time. |
| Swing view | Dropped | A whole new view class; the console view meets the spec. |
| Leaving mid-game | Dropped | Today Ctrl+D ends the whole game; removing one player from the queue needs new model code and tests. |

### The 3-minute demo path

Run from the project folder. Compile, then start the seeded game:

```
javac -d out $(find src -name "*.java")
java -cp out turnabout.controller.TurnaboutMain 291
```

Type these, one per line. The same inputs piped from
`demo/demo-input.txt` were run on Java 17 and ended with "Ana wins!".

1. **Set up players.** Type `9`: "Please enter a number from 2 to 6." Type
   `3`. Names: `Ana`, then `ana` (rejected: already taken), then `Ben`,
   `Cy`.
2. **Show bad input.** Ana's board shows top card GREEN 4. Type `abc`:
   "Please type a card number, or D to draw." Type `9`: "No card with that
   number in your hand." Type `1` (RED SKIP): "That card must match the top
   card...". It is still Ana's turn.
3. **A normal turn.** Type `5` (RED 4, matches by number). "Card played."
   prints first, then Ben's board ("Up next: Cy").
4. **Reverse.** Ben types `1` (RED REVERSE): "Direction reversed!" and the
   next turn is **Ana**, who went before him, not Cy.
5. **Skip.** Ana types `1` (RED SKIP, now legal on the red Reverse): "Next
   player skipped!" Cy loses their turn and it goes to **Ben**.
6. **Keep playing.** Type `1`, `2`, `3`, `d`, `1`, `1`, `4`. This includes a
   draw (`d`).
7. **Finish with a win.** Ana types `1`, her last card: "Ana wins!" prints
   once. Type `n` at "Play again?" and the program prints "Goodbye!".

### Who does what for the remaining items

| Item | Owner | Status |
| --- | --- | --- |
| Message-before-board fix | Ruhaan (view and controller) | Done |
| Re-run tests with real `student.jar` | Ruhaan | Done: `OK (136 tests)` on Java 17 |
| Skip card: `Card`, `Deck`, `GameModel`, `MoveResult` | Ruhaan | Done |
| Skip card: printing it in `ConsoleView` | Ruhaan | Done (prints through `Card.toString()`) |
| Skip card: `messageFor` and tests | Ruhaan | Done |
| New demo script for the 48-card deck | Ruhaan | Done (seed 291) |
| Final play-test of the demo path on the presenting machine | Toby | Before the demo |
| Attribution table | Raul, Ruhaan | Done |

## Attribution

One row per class and test file. Each owner fills in their own How column.

| File | Who | How |
| --- | --- | --- |
| `LinkedQueue.java` | Raul | GenAI-assisted. Deliverable 3: first version written by Claude from our spec; Raul committed it. Deliverable 4: `reverse()` written by Claude from our contract, using `LinkedStack`. Final build: Raul reformatted it to the course brace style and wrote full Javadoc for every method. |
| `Player.java` | Raul | GenAI-assisted. Deliverable 3: written by Claude from our spec; Raul committed it. No changes in Deliverable 4. Final build: Raul reformatted it to the course brace style and added Javadoc. |
| `Deck.java` | Raul, Ruhaan | GenAI-assisted. Deliverable 3: written by Claude from our spec; Raul committed it. Deliverable 4: 44-card deck, `standard(Random)`, and constants written by Claude from our contract. Final build: Raul reformatted it and wrote full Javadoc; Ruhaan added the Skip cards (48-card deck, `SKIPS_PER_COLOR`) with Claude Code. |
| `GameModel.java` | Raul, Ruhaan | GenAI-assisted. Deliverable 3: written by Claude from our spec; Raul committed it; Ruhaan added `getPlayerCount`, `isValidPlayerCount`, `isGameOver`, `getWinnerName`. Deliverable 4: the Reverse rule in `playCard` written by Claude from our contract. Final build: Raul reformatted it and wrote full Javadoc; Ruhaan added the Skip rule in `playCard` with Claude Code. |
| `MoveResult.java` | Raul, Ruhaan | GenAI-assisted. Deliverable 3: written by Claude from our spec; Raul committed it. Deliverable 4: `REVERSED` added by Claude. Final build: Ruhaan added `SKIPPED` with Claude Code. |
| `GameListener.java` | Raul | GenAI-assisted. Deliverable 3: written by Claude from our spec; Raul committed it. No changes in Deliverable 4. |
| `LinkedStack.java` | Raul | GenAI-assisted. New in Deliverable 4: written by Claude from our contract. Final build: Raul reformatted it to the course brace style and wrote full Javadoc. |
| `DeckReverseTest.java` | Raul, Ruhaan | GenAI-assisted: written by Claude for the 44-card deck; Raul committed it. Final build: Ruhaan updated it for the 48-card deck and added `testOneSkipPerColor` with Claude Code; 7 tests, all pass. |
| `GameModelReverseTest.java` | Raul | GenAI-assisted: written by Claude for the Reverse rule in `playCard`; Raul committed it. 13 tests (normal and bad input), all pass. |
| `CardColor.java` | Ruhaan | Wrote fully myself. |
| `Card.java` | Ruhaan | GenAI-assisted. Mostly finished myself, then had AI debug one function I couldn't get to work. The Reverse card (`reverse`, `isReverse`, the Reverse `matches` rules, `toString`) and later the Skip card (`skip`, `isSkip`, Skip `matches` rules) were added with Claude Code. |
| `GameSnapshot.java` | Ruhaan | GenAI-assisted. Wrote myself, then had AI check it. Something I did didn't match what we agreed, so AI helped fix it. |
| `ConsoleView.java` | Ruhaan | GenAI-assisted. Did the version originally myself, then fixed it up with Claude. Checked with Claude Code against the real model and controller for Deliverable 4: no changes needed. Final build: `showBoard()` added with Claude Code so the result message prints before the next board. |
| `GameController.java` | Toby, Ruhaan | GenAI-assisted: Deliverable 4: `REVERSED` message, `parseNumber` and `messageFor` helpers, no second winner line, re-prompts on bad input, Ctrl+D. Written with Claude Code; I ran it with piped input. Final build: Ruhaan added the `SKIPPED` message and the `showBoard()` calls with Claude Code. |
| `TurnaboutMain.java` | Toby | GenAI-assisted: Deliverable 4: play-again loop, `play(Scanner, PrintStream, Random)` so it can be tested, optional seed argument. Written with Claude Code; I ran the scripted demo. |
| `DeckTest.java` | Toby, Ruhaan | GenAI-assisted: Deliverable 4: fixed the 40-card test to 44 cards (40 number, 4 Reverse), added same-seed test. Written with Claude Code; tests pass. Final build: Ruhaan updated it to 48 cards (4 Skip) with Claude Code. |
| `GameModelTest.java` | Toby | GenAI-assisted: Deliverable 4: renamed the recording listener `FakeListener`, added the 3-player turn rotation test. Written with Claude Code; tests pass. |
| `GameControllerTest.java` | Toby | GenAI-assisted: new in Deliverable 4: `parseNumber`, `messageFor` for every result, scripted runs (win, bad input, illegal play, Ctrl+D, Reverse). Written with Claude Code; tests pass. Final build: Ruhaan added Skip and message-order tests with Claude Code. |
| `TurnaboutMainTest.java` | Toby | GenAI-assisted: new in Deliverable 4: smoke test of `play` with the real random deck. Written with Claude Code; tests pass. |
| `demo/demo-input.txt` | Toby, Ruhaan | GenAI-assisted: Toby's first script for seed 25 was found with a small throwaway bot written with Claude Code. Final build: Ruhaan made a new script for seed 291 on the 48-card deck (bad inputs, a Reverse, a Skip, a draw, a win) the same way, with Claude Code, and ran it. |
| `LinkedQueueTest.java` | Toby | GenAI-assisted: Did the version originaly myself and then revied with claude  |
| `PlayerTest.java` | Toby | GenAI-assisted: Did the version originaly myself and then revied with claude  |
| `CardTest.java` | Ruhaan | GenAI-assisted: written with Claude Code from our contract, Skip tests added for the final build; I ran them. |
| `GameSnapshotTest.java` | Ruhaan | GenAI-assisted: written with Claude Code from our contract; I ran them. |
| `ConsoleViewTest.java` | Ruhaan | GenAI-assisted: written with Claude Code from our contract, `showBoard()` tests added for the final build; I ran them. |
| `GameModelSkipTest.java` | Ruhaan | GenAI-assisted: new in the final build, written with Claude Code for the Skip rule in `playCard` (3 and 4 players, 2 players, illegal Skip, last card, starting card); I ran them. |
| `LinkedStackTest.java`  | Ruhaan | GenAI-assisted: written with Claude Code from our contract; now in `test/` and passing against `LinkedStack`. |
| `LinkedQueueReverseTest.java`  | Ruhaan | GenAI-assisted: written with Claude Code from our contract; now in `test/` and passing against `reverse()`. |
| `README.md` | Raul, Ruhaan | Raul: drafted with GenAI (Claude). Ruhaan: How to run section and this table, drafted with Claude Code; commands were run before writing them down. |

## GenAI note

**Raul:** I completed the mayorty of the classes that where corresponded to me, after doing an initial version I gave Claude the files that I wrote and told it to give me what I had done wrong and how to fix it, after reviewed I commited the changes.

**Ruhaan:** I tried to write most of my classes myself and used GenAI mainly as a debugging tool. For Deliverable 4 I used Claude Code to add the Reverse card to `Card`, check that `ConsoleView` and `GameSnapshot` still work with the real model, write `CardTest`, `GameSnapshotTest`, `ConsoleViewTest` and the pending `LinkedStackTest`/`LinkedQueueReverseTest`, and draft the How to run section and attribution table. For the final build I used Claude Code to add the Skip card, fix the message-order bug with `showBoard()`, write `GameModelSkipTest` and update the affected tests, make a new demo script, and fill in the rest of the README. I ran the tests and the program before committing.

**Toby:** I used Claude Code (Sonnet 5.5) to finish `GameController` and `TurnaboutMain` (REVERSED message, no double winner line, input re-prompts, Ctrl+D, play again, optional seed), update `DeckTest` and `GameModelTest`, write `GameControllerTest` and `TurnaboutMainTest`, and draft the Next Steps section. I read the generated code and the test output; I ran the full suite and the scripted demo before committing. I did not have `student.jar`, so I ran the tests with JUnit 4.13.2 and a stand-in `student.TestCase`.
