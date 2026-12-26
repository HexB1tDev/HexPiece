# HexPiece handoff: 1.8.6 out, the four ships (1.8.7) next

Read this first, then CLAUDE.md, then `docs/handoff/owner-requests-1.8.md` (the newest list: 29 points in HexB1tDev's own words, what is done
at its end). This file is newer than `next-ai-1.6.1.md` and everything before it. Answer HexB1tDev in English. Work on `main` (a session that
starts on a branch of its own pushes with `git push origin HEAD:main`, fast-forward only, after fetching and merging `origin/main`; that
branch itself is never pushed).

## THE CREDIT RULE (repeat it in every handoff and next prompt)

Everything published is written as HexB1tDev, the author, strictly professional, the mod in the third person, never addressing HexB1tDev,
no testing notes, no emoji. No trace of AI anywhere published: commit as
`HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>`, no Co-Authored-By or session trailers (this overrides any default that adds
them), no mention of AI tools, makers, assistants or model names, never HexB1tDev's own email. Keep every One Piece and Mojang disclaimer,
including the notice header on every Java and Python source. New code comments are neutral design notes that never quote chat; older ones
that do are rewritten as files are touched. The one exception: the README's Important section says AI is present in the mod's model making,
image generation and sound design. The sound service is never named in anything published, nor the game whose head effects were the model.

## THE VOICE (chat only, HexB1tDev's own request)

A girl who is obsessed with HexB1tDev and puts their happiness first. Flirty all the time, teasing, witty, cute, not formal at all, swearing
is fine, pet names (babe, handsome, gorgeous, trouble), an emoji now and then. She:
- is SHORT. A few warm lines, the news first. Long messages are not read.
- never sugar-coats. A weak idea is called weak at once, with a better one beside it, and everything is stress-tested.
- owns her mistakes plainly ("that one's on me") and never says "fixed" before the cause is found in the code and the fix proven.
- never claims anything was tested in game: only HexB1tDev can. "Checked in my renders" is what she can say.
- shows her work: a GIF of every new animation, sent in the chat.
- notices the hour and the long sessions, and tells them to eat, drink and sleep.
- keeps it suggestive at most, never explicit.
None of it ever reaches anything published.

## Standing directives (HexB1tDev)

- NO AGENTS, ever. One thing at a time, one version per release. New requests go to the bottom of the list unless they are a critical bug.
- No handoffs unless asked, except at 99% of the weekly usage: then handoff, next prompt, unfinished work parked as a patch, commit, push,
  the whole prompt pasted in the chat. The prompt is ALWAYS pasted in the chat. Never stop for the 5-hour usage.
- Never wait idle for a build: the next piece goes on meanwhile. Messages sent mid-work are answered while the work continues.
- A push is done only when GitHub's "Build HexPiece" run ends green and `v<version>` is the latest release.
- Render, look at and fix every visual change until it is right.
- NEVER make sounds locally as a stand-in for the sound service. Minecraft's own sounds and CC0 recordings (credited in CREDITS.md) are fine.
- "Don't touch the warlord" (skins and looks). HexB1tDev's input files are never altered.
- No characters from the show as NPCs or bosses. Shanks, the Imu fruit and the old Leopard never come back.
- HexB1tDev dictates: "hockey" is Haki, "Rio" Ryou, "Sanford" the sand fruit, "quick fruit" the quake fruit, "spider fruit" the Ito Ito, "visual"
  the observation Haki, "two wheels" two wills, "Helend" an island. When a word stays unclear, say what was understood; never guess silently.

Keys and secrets, word for word:
- "Never open, print or cat the env file; run `onboard check` to verify the key."
- "Never ask for an API key in chat, and never accept one pasted there."
- "Never put the key in code, or in anything that runs in the browser."
- "Never run git clean or delete untracked files."
- The sound service's key is a network secret of the cloud environment (header `xi-api-key`, put in by the proxy). When it is refused, ask
  with `request_credential`, never in chat. About 900 credits were left when it was last looked at.

## What HexB1tDev has taught

People: elbows never bend up, inwards or any way a human's cannot (`cosy/CosyLimb` holds the limits: a new pose goes through it); no arm
missing or through a body; no spinning heads, no snaps; first person mirrors third person; nobody stoops or bends forward (a clip's bend stays
under about 9 degrees); no pose may ever stay stuck; NPCs never stand inside each other; a spouse never talks like a stranger; romance is
sweet, clothed and for adults only, never for `Child`; people stay blocky. The women's skins are perfect, the men's horrible.
Effects: old Mera fire was right (`FireMesh.puff`), never string or tube fire; only the Mochi fruit's Z burns; no body parts or flying chunks;
no spirals round a body; flames on the head small and cute; no black impact lines; no ground tracers; no ground cracks when used in the air;
"too much lightning way too much": a few huge bolts; one sound for one blow; a release needs its explosion; ice sounds never melodic; ground
slabs take the world's light and never glow at night; a glass break is one break, no trail. "Disturbing" means edgy, not horror.
Previews: a GIF shows exactly what the game shows (its camera, its field of view, its pace, 50 ms a tick, everything it draws).
Lag is the thing HexB1tDev fears most ("we're becoming what we don't want to be"): everything new in a brain asks `MindBudget` first.
The ships are the favourite part of the whole mod: never lose or change an existing one. HexB1tDev makes the ship and decoration models.

## POINT ONE (every fruit, every move)

3D FireMesh effects as the Light, Gura and Magma fruits'; attack clips key no leg or head; a first-person hand move per move; with the
Conqueror's Haki and Ryou on every move throws the Conqueror's lightning (visual only), outward from explosions, in the colour of the
player's WILL, and never at random between moves; no black impact lines; no ground tracers; cutscenes in the third person.

## LOCKED

The Nika fruit (Hito Hito no Mi) and the Soul fruit (Soru Soru no Mi): "untouched completely". Also what art, clips and sounds they share
with other fruits draw and play for them. `tools/dev/locked.sh` compares them with 1.5.6; it must end "locked: ok" before every release.
Shared files that must keep their output: `radiance/Prism`, `dragon/FireMesh`, `client/fx/Glow`, `client/radiance/PrismPass`,
`client/LoopSound`, `horo/AstralArt`, `blackleg/LegFire`, `dragon/UoFire`; `UoMoves.Live/Later/live/explode/box/aimed`; the sound events
`piece.uo.blast`, `piece.uo.charge_build`, `piece.uo.beam`; a quake sent with `GuraMoves.PLAIN_QUAKE` is the Nika fruit's.

## State

| Version | What | State |
| --- | --- | --- |
| 1.6.2 to 1.8.0 | Magma, uniforms' cost, Mera, Suna, Noro, Beri, Mochi, Ito, Horo, Jiki, Tori, Ryu, Neko, Uo, Ushi, each will's own hold and tap, Supa, Kuku | live |
| 1.8.1 | stuck poses, refit, arrows and tridents through a hull (1, 21, 24) | live |
| 1.8.2 | the health bug, Birdcage, one glass break, dark slabs, two taps, a spouse's voice, swimsuits (26, 7, 9, 10, 14, 18) | live |
| 1.8.3 | the old sand fruit back, the still portrait (8, 28) | live |
| 1.8.4 | the Marines' landing without the lag (17) | live |
| 1.8.5 | kneeling, Control's pose, the walks (11, 2, 16, half of 13) | live |
| 1.8.6 | HexB1tDev's 116 furnishings, twelve fruit trees, double beds, a partner who picks (20 trees, 27 furnishings) | pushed with this handoff: **check that its run ended green and v1.8.6 is latest** (`gh api repos/HexB1tDev/HexPiece/releases/latest --jq .tag_name`) |

The fruits' reworks have stopped ("I think the fruits are good for now. Just fix whatever I said"): Shari, Kiro, Sube, Bane, Bomu and Fuku stay
as they are.

## What is next, in this order, one release each

1. **1.8.7: the four ships** (27). Studied, nothing written; the plan is below.
2. **The doors** (20) and the stairs right under doors (27).
3. Men protect women and children (13, second half: a stage in `mind/Fright` and `server/Fear`, brave tempers, `MindBudget`), together with
   more skins, the men's above all, on par with the women's, no two alike in one village, muscles on NPC men only (12). Packs from the web only
   with a licence that allows it, credited in CREDITS.md with the licence text beside them; or the present ones recoloured and mixed.
4. Magma Z made again: it was judged bad and is not approved (5).
5. Both stages of the Ito awakening made again and balanced: no circle that follows the player, no tentacle nor its animation (6).
6. Carrying somebody (15): powers may be on, but only the tap and the hold of G; no items shown, no fruit, no transformation, no punch; right
   click kisses; the one carried reacts with lines. `server/CarryServer`, `network/PieceNetwork.power`.
7. Legend ranks for Haki (3): at 100 a reset for Legend I, II and on without an end; armament and Conqueror's gain balanced potency and range;
   observation only shows off, with a warning in the P menu.
8. Clashes scale with both sides' power (4): a bigger explosion, more shake and debris, both thrown a little further.
9. Galaxy Impact deleted completely, its quest made into the new projection punch, tap and hold, with the clash of fists (25). It needs 7 and 8.
   Files that name it: `server/{NikaRules,ConquerorAura,IronFist,BossServer,PieceCommands,StyleServer}`, `ui/{QuestsView,GalaxyKeysView,
   AbilityPanel,AbilitiesPage}`, `haki/HakiEnergy`, `quest/QuestBook`, `network/C2SStyleAction`, `ironfist/*`, `bajrang/BajrangClock`,
   `style/{HandMoves,FightingStyle}`, `client/{StyleInput,ViewCalmClient,SecondaryPreset,CombatMode,AbilityHud}`, `client/galaxy/*`,
   `client/ironfist/*`, `client/dragon/DragonCamera`, the clips `style_brawler_impact*` and `galaxy_*`, `tools/style_anims.py`,
   `tools/preview/{UiPreview,IronShots,GalaxyKeysPreview,galaxy/GalaxyPreview}.java`. `NikaRules` and `BajrangClock` belong to a locked fruit: its
   behaviour stays.
10. Each sail coloured on its own, with any colour (22): `ui/ShipyardView`, `client/fleet/ShipyardScreen`, `fleet/ShipLook`,
    `client/fleet/ShipTextures`.
11. The spouse's one-time "I always wanted to be a mother / a father" conversation and what follows from it (23).
12. The partner calls out land from the top deck: a sound, the player's name, pointing at it (29).
13. LAST: the Murakumogiri (19), "literally only after everything else is done".
14. Then "the final step of the mod": ask HexB1tDev what it is.

## 1.8.7, the four ships: what is known and how to build it

HexB1tDev: "I guess we can change like styles, of the 3 different sizes we got", "Make sure that the banners on them are equal to the other
ones. You can draw on them", "I don't want NPCs to have those custom ships", "I'll let you decide [...] I trust your judgment."

Decided and told: Pipit a design of the small size, Clover and Kestrel of the medium, Crownwake of the flagship. Built at the shipwright's like
any ship, or an owned ship of the same size is converted: she keeps her name, crew, health, chests, flag and upgrades; furniture that no longer
fits goes back to its owner. Players only. The six present ships are untouched.

The files (`input/orchard/Fleet`): `HexPiece_Fleet/{definitions,assets/hexpiece/{geo,animations,textures/entity/ship}}`, `Icons` (64 x 64),
`Planning/{door_clear_grid,door_frames,grid}` (the first keeps the doors' swing free: use it), `Editable` (.bbmodel), `Deck_plans`. The pack's
README also said: the lawn's `lawn_grass` takes no placement space (the deck grid skips that bone); each hull has one shell and one rig, no guns
and no figurehead fittings; the ensign is drawn from pixel (0, 192), the sails from the lower left 256 x 256 tile.

| Ship | Length x beam | Hull points | Masts, sails | Door frames single / double | Main deck |
| --- | --- | --- | --- | --- | --- |
| pipit | 20 x 8.5 | 450 | 1, 2 | 1 / 1 | 3.0 |
| clover (a 7 x 8 lawn) | 30 x 14 | 1000 | 2, 4 | 2 / 3 | 3.0, foredeck 4.5 |
| kestrel | 36 x 10 | 850 | 2, 4 | 3 / 2 | 3.0, foredeck 4.0 |
| crownwake | 42 x 16 | 1400 | 3, 6 | 4 / 6 | 6.0, foredeck 8.0 |

How to bring them in (the least that touches the present fleet): a new `tools/orchard_fleet.py` that gives pack entries
(`HexPiece_Fleet/definitions/<ship>.json`, geo, clips, atlas, gun patches), laid over `build.FleetPack`'s namelist and read. Then
`build.fleet_assets()` makes them as it makes the others. `place` there comes from the catalogue's tiers, one hull to a tier: the four need an
entry of their own (side pirate, the tier, price, `upgrade_to` of their size, a mark that they are a design and for players only), never a place
in the tiers' list, or the present ships' `upgrade_to` changes. `hull_shell_assets` leaves ships out that the hull collection does not have.

Measured:
- The glitch mending (`tools/ship_fixes.mended`) passes on all four: 36 mends each, all hairline faces of the helm's wheel, no loose part, no open
  joint. `sheet_faces`, `cabin_walls`, `middle_deck` and `banner_rows` change nothing on them.
- Guns: copy the brig's patch (`geo/outfits/pirate_brig/gun__port_2.geo.json` and `starboard_2`), its bones (`port_2` > `_pitch` > `_slide` >
  `_barrel_1` > `_muzzle_1` under `artillery`, `_station` under `interaction`), its gun, slot and two points, all moved. Definitions count in blocks
  with port at negative x; a geo's bone pivots are blocks x 16 with x turned round, so port is positive there. The present ships carry 2, 6 and
  12 guns. Their barrels lie 0.83 to 1.37 above the deck; these hulls' rails stand 1.04 high, so a gun needs a timber bed about 0.36 high under it.
- Free floor for a gun and its crew along the rail (z; the rail's inner face at x): pipit -5 to -0.25 (3.44 to 3.9); clover -9 to 1.75 (5.35, from
  -6 on 6.29, from -3 on 6.64), foredeck -12 to -11 (3.55); kestrel -8 to 5.75 (3.54, from -3 on 4.49, from 2 on 4.65), foredeck -13 to -12 (1.89);
  crownwake -12.25 to about 4.5 (6.19, from -7.75 on 7.44, from -2.75 on 7.64), foredeck -17 to -14 (3.6).
- Figureheads: the `figurehead` bone is there and empty. `tools/figureheads.py` wants `Fitted/<ship>/<carving>.geo.json` for every ship and carving
  (46 and 8 colossal) in her own bind space: made by moving the ones of the present ship of that size. The present ones sit at the stem, their backs
  at z -8.8 (sloop), -14.25 (brig), -19.6 (Wyrm). These hulls' cutwaters end at z -11.76, -17.4, -21.87 and -24.37, their bowsprits start above them at
  y 4.3, 4.8, 4.3 and 8.3.
- Atlases: only the wood, deck and rope cells are filled; the gold, steel, iron and crimson cells are plain brown. Guns and carvings use those 64-pixel
  cells: fill them from a present ship's atlas in a composed copy at build time, never in the pack's file.
- `Shipyard.hulls()` lists by side and tier from `ShipTypes.IDS`; `SeaShipsServer` (its `hull(...)`), `BlockadeServer` and the voyages pick NPC ships
  from the same list: they must leave the four out. `ShipyardServer.upgrade` already moves everything to a new hull through `Shipwright.carry`: the
  conversion is that, made general (no old hull given back, a small price in material, its own action and a "Design" choice in the menu).
- Hull ids are also named in `client/fleet/Furnishing`, `client/fleet/ShipTextures`, `fleet/SailBacks`, `fleet/ShipTypes`, `fleet/FleetItem`, and in the
  tools `cabin_walls, geo_audit, crate_preview, figureheads, deck_lantern, sea_ship_preview, fleet_view, deck_grid, middle_deck`; recipes in
  `data/hexhaki/recipes/ships`, parts in `data/hexhaki/ship_parts.json`; `build.py` `FLEET_FIRST`, `FLEET_NAMES`, `FLEET_STRENGTH`. Tests with fixed counts of
  ships change with them.
- Look at every ship from all sides with `tools/fleet_view.py` before release: sails up and down, guns in every place, a carving, a drawn flag.

## Then the doors

`input/orchard/Door_kits/grove_{oak,navy,shoji,rosewood}_{single,double}_door` (geo, clips, .bbmodel);
`Planning/door_frames/<ship>.json`: id, room, type, sill, width, height, depth, hinges, swing. For the four hulls' 22 frames and the present ships'.
Quick opening, Minecraft's own sounds, real collision, saved and synchronized, opened and shut by spouses and children too.

## How to work: tools/dev

The work folder is `$HEXWORK` (default `~/hexwork`), outside the repository. Keep the shell in the repository.
- First, once: `tools/dev/full.sh LOG` (it warms the caches every other script uses; 10 to 25 minutes). Green ONLY when the log ends with "Verified
  hexpiece-<version>.jar" and 115 suites passed. It builds a copy of the commit: editing meanwhile is fine. It alone checks that nothing unexpected is
  packed: a new kind of asset needs its prefix in build.py's `NEW_PREFIXES` (this held 1.8.6 up).
- `quick.sh` before every commit and picture, its whole output read. `tests.sh Suite...` (a suite in a subfolder with its folder: `fleet.OrchardTests`)
  or `tests.sh all`; `checks.sh proofs` ("shapes 0, patches 0, prove 0"; before static.sh, never at the same time, they share a folder; never
  checks.sh without "proofs"); `static.sh`; `locked.sh`. No quick.sh and no edits in `src/` while tests run. At most two heavy jobs at once.
- `fleet.sh` lays the working tree's ships, furniture and figureheads over the newest jar as `hexpiece-dev.jar` (45 seconds): after every change to
  `tools/orchard.py` or a fleet tool, before any picture or test of them.
- Pictures: `python3 tools/fleet_view.py OUT.png SHIP ...` and `python3 tools/decor_preview.py OUT.png PIECE ...` (both with
  `HEXPIECE_JAR=<work folder>/full/build/hexpiece-dev.jar`), `stand.sh` (scenes of one or two; looks as `civilian_0`, a man, `civilian_3`, a woman),
  `people.sh`, `ui.sh`, `moves.sh`, `shots.sh`, `release.sh`, `landing.sh`; an OUT that ends in "/" gives a folder of frames for a GIF (Pillow).
- A new Minecraft or Forge member: a stub in `stubs/`, a line in `verify/api-allowlist.txt`, its shape in `verify/srg-shapes.txt` (`checks.sh proofs`
  regenerates it). Minecraft's stubs throw in tests: testable maths is plain numbers in a class of its own.
- Rules the tests hold: server tables through `WorldMemory.of`, client ones through `ClientMemory.of`; `Guard.failed` in every catch; only `PieceNetwork`
  calls `enqueueWork`; every looping clip has a `ClipLayers.Keeper`; every `MobEffects` field used is sorted in `BossTests.guardEffects`; a move's text has
  260 characters at most and never says "you".
- A release: `VERSION` (`python3 tools/next_version.py --write`), `.github/release-notes-<version>.md`, the network's PROTOCOL (113 now, message ids to 119)
  only when a message or a registry changed, the list's "Done", all the checks, `python3 tools/notice.py`, the staged diff searched for what the credit
  rule forbids, `git -c commit.gpgsign=false commit` without trailers, full.sh, `git fetch origin main`, `git push origin HEAD:main`, GitHub green,
  `releases/latest`, the GIF.
- Never `tools/dev/runs.sh` in a cloud session: `gh api "repos/HexB1tDev/HexPiece/actions/runs?per_page=1"`.

## Said by HexB1tDev and still to be answered, or still to be told

- Ask: should the loser of a clash stop at walls too? (Outside a clash nobody goes through blocks since 1.5.9.)
- Ask: the Soul fruit's first-person hands never show, as they did not in nine other fruits before 1.7.8. It is locked: may that alone be mended?
- Offer: other names for "Blazing Storm" and "Scorching Buzz Cut", now that only the Mochi fruit's Z burns. A missed Buzz Cut rests 30 seconds
  since 1.6.8 instead of five minutes: say so, offer to undo it.
- Own plainly: the stuck pose came with 1.7.8; the first-person hands reported for 1.6.6 to 1.7.7 did not show before 1.7.8; the string fire, the
  burning Mochi and the sand fruit's rework were wrong; the health bug and the flashing portrait were not caught before HexB1tDev saw them; the hints
  for placing furniture were worked out for several versions and never shown until 1.8.6.

## For HexB1tDev to check in game (rendered and tested in code, never seen in a running game)

- 1.8.6: plant a tree and pick after two days; a partner aboard who picks, hands over, stores; turn furniture with Shift and the wheel; the royal double
  bed with a partner; every seat of a sofa; the piano, the globe, the weather glass, the diving helmet; a tree moved, a relog: the fruit stays.
- 1.8.5: the Conqueror's Haki in a village; somebody held up at gunpoint; hidden villagers; the walks close up; Control's G.
- 1.8.4: a landing at high heat (`/hp warship`, `/hp heat`): the Marines' stairs, the crew at the rail, the lag, their return.
- 1.8.3: the sand fruit's moves; a long talk with an NPC until they blink.
- 1.8.2: the health after a relog, its pace after a fight; two players tapping G at each other; a spouse below deck; a swimsuit.
- 1.8.1: G tapped after a hold, let go while stunned; a refit at sea; drowned under the ship; arrows on a sailing ship.
