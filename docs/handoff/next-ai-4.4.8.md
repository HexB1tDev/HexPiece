# HexPiece: handoff after 4.4.8 (the newest; read it whole, then CLAUDE.md's rules again)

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

Nothing of it was tested in game by anyone but the owner; never claim it was.

## 2. The owner's words this session (verbatim, in order; the full text of the first four is next-ai-3.8.1.md section 113)

1. "Fair warning It looks and feels good but I already spotted a few bugs, after riding a ship I cannot unmount it, the cannons should
   shoot forward from the barrel, not where the player is looking. THe whole goal of this ship mod, is to avoid as much lag as possible
   (something Valkirien skies unfortunatly fails at), I want to be able to edit the ship, bring animals and npcs without bugs/glitches
   like them falling through the ship or being teleported behind/forward up or down." (DONE: 4.4.4, 4.4.5)
2. The clash of two wills (bar shatter, lines by alignment, the winner's picture dark/edgy or friendly with a hand held out, then the
   bubble explodes stunning the loser, both posed; references input/clash/ClashReferences.zip). (DONE: 4.4.6)
3. "No longer to pick Ryou color at the start. (remove that menu)" (DONE: 4.4.8) and the Conqueror's will by questions (OPEN: 4.4.9,
   section 3 below) and the release (G) more epic (OPEN: 4.5.0, section 4).
4. "also the lord of the coast is far too big rn" (DONE: 4.4.7: SIZE 3.5 to 5; if they want it bigger or smaller it is one number,
   lord/LordRules.SIZE_LEAST/SIZE_MOST).
5. "I also want a cool free sound from the web of the moment of impact (big anime explosion) and during the struggle (lighting + strong
   wind)" (DONE in 4.4.6: tools/clash_sounds.py).
6. "I dont want the circle around the player looks bad" (of the cut-in's rays and halo round the picture: removed in 4.4.6, both looks).
7. "the line should not be over the head, the player pointing overules the lines" (the cut-in's band edges are drawn under the
   picture: 4.4.6).
8. "prompt and handoff when possible" (this file and docs/handoff/next-prompt.md).

## 3. NEXT: 4.4.9, the Conqueror's will (the owner, verbatim)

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

### 3a. Done and PARKED (not in the tree): `docs/handoff/will-wip-4.4.9.patch`

Apply it first: `git apply docs/handoff/will-wip-4.4.9.patch` (checked: applies cleanly on 4.4.8; with it the build passes, 20 suites,
WillTests 1378 checks). It holds:
- `haki/ConquerorWill` (pure enum): NONE, GOOD, STRENGTH, KING, ITSUMADE; each its HakiColour (null: the Itsumade's own), its RyouColour
  (GOOD RED_YELLOW, STRENGTH PINK_PURPLE, KING GOLD), a title ("The Will of a Protector", "The Will of Strength", "The Will of a King",
  "The Will of Domination"), a blurb, its deeds in words, five clash lines each; CHOSEN = {GOOD, STRENGTH, KING}; byCode (ordinal).
- `haki/HakiColour`: STRENGTH ("Purple and Pink": body 0x5A1AA8, rim and glow 0xFF4FC8) and KING ("Gold and Yellow": 3.6.0's, body
  0xC08410, rim and glow 0xFFE438) beside RED; `thick(rgb)` (any will's rim at any brightness) and `sameHue`. BoltMesh's thick glow
  and never-dimmed glow now for every will (thick), not only the red.
- `haki/RyouColour`: PINK_PURPLE ("Pink & Purple", band 0xFF4FC8, haze 0x9B3BFF), appended last (the saved codes stay).
- `haki/WillQuiz` (pure): 30 questions (One Piece flavoured), three answers each weighted to GOOD/STRENGTH/KING (3 points, or 2+1);
  a sitting asks ASKED = 10 drawn from its seed; each question's answers shuffled by seed (`order`), `picked(seed, k, shownCard)`,
  `result(seed, shown[])` (most points; a tie: the latest answer leaning to one of the tied; then GOOD, KING, STRENGTH), `points`.
- `WillTests` (new suite) and RyouTests updated (three HakiColour sets, eight Ryou colours).

### 3b. The rest of 4.4.9 (the plan; nothing of it written yet)

- **server/WillServer**: the stored will (ProfileServer root "Will", the ordinal); `will(player)`: ITSUMADE while the Itsumade fruit is
  eaten (RyouServer.itsumade), else the stored one. Every 40 ticks (RyouServer.playerTick already runs then): eaten now: root
  "WillItsu" true; not eaten but "WillItsu" was: clear it and the stored will ("the Itsumade's will has left you: your own is yours to
  find again") and open the questions; `HakiProgression.conquerorAwakened(player)` and will NONE and not eaten: open the questions
  (S2COpenWill(seed): a fresh seed kept in root "WillSeed"; if closed unanswered, open again after a minute). C2SWill(seed, shown[10]):
  the seed must be the kept one, awakened, not eaten, will NONE: will = WillQuiz.result; store it, RyouServer.chooseRyou(player,
  will.ryou), every client told (RyouServer.tell), a chat line with the will's title.
- **RyouServer.color(player)**: ITSU_COLOR when eaten, else 0xFF000000 | will.haki.rim (NONE and GOOD the red: HakiColour.CONQUEROR).
  **aura(player)**: ITSU_AURA when eaten; will.ryou's band; else the old chosen code's band; else 0. **ensure()** writes COLOR =
  color(player) (not always the red).
- **The questionnaire screen** (ui/WillView pure + client/WillScreen + previews in tools/preview/UiPreview or a new WillPreview): the
  same pirate parchment style as the start menu (ui/PirateUi). An opening page ("Your Conqueror's Haki has awakened. What kind of
  will do you carry?"), ten question pages (the question, three answer cards, progress pips, Back), the result page (the will's
  title in its colours, its blurb, a coated fist in its Ryou colour (4.4.8 deleted CreationView.fist: get it back from git, commit
  7b7bb64^ ui/CreationView.java), a sample of its lightning colours, what earns its mastery (will.deeds), "Accept"). Esc closes it (it
  opens again after a minute). RENDER AND JUDGE every page.
- **server/WillDeeds** (Conqueror's mastery by deeds: `HakiProgression.award(player, HakiType.CONQUEROR, amount, reasonKey,
  cooldownTicks)`, the original's own: it counts only once the Conqueror's Haki is awakened, keeps a cooldown per reason, announces rank
  ups; the original gives 1 a hit (cooldown 14 to 18), 3 to 6 for big moves). Proposed, by the will (the game has no NPC quest system
  and alignment changes only by command, so "quests from npcs" and "good deeds" are defined from what the game sees; say so in the
  release notes):
  - GOOD: felling a mob whose target (Mob.m_5448_) is someone else (a player, a villager, a townsperson, a child, the crew, a tamed
    animal): 4, cooldown 10 ("protecting his friends", "good deeds"); trading with a villager: 2, cooldown 40 ("helping people").
  - STRENGTH: killing a hostile (monster/Enemy): 2, cooldown 10; a strong foe (max health 60 or more): 6 + max health / 50 (at most 20),
    no cooldown; a player: 8.
  - KING: a new biome (kept per player): 5; a new 512-block region (kept, at most 2000): 3; an advancement with a display (not a recipe
    one): 4 ("finding meaning in the world, exploring"); placing a block: 1, cooldown 40 ("building"); trading with a villager: 2,
    cooldown 40 ("helping people"); hurting a player without killing them: 1, cooldown 30 (a kill gives nothing).
  - ITSUMADE: any kill: 1, cooldown 10 (a player 5); a townsperson or a Marine struck down: 3 ("subjugating people and towns"); a pirate
    (npc/SeaFighter of Faction.PIRATE, or a pirate player): 4; a ship's blocks broken (ShipEdit breaking, a cannonball of theirs hitting
    a ship: Cannonball.shooter in Cannonball.hit): 1 to 3.
  New events need proofs (Forge sources on GitHub raw: BlockEvent.EntityPlaceEvent, TradeWithVillagerEvent,
  AdvancementEvent.AdvancementEarnEvent; LivingDeathEvent and LivingDamageEvent are already proven/used).
- **The clash's lines by will** (the owner: "each color will have their own lines during clash"): S2CConquerorClash gets willA and
  willB (PROTOCOL 33); ClashFinale.line(will, alignment, id): the will's lines, the alignment's only when NONE. The picture's look stays
  by alignment (the owner's 4.4.6 word). The clash's colours already follow RyouServer.color.
- **Commands** (for the owner's testing): `/hexpiece will` (open the questions), `/hexpiece will set <good|strength|king>`,
  `/hexpiece will reset` (PieceCommands).
- **CLAUDE.md**: replace "RULE: the Conqueror's Haki colour" with the owner's new word: the colour is the will's, decided by the
  questions on unlocking (Good red with a pure black core and a red/yellow Ryou, Strength purple core and pink glow with a pink/purple
  Ryou, King gold core and yellow glow with a gold/yellow Ryou, the Itsumade's its own; the questions again when the Itsumade fruit is
  lost). Never a colour picked from a list. Update next-prompt.md's POINT ONE the same way.
- Release notes, a handoff section, the docs/images renders, push, green runs.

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
Haki colour: the red (pure black core) until 4.4.9 makes it the will's (section 3).

The Leopard and the Imu fruit are gone for good (build.py checks). The clothes stay parked (docs/handoff/clothes-wip-3.9.7.patch).
Client code only in `client` packages. Never alter the owner's input files. Every Conqueror clip keys the upper body only (the owner,
2.5.1). Versions roll over at 9 (after 4.4.9 comes 4.5.0; tools/next_version.py). One version per push for the owner to test; release
notes publish it. A push is done only when both runs are green. Write every new request of the owner verbatim into the handoff the
moment it arrives. Render and judge every visual, name every defect. Never claim in-game testing. At 98% weekly usage: handoff and
next-prompt first, commit, push, stop without checking CI.
