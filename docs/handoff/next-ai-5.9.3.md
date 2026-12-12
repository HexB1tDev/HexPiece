# HexPiece: handoff at 5.9.3 (read next-ai-5.9.2.md, then next-ai-5.8.6.md and the handoffs it lists: next-ai-5.7.2.md is the full one)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE), next-ai-5.7.2.md and CLAUDE.md stands. **THE CREDIT RULE (section 4 below) is repeated in every handoff and every next prompt.**

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.9.2 | pets and crews at home on the fleet's decks | Build and Release green |
| (no version) | `85d8a30` fleet comments rewritten, and the 5.9.2 handoff `bc06fad` | Build 48975425373 green |
| 5.9.3 | the lesser fruits' moves in 3D, the Kuku fruit's random dishes, the eye clip | pushed with this handoff: check Build and Release |

## 1. What 5.9.3 made

The parked patch (next-ai-5.9.2.md section 2: lesser/LesserBursts, lesser/KukuMenu, client/lesser/LesserFx, every lesser kit wired,
HudTests.bursts and kukuMenu, FxPreview `lb`) was applied whole, then finished:

- **Kiro's 10,000 Kilo Press at the real radius 4.5** (FxPreview `e:200:28:15:0:0.8:0|lb:4:<age>:4.5`): judged, left as it is. The
  cracks reach the blow's radius, the shock ring rolls out to about 1.7 times it, and the dust stays at 1.6 at most a puff. Render:
  `docs/handoff/lesser-bursts-5.9.3-crush.png`.
- **The eye clip, rebuilt (lesser/LesserBursts.EyeClip, pure; replaces LesserFx.Clip)**:
  - What happened: the old hard clip (quads within 0.55 of the eye left out, the rest drawn whole) let Kiro's wind coils, Heavy Body's
    bands and the Press's flash cross the first-person view as flat slabs and hard-edged holes.
  - Now: a quad whose middle is within `near` of the eye is left out (NEAR 0.55; WRAPPED 1.2 for SUBE_SHEEN and FUKU_CLOTH, which
    follow the body), and every corner's alpha is scaled by `keep(d, near)` = smoothstep((d - near) / BAND 0.6). Colours are never
    changed, only alpha.
  - `EyeClip.of(style)` sets `near` for a style. client/lesser/LesserFx draws the user's own bursts in first person through
    `CLIP.of(b.style)`. tools/preview/FxPreview's `lb` shot after an `fp:` camera draws through the same class, with no figure.
- **The user's own blast, seen from their own eye** (LesserBursts.fireRing): FireMesh.puff never draws a puff the eye is in and caps
  a puff at a sixth of its distance (the engine's rule for every fruit). So Bomu's Full Body Detonation and Explosive Propulsion
  showed only a flash and a ring to their own user.
  - Now, when the sink is an EyeClip and the eye is within 1.2 × the blast's radius, a ring of fire tongues (9 to 16 by quality) rolls
    out from under them along the ground to 1.7 × the radius and burns down.
  - The ground is taken 0.8 under the blast, never more than 1.5 under the eye.
  - Only in the user's own first-person view: third person and other players see the fireball as before.
- **Kiro's Press from its user's eye**: when the sink is an EyeClip, the landing's flash is a white disc on the ground round the feet
  (1.0 + 0.9 a tick across) instead of the shell the eye would be inside.
- **Sube's glance**: a way straight up or down no longer makes its side axis zero (NaN corners); it slides off along +x then. The game
  always sends a flat way, so this only guards.
- **FxPreview `lb`**: `lb:style:age[:size[:y[:wx:wy:wz[:walked[:ahead]]]]]`; `ahead` puts the burst along +z (Kuku's steam at the
  hands: `fp:15|lb:11:12:0.8:1.27:0:0:1:0:0.7`). After an `fp:pitch` camera it is the user's own view through the EyeClip.
- **HudTests.eyeClip (new, called from bursts)**:
  - nothing within the clip's reach; whole past the band; never recoloured;
  - keep() rises from 0 at near to 1 at near + BAND;
  - WRAPPED for the styles that follow the body;
  - every style from its own user's eye, every 2 ticks of its life: no quad's middle within the clip, every corner finite;
  - a glance straight up still has real corners;
  - the user's own Detonation shows fire round their feet at ages 2 to 10 (more than 40 fire quads, a third or more of them low).
  - LesserFx draws the own bursts through the clip.
- **Request-quoting comments rewritten** as neutral design notes in the files 5.9.3 touched: FruitLore and the server kits BaneKit,
  BeriKit, BomuKit, FukuKit, KiroKit, KukuKit, Lesser, ShariKit and SubeKit (their class docs). KukuKit's doc now describes the random
  menu.
- **Renders** (judged): `docs/handoff/lesser-bursts-5.9.3-firstperson.png` (Kiro Lightweight, the Press at 1.5 and 8 ticks,
  Detonation at 5, Kuku steam at the hands, Fuku's cloth looking down) and `-crush.png`. The first pass's sheets are beside them.
- The parked patch `docs/handoff/5.9.3-lesser-bursts.patch` is deleted (applied).

### Judged and left as they are

- Sube's sheen and glance are near-invisible from their user's own eye: they sit on the body, which first person does not draw.
  Better that than a tint over the screen.
- From inside the Press's dome of shock, its rim shows as a pale band toward the horizon for a few ticks. It reads as the shock
  rolling out.
- A solid thing passing by the eye (a rock, a berry) is thinned like the rest, so it looks ghostly for the tick or two it is there.

## 2. Still to do

1. **Questions still waiting on HexB1tDev's answer**:
   - Should pirates board across touching decks?
   - Is the Itsumade's wing-texture glitch gone (5.8.4)?
   - Should main be the default branch?
   - Should the history's authorship be rewritten?
   - Should old request-quoting comments be rewritten across the whole codebase?
   - Should the repository be made private?
   - Should the Kuku fruit's Emergency Meal also eat a random dish? It would need `Item.getFoodProperties` in stubs/ and the allowlist.
2. **Request-quoting comments**: rewrite them as files are touched. Still quoting requests:
   - the fleet files Beds, Decks, Dockyard, FleetServer, SeaShips, ShipDetail and ShipLook;
   - lesser/LimbArt;
   - patch/PiecePatch (83 lines name the owner) and src/test/java HudTests (56).
3. **The fleet** (CLAUDE.md: one of the mod's main points): keep testing crews and pets on every hull. Never let a body stand in her
   planks or float on her.

## 3. The tools

- tools/preview/FxPreview `lb` (above), with `lspring`, `lwheel` and `lwball` (next-ai-5.8.6.md section 3).
- Compile the previews: `javac -cp build/classes:build/stubs:build/base.jar -sourcepath tools/preview -d <scratch> tools/preview/DragonPreview.java
  tools/preview/FxPreview.java`. Run: `java -cp <scratch>:build/classes:build/stubs:build/base.jar FxPreview build/dragon-cache/*/seiryu.sry
  build/dragon-cache/*/seiryu.png <out.png> --size=480x320 --fov=70 <shots>`.
- A quick check without the full build: compile the changed sources into a scratch folder against
  `build/classes:build/base.jar:build/stubs` and run one suite with the scratch folders first on the class path. Suites that read the
  jar's data (the seafood cookbook, the fleet) need the built jar too.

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
