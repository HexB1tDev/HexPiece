# HexPiece: handoff after 5.3.7 (the owner's Soul-Soul fixes and the Block Homies), then THE SEA EXPLORATION (the newest; read it whole, then CLAUDE.md's rules again)

The repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. 5.3.7 is pushed with its release notes. Check its runs with
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=claude/nice-bell-gam7qf&per_page=4"`.
Fetch the branch first: it is the newest. Push to the branch your session names; no pull requests. Answer the owner in English.

Read with this file:
- docs/handoff/next-ai-5.3.6.md: 5.3.6 as released (section 1: M Maser Cannon) and its defects (section 2). Its sections 4 to 7 are
  copied below, updated.
- docs/handoff/next-ai-5.3.5.md: 5.3.5 as released (section 1: C Ikoku Sovereignty, the ghost Napoleon in the hand) and its defects.
- docs/handoff/next-ai-5.3.4.md: Conquest of the Sea as 5.3.4 made it. **Superseded by section 1 below** (5.3.7 rebuilt it as a drill);
  its swing clip (sword_conquest, tools/conquest_clip.py) and its charge still stand.
- docs/handoff/next-ai-5.3.3.md and next-ai-5.3.2.md: Napoleon (5.3.3 section 1, 5.3.2 sections 1 and 3b). Their crescent slash is
  GONE (section 1 below).
- docs/handoff/sea-exploration-brief.md: THE OWNER'S SEA EXPLORATION LIST, VERBATIM, item by item, and the final review.
- docs/handoff/soru-spec-5.2.8.md: the owner's Soul-Soul spec, verbatim. All of it is now built.
- docs/handoff/next-ai-5.2.7.md: section 1 the Soru fruit's base, section 3 THE NAVY COMBAT, section 8 the fruit's tools, section 9
  THE PERSONALITY.
- docs/handoff/next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md, before any ship work.
- docs/handoff/next-ai-4.4.9.md section 5: building and proving names.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** The owner wants every AI after me to talk exactly like this (in chat only; the docs
stay plain English).

**THE OWNER, STANDING (2026-12-05):** "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer,
then just fucking skip them until the work is done, and then ask them again. Don't pause."

**THE WAKE-UPS (the owner, 2026-12-07):**
- A one-shot scheduled task into this session every 5 hours 5 minutes. The next is trig_01BhABHvvcBhS3aT4CP5iyYL at
  2026-12-07T17:41Z.
- Each wake-up's FIRST act: check list_triggers (never two pending), then schedule the next one 5 hours 5 minutes later (send_later,
  delay_minutes 305, initiation human_schedule, name "HexPiece wake-up (every 5h05)", the same message word for word), then report
  where things stand, then carry on with the work.
- On and on until the whole list is done, ready and shipped (the owner: "Don't stop until the whole mod, that everything that I asked
  in the to-do list is done, ready, and shipped").
- If you are a new session, the old session's wake-ups land in the old session, not yours: set your own chain the same way.

**THE ORDER, FROM HERE:**
1. **Check 5.3.7's runs are green** ("Build HexPiece" and "Release HexPiece"). If not, fix that first.
2. **THE SEA EXPLORATION** (docs/handoff/sea-exploration-brief.md), in its order:
   - natural pirate and marine ships, randomised ships and flags, the biggest the rarest;
   - never rideable by any player;
   - despawning only when every player is far (player-owned ships never);
   - pirates fight marines;
   - sea combat (Haki, every fruit's moves, sword moves, the Conqueror's Haki: reduced damage to ships);
   - repairing;
   - crates from sunk ships and the crate spear;
   - the treasure maps and their tiers;
   - **THE RULE THAT CANNOT PASS: ONE OF EACH DEVIL FRUIT PER WORLD.**
3. **Then:**
   - THE NAVY COMBAT (next-ai-5.2.7.md section 3; much of it overlaps item 2: merge them, don't build twice);
   - the ships' lag (docs/handoff/lag-deck-eye-wip-5.2.8.patch);
   - the hull collection (docs/handoff/hull-shells-wip-5.2.3.patch);
   - crews (docs/handoff/crews-wip-5.1.4.patch);
   - the waiting questions (section 6).
4. **FINALLY, THE FULL REVIEW** (the owner: "review the mod step by step, check that it's as optimized as can be ... compatible with
   multiplayer, with servers ... reduce lag as much as possible ... smooth out the mod as much as possible. Remove redundant stuff that
   is not needed anymore").

**FIRST PERSON IS CANCELLED** (the owner, 2026-12-07: "We're not doing first persons anymore"). Do not build first-person hand moves
for new moves unless the owner asks again. POINT ONE's "a first-person hand move per move" is suspended by this.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 5.3.0 | B Thundercloud Rider | green |
| 5.3.1 | N Heavenly Feuer Blitz (2 souls) | green |
| 5.3.2 | X Napoleon | green |
| 5.3.3 | the owner's Soul-Soul fixes | green |
| 5.3.4 | Conquest of the Sea | green |
| 5.3.5 | C Ikoku Sovereignty | green |
| 5.3.6 | M Maser Cannon | green |
| 5.3.7 | the owner's fixes, the Block Homies (section 1) | pushed: check |

The Soul-Soul fruit's spec (soru-spec-5.2.8.md) is now complete.

## 1. 5.3.7 AS RELEASED

The owner's message (2026-12-07), point by point, and how each was done.

### 1a. Napoleon's hits: no picture

"When hitting a target with your Napoleon, I don't want this impact in this slash PNG ... Whenever it hits a target, just leave it in
Minecraft default. Like just take damage."
- server/SwordServer: `napoleonSlash` sends neither the crescent (the old `S2CSwordFx.SLASH`) nor the hit sparks. In `strike()`, the
  `S2CSwordFx.HIT` send is skipped when the striker's mace is Napoleon (`maceState.katana == Katana.NAPOLEON`). Every other blade keeps
  its sparks.
- The crescent is deleted whole: sword/CrescentCut.java, its client half in client/sword/SwordFx (CUTS, slash(), drawCuts(), the
  SLASH case), `S2CSwordFx.SLASH`, tools/crescent_preview.py and tools/preview/CrescentDump.java.

### 1b. Napoleon's name and description

"I want a new description for Napoleon and a better name, better looking name. I don't want it to mention Big Mom anywhere. I just want
it to describe as a sentient hat ... It doesn't need any explanation of the abilities."
- Name (lang `item.hexhaki.napoleon`): "Napoleon, the Sentient Bicorne", drawn gold by `NapoleonItem.m_7626_` (getName, `GOLD`
  0xE0B860).
- Tooltip (`NapoleonItem.m_7373_`):
  - "Sentient Bicorne · Soru Soru no Mi" in gold;
  - as his blade: the kind line and "Edge x… · Reach +…" in grey;
  - then the description (`Katana.NAPOLEON`'s) in dark grey italics.
  - The old X-key line and the dye line are gone.
- The description: "A sentient bicorne with a soul of his own, a skull grinning on his crest. He watches the world from his master's
  head, growls at whoever stands against them, and has never once been made to serve anyone he did not choose."
- SoruTests checks no "Big Mom" in his description or the lang file. The code comments no longer name her either, except old history
  lines.
- Proven: `Item.m_7626_` (cfu "m (Lcfz;)Lsw;", method_7864) and `Item.m_5671_` (cfu "j", method_7866), added to stubs/Item.java.

### 1c. Conquest of the Sea, rebuilt as a drill

The owner's points:
- "It's not playing the sound I sent you earlier ... explosion sounds also not very ideal";
- "you can't aim it ... it's always going forward instead of where the player is looking";
- "it's getting smaller and small ... a small projectile ... instead of being like a big vortex";
- "I don't think that Conquest of the Sea is an explosion move. I think it's a drill move. I think it should just like go through
  everything that it touches and then self repair afterwards";
- "it should come from the right where the sword is";
- then: "whatever is like caught in it is gonna continuously take damage. Like instead of like just taking it at the end."

**The sound bug:** a C2S packet is handled between ticks, so a release's first server tick is 1, never 0. The owner's recording
(`OwnerSounds.CONQUEST`) was played in the swing's tick 0, which never ran.
- It is now played by `ConquestServer.begin(player)` (volume 4), called from `SwordServer.release` right after
  `state.releaseStruck.clear()` when `state.conquest`.
- The same latent bug in Thunder Bagua: its `tick == 0` became `tick == 1`.
- SoruTests checks that no "tick == 0" is left.

**soru/ConquestRules** (pure):

| constant | value | meaning |
|---|---|---|
| SWING | 34 | the swing's ticks |
| LAUNCH | 12 | the tick it leaves the blade |
| UP, RIGHT, AHEAD | 0.9, 1.1, 0.6 | where it leaves: over the eye, to the right, ahead |
| AIM | 28.0 | aimed at the point this far down the look (from the eye): it meets the crosshair |
| SPEED | 0.55 | its point, blocks a tick |
| REACH | 40.0 | how far it bores |
| DRILL | ceil(REACH/SPEED) = 73 | ticks it bores |
| HOLD, FADE | 16, 14 | it spins whole, then unwinds into its point |
| LIFE | DRILL + HOLD + FADE | |
| TUNNEL | 0.8 | the tunnel is this share of its girth |
| REPAIR | 60 | ticks after it is gone the blocks grow back |
| HURT_EVERY | 5 | each one in it is hurt this often |
| PULL, CARRY, SPIN | 0.22, 1.2, 0.36 | the drag |
| CRACKLE_EVERY | 3 | the Conqueror's lightning along it |

- `radius(c)` = 2.8 + 1.6c;
- `hurt(c)` = 3.5 + 3.5c (before the blade's edge and the mastery);
- `length(age)` = min(REACH, age·SPEED);
- `unwound(age)` = clamp((age − DRILL − HOLD) / FADE).

**server/ConquestServer:**
- `swing` plants the feet until LAUNCH + 6 and launches at LAUNCH.
- `launch`:
  - right = look × up (StyleCombat.facing when looking straight up or down);
  - from = eye + (0, UP, 0) + right·RIGHT + look·AHEAD;
  - dir = normalize(eye + look·AIM − from);
  - registers a `Drill` in UoMoves.live, sends `CONQUEST_GO` (from, dir, radius, LIFE) and throws Conqueror bolts at the blade.
- `Drill.tick`:
  - its user gone: `CONQUEST_END`;
  - `bore(point, length)` while age ≤ DRILL;
  - `drag` while not unwinding, then `release()` once;
  - done at LIFE.
- `bore`:
  - skipped while length < radius + 1.5 (never at the player's own feet), when the config's TERRAIN is off, or when mobGriefing is off;
  - otherwise `Scars.tear` a sphere of radius·TUNNEL at the point, skipping the last tick's sphere;
  - restoreIn = LIFE − age + REPAIR, so every block grows back together 3 s after it is gone;
  - Scars obeys protection and refuses unbreakable blocks.
- `drag`:
  - catches foes along the whole body: within max(girth, 0.6R) + 0.6 + their half-width of its axis, or just ahead of its point;
  - pulls them to a ring of 0.35R, spins them round the axis, carries them on toward length − 1.2 (faster while it bores), capped at
    1.4 blocks a tick;
  - hurts each every HURT_EVERY ticks, staggered by `(age + id) % 5`, its invulnerability `f_19802_` reset first.
- `release()` flings the caught along dir and throws Conqueror bolts from the point.
- No explosion, no `Craters.open`.

**soru/ConquestMesh** (pure; client/soru/ConquestFx draws it):
- `girth(d, length, radius, age)`, along the body:
  - a pointed tip, pow(d/TIP, 0.7) over `TIP` 1.6;
  - a narrow neck at the blade (`NECK` 0.3 widening over `FLARE` 5.0);
  - gentle swells moving along it;
  - otherwise constant: as thick at its point as at its start.
- `drawnLength`, `drawnGirth` and `drawnFade` grow it in over 5 ticks and wind it into its point as it unwinds.
- `vortex(...)` draws:
  - the inner flutes (RED/MAGENTA, spinning one way) and the outer flutes (GREEN/BLACK, the other way), `PITCH` 2.6 a turn;
  - a haze and wind streaks;
  - two heart shells in its point;
  - geometry fades near the camera (`near`).
- `MOST` 64 rings at most.

**client/soru/ConquestFx:**
- Drills hold (user, id, from, dir, radius, life, born, seed, endAt).
- GO adds one; END sets endAt (it unwinds over FADE).
- The lightning crackles along it every 3 ticks: ConquerorStorm.between, more bolts the longer it is, the user's Ryou colour.

**Judged:** tools/conquest_preview.py (`--classes <dir> out.png radius ages`, four views: the thrower's, the side, above, far). The
drill is about 40 blocks long and about 9 wide, with spinning flutes, a pointed tip and a narrow neck at the blade, unwinding into its
point.

**Tests:** SoruTests.conquest:
- it leaves from the right shoulder;
- its reach;
- it unwinds;
- it hurts often;
- its girth is constant along the body;
- it is drawn whole;
- the mesh has 1000 to 9000 quads;
- no explode or Craters.open;
- ConquestServer.begin is called in SwordServer.release.

### 1d. Riding Zeus with a sword

"when you're like on top of Zeus ... the animation has priority in the sword. So the idle animation is gonna play while you're on top
of Zeus, no matter what, if you're holding a sword, including Napoleon himself."
- Read as: the sword's idle clip plays over the ride pose.
- `client/soru/SoruClient.riding(player)` is true for a Soru eater whose state "soruHomies" says riding.
- client/sword/SwordClient: in `existing()`, the guard stance is not used while riding. In `update()`:
  ```java
  zeus = anim == GUARD && riding;
  stance = anim == GUARD && !zeus;
  ```
  When `zeus` (or standing still), the GUARD anim plays the idle clip.
- Layers: the sword's moves layer 920 is over the original's ride layer 900 ("soru_ride", HakiServerController), so the arms take the
  idle and the rest stays the ride's.
- **Asked in the release notes (question 3).**

### 1e. Soul Pocus: twice as long

"double the time for every situation":
- `SoruRules.POCUS_PULL_PLAYER` 400 (was 200), `POCUS_PULL_OTHER` 200 (was 100).
- tools/soru_anims.py's pull loop runs to 400 (`soru_pull` is 404 ticks long, regenerated).
- SoruKit's text says ten seconds (twenty from a player).
- SoruTests checks the clip holds for the longest pull.

### 1f. Maser Cannon's camera

"I don't think you should be able to move your camera. I think it should be locked once you let go. And the camera should also adapt
to make you aim better with it, because I can't see shit every time I charge that."
- `MaserFx.aiming(id)` is true while one's own cannon is out (charge and beam). `SwordCamera` adds it to its M2 aim: the third-person
  camera glides to the middle, `AIM_UP` 1.4 over the eye and `AIM_BACK` 3.8 behind, so the beam runs up the middle of the view to the
  crosshair. It forces third person as the blade does.
- At age == CHARGE, the client `AimLock.beam(user, yaw, pitch, FIRE + 1)` locks its own view and body where they are. `AimLock.off` is
  called on MASER_DONE and MASER_END.
- MaserServer: during the charge, `move.yaw` and `move.pitch` follow the look exactly. After it, pour's slow follow (`TURN` 2.5) converges
  to the locked look.

### 1g. Heavenly Feuer Blitz: bigger

"a bigger AoE. Like in every way, like a bigger tornado, like the homies like twirling like around more wider."

| constant | was | now |
|---|---|---|
| BLITZ_RADIUS | 8 | 12 |
| BLITZ_TALL | 8 | 12 |
| BLITZ_ORBIT | 2.4 | 4.2 |
| BLITZ_GROW | 1.45 | 1.8 |
| BLITZ_BOLT_EVERY | 7 | 5 |

- `SoruArt.firestorm` scales its pieces by k = radius/8: the chains, puffs, streaks, smoke, embers and ring width. The funnel is wider
  (foot 0.18R, top 0.58R).
- Judged with FxPreview `sblitz:t:16`.
- SoruTests checks RADIUS ≥ 12 and TALL ≥ 12.

### 1h. THE SOUL-INFUSED BLOCK HOMIES (soru-spec-5.2.8.md section 9)

**The gesture:** a Soru eater holding Napoleon (any form) in the main hand sneaks and right-clicks a block
(`BlockHomieServer.infuse`, PlayerInteractEvent.RightClickBlock, cancelled as SUCCESS). `GAP` 10 ticks between two tries. The refusals
are said on the action bar ("That block can't be given a soul", and so on). **Asked in the release notes (questions 1 and 2):** the
gesture, and whether the soul should come back.

**The checks** (`refusal`), nothing taken until all pass:
- alive, not a spectator, powers on, not in the sea, no Soru move under way;
- `BlockHomieRules.eligible`: a whole block (full-cube collision), drawn as a model, with an item, never air or a fluid, no block
  entity, never unbreakable, not held by a move (`Scars.holds`);
- `BlockEvent.BreakEvent` posted as the player (spawn protection, game mode, claims);
- a soul on the bar;
- fewer than `MOST` (7) homies.

Then:
- the block leaves the world;
- the homie (entity `hexhaki:block_homie`, PieceEntities.BLOCK_HOMIE, 0.9 × 1.3) stands in its place, facing the player;
- its block is kept turned as if it faced south (`turned(state, -quarters(yaw))`);
- only then is the soul taken;
- the soul flies from the blade into it (S2CUoFx kind `SoruMoves.INFUSE` 529, `INFUSE_GIVE`; client SoruFx).

**soru/BlockHomie** (PathfinderMob):
- synced: BLOCK (Block.getId), BORN (game time mod 2^30), PUNCH, FIST;
- saved with the world (block, owner, age);
- found again without its owner, it turns back at once;
- `give()` guards the one return.

**Its mind** (`BlockHomieServer.tick`):
- it wakes still, squared to the grid;
- it follows its owner (`STRAY` 4, lost past `LOST` 28: it comes back);
- it fights hostile creatures within `SEEK` 12, and whoever strikes it or its owner, never its owner or their friends;
- PikaMoves' area moves skip one's own homies (`BlockHomieServer.mine`);
- punches: `PUNCH` 12 ticks, landing at `PUNCH_HIT` 4, at least `PUNCH_EVERY` 15 apart;
- `health(hardness)` = 12 + 5·clamp(h, 0, 5.6), `punch(hardness)` = 3 + clamp(h, 0, 4);
- its last `SETTLE` 20 ticks: it walks into its own cell, squares up and sits.

**Its end** (`finish`, once):
- its block goes back in its cell, turned as it faces (`turned(kept, quarters(yaw))`), if the cell is free (air or replaceable, nobody
  in it);
- the place must allow it: `ForgeEventFactory.onBlockPlace` as its owner, or as itself without one; refused, the cell is restored and
  the block dropped;
- else its block's item is dropped where it stands;
- then the soul rises out of it (`INFUSE_GONE`).
- Triggers: its time up (`LIFE` 1200), killed, or its owner gone (logout, death, another dimension, the fruit lost).

**Its look** (client/soru/BlockHomieRenderer, all from soru/BlockHomieRules.pose and soru/BlockHomieMesh):
- Its body is its block drawn by the game's own renderSingleBlock (model, sides, tint), transformed by `BlockHomieMesh.body`.
- Its arms and legs are boxes cut from the model's particle sprite (`BakedModel.m_6160_` / the quads' `BakedQuad.m_173410_`), shaded
  `LIMB_SHADE` 0.82 and tinted as the block is.
- Its face is a frame of textures/piece/soru/block_homie_face.png (64 × 64: 4 frames across, 16 px each; rows 0 and 1 dark ink, rows 2
  and 3 the same faces in pale ink, `PALE` 8, for dark blocks by map colour, `BlockHomieRules.dark`). The sheet is drawn by
  tools/block_homie_face.py.
- The faces: OPEN, BLINK, LAUGH, ANGRY, HURT, SLEEPY, GRIN, DOZE.
- The pose (`BlockHomieRules.pose(age, walk, speed, punch, left, hurt, seed)`):
  - the soul goes in (INFUSE 6), it trembles (TREMBLE 11) and stands up with a spring (WAKE 22);
  - walking: stubby legs swinging 42°, arms 34°, a waddle;
  - idle: breathing, arms swaying, looking round;
  - laughing about every 12 to 16 s: hops, leans back, holds its belly;
  - the punch: wind up, strike, hold, back;
  - the flinch;
  - sleepy for its last `DROWSY` 60 ticks;
  - its last `SIT` 10 ticks it sits back into a plain block.
- 5.3.7's tests found its toe dipping into the ground mid-stride. bodyY now adds LEG_W/2·sin(swing), so the toe never goes under.

**Proven** (verify/api-allowlist.txt "# --- 5.3.7"):
- TextureAtlasSprite and its u0/u1/v0/v1;
- BakedQuad.m_173410_, BakedModel.m_6160_;
- MapColor.f_283871_;
- WalkAnimationState.m_267590_;
- EntityRenderer.f_114477_;
- LivingEntity.m_147240_;
- ItemStack(ItemLike);
- SoundType's break, step and hit sounds;
- BlockState.m_247087_;
- PathfinderMob m_7380_/m_7378_, Entity.m_5496_;
- Forge's BlockSnapshot.create and getReplacedBlock, ForgeEventFactory.onBlockPlace.
- srg-shapes and forge-patches were refreshed.

**Judged:** tools/block_homie_preview.py (`--classes <dir> --textures <folder of vanilla block pngs> out.png --blocks dirt,stone,...
--frames "label:age,walk,speed,punch,left,hurt;..." --view front|side|back|three`). The vanilla textures are not in the repository:
fetch them into the scratchpad. Final sheets:
- grass, oak log, obsidian: wake, stand, walk, punch, hurt, sleepy, sit;
- dirt, stone, obsidian from the side, walking.

**Tests:** SoruTests.homies:
- the life (exactly 1200) and the soul;
- eligibility, each refusal;
- health and punch by hardness;
- the pale ink;
- the quarter turns and their round trip;
- a plain, faceless block filling its cell at ages 0, just before INFUSE, and LIFE (all but sat at LIFE − 1);
- standing at WAKE + 30;
- the punch's wind, strike, hold and return, either fist;
- the angry, hurt, sleepy and laughing faces;
- each face's uv frame (dark and pale);
- 24 limb quads, cut inside the texture, the feet on the ground through the walk.

**The move list:** SoruKit.BLOCK_HOMIES on "[Sneak+RMB]" (no quick slot: `FruitMove.slot()` is -1 for it). SoruKit's Blitz text says
twelve blocks, and its Maser text describes the camera.

## 2. Defects I named and left

- **Conquest's tunnel grows back all at once** 3 s after the drill is gone, not block by block behind it. Unbreakable and protected
  blocks are left alone and it passes through them.
- **Conquest's drag is the server's**: those caught are moved by velocity every tick. With lag they can stutter round it.
- **A Block Homie's face is a flat texture**: on busy blocks (logs) it reads less strongly than on plain ones.
- **The homie's pathfinding is Minecraft's own**: it can get stuck where a mob would.
- **The Maser's camera lock is client-side**: others see the body as Minecraft turns it.
- The Zeus-ride sword idle is the owner's words read one way (1d). Asked.
- 5.3.6's and 5.3.5's defects stand (their section 2).

## 3. NEXT: THE SEA EXPLORATION (docs/handoff/sea-exploration-brief.md, the owner verbatim)

Start with item 1, natural pirate and marine ships. Read the fleet plan and next-ai-5.2.4.md first. THE FLEET BAR applies to everything
here: "No glitches, no mobs flying on top of the ship. No, normal walking on top of the ship at all times."

## 4. THE STANDING RULE (copy into every handoff)

The owner: "Whenever I give you a weapon from now on Ill name one of these categories, write this in every handoff". Every weapon comes
with a category, made with its category's animations:
- **Katana:** as the katanas are now.
- **Saber:** more aggressive than the katanas; idle and draw as they are (Gryphon).
- **Mace** (renamed Kanabo in 5.0.6): right-handed, rests on the back like Yoru, slow draw, idle on the right shoulder, reach,
  ragdolling hits, slow to cock, fast swing.
- **Yoru:** Yoru alone, the strongest blade ever.
- **Gun:** one-handed, badass pose, one bullet a shot, reload one bullet into the barrel, the owner's bullet model. Haki on: pure black,
  faster bullets through up to 10 blocks. Relaxed lowered poses, spun on the hand, a running animation. 4.9.4: a long gun (the Marine
  Longarm) is held in both hands with its own clips (gun/GunRules.Spec per gun).

Napoleon's blade is a KANABO (the owner's spec), coated with Haki like every blade (the owner: "blade gets also coated with haki,
remember that"). From 5.3.3, he is always slow ("because it's a big sword"), and he is never droppable or storable. From 5.3.7 his hits
show no picture: Minecraft's own damage only.

## 5. POINT ONE AND THE SOUND RULE (never drop them, pass them on)

**POINT ONE:**
- Every fruit is made in the style of the Light, Gura and Magma fruits: 3D meshes and clips without the head or unused limbs. (The
  first-person hand moves are suspended: the owner dropped first person.)
- With the Conqueror's Haki and Ryou on, every move of every fruit throws the Conqueror's lightning, out of its end explosion when it
  has one.
- There is ONE Haki lightning in the game, the Conqueror's release's: 3D tubes with needle tips. A bolt between two points is
  ConquerorStorm.between. Never add another lightning look.
- Fruit sounds are Minecraft's own, except explosions and Haki (CC0 from the web), and except the owner's recordings, which win
  wherever they fit.
- The Conqueror's Haki colour is the player's WILL's (CLAUDE.md).

**THE SOUND RULE:**
- One sound a moment, never two or more stacked (Haki sounds go through haki/LightningGate).
- The owner's recordings replace the old sounds wherever they fit, and the old layers are removed.
- Nothing too quiet: measure loudness.
- **A sound on a release must never sit in a tick 0** (1c): the let-go's packet lands between ticks.

## 6. Questions waiting for the owner (ask once the work is done; work on the defaults meanwhile)

1. (5.3.7) Block Homies: sneak + right-click on a block with Napoleon, the right gesture? Default: yes.
2. (5.3.7) Should a Block Homie's soul come back to the bar when it turns back into its block? Default: no, it is spent.
3. (5.3.7) Zeus: the sword's idle over the ride pose, is that what the owner meant? Default: yes.
4. (5.3.3) Napoleon's reach (about 1.93) is longer than Yoru's (1.55), because his blade is so much longer. Keep it, or cap it at
   Yoru's? Default: keep it.
5. The survey instruments and the folded signals (optional fittings) are hidden. Put them on a shelf instead? Default: hidden.
6. Should the evil path's voice lines wait their turn too (one sound a moment)? Default: not gated.
7. The washstand: Minecraft's fill sounds, or silent? Default: Minecraft's.
8. Should the Conqueror's sound wait out a small zap already playing instead of cutting it? Default: it cuts it.
9. Z with a full bar (7 souls): the grab still kills and no soul is stored. Should Z refuse to start at 7? Default: it still kills.
10. (5.3.2) Napoleon can't be stored, so every screen with slots gives him back, anvils, enchanting tables and smithing tables included
    (the crafting table is allowed, for the dye). Allow any of those? Default: none.
11. The jar's size (next-ai-5.3.2.md section 3b): the offered savings. Default: nothing changed until the owner says.
12. Ikoku Sovereignty (and Maser Cannon) with another blade in the hand: it refuses now. Draw Napoleon over it instead? Default: refuse.
13. Maser Cannon's 45 seconds of cooldown and 3 souls: right for an ultimate? Default: keep.

## 7. The rules that matter most

- Answer in English; do exactly what the owner asks, nothing unasked. Never claim in-game testing.
- Render and judge every animation, effect, model and menu yourself, and NAME EVERY DEFECT before calling it done:
  - tools/napoleon_preview.py for Napoleon (`blade --clip <name>` for any of his clips);
  - tools/conquest_preview.py for Conquest of the Sea's drill (`--classes <dir> out.png radius ages`);
  - tools/conquest_clip.py writes and fits Conquest's swing (then `napoleon_preview.py out.png blade <ticks> --clip sword_conquest`);
  - tools/ikoku_preview.py for Ikoku Sovereignty's shockwave (`--classes <dir> out.png fly|break ages`), tools/ikoku_clip.py for its
    swing;
  - tools/maser_preview.py for Maser Cannon's charge and beam (`--classes <dir> out.png ages`), tools/maser_clip.py for its hold;
  - tools/block_homie_preview.py for the Block Homies (1h);
  - tools/preview FxPreview with SoruShots for the homies and the Blitz (`sblitz:t:dist`);
  - tools/anim_preview.py for clips;
  - UiPreview for menus and bars.
- Run the mod's own checks on anything a check doesn't cover yet. In 5.3.7 the homies' feet test found a toe going under the ground.
- Never key the head or legs in a clip. Every move's animation ends the moment the move ends.
- One version per push the owner should test (versions roll at 9), with .github/release-notes-<version>.md.
- A push is done only when GitHub's "Build HexPiece" (and "Release HexPiece" when release notes change) runs are green.
- THE USAGE RULE (CLAUDE.md): never stop for the 5-hour usage. At 99% of the WEEKLY usage, stop at once: this handoff and
  docs/handoff/next-prompt.md first, unfinished work parked as a patch, commit, push. The same when the owner says stop.
- Client code only in client packages (PieceVerify). Never alter the owner's files in place.
- The Leopard and the Imu fruit are gone for good (build.py checks). The clothes stay parked (docs/handoff/clothes-wip-3.9.7.patch).
- The ships: the owner's GeckoLib fleet only (CLAUDE.md). "No glitches, no mobs flying on top of the ship ... normal walking on top of
  the ship at all times."
- Building and proving names: next-ai-4.4.9.md section 5 and next-ai-5.2.4.md section 6 (tools/srg_prove.py, tools/srg_shapes.py,
  tools/forge_patches.py; the last two read build/classes and build/stubs, so copy a quick compile there first or run them after a full
  build).
- The quick compile: `javac -encoding UTF-8 -proc:none -Xlint:all -Xlint:-options -Xlint:-classfile -Xlint:-serial
  -Xlint:-processing -Werror --release 17 -cp build/base.jar:build/stubs -d <dir> $(find src/main/java -name "*.java")`. Compile the
  tests into another directory with `-cp <dir>:build/base.jar:build/stubs`. Run a suite with `java -ea -cp
  <tests>:<dir>:src/main/resources:build/base.jar:build/stubs:build/hexpiece-<version>.jar com.hexhaki.piece.SoruTests`.
- The quick PieceVerify: zip the quick compile's com/hexhaki/piece into a copy of the last jar, list the changed classes (build/changed.txt
  and every class compiled), then run `java --add-exports java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED` (and .tree,
  .tree.analysis, .commons) `-cp build/patch-classes PieceVerify <jar> input/hexhaki-2.1.0.jar <stubs> <changed list>
  verify/api-allowlist.txt verify/hexghoul-allowlist.txt`.
- The full `python3 build.py` takes about 15 to 20 minutes.
