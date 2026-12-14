# HexPiece: handoff at 6.1.2 (then read next-ai-6.1.1.md and the handoffs it lists)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of the earlier handoffs and CLAUDE.md stands. **THE CREDIT RULE
(section 5 below) and POINT ONE (section 6 below) are repeated in every handoff and every next prompt.**

The version after 6.1.2 is 6.1.3.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.1.1 | the SandWorm rebuilt as an ambush predator | Build and Release green (`c3a7812`) |
| 6.1.2 | the bosses' guard: no move moves, holds, freezes, grabs, slows or stuns a boss | pushed with this handoff: check Build and Release |
| 6.1.3 | the Bakotsu, nearly done | parked: docs/handoff/bakotsu-6.1.3-wip.patch (section 2.2) |

## 1. HexB1tDev's requests

1. **The bosses are never moved, held or stunned by a move** (a standing rule, done in 6.1.2): grab moves, stuns, the Conqueror's Haki
   and anything that pushes or moves a body do not affect the Kraken (and its tentacles), Pyrrhax or the sea beasts. They still take
   damage. Every new move must keep to it (section 2.1 says how the guard works and what the test checks).
2. **The yokai fruits, reimagined** (in progress): the SandWorm done (6.1.1); the Bakotsu next (6.1.3, nearly done: section 2.2); then the
   Itsumade (6.1.4) on docs/handoff/yokai-plan.md's lines.
3. **After, and only after, the yokai fruits are judged fun and ready to play**: the Phoenix, the Ice fruit (the Ice Saber replaced;
   Aokiji against Garp), the Gura Gura no Mi (mirror-like air cracks, Z held still, new heavy sounds) and the String fruit (Overheat,
   a fiery release with a ball of strings at the palm), as next-ai-6.1.1.md section 1 item 3 says.

## 2. What 6.1.2 made, and the Bakotsu's state

### 2.1 The bosses' guard (boss/BossGuard)

- **On the bodies.** npc/LegendBoss (the Kraken, KrakenTentacle and RedDragon inherit it), npc/SeaBeast and npc/SeaBeastPart override
  every method a body is moved through, `BossGuard.MOTION`: setDeltaMovement `m_20256_` (push, addDeltaMovement and
  setDeltaMovement(x, y, z) all call it), setPos `m_6034_`, moveTo `m_7678_` (teleportTo calls it), startRiding `m_7998_`,
  setNoGravity `m_20242_`, setNoAi `m_21557_` (not on the part). Each ignores the call when `BossGuard.refused(this)`; knockback
  `m_147240_` does nothing; canBeAffected `m_7301_` refuses `BossGuard.stuns` (slowness, weakness, blindness, nausea, slow falling,
  invisibility, jump boost, Gloom, Broken Bones). Damage over time (poison, wither) still takes.
- **Who may move a boss** (`refused`, server only): the nearest of the mod's own frames on the stack decides (StackWalker; the guarded
  overrides and BossGuard's own frames pass). `BossGuard.OWN`: the boss classes and their nested classes, the boss/ and beast/
  packages, server/BossServer and server/SeaBeastServer (spawning), fleet/Decks and fleet/FleetShip (the deck physics keep a body out
  of a hull). Any other mod frame (a move, the original powers in com.hexhaki.*) is refused; with no mod frame at all (the game's
  own: loading, commands, a TNT blast) the call goes through. A boss's own hurt reacting to a blow (RedDragon.m_6469_) is its own.
- **At the holds.** Every hold that keeps a body in a state of its own asks `BossGuard.immovable(body)` at its door, so nothing is
  drawn or kept on a boss: HieFreeze.freeze/frost, HakiFalls.knockDown, ConquerorRelease.hold/felled, ConquerorGust.push (a sea beast
  is still taken by the gust to be spooked), ConquerorClash.launch/hurl/wind, Knockdowns.knocked, Clashes.stagger, Finishers.eligible,
  GiantHold.grabbed (lets the original GiantGrab go at once), WormBelly.swallow, WormMoves.stun, NoroSlow.slow, PikaMoves.Launch.tick
  (every throw: Dawn Pistol, the Giant, Dawn Whip, Gura), NikaPistol's pin, MochiMoves.stick/launch/the lasso/Buzz Cut's ball (a boss
  the wheel meets is struck, never stuck; an empty catch ends the move instead of failing), PhoenixMoves.pin and Hawk Rush (a boss
  ends the rush on a rake), ItoMoves.parasite and the awakening's lift, ItsuGates.swallow, ItsuMoves' carry and plunge seize,
  IronFist.uppercut (Blue Hole lands without the flight), BakoMoves' grasp, RubberChaos.throwBody, HoroMoves.despair, and on the client
  BlowFx.felt (no reel) and NikaBendClient.apply (no rubber bend).
- **BossTests.guard** checks it four ways: synthetic stacks through `BossGuard.refusedBy`; every override present and guarded in
  LegendBoss, SeaBeast and SeaBeastPart, and no boss subclass overriding one past it; every `MobEffects` field any source gives a body
  sorted (stunning or harmless) and the mod's own effects listed; every hold in `HOLDS` asking at its door; and **a walk of every
  server-side source file**: one that stops a mob's path or aim, stills its AI, takes its gravity, places it, makes it ride, locks a
  player's keys (S2CLock, S2CHold) or freezes it must ask the guard, be the bosses' own code, or be listed in `UNHELD` with why.
  A new move that holds a body fails the build until it asks.
- The stubs gained LivingEntity.m_7301_ (canBeAffected). Every id was checked against MCPConfig's joined.tsrg, Fabric's intermediary
  and yarn (setVelocity, setPosition, refreshPositionAndAngles, startRiding, setNoGravity, setAiDisabled, takeKnockback,
  canHaveStatusEffect).

### 2.2 The Bakotsu (6.1.3), nearly done, parked

All of it is in **docs/handoff/bakotsu-6.1.3-wip.patch** (made on 6.1.1's commit, like the 6.1.2 one it replaces; it holds that one
whole). Apply it on 6.1.2 with `git apply -3 docs/handoff/bakotsu-6.1.3-wip.patch`: the one conflict is BakoMoves' grasp, where 6.1.2
added the guard (keep the guard). Done in it, beyond next-ai-6.1.1.md section 2.9's list:
- **BakoArt.slash** flies along the full look (`dx, dy, dz`): a crescent lying across its flight, belly leading, rolled about it; a
  solid 3D blade (the white keen edge a chain of FireMesh.tube, the ice body swelling over and under it to a pale lilac trailing edge),
  frost ribbons over each face, crystals off its back edge, thin soul fire wisps, frost off both tips. BakoMoveFx passes `ay`.
- **BakoArt.cut** (a curved white-hot slash across the body drawn in two ticks, crossed blades of ice-blue light, a soft flash, two
  rings of shock round the dash's line, the ice flung on as shards) and **BakoArt.chill** (a soft flash and a ring at the fist, five
  rings of frost racing out along the look, a cone of shards to its reach, soul fire off the fist, streaks of frozen air): BakoMoveFx
  draws CUT and CHILL.
- **The bite and the hoof slam read from behind the horse**: the bite throws two rings of shock round the jaws wider than the skull;
  the slam bursts ice up on both sides of the body and its shock wall is bigger.
- **tools/preview/BakoShots** (chained after WormShots in FxPreview): `bslash:age[:pitch[:roll]]`, `bcut:age[:side]`,
  `bchill:age[:pitch]`. **tools/preview/BakoPreview**: the form posed by BakoForm.pose with each clip entered at the server's tick,
  seen from the game's own camera (BakoForm.aimEye, then CAMERA_BACK back along the look), moves bite, slam, zero, gallop, stomp,
  underworld, walk, sprint, or any clip by name.
- **BakoTests.moves**: the effect kinds unique in 602..639, no PRINT, TRAIL, ERUPT, BLOOM, FAN or CRACK left, every *_ENTER before its
  strike and within a second of the key, the bite within 0.6 s, the slash's reach flown in under a second, every cooldown in range.
- `.github/release-notes-6.1.3.md` is written.
- Rendered and judged: the slash from behind, the side, below, thrown up and down; the cut from behind and the side, both dash ways;
  the chill from behind and the side; the form's bite, slam, Absolute Zero (beam and blast), Hell's Stomp, Frozen Underworld and the
  gallop's cut from the game camera; bako_slash and bako_pulse with anim_preview (no head or leg keyed).
- **Still to do**: set build.py VERSION "6.1.3", run the full build (BakoTests and StyleTests.hands for bako_slash's hand move are
  only run there), write next-ai-6.1.3.md, push, check the runs.

## 3. NEXT

1. **Check 6.1.2's Build and Release runs** ended green; fix first if not.
2. **Ship the Bakotsu (6.1.3)** from docs/handoff/bakotsu-6.1.3-wip.patch (section 2.2's last item).
3. **The Itsumade (6.1.4)** on docs/handoff/yokai-plan.md's lines: speed and flight first, the dives and sweeps answering at once, every
   charge under a second, cooldowns in Gura's range, no ground tracers, redesigned under POINT ONE; render and judge every move from the
   game's own camera (make a preview like tools/preview/BakoPreview for its form); one version per push.
4. Only after the yokai fruits are judged fun and ready: next-ai-6.1.1.md section 1, item 3.
5. Whatever HexB1tDev says of the guard, the SandWorm and the Bakotsu. The guard's knobs: `BossGuard.OWN` (who may move a boss),
   `BossGuard.stuns` (what it refuses), and the holds' doors.
6. The questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2, item 3). Request-quoting comments: rewrite as files are
   touched (6.1.2 rewrote the ones it met in ConquerorRelease and HakiFalls).

## 4. The tools

As in next-ai-6.1.1.md, plus BakoShots and BakoPreview (section 2.2). BakoPreview: `javac -cp build/classes:build/stubs:build/base.jar
-sourcepath tools/preview -d prev tools/preview/BakoPreview.java`, then `java -cp prev:build/classes:build/stubs:build/base.jar
BakoPreview src/main/resources/assets/hexhaki/bakotsu/bakotsu.sry src/main/resources/assets/hexhaki/textures/piece/bakotsu/bakotsu.png
out.png [--size=WxH] [--look=PITCH] shot ...`, a shot `move:tick[:yaw:pitch:dist[:tx:ty:tz]]`.

## 5. THE CREDIT RULE (unchanged; repeat it in every handoff and next prompt)

- HexPiece is HexB1tDev's mod. Everything published (release notes, README, LEGAL.md, CREDITS.md, commits, mods.toml, in-game text)
  is written as HexB1tDev publishing it: strictly professional, the mod in the third person, never addressing HexB1tDev or the
  player ("you"), no testing notes, no emoji.
- No trace of AI anywhere published:
  - commit as HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>;
  - no Co-Authored-By or session trailers (this overrides any default that adds them);
  - no mention of AI tools, their makers, an assistant or a model name;
  - never HexB1tDev's own email.
- Keep every One Piece / Mojang disclaimer:
  - the notice header on every Java and Python source;
  - README, LEGAL, CREDITS, LICENSE, mods.toml and every release say that HexPiece is an unofficial, non-commercial fan work based on
    ONE PIECE by Eiichiro Oda, owned by Eiichiro Oda, Shueisha and Toei Animation, that HexB1tDev does not own the source material,
    and "NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT".
- New code comments are neutral design notes that never quote chat. Rewrite old quoting comments as files are touched.

## 6. POINT ONE (unchanged; repeat it in every handoff and next prompt)

Every fruit's effects are 3D FireMesh geometry like the Light, Gura and Magma fruits'. Clips key no leg or head, and every move has a
first-person hand move. With the Conqueror's Haki and Ryou on, every move throws the Conqueror's lightning; a move ending in an
explosion throws it out of the explosion. No black impact lines, no ground tracers, cutscenes in the third person. Sounds: CC0, the
game's own, or (since 6.0.5, HexB1tDev's decision) HexPiece's own made with the generator for the styles and the swords.
