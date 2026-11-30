# HexPiece: handoff after 4.4.9 (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf` (fetch it first, it is the newest; push there; no pull requests). Answer
the owner in English. This file is the state and the plan; `docs/handoff/next-ai-3.8.1.md` holds the full history (its sections 105 to
119 are this session's work in detail, 113 the owner's list verbatim). Older handoffs (3.7.6 and before) only when a section points to
them.

## 1. Where things stand

Every version this session is released and GREEN on GitHub ("Build HexPiece" and "Release HexPiece"):

| version | what | runs |
|---|---|---|
| 4.3.8 | buildable ships (helm, launch, sail, dock) | green |
| 4.3.9 to 4.4.3 | the owner's "still missing or wrong" list: dry hold, building/breaking/using blocks at sea, mobs and items aboard, sails and wind, cannons and cannonballs, explosion damage to ships | green |
| 4.4.4 | the owner's ship bugs: hold Shift to get off; cannons fire straight from the barrel; followers board beside their leader; no jumps when her blocks change; ramming | Build #356, Release #235 |
| 4.4.5 | ships drawn from a cached mesh (faces found once a change, hidden faces culled, light for fewer blocks): less lag | Build #357, Release #236 |
| 4.4.6 | the Conqueror's clash finished: posed while clashing, the bar shatters, the winner's cut-in (friendly or dark, their line), the bubble explodes on the loser; CC0 impact, wind, crackle and lightning sounds | Build #358, Release #237 |
| 4.4.7 | the Lord of the Coast smaller (63 to 90 blocks long, was 109 to 163) | Build #359, Release #238 |
| 4.4.8 | no Ryou colour menu at the start (three pages again) | Build #360, Release #239 |
| 4.4.9 | the Conqueror's will by questions (section 3) | pushed; see section 3d for the runs |

Nothing of it was tested in game by anyone but the owner; never claim it was.

## 2. The owner's words this session (verbatim, in order; the full text of the first four is next-ai-3.8.1.md section 113)

1. "Fair warning It looks and feels good but I already spotted a few bugs, after riding a ship I cannot unmount it, the cannons should
   shoot forward from the barrel, not where the player is looking. THe whole goal of this ship mod, is to avoid as much lag as possible
   (something Valkirien skies unfortunatly fails at), I want to be able to edit the ship, bring animals and npcs without bugs/glitches
   like them falling through the ship or being teleported behind/forward up or down." (DONE: 4.4.4, 4.4.5)
2. The clash of two wills (bar shatter, lines by alignment, the winner's picture dark/edgy or friendly with a hand held out, then the
   bubble explodes stunning the loser, both posed; references input/clash/ClashReferences.zip). (DONE: 4.4.6)
3. "No longer to pick Ryou color at the start. (remove that menu)" (DONE: 4.4.8) and the Conqueror's will by questions (DONE: 4.4.9,
   section 3 below) and the release (G) more epic (OPEN: 4.5.0, section 4).
4. "also the lord of the coast is far too big rn" (DONE: 4.4.7: SIZE 3.5 to 5; if they want it bigger or smaller it is one number,
   lord/LordRules.SIZE_LEAST/SIZE_MOST).
5. "I also want a cool free sound from the web of the moment of impact (big anime explosion) and during the struggle (lighting + strong
   wind)" (DONE in 4.4.6: tools/clash_sounds.py).
6. "I dont want the circle around the player looks bad" (of the cut-in's rays and halo round the picture: removed in 4.4.6, both looks).
7. "the line should not be over the head, the player pointing overules the lines" (the cut-in's band edges are drawn under the
   picture: 4.4.6).
8. "prompt and handoff when possible" (this file and docs/handoff/next-prompt.md).

## 3. DONE: 4.4.9, the Conqueror's will (the owner, verbatim)

"Also Conquerors Haki from now on will be randomized upon unlocking Conqueror's Haki, as soon as you unlock it a Menu will pop on the
screen with a few choices and a series of questions that determine the type of person and the color of Conqueror the player will be:

Choices:

Good Person: Current color, black and red, the player gains conqueror mastery points through doing good deeds, protecting his friends,
helping people.
(red/yellow ryou)

Purple core with pink glow (Pink/purple ryou): The user craves strength above all, killing hostiles, killing strong foes, quests from
npcs, killing players gives them mastery.

Gold  core / Yellow glow:  The user is determined to be king, the supreme king of all, finding meaning in the world, exploring,
building, helping people, fighting other players (without killing) gives them mastery.

(Gold/Yellow ryou)

Etsumade fruit: The user's will is enslavement and domination, while this fruit is active, the user gains mastery for killing,
subjugating people and towns, killing pirates and destroying ships.

(Ryou and haki stays how it is) (if the fruit is removed they get to repick the haki color in the same question menu).

Each haki color will be determined how they answer each question, make up tons of them and different choices equal different
conqueror's will (colors), each color will have their own lines during clash,"

### 3a. 4.4.9 as built (the parked core applied, then the rest of the plan)

- Pure: `haki/ConquerorWill` (NONE, GOOD "The Will of a Protector", STRENGTH, KING, ITSUMADE: its HakiColour, RyouColour, title, blurb,
  deeds in words, five clash lines), `haki/WillQuiz` (30 questions, a sitting of 10 drawn by seed, answers shuffled by seed, result by
  points, ties by the latest leaning answer), `haki/HakiColour` STRENGTH (body 0x5A1AA8, rim/glow 0xFF4FC8) and KING (0xC08410,
  0xFFE438) beside RED, `thick()` (every will's glow as thick as the red's in BoltMesh), `haki/RyouColour` PINK_PURPLE (last) and GOLD
  renamed "Gold & Yellow" (the owner's "Gold/Yellow ryou").
- `server/WillServer`: the will kept in the HexPiece root ("Will" ordinal; "WillItsu" the Itsumade eaten at the last check; "WillSeed"
  the sitting's seed). `will(player)` ITSUMADE while eaten, else `stored`. `check` every 40 ticks (RyouServer.playerTick, before
  ensure): eaten -> WillItsu; lost -> WillItsu and the stored will cleared ("The Itsumade's will has left you..."), the questions
  again; awakened (HakiProgression.conquerorAwakened) + set sail + no will + not eaten -> `ask` (S2COpenWill(seed), asked again 1200
  ticks later while unanswered; NEXT is in memory, cleared on login). `answered` (C2SWill): the kept seed, not eaten, no will yet,
  every answer 0..2, awakened or opened by command -> `set` (stored, RyouServer.ensure + retell, two chat lines: the will, its deeds).
- `server/RyouServer`: `color` = ITSU_COLOR while eaten, else the stored will's rim (NONE: the red); `aura` = ITSU_AURA, else the
  will's Ryou band, else 3.6.0's picked code, else 0; `ensure` writes color(player) (tells everyone when it changes).
- Client: `ui/WillView` (pure: INTRO, the 10 questions, RESULT; `at`, `click` -> NOTHING/REVEAL/ACCEPT; a pick answers and turns the
  page, the last waits for "Reveal my will"; no Back from the result), `client/WillScreen` (Enter next, Backspace back, 1/2/3 answer,
  Esc closes before the reveal), `client/PieceClient.openWill` (opened when no other screen is up; ignored if that sitting is open).
  `ui/CreationView.fist` restored from 7b7bb64^ (the Ryou's coated fist on the will's page). The storm-dark dusk sea, the parchment,
  "CONQUEROR'S HAKI"; the intro shows the three wills' Haki as spheres in their colours (core, rim, glow; no lightning drawn in menus).
- `server/WillDeeds` (HakiProgression.award(player, CONQUEROR, n, reason, cooldown); counts only once awakened): GOOD 4 (cd 10) for
  killing a Mob whose target is someone else alive (a Player, or anything not an Enemy), 2 (cd 40) a villager trade; STRENGTH a player
  8 (cd 100), max health >= 60: 6 + max/50 (<= 20), an Enemy or a SeaFighter 2 (cd 10); KING a new biome 5, a new 512-block land 3
  (<= 2000 kept), a shown advancement 4, a block placed 1 (cd 40), a villager trade 2 (cd 40), a blow on a player that does not kill 1
  (cd 30); ITSUMADE a player 5 (a pirate player 6), a SeaFighter pirate 4 / Marine 3, a Civilian 3, any other Mob 1 (cd 10), a ship's
  block broken by hand 1 (ShipEdit.finish) or a cannonball of theirs hitting a ship 2 (Cannonball.hit), cd 10. The original's own
  Conqueror awards (acoc_hit, king_kill, pressure_release...) still count. No NPC quests exist: "quests from npcs" earns nothing yet.
- The clash: S2CConquerorClash carries willA/willB (ConquerorClash, WillServer.will); the cut-in's line is
  `ClashFinale.line(will, alignment, id)` (the will's lines; NONE: the alignment's). The picture's look stays by alignment.
- Commands: `/hexpiece will` (the will cleared, the questions now, awakened or not), `/hexpiece will set good|strength|king`,
  `/hexpiece will reset`.
- PROTOCOL 33 (S2COpenWill 41, C2SWill 42). New proofs (verify/api-allowlist.txt 4.4.9 block): PlayerEvent (class), TradeWithVillagerEvent,
  AdvancementEvent(+$AdvancementEarnEvent, getAdvancement), Advancement.m_138320_ getDisplay, DisplayInfo, BlockEvent$EntityPlaceEvent
  (+getEntity); srg-shapes gained getDisplay, getBiome, unwrapKey. Stubs for each.
- Tests: WillTests 1591 checks (the view's flow: no answer skipped, Back keeps the answer, Reveal gives WillQuiz.result, no Back from
  the result; each will's own clash lines, never shared); RyouTests (Gold & Yellow).
- Renders judged: docs/images/will-intro-4.4.9.png, will-question-4.4.9.png, will-results-4.4.9.png (the three wills' pages),
  will-lightning-4.4.9.png (tools/preview/HakiColourShots: the release and a blast in RED, STRENGTH, KING: the same tubes and needle
  tips; the King's yellow glow shows less against a bright sky than the red). All 30 questions were rendered on their page: each fits
  on one line. `java ... UiPreview <out> will` renders the will pages.
- CLAUDE.md's colour rule now says the will's colour (the owner's 4.4.9 word).
- NOT seen in game (only the owner can).

### 3d. 4.4.9's runs
- (fill in: Build and Release run numbers once green)

## 4. Then 4.5.0: the Conqueror's release (G) (the owner, verbatim)

"I also want the conquerors haki release (g) to be even more epic, dont let the player be able to move while doing this move , and make
it dramaticly more epic. lightning zig zagging more, going faster and more raging overall,"

Where: server/ConquerorRelease (the release, its Release record, visual(), apply()), haki/ConquerorStorm and ConquerorBolts (the
release's lightning: the ONE Haki lightning, 3D tubes with needle tips; never a new lightning look, never a ring the owner did not ask
for), client/haki/HakiStorm/HakiBolts. Hold the player still while it plays (as ConquerorClash.hold does: back to the spot, motion
zeroed) for the release's length; more zig-zag (Jag/LightningPaths kinks), faster strike speed, more of them, raging (re-strikes).
tools/lightning_preview.py renders it: judge GIFs.

## 5. This session's tools and how-tos

- Previews compile against the built jar: `javac -nowarn -cp build/classes:build/hexpiece-<v>.jar -sourcepath tools/preview -d
  build/preview tools/preview/<X>.java`, run `java -cp build/preview:build/classes:build/hexpiece-<v>.jar <X> <out>`. New this session:
  ClashShatterPreview (the bar shattering), CutInPreview (the cut-in, a stand-in figure from tools/anim.py), ClashFinalePreview (the
  swelling bubble and the explosion), lord_preview.py at the Lords' sizes, tools/block_model_view.py, ship_helm_model.py,
  ship_cannon_model.py, cannonball_icon.py.
- Poses: tools/conqueror_anims.py writes every Conqueror clip (the clash, the will clips, the overwhelmed one); render with
  tools/anim_preview.py.
- Sounds from the web: CC0 only, from Freesound (tools/web_sounds.py checks the licence). This cloud session started on the "Default"
  environment, which blocks freesound.org; the owner's "HexPiece" environment allows freesound.org, cdn.freesound.org, opengameart.org,
  kenney.nl and others: start sessions on it (this one was moved to it with the environment tools). Choose by spectrogram
  (`ffmpeg -lavfi showspectrumpic`) and say you could not listen.
- Proving Minecraft names: maps in the scratchpad (gone with it): MCPConfig joined.tsrg
  (raw.githubusercontent.com/MinecraftForge/MCPConfig/master/versions/release/1.20.1/joined.tsrg) and FabricMC intermediary
  (raw.githubusercontent.com/FabricMC/intermediary/master/mappings/1.20.1.tiny, saved as inter.tiny); `python3 tools/srg_prove.py <maps>
  <yarn class path> <yarn member>...` (fetches yarn files itself); Forge's own classes and patches from
  raw.githubusercontent.com/MinecraftForge/MinecraftForge/1.20.1/...; after new references `python3 tools/srg_shapes.py
  <maps>/joined.tsrg`. A call through a subclass needs its own allowlist line with that owner.
- CI: after each push wait for both runs (`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=2"`).

## 6. The standing rules (copy them into every handoff)

THE STANDING RULE (the owner: "Whenever I give you a weapon from now on Ill name one of these categories, write this in every
handoff"): every weapon comes with a category, made with its category's animations: Katana (as the katanas are now), Saber (more
aggressive than the katanas; idle and draw as they are: Gryphon), Mace (right-handed, rests on the back like Yoru, slow draw, idle on
the right shoulder, reach, ragdolling hits, slow to cock, fast swing), Yoru (Yoru alone, the strongest blade ever), Gun (one-handed,
badass pose, one bullet a shot, reload one bullet into the barrel, the owner's bullet model, Haki on: pure black faster bullets through
up to 10 blocks, relaxed lowered poses, spun on the hand, a running animation).

POINT ONE (never drop it): every fruit in the style of the Light, Gura and Magma fruits (3D meshes, clips without the head or unused
limbs, a first-person hand move per move); with the Conqueror's Haki and Ryou on every move of every fruit throws the Conqueror's
lightning, out of its end explosion when it has one; ONE Haki lightning in the game, the Conqueror's release's (3D tubes with needle
tips): a bolt between two points is ConquerorStorm.between. Never another lightning look, never a ring the owner did not ask for. Fruit
sounds are Minecraft's own, except explosions and Haki. The Itsumade's Haki is its own (vivid blue into teal-green). The Conqueror's
Haki colour: the player's will's (section 3; CLAUDE.md): Good red with a pure black core, Strength purple and pink, King gold and
yellow, the Itsumade's its own; the red before a will is found.

The Leopard and the Imu fruit are gone for good (build.py checks). The clothes stay parked (docs/handoff/clothes-wip-3.9.7.patch).
Client code only in `client` packages. Never alter the owner's input files. Every Conqueror clip keys the upper body only (the owner,
2.5.1). Versions roll over at 9 (after 4.4.9 comes 4.5.0; tools/next_version.py). One version per push for the owner to test; release
notes publish it. A push is done only when both runs are green. Write every new request of the owner verbatim into the handoff the
moment it arrives. Render and judge every visual, name every defect. Never claim in-game testing. At 98% weekly usage: handoff and
next-prompt first, commit, push, stop without checking CI.
