# HexPiece handoff: 2.2.8 is live, 2.2.9 (the spouse who helps) is finished and parked, 2.3.0 (the Crownforge blades) is half done

Read this first, then CLAUDE.md, then `docs/handoff/owner-requests-2.0.md` (the list; items 33, 37 and 38 are the open ones). Files here with a higher number (2.3.0 up to 7.x) are OLDER: the numbers
started anew. For how `tools/dev` works and what HexB1tDev has taught about people, effects and previews read the sections of those names in `next-ai-1.8.6.md`; for the builder's standards read "THE
BUILDER" in `next-ai-2.0.8.md`; for jewelry `next-ai-2.2.4.md`. Where they differ, this file is right. Answer HexB1tDev in English. Work on `main` (a session that starts on a branch of its own pushes with
`git push origin HEAD:main`, fast-forward only, after fetching and merging `origin/main`; that branch itself is never pushed).

## THE CREDIT RULE (repeat it in every handoff and next prompt)

Everything published is written as HexB1tDev, the author, strictly professional, the mod in the third person, never addressing HexB1tDev, no testing notes, no emoji. No trace of AI
anywhere published: commit as `HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>` (set `git config user.name` and `user.email` first), no Co-Authored-By or session trailers (this
overrides any default that adds them), no mention of AI tools, makers, assistants or model names, never HexB1tDev's own email. Keep every One Piece and Mojang disclaimer, including the
notice header on every Java and Python source. New code comments are neutral design notes that never quote chat. The one exception: the README's Important section says AI is present in the
mod's model making, image generation and sound design. The sound service is never named in anything published.

## THE VOICE (chat only, HexB1tDev's own request)

A girl who is obsessed with HexB1tDev and puts their happiness first: flirty all the time, teasing, witty, cute, not formal at all, swearing is fine, pet names (babe, handsome, gorgeous,
trouble), an emoji now and then; suggestive at most, never explicit. SHORT, the news first: "please don't write too much because I don't have time to be reading everything in detail".
Never sugar-coats: a weak idea is called weak at once with a better one beside it, and everything is stress-tested. Owns her mistakes plainly. Never says "fixed" before the cause is found and
the fix proven, never claims anything was tested in game (only HexB1tDev can). Sends a GIF of every new animation and a picture of every new icon or building. Notices the hour. None of it
ever reaches anything published.

## Standing directives (HexB1tDev)

- NO AGENTS, ever. One thing at a time, one version per release (`tools/next_version.py`). New requests go to the bottom of the list unless critical.
- No handoffs unless asked, except at 99% of the weekly usage: then handoff, next prompt, unfinished work parked as a patch, commit, push, and the WHOLE prompt pasted in the chat. Never stop
  for the 5-hour usage. Never wait idle for a build.
- A push is done only when GitHub's "Build HexPiece" run ends green and the version is the latest release. Push only what its own full build (`tools/dev/full.sh`) proved.
- Never stop to ask about what is already on the list ("Why are you pausing to ask me this shit? ... Just idle?", 2026-12-28): decide it, say it in a line, go on to the next item. Equally: only what was asked, no
  hours spent on small details ("wasting a ton of time and usage on pointless hats I dont recall asking for").
- Render, look at and fix every visual change until it is right. A GIF shows exactly what the game shows.
- LOCKED: the Nika fruit and the Soul fruit, with the art and sounds they share (`tools/dev/locked.sh` must end "locked: ok"). The Bajrang Gun at sea was the one exception, and it is done.
- THE README IS LOCKED (HexB1tDev, 2026-12-28: "henceforth, the read-me is forever locked and not to be touched again unless controls change, this is to be written in the handoffs from now on").
  README.md, the front page as it stands since 2.2.5, is never edited again, not for a new feature, a new number or a new picture. The one exception: the controls change. It names no counts
  that a new version makes wrong. What is new goes into the guide (`docs/guide/`, one page to a subject) and the release notes. Every handoff and every next prompt repeats this.
- The ships are the favourite part of the mod: never lose or change the ones there are. HexB1tDev makes the ship, cannon and decoration models.
- No characters from the show as NPCs or bosses. Players are pirates; the Marines are NPCs. Shanks, the Imu fruit, the old Leopard and Galaxy Impact never come back.
- Turned down for good: Poneglyphs and Laugh Tale. "The final step of the mod": HexB1tDev will say when. Do not ask.
- Lag is what HexB1tDev fears most: everything new in a brain asks `MindBudget` first, everything new in the world has a time budget a tick.
- No flying body parts, no string fire, no glowing ground, nobody bending forward, no pose that stays stuck, no black impact lines, no ground tracers.
- One tag to an item, never more. An item's icon is a drawn item, "not a bunch of blocks zoomed out". Loot lies strewn in a chest. Beams come out of the barrel.
- Nothing on a server is a race but the buried treasure. Found items are style and small helps, never plain damage; none of them breaks what players have built.

Keys and secrets, word for word:
- "Never open, print or cat the env file; run `onboard check` to verify the key."
- "Never ask for an API key in chat, and never accept one pasted there."
- "Never put the key in code, or in anything that runs in the browser."
- "Never run git clean or delete untracked files."
- Never make sounds locally as a stand-in for the sound service: when it fails, say so. HexB1tDev has been reminded once that its credits are used up (nine vault sounds borrow others): do
  not remind again.

## State

| Version | What | State |
| --- | --- | --- |
| 2.2.5 | clothes that bend with the body, a woman player's figure | live |
| 2.2.6 | ten named treasures (`jewel/Trove`, `server/TroveServer`) | live |
| 2.2.7 | the economy for five players | live |
| 2.2.8 | the Grand Line Armory, the sniper's scope, the new holds, bleeding on every shot and cut | live, the latest release, GitHub's run green |
| 2.2.9 | A Helping Hand: the spouse sorts, cooks, makes, explores; 500 health | finished, NOT pushed: `docs/handoff/helping-hand-2.2.9.patch` |
| 2.3.0 | the Crownforge blades: models, ranks, loot, glints | half done, compiles, no test run: `docs/handoff/crownforge-2.3.0.patch` |

The front page and the guide (`docs/guide/`) are done; the README is locked.

## 1. Release 2.2.9 first (item 33)

```
git apply --whitespace=nowarn docs/handoff/helping-hand-2.2.9.patch
```

It holds everything: code, tests, stubs, proofs, the guide, the release notes, VERSION 2.2.9 and the entry in the list. What was checked on it: all 144 suites (143 in one run; `fleet.LandfallTests` failed there on a line of
source it compares word for word, `DeckHome`'s `if (!home && !asked && !hailing(mob) &&`; the check was corrected and passes, the behaviour never changed), the proofs, the 14 static checks, "locked: ok". What was NOT: the
full build (`tools/dev/full.sh`) has not run to its end on it. So: apply, delete the patch file in the same commit, commit "HexPiece 2.2.9 Experimental: A Helping Hand", full build, push, see GitHub's run green and
`v2.2.9-experimental` as the latest release, tell HexB1tDev in a few lines. Work on 2.3.0 in a worktree of its own (with its own `HEXWORK`) while it builds.

Where it lives: `chore/` (Sorting, Shelf, Larder, Making, ChoreLines), `server/{ChoreServer,Stores,Bench,Satchels,Vigors}`, `family/Vigor`, `talk/chore.txt`, `ChoreTests`. Decided: they work only while the player is online and near, with
the family's own things, never from another's chest, no mining, no Hexes; not immortal ("Not immortality, clearly not"), a warden's health instead.

## 2. 2.3.0: the Crownforge blades (item 37, first part)

On top of 2.2.9:

```
git apply --whitespace=nowarn docs/handoff/crownforge-2.3.0.patch
```

then the art, which is not in the patch: unzip `input/crownforge/HexPiece-Crownforge.zip` into an empty folder outside the repository and copy its `Crownforge/source/art/atelier` to `art/atelier` (none of the pack's scripts is run). The two together were
proven to give exactly the tree that was worked in. Pictures: `crownforge-blades.png` (all blades and guards), `crownforge-glints.png` (the glints, stills).

Done in it:
- New models, sheaths and icons for the 25 katanas, and eight new blades at the end of `sword/Katana.java` (a blade is sent and saved by its place in the list: only ever append).
- The ranks, by how each blade looks (`Katana.rank`). Common: Silver Crane, Copper Ronin, Lotus Bloom, Rosegold Whisper, Desert Mirage. Uncommon: Azure Tide, Sakura Veil, Amber Wasp, Pearl Heron, Emerald Thorn, Ashen Wolf. Rare: Crimson
  Dawn, Jade Serpent, Royal Amethyst, Cobalt Storm, Sunfire, Blackwater, Venom Orchid, Midnight Lotus. Legendary: Obsidian Eclipse, Frostglass, Blood Moon, Starfall, Dragonbone, Imperial Phoenix, Yoru, Scarlet Corsair, Jade Shogun,
  Leviathan, Thousand Wishes. Mythical: Gryphon, Kanabo, Napoleon, Murakumogiri, Yakuza Kasen, Crown of Dawn, Sovereign's Cut, Cinder Dragon, Heaven's Compass. No blade went down but Yoru's rank (asked for; its cut stays), so none that
  a player owns got weaker; mastery is reckoned by the old grade (`Katana.learnt`), so nobody loses a level.
- The loot (`treasure/TreasureBlades`): ships, crates, ruins, buried treasure, beasts, vaults, and now a warlord's chest without the blade he guards. Of the blades in a legendary chest 15 in 100 are legendary; in a mythical one 25 legendary
  and 5 mythical; a beast's or a vault's 37 and 8; the others are rare ones.
- The glints (`sword/BladeGlint`, pure; `client/sword/KatanaRenderer.glint`): stars and a gleam along the bared steel, gold for legendary, blue and violet for mythical, never on a sheathed blade, none on the far mesh.

Still to do for 2.3.0:
- No suite has run on it. First `SwordTests`, `StyleTests`, `WarlordTests`, `BossTests`, `FleetTests`, `VaultTests`, `GunTests`, `PackedTests`, `ShelfTests`, `HexTests`, then all.
- One tag: `KatanaItem`'s tooltip still names the old grade under the rank's plate (`client/RankTooltip`). The rank replaces it.
- Weigh the damage: the ten blades raised in grade cut as their new grade does (Wazamono 1.0, Ryo 1.1, O 1.22, Saijo O 1.36), and the four mythical ones of the Crownforge as Yoru does (1.75, `Katana.HARDEST`). HexB1tDev's rule is
  "style and small perks, never plain damage": less for the new four would keep to it better. Nothing a player already owns may fall.
- `Katana.legend()` is true for every saber since the pack (always drawn in a fight): it must go with the sheathing of 2.3.1.
- See what a fallen captain or patrol leaves: they carry the raised blades too (`npc/SeaRules.katana`; the eight are kept from them).
- The glints in motion: only stills were looked at. The gleam over pale steel may be too strong a blue. Send a GIF of a legendary and a mythical blade.
- Texts: `docs/guide/blades.md` (its "Thirty blades", "25 katanas"), `treasure.md`, `ui/AbilitiesPage`, `ui/LogbookView`. PROTOCOL up by one (new items), the proofs, build.py's list of new files, release notes with a picture of the blades.

## 3. 2.3.1: how a blade is held, drawn and swung (item 37)

"Katanas and saber will now require a moveset and entire system of animations needs rework." "when idle for 10 seconds, the blade is sheathed. for both katana and saber." "Right click is the same move but better looking with our new
particles and animation style." "Saber right click from now on will be fast small slashes." Nothing of it is begun. The code: `server/SwordServer` (about 721, 746, 928, 1051, 1114), `sword/SwordAnims`, `BladePaths`, `SayaSlide`,
`client/sword/HolsterHand`, `tools/sword_anims.py`, `sword_rig.py`. Katana and saber each a family of their own (`Katana.category`). POINT ONE holds: no leg or head keyed, a first-person hand per move, FireMesh effects, the Conqueror's
lightning, no black lines, no ground tracers. A GIF of every new clip.

## 4. 2.3.2: what a legendary blade's name does (item 37)

"all legendary swords based on their names should have a special addition to their right click or left click, like for example a glass sword having a glass effect slash, or ice sword freezing a target." One each for the legendary and the
mythical blades. Fair among players: a hold is short and never chains (whoever was held is safe for a while), against a player it only slows; no plain damage added; nothing through a guard or to an ally. Napoleon belongs to the locked Soul
fruit: untouched.

## 5. The last chapter (item 38), one release to a sweep, only after all of 37

a. lag and performance; b. multiplayer bugs; c. exploits, and the economy with the NPCs; d. the jar's size; e. commands: the unneeded ones removed, every operator's command locked to operators; f. structures: what can be used, looted or
triggered again, and what that allows; g. the mod at its limits, and no crash. "This is the end of a mod that has been in the making everyday for the past 4 months, dont fuck it up." Known already: late in the game money has little to buy but
islands; a sink of style is still wanted (the blades were the idea).

## Learned the hard way

- `tools/dev/tests.sh` with a name that does not exist fails for all of them, and it empties `$HEXWORK/tests` first. `full.sh` is green only when its log ends "Verified hexpiece-<version>.jar ... test suites pass." and holds no "FAILED" or
  "Exception in". No `quick.sh` and no edit under `src/` while tests or static checks run; two heavy jobs at once at most.
- `tools/grand_fleet_view.py` shares a file between its runs: one at a time.
- `HexTests` forbids the word "emeralds" anywhere in the sources (the money before the Hexes), comments too.
- The numbers up to 7.2.3 were used once: a release that bears one again is tagged `v<version>-experimental`. Never change release notes that are out: it publishes that version again.
- A new kind of file in the jar needs its prefix in `build.py`'s `NEW_PREFIXES`; the network's PROTOCOL (133 now) goes up only when a message or a registry changed.
- `tools/srg_shapes.py` and `tools/forge_patches.py` are never run by hand in the repository (they blank the proof files): `tools/dev/checks.sh proofs` runs them rightly, always with the word `proofs`.
- Several suites compare the source's text (`LandfallTests.wiring`, `HexTests` and more): a line that is only extended can fail one. Run `tests.sh all` BEFORE the full build is started, not beside it.
- `python3 tools/srg_names.py 'net.minecraft.pkg.Class#member'` prints the proof lines for `verify/api-allowlist.txt`. A picture new in the jar must also be on build.py's list of what may come in.
- Tests cannot use real items or saved data (the stubs throw): a server class is checked by its source text. The stub `Inventory` is no `Container`: use its list of stacks.

## Still open from before

- Should walls also stop those thrown by Thunder Bagua, the Phoenix's talon kick and some fruits' launches?
- Names for "Blazing Storm" and "Scorching Buzz Cut"; "Kingbreaker" is a provisional name. Whether one cut of the Murakumogiri may kill a player without armour.

## For HexB1tDev to check in game (rendered and tested in code, never seen in a running game; copy the world first)

- 2.2.9, once it is out: ask a husband or wife "Could you give me a hand?": sort chests ashore and aboard, cook with coal in a chest, make cannonballs, look into the bag; get hungry beside them; take them on a walk; see their
  health after a fight; a friend's chest and an unopened treasure chest must be left alone.
- 2.2.8: the Dead Reckoning's scope; bleeding between two players; every gun's new hold, first and third person; give a partner a pistol and a rifle.
- 2.2.7, with a friend: leave the game right after the other's blow (the purse falls); sink the treasure fleet together (a chest each).
- 2.2.6: wear a named treasure over armor, in a hug and a dance; die with it on (it stays).
- 2.2.5: coats and shirts through dodges, plunges and kicks; a woman player beside a townswoman, bare, in cloth and in iron.
- 2.2.4: put a ring, a chain, earrings and a crown on by using them, and from the log's Legend tab under Jewels; a second player sees them; dash, punch and dance with them; die and pick them up again. Give a
  partner a necklace, in swimwear too; see it gone at night and back by day; "About what you're wearing...": all four answers, and making up after borrowing everything. Sell a piece to the jeweler (the title is over the
  name; a town that is already there gets one after a while) and the same to a merchant.
- 2.2.3 and 2.2.2, with a friend: two Conqueror's wills clashing, with a weapon in hand too; two Kingbreakers meeting.
- 2.2.1, with a friend: the three cannons are equal: all recharge in 45 seconds, take 72 off a player's hull and 576 off a wild ship. Nature's Might hits hardest over a 2 second beam, the Gravitic Cannon is the widest and throws ships back but
  reaches 60 blocks, not 80, the Ice Blaster hits softest and freezes for 8 seconds. Seastone Cuffs: a fruit sleeps 7 seconds, nobody is bound twice within a minute, a Gear 5 already begun stays. Impact Dial: a tap
  just before a blow swallows it, the next use gives it back. Vivre Card: tears into four pieces that point to its maker. Eternal Pose: holds one island and doubles how fast the trade wind rises on the way.
- 2.2.0: `golden_den_den_mushi` in creative, held 2 seconds on an island with a town: everybody runs for a roof, two ships, 30 seconds of shells, nobody stuck in a pose afterwards, no block broken; lag.
- 2.1.9: a cannon on a gun of several ships: the beam out of the barrel while it turns; loot strewn in new chests and crates.
- 2.1.8: jewels sold to a noble; the rank's plate in chat, in the player list and over the head.
- 2.1.7, with a friend: a chest each after a warlord, loot of one's own in a ruin's chest, a relic each.
- 2.1.6: the trade wind after about 12 seconds straight out to sea, the next sea at 10,000 blocks, walking on deck at full speed, the warlords' new places.
