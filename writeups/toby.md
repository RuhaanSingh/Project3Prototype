# Toby: Final Writeup

**What I owned.** `GameController`, `TurnaboutMain`, and the tests `GameModelTest`, `DeckTest`, `PlayerTest`, `GameControllerTest` and `TurnaboutMainTest`. I also wrote the README Next Steps section and the scripted demo in `demo/demo-input.txt`.

**What changed from the spec and why.** The controller had to grow once Reverse existed: every `MoveResult`, including the new `REVERSED`, needs a message, and `WON` must print nothing because the view already announces the winner once. I added a play-again loop and an optional seed argument to `TurnaboutMain`. The seed is what makes the demo repeatable: with seed 25 and the demo input, the same game is dealt every time, and it includes bad inputs, two Reverses and a win. `DeckTest` also broke when the deck went from 40 to 44 cards, so I fixed it and added a test that the same seed gives the same order.

**Bad input.** The controller never throws on typed input. Blank or non-number text, a number outside the hand, a card that doesn't match, a player count outside 2 to 6, and blank, duplicate (case-insensitive) or over-20-character names all re-prompt. Ctrl+D ends the game cleanly. The controller subtracts 1 from the typed card number before calling the model, since the screen is 1-based and the model is 0-based.

**Testing.** `GameControllerTest` runs the controller on a `Scanner` over a string and a `PrintStream` over a byte buffer, so no real console is needed. It covers each bad-input case and a full short game. I did a fresh-clone check with the real `student.jar`: 118 tests pass on JDK 17. On Java 26 `student.jar` fails because the JDK removed the Security Manager, so the tests need Java 17.

**Where MVC helped and where it got in the way.** It helped because the controller holds no game state: all rules sit in the model, so I could test the controller with plain strings and the model needed no changes for my work. It got in the way with message order. The model notifies the view inside `playCard`, before the controller can print its result message, so the message appears below the next board. This is still open and is listed in Next Steps.

**AI use.** I used Claude Code to write much of the controller, `TurnaboutMain`, and the tests, and to find the demo input. I read the code and ran the full suite and the demo before committing. The README attribution table lists this per file.
