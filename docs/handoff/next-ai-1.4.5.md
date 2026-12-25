# HexPiece handoff: 1.4.5 out, the brain half built, 1.4.6 next

Read this first, then CLAUDE.md. The numbers started anew at 1.0.0, so this file is NEWER than `next-ai-7.0.8.md` and everything before it.
Answer HexB1tDev in English. Work on `main` (a session that starts on a branch of its own pushes with `git push origin HEAD:main`,
fast-forward only, after fetching and merging `origin/main`; that branch itself is never pushed).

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

## POINT ONE (every fruit, every move)

3D FireMesh effects as the Light, Gura and Magma fruits'; attack clips key no leg or head; a first-person hand move per move; with the
Conqueror's Haki and Ryou on every move throws the Conqueror's lightning (visual only), outward from explosions, in the colour of the
player's WILL, and never at random between moves; no black impact lines; no ground tracers; cutscenes in the third person.

## State

| Version | What | State |
| --- | --- | --- |
| 1.0.0 to 1.3.8 | the new seas, careers, Love Blossom, the women of the sea, ships and their decorations | live, green |
| 1.3.9, 1.4.0 | human arms everywhere, bed closer, hair, curves | live, green |
| 1.4.1, 1.4.2 | the conversation screen with real dialogue; cute sounds | live, green |
| 1.4.3 | the held kiss grows wilder | live, green |
| 1.4.4 | the brain: fear, hiding, peeking, a lone Marine and a great name | live, green |
| 1.4.5 | held at gunpoint | full local build green; pushed with this handoff: **check that its run ended green and v1.4.5 is latest** |

`tools/dev/runs.sh` prints both. A run takes about 11 minutes.

## What is left, in this order, one release each

HexB1tDev's words for all of it: `docs/handoff/owner-requests-1.4.md`. Read them before each piece.

### 1. 1.4.6: how everybody takes the Conqueror's Haki (not started in code; its lines are written)

- `docs/handoff/conqueror-lines-1.4.6.txt` holds the lines: `who_colour tempers | words` (who: love, child, crew, folk, marine, pirate;
  colour: any, red, strength, king, control, freedom, fury, ambition). It becomes `assets/hexhaki/talk/conqueror.txt`, read by a
  `npc/ConquerorLines` made as `npc/HoldupLines`; the file in docs/handoff goes then.
- `server/ConquerorRelease.apply` fells everyone in the radius and calls `NpcBarks.haki(player, radius)`: two voices, only from outside the
  radius. `felled` already spares the player's own (`Kin.of`), so today a spouse beside the player neither falls nor says a word.
- The plan, a `server/HakiAwe` in place of that call: a player's own are proud, not afraid (the partner cheers or blushes, the children copy
  the pose, the crew cheers). Past the radius people stumble, go down on a knee, marvel. Those felled get up, look at whoever did it and by
  temper kneel, step back or run. The colour is `WillServer.will(player)` (`haki/ConquerorWill`). Few voices, all through `MindBudget`.
- Needs: the poses (kneel, stumble, awe, a child copying) rendered and sent as a GIF; a test that every who, colour and temper has at least
  two lines; notes; README.

### 2. Spouse and crew use the same brain

They hide behind the player or stand by them, warn of what they see, get the children away, help when they can and know when they cannot.
`Minds.own` keeps them out of the strangers' fear today.

### 3. Teaching a spouse (and others) to shoot

Persuasion first, by temper, a real conversation that can fail and be tried again. Then training that is played, not clicked: stance,
breath, aim, shoot, at targets. The skill is kept on the person and shows in their spread. Then they defend themselves and the player.
Children never take a gun.

### 4. Better holding poses for the pistol and the rifle

Player and NPCs, first and third person, human elbows. `gun/GunAnims`, `gun/GunAimView`, `gun/RifleAimView`, `client/gun/GunHand`,
`client/gun/GunLayer`. HexB1tDev: "It looks kind of off. Both guns actually."

### 5. Heat in place of the wanted stars

The more heat on an island, the likelier Marine ships arrive, dock, and send squads marching on the village to kill the player, bomb the
island and keep them from leaving. `wanted/WantedRules` already counts heat per island under the stars (`PER_STAR` 100, `STARS` 5) and
`server/WantedServer` sends hunters: build on that. Read `SeaShipsServer` (ships that sail and dock) and `SiegeServer` (waves) first. The
wanted system is also used by SeaTalkServer, Quests, HexServer, DecorServer, Arrivals, FamilyServer, IslandServer, BossServer, WorldEvents,
PieceCommands, RobberyServer, HoldupServer, quest/Deed, world/IslandSide, world/Islands, PieceNetwork, SeaFighter and the tests Realm,
World, Siege and Quest. The biggest piece of the five: split it over releases if need be.

### Waiting for an answer from HexB1tDev

Whether to fetch real CC0 recordings of kisses, giggles and a baby for the 1.4.2 sounds. The "Default" cloud environment cannot reach
freesound.org; the one called "HexPiece" can. Moving a session there needs HexB1tDev's yes. With it: `tools/web_sounds.py`, the files behind
the same `piece.love.*` and `piece.baby.*` events, credited in CREDITS.md. The Smooch mod is All Rights Reserved: nothing is copied from it.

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

The work folder is `$HEXWORK` (default `~/hexwork`), outside the repository. `next-ai-7.0.8.md` ends with the older notes on these scripts,
still true.
- First, once: `tools/dev/full.sh LOG` (it warms the caches every other script uses; returns at once, 5 to 20 minutes) and
  `tools/dev/maps.sh`. Green ONLY when the log ends with "Verified hexpiece-<version>.jar ... test suites pass".
- `quick.sh`: compile the working tree (alone, before anything below). `tests.sh Suite...`; a wrong suite name or a test that does not
  compile makes all of them fail with ClassNotFound.
- `checks.sh`: the proofs in `verify/` made anew, prove, every suite, static, about 6 minutes; `checks.sh proofs` does the proofs alone.
  **Read how each part ended.** 1.4.5's first full build failed on a proof this check had already reported.
- No quick.sh and no edits in `src/` while checks.sh or tests.sh runs. Editing during full.sh is fine: it builds a copy of the commit.
- A new Minecraft reference: `python3 tools/srg_names.py 'Class' 'Class#member'` prints its lines for `verify/api-allowlist.txt` (a class
  that is constructed needs its own `C` line too), plus the stub in `stubs/`.
- Pictures: `people.sh stand.sh cosy.sh stars.sh stare.sh near.sh fright.sh ui.sh shots.sh`. `fright.sh street|marine|holdup|own OUT/ WxH
  FROM-TO:STEP` gives the frames of a scene, `python3 tools/frames_gif.py OUT/ OUT.gif MS` the GIF to send. `ui.sh OUT.png COLUMNS holdup
  holdup-ask holdup-gives holdup-small` the hold-up's choices.
- `runs.sh`: waits for the newest run on GitHub and prints it with the latest release.
- `python3 tools/next_version.py --write` for the next number; notes in `.github/release-notes-<version>.md`; README mentions features too;
  `python3 tools/notice.py` before every commit; `git -c commit.gpgsign=false commit`, no trailers; search the staged diff for anything the
  credit rule forbids.

## For HexB1tDev to check in game (rendered and tested in code, never seen in a running game)

- 1.4.0: lying in bed really against each other, first person and third; hair down the back; arms in every scene.
- 1.4.1, 1.4.2: the conversation screen, a partner who confronts after many killings, the sounds of kisses.
- 1.4.3: a kiss held longer than one round.
- 1.4.4: a killing in a village: who runs, who hides, one at each door, nobody inside anybody; a lone Marine before a great name; the
  server's pace in a full village.
- 1.4.5: a gun on a townsperson, a Marine, a spouse, a child of one's own; each answer key; stones; the Marines' three orders; that Z, X, C,
  V and B start no move meanwhile and work again right after.

Honest limits: how it all feels, and how much a crowded village costs a real server, only a running game shows. An island with no Marines
near has nobody to fetch.
