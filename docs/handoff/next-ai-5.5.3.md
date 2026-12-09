# HexPiece: handoff at 5.5.3 (the Conqueror's Haki rework), then THE HULL COLLECTION, CREWS, the questions, then THE OWNER'S PROGRESSION LIST (read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/hexpiece-fleet-ships-y0z7dn` (5.5.3). Fetch it first: it is the newest. Push to the branch
your session names; no pull requests. Answer the owner in English. Check the runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/hexpiece-fleet-ships-y0z7dn&per_page=4"`.

Read with this file:
- docs/handoff/next-ai-5.5.2.md (whole: the keys, the HUD, its rules and questions), next-ai-5.5.1.md, next-ai-5.5.0.md and
  next-ai-5.4.9.md (their rules and questions all stand).
- docs/handoff/owner-requests-hud-conqueror.md (the owner's HUD and Conqueror list, verbatim: all of it DONE by 5.5.2 and 5.5.3).
- docs/handoff/owner-requests-5.4.8.md (whole, with its additions at the end) and **docs/handoff/owner-requests-progression.md (the
  owner's NEXT list)**.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** In chat only; the docs stay plain English. **The owner's standing words, the
Execution Efficiency Protocol, THE RENDERS RULE (send the renders of every new thing), THE WEEKLY USAGE (99%: stop, hand off, push),
THE WAKE-UPS, FIRST PERSON CANCELLED, NO OLD WORLDS, and "they dont have to be customized to each fruit" (one Fruit card, one Style card):
as next-ai-5.5.2.md says, all standing.**

**THE ORDER, FROM HERE:**
1. Check 5.5.3's runs are green (if not, fix that first).
2. The rest of the ships' lag (docs/handoff/lag-deck-eye-wip-5.2.8.patch: see what 5.5.2's ShipDetail left worth having), the hull
   collection (docs/handoff/hull-shells-wip-5.2.3.patch), crews (docs/handoff/crews-wip-5.1.4.patch: check what 5.4.2 gives the sea's
   ships first), the waiting questions (below and next-ai-5.4.9.md section 6).
3. **The owner's next list:** docs/handoff/owner-requests-progression.md (the Progression, Masteries & Quest Overhaul; the one /hp:
   5.4.9 rebuilt /hp, 5.5.2 dropped its haki on|off; fruits only weak when FULLY under water). Its P menu is HakiKeys.MASTERY (kept in
   Controls for it). It changes Haki's unlocks (progression quests at levels 25 to 350): mind the HUD's Haki strip (5.5.2) and the
   Conqueror's gust's "weaker" (5.5.3: ConquerorGust.strength).
4. Finally the full review, as next-ai-5.4.4.md says.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.5.1 | more ships at sea, passenger ships, beasts biting ships | green |
| 5.5.2 | the HUD and keys, the HUD bugs, Haki on at the start, ship detail by distance | check (pushed just before 5.5.3) |
| 5.5.3 | the Conqueror's Haki rework | this push: check |

## 1. What 5.5.3 made (release notes 5.5.3)

**G tap: the gust** (the owner: "G tap- from now on theres no lightning nothing it's a strong gust of wind (3d wind) that blows in a cone
infront of the player, mobs/npcs/players with weaker conqueror than the player are stunned for 2 seconds and pushed back"):
- server/ConquerorGust (new; server/ConquerorStare deleted): begun from ConquerorRelease.visual on the original's CONQUEROR_TAP_CONE
  (the original's tap is never let out); GustRules.AT 8 ticks on (the stare's lean clip, conqueror_tap_stare, kept): S2CUoFx
  ConquerorAura.GUST (85, the stare's old number) to everyone near, two sounds (GustRules.SOUND, SOUND_BODY: Minecraft's phantom swoop
  and dragon flap, low; sounds.json; PieceSounds registers them), and every body in the cone (GustRules.inside: its feet, middle or head
  within reach and the cone, its width allowed; clear sight from the wind's start) whose strength (ConquerorGust.strength: 0 for no
  awakened Conqueror's Haki, else 1 + mastery; Shanks an Emperor's) is under the releaser's: pushed (setDeltaMovement + hurtMarked,
  GustRules.push by mastery, LIFT), its falls spared (ConquerorClash.spare), felled for GustRules.STUN 40 ticks STUN_AFTER 8 ticks
  later (ConquerorRelease.hold). Sea beasts awed. No damage, no lightning.
- haki/GustRules (pure): AT, HALF 30, RANGE_LEAST 10 to RANGE_MOST 22 by mastery, PUSH 1.2 to 2.0, STUN 40, COOLDOWN 160, LIFE 24.
- haki/GustArt (pure, FireMesh quads): the shock fronts (a faint dish and SLASHES crescents each), RIBBONS 18 soft twisted ribbons, STREAKS
  10, the dust (a sand palette, DUST) and debris; releaseDust (below). Static scratch arrays: no garbage a frame.
- client/haki/GustFx: draws gusts and release dust (AFTER_PARTICLES, RenderType.m_269166_, FireMesh.quality by PieceFx.density);
  ConquerorSparksClient routes GUST and DUST to it.

**G hold: no damage, better hits, shorter cooldowns, more dust, less lag, better lightning:**
- server/ConquerorRelease: hurt() returns false (the original's applyConqueror damage, whoever releases: the evil halving and the
  Itsumade's kills gone, halve() and ITSU_* deleted); no more ShipStrikes.ring (ships untouched); target() takes every mob and player
  (felled) for every release; taken() measures to the body's box (reach()); the struck bodies felled whatever the alignment;
  cooldown(): HELD_LEAST 80 + HELD_MORE 400 by charge (was 200 + 1000), a tap ConquerorGust.COOLDOWN; dust(): S2CUoFx ConquerorAura.DUST
  (87) from the ground under the releaser.
- server/ConquerorClash: the loser's blow gone; SPARED (spare(body, ticks), SPARE_AFTER 100) and fell(LivingFallEvent): a landing after
  a Conqueror's throw (or the gust's push) never hurts.
- haki/ConquerorStun: hurts(), evilDamage(), fellsAll() and SPARED deleted (no release hurts; every release fells all).
- haki/ConquerorStorm: RAGING 22 to 48 degrees a turn (was 40 to 70), kink 0.38, branch 0.7; WAVE_SHARE 1, 0.4, 0.3 (was 1, 0.55, 0.45);
  count 7 to 18 (was 25); THIN 0.2 (was 0.35).
- Range by mastery: the original's radius (ConquerorLightningPath.radius: 5 + (10 + 40 x mastery/1000 - 5) x charge) and the storm's
  reach (60 to 120) already grew with mastery; the gust follows the same rule.
- Tests: LightningTests (the gust's numbers and cone, the cooldowns, the sources hurting no one, the storm's counts), BeastTests.
- Renders (judged, SENT): docs/images/conqueror-gust-5.5.3.png (tools/preview/FxPreview shots "gust:age:range:strength" and
  "rdust:age:radius:power"; in FxPreview's "e:" shots a positive pitch looks down).

## 2. Defects I named and left

- Only the owner can see and feel the gust, its push and stun, the release's dust and the new lightning in game.
- The gust's sound is Minecraft's (Freesound was not reachable from the session: a CC0 wind recording could replace it).
- The Itsumade's own fruit moves (its X, C, V, B: Gorosei Stare, Enormous Presence, the Yokai Blast, Thy Death) keep their damage: the
  owner's "NO DAMAGE that includes the itsumade" was read as the Itsumade's G (its release). Question 48.
- The release no longer hits ships (5.4.0 had asked for it; 5.5.3's "no damage ... this applies for all of it" overrode it). Question 49.
- Every release now fells passive mobs and townsfolk too (they are thrown through walls as anyone in its radius is).
- next-ai-5.5.2.md section 2 and before stand.

## 3. NEXT: the hull collection, crews and the questions, then the owner's Progression list (section THE ORDER).

## 4, 5, 6, 7

THE STANDING RULE, POINT ONE AND THE SOUND RULE, the waiting questions and the rules: next-ai-5.4.9.md sections 4 to 7 and
next-ai-5.5.0.md's additions, all of them (copy them into the next handoff), plus questions:
44. (5.5.1) A ship every 4 to 5 minutes at sea with no stars: more, fewer? Default: as is.
45. (5.5.1) Pirates leave passenger ships alone. Should pirate ships raid passenger ships? Default: no.
46. (5.5.2) P stays the Captain's Log key (your progression list overhauls "the P menu"). Keep it? Default: yes.
47. (5.5.2) WiFi Haki is the Swordsman's N (its K key is gone). Another key? Default: N.
48. (5.5.3) "NO DAMAGE that includes the itsumade": the Itsumade's G no longer kills. Should its fruit moves (X, C, V, B) lose their
    damage too? Default: they keep it.
49. (5.5.3) The Conqueror's release no longer damages ships (you asked for it in 5.4.0; "no damage ... all of it" now). Bring the ship
    damage back? Default: no.
