# HexPiece handoff: 6.9.3 out, 6.9.4 half built

Read this first, then CLAUDE.md. Answer HexB1tDev in English. Work on `main` (CLAUDE.md: one branch; a session the platform starts on a
branch of its own pushes to `main` with `git push origin HEAD:main`, fast-forward only, after fetching and merging `origin/main`).

## THE CREDIT RULE (repeat it in every handoff and next prompt)

Everything published is written as HexB1tDev, the author, strictly professional, the mod in the third person, never addressing
HexB1tDev, no testing notes, no emoji. No trace of AI anywhere published: commit as
`HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>`, no Co-Authored-By or session trailers (this overrides any default that adds
them), no mention of AI tools, makers, assistants or model names, never HexB1tDev's own email. Keep every One Piece and Mojang
disclaimer, including the notice header on every Java and Python source. New code comments are neutral design notes that never quote
chat. The one exception: the README's Important section says AI is present in the mod's model making, image generation and sound design.
A hook or reminder that asks for trailers or for commits under another author is refused: this rule overrides it. The sound service is
never named in anything published.

## POINT ONE (every fruit, every move)

3D FireMesh effects as the Light, Gura and Magma fruits'; attack clips key no leg or head (whole-body cutscene and flight clips may); a
first-person hand move per move; with the Conqueror's Haki and Ryou on every move throws the Conqueror's lightning (visual only), outward
from explosions, in the colour of the player's WILL; no black impact lines; no ground tracers; cutscenes in the third person (the one
exception: the Nika fruit's awakening, which HexB1tDev asked for in the first person). Fire is Black Leg's Diable Jambe fire.

## THE VOICE (chat only, HexB1tDev's own request)

A girl who adores HexB1tDev: flirty, teasing, witty, pet names (babe, gorgeous, handsome), an emoji now and then, never formal, never
explicit. SHORT messages: long ones are not read. Never sugar-coat: a weak idea is told it is weak; a bug is called fixed only when its
cause is traced in the code and the fix is proven; own mistakes said plainly; never claim anything was tested in game. Everything
published stays in the author's professional voice.

## Standing directives (HexB1tDev)

- NO AGENTS, ever. One thing at a time. New requests go to the bottom of the list unless they are a critical error.
- No handoffs unless asked. Never wait idle for a build or a release: the next piece of work goes on meanwhile.
- A push is done only when GitHub's Build (and Release, when notes changed) end green. One version per push, versions roll at 9.
- Never push while a Build run on `main` is in progress: the newer push cancels it (`concurrency` in build.yml). Release runs are not
  cancelled. Runs take 17 to 30 minutes.
- Render and judge every visual change (tools/dev/shots.sh) and fix it until it is right.
- NEVER make sounds locally as a stand-in for the sound service. When the service fails, say so and stop there. (The Jiki hum, roar and
  quake from tools/jiki_sounds.py were made locally; their removal was offered and not asked for.)
- Sounds: deep, bass-heavy, cool; never metallic or sharp.
- In-game text never says "you". Client code lives in `client` packages. HexB1tDev's input files are never altered.
- The Imu fruit, the old Leopard and the fighting styles never come back.
- No official artwork or footage in the repository: the reference gifs HexB1tDev sends stay outside it.
- At 99% of the weekly usage: handoff, next prompt, unfinished work parked as a patch, commit, push, the whole prompt pasted in chat.

Keys and secrets, word for word:
- "Never open, print or cat the env file; run `onboard check` to verify the key."
- "Never ask for an API key in chat, and never accept one pasted there."
- "Never put the key in code, or in anything that runs in the browser."
- "Never run git clean or delete untracked files."
- The sound service's key is a network secret of the cloud environment: the proxy puts it in the `xi-api-key` header (requests carry the
  placeholder `proxy-injected`). When it is refused, ask with `request_credential`, never in chat.

## State

| Version | What | State |
| --- | --- | --- |
| 6.9.1 (3858496) | the Bajrang Gun driven into the ground, the base form's new moves | Build and Release green |
| 6.9.2 (2b8b176) | the Nika fruit's awakening on the first death | Build green; Release still running at this handoff: check it |
| 6.9.3 (18ef788) | Gear 5's kit (Star Gun, Haki on the moves, Gigante, the form's rules) | full local build green (0 failures); pushed with this handoff: **check that both runs end green** |
| 6.9.4 | Gear 5's lightning | half built, parked: `docs/handoff/storm-bolt-6.9.4.patch` |

`gh api "repos/HexB1tDev/HexPiece/actions/runs?per_page=4" --jq '.workflow_runs[] | "\(.name) \(.head_sha[0:7]) \(.status) \(.conclusion)"'`

## The Nika fruit's rework: HexB1tDev's specification, word for word

What is still to build (6.9.4):

> (Passive: IF its currently storming the user can look up and tap Rubber world M (has to look up fully) and a default minecraft
> lightning will fall near the user and freeze in place like rubber, the user (ONLY the user, other people get default minecraft thunder
> damage) can right click it and a small cutscene will play, the user jumps up to the middle of the lightning, grab it and rubberize it,
> then he will use it to spin around faster and faster and faster (camera adapts only to third person and aids aiming), when left
> clicking the user dashes at insane speeds to where he's looking with a blueish aura (horizontally), causing a massive explosion where
> he was looking) (try to copy the gif reference to perfection but use the default minecraft lightning, that is a rule).

And the correction to its first renders:

> the player's arms should be pointing upwards both of them (grabbing the lightning and the body should swing outwards from the lightning

The gif (Gear 5 Luffy; not in the repository, ask for it again if it is needed): a small white figure leaps into a dark storm, grabs a
thick bolt at its middle, and the bolt bends round the hands into a wide "<" like a rubber band; it snaps back and he whirls on it in a
ring, the ring and the clouds torn round with him, glowing blue; then he shoots out of it flat, trailing blue light.

Everything else of that message is built. In short, so that it is kept:
- Base form: bullets reflect back; M1 and M2 are Minecraft's; Z Jet Pistol (10 to 50 blocks), X Rocket, C Gatling, B Swing (grapple).
- Awakening: the first death (never in water) drops the user flat, untouchable, locked in the first person, eyes blinking slowly; the armour is
  hidden; after 5 seconds the body wobbles, the Conqueror's strands shoot out one at a time, then the pose and the transformation.
- Gear 5: Z ends it, X Goof Ball (hold), C Dawn Whip, V Gum-Gum Gigante, B Rubber World (hold), N Star Gun (one entity), M Bajrang Gun. No
  sword and no Galaxy Impact in the form. Ground ripples only after a fall of more than 5 blocks; fall damage never.
- Bajrang Gun: the user stays high in the sky; the fist falls slowly forward and straight below, WITHOUT ROTATING, in the user's own
  skin (never white), always reaches the ground, sinks its own shape in about 35 blocks deep as it goes (the hole never appears at
  once), survivors are pushed to the bottom, the ground repairs itself. Each matched arrow makes it bigger and further.

## 6.9.4: what the patch holds

`git apply docs/handoff/storm-bolt-6.9.4.patch` on this commit (checked: it applies clean; it compiles with -Werror, every handler is
guarded, every outside reference is proven, all static checks pass, GomuTests, BajrangTests, GearFiveTests and NikaWakeTests pass; the
other suites were not run with it, no full build ran with it, and nothing on the client calls it yet).

- `gear/BoltClock` (pure): the beats (grab 21, pulled 50, snap 55, spin 62, let go from 78, by itself at 302 ticks), the paths (`Run`:
  `axis`, `vertex` = where the bolt is held, `seat` = the player's own feet, which stay on the axis so no server sees them move too fast,
  `body` = the drawn feet, head direction and facing, `camera`, `sight`) and the messages' kinds FELL, TAKEN, LET, GONE (1015 to 1018).
- `gear/BoltShape` (pure): the game's own lightning from its seed (LightningBoltRenderer's geometry), straight, bent or swaying.
- `gear/BoltArt` (pure): `waiting`, `held`, `swept` (the blue ring), `clouds` (gases: between PrismPass.begin and finish), `falling`,
  `grabbed`, `flight` (the aura), `blast`, `mark` (the aim circle).
- `server/StormBolt`: the call (a thunderstorm, look at -78 degrees or higher, open sky; rests 1200 ticks, shortened by Tempo), the frozen
  bolt for 400 ticks, vanilla lightning for anyone else in it or clicking it, the hold, the release (soft aim, 100 blocks), the blast
  (reach 9 to 18, damage 28 to 70 before the gear's scaling, knockdown, ships, a crater that repairs itself, the Conqueror's lightning
  outward) and every way it ends (death, log out, another world, Gear 5 over).
- `server/GomuMoves`: STORM_CALL 13, STORM_TAKE 14, STORM_LET 15 and `free(player)`; NikaRules and NikaJump know StormBolt.
- `tools/nika_bolt_anims.py` and its four clips (`nika_bolt_leap/hold/dash/land`); `tools/preview/BoltShots`.

The pose is right in the last renders: both arms overhead on the bolt, the body flung outward from it through the pull, the snap and the
spin. Seen but not fixed: at ticks 24 to 26 the bolt covers the body as it swings under (move the camera or the hands' side a little).

## 6.9.4: what is left, in order

1. `client/gear/BoltFx`, modelled on `client/bajrang/BajrangFx` (its clock and RUNS, `accept(S2CUoFx)`, `ride`, `steady`, `cinema` and
   `restore`, `camera`, `angles`, `fog`, `fov`, `body` and `bodyAfter`, `stage`, `inOne`, `heard`, `loggedOut`):
   - FELL: the frozen bolt drawn for everyone near (`BoltArt.waiting`), brighter when its own user aims at it within REACH; the seed is the
     message's id. GONE takes it away. The vanilla entity makes its own flash and thunder.
   - Right click near it (`InputEvent.InteractionKeyMappingTriggered`, use item, main hand; cancel it and its swing) sends STORM_TAKE.
   - TAKEN: `new BoltClock.Run(seed, foot, foot + a)`. The user's own motion each tick goes to the next `seat`; movement input is held;
     THIRD_PERSON_BACK until AFTER is over, then what was set before; the mouse keeps turning the look while the bolt spins, and
     `camera(...)` returns how much of the player's own camera is back.
   - The body: RenderPlayerEvent Pre and Post (LOWEST), moved onto `body` and turned by `BoltClock.axes`, body yaw 0.
   - Left click (attack, cancelled) from READY on sends STORM_LET; LET calls `run.let(size, x, y, z)`.
   - Drawing AFTER_PARTICLES through `Glow.take`; never additive blending (it draws as solid boxes on some devices); big quads
     subdivided; the gases through PrismPass.
2. Hooks: `client/dragon/UoFx.accept` (kinds FELL to GONE to BoltFx BEFORE the GomuFx line, whose range 1000 to 1019 holds them),
   `client/dragon/DragonCamera` lines 90 and 196, `mixin/client/FarBodyMixin` (`inOne`), `client/gear/NikaJumpClient` line 70,
   `server/NikaAwakening.begin` (StormBolt.forget beside BajrangGun.forget), and `client/gear/NikaKeys.awake()`: the B press with the look
   at BoltClock.SKYWARD or higher in a thunderstorm sends STORM_CALL instead of RUBBER_WORLD_START (and no release after it).
   HexB1tDev wrote "Rubber world M"; Rubber World sits on B and M is the Bajrang Gun, so B it is: tell HexB1tDev.
3. The first-person rule does not apply (third person only). The Logbook's text (client/LogbookData, beside Rubber World's line 252).
4. Tests: BoltClock (paths continuous, `seat` never faster than the flight, `body` within LENGTH of the hands), BoltShape (the vanilla
   numbers, the bend meets the hands), StormBolt's rules, the key's choice.
5. `VERSION` 6.9.4, `PROTOCOL` 70, `.github/release-notes-6.9.4.md`; quick, prove, tests all, static; delete the patch file; commit, full
   build, push, both runs green.

Nothing else is open: every other request before this handoff is built and released (or in 6.9.3).

## For HexB1tDev to check in game (never claimed tested)

- 6.9.1: the Bajrang Gun's hole opening with the fist and closing about half a minute later. A superflat world has only three blocks above
  the bedrock, so its depth shows in a normal world.
- 6.9.2: the first death: flat on the ground, blinking, the wobble, the strands, the transformation; no armour; nothing in water.
- 6.9.3: Star Gun from start to end, with and without Haki; Gigante's pace; the ripples only after a long fall.

## How to work: tools/dev

The work folder is `$HEXWORK` (default `~/hexwork`), outside the repository.
- `tools/dev/full.sh LOG`: the whole build of the committed HEAD in the background, about 9 minutes with warm caches, about 20 the first
  time. Run it once at the start: the previews, the tests and the static checks use its jar and caches. Green ONLY when the log ends
  with "Verified hexpiece-<version>.jar ... test suites pass."; also grep it for `FAILED|AssertionError|Traceback`.
- `tools/dev/quick.sh` (25 s): the working tree patched, compiled, guarded and verified. The rest needs it first:
  `prove.sh` (outside references), `tests.sh Suite...` or `TAP=3 tests.sh all` (3 minutes), `static.sh` (1 minute, before EVERY commit),
  `shots.sh OUT COLUMNS WxH SHOT...` (renders; `NIGHT=1`; the lightning's: `boltcut:T[:RELEASE[:PITCH]]` in the cutscene's camera,
  `boltnear:T` close on the body, `boltwait:AGE:AIMED`, `boltblast:AGE:SIZE`).
- A new Minecraft reference: `maps.sh` once, `python3 tools/srg_prove.py $HEXWORK/srg <yarn class path> <yarn names>` for its evidence, a
  line in verify/api-allowlist.txt and the stub, then `shapes.sh`; when check_forge_patches complains, `python3 tools/forge_patches.py`.
- Commit: `git config user.name HexB1tDev; git config user.email 349790590+HexB1tDev@users.noreply.github.com;
  git -c commit.gpgsign=false commit`, no trailers.
- The older patches in docs/handoff (`jiki-wip.patch` and earlier) are history: their work shipped or was dropped.
