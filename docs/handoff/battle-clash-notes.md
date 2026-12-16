# THE WILL OF BATTLE, stages 5 and 6: clashes and the Battle of Wills (notes for the integration)

Spec: docs/handoff/will-of-battle-spec.md, Part III (sections 12 to 17) and Part IV (sections 18 and 19). Built on 2351b3f4 (6.2.4), in
parallel with stages 1 to 4 (the secondary preset, the PvP damage layer, the crowd-control ladder), whose files were left alone: no
change to client/SecondaryPreset, StyleInput, CombatMode, StyleServer, SwordServer, the damage handlers or the CC sites. VERSION and the
release notes are untouched.

## 1. What was built

### Stage 5: one clash system for every attack (Part III)
- **Attack metadata** (`clash/Attack`): category (melee, projectile, beam; area and utility never clash), weight (M1, quick, signature,
  heavy, ultimate, read off the damage budgets when a kit names none), what strikes (fist, kick, blade), whose power it is (a `Look`:
  plain, steel, air, magma, ice, quake, light, fire, string, mochi), active window, reach, collision radius, 3D direction, charge,
  mastery, offensive attribute points, the one Haki level in it, Ryou colour, damage before Haki, residual share, interruptible,
  penetrates, struggles. Blows from styles, swords, sea fighters and the clash board are turned into one (`server/Clashes.attackOf`);
  fruit blows on the board may name their weight, charge and look (`ClashBoard.Meta`, new `swing` overloads; the old ones still work).
- **Clash strength** (`clash/ClashStrength`): role heft x a small bounded damage factor x (1 + diminishing mastery, at most 0.9) x
  (1 + diminishing attribute points, at most 0.25) x (1 + the Haki bonus once: Armament 0.15, Ryou 0.25, legitimate Conqueror's
  infusion 0.35) x (1 + charge, at most 0.35) x (1 + interception timing, at most 0.1). Damage is taken before Haki, so Haki is never
  counted twice. Deterministic. A veteran's plain punch meets a beginner's heavy charged move evenly (with Armament it edges it); an
  equally progressed fighter's well-timed full charge overwhelms a plain M1; a quick ability dominates one.
- **Outcomes** (`clash/ClashOutcome`): ratio under 1.15 equal (both cancelled, no damage, both recoil 0.35 and recover 6 ticks), to 1.75
  dominant (stronger recoils 0.15 and recovers in 4, weaker 0.6 and 10, residual 10 to 25% of the winning attack's damage), beyond it
  overwhelming (winner stays in control, loser launched 1.2 blocks a tick for 7 ticks, down 24 ticks, residual 30 to 45%, then protected
  from its winner a moment). Residual damage is never lethal (1 health kept). Projectiles: comparable ones dissipate together; a much
  stronger one goes on only if it may penetrate, with `1 - 1/ratio` of itself (0.3 to 0.8), and the pair never meets again. Beams that may
  struggle hold 10 to 30 ticks when close in strength, the stronger pressing the point toward the weaker, then resolve.
- **3D collision** (`clash/ClashSweep`): melee strikes are capsules from the chest along the full look (pitch kept) to the reach, both
  sides must face each other in 3D; projectiles are spheres (or upright columns for flying slashes) swept through the whole tick, so fast
  ones cannot pass through each other between ticks; beams are capsules. Every contact is the real touching point. Walls between a
  fighter (or a projectile's start) and the contact point stop the clash (`Level.clip`).
- **Resolved once** (`clash/ClashLedger`): an attack that lands is spent and never clashes afterwards (a clash never cancels damage
  already dealt); both attacks in a clash are spent (a third fighter finds nothing to meet); each pair meets once. Bounded.
- **The world's side**: `server/Clashes` (melee, reworked: 3D, walls, outcomes, residual, launch, protection, bosses never pushed or
  staggered), `server/ClashFlights` (new: the projectile and beam registry; `open`, `sweep` before a projectile hurts anything, `beam` for a
  beam's line, `close`; coated blows and blades intercept clashable projectiles; a bare projectile without Armament loses to a blade's),
  `server/ClashGuard` (new: the residual floor at `LivingHurtEvent` LOWEST, the loser's recovery protection: 40% of its own winner's
  damage, the winner's hard control refused, ended the moment the protected body strikes anyone; never covers third parties).
- **Integrated flights**: the Swordsman's flying Haki slash (`HakiSlashes`: replaces the 2.4.2 head-on test and `Clashes.slashMeets`;
  slashes now meet any clashable projectile or coated blow, standing columns, and may go on weaker through a much weaker one), the Six
  Powers' air bullets (`AirServer`), the Magma fruit's Dai Funka fist (`MaguMoves.shot`: the giant fist may penetrate; a clashed fist
  bursts harmlessly where it met, throwing the Conqueror's lightning out of the burst as POINT ONE asks).
- **The look** (`clash/ClashMesh`, drawn by `client/fx/ClashFx` after the particles): a brief white-hot flash, pressure rings standing
  square to the line the attacks met on (racing out, faded; a second, wider ring and a clear pressure dome for dominant and overwhelming
  clashes, pushed toward and cupped away from the loser), sparks sprayed square to the line (steel's orange and falling, bare blue-white),
  dust and stones under a hard clash near the ground (a burst round the point, never a trail), Armament's smaller denser flash in a
  blue-grey steel sheen with a distortion shell, Ryou's rings and sparks in each side's own colour on its own side (the spherical lightning
  of both colours is still `HakiBolts.clash`), and each power's own burst on its side (magma's molten lumps, ice's shards, the quake's
  shattered air, light's impact, cel-banded fire, air's crescents). No black lines. Rings near the ground stay above it. Peak about 4000
  quads (magma against ice), most clashes 400 to 1600.
- **Sound**: the clash sound by power, steel on steel, Armament a deeper pitch and a low second layer.
- **Camera**: `client/fx/ClashCamera` reads `config/hexpiece-camera.properties` (`clashCamera`, 0 to 1.5, default 1, written the first
  time); it scales the impact frame's veil and size (0 turns the clash frame off) and the Conqueror's clash shake.
- **Network**: `S2CClash` carries the 3D line's rise, the outcome, each side's Armament, the winner and both looks (flags now a short; the
  old 12-argument constructor kept for HieMoves, MaguMoves and ConquerorClashFx).

### Stage 6: the Battle of Wills (Part IV)
- **Rules** (`haki/BattleOfWills`, pure): after the 30-tick introduction, 6 timing opportunities of 20 ticks (6.0 s). In each, an
  indicator crosses a lane; the region (a Good band round a Perfect core) sits at a place drawn from the clash's seed (the same on the
  server and every client). Perfect within 1.5 ticks (+0.4 at full mastery) = 1.0 pressure, Good within 3.5 (+0.8) = 0.55, Missed
  (early or late) = -0.1, no attempt 0; every input times 1 + 0.3 x mastery/1000. The first press in an opportunity is its attempt; any
  later one is rejected (spam gains nothing: held M1 misses every opportunity), a packet seen twice is rejected (numbered), presses before
  or after the contest are rejected, more than 8 packets an opportunity are dropped unread.
- **Server-authoritative timing**: the client sends only a press number. The server times it as the tick it arrived, minus half a tick,
  minus the player's own measured round trip (`ServerPlayer.latency`, `f_8943_`, proven in verify/), at most 6 ticks (300 ms). Faking a
  higher latency buys nothing (a late press stays late beyond the bound). Tested pressed on the mark at 0 to 300 ms.
- **Result**: the greater pressure; even, the more Perfects; then fewer misses; then closer timing all told; then a draw (never the
  entities' order). A draw shatters nothing, bursts the bubble in both colours and throws both apart (1.6 blocks a tick, 8 ticks, down
  20) with neither stunned.
- **Initiation**: only hostile parties clash (`FruitUtil.foe` both ways; crewmates never), neither already in a clash
  (`ConquerorClashRules.begins`). The 2-second charge kept.
- **Cleanup**: a party's death, logout (handled at once in `loggedOut`), dimension change or spectating ends the clash; the other is
  released and its clash pose cleared (`ConquerorClash.release`). Third parties are kept out by the bubble's wind and `busy` as before.
- **Aftermath**: between two players the loser is down no longer than 60 ticks (`ConquerorClashRules.PVP_STUN`; Shanks's stun as
  before), then protected from the winner's follow-ups for the plough, the stun and 40 ticks more (40% of the winner's damage, the
  winner's hard control refused). The winner's colour dominates the end (swell, explosion), both colours through the struggle, the
  pressure rings, sounds and camera as before. The loser's plough still tears blocks only through `Scars` (nothing dropped, protected
  and claimed blocks left, mobGriefing obeyed, everything grown back): no permanent terrain damage.
- **Shanks**: his attempts by his own rule (`ShanksRules.grade`): 3 Perfects and 3 Goods, their order from the seed, never a miss. A maxed
  Conqueror beats him landing half Perfects; at 500 two thirds; at 300 five of six; a fresh one only flawless.
- **Screen** (`ui/ClashBarView`, fed by `client/haki/ConquerorClashFx`): "BATTLE OF WILLS" over the bar during the introduction, "M1 ON
  THE MARK" during the contest; the bar shows the pressure built; under it the lane in the bar's iron and gold, the region in one's own
  colour round a white-gold Perfect core, the white-hot indicator with a short glow, one's press marked at once where it fell (white
  until the server's grade comes, then the grade's colour), the grade rising over the lane (PERFECT / GOOD / MISSED), six result gems for
  each side at the lane's ends, the opportunity count, the names under the lane; DRAW at an even end; VICTORY / DEFEATED and the shatter
  as before.
- **Network**: `S2CConquerorClash` gains phase `DRAW`, the contest's seed, both masteries and both sides' grades (24 bits);
  `C2SConquerorTap` carries a rising press number. PieceNetwork `PROTOCOL` is now "61" (the wire formats changed). No new packet ids.

## 2. Files
New: `clash/Attack.java`, `clash/ClashStrength.java`, `clash/ClashOutcome.java`, `clash/ClashSweep.java`, `clash/ClashLedger.java`,
`clash/ClashHooks.java`, `clash/ClashMesh.java`, `server/ClashFlights.java`, `server/ClashGuard.java`, `haki/BattleOfWills.java`,
`client/fx/ClashCamera.java`, `tools/preview/ClashShots.java`, this file.
Changed: `server/Clashes.java` (rewritten), `server/ClashBoard.java`, `server/ConquerorClash.java`, `server/HakiSlashes.java`,
`server/AirServer.java`, `server/MaguMoves.java`, `haki/ConquerorClashRules.java` (the tap tug removed: `TAP`, `TAP_GAP`, `NEVER`,
`counts`, `DRIFT`, `drift`, `step`, `weight`, `winner` gone; `begins`, `loserStun(alignment, pvp)`, `PVP_STUN`, `PROTECT`, draw constants
added), `npc/ShanksRules.java` (taps and rate replaced by `grade`), `network/S2CClash.java`, `network/S2CConquerorClash.java`,
`network/C2SConquerorTap.java`, `network/PieceNetwork.java` (protocol), `client/fx/ClashFx.java`, `client/haki/ConquerorClashFx.java`,
`ui/ClashBarView.java`, `stubs/.../ServerPlayer.java` (`f_8943_`), `verify/api-allowlist.txt`, `verify/srg-shapes.txt`,
`tools/preview/FxPreview.java` (dispatches to ClashShots), `tools/preview/ClashBarPreview.java`; tests `ClashTests`, `LightningTests`,
`NpcTests`, `BossTests` (Clashes.apply listed as a guarded door).
Old request-quoting comments were rewritten in ConquerorClash, ConquerorClashFx, ConquerorClashRules, ClashFx, S2CClash, ClashBoard and
ClashBarView; those left in HakiSlashes, ShanksRules, AirServer, MaguMoves and PieceNetwork (lightly touched) are for a later pass.

## 3. Integration with stages 1 to 4 (worktree-agent-a9dccbabee715f442)
`clash/ClashHooks` is the only place the clashes reach damage and crowd control. At integration:
- `ClashHooks.control(by, to, ticks)`: return `CrowdControl.hard(to, by, ticks)` after its BossGuard and shield checks (today it passes
  the length through). It is used for the overwhelmed's knockdown and the draw's. `ConquerorClash.launch` calls the 4-argument
  `HakiFalls.knockDown`: switch it to `knockDown(level, body, ticks, false, by, true)` (counted: the ladder was already applied) or let the
  ladder count it there and drop the `control` call, not both.
- The Conqueror's clash loser's stun is NOT sent through `ClashHooks.control`: `ConquerorRelease.hold` applies the ladder on the
  integration base, so it is applied exactly once.
- `ClashHooks.residual` deals an ordinary hit (`playerAttack` / `mobAttack` source) through `m_6469_`, so `PvpDamage` scales it once
  (`PvpDamage.attacker(source, target)` finds the player); `ClashGuard` keeps 1 health after every handler (LOWEST).
- Haki in clash strength: `Attack.Haki.bonus` (0.15 / 0.25 / 0.35) is the clash's own single count. To use the PvP layer's one multiplier
  instead, put `PvpDamage.haki(player) - 1` in place of the bonus when the attack is built (`Clashes.attackOf`, the flights' `attack`
  helpers); never both. `ClashHooks.conquerorInfused` answers false until a legitimate offensive infusion exists.
- `ClashHooks.shielded(body, attacker)` is what `CrowdControl.allow` should ask before a clash winner's hard control lands on its
  protected loser.
- PieceNetwork: both branches change `PROTOCOL`; keep "61" (or the next free one) and keep every message id; this branch adds none.
- This branch's `StyleServer` / `SwordServer` are untouched: `Clashes.landing`, `Clashes.staggered`, `ClashRules.Blow` keep their
  signatures, so the other branch's edits to those files merge without touching the clashes.

## 4. Renders judged (FxPreview over the plain scene, UiPreview at a phone's GUI size x3)
(`<scratch>` is the session's scratch folder.)
- `<scratch>/agents/clash/fx-final.png`: an equal bare clash, an overwhelming one (rings pushed to the
  loser, dome, debris), Armament on both, two Ryou users (each colour on its side), fire against air, an aerial clash on a pitched line.
- `<scratch>/agents/clash/fx-bare.png`, `fx-kinds.png`, `fx-kinds2.png`, `fx-fruit.png` (same folder): the
  frames over each effect's life; magma against ice and quake against light show both powers.
- `<scratch>/agents/clash/bar/` (`wills-1-coming.png` to `wills-7-draw.png`, `sheet-final.png`): the Battle
  of Wills screen at each moment; the clash bar's older states re-rendered unchanged.
Fixed after judging: rings sank into the ground (now kept above it, the extra shock is the dome); Armament's sheen read as a black ring
(now blue-grey steel); the magma burst left a floating dark smoke ball (now its own molten lumps); fire was flat orange balls (now cel
banded); the Ryou rings blended (now further apart); the grade word overlapped the names (names moved under the lane).
The preview's Ryou lightning is the existing `ClashBurst` drawn with HakiBolts' pixel size; judge it in game.

## 5. Tests (compiled against the scratch base jar; the full build was not run)
`ClashTests` 4466 checks, `LightningTests` 191324, `NpcTests` 419416, `BossTests` 6244, `StyleTests` 7126, `SwordTests` 200750: all pass;
every other suite passes too except `DragonTests` and `WildTests` (they need a `build/` folder) and `HudTests` (the scratch base jar's
patched Fruit enum still has the removed yokai fruit): environment, not these changes. New checks: the three outcomes and their
recoil, recovery and residual bounds; strength math (veteran versus beginner, charged versus M1, quick versus M1, diminishing and bounded
contributions, Haki once, deterministic); swept collision (fast crossing projectiles, uneven speeds, aerial, beams, beam against beam,
standing slashes); 3D strikes (facing with pitch, reach, aerial, one high over the other); the ledger (spent, resolved once, three
fighters, bounded); the mesh (finite, in budget, over in its life, both Ryou colours); the camera setting; the Battle of Wills (length,
grades, mastery windows, one attempt, duplicate, early, late, spam, latency 0 to 300 ms, fake latency, mastery advantage bounds, ties and
draws, timeout, wire packing, indicator); initiation (hostile only, busy, charge); the PvP stun bound; Shanks's contest.
`-Xlint:all` over the whole tree: no warning. `verify/srg-shapes.txt` checked against the compiled classes: complete.

## 6. What remains / risks for the lead
- More flights: every other fruit's projectiles and beams (Uo's shots and beam, Pika's, Hie's, Gura's quake wave, Ito's, Phoenix's,
  Mochi's, Noro's, Supa's slash, Six Powers' Rankyaku blade, Iron Fist's ball) can join with `ClashFlights.open` / `sweep` / `close`; each
  needs its own visual stop where it met (as the magma fist's burst). No beam is registered yet, so the beam struggle is tested only as
  rules. Stage 7's balance report should give every move its clash compatibility.
- `PieceVerify` and `JvmVerify` were not run (no full build): the one new external member is `ServerPlayer.f_8943_` (latency).
- Latency compensation trusts the server's keep-alive round trip; a player can only push it up, which only moves where they must press.
- The Conqueror's clash's old 15-second tug is gone; the client times out an entry at INTRO + GAME_MOST + 200 ticks as before.
- Not tested in game: the timing lane's feel at 20 ticks a sweep, the windows' widths, the clash look at game scale.

## 7. Manual multiplayer checklist (for the clashes and the Battle of Wills)
1. Two players, fists, facing, M1 together: an equal clash (both pushed a little, both free within a third of a second), the ring and
   sparks at the point between them, the impact frame on both screens only.
2. Fist without Armament against a sword: the blade comes through; with Armament: a clash.
3. A heavy charged move against an M1 of a fighter of equal level: the M1 user launched a few blocks, down about a second, then free;
   the winner's follow-up within that time does 40% damage and cannot stun.
4. Jump and strike down at a player striking up: they clash in the air; one high on a ledge striking level over the other: no clash.
5. Clash across a wall or a window frame: no clash.
6. Three fighters striking at once: one clash, the third's blow lands normally.
7. Two flying Haki slashes head on (also at long range and at high speed): they stop where they meet; a full charge against a weak one
   goes on, weaker. A coated fist punched into an air bullet or a slash coming at its face: a clash.
8. Crewmates: no clash between them, no residual, no Conqueror's clash.
9. Conqueror's clash: press M1 on the mark at 0, 100 and 200 ms ping: grades as seen; hold M1 down: every opportunity a miss; equal
   performance: the greater mastery wins; an exact tie: DRAW, both thrown apart, no stun.
10. Kill, log out or change dimension mid-contest: the other is released at once and can move.
11. Lose a Conqueror's clash to a player: up within 3 seconds, briefly protected; lose to Shanks: spared as before.
12. `config/hexpiece-camera.properties`: `clashCamera=0` removes the clash frame and the Conqueror's clash shake; 1.5 strengthens them.

## 8. Standing rules (repeated as every handoff does)
THE CREDIT RULE: HexPiece is HexB1tDev's mod; everything published is written as HexB1tDev publishing it, strictly professional, the mod
in the third person, never addressing HexB1tDev, no testing notes, no emoji; no trace of AI anywhere (no tools, makers, assistants or
model names; commits as HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>, no Co-Authored-By or session trailers); every One Piece
and Mojang disclaimer kept; code comments are neutral design notes that never quote chat.
POINT ONE: every fruit's effects are 3D FireMesh geometry like the Light, Gura and Magma fruits'; clips key no leg or head, every move
has a first-person hand move; with the Conqueror's Haki and Ryou on every move throws the Conqueror's lightning, out of the explosion
for a move that ends in one; no black impact lines, no ground tracers, cutscenes in the third person.
