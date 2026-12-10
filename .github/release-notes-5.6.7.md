# HexPiece 5.6.7: your bug list (the bosses alive, surprise events, armed Marines, a red Captain's Log, the Phoenix's eyes)

Everything on your list after 5.6.6.

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

## The Kraken

- **Tentacles rise one at a time,** never all at once in a ring. Each comes up out of the sea near whoever is fighting it, never under a ship. The next one rises a few seconds after the last goes down.
- **The Kraken's body is never seen,** not even under the water, until all eight tentacles are down. Then it surfaces near you, roars and fights.
- **Killing a tentacle no longer completes the Kraken's quest.** The quest matched by prefix, so `boss:kraken_tentacle` counted as `boss:kraken`. A tentacle is just a tentacle now; only the Kraken itself pays its quest.
- **It's alive now:**
  - The tentacles writhe all the time, a wave running up each one.
  - They track you and coil back deeper before a slam. A ring of sea bursts up where a slam lands.
  - A new attack, **the sweep:** a tentacle leans out and whips across the water at deck height, throwing everyone in its arc.
  - Risen, the Kraken keeps turning to face you, its eyes on you. Its arms curl and sway, and its mantle breathes.
  - **The ink beam:** its beak opens wide and pours a churning violet-black beam that follows you slowly. It hurts and blinds.
  - **Bubble volleys:** great bubbles from its beak that burst on contact. They drift straight, so you can dodge them, and hitting one first pops it harmlessly. While it's still hidden, bubbles also rise out of the deep at whoever fights its tentacles.
  - **The roar:** all eight arms thrown up, beak wide.
- The HUD shows **"KRAKEN'S TENTACLES 3 / 8":** the beaten ones crossed out, the live one in red, the rest still to rise.

## Pyrrhax

- **Its neck reaches for you:**
  - It bends down to the ground to bite you at its feet; its jaws close where you are.
  - It aims its fire socket at you when it breathes.
  - Its head follows you the rest of the time.
- **Its body reacts:**
  - It breathes, and its tail sways (harder when it walks).
  - It snarls now and then.
  - Hit, it rears back with its jaw open and its wings flared.
  - **It roars** with its wings raised like sails.
- **Its fire is drawn now.** Before, the fire's renderer only ran while a player used dragon-fruit fire, so Pyrrhax's breath was never seen. It is also longer (22 blocks).
- **In the water it takes wing at once** and flies to the nearest dry land. It never walks into the sea, and it never glides down onto water.

## Events are a surprise now

- **No more server-wide announcements and no countdown.** An event simply happens.
- **You find one by coming upon it.** When you sail or walk into it, you get one line in the chat and its card on the HUD. The Quests tab's EVENTS shows it only to those who found it.
- **The Cooking Festival** is found by cooking one of its dishes.
- **A Marine blockade only closes round an island the Marines hold.** About a third of islands are Marine-held; it's fixed by the world's seed. **A manhunt only hides on a pirates' haunt.**
- Its news and its ending go only to those who were there.

## Chat

- **One look for HexPiece's lines:** an icon and a bold tag in its colour, a thin bar, then the line, with asides in grey. This covers events, bosses, quests and levels.
- **Fewer lines:**
  - "has fallen!" goes only to those who fought it or saw it fall.
  - The boss hints ("The sea churns...") went to the action bar.
  - The event lines are gone, as above.

## Ships

- **NPC ships take fruit, blade and Haki blows in proportion to the blow:** six times its damage on a body, half again with Haki.
- **End-game moves sink an NPC ship outright:** any blow of 40 or more on a body.
- **Player-owned ships now take those blows too, but massively reduced:** 15% of the old capped share. Never your own ship, never a crewmate's, never an offline player's.
- **A sunk NPC ship's crew is wrecked.** They never talk to you in any way (no talk, trade, gift, robbery or speech bubble). They can't swim either: they sink and drown.

## Marines with guns

- Every Marine who doesn't use a sword has about a 50% chance to carry one of our guns: the Flintlock, or for captains the Marine Longarm half the time. The gun is in their hand, where you can see it.
- **How they shoot:**
  - From 3.5 to 26 blocks, with you in sight, they raise the gun and aim for about two-thirds of a second.
  - They fire one ball at your body (never your head). The aim is a few degrees off, wider the farther away you are.
  - Then they reload: 2.4 s for the Flintlock, 3.5 s for the Longarm.
- Closer than 3.5 blocks they fight with their fists. Ashore they keep about 14 blocks off.
- **Aboard their own ship they hold their post and fire from the deck** while the cannons do their own work.
- The rest stay as before: swordsmen and bare-handed fighters.

## The Captain's Log (P): red and cream

- **A red cover on a cream page,** a hemp rope round it knotted at the corners, a skull and crossbones on the cover.
- **No animated background:** the world is just dimmed, still.
- **On the left, your wanted plaque:** your flag, WANTED, your name, side and rank.
- **Livelier to use:**
  - Tabs rise to the pointer, and the open one gets a gold underline.
  - Buttons are red with a gold edge on hover.
  - The "+" buttons are red wax seals that swell under the pointer.
- **Every page** (Masteries, Quests, Style & Haki, Devil Fruit, Crew) is in the new colours.

## The Phoenix's eyes

- **New eyes on the full Phoenix,** replacing the drowsy, heavy-lidded ones: fierce molten amber with a black slit pupil and a glint, a hard dark brow cut down toward the beak, and a dark rim under each eye.
- **It blinks** every four to six seconds, sometimes twice.

## Questions

- **Player ships taking fruit damage again** (reduced) changes what you asked in 5.4.8 ("just not player-owned ships"). If you want them fully immune again, say so.
- **Marine-held islands** are not marked anywhere yet. Want a flag on their docks, or a line when you sail into Marine waters?
