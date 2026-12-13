# HexPiece: handoff at 6.0.1 (then read next-ai-6.0.0.md, next-ai-5.9.9.md, next-ai-5.9.8.md, next-ai-5.9.7.md, next-ai-5.9.6.md, next-ai-5.9.5.md sections 2 and 4 for Galaxy Impact, next-ai-5.9.4.md, next-ai-5.9.3.md, next-ai-5.9.2.md, next-ai-5.8.6.md and the handoffs it lists: next-ai-5.7.2.md is the full one)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of next-ai-5.5.3.md, next-ai-5.6.9.md (RENDERS FIRST, JUDGED UP
CLOSE), next-ai-5.7.2.md and CLAUDE.md stands. **THE CREDIT RULE (section 5 below) is repeated in every handoff and every next prompt.**

The version after 6.0.1 is 6.0.2.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.9.9 | Black Leg: Diable Jambe on N, fire moves, kicks leaving fire | Build and Release green (`9446fe4`) |
| 6.0.0 | the view kept steady, Sky Walk, Diable Jambe lit with a turn, the fire on the bent knee, the air's streaks in 3D | Build and Release green (`9640767`) |
| 6.0.1 | every Black Leg move rebuilt on the show's kick course | pushed with this handoff: check Build and Release |

## 1. HexB1tDev's correction that drove 6.0.1

HexB1tDev asked for every ability to be redone, the M1s and M2s rethought, from web references of ONE PIECE rather than invented:
"diable jambe fire mode is good but literally everything else ... lacks attention". 6.0.1 rebuilt **Black Leg** completely. **Six Powers
and Iron Fist are still to be redone the same way** (section 3, item 1): that is the next job.

How the references were gathered: the fandom wiki (onepiece.fandom.com) is outside the session's network allowlist, and fetching it
through a mirror was refused as unauthorised: do not try to get round a blocked site. WebSearch alone gave enough (the search snippets
quote the wiki's technique pages). What 6.0.1 used:
- The kick course (vs Kuroobi, Arlong Park): Collier (neck), Épaule (shoulder, a kick down onto it), Côtelette (from a one-handed
  handstand, the ribs), Selle (still upside down, the spin turned the other way, the lower back), Poitrine (a stabbing kick to the chest),
  Gigot (a running sweep at the kneecaps), Mouton Shot (the finisher: spins round and kicks backward into the face).
- Collier Shoot: jumps high, kicks the neck. Concassé: leaps high, flips over and over to gain speed, the heel down on the head.
- Party Table Kick Course: onto the hands, the legs split and spun, kicking everyone round. Anti-Manner Kick Course: power gathered,
  one leg swung a full 180 degrees straight up into the opponent (it floors giants).
- Premier Hachis (Diable Jambe): a running jump, then rapid kicks with both legs into the stomach; before the timeskip the leg was lit by
  spinning on one foot (friction).
- Collier Strike is the fire form of the neck kick (Diable.name: Collier Shoot burns as Collier Strike). Avoid Venaison Shoot (an
  anime-only invention).

## 2. What 6.0.1 made

- **The moves (style/StyleMove)**:

  | slot | move | ticks | hits (tick: weight) | motion |
  |---|---|---|---|---|
  | M1 1 | Poitrine | 9 | 4: light | lunge 0.25 |
  | M1 2 | Épaule | 11 | 6: medium | lunge 0.2 |
  | M1 3 | Côtelette and Selle | 16 | 7, 11: medium | none |
  | M1 4 | Mouton Shot | 16 | 9: finisher | hop 0.3 / 0.22 up |
  | heavy | Collier Shoot | 18 | 8: finisher, launches | hop 0.35 / 0.32 up |
  | A | Gigot | 16 | 9: heavy, stuns | dash 2 to 6 |
  | B | Concassé | 28 | 20: finisher, quake | leap 0.85 up, slammed down on 18 |
  | C | Party Table Kick Course | 28 | 9, 12, 15, 18: medium; 21: heavy | hop 0.22 / 0.1 up |
  | V | Anti-Manner Kick Course | 20 | 9: finisher, launches | lunge 0.25 |
  | B (extra) | Diable Jambe: Premier Hachis | 28 | 12 to 18: light each tick; 19: finisher | hop 0.45 / 0.36 up, fire |

- **The clips (tools/style_anims.py black_leg)**: every blow's foot solved onto the cut it names on a standing opponent (chest 1.15,
  shoulder 1.3, ribs 1.05, back 0.95, face 1.25 to 1.5, neck through the jump, knees 0.42), checked on the rig (style/StyleRig) tick
  by tick. Côtelette's body orbits its planted left hand (the hand stays at the same spot from tick 4 to 12). Every whole turn (Mouton's
  yaw, Concassé's two flips, Party Table's three turns and walkover, Premier Hachis's two turns) is unwound by a constant beat at an
  equivalent angle, so no clip spins back as it fades. The aerial clips place the foot for the height the jump has reached on the hit
  tick (the entity's rise is y += v, v = (v - 0.08) * 0.98). The old clips (snap, hook, sweep, mutton, neck, flame, sky) were deleted,
  and the old Black Leg extras were taken out of extras().
- **First-person hand moves (style/HandMoves)**: one track per move on its clip's beats (POITRINE ... HACHIS); StyleTests keeps each on
  screen and smooth.
- **The strike finder (style/StyleShow.strikes, pick)**: the striking limb is the one whose end comes fastest, a limb reaching out counted
  above one drawn back; where nothing moved over the two ticks before (blows every tick, limbs in turn) it looks one tick back. A LEG is
  straight only if it extends as it goes (a leg swung round the hip at full length is a swing). Changed only: Concassé and Anti-Manner
  (now swings), Premier Hachis (legs, where it found the arm), Spotted Finger Pistol (the right hand's jabs, where it found the left
  hand drawing back).
- **The leg's fire swipe (blackleg/LegFire.arc)**: fitted to the clip (the kicking hip at the hit tick, seven foot points from 2.5
  ticks before to 0.5 after). The tilt is now the plane the path turns in (the summed cross products of the path round the hip), so a
  vertical kick or heel drop burns an upright half circle where the mean-offset fit laid it flat. A swing that would dip under
  LegFire.FLOOR (0.2 blocks) draws its ring in, then lifts it. The old sign bug in the short-flare branch is fixed.
- **Previews**: StylePreview now lifts the user by the move's carry (`lift`: hops, a leap and its slam), so aerial moves are judged
  at the height they strike. LegShots `bswipe:tick:MOVE[:blow][:h]` draws any blow's fire at its fitted hip.
- **Text**: the Black Leg style description names the kick course, Concassé and Party Table.

## 3. NEXT

1. **Redo Six Powers and Iron Fist from references, as Black Leg was.** HexB1tDev wants ALL abilities, M1s and M2s included, taken
   from ONE PIECE and done with care. Gather references with WebSearch (the CP9's Rokushiki: Shigan, Rankyaku, Soru, Geppo, Tekkai,
   Kami-e, Rokuogan, and their named variants such as Shigan "Oren", Rankyaku "Gaicho"; Garp's fist techniques for Iron Fist). Solve
   every blow onto its target on the rig (tools/preview/rig: LimbSolve, then RigCheck tick by tick), render with anim_preview from three
   sides and with StylePreview (the target and effects, the carry), judge, then ship one version per push.
2. **Questions still waiting on HexB1tDev** (next-ai-5.9.4.md section 2.3; the salvage chest's timer first) and the sound generator
   (next-ai-5.9.7.md section 3.6).
3. **Request-quoting comments**: 6.0.1 rewrote those in the fleet files it carried (Boarding, BoardingHook, BoardingHookItem,
   CannonballItem, Chart, CrateLoot, CrateSpearItem, CrewPosts, DeckGrid, DeckSolver, FigureheadItem, Figureheads, FittingKitItem,
   FleetShot, FleetSounds, FurnitureItem, Gunnery, HullAlerts, KitPick, LightCover, Mending, Prism, Refit, Sailing, SeaBattle,
   SeaFlags, Seats, ShipBlows, ShipLight, ShipPose, ShipType, ShipTypes, Shipwright, ShipwrightHammerItem, Shipyard, Stove) and in
   src/test DragonTests. More remain (`grep -rn -i "the owner" src patch tools build.py`): keep rewriting them as files are touched.
4. **The fleet**: keep testing crews and pets on every hull; check Moon Walk and Sky Walk on a deck (next-ai-6.0.0.md section 3.5).

## 4. The tools

As next-ai-6.0.0.md section 4, plus:
- `python3 tools/style_anims.py` regenerates every style clip and client/npc/StylePoses.
- StylePreview (tools/preview): `java -cp <classes>:<preview> StylePreview out.png BL_CONCASSE ... [--frames n --from t --to t --view deg
  --fp --haki]`; the user is now lifted by the move's carry in the third person.
- LegShots: `e:140:10:4.2:0:1.1:0.4|bswipe:21:BL_CONCASSE` (FxPreview), and `:blow` to pick a later blow.
- **tools/preview/rig** (package com.hexhaki.piece.style; compile against build/classes and the freshly compiled StylePoses):
  - `LimbSolve part body bend target [knee=x,y,z] [p=lo:hi r=lo:hi y=lo:hi]`: the leg() or arm() angles that put a limb's end on a
    point, given the body's channels. part rl, ll, ra or la; body `x,y,z,pitch,yaw,roll`; target `x,y,z` in the player's frame (x to
    the left, y up from the feet, z ahead). Reach is about 0.75 blocks from the hip (some 0.70 up); the error it prints says how far off.
  - `RigCheck clip [from to step]`: the feet, knee, hands, head, lowest corner, yaw and pitch per tick, to check every hit lands on
    its target and no foot sinks or floats.
  - `PoseEval body=.. ra=.. la=.. rl=.. ll=..`: the key points of one pose.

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
  - No black manga impact lines; no ground tracers; cutscenes in the third person.
- **Versions**: x.y.9 is followed by x.(y+1).0, one version per push.
- **Pushes**: a push is done only when GitHub's Build (and Release) runs end green. Run the full `python3 build.py` before every push.
  Build.yml cancels a running Build on the same branch when a new push lands: wait for the previous runs to finish before pushing.
- **Renders**: render and judge every visual change; never claim anything was tested in game.
- **Imu and Leopard**: gone for good.
- **Client-only code**: only in `client` packages.
- **Owner's files**: never altered in place.
- **Usage**: at 99% of the weekly usage, stop and write the handoff and the next prompt, and paste the whole prompt in the chat.
