# HexPiece 5.5.5: crews (founded, run and flown from the new Crew page of your log)

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

From the list: crews. Built fresh on today's code, using the old parked crew work as the blueprint. There is no /crew command (your
rule: /hp is the only command). A crew is run entirely from the **Crew** page of your log (P).

## The Crew page (P, fourth tab)

- **Not in a crew:**
  - type your crew's name straight in, then Enter or **Found**. You become its captain.
  - every invitation you hold, with who sent it and its countdown, with **Join** or **x**.
  - a short list of what a crew gives you.
- **In a crew:**
  - **the crew:** every member with their place (Captain, Officer, Deckhand) and a dot showing who is on the server.
  - **Invite a player:** for the captain and officers, the players of your side who have no crew, nearest first, with how far away each is.
  - **the crew's name, side and banner** on the right; the captain can **Rename** it.
  - **click a member** for what you may do to them: Make Officer, Make Deckhand, Make Captain, Put out.
  - **click a player** to **Invite aboard**.
  - **Leave crew** along the bottom, and **Disband** for the captain.
- **Anything that can't be undone asks "Sure?" first:** Put out, Make Captain, Leave crew and Disband.
- The page refreshes every two seconds while it is open.

## Who may do what

| | Captain | Officer | Deckhand |
| --- | --- | --- | --- |
| Rename, disband, promote, demote, hand over the captaincy | yes | | |
| Invite, set the crew's banner, work on a crewmate's ship with the hammer | yes | yes | |
| Put out | anyone | deckhands | |

- **Size and sides:** at most 24 players, all of one side (pirates with pirates, Marines with Marines). One crew per player.
- **Invitations** last two minutes. You can hold at most six at once.
- **If the captain leaves,** the first officer takes over (or the first deckhand if there are no officers). The last one out ends the crew.
- **Names** are 3 to 24 letters. No two crews share a name, whatever the capitals.

## What a crew does

- **No friendly fire:** crewmates never hurt one another (a blow, a shot or a fruit's move). Their cannon balls and blows never damage
  each other's ships either.
- **The Conqueror's Haki leaves crewmates alone:** neither the G tap's gust nor the G hold's release touches them.
- **Work on each other's ships:** the captain and officers can use the shipwright's hammer on a crewmate's ship (her fittings, look,
  furniture, shape).
- **The crew's name sails with every member's ship,** after her own name over her hull bar.
- **One banner for the whole crew:** the hammer's Flag tab has a new row.
  - **Make this the crew's:** the captain or an officer turns the flag drawn there into the crew's banner.
  - **Fly the crew's banner:** any member loads it onto their ship's flag (then Apply).
- **Crew news** comes in chat: who joined, left, was promoted or put out, a new name, a new banner. An invitation tells you to open your
  log.

## Still on the list (in this order)

1. The rest of the ships' lag (the parked work) and the waiting questions.
2. Your Progression, Masteries & Quest overhaul (with the one /hp command and fruits only weak when FULLY under water).
3. The full review.
