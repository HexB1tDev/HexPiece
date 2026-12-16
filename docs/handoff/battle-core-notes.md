# THE WILL OF BATTLE, Stages 1 to 4: notes for integration

Built on 6.2.4 and shipped as 6.2.5. The spec is docs/handoff/will-of-battle-spec.md; the Stage 1
audit (the pipelines as they were, the duplicated multipliers, every hard-control site, what changed) is
docs/handoff/will-of-battle-audit.md.

Standing rule, repeated as every handoff does: HexPiece is HexB1tDev's mod; everything published is written as HexB1tDev publishing it,
in the third person, strictly professional, no emoji, no trace of AI tools anywhere (code, comments, docs, commits: commit as HexB1tDev
with no trailers), every One Piece and Mojang disclaimer kept.

## What was built

**Stage 2, hybrid combat** (the half-done patch docs/handoff/battle-stage2-wip.patch applied with `git apply -3`, PROTOCOL 60, C2SSecondary
id 72, then reviewed and finished):
- `style/PresetKeys` (pure): the per-key ownership (press to release), the modifier, what the server must be told.
- `client/SecondaryPreset`: drives it every tick (START, HIGHEST); every key let go on a screen, a lost window focus (`m_91302_`), a
  death or a disconnect; the style's keys drained from the original's fruit slots; M1 and M2 asked per button (`fruitLive`, used by
  `PieceHooks.fruitKeysActive`); the server told one tick past a style key's release so the release lands first. Fixes over the WIP:
  it did not compile (BlackLeg's `secondary` field, imports), the original's M1/M2 would have fired with the style's whenever the fruit
  held any other key, the server lost the style's reach before the held key's release arrived (Swordsman charge stuck), R's combat-off
  overtook the release by a tick, no focus handling, no notice headers.
- `client/CombatMode`: R's change away from the style waits until the style's held keys are let go (and one tick more).
- `server/CombatActions` + `style/ActionGate` (pure): the shared combat-action state; PiecePatch VIRTUAL_REDIRECTS routes
  `FruitServer.action`'s `FruitKit.action` through `CombatActions.fruitAction` (verified: the patcher finds exactly the one call).
- `server/SwordServer.input`: a release that can no longer be thrown gives the charge up.
- Gomu (Nika) decision: keeps R alone, documented in SecondaryPreset's class comment and the audit.
- Lang: `key.hexpiece.secondary` "Secondary preset (hold)".

**Stage 3, PvP damage**: `pvp/PvpRules` (pure), `server/PvpDamage`, `ProgressServer.hurt` branch, `StyleCombat.style` and the style
marks in StyleServer, SwordServer, GunShots, IronFist.hit, StyleCombat.land; `FleetShot.gunner()`; `PieceConfig` [pvp].

**Stage 4, crowd control**: `pvp/CrowdRules` (pure), `server/CrowdControl`, `pvp/GuardRules` (pure) for Iron Body against players;
doors in HakiFalls (with `clamp` for the original's forced-stun tag), ConquerorRelease.hold, HieFreeze.freeze, MochiMoves.stick and the
lasso, Knockdowns.knocked, GiantHold.grabbed, PhoenixMoves (Hawk Rush), ItoMoves (Parasite, the awakening's lift), NikaPistol;
`PieceConfig` [crowdControl].

## Public entry points for Stages 5 and 6 (the clashes)

- `PvpDamage.attacker(DamageSource, LivingEntity)`: the player a hit is attributed to (summons, cannonballs, lingering burns included).
- `PvpDamage.haki(ServerPlayer)`: the ONE Haki multiplier a player's hits carry in PvP now (1.0 to 1.5); a clash strength that weighs Haki
  must use this once and must not add it again to damage that already carries it.
- Residual clash damage needs nothing special: dealt with `StyleCombat.style(player)` (style/sword) or `StyleCombat.of(player)` (fruit)
  through `hurt`, it passes the PvP layer once like any hit. `PvpDamage.style(source, masteryFactor)` marks a source whose damage already
  holds a style's mastery factor.
- `CrowdControl.hard(LivingEntity body, Entity by, int ticks)`: the length a hard control gets (0: immune); `CrowdControl.allow(body, by,
  ticks)` for a fixed-length one; `CrowdControl.immune(body)`. Pass the winner as `by`. `ConquerorRelease.hold(level, loser, stun)` (which
  ConquerorClash calls) and `HakiFalls.knockDown` already go through the ladder (maker unknown: counted as PvP for a player target);
  `HakiFalls.knockDown(level, body, ticks, lastStand, by, counted)` takes the maker and a flag for a length already laddered.
- `CombatActions.fruitMay(player, now)` / `styleMay(player)`: whether the other preset may start (for a clash that starts a move).
- Recovery protection after a Conqueror's clash (spec section 19) is Stage 6's; the ladder already caps any single PvP hard control at
  5 s and gives immunity after the fourth.

## Rendered and judged

Nothing new is drawn: the HUD change is the existing panel switching cards (AbilityHud reads the reached preset); no model, effect,
animation or screen was added, so there was nothing to render. The spec's optional "subtle indication" of the temporary preset was not
added (it would need a panel change and its render).

## Tests run (javac into scratch, base jar re-patched with this PiecePatch)

- New `BattleTests`: 157 checks pass (presets both ways, ownership through Alt/R/multi-key/release-all, wiring, the gate, the curves,
  Haki 20/24/27/30 never stacked, the exact undo of the original's Armament, progression and defense caps, matchups, linearity for
  multi-hits, the armour floor, the ladder 60/39/21/6/immune, recovery, same-step merge, grabs, the 5-s cap, guard facing and perfect
  window, every door asking the ladder after BossGuard).
- Pass: StyleTests 7126, ClashTests 2552, SwordTests 200750, ProgressTests 6930, HudTests 6279653, RyouTests 9152127, HieTests,
  ItoTests, PhoenixTests, ArmorTests, BeastTests, ChartTests, CookingTests, CrewTests, DeckTests, EventTests, FamilyTests, FinisherTests,
  FleetTests, GunTests, GuraTests, HomieTalkTests, LightningTests, MenuTests, NpcTests, QuestTests, SoruTests, TalkTests, TreasureTests,
  VersionTests, WillTests, WorldTests.
- BossTests fails at `guardCallSites` ("the holds that ask the guard": 14 files, at least 15 expected). It fails the same way on the
  untouched base commit 04f918c2 (likely since the yokai fruits' removal), so it is not from this work; the lead should lower the bound or
  restore the missing guarded file. DragonTests and WildTests need build.py's `build/` output and were not run.
- Nothing was tested in game.

## Risks for the lead at integration

- Protocol: this takes PROTOCOL "60" and message id 72 (C2SSecondary). If the clashes work also adds a packet or bumps the protocol,
  renumber one of them and keep PieceNetwork's history note.
- PiecePatch: one new VIRTUAL_REDIRECTS row (FruitServer.action). The base jar must be re-patched (build.py does).
- Stubs: `Minecraft.m_91302_`, `LivingDamageEvent.setAmount`, `DamageTypeTags.f_268415_` (IS_EXPLOSION); allowlist and srg-shapes lines
  added for the two new members (setAmount and IS_FIRE are the original's own references).
- Comments in the WIP code are tagged "6.2.5"; adjust if the release takes another number. `build.py` VERSION was not changed and no
  release notes were written.
- PvE is unchanged by design, including the quirk that a fruit eater's style blows scale by Fruit points (audit, finding 5).
- Iron Body is now directional and has a perfect window against players only (PvE as before).

## What remains (Stages 7 and 8, and spec items outside 1 to 4)

- Normalize the 21 move-level Haki variants (audit finding 1) against the one Haki tier; budget every move (section 11), including
  per-tick beams, burns and areas.
- Observation (section 21): cap the PvP dodge chance and give each dodge a cost from the existing energy.
- Noro's 30-second slow in PvP (a slow, not hard control by the owner's rule; its length is a balance question).
- The balance report (section 30) and the manual multiplayer checklist (section 31), latency review (section 27).
