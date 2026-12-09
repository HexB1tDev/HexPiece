# HexPiece 5.4.9: your ship as your base (/hp board, one ship each, safe upgrades), the Boarding Hook, real robberies, the Ryou lag, the new Gura logo

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Everything you've sent is saved word for word in the repository (docs/handoff/owner-requests-5.4.8.md and, for the big
Progression/Quests overhaul and the new /hp, docs/handoff/owner-requests-progression.md), so nothing is lost.

## /hp board: to your ship, wherever she is

You said: "respawn point idea is removed and will be instead a command /hp board (teleports the player to their ship whereever the
ship is".

- **`/hp board`** works for every player, not only operators. It takes you onto your ship's deck, by her helm.
  - **She's loaded** (anywhere, any dimension): you're set on her deck at once, even while she sails.
  - **She's far away and unloaded:** you're taken to where she was last moored, held still while her waters load, then set on her
    deck.
  - **She's gone** (removed some way the game never reported): you're brought back where you stood, and she's struck off your name.
- **Not while you sleep**, and **not in the middle of a fight** (hurt by a creature in the last 5 seconds), so it's no escape button.
  Creative players can always board.
- **Every other `/hp` command** is still operators only, exactly as before. Typing `/hp` alone shows an operator the full list, and
  anyone else the board.
- Your respawn stays Minecraft's own.

## One ship per captain

You said: "the player will be capped at one ship per player."

- The shipwright won't sell you a second starter while your ship is afloat. The counter says why before you pay anything.
- A ship's deed won't launch a second one either.
- **Two ships from an old world?** Both are kept. Only new ones are refused.
- A sunk ship frees your slot. So does one removed by a command.
- Operators: **`/hp ship forget <player>`** frees a player's slot if a ship ever gets stuck in their name.
- Creative players can have as many as they like (for testing).

## Upgrading a ship is safe

You said: "Please double check also that the ships are able to be upgraded to the bigger version safely ... losing the ship means that
all their items are going to be lost."

- **Checked on every upgrade line**, both sides: every chest, stove and brewing stand, and all furniture with what's in it, goes to the
  bigger hull. Anything without a place there comes back to you with its contents.
- **A test proves no two pieces ever land on the same spot.** That case would have buried one chest's contents under another's.
- **Two holes found and fixed:**
  - Furniture she was still holding for you (from an old version's refit) was lost on an upgrade. It goes across now.
  - A crate that ever got smaller would have dropped what no longer fit. It's kept for you now.
- **Everyone aboard during an upgrade** is set on the new deck by her helm, players placed properly by their own game.
- **A crewmate logged out aboard** comes back aboard the new hull, even if she was upgraded while they were away.

## The Boarding Hook (your grappling rope)

You said: "a rope that it serves as the grappling hook only for the ship ... like the harpoon for the catching crates ... just to get
into the ship."

- **A forged iron grapnel on a hemp rope.** Craft it from 4 iron ingots and 2 string:
  ```
  I . I
  . I .
  # I #
  ```
  (I = iron ingot, # = string)
- **Right-click** throws it at a ship's side or deck. It only holds on a ship (yours, or one you're boarding!). Off anything else it
  clatters and comes back.
- **When it bites,** you're drawn up her side, over her rail, across above her deck and straight down onto it. It rides her as she
  sails and turns.
- **It always picks a floor you can actually reach:** her nearest open deck by where it bit, her raised forecastle or quarterdeck
  included, never her hold or under a cabin roof. The way in is checked through her own collision before you're pulled.
- **Fruit users stay dry:** the pull only ever rises from where you are, then comes in over her deck. You never touch the sea, and
  it pulls you straight out if you're already in it.
- **From a boat or a dock:** you're lifted out of the boat and up.
- No fall damage on the rope.
- If something blocks the way, the rope lets go. Right-click again to draw it back yourself.
- Wears by one each boarding: 96 boardings.

## Robbing townsfolk, for real

You said: "The rob dialogue is pretty flat, and they don't really give you anything. After robbing an NPC once ... you shouldn't be able
to rob them again ... chances of the NPC running away to call a marine ... or them fighting back if the player isn't, like, a big pirate
... if the pirate is like an emperor ... they shouldn't ... As a marine, you shouldn't be able to rob people, but you should be able to
gain ... ores by sinking pirate ships."

- **"Hand over your valuables."** is its own choice now, for pirates talking to townsfolk. ("Get out of my sight." is just an insult
  again.) Marines and drifters never see it.
- **What happens depends on your bounty and their temper:**
  - **They hand it over** and run off.
  - **They run for a Marine** (if one is within 40 blocks). They run to him, point you out ("Officer! That pirate tried to rob me!"),
    and the Marine comes for you.
  - **They fight back**, fists up, punching until they're hurt badly, then they run. Gruff folk fight most; timid ones never.
  - **An Emperor of the Sea's bounty (or the King of the Pirates'):** nobody dares. They hand over everything, shaking, and more of it.
  - The bigger your bounty, the fewer dare fight or run for help.
- **Real loot by their trade:**
  - a cook's dishes;
  - a fisher's catch from your 500 seafoods;
  - a shipwright's planks and iron;
  - a merchant's emeralds and gold;
  - a farmer's crops;
  - a doctor's glistering melon and sometimes a golden apple;
  - and so on.
- **Once each:** every townsperson remembers who tried. Try again and they tell you off. Success or not, you only get one go, so
  nobody can re-roll until it works.
- **Lots of new lines:** 4 per temper for every outcome, 100 in all, plus the report and the Marine's answer.
- **A robbery is a crime:** it raises your wanted stars on that island, and they think a lot less of you.
- **Marines get paid for sinking pirates:** sink one of the sea's pirate ships as a Marine and the Navy pays you in iron, gold and
  diamonds by her size, from a few iron for a sloop up to 16 to 24 iron, 8 to 12 gold and 2 to 4 diamonds for a flagship.

## Ryou: the lag, and no more speed

You said: "check WHY armament haki (tested with only ryou) causes a ton of lag whenever it's turned on + Ryou no longer will give a
speed boost."

- **Why, part 1 (server and your game):** the original mod gives Ryou's effects (speed, resistance, jump, fire resistance) again
  **every single tick**, 20 times a second each. Every time, the game re-applied the effect, sent it to you, and checked
  advancements: 80 updates a second per Ryou user.
  - Now each effect is only given again just as it runs out (once in six ticks, never a gap).
- **Why, part 2 (your graphics):** while Armament or Ryou was on, the blackened-hands skin read your skin back from the graphics card
  every minute, and again each time you turned Haki back on. On a phone that's a hard stall.
  - Now it only reads in the first 12 seconds (when your downloaded skin arrives). After that it never reads again.
- **Ryou gives no speed boost** now. Plain Armament (without Ryou) is unchanged.
- I couldn't profile your device from here. These are the two real costs I found in the code. If it still lags, tell me what you
  see (FPS drop, stutter, or rubber-banding) and I'll keep digging.

## The new Gura Gura logo

You said: "New gura gura 2d logo."

- Your pixel-art Tremor fruit, brought down to the 64-pixel square every fruit logo is, crisp edges.
- It replaces the Gura Gura no Mi's icon everywhere the item shows.

## Still on the list (in this order)

1. Village 2.0: real fishing villages on the islands, with bars and cooks.
2. More ships at sea: more pirates, ships just passing by, civilian passenger ships, sea beasts attacking ships.
3. The Navy combat, the ships' lag, the hull collection, crews.
4. Then your big Progression, Masteries & Quest overhaul, and the one /hp command.
5. Finally the full review of the whole mod.
