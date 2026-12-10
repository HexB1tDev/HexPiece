# HexPiece 5.6.1: timed world events (your Progression list, part 6)

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Your list: "randomized server-wide events with limited participation windows ... countdowns, participation requirements, objectives,
difficulty scaling and contribution-based rewards. Support cooperative participation between crew members."

## How events work

- **One event at a time, server-wide,** every 20 to 40 minutes (on the server's own clock: sleeping or /time never brings one sooner).
- **A 3-minute countdown first,** announced in chat with where it is. Then it runs for 10 to 20 minutes, depending on the event.
- **Where:** open sea, an island, the sea off an island's shore, or anywhere (the Cooking Festival). It's placed near an online player.
- **Its foes appear only when someone is near.** Ships, beasts and fighters come up once a player is within reach. If everyone leaves,
  they go, and they come back when someone returns. The count of those still to beat is kept.
- **Requirements:** each event has a minimum level, and the Island Festival is closed to anyone wanted on that island.
- **Difficulty** grows with how many players can take part and their levels: more foes, tougher beasts, bigger ships.
- **Rewards by contribution:**
  - Your points (damage done, foes beaten, ships sunk, hull mended, the deeds the event asks for) set your share of its XP and
    emeralds.
  - An average share earns the event's own reward. More earns more, up to 2.5 times; a little earns at least 0.4 times. Under 10
    points earns nothing.
  - **The objective met:** half again, for its side.
  - **Crews:** +10% for every crewmate who also earned a share (up to +30%).
  - **The top player** also takes the event's prize.
  - Offline when it ends? You're paid at your next login.
- **On your HUD:** a card above your tracked quests with the event's name, its countdown, how far away it is and in which direction,
  its objective bar, and your points and place. After it ends, the outcome stays up for 20 seconds.
- **On the Quests tab:** a new EVENTS section at the top. It shows what the event is, where, the objective, how you help (by your
  side), your points, the top three and the rewards.

## The eleven events

| Event | What happens |
| --- | --- |
| **Sea Beast Invasion** | 2 to 6 tougher sea beasts rise in a stretch of open sea. Hurt and beat them. |
| **Marine Blockade** | Marine ships ring an island. Pirates sink them or slip ashore past them (+40). Marines beat pirates near the island; if the blockade holds, they get the bonus. |
| **Pirate Raid** | Raiders land round whoever is on the island and go for its townsfolk, a few at a time, the last one a captain. Beat them all. Pirates may plunder (rob townsfolk) instead. |
| **Treasure Fleet** | A big treasure ship sails. Sink her: four extra crates of the sea's best spill out, and you have two minutes to reel them in. |
| **Devil Fruit Expedition** | A legendary fruit's map waits on an island. The first eligible player ashore gets it; digging up the fruit wins. |
| **Manhunt** | A wanted pirate captain (much tougher, with two guards) hides on an island and flees from anyone close. Beat him. Pirates on that island are hunted by Marines instead and score for every moment they survive. |
| **Cooking Festival** | Five festival dishes, cooked anywhere, by everyone together. A dish you've never cooked counts double. |
| **Emergency Rescue** | A passenger ship lies sinking and leaking. Board her and mend her hull with planks. Past 90% she's saved; if she sinks, the rescue fails. |
| **Naval Battle** | A pirate fleet and a Marine fleet meet and fight each other. Join your side: points come only from hitting the other fleet. The fleet that wipes out the other, or has more ships afloat at the end, wins. |
| **Island Festival** | On the island: trade, cook, talk, befriend and give gifts together. Robbing there costs you points. |
| **Merchant Fleet** | Merchant ships anchor off an island. Each has a merchant aboard selling rare goods: deck cannon and triple turret kits, cannonballs, gunpowder, iron, sailcloth, two pieces of furniture, sea catches, grand dishes, and one devil fruit map (64 emeralds). |

## Settings and commands

- **Configurable:** config/hexpiece-progression.json has a new "events" section. It sets how often events come, the countdown, and
  for each event whether it's on, its length, its XP and emeralds, and its minimum level.
- **Operators:**
  - `/hp event` starts a random event now.
  - `/hp event <name>` starts that one (sea_beasts, blockade, raid, treasure_fleet, fruit_expedition, manhunt, cooking, rescue,
    naval_battle, festival, merchant_fleet).
  - `/hp event stop` ends the current one, paying out as it stands.

## Still on the list (in this order)

1. The Kraken and the Red Dragon (your legendary bosses). 2. The new Phoenix model. 3. The one /hp. 4. Fruits weak only when fully
under water. Then the full review.
