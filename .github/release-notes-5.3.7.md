# HexPiece 5.3.7: your Soul-Soul fixes, and the Block Homies

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

Everything from your last message is in, plus the last piece of your Soul-Soul spec: the soul-infused Block Homies.

## Napoleon

- **No more slash picture on a hit.** His hits are Minecraft's own now: the target just takes the damage. The crescent and the sparks
  are gone for every Napoleon hit, M1 and right click alike.
- **His new name:** *Napoleon, the Sentient Bicorne*, in gold.
- **His new description** (no Big Mom anywhere, no moves explained): "A sentient bicorne with a soul of his own, a skull grinning on his
  crest. He watches the world from his master's head, growls at whoever stands against them, and has never once been made to serve
  anyone he did not choose."

## Conquest of the Sea: a drill now, not an explosion

- **Your recording plays.** It was never heard because of a timing bug: the let-go reaches the server between two ticks, so the swing's
  "tick 0", where the sound was, never ran. It now plays the moment you let go. There's no explosion any more, so the explosion sounds
  are gone too.
- **It goes where you look.** It leaves from over your right shoulder, where the sword is, and flies at the point 28 blocks down your
  look, so it meets your crosshair, up and down included.
- **A big vortex the whole way.** One long spinning body from the blade to its point, as thick at the end as at the start:
  - it bores 40 blocks out (about 3.5 seconds);
  - it's 5.6 to 8.8 blocks across, depending on how long you held;
  - it spins there for a moment, then winds into its point and is gone.
- **It drills through everything it touches** (terrain damage and mobGriefing on, protected places respected). Every block grows back
  3 seconds after it's gone.
- **Continuous damage.** Whoever it catches is pulled in, spun round it and carried along to its point. They're hurt every quarter of a
  second the whole way (3.5 to 7 a hit, before the blade's edge and your mastery), then flung out of its point at the end.
- The Conqueror's lightning crackles all along it, and bursts out of its point at the end.

## Riding Zeus with a sword

Holding Napoleon or any other sword while you ride Zeus, the sword's idle animation now plays over the ride pose, as you asked: the
sword has priority.

## Soul extraction: twice as long

Z now takes **20 seconds** on a player and **10 seconds** on anything else, double the old times in every case. The pull animation lasts
as long.

## Maser Cannon: the camera

- While it charges and fires, the camera moves behind you and over your head, with the beam running straight up the middle of the screen
  to your crosshair. You can see what you're aiming at.
- Once it fires, your view is locked where you held it until the beam is done.

## Heavenly Feuer Blitz: bigger in every way

- The storm is **12 blocks round and 12 tall** (it was 8).
- The fire tornado is wider, its flames, wind, smoke and embers are all bigger, and Zeus hangs higher over it.
- Prometheus and Zeus circle much wider and grow bigger in it, and the bolts strike more often.
- It's much easier to catch people in it.

## The Block Homies (your spec, section 9)

**Holding Napoleon, sneak and right-click a block.** One soul flies from his blade into the block. It trembles, stands up on two stubby
legs, its arms pop out of its sides, its eyes open and it grins at you.
- **Its look:** its body is the block itself, drawn by the game (its own model, sides and tint). Its arms and legs are cut from the
  block's own texture (dirt on dirt, bark on logs, stone on stone). Its face is drawn on its front: dark ink, or pale ink on dark blocks
  like obsidian.
- **Its faces:** blinking, grinning, laughing now and then (it hops and holds its belly), angry when it punches, hurt when struck, sleepy
  in its last three seconds.
- **It follows you**, fights the hostile creatures near you and whoever strikes you or it, never you or your friends. It punches: a
  wind-up and a blow.
- **Tougher and harder-hitting the harder its block:**

  | Block | Health | Punch |
  |---|---|---|
  | Dirt | 14.5 | 3.5 |
  | Stone | 19.5 | 4.5 |
  | Obsidian | 40 | 7 |

- **Exactly 60 seconds.** Then it walks into the spot it stands on, squares up and sits back down into its block. If it dies or you
  leave, it turns back at once. If its spot is taken, it drops as its block's item instead. Never both, never twice: no duplication.
- **The rules:**
  - one soul each, taken only once it actually stands;
  - up to 7 at once;
  - never a chest or anything that holds items, never bedrock or anything unbreakable, never half a door or bed, never a block a move
    put there;
  - never where you couldn't break the block yourself (spawn protection, claims).
- Its block is kept the way it faced, so a log lying sideways sits back down the same way.
- They're on the moves list as "Block Homies [Sneak+RMB]".

## Things I know aren't perfect yet

- Conquest's tunnel is torn out as it bores and grows back all at once 3 seconds later. Very hard blocks it can't break (bedrock,
  protected places) are left alone, and it passes through them.
- A Block Homie's face is a texture, so on very busy blocks (logs) it reads less strongly than on plain ones.
- The Maser's camera lock is only on your own screen. Other players see your body turn as Minecraft lets it.

## Next

Your sea exploration list, in order:
1. natural pirate and marine ships, never rideable, despawning only when every player is far;
2. pirates fighting marines;
3. sea combat;
4. repairs;
5. crates from sunk ships and the crate spear;
6. the treasure maps by tier;
7. one of each devil fruit per world.

Then the Navy, the ships' lag, hulls and crews. Then the full review of the whole mod.

## Questions for you (I keep working on the defaults)

1. **Block Homies:** is sneak + right-click on a block with Napoleon the gesture you want? Default: yes.
2. **Block Homies:** when one turns back into a block, should its soul come back to your bar? Default: no, it's spent.
3. **Zeus:** I read "the idle animation is gonna play while you're on top of Zeus" as the sword's idle playing over the ride pose. Is
   that right? Default: yes.
4. Napoleon's reach is longer than Yoru's (about 1.9 against 1.55), because his blade is so much longer. Keep it, or cap it at Yoru's?
   Default: keep it.
5. The survey instruments and the folded signals (optional fittings) are hidden for now. Should they go on a shelf instead?
6. Should the evil path's voice lines wait their turn too, one sound at a time?
7. The washstand: keep Minecraft's fill sounds, or make it silent?
8. Should the Conqueror's sound wait for a small zap that's already playing to finish, instead of cutting it?
9. Z with a full bar (7 souls): right now the grab still kills and no soul is stored. Should Z refuse to start at 7 instead?
10. Napoleon can't be stored, so every screen with slots gives him back: anvils, enchanting tables, smithing tables too. Is that what
    you want, or should any of those be allowed?
11. The jar's size: I offered ways to make it lighter (mono sounds, halving the oversized textures, packing the meshes tighter). Want
    them?
12. Ikoku Sovereignty with another blade in your hand: it refuses now. Should it draw Napoleon over it instead? (Maser Cannon does the
    same.)
13. Maser Cannon: 45 seconds of cooldown and 3 souls. Too long, or right for an ultimate?
