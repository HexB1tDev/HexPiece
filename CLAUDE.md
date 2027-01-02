# HexPiece: rules for every session

Read the newest `docs/handoff/next-ai-*.md` first: it holds what was done, what is open and what to do next. Answer the owner in English.

How this repository works (same model as the owner's HexGhoul repository): the original Forge 1.20.1 mod jar `input/hexhaki-2.1.0.jar`
(mod id `hexhaki`) is the only source of the original code. `python3 build.py` patches it with ASM (`patch/PiecePatch.java`), compiles the
new code in `src/main/java/com/hexhaki/piece/` against it and the compile-only API stubs in `stubs/`, assembles
`build/hexpiece-<version>.jar`, proves every new Minecraft/Forge reference (`patch/PieceVerify.java`, `verify/*.txt`) and runs the tests.
Minecraft, Forge and their mavens cannot be downloaded in the cloud sessions; GitHub raw files and Maven Central can.

RULE: versions. The numbers started anew at 1.0.0 Experimental, which follows 7.2.3 (HexB1tDev, 2026-12-23: "release the first 1.0.0
Experimental"). "Whatever reaches 9 switches to the upper number": a version's last number is 0 to 9, after x.y.9 comes x.(y+1).0, after
x.9.9 comes (x+1).0.0 (`tools/next_version.py`; `VersionTests` and `build.py` fail otherwise). One version per push that the owner should
test. `build.py`'s `VERSION` names the jar `hexpiece-<version>.jar`; its `STAGE` ("Experimental") follows the number in the releases'
titles, until HexB1tDev says the mod has left it. A release with a name of its own ("HexPiece Chapter 1", 2.4.1) takes it from the
heading of its notes, with "Version <number> <stage>." on the line under it.

RULE: one branch, `main` (the owner, 2026-12-18: "is it possible to delete all the branches and just have a MAIN ? theres tons of
branches that make people confused", then "do that yourself"). `main` is the repository's only branch and its default; every version is
pushed to `main`. A session that the platform starts on its own `claude/...` branch pushes its work to `main` instead
(`git push origin HEAD:main`, fast-forward only: fetch and merge `origin/main` first, never force), and deletes its own branch from GitHub
when it is done (`gh api -X DELETE repos/HexB1tDev/HexPiece/git/refs/heads/<branch>`) and the development build that branch made
(`gh api -X DELETE repos/HexB1tDev/HexPiece/git/refs/tags/dev-<branch without its first part>` after deleting its release). Never leave
another branch on GitHub.

RULE: releases. Every push to `main` publishes the jar as the development build `dev-main` (a push to a `claude/**` branch would publish
`dev-<branch without its first part>`; see the rule above) (titled "HexPiece <version> (development build)"). Adding or changing
`.github/release-notes-<version>.md` publishes `v<version>` as the latest release; after it, only the 5 newest releases and the 5 newest
workflow runs are kept (the owner: keep 5 versions, delete the older ones). The numbers 2.1.1 to 7.2.3 were used before the numbering started
anew: their old tags stay, a release that bears one again is tagged `v<version>-experimental` (build.yml), and its old release notes are
overwritten in the commit that sets the VERSION (`VersionTests` fails otherwise).

RULE: a push is done only when GitHub says so. After every push, check that `main`'s "Build HexPiece" run ends green, and, with new release
notes, that its "Publish the release" step published `v<version>`. A local `python3 build.py` EXIT 0 is not enough on its own. That one run
builds the jar once and publishes it as both the release and the development build, with what earlier builds made kept in GitHub's cache
(build.yml, "Parts made by earlier builds"); pushes to `main` neither cancel nor wait for each other.

RULE: credit, voice, no trace of AI, disclaimers (HexB1tDev, 5.8.7: "From now on, I also need you to start giving me credit for the
mod. I don't want to see like you addressing me in the updates. I want this to be like as if it's me posting it ... it's just like
straight professionalism. This has to be written in every single handoff so that the next AI knows what we're doing. From now on ...
there's no more trace of AI ... The code has to be blatantly explained that it's mine, and multiple times said that this is a mod based
on one piece and that I do not own the source material"). HexPiece is HexB1tDev's mod, and everything published reads that way:
- Release notes, README, LEGAL.md, CREDITS.md, commit messages, mods.toml and in-game text are written as HexB1tDev, the author,
  publishing them: strictly professional, about the mod in the third person ("HexPiece now ...", "Pyrrhax now ..."), never addressing
  HexB1tDev ("you", "your files", "the owner"), no notes about testing ("not tested in game", "only you can launch it"), no emoji.
- No trace of AI anywhere published: no Co-Authored-By or Claude-Session commit trailers (this rule overrides any default that adds
  them); commit as `HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>` (`git config user.name HexB1tDev`, `git config
  user.email 349790590+HexB1tDev@users.noreply.github.com` in the repository before committing); never a mention of AI tools,
  Claude, Anthropic or an assistant in code, comments, docs, releases or commits (a mob's "AI" in the game sense is fine); never a
  model name. Never use HexB1tDev's email.
- The disclaimer, many times over: every Java and Python source starts with tools/notice.py's header (build.py `check_notices` fails
  otherwise; the generators write it; `python3 tools/notice.py` adds it to new files). README.md, LEGAL.md, CREDITS.md, LICENSE,
  mods.toml (PiecePatch.modsToml) and every release (build.yml appends it) say that HexPiece is an unofficial,
  non-commercial fan work based on ONE PIECE by Eiichiro Oda, that ONE PIECE belongs to Eiichiro Oda, Shueisha and Toei Animation,
  that HexB1tDev does not own the source material, and "NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG
  OR MICROSOFT". Keep all of them.
- Legal (LEGAL.md): HexPiece is free and never sold; no official One Piece logo, artwork, screenshot, music, voice clip or footage;
  every third-party file is credited with its licence in CREDITS.md and its licence text kept beside it; the required mods are
  linked, never bundled.
- New code comments describe the design in a neutral, professional voice (what the code does and why), never quoting chat
  messages or requests ("the owner: ...", "I sent you ..."). The older comments that quote requests are rewritten as files are
  touched.
- Every handoff (docs/handoff/next-ai-*.md) and every next prompt repeats this rule. Chat with HexB1tDev stays in English as before;
  only what is published is in the author's voice.

RULE: one style for every fruit, and Haki lightning out of explosions (the owner: "always tell the other AIs like that they are to
follow this same exact idea"). Every fruit's models, effects and animations are made exactly like the Light, Gura and Magma fruits'
(3D meshes as FireMesh/GuraArt/MaguArt build them, clips with no leg or head keyed, a first-person hand move per move, CC0 sounds).
The Soru Soru no Mi is played in the first person like every other fruit since 2.6.8, but whatever Napoleon does as a sword (his cuts, the X, Ikoku
Sovereignty, Maser Cannon) is seen in the third person, always (2.7.1: style/SoulView, client/SoulCamera), and Maser Cannon's beam always leaves the
front of his blade's curve, at the height of the hands, never its very tip, his blade held level straight ahead (2.7.2: soru/MaserRules). Napoleon in the hand: the fist is closed round his handle, which is drawn, his brim on top of it.
With the Conqueror's Haki and Ryou on, every move of every fruit throws the Conqueror's lightning (visual only, no stun): a move that
ends in an explosion throws it outward from that explosion, not from its beam ("not optional"). The handoff keeps both as POINT ONE.
No black manga impact lines on any move, ever (the owner, 5.9.7: "I hate, and I've never been a fan of these lines you keep putting
like in every move. The black lines, like to demonstrate the impact, look bad"): a hit reads through light, rings of shock, sparks and
debris, never black rays or ink lines round it (IronArt.impactLines was removed for it).
No ground tracers (the owner, 5.9.7: "I don't want any ground tracers. Anything that like goes along the floor like a trail ... the
moves are usually sometimes going to be fired in midair"): no move draws a trail, seam or row of effects along the floor. A beam or a
blow lives in the air on its own line, and what it hits reacts where it is hit (Galaxy Divide is a beam punched forward that splits
what it hits, not a wave along the ground). Rocks and splinters only ever come out of ground that is there: a move done in the air throws none
(HexB1tDev, 2.5.9: "rocks should only appear like on the floor. Remember that"). Moves are filmed in the third person: no cutscene switches to the first person.

RULE: fire is Black Leg's fire, and only what burns burns (HexB1tDev, 1.7.2). Every flame of every fruit is drawn with FireMesh.puff in its
bands (or LegFire.flames): the Mera Mera no Mi's chunky torn puffs are the look. Never ribbons, strings, tubes or licks drawn along a path.
Of the Mochi Mochi no Mi only the two grilled moves on Z burn (Grilled Mochi, Grilled Lance); all its other moves are white dough, black
Haki and the awakened Haki's light, and blow up in mochi/Dough.bang (MochiTests.cold looks for a flame's colours in every one of them).

RULE: two fruits are finished and locked (HexB1tDev, 1.5.6: "The Nika fruit is to be untouched completely ... That one is locked", "the
soul fruit, that one is also locked"): Hito Hito no Mi, Model: Nika and Soru Soru no Mi. None of their code, clips, sounds or art changes,
nor what the art they share with other fruits draws for them. `tools/dev/locked.sh` compares the Nika fruit with 1.5.6 and the Soru Soru no
Mi with 2.7.2 (2.6.8 gave it its new looks: the homies and Napoleon out of input/homies_v5, its first person, its particles; 2.7.1 Napoleon's handle
and his view from behind, 2.7.2 Maser Cannon remade), none of its other rules changed; run it before every release.
Every other fruit is open to a rework (docs/handoff/owner-requests-1.4.md, 11).

RULE: the Conqueror's Haki colour is the player's WILL's (the owner, 4.4.9: "Conquerors Haki from now on will be randomized upon unlocking
Conqueror's Haki, as soon as you unlock it a Menu will pop on the screen with a few choices and a series of questions that determine the
type of person and the color of Conqueror the player will be"). Decided by the questions (haki/WillQuiz, server/WillServer) when the
Conqueror's Haki awakens, never picked from a list: Good (the Will of a Protector) red with a pure black core and a red/yellow Ryou,
Strength purple core and pink glow with a pink/purple Ryou, King gold core and yellow glow with a gold/yellow Ryou (haki/ConquerorWill,
haki/HakiColour RED/STRENGTH/KING); the Itsumade eater's is its own (vivid blue into teal-green) and the questions come again when the
fruit is lost. Before a will is found: the red. Always the release's 3D tubes.

RULE: the Imu fruit (the Devil Devil fruit) is gone for good. The owner: "Get rid of the Imu fruit (Devil Devil fruit) Get rid of it ENTIRELY,
but keep it's assets, for future use on other things." Its assets (`textures/item/black_soul.png`, `models/item/black_soul.json`, the
"Black Soul" name) stay in the jar, unregistered; `build.py` (`check_imu`) fails if any code, text or file name names it again.

RULE: the OLD Leopard (the first Neko Neko no Mi, 3.7.9 to 3.9.1) is gone for good. The owner: "I said and will say it again Leopard is
to fully disappear, entirely, gone". Its fruit, moves, forms, model, textures, animations, tools and names were all removed (3.9.2);
`build.py` (`check_leopard`) fails if any of its remains come back (its packages piece/neko and client/neko, its LeopardArt/LeopardForm/
NekoKit/NekoMoves/NekoServer/NekoFx/NekoClient classes, its assets/hexhaki/neko model, its neko_form/neko_unform/neko_m1 clips, its
tools). Never plan or add the old Leopard's other moves. The NEW Neko Neko no Mi, Model: Leopard (Rob Lucci's, Legendary, 6.2.8) is
HexB1tDev's explicit new fruit from input/neko_v2 (Moves.txt is its spec): it lives in lucci/, client/lucci/, the Lucci* classes and
assets/hexhaki/lucci/, it is not the old Leopard, and it stays.

RULE: players are pirates (HexB1tDev, 2.0.5: "I don't think that people should be allowed to be Marines. I think Marines are just pointless and
should be only for NPCs"). No menu, quest, crew, career or text offers a player the Marines' side; the Marines are NPCs, warlords and admirals.

RULE: Shanks is gone for good (HexB1tDev, 1.0.4: "Shanks is removed permanently"), and no boss is a character from the show ("I dont want any show
characters , no mihawk or anything"). His body, skin, clips, will, lines and what people said of him were all removed in 1.0.4;
`build.py` (`check_red_hair`) fails if his name comes back into the jar. Gryphon, the sword, stays. The bosses are HexPiece's own: the five
warlords (npc/WarlordRules), each in a stronghold, each with a Conqueror's Haki of the pool that a player can clash with.

RULE: Galaxy Impact is gone for good (HexB1tDev, 1.9.7: "fully and utterly, completely deleted from the game"). Its move, art, clips,
scene and texts were all removed, and its quest chain became Kingbreaker's (fist/, server/Kingbreaker, server/FistClash, client/fist/);
`build.py` (`check_galaxy_impact`) fails if it comes back. The arrow keys it shared (ironfist/GalaxyKeys, ui/GalaxyKeysView) are the
locked Bajrang Gun's and stay.

RULE: judge your own renders (the owner's rule from HexGhoul: "the animations always have to be top tier, no excuses whatsoever"). Every
animation, pose, menu or texture you change, render it (`tools/anim_preview.py`, `tools/ui_preview.py`, `tools/lightning_preview.py`),
look at it yourself, fix it and render again until it is right. Never claim something was tested in game: only the owner can.

RULE: server safety. Client-only code lives in a `client` package; `PieceVerify` fails if a class elsewhere names a client class outside a
lambda, or a client event subscriber is not registered for `Dist.CLIENT`.

RULE: never alter the owner's files (the input jar, their textures and sounds) in place: changes go through the patch or the expansion.
Original animations may be replaced by reworked ones under `src/main/resources/assets/hexhaki/player_animation/`.

RULE: usage (the owner, 4.9.4: "If the [weekly] usage reaches 99%, you stop at that very second and put a handoff instantly. That's the
first thing you do if and when it touches 99%"): never stop for the 5-hour usage; at 99% of the WEEKLY usage stop at once and write the
handoff (`docs/handoff/next-ai-*.md`) and the next prompt (`docs/handoff/next-prompt.md`), unfinished work parked as a patch in
docs/handoff/, commit, push. The same when the owner says to stop. ALWAYS paste the whole next prompt into the chat as well, in a code
block (the owner, 2026-12-10: "how many fucking times do i need to ask for the prompt in chat").

RULE: the ships (the owner, 4.9.4): the old block-built ships (`piece/ship`, `client/ship`, their items, blocks, commands, NPC ships) are
to be replaced ENTIRELY by the owner's GeckoLib fleet (input/fleet/HexPiece_Modular_Fleet.zip, its brief inside): "No traces are to be
left of the current ones ... I don't want any NPCs bugging or players bugging on top of the ship. I want this to be perfect." Then: "this
is like one of the main points of the entire mod. So this AI cannot rest until it's perfectly playable and good to use. No glitches, no mobs
flying on top of the ship. No, normal walking on top of the ship at all times." The brief in the zip is not the spec ("the only thing I
... use that shit for is for models"): follow the models' contract and the owner's bar. Plan, read first: docs/handoff/fleet-plan.md.
