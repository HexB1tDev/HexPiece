# HexPiece 6.9.0: the Magical Root, server stability and less lag

## The Magical Root
- A new rare item: a gnarled root wound in a Devil Fruit's swirls. Eaten, it tears the Devil Fruit out of its eater entirely, powers and
  mastery with it.
- The fruit goes back to the world at once: a treasure map may lead anyone to it again. The Nika fruit can be torn out too.
- Glowing roots climb the eater's body and draw the power out of the chest, in the fruit's own colour, before the eyes, where it breaks
  free and flies away into the sky. The eater sees it in first person too.
- It is found in the floating chests of sunk ships (the bigger the ship, the likelier; from a flagship about as rarely as a mythical
  map), beside the fruit in buried treasure, and most often in the chests of the Kraken and Pyrrhax.
- With no Devil Fruit to lose, the root cannot be eaten and is kept.

## Servers no longer stop on a failure
- Three crashes are fixed, each one able to close a server in the middle of a fight: a player killed by the answer to their own blow
  (thorns, a counter) while Leopard's awakened pistol, the Phoenix's twister or the Dragon's flame was still striking.
- Every command, event and creature tick of HexPiece is now contained. A failure is written to the server's log with its cause, and the
  world goes on; a creature that fails no longer closes the world again each time it is opened.
- A failing `/hp` command answers with a message and changes nothing for anyone else.

## Commands for other players
- The `/hp` commands that set a player's values take a player's name at the end: `/hp stats all 500 <player>`, `/hp level 100 <player>`,
  `/hp fruit give magma <player>`, `/hp unlock <player>` and the same for `xp`, `respec`, `blade`, `alignment`, `will`, `bounty`, `honor`,
  `max`, `wanted`, `kibble` and `reset`. Without a name they work on the player typing them, as before.
- With a name they also work from the server's console.

## Less lag
- Pirates, marines, townspeople, children, sea beasts and wild animals share their thinking out over the ticks instead of all thinking on
  the same one, and look for a new path less often the farther away their target is. Animals with nowhere to go no longer search for a
  path every tick.
- Quests look only at those counting what just happened instead of the whole quest book: about eight times less work for each player.
- Suna's desert goes back to what it was over several ticks instead of thousands of blocks in one.
- A sailing ship checks the way ahead once a tick instead of twice.

## Fixes
- A quest could be completed and paid twice when finishing it counted toward another. Each is now paid once.
- A world event is over before its rewards are given, so it can never pay twice.
- Opening a second world without closing the game no longer keeps the first one's cooldowns and timers, which could hold back world
  events and passing ships.
- Napoleon, kept through a death, is saved with the player: leaving the game on the death screen no longer loses it.

## Notes
- The Magical Root is a new item, so a server and everyone playing on it need 6.9.0 alike.
