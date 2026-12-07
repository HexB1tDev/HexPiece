# HexPiece: handoff at 5.4.3 (sunk ships leave chests ranked by rarity, and the crate spear), then THE TREASURE MAPS (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. Fetch it first: it is the newest. Push to the branch your session
names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`.

Read with this file:
- docs/handoff/next-ai-5.4.2.md: 5.4.0 to 5.4.2 (sea combat, mending, the owner's fixes on 5.3.9) and its section 2 (defects left).
- docs/handoff/next-ai-5.3.9.md sections 4 to 7 and docs/handoff/next-ai-5.3.8.md sections 1 and 2 (the sea's own ships).
- docs/handoff/sea-exploration-brief.md: THE OWNER'S SEA EXPLORATION LIST, VERBATIM.
- docs/handoff/next-ai-5.2.7.md: section 3 THE NAVY COMBAT, section 9 THE PERSONALITY.
- docs/handoff/next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md, before any ship work.
- docs/handoff/next-ai-4.4.9.md section 5: building and proving names.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English.

**THE OWNER, STANDING (2026-12-05):** "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer,
then just fucking skip them until the work is done, and then ask them again. Don't pause."

**THE WAKE-UPS (the owner, 2026-12-07):** a one-shot scheduled task into the working session every 5 hours 5 minutes. Each wake-up's
FIRST act: list_triggers (never two pending), then send_later (delay_minutes 305, initiation human_schedule, name "HexPiece wake-up
(every 5h05)", the same message word for word), then report where things stand, then carry on. A new session starts its own chain as
its first act; an old session's wake-ups land in the old session.

**FIRST PERSON IS CANCELLED** (the owner, 2026-12-07: "We're not doing first persons anymore").

**THE ORDER, FROM HERE:**
1. Check 5.4.3's runs are green (if not, fix that first).
2. **THE REST OF THE SEA EXPLORATION** (docs/handoff/sea-exploration-brief.md), in its order:
   - **the treasure maps and their tiers (items 9, 10): NEXT, section 3.** Their buried chests are the legendary gold and the mythical
     diamond chests 5.4.3 already draws (fleet/ChestArt): use them.
   - **THE RULE THAT CANNOT PASS: ONE OF EACH DEVIL FRUIT PER WORLD** (item 11), built with the maps: a map's fruit is the world's one.
3. **Then:** THE NAVY COMBAT (next-ai-5.2.7.md section 3; merge it with the sea exploration, much is built now: don't build twice),
   the ships' lag (docs/handoff/lag-deck-eye-wip-5.2.8.patch), the hull collection (docs/handoff/hull-shells-wip-5.2.3.patch), crews
   (docs/handoff/crews-wip-5.1.4.patch: check what 5.4.2 already gives the sea's ships before using it), the waiting questions
   (section 6).
4. **FINALLY, THE FULL REVIEW** (the owner: "review the mod step by step, check that it's as optimized as can be ... compatible with
   multiplayer, with servers ... reduce lag as much as possible ... smooth out the mod as much as possible. Remove redundant stuff that
   is not needed anymore").

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.4.0 | fruits, swords and Haki hurt ships (item 5) | green |
| 5.4.1 | mending a ship (item 6) | green |
| 5.4.2 | the owner's fixes on 5.3.9: helmsman, gun crews, crew dead sinks her, slower, near islands by stars, no jib | green (Build and Release) |
| 5.4.3 | crates from sunk ships and the crate spear (items 7, 8), chests coloured by rank (the owner's ask on the way) | this push: check |

5.4.2's jib removal was rendered this session (tools/fleet_view.py, tern_patrol_cutter and cinderfin_sloop, both rigs): gone in all
four. tools/fleet_view.py now honours a texture's alpha (a cut-out piece is skipped, as the game's cutout does): before, the sloop's
topsail showed a black triangle in the renders only.

## 1. What 5.4.3 made

The owner (sea-exploration-brief.md, items 7 and 8), then on the way (2026-12-07): "Please make sure that the chest models, like
depending on their rarity, the stuff that is inside, they have a different color. Like make them like legendaries, like look more like
appealing, like golden, or like the mythical being like diamond or something."

**Chests out of a sinking ship** (fleet/FleetShip.provisions, fleet/CrateLoot, fleet/FloatingCrate):
- A natural ship (FleetShip.natural) at sinkTicks == CRATES_AT (30) throws CrateLoot.crates(tier) chests (2, 3, or 4-5) up and out,
  alternately starboard and port along the middle 70% of her length. CrateLoot.overSide finds each one's start: over her weather
  deck + 0.6, outside her bulwarks by HALF + CLEAR, moved out by 0.25 until the column from under her waterline to over its toss is
  clear of all of her solids (DeckSolver.penetration: a raised bow, a gun's muzzle, channels). Its toss: out OUT + rand OUT_MORE,
  up UP + rand UP_MORE (blocks a tick). FleetTests flies every hull's every chest through DeckMover (three velocities) and proves each
  one falls into the sea on its own side, never touching her.
- A player's own ship still leaves her sea-floor salvage chest (salvage only `if (!this.natural)`).
- CrateLoot.roll: 2 + tier + rand(2) stacks (3 to 6), one stack a store, a repeat draw drawn again; counts a quarter more a tier.
  "Nothing too valuable": food, ores and metal, her own stores; gold ingots from tier 2, an emerald seldom at tier 3.
- FloatingCrate (hexhaki:fleet_crate, 0.875): rides FLOAT_DEPTH under, drifts, moves with Entity.move (hulls and shores stop it), gone
  after LIFE 12000. Synced REEL and RANK; saved fleet_loot, fleet_life, fleet_rank, fleet_drift_x/z. Its splash is quiet
  (setSilent m_20225_: the ship going down is the moment's sound).

**Ranked chests** (the owner's ask):
- fleet/ChestArt (pure): a chest as a 3D mesh (FireMesh quads, lit by a fixed sun turned with it and the world's light), Minecraft's
  chest's shape (14 pixels, the lid from 3 over its middle, the latch in front at -z), in the fruits' ranks' colours, a sailor's sea
  chest's way: COMMON plain oak and dark iron; UNCOMMON painted sea green, copper bands, an emerald on a copper latch; RARE painted
  royal blue, silver bands and corner caps, a sapphire; LEGENDARY gold, gold caps, a ruby, a glint sweeping over it (period 90 ticks);
  MYTHICAL diamond in facets, white silver bands and caps, a pink gem, a brighter, quicker glint (60). A glinting chest's faces are cut in
  1.75-pixel cells so the glint's band shows across a wide face. rotation(yaw, roll, pitch) = Minecraft's Y, Z, X turns.
- CrateLoot.GRADES: iron ingot, gold nugget, redstone, lapis, cannonball UNCOMMON; gold ingot, emerald RARE; CrateLoot.rank(drawn) is
  the best one's, never past SEA_BEST (RARE): legendary and mythical are for treasure. Tier 1 never leaves a rare chest; the mean rank
  rises with tier (tested).
- fleet/ShipCrateItem keeps "fleet_rank" (int) in its tag; m_7626_ getName in its rank's colour; the tooltip opens with
  FruitRanks.Rank.line() (the fruits' stars); initializeClient registers client/fleet/ChestItemRenderer (a BEWLR, as Napoleon's): it
  draws ChestArt in the block's space with its latch to the SOUTH (ChestRenderer draws a level-less chest, as an item's is, facing
  south), so it sits as Minecraft's chest item does in every display context (its model is still parent minecraft:item/chest, the
  builtin entity with template_chest's transforms). Armament's black item buffers never blacken it (NapoleonItemRenderer.blackened, now
  public).
- client/fleet/CrateRenderer draws ChestArt rocking (rock(): bob, roll, pitch), glinting by the crate's age.

**The crate spear** (fleet/CrateSpearItem, fleet/CrateHook, client/fleet/CrateHookRenderer, fleet/SpearArt):
- Use casts (1.45 a tick, gravity 0.045, drag 0.99) or pulls. A chest along its flight is bitten; in water it floats and bites any chest
  within SNAG 1.8; on a block it sticks. Hooked: the next use reels the chest in (wear 1). Up close, using the spear on a chest catches
  it at once (wear 1). Its line parts when the spear leaves both hands, its thrower dies, beyond LINE 36, or after LIFE 1200. 64 uses.
  The hook is never saved (m_142391_ false).
- SpearArt (pure): a 3D harpoon 1.6 long (iron leaf point, two swept barbs, socket, ash shaft, hemp lashing where its line is tied
  1.32 back, iron butt cap), built along its flight; CrateHookRenderer draws it in debug quads and the rope from the lashing to the
  thrower's hand.
- THE SOUND RULE: the splash or the bite (a hook landing on a chest bites, no splash), the reel or the spear's break, the catch (quiet
  when the spear broke on it).

**Tools:** tools/crate_preview.py (`OUT.png [SHIP] --ranks=RANKS.png --icon=ICON.png`, needs a built jar for the ship:
HEXPIECE_JAR=... when build/ has none) draws the game's own ChestArt and SpearArt quads (tools/preview/CrateDump.java) on the sea by
a ship, the five ranks (slot look, afloat, fronts, the glints, 32 and 16 pixels). tools/fleet_view.py's render() takes pre-lit quads (a
None normal) with a colour at each corner. tools/forge_patches.py also scans a class our code extends (BlockItem).

**Proofs:** 5.4.3's new names are in verify/api-allowlist.txt's "# --- 5.4.3" block (srg_prove), srg-shapes and forge-patches
regenerated. FleetTests.crates and FleetTests.chestRanks.

## 2. Defects I named and left

- The rendering was judged in tools/crate_preview.py (renders in the scratchpad only); only the owner can see it in the game: the item's
  look in a slot, a hand and a frame rests on Minecraft's chest item's transforms.
- A placed sea chest is Minecraft's own chest block: it loses its rank's look once placed (asked: section 6, question 4).
- A chest's glint is a colour band over its faces (no bloom: debug quads carry no light of their own).
- next-ai-5.4.2.md section 2 stands.

## 3. NEXT: THE TREASURE MAPS (items 9 and 10) WITH ONE OF EACH FRUIT PER WORLD (item 11)

The owner (verbatim in sea-exploration-brief.md): "You're gonna get a map. It's a chance. This is a really chance-based thing. A custom
map of ours, just like a Minecraft map, but different. This map is gonna tell you exactly like where north, east, south, and west is ...
and it's gonna signal an island with an X mark, exactly where the spot that it is ... It's a buried chest. And these chests have devil
fruits in them. That's how you find the devil fruits. And there's going to be different tiers of maps ... Common, uncommon, rare,
legendary, and mythical ... If it's a mythical, it's a randomly picked mythical devil fruit ... 1 devil fruit per world ... There's
only 1 of each."

A plan to start from (read the code first: FruitRanks, the original's fruit items and how fruits are found today, the archipelago's
islands, server/*Server for world-saved data):
- **One of each fruit per world** first, as world-saved data (a SavedData on the overworld): the fruits that exist, by fruit id, and where
  (a map's chest not yet opened, an item, an eater). A map is only made for a fruit that does not exist yet; every other way a fruit
  enters the world (the original's drops, commands aside, trades, chests of loot) must go through the same ledger, and a fruit eaten
  stays taken while its eater has it. Find every way first (grep the original's jar for where fruit items are given) and close each.
- **The map** (an item): a rank (FruitRanks.Rank) rolled by chance, mythical the rarest; its fruit picked at random among that rank's
  fruits that do not exist yet (none left: the rank below, or no map). Its X on an island (the archipelago's islands: dry land, a spot
  above the sea), its fruit reserved in the ledger as it is made. Its screen: a drawn chart (the mod's style, tools/ui_preview.py to
  judge) with the compass rose (N, E, S, W), the island's coast around the X, and the player's arrow.
- **The buried chest:** placed in the ground under the X when the chunk is there (or at once if loaded), in its rank's ChestArt look
  (legendary gold, mythical diamond: the owner's ask); it holds the fruit. Dug up and opened: the fruit is the world's one.
- **How maps are found ("a chance"):** to be decided from the code; sea chests (CrateLoot) are an obvious place, a rare draw, its rank by
  the ship's tier. Ask the owner only after it works (the standing rule: questions at the end).
- Tests: the ledger never lets a second of any fruit in (every path), maps' ranks by chance, a map's X on dry land.

## 4. THE STANDING RULE (copy into every handoff)

The owner: "Whenever I give you a weapon from now on Ill name one of these categories, write this in every handoff". Every weapon comes
with a category, made with its category's animations:
- **Katana:** as the katanas are now.
- **Saber:** more aggressive than the katanas; idle and draw as they are (Gryphon).
- **Mace** (renamed Kanabo in 5.0.6): right-handed, rests on the back like Yoru, slow draw, idle on the right shoulder, reach,
  ragdolling hits, slow to cock, fast swing.
- **Yoru:** Yoru alone, the strongest blade ever.
- **Gun:** one-handed, badass pose, one bullet a shot, reload one bullet into the barrel, the owner's bullet model. Haki on: pure black,
  faster bullets through up to 10 blocks. Relaxed lowered poses, spun on the hand, a running animation. 4.9.4: a long gun (the Marine
  Longarm) is held in both hands with its own clips (gun/GunRules.Spec per gun).

Napoleon's blade is a KANABO (the owner's spec), coated with Haki like every blade (the owner: "blade gets also coated with haki,
remember that"). From 5.3.3, he is always slow ("because it's a big sword"), and he is never droppable or storable. From 5.3.7 his hits
show no picture: Minecraft's own damage only.

## 5. POINT ONE AND THE SOUND RULE (never drop them, pass them on)

**POINT ONE:**
- Every fruit is made in the style of the Light, Gura and Magma fruits: 3D meshes and clips without the head or unused limbs. (The
  first-person hand moves are suspended: the owner dropped first person.)
- With the Conqueror's Haki and Ryou on, every move of every fruit throws the Conqueror's lightning, out of its end explosion when it
  has one.
- There is ONE Haki lightning in the game, the Conqueror's release's: 3D tubes with needle tips. A bolt between two points is
  ConquerorStorm.between. Never add another lightning look.
- Fruit sounds are Minecraft's own, except explosions and Haki (CC0 from the web), and except the owner's recordings, which win
  wherever they fit.
- The Conqueror's Haki colour is the player's WILL's (CLAUDE.md).

**THE SOUND RULE:**
- One sound a moment, never two or more stacked (Haki sounds go through haki/LightningGate). (5.4.0: a blow on a hull is quiet; 5.4.2:
  her sails come in quietly when her helmsman falls, his fall is the moment's sound; 5.4.3: a sinking ship's chests splash quietly, a
  spear landing on a chest bites without a splash, a broken spear's break is the catch's sound.)
- The owner's recordings replace the old sounds wherever they fit, and the old layers are removed.
- Nothing too quiet: measure loudness.
- **A sound on a release must never sit in a tick 0**: the let-go's packet lands between ticks.

## 6. Questions waiting for the owner (ask once the work is done; work on the defaults meanwhile)

The release notes of 5.4.3 carry them, numbered as here.
1. (5.4.3) May a chest be taken out of the sea by hand? Default: no, the spear only (a hint says so).
2. (5.4.3) Should the sea's chests float longer than 10 minutes? Default: 10.
3. (5.4.3) Sea chests top out at Rare ("nothing too valuable"). Should a sunk flagship's chest sometimes be Legendary? Default: no.
4. (5.4.3) A placed sea chest is Minecraft's own chest (it loses its rank's look). Placed chests in their rank's look (new blocks)?
   Default: not yet.
5. (5.4.2) Your own ship: take her sails in when no one is at her wheel? Default: no, only the sea's ships need a helmsman.
6. (5.3.9) Sea ships: hunt the ships of players on the other side, or only fight back when shot at? Default: hunt.
7. (5.3.8) Should the Marines' flags vary (a division number, a field), or stay the Navy's one emblem? Default: one emblem.
8. (5.3.7) Block Homies: sneak + right-click on a block with Napoleon, the right gesture? Default: yes.
9. (5.3.7) Should a Block Homie's soul come back to the bar when it turns back into its block? Default: no, it is spent.
10. (5.3.7) Zeus: the sword's idle over the ride pose, is that what the owner meant? Default: yes.
11. (5.3.3) Napoleon's reach (about 1.93) is longer than Yoru's (1.55). Keep it, or cap it at Yoru's? Default: keep it.
12. The survey instruments and the folded signals (optional fittings) are hidden. Put them on a shelf instead? Default: hidden.
13. Should the evil path's voice lines wait their turn too (one sound a moment)? Default: not gated.
14. The washstand: Minecraft's fill sounds, or silent? Default: Minecraft's.
15. Should the Conqueror's sound wait out a small zap already playing instead of cutting it? Default: it cuts it.
16. Z with a full bar (7 souls): the grab still kills and no soul is stored. Should Z refuse to start at 7? Default: it still kills.
17. (5.3.2) Napoleon can't be stored, so every screen with slots gives him back. Allow any of those? Default: none.
18. The jar's size (next-ai-5.3.2.md section 3b): the offered savings. Default: nothing changed until the owner says.
19. Ikoku Sovereignty (and Maser Cannon) with another blade in the hand: it refuses now. Draw Napoleon over it instead? Default: refuse.
20. Maser Cannon's 45 seconds of cooldown and 3 souls: right for an ultimate? Default: keep.
21. (5.4.0) Should a bare fist (no Armament Haki) dent a hull? Default: no, only with Haki.
22. (5.4.0) Sword fights on an enemy ship's deck: should they hurt her too? Default: no, only blows that reach into her deck.
23. (5.4.1) Mending is cheap (a plank mends 10). Cost more, or iron nails for the bigger hulls? Default: planks only.
24. (5.4.1) Your own ship sunk is lost for good. Should the shipwright raise her for a price? Default: not yet.

## 7. The rules that matter most

next-ai-5.3.9.md section 7, all of it, plus next-ai-5.4.2.md section 7, plus:
- A class our code extends that Forge patches (BlockItem here) must be in verify/forge-patches.txt: tools/forge_patches.py scans the
  `extends` of our classes now.
- A client renderer's static ResourceLocation breaks the pure tests (the stubs): make it on first use (CrateRenderer, CrateHookRenderer).
- The usage rule (CLAUDE.md): at 99% of the WEEKLY usage, stop at once: this handoff and next-prompt.md, unfinished work parked as a
  patch, commit, push.
