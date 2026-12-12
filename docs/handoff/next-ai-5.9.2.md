# HexPiece: handoff at 5.9.2, with 5.9.3 parked (read next-ai-5.8.6.md, then the handoffs it lists: next-ai-5.7.2.md is the full one)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE), next-ai-5.7.2.md and CLAUDE.md stands. **THE CREDIT RULE (section 5 below) is repeated in every handoff and every next prompt.**

HexB1tDev stopped the session here ("Enough you worked far enough and did good, handoff and prompt see u next week"). The work under
way, 5.9.3, is parked whole in `docs/handoff/5.9.3-lesser-bursts.patch` (section 2).

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.8.7 | Pyrrhax reworked, the labelled boss roars, looping boss themes, devil fruits from the creative menu, credits and legal pages | Build and Release green |
| 5.8.8 | the Bakotsu, a new Mythical Zoan, and the yokai's black bubble transformation | Build and Release green |
| 5.8.9 | event ships no longer spawn into the sky; boss themes fixed | Build and Release green |
| 5.9.0 | the Bakotsu reworked: far bigger, a camera that aims true, new abilities and effects | Build and Release green |
| 5.9.1 | the SandWorm, a new Mythical Zoan | Build and Release green |
| 5.9.2 | pets and crews at home on the fleet's decks | Build 48949036679 and Release 48949036682 green |
| (no version) | `85d8a30` fleet sources and tests: request-quoting comments rewritten as neutral design notes; pushed with this handoff | check the Build run |
| 5.9.3 | the lesser fruits' 3D bursts and the Kuku fruit's random dishes | **PARKED, not built, not pushed** |

What each version made is in its release notes, `.github/release-notes-<version>.md` (written in the author's voice, section 5). No
handoff was written between 5.8.6 and this one: the release notes and the commits are the record.

### 5.9.2 in short (fleet/DeckLead: new, pure; fleet/DeckNav, fleet/DeckState, fleet/FleetShip)

- **DeckLead**: the rules of who a deck walker follows and when.
  - `follows`: a pet starts following its owner past 6 blocks across or 2 up/down and stops within 2.5 (1.5 up/down).
  - `fetched`: a pet left behind (10 blocks, 6 when swimming, 12 when it cannot reach them on her decks) is brought to its owner's side.
  - `toSide`: a crew member walks to the rail nearest a foe on the next ship (48 blocks, replanned every 20 ticks plus id & 7).
  - `replan`: when a path is planned again (lead changed, failed, 10 to 60 ticks).
- **DeckNav**:
  - `walks` (an iterative Tarjan: which nodes reach one another both ways), `walk`, `walkSize`;
  - `toward` (the nearest firm node of the same walk to a point: a scan over large walks, a breadth-first search over small ones);
  - `beside` (a firm spot 1.5 to 3.5 across from a point on the same level, reachable by a short path; a Dijkstra with `path()`'s costs).
- **FleetShip**:
  - `steer` rewritten: chasing a foe aboard, a post, the rail toward a foe on the next ship, the owner, else posts and strolls;
  - `keepsBy`, `ownerAboard`, `fetchPets` (every 10 ticks per ship), `besideOwner`.
- **Stubs and allowlist**: TamableAnimal `m_21805_` (getOwnerUUID) in stubs and verify/api-allowlist.txt; verify/srg-shapes.txt regenerated.
- **FleetTests**: `leadRules`, `besides` and `following` on every hull (bare and furnished), `sides` on five ship pairs.

## 1. HexB1tDev's newest request (verbatim)

> Make sure also that the food devil fruit always gives random foods from both minecraft and our own mod

Done in the parked patch (lesser/KukuMenu, server/KukuKit; section 2). Food Conversion and Quick Feast now draw every dish at random:
Minecraft's own or HexPiece's seafood at even odds, and a feast always has both. The Emergency Meal still restores hunger directly
(a steak's worth). Decide whether it should also eat a random dish; it would need `Item.getFoodProperties` in stubs/ and the allowlist.

## 2. 5.9.3, PARKED: apply it and finish it

`git apply docs/handoff/5.9.3-lesser-bursts.patch` (checked: it applies cleanly on this handoff's commit). It holds:

- **lesser/LesserBursts (new, pure)**: every lesser fruit's moves as 3D FireMesh geometry, in the big fruits' style (POINT ONE).
  - **Message**: one S2CUoFx kind, `KIND` 487. The style rides in the message's `id`; `ax, ay, az` carry the way (a Bomb Shot's
    starting velocity); `bx` carries the tint as a float (exact for 24-bit RGB); `size` and `ticks` (the life) as usual.
  - **Styles** (19):
    - Kiro: KIRO_LIGHT (air ring, wind coils, curved feathers), KIRO_HEAVY (bands and lines of weight pressing down, shock ring,
      cracks, dust, pebbles), KIRO_LEAP, KIRO_CRUSH (flash, dome and walls of shock, crater, nine cracks, thrown rocks, rolling dust).
    - Bomu: BOMU_BLAST (cel-banded fireball burning down to soot, shock ring and shell, sparks, debris; every Bomu blast) and BOMU_BOMB
      (a black bomb with a sparking fuse and a smoke thread, flown on the client exactly as the server throws it: `bombAt`).
    - Sube: SUBE_SHEEN (gloss crescents and slick runs down the body, a pearl shell, glints), SUBE_SLIDE (the slick laid from the
      start to the slider, a streak of shine, wisps of wind), SUBE_GLANCE.
    - Shared: IMPACT (a tinted blow: flash, rings along the blow, rays).
    - Kuku: KUKU_STEAM (steam curls, a coil, golden sparkles) and KUKU_FEAST (golden ring, warm glow, three columns of steam).
    - Bane: BANE_LAUNCH (ground shock ring, a steel coil of wind along the launch, rays, dust).
    - Shari: SHARI_SPARKS (a fan of sparks off the tread), SHARI_TRAIL (draws nothing itself: the client leaves SHARI_DUST behind every
      wheel rolling faster than 0.12 a tick on the ground).
    - Beri: BERI_POP (berries popping out, a blue ring, glints).
    - Fuku: FUKU_CLOTH (three satin ribbons with white seams wound in round the body) and FUKU_POOF (smoke with scraps of cloth).
- **client/lesser/LesserFx**:
  - keeps the bursts (at most 160), draws them after the particles, and lets a Bomu blast take its bomb out of the air;
  - SUBE_SHEEN and FUKU_CLOTH follow their user;
  - the user's own bursts in first person go through a `Clip` sink that drops quads within 0.55 of the eye (1.2 for what wraps the
    body).
- **server/Lesser**: `burst`, `impact`, and `blast(player, at, way, power)`, which sends BOMU_BLAST beside the existing
  `ConquerorAura.exploded`.
- **Every kit wired**:
  - Kiro: light, heavy, the press's leap and crush.
  - Bomu: punch, shot (bomb plus blast), propulsion, detonation.
  - Sube: slip, defense, kick (slide and impact), glance.
  - Kuku: convert, meal, feast.
  - Bane: jump launch, hops, cannon launch, the impacts of punch, hop and cannon.
  - Shari: drive and charge trails, strike and charge sparks, the charge's impact.
  - Beri: split, scatter (both ends), each strike hit.
  - Fuku: the smoke poof and the cloth on protect and disguise.
  - The Conqueror's lightning was already thrown by Lesser.animate, hit and blast; nothing changed there.
- **lesser/KukuMenu (new, pure)**: `MINECRAFT` (23 ready foods: no raw meat, nothing that poisons or teleports, no golden apple), `ours()`
  (every seafood dish that does not poison and is not only caught or cut raw: chapters `whole_fish` and `raw_cuts` left out),
  `pick` (even odds between the two kitchens), `spread` (the kitchens by turns).
  - KukuKit: `give` falls back to bread if a dish is not registered. `FEAST_FOOD` is replaced by `FEAST_DISHES` 6 and `FEAST_EACH` 2.
  - The Kuku descriptions, FruitLore and PiecePatch's lore are updated to match.
  - BomuKit.SHOT_FALL is now public (the test reads it).
- **HudTests**:
  - `bursts`: every style lasts 8 to 70 ticks, is drawn through its life and not after it, every corner finite and near its burst;
    the bomb is drawn where the server has it; every kit sends bursts; the Bomu blast is drawn with its lightning; LesserFx keeps and
    draws them.
  - `kukuMenu`: both kitchens at even odds over 4,000 rolls, every Minecraft dish turns up, a feast always has both kitchens, nothing
    raw or poisonous.
  - `LesserBursts.KIND` is added to the lesser kinds check.
- **tools/preview/FxPreview**: `|lb:style:age[:size[:y[:wx:wy:wz[:walked]]]]` (a burst at the origin with a figure for scale).
  Renders of the first pass: `docs/handoff/lesser-bursts-5.9.3-{kiro,bomu,sube,kuku,shari}.png`. Kiro's sheet predates the tuning:
  the feathers are curved now, and the heavy body has lines of weight.

**State**:
- Every changed main source compiles with `-Xlint:all -Werror` against the 5.9.2 build.
- HudTests passes with the patch (102,544 checks).
- The other 32 suites, PieceVerify and the full `python3 build.py` have NOT been run with it.

**To finish 5.9.3**:
1. Render KIRO_CRUSH at the real `PRESS_RADIUS` 4.5 (the sheet used 3.5), judge it, and tune it if it reads too large.
2. Render every style from a first-person eye at its user (Kuku steam at the hands, Sube sheen, Fuku cloth, Kiro light, Bomu
   detonation) and judge the clip.
3. Run `python3 build.py` (PieceVerify must accept `Vec3.f_82478_`, `Entity.m_20096_` and `Options.m_92176_` from client code: they
   are all in stubs already).
4. Set VERSION to 5.9.3 and write `.github/release-notes-5.9.3.md` in the author's voice.
5. Commit as HexB1tDev, fetch, push, and see Build and Release end green.

## 3. Still to do after 5.9.3

1. **Questions still waiting on HexB1tDev's answer**:
   - Should pirates board across touching decks?
   - Is the Itsumade's wing-texture glitch gone (5.8.4)?
   - Should main be the default branch?
   - Should the history's authorship be rewritten?
   - Should old request-quoting comments be rewritten across the whole codebase?
   - Should the repository be made private?
2. **Request-quoting comments**: rewrite them as files are touched. The fleet files still quoting requests: Beds, Decks, Dockyard,
   FleetServer, SeaShips, ShipDetail, ShipLook.
3. **The fleet** (CLAUDE.md: one of the mod's main points): keep testing crews and pets on every hull. Never let a body stand in her
   planks or float on her.

## 4. The tools

- `tools/preview/FxPreview` `lb` (above), with `lspring`, `lwheel` and `lwball` (next-ai-5.8.6.md section 3).
- A quick check without the full build (about 10 minutes), from the repository root, with the patch applied:
  - compile the changed sources with `javac -cp build/classes:build/base.jar:build/stubs` into a scratch folder;
  - run one suite: `java -cp <scratch tests>:<scratch classes>:build/classes:build/base.jar:build/stubs:build/hexpiece-5.9.2.jar
    com.hexhaki.piece.HudTests`, compiling the test with `-sourcepath src/test/java` (Check.java comes with it).

## 5. THE CREDIT RULE (CLAUDE.md; repeated in every handoff and every next prompt)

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

## 6. POINT ONE and the other standing rules (CLAUDE.md)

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
