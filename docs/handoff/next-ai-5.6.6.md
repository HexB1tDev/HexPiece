# HexPiece: handoff at 5.6.6 (the one /hp; the sea only fully under water) (read it whole, then CLAUDE.md's rules again)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf` (5.6.5 and 5.6.6).

**THE OWNER MAY BE EDITING WITH ANOTHER CLAUDE ACCOUNT (2026-12-10).** FIRST take the newest branch by its last commit
(`git fetch --all; git branch -a --sort=-committerdate`) and its newest handoff. Their work comes first: never redo or overwrite it.

Push to the branch your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?per_page=6"`.

Read with this file: docs/handoff/next-ai-5.6.5.md (the new Phoenix on the owner's 19 clips) and the handoffs it names.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** **Every standing rule of next-ai-5.5.3.md stands.**

THE OWNER ON SPEED (2026-12-10): push a version as soon as its full local build passes; CI is the gate.

**THE ORDER, FROM HERE:**
1. Check that 5.6.6's runs are green. If not, fix that first.
2. **THE FULL REVIEW** (the owner): "review the mod step by step, check that it's as optimized as can be ... compatible with
   multiplayer, with servers ... reduce lag as much as possible ... smooth out the mod as much as possible. Remove redundant stuff that
   is not needed anymore. And then, I'm happy." No handoff holds a detailed plan for it (next-ai-5.4.4.md only names it): section 3.
   - NO OLD WORLDS: migration code may go.
3. The roars: when the owner's files come, put them in sounds.json's piece.kraken.roar and piece.dragon.roar.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.6.5 | The new Phoenix on the owner's 19 clips | pushed: check |
| 5.6.6 | The one /hp; the sea only fully under water | pushed: check |

## 1. What 5.6.6 made (release notes 5.6.6)

### 1a. The one /hp (progression phase 7: server/PieceCommands)

**The original's commands are gone.** HakiCommands.register is trampolined to PieceCommands.original, which registers nothing. That
removes the original's /hexpiece and its /hp.

**HexPiece's /hp** (PieceCommands.hp):
- **Every player:** `board`.
- **Operators, everything else:**
  - level, xp, respec
  - haki (the original's mastery node) plus `haki unlock [power]` (Quests.grant: a chain's stages marked done, unpaid)
  - op (the original's node)
  - style, alignment
  - fruit: the original's node without on|off|give, plus `give` (fruitGive), `list`, `free`
  - will (ask, set, reset)
  - bounty (pirates) and honor (Marines): renown checks the side
  - max, wanted, reset
  - event, kraken, dragon
  - shanks (the only way he comes, and the Conqueror's trial "Beat Shanks" needs him)
  - kibble (the Love Kibble is an operator's item and has no other source)
  - ship forget
- `/hp` alone shows the list (HELP).

**fruitGive keeps to ONE OF EACH DEVIL FRUIT PER WORLD.** It refuses a player who already holds a fruit (TreasureServer.held). It
claims the ledger first (FruitLedger.claim: only a FREE fruit), and otherwise says where the fruit is (`where`). Then it gives through
the original's own giveFruit, or setHasFruit for NIKA (both widened by PiecePatch WIDENED). The original's own give had ignored the
ledger.

**Dropped:**
- every /hexpiece test spawn (spawn, seaship, family, patrol, island event, poster);
- the original's status, mode, legend, joyboy, board on|off, vfx, haki on|off.

**Dead code removed with them:** SeaBeastServer.summon and DEEP_SUMMONED, FamilyServer's testing section (hurry, grow, reset, near,
NEAR), SeaShipsServer.ahead, Child.older.

**Not added:** a direct attribute setter. Operators give levels (`/hp level`), and the points are spent on the Masteries page
(question 60).

### 1b. The sea only fully under water (phase 8: com.hexhaki.piece.FruitSea)

`FruitSea.under(entity)` is `isEyeInFluid(WATER)`, the same check the original already makes in FruitServer.tick, so it is proven.

**Changed to use it:**
- PikaMoves.inWater: the original's FruitServer.inSea is redirected there (PiecePatch VIRTUAL_REDIRECTS). This covers the original's
  sinking, slowness and weakness and its moves cut off, plus every HexPiece check through FruitServer.inSea: Phoenix, Itsumade and
  Dragon forms, Soru, Napoleon, Ikoku, the Block Homie.
- The Ito Sky Road's start and end (server/ItoMoves.sky and its tick).
- client/FruitKeyN's Sky Road start and the Phoenix taking wing.
- client/gear/NikaJumpClient.may (Gear Five's air jumps).

**Left as they are:** water checks that are landings (a press, a fall, a glide ending in water as on ground), mechanics (sea beasts,
NPCs, events and bosses that want dry ground), and the homie's water lines (warnings while wading still fit).

The Nika fruit has no sea weakness: the original's FruitServer.tick only takes FruitData.owns (the Fruit enum). It is untouched.

## 2. Defects I named and left

- Only the owner can test any of it in game.
- The original's /hp took an optional [player] on its own nodes (haki mastery, op, fruit mastery, respec, remove); HexPiece's own act
  on the operator.

## 3. NEXT: THE FULL REVIEW (THE ORDER above), started

**Pushed before its local build finished** (the owner: "push it rn a final version"). Before the push, every main source compiled
strictly (-Werror) against a freshly patched base, and the tests compiled. The full `python3 build.py` (PieceVerify, JvmVerify, the 31
suites) was still running. **CI is the gate: check 5.6.6's Build and Release first, and fix anything red.**

**What the review found so far (nothing changed yet):**
1. **Per-player tables.** The server's static per-player and per-entity tables are mostly well kept: the entity-keyed ones are swept
   by time. Four per-player cooldown tables never let a player go, and should be removed on logout:
   - BossServer.LOOKED
   - HakiGates.TOLD
   - IslandEventServer.LAST
   - StyleServer.HELPED

   Many tables are not cleared when the integrated server stops (a singleplayer world switch); most guard `now < last`. The scan
   script is in the session's scratchpad: rewrite it (statics in non-client classes, their remove/clear calls, logout and stopping
   handlers).
2. **Old-world code that can go (NO OLD WORLDS):**
   - **ProfileServer.migrate**, the 4.5.1 merit-to-honor conversion. Its RANKS_V2 flag is set at a new player's first login, so it
     never runs. Remove it, PieceRules.honorFromMerit and StyleTests' merit check with it.
   - **ProfileServer.loggedIn's 3.5.7 Fishman Karate reset.**
   - **FleetShip.migrate**, the 5.1.5 legacy bunks. Check before cutting.
   - **Dockyard's Legacy rooms**, the 5.2.4 ship saved before her grid. Check before cutting: FleetShip.regrid also uses
     Dockyard.legacy, so see whether trade-ups or hull refits need it.
   - **ShipBoard's ships doubled before 5.4.9.**
   - **BountyPosters' pirates from before 4.5.2.**
   - **Keep** RyouServer.ensure: it is also the unlock path.
3. **Still to do:**
   - server tick and network cost (per-tick work over every entity, packets to everyone instead of those near);
   - client frame cost (per-frame allocations in renderers and the HUD);
   - dead code and unused assets (never the owner's kept assets, like the Black Soul).

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE, THE SOUND RULE, the waiting questions and the rules are in next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them. Copy them into the next handoff. Then questions 44 to 59 (next-ai-5.5.3.md, 5.5.4, 5.5.5,
5.6.4 section 4 and 5.6.5), and:

60. (5.6.6) `/hp` sets the level and gives XP, and gives every point back; the points are spent on the Masteries page (P).
    - A direct `/hp attribute <name> <points>`?
    - Default: no (simple commands, as the owner asked).
61. (5.6.6) The test spawns (pirates, Marines, townsfolk, shipwrights, cooks, sea beasts, sea ships, patrols, island events, the
    family tests, the poster) are gone with /hexpiece, as the owner asked.
    - Any wanted back under /hp?
    - Default: none.

THE STANDING RULE (copied, as every handoff must). Every weapon comes with a category, made with its category's animations:
- Katana: as the katanas are now.
- Saber: more aggressive; Gryphon.
- Mace, renamed Kanabo: right-handed, rests on the back like Yoru, slow draw, idle on the right shoulder, reach, ragdolling hits, slow
  to cock, fast swing.
- Yoru: Yoru alone, the strongest blade ever.
- Gun: one-handed, badass pose, one bullet a shot, reload into the barrel. Haki gives black faster bullets through up to 10 blocks.
  Relaxed lowered poses, spun on the hand, a running animation. The Marine Longarm is two-handed with its own clips.

Napoleon's blade is a Kanabo, coated with Haki like every blade, and always slow. Napoleon is never dropped and never stored.

ONE OF EACH DEVIL FRUIT PER WORLD: treasure/FruitLedger and server/TreasureServer (and now /hp fruit give). Never add a way to get a fruit
around it.
