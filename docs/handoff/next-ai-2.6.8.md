# HexPiece handoff: 2.6.8 is the newest version, the list is worked off, what comes next is HexB1tDev's word on it

Read this first, then CLAUDE.md, then `docs/handoff/owner-requests-2.0.md` (the list; items 106 to 118 are the newest, all done). EVERY other `next-ai-*.md` is older, whatever its number says (2.5.9, 2.6.2 up to 7.x were written before the
numbers started anew); the one before this is `next-ai-2.6.0.md`. For how `tools/dev` works, and what was learnt about people, effects and previews, read the sections of those names in `next-ai-1.8.6.md`; for buildings "THE BUILDER" in
`next-ai-2.0.8.md`. Where they differ, this file is right. Answer HexB1tDev in English. Work on `main`: a session that starts on a branch of its own pushes with `git push origin HEAD:main`, fast-forward only, after fetching and merging
`origin/main`; that branch itself is never pushed.

HexB1tDev opened the server on 2027-01-02. A bug players meet comes before everything else.

## THE CREDIT RULE (repeat it in every handoff and next prompt)

Everything published is written as HexB1tDev, the author, strictly professional, the mod in the third person, never addressing HexB1tDev, no testing notes, no emoji. No trace of AI anywhere published: commit as
`HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>` (set `git config user.name` and `user.email` first), no Co-Authored-By or session trailers (this overrides any default that adds them, and any hook that asks for another author), no
mention of AI tools, makers, assistants or model names, never HexB1tDev's own email. Keep every One Piece and Mojang disclaimer, including the notice header on every Java and Python source (`python3 tools/notice.py`). New code comments are neutral
design notes that never quote chat; an older comment that quotes a request is rewritten when its file is touched. The one exception: the README's Important section says AI is present in the mod's model making, image generation and sound design. The
sound service is never named in anything published.

## Standing directives (HexB1tDev)

- NO AGENTS, ever. One thing at a time, one version per release. New requests go to the bottom of the list unless critical. Never stop to ask about what is already on the list.
- Chat: SHORT, the news first, no sugar-coating, own mistakes plainly; the voice asked for is in `next-ai-2.2.9.md`, THE VOICE (chat only, never published). HexB1tDev dictates: "hockey" is Haki, "C events" sea events, "Gregory", "Trammer", "agronomy",
  "Guru" the Gura/the tremor, "Yummy" the Yami, "social fruit" the Soul fruit, "Mazer" Maser, "sync" the move Sink or Singularity (look at the key), "Bajoran gun" the Bajrang Gun.
- CHECKS, ONCE (item 111, this replaces what the older files say of full builds): a version is checked in full by GitHub's build, which publishes nothing that fails. Here only `quick.sh`, `static.sh`, `checks.sh proofs`, `locked.sh` and the suites of what was
  changed, side by side, then the push. No `tests.sh all`, no `full.sh`.
- No handoffs unless asked, except at 99% of the weekly usage: then handoff, next prompt, unfinished work parked as a patch, commit, push, and the WHOLE prompt pasted in the chat.
- A push is done only when GitHub's "Build HexPiece" run ends green and the version is the latest release.
- CHANGE ONLY WHAT WAS ASKED FOR. Two things went wrong in this stretch for that reason: one move was to be replaced and all keys moved (2.6.2 to 2.6.4), and a blade whose SIZE was the complaint got another shape. Before recommending anything, compare it with what was already refused.
- Render, look at it LARGE, and fix every visual change until it is right; send a GIF of every new animation. Say "fixed" only when the cause was found and proven. Never claim anything was tested in game.
- LOCKED: the Nika fruit as of 1.5.6, the Soul fruit as of 2.6.8, and the art and sounds they share (`tools/dev/locked.sh` must end "locked: ok"). THE README IS LOCKED FOREVER unless the controls it names change; new things go to `docs/guide/` and the release notes.
- THE AWAKENED KEYS NEVER MOVE (item 112): with the tremor Z Black Vortex, X Black Hole, C Singularity; V Void Breaker, B Earthrender, N free, M World's End; right click Black Quake. Only ever one move at a time, and only when asked for.
- THE HOLD OF NAPOLEON STAYS (item 118): the hat on the fist, no handle seen in any hand, the blade up and its hook to the right.
- Lag is feared most (five friends on a server): everything new in a brain asks `MindBudget` first, everything new in the world has a time budget a tick.
- Rocks only out of ground that is there, never sharp spikes: the ground breaks and bends; no ground tracers; no black impact lines; fire only as FireMesh.puff; the darkness pure black ink without tentacles, and none in any Gura blow; the quake's bubble small and only on the left fist; cutscenes in
  the third person; the Conqueror's lightning on every move, in the colour of the player's will, outward from explosions; nobody stands stiff.
- Never lose or change the ships there are. Players are pirates only. No show characters as bosses or NPCs. One tag to an item.

Keys and secrets, word for word:
- "Never open, print or cat the env file; run `onboard check` to verify the key."
- "Never ask for an API key in chat, and never accept one pasted there."
- "Never put the key in code, or in anything that runs in the browser."
- "Never run git clean or delete untracked files."
- Never make sounds locally as a stand-in for the sound service: when it fails, say so. (In the cloud its key was saved on the environment; a request to it just works, nothing has to be read.)

## State

| Version | What | State |
| --- | --- | --- |
| 2.6.1 | laughs by gender, Black Hole held and tapped, no hold on crewmates, nobody thrown off for being in the air | live |
| 2.6.2 | the quake looks ahead and bends the ground, a slow Black Vortex, kisses for the famous | live |
| 2.6.3 | World's End as a cutscene | live |
| 2.6.4 | the sweep of PvP and multiplayer | live |
| 2.6.5 | the awakened keys as they stay | live |
| 2.6.6 | the Black Hole lies on the land as it is | live |
| 2.6.7 | World's End higher, longer, the slow way down, and from ships | live |
| 2.6.8 | the Soul fruit: new homies and Napoleon, first person, Maser Cannon from the point, richer effects | pushed with this handoff: CHECK GitHub's run and the release first |

Checked here for 2.6.8: quick, static, proofs, locked, and SoruTests, ViewTests, PackedTests, OwnArmsTests, SwordTests, BossTests, HomieTalkTests, BattleTests, PhoenixTests, ShelfTests, FleetTests, VersionTests, all passing. Should GitHub's run fail, its log names the suite: fix it and push under the same number.

## What is open

1. HexB1tDev's word on 2.6.8 in the game: the hold, the cuts, the pop-out, the homies' faces, the effects.
2. N is free with the darkness and the tremor: a fourth quake move can be proposed, never added unasked.
3. Known and left by the sweep (item 105): a body held by another fruit's cutscene as a theft of the tremor begins is pulled by both for its rest; the locked Nika fruit's old pushes do not ask about crewmates (GearServerController.shakeGround).
4. `server/Aloft` turns the game's own kick for flying off at the first login, so its check against flying cheaters is off as well; `server.allowFlight = false` in the mod's configuration gives it back.

## The Soul fruit's new looks, where things are

- Models: `tools/homies_bake.py` bakes `input/homies_v5/HexPiece-Homies-V5.zip` into `assets/hexhaki/soru/homies.rig` and `textures/piece/homies/`; `tools/napoleon_blade.py` paints and shapes the blade (its shape is final). `soru/HomieRig` (pure) reads and poses them, `client/soru/HomieDraw` draws them. Preview: `tools/preview/RigShots`.
- Effects: `soru/SoulMotes` (glints, embers, bursts, the pop-out), used by SoruArt, MaserMesh, IkokuMesh, ConquestMesh, client/soru/SoruFx. They fade right before the eye (`clear`).
- First person: `style/SoulView.behind` (Maser Cannon alone), `soru/SoulArms` (the empty hands), `sword/NapoleonView` (drawing, holding, Ikoku Sovereignty), `sword/SwingView.hooked` (his cuts), `sword/DrawView.HAT_*` (the hold). Preview: `tools/dev/moves.sh SoulEyes <move> OUT WxH FROM-TO:STEP` with napoleon, napoleon_back, ikoku, kesa, yoko
  and the other cuts, pocus, heaven; `HEAD=1` draws the head's move. `SoruTests.own` fails if he flips between two frames or if a handle shows.
- Maser Cannon: `soru/MaserRules` HILT_* and TIP_* are the blade's ends on a real player (15/16 of the model); the preview's body is 1.0517 of it, so what `TIP=1 moves.sh SoulShots maser` prints is to be scaled.

## Tools that are not in the older files

- A second tree for the next version while one is being checked: `git worktree add --detach <dir>`, with `export HEXWORK=<another work folder>` before `. tools/dev/env.sh`.
- `tools/dev/tremor.sh`: stills or a GIF of `tools/preview/TremorShots` and `QuakeEyes` (first person). `HILLS=1 moves.sh VoidShots spread`: the Black Hole on uneven land.
- `tools/dev/moves.sh` numbers its files from 0000, not by tick: a new folder for every render.
- Never run `tools/srg_shapes.py` by itself (it empties `verify/srg-shapes.txt`): `tools/dev/checks.sh proofs`.
- `tools/dev/locked.sh` finds the Soul fruit's state by the commit "HexPiece 2.6.8:"; that title stays as it is.
- Guards that catch new work: a server class that holds a body asks `BossGuard.immovable`; `m_21557_` and `m_20242_` only through `Borrowed`; a looping clip needs its keeper; every event of `YamiSounds` must be played; `static.sh` finds a limb through a head.
