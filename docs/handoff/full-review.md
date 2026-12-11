# THE FULL REVIEW (5.7.1 to 5.7.9), in plain words

The owner asked: "review the mod step by step, check that it's as optimized as can be ... compatible with multiplayer, with servers
... reduce lag as much as possible ... smooth out the mod as much as possible. Remove redundant stuff that is not needed anymore."
This is what was done, what was looked at and left, and what only the owner can decide. The details of each step are in its handoff
(docs/handoff/next-ai-5.7.1.md does not exist: 5.7.1 is in next-ai-5.7.2.md section 1).

**None of this has been tried in a game yet:** every step was proved by the build, the 31 test suites and, for anything drawn, by
renders. Only the owner can launch it.

## What changed

### Things you could notice

- **A world event's result card no longer sticks on the HUD** until the next event (5.7.6). The server's 5-second refresh kept
  restarting its 20-second clock.
- **The will page** (Conqueror's Haki) says "What drives it:" over the will's deeds instead of promising mastery for them, and its
  Haki and Ryou colour names are whole ("Red and Black", not "Red and Bl...") (5.7.7).

### Lag and traffic

- **Ships at rest** with no one aboard tell nearby players their state 4 times a second instead of 20, and at once when anything
  changes (5.7.8). The client's smoothing hides the gaps: measured, under 3 hundredths of a block.
- **Sea beasts** no longer search a 384-block box for players on every tick; they look over the world's player list, as the bosses
  do (5.7.8).
- **The bosses' effects and health bars** no longer search the world every frame while no boss is loaded (5.7.6).
- **The will's deeds** (every kill, blow, trade, advancement and King's block watched, a King's travels written into their save
  every 2 seconds) are gone: since the one power system, the mastery they gave went nowhere (5.7.7).
- **Small per-frame costs on the client:** katana textures and the clash letters' names made once (5.7.8); the old Style & Haki
  page's contents, built at every P menu opening though never shown, gone (5.7.4).

### Memory over a long session (servers above all)

- Per-player tables on the server let go of a player at logout (5.7.1 and 5.7.3: boss looks, island events, style help, NPC barks).
- An unloaded world's ships list is dropped (5.7.2): before, the whole old client world could be kept after each dimension change.
- Armament Haki's blackened copy of a player's skin is let go once they are gone from your world (5.7.8); two small lists that only
  ever grew (who fired a gun, who drew a blade with Haki) are cleared when you leave (5.7.8).

### Redundant things removed

- **Old-save code** (no old worlds): merit into honour, the Fishman Karate reset, ships saved before their grid or bunks (5.7.1,
  5.7.2), the old Ryou colour menu's saved choice (5.7.5).
- **Dead code:** the Mochi trident you dropped (its swings, Mogura in the hand, trails, five clips) (5.7.5); about 20 methods and 55
  values nothing used, 50 unused imports (5.7.5); mastery training that the one power system overwrites (Swordsman's cuts 5.7.3,
  Observation's 5.7.7); eight values only ever written and three packet fields never read (5.7.6); a line of the Light fruit's state and a save key no one read (5.7.9).
- **Files nothing used:** three old Conqueror thunder recordings (your own recordings replaced them in 5.0.2) and a test animation
  out of the jar, with the tool that made the thunders (5.7.7).

## Looked at and left as they are (each one checked, nothing gained by a change)

- Every packet the mod sends: each goes to one player or to those near an entity, and every one sent while the server ticks is
  sent only on a change or while a move runs (5.7.2, 5.7.6, 5.7.8). Every field of every packet is read on the other side (5.7.6,
  5.7.9).
- Every wide search the server makes for nearby creatures runs on a move, an event or a clock of at least a second, but the sea
  beasts' (fixed) (5.7.8). The NPCs (pirates, Marines, townsfolk, children) look around every half second or so (5.7.8).
- What the world saves is written only when it changes, and a ship's chart is capped (5.7.9). Every saved key has a reader and a
  writer (5.7.9).
- Single player runs the world and your screen side by side in one game: every list both could touch is kept apart per side,
  locked, filled once, or touched by one side only (5.7.9).
- The HUD's per-frame work, the fruits' effects, the client's other per-tick searches (5.7.5, 5.7.7).
- Every tool that builds the mod's files still makes something it ships (5.7.8).

## Only the owner can decide

1. **Bullets dodged with Visual Haki** do not count for the "dodge" quests; blows dodged do. Should bullets count too? (one line)
2. **The roars:** the Kraken's and Pyrrhax's roars wait for your sound files (sounds.json's piece.kraken.roar and piece.dragon.roar).
3. Anything you notice in game after these versions: every step above was meant to change nothing you can see but the two fixes.
