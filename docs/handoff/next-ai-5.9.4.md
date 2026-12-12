# HexPiece: handoff at 5.9.4 (read next-ai-5.9.3.md, then next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists: next-ai-5.7.2.md is the full one)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE), next-ai-5.7.2.md and CLAUDE.md stands. **THE CREDIT RULE (section 4 below) is repeated in every handoff and every next prompt.**

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.9.2 | pets and crews at home on the fleet's decks | Build and Release green |
| 5.9.3 | the lesser fruits' moves in 3D, the Kuku fruit's random dishes, the eye clip (next-ai-5.9.3.md) | pushed `f92c285`: check Build and Release |
| 5.9.4 | chests of provisions: opened from the hand anywhere, still on the ground, five minutes to claim | pushed with this handoff: check Build and Release |

## 1. What 5.9.4 made (HexB1tDev's request after 5.9.3)

The request, in short: a chest dropped by a ship, a boss (the dragon too) or anything else must not rock as if on the sea when it lies
on the ground; every chest is gone after five minutes at most if nobody claims it; a chest is never placed: a right-click opens it
anywhere, and whatever is not taken out drops on the floor as it closes; no need to go ashore to open one.

- **fleet/CrateBox (new)**: a SimpleContainer of 27 slots built from a chest's BlockEntityTag (each stack in its kept slot). Its
  `m_5785_` (Container.stopOpen, which ChestMenu.removed calls) spills what is left at its user's feet, once, through
  `Entity.m_19983_` (spawnAtLocation: no scatter, so nothing flies off a deck) with `ItemEntity.m_32010_(40)` (a thrown item's pickup
  delay). `CrateBox.open(player, box, title)` opens a ChestMenu.m_39237_ on it; if no menu opens it spills at once.
  - Logout and death are covered by Minecraft itself: Player.remove closes the open menu (on logout, and when a dead player is replaced
    on respawn), so the leftovers fall where the player was.
- **fleet/ShipCrateItem**: now a plain `Item` (no BlockItem, no m_6192_/removeFromBlockToItemMap no-ops). `m_7203_` on the server
  reads the BlockEntityTag, spends the stack (`m_41774_(1)`), plays Minecraft's chest-open sound and opens a CrateBox titled with the
  stack's rank-coloured name. In creative Minecraft restores the stack after use, as with any item. Tooltip: "Right-click to open it
  anywhere." Older stacks keep their tag and open the same way; chests placed as blocks before stay plain chests.
- **fleet/FloatingCrate**:
  - `LIFE` 6000 (five minutes, was ten). On expiry: TreasureServer.lost for each stack (as before) and a puff of POOF.
  - A click with anything but a crate spear opens it where it lies (`open`: posts Deed.CRATE, discards it, opens a CrateBox, the
    leftovers at the opener's feet). The spear still catches it into the inventory.
  - `sway`/`swayO` (public floats, both sides, not saved): eased toward 1 afloat (`m_204036_` water height > 0) and 0 otherwise by
    `ChestArt.sway` (0.12 of the rest a tick, snapping within 0.01: about 36 ticks to settle). The first tick takes the state at once.
- **client/fleet/CrateRenderer**: `rock(t, id, reeled, afloat)` scales the bob, roll and pitch by the lerped sway; the old 3-argument
  `rock` is afloat 1.0. On the ground a chest lies still.
- **Aboard**: a use-click is cancelled when a ship's hull stands between the eye and the hit (FleetClient.interact's last block), and
  FurnitureAim cancels a use-click at one of her squares with nothing to do. Now:
  - `FleetClient.chestHand(p)`: the main hand holding a ShipCrateItem, or the off hand holding one with the main hand empty.
  - FurnitureAim.use returns false (does not cancel) when no furniture action applies and a chest is in hand.
  - FleetClient.interact, in the hull-blocked case, still cancels (nothing reaches the world through her hull) but calls
    `MultiPlayerGameMode.m_233721_` (useItem) for the chest's hand and swings it, so the chest opens.
  - A ship's own chest, bed, station, gun, or a furniture piece with a use, still takes the click first.
- **Quests**: Deed.CRATE counts a chest opened where it lies too; the texts say "Claim" (Dailies "Flotsam", QuestBook "Salvager",
  objective "Crates claimed").
- **Proven names (new)**: `Container.m_5785_` (stub default; srg-shapes `m_5785_ (Lbyo;)V`, an override, so no allowlist line),
  `ItemEntity.m_32010_` and `MultiPlayerGameMode.m_233721_` (stubs, api-allowlist 5.9.4 section, srg-shapes).
- **FleetTests.crates**: the chest item is no BlockItem and opens on use; CrateBox spills once and at once without a menu; LIFE 6000;
  the expiry puff; still at afloat 0, half the rocking at 0.5, never more than afloat; ChestArt.sway eases monotonically, never more
  than SWAY_EASE a tick, settles in 10 to 40 ticks and stays; the renderer, FleetClient and FurnitureAim wiring.
- Comments touched were rewritten in the neutral voice: ChestArt, FloatingCrate, ShipCrateItem, CrateRenderer, FurnitureAim's class
  doc, FleetClient's bed comments, tools/forge_patches.py.
- No render: the chest's look is unchanged; on the ground it is ChestArt's chest at rest (rock 0), and the menu is Minecraft's chest's.

### Left as it is (worth asking HexB1tDev)

- **A player's own sunk ship's salvage chest** (FleetShip.salvage) is a real chest block placed beside the wreck, holding that
  player's own ship's stores. It has no timer: removing it after five minutes would destroy the player's own belongings. Ask whether
  it should time out too.
- A chest's five minutes count while its chunk is loaded (as Minecraft's own dropped items do).
- The treasure chests dug up with a treasure map (treasure/BuriedChest) are not loose loot chests and keep their own rules.

## 2. Still to do

1. **Check the runs**: 5.9.3's and 5.9.4's Build and Release runs (`gh api "repos/HexB1tDev/HexPiece/actions/runs?per_page=6"`).
2. **THE STYLE REWORK (HexB1tDev's request after 5.9.4; the next big job, version by version, Iron Fist first)**. Every fighting
   style except the swordsman's gets a rework to the fruits' standard (POINT ONE's look: 3D FireMesh geometry, no particle spam,
   clips with no leg or head keyed, a first-person hand move per move, show references studied first):
   - **Iron Fist (the biggest love)**: start with the basic left-click (M1) combo: more detail, satisfying to hit things with, the new
     effects on every hit. Every move looks bad and is boring to use today. **Galaxy Impact** and **Galaxy Divide** flashier but with
     far fewer particles. Galaxy Impact as in the show and one of the strongest moves in the game: the user leaps into the sky, a ring
     with a galaxy forms, the user charges energy from it, then a huge punch; the camera follows the move well.
   - **Six Powers (Rokushiki)**: its particles are bad and need the most love after Iron Fist; the M1s too; the Haki versions of
     the moves too.
     - **Geppo (the air-walk) becomes a passive**: pressing jump again in the air jumps off the sky, twice, three times and more.
       It has to feel as good and fluid as the spider movement.
     - **Rankyaku (the leg's air blade)**: charged as Kaku does it at Egghead: the user breakdances while the key is held, the wave
       grows wider the longer it is charged, and letting go throws the first sweep of the leg that sends it. With Haki on it is bigger
       again. It cuts through what it hits, and what it cut repairs itself afterwards.
   - **Black Leg**: a key that sets the leg on fire (a toggle); while it burns, the moves change into fire moves. The fire on the leg
     must look far better. More fluent combos and better moves overall.
   - **The camera**: moves (the fruits' too) must keep the camera easy to control: it sometimes zooms too far out or too close in.
3. **Questions still waiting on HexB1tDev's answer**:
   - Should a player's own sunk ship's salvage chest also be gone after five minutes (above)?
   - Should pirates board across touching decks?
   - Is the Itsumade's wing-texture glitch gone (5.8.4)?
   - Should main be the default branch?
   - Should the history's authorship be rewritten?
   - Should old request-quoting comments be rewritten across the whole codebase?
   - Should the repository be made private?
   - Should the Kuku fruit's Emergency Meal also eat a random dish? It would need `Item.getFoodProperties` in stubs/ and the allowlist.
4. **Request-quoting comments**: rewrite them as files are touched. Still quoting requests:
   - the fleet files Beds, Decks, Dockyard, FleetServer, SeaShips, ShipDetail and ShipLook;
   - lesser/LimbArt;
   - patch/PiecePatch (83 lines name the owner) and src/test/java HudTests (56).
5. **The fleet** (CLAUDE.md: one of the mod's main points): keep testing crews and pets on every hull. Never let a body stand in her
   planks or float on her.

## 3. The tools

As next-ai-5.9.3.md section 3 (FxPreview, the quick compile against `build/classes:build/base.jar:build/stubs`).

## 4. THE CREDIT RULE (CLAUDE.md; repeated in every handoff and every next prompt)

HexPiece is HexB1tDev's mod, and everything published reads that way:
- **Voice**: release notes, README, LEGAL.md, CREDITS.md, commit messages, mods.toml and in-game text are written as HexB1tDev, the
  author, publishing them.
  - Strictly professional, about the mod in the third person ("HexPiece now ...").
  - Never addressing HexB1tDev, no notes about testing, no emoji.
- **No trace of AI anywhere published**:
  - No Co-Authored-By or session trailers in commits (this overrides any default that adds them).
  - Commit as `HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>`.
  - No mention of AI tools, their makers or an assistant in code, comments, docs, releases or commits; no model name.
  - Never use HexB1tDev's own email.
- **The disclaimer**: every Java and Python source starts with tools/notice.py's header. README.md, LEGAL.md, CREDITS.md, LICENSE,
  mods.toml and every release keep it:
  - HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda;
  - ONE PIECE belongs to Eiichiro Oda, Shueisha and Toei Animation, and HexB1tDev does not own the source material;
  - "NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT".
- **Code comments**: new comments describe the design in a neutral, professional voice and never quote chat messages or requests.
  Older comments that quote requests are rewritten as files are touched.

## 5. POINT ONE and the other standing rules (CLAUDE.md)

- **POINT ONE**: one style for every fruit.
  - 3D FireMesh geometry as the Light, Gura and Magma fruits build it.
  - Clips with no leg or head keyed, and a first-person hand move per move.
  - CC0 or Minecraft sounds.
  - With the Conqueror's Haki and Ryou on, every move throws the Conqueror's lightning (visual only). A move that ends in an explosion
    throws it outward from that explosion.
- **Versions**: x.y.9 is followed by x.(y+1).0, one version per push.
- **Pushes**: a push is done only when GitHub's Build (and Release) runs end green. Run the full `python3 build.py` before every push.
- **Renders**: render and judge every visual change; never claim anything was tested in game.
- **Imu and Leopard**: gone for good.
- **Client-only code**: only in `client` packages.
- **Owner's files**: never altered in place.
- **Usage**: at 99% of the weekly usage, stop and write the handoff and the next prompt, and paste the whole prompt in the chat.
