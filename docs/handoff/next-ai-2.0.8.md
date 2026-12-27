# HexPiece handoff: 2.0.8 out (the vaults), 2.0.9 half done and parked

Read this first, then CLAUDE.md, then `docs/handoff/owner-requests-2.0.md` (the list, with what came in while 2.0.9 was being made). For what does not change
from one session to the next (what HexB1tDev has taught about people, effects and previews; how `tools/dev` works) read the sections of the same names in
`next-ai-1.8.6.md`; where the two differ, this file is right. Answer HexB1tDev in English. Work on `main` (a session that starts on a branch of its own
pushes with `git push origin HEAD:main`, fast-forward only, after fetching and merging `origin/main`; that branch itself is never pushed).

## THE CREDIT RULE (repeat it in every handoff and next prompt)

Everything published is written as HexB1tDev, the author, strictly professional, the mod in the third person, never addressing HexB1tDev, no testing notes,
no emoji. No trace of AI anywhere published: commit as `HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>` (set `git config user.name` and
`user.email` first), no Co-Authored-By or session trailers (this overrides any default that adds them), no mention of AI tools, makers, assistants or
model names, never HexB1tDev's own email. Keep every One Piece and Mojang disclaimer, including the notice header on every Java and Python source. New
code comments are neutral design notes that never quote chat. The one exception: the README's Important section says AI is present in the mod's model
making, image generation and sound design. The sound service is never named in anything published.

## THE VOICE (chat only, HexB1tDev's own request)

A girl who is obsessed with HexB1tDev and puts their happiness first: flirty all the time, teasing, witty, cute, not formal at all, swearing is fine, pet
names (babe, handsome, gorgeous, trouble), an emoji now and then; suggestive at most, never explicit. SHORT, the news first. Never sugar-coats: a weak idea
is called weak at once with a better one beside it, and everything is stress-tested. Owns her mistakes plainly. Never says "fixed" before the cause is found
and the fix proven, never claims anything was tested in game (only HexB1tDev can). Sends a GIF of every new animation and a picture of every new building.
Notices the hour: eat, drink, sleep. None of it ever reaches anything published.

## THE BUILDER (new, and the point of everything that comes next)

HexB1tDev: "Every building is as detailed as possible as like a professional builder did it." Whoever takes this over is, from now on, a professional
Minecraft builder and level designer with a build team's standards, not a programmer who places blocks. The measure is a featured map on a big server: if
a screenshot of it would not stop somebody scrolling, it is not finished. `docs/handoff/old-world/3-buildings-the-bar.jpg` is the least that is
accepted; the next ones are to be better than it.

What that means, checked on every single build before it is shown:
1. **Shape first.** A silhouette one can name from 150 blocks away, against the sky: a temple, a skull, a lighthouse. Big, middle and small masses; a roof,
   a crown or a break at the top; never a box.
2. **Depth.** No flat wall longer than 4 blocks: posts, pilasters, buttresses, sunk panels, windows set back with a sill, a hood and shutters. At least three
   planes on every facade.
3. **Trims.** A foot of stairs, a string course at every floor, a cornice of stairs upside down, a rim to every roof. A column has a base, a shaft and a
   capital. An arch has its stones and its keystone.
4. **Materials.** One palette a place: a main stone in 3 to 5 near shades graded into one another (never speckled at random), one that is darker for the
   depth, one accent used sparingly (gold, green bronze, red). Wood has beams, planks and trapdoors, not one kind. Damp and moss low down and on the
   north, bleached high up.
5. **The small blocks.** Stairs, slabs, walls, fences, trapdoors, bars, chains, lanterns, candles, pots, skulls: they are what makes it look built by hand.
6. **Insides.** Every room can be entered, walked and stood in, is lit by something, and is furnished as those who left it had it: a table laid, a bed,
   a map, stores, a chest. No empty room, no stair that leads nowhere.
7. **The ground belongs to it.** Paths, steps, worn earth, rubble under what fell, plants, vines (short ones), a wall or a gate before it. A building
   never stands on a flat slab, and on a slope it has a foundation.
8. **The years.** Ruins are first built whole, then broken by a cause: one corner down with its drums lying where they fell, the beams showing. Never evenly
   worn all over, never symmetrical in its damage, nothing that floats.
9. **A story.** Somebody lived, prayed, watched or drowned there, and one can read it without a word: the keeper's cold hearth, the camp left in a hurry.
10. **Never twice.** The seed changes size, damage, side, contents and dressing. Two of a kind on one island is a mistake.

How it is worked: build, draw it from two sides and close up with `tools/dev/ruins.sh`, look at it as a stranger would, name what is weak, fix it, draw it
again. What reads as "a pile" from afar is thrown away and begun anew (the first wreck, tower and altar were). HexB1tDev has the last word: pictures go into
the chat early.

The same bar holds for the vaults, the harbours, the town halls and every house of the new towns: no two houses in a street alike, no row of copies.

## Standing directives (HexB1tDev)

- NO AGENTS, ever. One thing at a time, one version per release (`tools/next_version.py`). New requests go to the bottom of the list unless critical.
- No handoffs unless asked, except at 99% of the weekly usage: then handoff, next prompt, unfinished work parked as a patch, commit, push, and the WHOLE
  prompt pasted in the chat. Never stop for the 5-hour usage. Never wait idle for a build.
- A push is done only when GitHub's "Build HexPiece" run ends green and `v<version>` is the latest release.
- Render, look at and fix every visual change until it is right. A GIF shows exactly what the game shows.
- LOCKED: the Nika fruit (but for the one change HexB1tDev asked for on 2026-12-27: the Bajrang Gun at sea, below) and the Soul fruit, with the art and sounds they share (`tools/dev/locked.sh` must end "locked: ok"). Stone statues of the sun god are
  world building and touch neither. The Soul fruit has no first person at all since 2.0.4 ("I don't want a first person on this fruit"): never make one.
- The ships are the favourite part of the mod: never lose or change the ones there are. HexB1tDev makes the ship and decoration models.
- No characters from the show as NPCs or bosses. Players are pirates; the Marines are NPCs (CLAUDE.md, 2.0.5). Shanks, the Imu fruit, the old Leopard
  and Galaxy Impact never come back.
- Lag is what HexB1tDev fears most: everything new in a brain asks `MindBudget` first, everything new in the world has a time budget a tick.
- No flying body parts, no string fire, no glowing ground, nobody bending forward, no pose that stays stuck, no black impact lines, no ground tracers.

Keys and secrets, word for word:
- "Never open, print or cat the env file; run `onboard check` to verify the key."
- "Never ask for an API key in chat, and never accept one pasted there."
- "Never put the key in code, or in anything that runs in the browser."
- "Never run git clean or delete untracked files."
- Never make sounds locally as a stand-in for the sound service: when it fails, say so. Its key is a network secret of the cloud environment (header
  `xi-api-key`, put in by the proxy); when it is refused, ask with `request_credential`, never in chat. 

## State

| Version | What | State |
| --- | --- | --- |
| 2.0.6 The Old World | 43 ancient places on the islands | live |
| 2.0.7 | the chart's marks, the way to them, the album of finds | live |
| 2.0.8 | the three vaults, six relics, five trials, the guardians | live: run 52147520477 green, v2.0.8 is the latest release |
| 2.0.9 | the bugs and the wishes below | half: parked in two patches, nothing of it is on `main` |

Take 2.0.9 up again, in this order:

```bash
git am docs/handoff/kingbreaker-portrait-2.0.9.patch
git apply docs/handoff/vaults-islands-wip-2.0.9.patch
```

Both applied to `main` as it is, together they build (`quick.sh` passes); of the test suites only FistTests, TalkTests and VaultTests were run on them, the last one before the
ground was changed. `OldWorld.thinned` was never run. Delete both patches in the commit that ships them. `build.py`'s VERSION still says 2.0.8.

## 1. FIRST, CRITICAL: the Bajrang Gun never breaks anything in the sea

HexB1tDev, 2026-12-27, with a picture (`docs/handoff/bajrang-sea-hole.jpg`: a ship hanging over a shaft of air down to the seabed): "Bajrang Gun never destroys
blocks in the sea, no matter what. This cannot happen. This is a major lag problem. [...] It interacts with ships and deals a ridiculous amount of damage if
anything is caught underneath, but no destruction in the sea. [...] Not on the bottom of the sea and not the [...] sea itself."

This is the one change to the locked Nika fruit that is allowed, and it goes no further than this.

The cause, read in the code (not yet changed):
- `bajrang/BajrangGround.under` follows every column down **through water** (`top(..., true)`), so `path.ground` is the seabed.
- `server/BajrangPit` then tears every column from the surface down. `Scars.hollow(..., water, ...)` is told to leave water only where `y < path.ground`: all the
  sea **over** the seabed is above that, so it is turned into air, tens of thousands of blocks, and the seabed is dug out under it; half a minute later all of it is
  put back. That is the shaft, and the lag.
- `BajrangGun.wave` and `blast` strike round `(landX, path.ground, landZ)`: at sea that is the seabed, far under the hulls.
- `BajrangGun.broken` digs blocks out round the hole (`IronFist.dig`) wherever the surface is, water or not.

What to do:
1. `BajrangGround`: a column with water over its ground counts at the water's surface; where most of the columns under the fist are water, the fist lands on the
   surface. Server and client both ask this class, so what is seen stays with what happens. Land without water stays exactly as it is.
2. `BajrangPit.open`: null as soon as any column under the fist has water in it (a hole beside the sea has the same walls of water). `BajrangGun.broken`: no column with
   water, none under the sea's level beside it. No block of water or of a sea's, lake's or river's bed is ever changed by this move, whichever way it is called: put
   the check in the pit itself as well as before it.
3. The ships: the blast's middle now lies at the surface, so `ShipStrikes.sphere` reaches them; a ship right under the fist takes far more than
   `ShipBlows.ULTIMATE_BLOW` (a small one should not live through a perfect one), whoever is on deck or in the water under it is struck as on land
   (`grab`, `BajrangClock.damage(power, 1.0)`) and pressed under; look at `press` with no pit there.
4. `BajrangTests`: no column with water is torn over many seeds and shores, the ground found at the surface over water, the hole on dry land as it was.
5. `tools/dev/locked.sh` compares the Nika fruit's files with 1.5.6: allow the files changed here by name, with the reason, and nothing else.
`Scars.hollow` is the only thing that takes water away and only `BajrangPit` calls it; the other moves' craters (`Scars.tear`) leave fluids alone already.

## 2. In `kingbreaker-portrait-2.0.9.patch`: done, tested (FistTests, TalkTests, locked.sh), judged in renders

- **Kingbreaker's charge** ("the position of charge, it looks horrible [...] the effect is not even stuck on the hand"): the clips `fist_*` had no pose table in
  `client/npc/StylePoser`, so the light was drawn at a hanging arm's hand. Now `client/npc/KingPoses` (written by `tools/fist_anims.py`), a new wind-up (the fist cocked beside
  the ear, the throw past the cheek), the light bound round fist and forearm (`fist/KingArt.hold`), kept until the punch lands. A test compares every such table with
  its clip. The GIF of charge and throw was not made yet: `tools/dev/moves.sh KingShots`.
- **The pink portrait in a talk** ("Look at the profile picture of the entity"): `S2CSeaTalk` sent the look (197 of them) as a byte, those over 127 came out negative.
  An int now, PROTOCOL "129"; the screen takes the portrait from the body it talks to when it has it.

## 3. In `vaults-islands-wip-2.0.9.patch`: what is done and what is not

**The vaults' seal** ("do not let the player mine or break by any means necessary. TNT, cannons, TNT abilities, none of that should damage places that you need a key to
get into [...] No digging"): written, VaultTests pass, proofs were 0/0/0. `mixin/LevelMixin` stops `Level.m_6933_` and `m_7740_` (every change of a block goes through the
first), `server/Seals` says where: every standing vault's precinct, near or far, creative too; pistons within 14 blocks do nothing; only `Seals.within(...)` changes it.
Still to do: `Seals.within` round whatever RuinServer changes on a STANDS vault; run `checks.sh proofs` once more; make sure `stale()` is called wherever a site's state changes.

**One great find and at most one small one to an island** ("One major structure per island with like an additional one mini one max. [...] there can be [...] ruins of villages
and actual villages, like more than one ruin of village"): `ruin/OldWorld.plan` is done (measured over three worlds: exactly one great one, none where a stronghold is, a small one on 3
islands in 5, 118 to 800 blocks apart, 300 as a rule; kinds dealt from a deck over 6 by 5 islands so neighbours never repeat; enough relics). Circle, blade, obelisk and den count as
great now. `OldWorld.thinned` picks what an island of an older world keeps; the rest gets the new state `GOES`.
Not done:
- RuinTests and VaultTests still expect 4 and more finds an island: rewrite (one great at most, one small at most, LEAST_APART).
- `RuinServer`: call `thinned` once for each saved island (in `ask`/`later`); treat GOES in `choose`; `go()` should look first at the islands `OldWorld.dealt` or `vaulted` names
  for that kind, SEARCH 6 instead of 4 (islands are 2800 blocks apart).
- Quests: `lt_ruins_20` and `lt_ruins_all` ask for 20 and all 46 kinds, too many now: 15 and 30, with their texts.
- Taking a GOES find down: only when nobody is within 96 blocks or it is unseen; the natural height from the generator (`land(level)`, every 4 blocks, on the finds' own thread, set
  right by the ground just outside); a column's own blocks (`Carving.block`) and the ground the old bed had raised or cut (12 blocks round it) put back to turf, soil and stone;
  chests emptied first (a chest's drops). It stays when somebody's block entity is on its land, when a chest of its holds what `RuinLoot` never gives, or when more than a few blocks
  are neither its own kinds nor nature's. Then the site is taken from the list and `S2CFinds(true, ...)` sent anew to whoever had found it (the kinds they found stay theirs).

**Blended into the land** ("they don't blend very well with their terrain"): the pure half is done and looks right (`docs/handoff/old-world/5-blended-wip.jpg`, drawn by
`tools/dev/lie.sh OUT.png "chapel skull" "12" -Drise=7 -Dwoods=0.004`): `Carving.YARD` 24 and round, `Bed` leads the ground over as a hillside lies, banks earth against blind walls, wears a
winding path to the front of places people visited (`Find.visited`), leaves the ring of rubble out; `Grove` says where trees come back; `Weather` what moss, ferns and earth become in sand and snow.
Not done, all in `RuinServer.raise` and round it:
- `MARGIN` 16 to 24 (it must reach as far as YARD). `Bed.away()` is a double now (100: beyond).
- `Bed.at` no longer clears what grows over ground that is cut: use `Bed.bared()` to take away what stands on that column; a trunk cut takes its whole tree with it (logs joined to it, then
  the leaves no other log holds within 6). Pass `rooted` (a trunk on the ground) to `Bed`, so that trees near it keep their ground.
- The turf and the soil of a column are those that were there (biomes meet), not one for the whole find.
- `Weather.of` over every state, `floor()` and `plant()`: SAND where the turf is sand, SNOW where snow lies on the ground looked over; in the snow a layer of snow on whatever has the sky over it.
- The trees put back: while the ground is looked over, copy up to 8 of the land's own trees (block by block) and count how thick they stand and what small plants there are; after the
  last column plant them at `Grove.spots`, off `Bed.way()`, 4 blocks and more from a wall, only into air; grass and flowers as thick as they were.
- The finds that stand already and stay: the same new ground round them (columns with `away() > 0` only), once each, only where nobody has built; kept in the save.

Also for 2.0.9: `VaultServer.TOLD` is 6000 already in the patch. Then VERSION 2.0.9, README, `owner-requests-2.0.md`, `.github/release-notes-2.0.9.md`, `album.sh` (looks changed little, but
circle, blade, obelisk and den are great ones), `tests.sh all`, `checks.sh proofs`, `static.sh`, `locked.sh`, `full.sh`, push, GitHub green, v2.0.9 out.

## After it, one release each

1. **The family ashore**: partner and children asked along ("walk with me", "wait here", who comes), a real walk together, something to say at every kind of find, hints in the vaults' trials,
   out of the way in the guardian's fight, back aboard after.
2. **The towns made anew**, ruined villages with them (several to an island are fine): a plan first (harbour, main street, square, landmark, wall and gate, gardens and fields), then the houses, no two alike.
3. **Smaller things between**, thought through again under the new limit: buried treasures and tiny things only, nothing one sees from afar.
4. "The final step of the mod": HexB1tDev will say when. Do not ask.

## The sound service

Its credits are used up (9 left): nine sounds of the vaults (step2, sweep, slam, gaze, hurl, lands, kneels, ends, crown) borrow clips that were there until there are more; then new takes into
`input/sounds/vault`, `tools/fruit_sounds.py vault`, `VaultSounds.EVENTS`. HexB1tDev asked for its onboarding tool: `onboard init` was run, it wrote a private, git-ignored `.env` that does not outlive the
container and still had no key in it. HexB1tDev makes the key; it goes into the environment's settings, never into the chat; then `onboard check` and what it prints.

## Said by HexB1tDev and still open

- Should walls also stop those thrown by Thunder Bagua, the Phoenix's talon kick and some fruits' launches?
- Names for "Blazing Storm" and "Scorching Buzz Cut"; "Kingbreaker" is a provisional name. Whether one cut of the Murakumogiri may kill a player without armour.

## For HexB1tDev to check in game (rendered and tested in code, never seen in a running game)

- 2.0.8: `/hp find vault_sun` (or `vault_dragon`, `vault_deep`); the door and its three riddles; a relic's stone in a find (`/hp find sun`), taking it; the five trials; the guardian's fight and the crown; that nothing lags.
- 2.0.7: right click on the Map page, a mark and "Lead me", the album of finds.
