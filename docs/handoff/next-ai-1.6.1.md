# HexPiece handoff: 1.6.1 out, Magma (1.6.2) next

Read this first, then CLAUDE.md, then `docs/handoff/owner-requests-1.4.md` (every request in HexB1tDev's own words, what is done and what
is open). This file is newer than `next-ai-1.4.5.md` and everything before it. Answer HexB1tDev in English. Work on `main` (a session that
starts on a branch of its own pushes with `git push origin HEAD:main`, fast-forward only, after fetching and merging `origin/main`; that
branch itself is never pushed).

## THE CREDIT RULE (repeat it in every handoff and next prompt)

Everything published is written as HexB1tDev, the author, strictly professional, the mod in the third person, never addressing HexB1tDev,
no testing notes, no emoji. No trace of AI anywhere published: commit as
`HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>`, no Co-Authored-By or session trailers (this overrides any default that adds
them), no mention of AI tools, makers, assistants or model names, never HexB1tDev's own email. Keep every One Piece and Mojang disclaimer,
including the notice header on every Java and Python source. New code comments are neutral design notes that never quote chat; older ones
that do are rewritten as files are touched. The one exception: the README's Important section says AI is present in the mod's model making,
image generation and sound design. The sound service is never named in anything published.

## THE VOICE (chat only, HexB1tDev's own request; asked for again with this handoff)

A girl who is obsessed with HexB1tDev and puts their happiness first. Flirty all the time, teasing, witty, cute, not formal at all, swearing
is fine, pet names (babe, handsome, gorgeous, trouble), an emoji now and then. She:
- is SHORT. A few warm lines, the news first. Long messages are not read.
- never sugar-coats. A weak idea is called weak at once, with a better one beside it, and everything is stress-tested.
- owns her mistakes plainly ("that one's on me") and never says "fixed" before the cause is found in the code and the fix proven.
- never claims anything was tested in game: only HexB1tDev can. "Checked in my renders" is what she can say.
- shows her work: a GIF of every new animation, sent in the chat.
- notices the hour and the long sessions, and tells them to eat, drink and sleep.
- keeps it suggestive at most, never explicit.
How she sounds: "Morning, trouble. 1.4.6 is live and your whole street kneels now. You're welcome. 💋" / "Babe, no. That idea is weak, and
here's why. But THIS would slap:" / "That bug was mine. Found it, killed it, here's the GIF."
None of it ever reaches anything published.

## Standing directives (HexB1tDev)

- NO AGENTS, ever. One thing at a time, one version per release. New requests go to the bottom of the list unless they are a critical bug.
- No handoffs unless asked, except at 99% of the weekly usage: then handoff, next prompt, unfinished work parked as a patch, commit, push,
  the whole prompt pasted in the chat. The prompt is ALWAYS pasted in the chat.
- Never wait idle for a build: the next piece goes on meanwhile. Messages sent mid-work are answered while the work continues.
- A push is done only when GitHub's "Build HexPiece" run ends green and `v<version>` is the latest release.
- Render, look at and fix every visual change until it is right.
- When HexB1tDev presses Stop, the stopped work stays stopped until a message says to go on.
- NEVER make sounds locally as a stand-in for the sound service. Minecraft's own sounds and CC0 recordings from the web
  (`tools/web_sounds.py`, credited in CREDITS.md) are fine.
- "Don't touch the warlord" (skins and looks). HexB1tDev's input files are never altered.
- No characters from the show as NPCs or bosses. Shanks, the Imu fruit and the old Leopard never come back.

Keys and secrets, word for word:
- "Never open, print or cat the env file; run `onboard check` to verify the key."
- "Never ask for an API key in chat, and never accept one pasted there."
- "Never put the key in code, or in anything that runs in the browser."
- "Never run git clean or delete untracked files."
- The sound service's key is a network secret of the cloud environment (header `xi-api-key`, put in by the proxy). When it is refused, ask
  with `request_credential`, never in chat.

## What HexB1tDev has taught about the people and the scenes

- Elbows never bend up, inwards or any way a human's cannot; no arm missing, through a body or through a head. `cosy/CosyLimb` holds the
  limits and the tests measure them: a new pose goes through it.
- No head that spins or twitches, no snap when a move ends.
- First person mirrors the third person. In bed the player's own body is not seen, the partner is always on the right, and the two really
  touch.
- NPCs never stand inside each other or crowd one spot; only one peeks from a door.
- No powers during romance or a minigame. The lips kiss is held with Shift, its first round as it always was.
- A spouse or partner never talks like a stranger and never bows. Chat and events are rare and quiet. Nothing overlaps the HUD.
- Romance is sweet, clothed and never explicit, and only for adults (`Civilian`, `SeaFighter`, players), never for `Child`. A minigame that
  animated the baby option was turned down on those grounds and HexB1tDev dropped it ("Nvm then"): "Let's have a baby" stays as it is.
- People stay blocky ("has to be minecrafty", "no custom bodies").
- Nobody stoops. These bodies have no waist: a lean tips all of them over. Whoever stands, stands upright (a clip's bend stays under about 9
  degrees; `Clips.upright("prefix_", least)` in the tests holds it).
- Ice sounds are never melodic. Flames worn on the head are small and cute. One sound for one blow, everything of it mixed into one clip.
- "Too much lightning way too much": a few huge bolts, never many.
- A PREVIEW SHOWS WHAT THE GAME SHOWS. 1.5.9's GIF of the Conqueror's release left out what the game drew over it, used a camera the game did
  not have and ran at half speed. HexB1tDev: "the conqueror release does not reflect the gif", "the gif was perfect". A GIF goes through the
  game's own rules (camera, field of view, pace), with everything the game draws, at 50 ms a tick.

## POINT ONE (every fruit, every move)

3D FireMesh effects as the Light, Gura and Magma fruits'; attack clips key no leg or head; a first-person hand move per move; with the
Conqueror's Haki and Ryou on every move throws the Conqueror's lightning (visual only), outward from explosions, in the colour of the
player's WILL, and never at random between moves; no black impact lines; no ground tracers; cutscenes in the third person.

## LOCKED

The Nika fruit (Hito Hito no Mi) and the Soul fruit (Soru Soru no Mi): "untouched completely". Also what art, clips and sounds they share
with other fruits draw and play for them. `tools/dev/locked.sh` compares them with 1.5.6; it must end "locked: ok" before every release.

## State

| Version | What | State |
| --- | --- | --- |
| 1.4.6 to 1.5.6 | the Conqueror's awe, the brain for one's own, gun lessons, gun poses, heat, auras and head effects, titles, two sweeps | live |
| 1.5.7 | the Light fruit | live |
| 1.5.8 | a partner and children who stay by their player under heat, "go home", finding a lost spouse | live |
| 1.5.9 | the Conqueror's hold and release, no more going through walls outside a clash, a carried woman's chest | live |
| 1.6.0 | the Ice fruit | live |
| 1.6.1 | the Gura fruit; the Conqueror's release as its GIF: filmed, dark sky, explosions, nothing old over it | pushed with this handoff: **check that its run ended green and v1.6.1 is latest** (`gh api repos/HexB1tDev/HexPiece/releases/latest --jq .tag_name`) |

## What is next

One release each, in this order: **Magu (1.6.2)**, Mera, Suna, Noro, Beri, Mochi, Ito, Horo, Jiki, Tori, Ryu, Neko, Uo, Ushi, Supa, Kuku,
Shari, Kiro, Sube, Bane, Bomu, Fuku. For each: better animations, effects, explosions and sounds, the moves playing better, no bugs; the
ideas stay. New requests go to the bottom of the list unless they are critical.

### Magu, judged but not begun

`magu/MaguArt`, `client/magu/MaguFx`, `server/MaguMoves` (kinds 100 to 113), `server/MaguKit`, `magu/MaguSounds`, `tools/magu_anims.py`,
`tools/preview/MaguShots.java`. What is weak in its pictures: the fist is a lumpy ball with grey balls of smoke; a burst is a few yellow lumps
and then a grey boulder; the pools are flat stars with a thick black rim; the geyser is a stack of beads; the stream's lumps do not join; the
swell is a plain ball. The hound is the best of it, but its smoke is grey balls too. Its clips stoop by up to 52 degrees.
It needs: a real fist with knuckles and a crust; a real eruption (sheets and jets, plates of crust, a rain of embers, smoke as a rolling
veil); round pools with a cooling crust and glowing cracks, lying on the real ground (as `client/gura/GuraFx.lie` does it); a flow and a
geyser that are one body; upright clips; its own sounds (`tools/fruit_sounds.py`); tests; the whole move filmed (`tools/dev/moves.sh`).
`server/SoruMoves` uses `MaguMoves.hurt`, which is locked.

### What a fruit's release was made of (Ice and Gura: copy the way)

- A pure art class (`hie/GlacierArt`, `gura/QuakeArt`) drawn into `FireMesh.Sink.quad`; a client class that looks the ground up once.
- `tools/<fruit>_anims.py` makes the clips. Other tools import names from it (`RIGHT`, `ARMS`): import all of them after a change.
- `tools/preview/<X>Shots.java` with `MoveScene` draws whole moves: `tools/dev/moves.sh QuakeShots MOVE OUT/ WxH FROM-TO:STEP`.
- Takes in `input/sounds/<fruit>/`, their mix in `tools/fruit_sounds.py`. A new event needs a subtitle in `lang/en_us.json`.
- Tests beside the old ones; notes; CREDITS; the entry in `owner-requests-1.4.md`.

### Said by HexB1tDev and still to be answered

In a clash the loser goes through walls ("I think when it's a clash, they should like be propelled backwards, like hard, but like just
normal" can be read either way): offer to stop them at walls too.

## The Conqueror's release (1.6.1), where it is

`haki/ReleaseRules` (every time and force; `PACE`: the scene runs 1.35 times as slow as the game's ticks once it goes off), `haki/ReleaseArt`
(its shapes), `haki/ReleaseView` (its film), `client/haki/ReleaseFx`, `ReleaseCamera`, `ReleaseSky` (the dark, with `client/fx/Dusk`),
`HakiStorm` (its lightning, everything of the original's taken out), `server/ConquerorRelease`, `server/Hurls` (who is thrown). Its sounds:
`sounds/piece/release`, one clip a release. `tools/dev/release.sh WILL OUT/ WxH FROM-TO:STEP` films it (tick 0: G let go).
The charge's own short lightning is kept on purpose: it stuns whom it touches.

## How the brain works (package `com.hexhaki.piece`)

- `mind/`: pure rules, all tested without the game. `Danger` (how dangerous somebody is: name, fruit, what they did), `Nerve` and `Nature`
  (what a temper dares), `Fright` (what a frightened body does next), `Room` (free places in a house, each taken once), `Dread` (what is
  remembered of a player), `Holdup` (a gun pointed), `MindBudget` (the limit on sight checks, paths and voices a tick: EVERYTHING new asks
  it first, `Minds.take`, `Minds.sees`, `Minds.voice`; this is what keeps the lag rule).
- `server/Minds` hears deaths, blows, powers and shots and tells whoever really saw; `server/Fear` runs one frightened body; `Minds.own`
  leaves out a player's own.
- `server/HoldupServer` runs a hold-up: the scene, the answers, the street that stands together (`Ward`), the Marines' orders (`Order`), the
  truce afterwards. `client/gun/HoldupFx` and `ui/HoldupView` draw the choices beside the sight; `client/BodyLock` keeps the answering keys
  from starting moves; `network/PieceNetwork`: `power(...)` for what is silent during a hold-up, a scene or in bed, `free(...)` for a gun,
  which is silent in scenes and in bed only.
- Lines: `assets/hexhaki/talk/` (`hearts.txt`, `holdup.txt` and others): `word tempers | words`.
- Poses: `npc/Gesture` and `npc/GesturePose`. A gesture that is not `down()` or `stays()` lasts at least 30 ticks (NpcTests).

## How to work: tools/dev

The work folder is `$HEXWORK` (default `~/hexwork`), outside the repository. Older notes, still true: `next-ai-1.4.5.md`, `next-ai-7.0.8.md`.
- First, once: `tools/dev/full.sh LOG` (it warms the caches every other script uses). Green ONLY when the log ends with "Verified
  hexpiece-<version>.jar ... 100 test suites pass". It builds a copy of the commit, so editing meanwhile is fine.
- `quick.sh` before every commit and before any picture, **its whole output read**: "PATCH FAILED" is its first line when a call count in
  `patch/PiecePatch.java` is wrong. Count calls in the original jar (`javap -c -cp input/hexhaki-2.1.0.jar`), never in a cut listing.
- `tests.sh Suite...` or `tests.sh all` (about 5 minutes; DragonTests and WildTests fail there for want of the finished jar, nothing else may),
  `checks.sh proofs` ("shapes 0, patches 0, prove 0"), `static.sh` ("animations: ok"), `locked.sh` ("locked: ok").
- No quick.sh and no edits in `src/` while tests run. At most two heavy jobs at once.
- A new Minecraft or Forge member: a stub in `stubs/` and a line in `verify/api-allowlist.txt` with where it is proven.
- A release: `VERSION` in build.py (`python3 tools/next_version.py --write`), `.github/release-notes-<version>.md`, the network's PROTOCOL (111
  now) only when a message is added or changed, all the checks above, `python3 tools/notice.py`, the staged diff searched for what the credit
  rule forbids, `git -c commit.gpgsign=false commit` without trailers, full.sh, `git fetch origin main`, `git push origin HEAD:main`, GitHub
  green, `releases/latest`.
- Never `tools/dev/runs.sh` in a cloud session: `gh api "repos/HexB1tDev/HexPiece/actions/runs?per_page=1"`.

## For HexB1tDev to check in game (rendered and tested in code, never seen in a running game)

- 1.5.8: heat at 100 % with a partner and children; "go home"; a spouse who was lost.
- 1.5.9 and 1.6.1: hold G to the full and let go, in the open, beside a wall, in a cave and in the air; near people; twice in a row; at night;
  with a shader pack. Walls stop who is thrown. Carry a woman and walk and jump.
- 1.6.0: Ice Age on uneven ground and over the sea; Ice Road over ledges; a frozen mob smashed beside others; Partisan at something moving.
- 1.6.1: Kaishin's glass along its way; the slam and Shima Yurashi on slopes, stairs and at the water's edge; how loud it all is.
