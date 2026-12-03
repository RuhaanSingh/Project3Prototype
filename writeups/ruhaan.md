# Ruhaan Singh: Final Writeup

**What changed from the spec and why.** The biggest change was the Reverse card in D4. It touched more than I expected: Card got a reverse factory, Deck went from 40 to 44 cards, MoveResult got a REVERSED value, LinkedQueue got a reverse method (using LinkedStack), and GameModel.playCard had to rotate turns differently. I also took over Card, CardColor and GameSnapshot from Raul so I could build the view against them directly. The view didn't change at all for Reverse, which was kind of the whole point.

**Separation of concerns, Week 10 vs now.** In Week 10 I thought of it as splitting stuff into different classes so no file got huge. Now I think of it as who is allowed to know what. ConsoleView never sees GameModel, the queue, or anyone else's hand. It only gets a GameSnapshot and prints it. The model never prints anything.

**Where MVC helped.** All the Reverse rules lived in the model, so I didn't have to touch the view logic. Raul could test the model with a fake listener and no console. I could write the view against the snapshot before the model was even done.

**Where it got in the way.** For a game this small it was a lot of plumbing: GameSnapshot, GameListener, and translating every MoveResult into a message. We also had to agree early on little things like who prints the winner message (the view, once) and that the hand shows 1-based while the model is 0-based, otherwise we got off-by-one bugs.
