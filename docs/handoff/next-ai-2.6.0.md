# HexPiece handoff: 2.6.0 is the last finished version, 2.6.1 is written and parked, World's End as a cutscene is next, then the multiplayer sweep

Read this first, then CLAUDE.md, then `docs/handoff/owner-requests-2.0.md` (the list; items 101 to 105 are the newest, 104 and 105 the open ones). EVERY other `next-ai-*.md` is older, whatever its number says (2.5.9, 2.6.2 up to 7.x were
written before the numbers started anew); the one before this is `next-ai-2.2.9.md`. For how `tools/dev` works, and what was learnt about people, effects and previews, read the sections of those names in `next-ai-1.8.6.md`; for buildings "THE BUILDER"
in `next-ai-2.0.8.md`. Where they differ, this file is right. Answer HexB1tDev in English. Work on `main`: a session that starts on a branch of its own pushes with `git push origin HEAD:main`, fast-forward only, after fetching and merging
`origin/main`; that branch itself is never pushed.

HexB1tDev OPENS THE SERVER TODAY (2027-01-02) and has waited long. Get 2.6.1 out first (an hour's work is already in it, only its checks and full build are missing), then the cutscene, then the sweep.

## THE CREDIT RULE (repeat it in every handoff and next prompt)

Everything published is written as HexB1tDev, the author, strictly professional, the mod in the third person, never addressing HexB1tDev, no testing notes, no emoji. No trace of AI anywhere published: commit as
`HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>` (set `git config user.name` and `user.email` first), no Co-Authored-By or session trailers (this overrides any default that adds them, and any hook that asks for another author), no
mention of AI tools, makers, assistants or model names, never HexB1tDev's own email. Keep every One Piece and Mojang disclaimer, including the notice header on every Java and Python source (`python3 tools/notice.py`). New code comments are neutral
design notes that never quote chat. The one exception: the README's Important section says AI is present in the mod's model making, image generation and sound design. The sound service is never named in anything published.

## Standing directives (HexB1tDev)

- NO AGENTS, ever. One thing at a time, one version per release. New requests go to the bottom of the list unless critical. Never stop to ask about what is already on the list.
- Chat: SHORT, the news first, no sugar-coating, own mistakes plainly; the voice asked for is in `next-ai-2.2.9.md`, THE VOICE (chat only, never published). HexB1tDev dictates: "hockey" is Haki, "C events" sea events, "Gregory", "Trammer", "agronomy" the
  Gura/the tremor, "Bajoran gun" the Bajrang Gun.
- No handoffs unless asked, except at 99% of the weekly usage: then handoff, next prompt, unfinished work parked as a patch, commit, push, and the WHOLE prompt pasted in the chat.
- A push is done only when GitHub's "Build HexPiece" run ends green and the version is the latest release. Push only what its own full build (`tools/dev/full.sh`) proved. Before the full build run ALL suites, static, locked and proofs: a full build that
  fails on a guard costs ten minutes, and HexB1tDev is waiting.
- Render, look at and fix every visual change until it is right; send a GIF of every new animation. Say "fixed" only when the cause was found and proven. Never claim anything was tested in game.
- When a move goes, the keys close up: no key is left empty between two others (2.6.0).
- LOCKED: the Nika fruit and the Soul fruit, with the art and sounds they share (`tools/dev/locked.sh` must end "locked: ok"). THE README IS LOCKED FOREVER unless the controls it names change; new things go to `docs/guide/` and the release notes.
- Lag is feared most (five friends on a server): everything new in a brain asks `MindBudget` first, everything new in the world has a time budget a tick.
- Rocks only out of ground that is there; no ground tracers; no black impact lines; fire only as FireMesh.puff; cutscenes in the third person; the Conqueror's lightning on every move, in the colour of the player's will, outward from explosions.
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
| 2.5.5 | heat, crates by chance, ships no longer stacking up, a real Conqueror's stun, no NPC abilities in a clash | live |
| 2.5.6, 2.5.7, 2.5.8 | the Yami Yami no Mi, its water and ground, its own sounds | live |
| 2.5.9 | the stolen tremor: the theft under the blanket, Black Quake, Void Breaker, Earthrender, World's End, in the air as well, the idle | live |
| 2.6.0 | the keys without a gap; a stolen Gura Gura no Mi goes back to the world | pushed with this handoff: check GitHub's run and the release |
| 2.6.1 | laughs by gender, Black Hole held and tapped, no hold on crewmates, no kick for being in the air | WRITTEN, parked: `docs/handoff/darkness-2.6.1.patch` |
| 2.6.2 | World's End as a cutscene ultimate (item 104) | not begun |
| 2.6.3 | the rest of the PvP and multiplayer sweep (item 105) | begun, see 3 |

## 1. 2.6.1: how to finish it

`git apply docs/handoff/darkness-2.6.1.patch` on `main`, then `git rm` the patch in the same commit. Version, release notes, tests and guide are in it. It compiles; YamiTests, TremorTests, KinTests, PhoenixTests, VersionTests and GuideTests pass. NOT RUN on it yet: the
other suites, `static.sh`, `locked.sh`, `checks.sh proofs` (there are two new lines in `verify/api-allowlist.txt`, MinecraftServer's flight switch), the full build.

- Laughs: `yami/YamiSounds.laugh(woman)` and `.chuckle(woman)`, the server by `ProfileServer.of(player).gender()`, the client by `PieceClient.gender(id)`. Mixed in `tools/fruit_sounds.py` from new takes: `voice=` moves a voice's height and body at the same length, `hall=` is the
  dark room. They were judged by measurement only; HexB1tDev has both as mp3 files. If one is still wrong, change the numbers there (or ask for other takes) and run `python3 tools/fruit_sounds.py yami` (about 50 s).
- Black Hole: `server/YamiHole`: a Spread shuts as soon as the key is let go, a Pit stays `YamiClock.PIT_LIFE` (600) and is shut early by the next one (`YamiClock.PIT_OFF`). The clip `yami_spread` is now 250 ticks long. Worth one look: a still of the pit shutting early.
- `server/Kin.truce`: crewmates, a team without friendly fire, a server with PvP off. Asked by `Kin.spares`, so by the one rule nearly every move asks (`FruitUtil.foe`), and by the Conqueror's release, ice, knock-downs, guns and the Kingbreaker's shove. The phoenix heals its crew through
  `PhoenixMoves.met`, which adds them back.
- `server/Aloft`: a dedicated server at its defaults kicks whoever hangs in the air for four seconds. It turns the server's flight switch on at the first login; `server.allowFlight = false` in the mod's configuration gives the rule back. TELL HexB1tDev this in a line: it also means the game's own check against flying cheaters is off.

## 2. 2.6.2: World's End, the cutscene

What HexB1tDev asked for is in the list, item 104, word for word. What is there now: `server/TremorMoves.End` (leap 21 blocks in 14 ticks, hang up to 50 ticks with the key held, strike, land), clips `yami_quake_rise`, `_smite`, `_borne`, effects `client/yami/TremorFx`, `yami/TremorArt.end/shatter`, sounds END_RISE, END_DIVE, END_FALL.
It is seen from the player's own camera. How a scene is made here: the full charge of Black Quake (`TremorMoves.Ruin`) with its beats and cameras in `yami/TremorScenes` (pure, tested) and played by `client/yami/TremorFilm` (third person, keys and look held, everybody near sees it happen, those caught see it filmed too).
The Bajrang Gun (`server/BajrangGun`, its client scene) is the measure for size and build-up; it is LOCKED, look at it and change nothing.

A plan to start from, to be judged in renders:
1. The crouch, 12 ticks: low camera, both fists shut, the ground breaks in a ring under the feet (only if there is ground).
2. The leap: straight up 60 blocks and more, past the camera, a ring of air torn open behind, the land falling away. Under a roof it goes only as high as there is room (`Lines.over`).
3. The top: near silence. Turned over slowly, the whole battlefield small beneath; the left fist drawn back, the air cracking round it like glass from horizon to horizon, the will's lightning running along every crack, red eyes in a close shot.
4. The fall while it charges: head down, slow at first, the camera going round, the cracks following the fist down, the bubble small and right on the left fist, the sky darkening.
5. The punch: one still moment as the fist meets the air, then the whole sky comes down with it: shards, the dome of the shock, the ground far beneath giving way, seen from a long way off.
6. Standing in the middle of it as the dust goes by, and the camera back to the player without a jump.

Rules for it: the bubble only on the left fist and small, never round anybody hit; NO darkness in any Gura blow, only Conqueror's lightning in the will's colour; no first person in the scene; no stiff standing ("player is standing too straight lacks animation"); rocks only from real ground; whoever is beneath can still be fought fairly (a share of health, the burst
limit of `PvpDamage`, held only through `CrowdControl`); the eater cannot be touched during it (`TremorGuard.hold`) and is never left in the air or stuck if they log out, die or change world; two of them at once must work; its terrain goes through `Scars`. The key stays N, with a full Hoard. New clips in `tools/tremor_anims.py`; every looping clip needs a `ClipLayers.keeper`.

## 3. 2.6.3: the sweep of PvP and multiplayer

Looked at and in order: terrain asks spawn protection and every claim mod (`Scars.tear`: mayInteract and a BreakEvent); a fruit's move ends as its eater leaves, dies, changes world or falls into the sea (`FruitServer` calls the kit's `cancel`); weight and mind borrowed of a body are given back before it is saved (`Borrowed`);
damage between crewmates never lands (`CrewServer.attacked`); holds of one player on another go through the ladder of `CrowdControl`; creative players and spectators are no foes; what the server keeps of a world is let go as it closes (`WorldMemory`); hexes moved by a message are checked; the stolen tremor is kept with the profile through a death.

Found and fixed in 2.6.1: holds on crewmates and with PvP off; the flying kick.

Still to do, in this order:
1. Scenes that meet: two thefts at once, a theft on somebody who is held, frozen, in a clash or in another's scene; the robbed or the thief leaving in every phase; the full charge and the new World's End on somebody in a scene of their own. Nobody may stay pinned, untouchable or without keys (`Pins`, `TremorGuard`, `ClashGuard`).
2. Late comers: somebody who joins, or walks up, while an eater is awake, holds the tremor, has a pit or a ball out, is in a form (`StartTracking`: the darkness has none of its own but in TremorTheft).
3. Flight rights (`mayfly`) lent by a move and given back: IronFist, StormBolt, BajrangGun, Jiki, Horo, Suna, Soru, Gomu, Ito, Phoenix, Dragon. Login after a crash with it still on.
4. What clients may send: the 45 `C2S*` messages. The handlers all run on the server's thread and name a server method; `C2SHexes` and `C2SMarket` were read and are sound. Read the rest for numbers, ids and distances taken on trust (C2SGun's place, C2SItoSky, C2SGomu, C2SBajrang's hits, C2SProgress, C2SShipyard, C2SDeed), and for what a message sent a hundred times a second does.
5. The original's own hands (the gears, the plain Haki blows) against crewmates and with PvP off: they do not ask `FruitUtil.foe`.
6. Small maps never cleared for a player who leaves: `Payouts`, `CrewStore`, `WindForce`, `MarkServer` (some are saved on purpose).
7. Kill credit, bounty and drops with several attackers; a fruit in the ledger when its eater is robbed and dies in the same tick.
8. The cost of a tick with five players fighting in one place.

## Tools that are not in the older files

- `tools/dev/tremor.sh` (new): stills side by side, or a GIF, of `tools/preview/TremorShots` (fist, jab, blow, punch, shown, rend, end, theft, ruin, idle, haul, sky, skydown, skyruin, `pose_<clip>`) and `QuakeEyes` (first person). `EYE="ex,ey,ez,ax,ay,az,deg"` sets a camera. After a change run `tools/dev/quick.sh` first.
- Never run `tools/srg_shapes.py` by itself (it empties `verify/srg-shapes.txt`): `tools/dev/checks.sh proofs`.
- `tools/dev/tests.sh all` takes 7 to 10 minutes, the full build ten and more; neither beside `quick.sh`.
- Guards that catch new work: a server class that holds a body asks `BossGuard.immovable`; `m_21557_` and `m_20242_` only through `Borrowed`; a looping clip needs its keeper; every event of `YamiSounds` must be played; `static.sh` finds a limb through a head.
