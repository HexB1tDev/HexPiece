# HexPiece handoff: 2.2.4 (jewelry one can wear) on main; next the main page, then the armor that shows skin

Read this first, then CLAUDE.md, then `docs/handoff/owner-requests-2.0.md` (the list; items 22 and 31 to 35 are the newest). Files here with a higher number (2.2.5 up to 7.x) are OLDER: the numbers
started anew. For how `tools/dev` works and what HexB1tDev has taught about people, effects and previews read the sections of those names in `next-ai-1.8.6.md`; for the builder's standards read "THE
BUILDER" in `next-ai-2.0.8.md`. Where they differ, this file is right. Answer HexB1tDev in English. Work on `main` (a session that starts on a branch of its own pushes with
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
- Render, look at and fix every visual change until it is right. A GIF shows exactly what the game shows.
- LOCKED: the Nika fruit and the Soul fruit, with the art and sounds they share (`tools/dev/locked.sh` must end "locked: ok"). The Bajrang Gun at sea was the one exception, and it is done.
- THE README IS LOCKED (HexB1tDev, 2026-12-28: "henceforth, the read-me is forever locked and not to be touched again unless controls change, this is to be written in the handoffs from now on").
  README.md, the front page as it stands since section 1 was done, is never edited again, not for a new feature, a new number or a new picture. The one exception: the controls change. It names no counts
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
| 2.2.0 | the Buster Call, everybody panics | live |
| 2.2.1 | one tag to an item, three equal cannons, the four finds | live |
| 2.2.2 | Kingbreaker's new charge | live |
| 2.2.3 | the storm between two Conqueror's wills (effects only, the poses stayed) | live |
| 2.2.4 | jewelry to wear, the partner's jewelry and talk, the jeweler | on `main`; every suite, the proofs, the static checks and the full build passed here; see that GitHub's run ended green |

**Is 2.2.4 out?** `gh api repos/HexB1tDev/HexPiece/releases/latest --jq .tag_name` says `v2.2.4-experimental` once its run has ended green, and
`gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=main&per_page=2" --jq '.workflow_runs[]|[.head_sha[0:7],.status,.conclusion]|@tsv'`. If it is red, that comes before everything else.

Nothing is parked and nothing is half written. The main page (1) is done and locked. The order: the body under the clothes (2), the named treasures (3), the economy (4), the guns (5), the spouse who helps (6).

## 1. The main page (README.md): DONE, and locked (see "Standing directives")

HexB1tDev, 2026-12-28: "properly fucking organize the main page, its a mess (the read me)".

What is wrong with it: 915 lines, 77 KB, 14,000 words on one page. The guide is written into the front page: "8. Starting a family" has 169 lines, "5. Hexes" 122, "6. Building a ship" 63, the keys 62. The
same things are told twice (Home's list, About, Instructions), and every release added another paragraph wherever it fitted.

How it is meant (a proposal, nothing of it is begun):
- A front page that is read in two minutes, 150 to 200 lines: banner, one sentence, the disclaimers, download, requirements and how to install, eight to ten features of a line or two each with one good
  picture, where to begin (the first hour), links to the guide, Important, credits.
- The guide in pages of its own, `docs/guide/*.md`, one to a subject (Devil Fruits, Haki, fights and bosses, ships, treasure and vaults, Hexes and trade, quests and career, crews and enemies, family,
  keys), each linked from the front page and back to it, with a list of its sections on top.
- Nothing true gets lost: every fact of the README lands in exactly one page. Check it by going through the old file section by section, not from memory; numbers come from the code where in doubt.
- It has to stay: every disclaimer (One Piece, Mojang), the whole Important section with its paragraph on AI, the licences and credits. `WorldTests` (about line 410) wants the villages' credit on README.md
  and CREDITS.md both (kogtyv, the link to the pack, MIT); `tools/readme_gallery.py` makes the gallery's pictures. Keep the anchors that LEGAL.md, CREDITS.md and the release notes link to.
- It is published text: the credit rule holds. Check every link and picture, and look at it as GitHub renders it (`gh api -X POST markdown` renders a text).
- It changes no code and needs no version of its own: push it to `main` alone, or with the next version. Then show HexB1tDev the new front page as a picture.

## 2. The body under the clothes (items 32 and 34, one release)

"a lot of armors still have the player's chest popping out or skin showing when doing an animation" and "make sure the player if picking female also has the same body as a npc female (medium chest)".

Read so far, NO CAUSE PROVEN:
- `client/render/FigureLayer` draws a female player's bust with `torso.translateAndRotate`; the fold of a bent torso comes only from what PlayerAnimator turns the whole layer by. The body's own box is folded in
  its own frame. The two are the same only while the torso itself is not turned: a clip that turns AND bends it may push the bust off the chest. This is the first suspicion to measure.
- That layer draws nothing as soon as the chest slot holds anything: under any chest piece that draws no bust of its own (iron to netherite, an elytra) a female player is flat. The Grand Fleet draws her bust itself.
- The Grand Fleet's cloth (`client/armor/GrandFleetModel`, `armor/ClothDrape`) lies within a quarter pixel of the skin on its inner faces, and `client/armor/ClothesUnder` hides the skin's outer layer under it. With 3D
  Skin Layers the voxel jacket does not bend (`client/render/OuterLayers`, past 8 degrees the flat one is drawn).
- Vanilla armour goes through `client/armor/ArmourFollowsBody` and is bent by PlayerAnimator like the body.
- `tools/grand_fleet_view.py` folds the skin AND the cloth with ClothDrape's code: a difference between ClothDrape and the game's own fold never shows in it. That is why it looked right in the previews
  (looked at: the Loguetown Officer's coat in `style_six_powers_rankyaku` at ticks 6 and 12, men and women).
- A player's bust is `FemaleBody.PLAYER` = 1.25; the women of the sea have 0.65 to 1.95 by `npc/Build.chest`, 1.30 in the middle, and a height, a breadth, shoulders and hips of their own (`npc/Stature`, `Build`), which
  a player has not. Both get the curves of `client/render/CurvedBody`.
How to go on: write the game's own fold (bendy-lib's and PlayerAnimator's, from their sources on Maven or GitHub) into a test beside ClothDrape's and compare them; then measure over every clip of
`player_animation` and every chest piece how far skin stands out of the cloth, worst first; draw a player beside a townswoman, front and side, bare, in cloth and in iron. A test keeps it. Send the before and after.
If the measurement finds nothing, ask HexB1tDev for one screenshot with the armour's name before changing anything.

## 3. One named treasure to each vault, warlord and beast

About 5%, seen on the body, the finder told to the whole server. As proposed and not turned down: a sun's halo behind the back (Sun vault), a dragon's eye necklace that glows when foes are near
(Dragon vault), a tide crown to breathe and see under water (Deep vault), each warlord's coat or mask, a dragon-scale cloak (Pyrrhax), a black pearl (the Kraken). Style and small helps, no damage. One tag
each. The places and the drawing of the jewelry carry them (`jewel/Wear`, `JewelMesh`, `client/jewel/JewelLayer`); a coat needs a place of its own. Loot goes through `treasure/Shares` and `server/Payouts`.

## 4. The economy and every exploit, for five players

"Just balance the game so it's fair and no exploits, and it's actually fun to play and people have a reason to keep grinding." What brings Hexes and what takes them, whether anything can be bought and
sold in a circle, taken twice, doubled by dying, trading or giving, stolen, or farmed while others sleep. Tell HexB1tDev what is found, worst first, then change it, with tests.
New since the last look and to be weighed with the rest: the jeweler pays 0.8 of a piece's worth and a merchant 15% less (`market/Goods.share`), nobles outbid both for the finest; a jeweler can be
robbed like any trader (60 to 80 Hexes, 5 to 12 gold nuggets); worn jewelry falls on death; a partner's pieces fall where the partner dies.

## 5. The Grand Line Armory (item 31)

The pack is `input/armory/HexPiece-Grand-Line-Armory.zip` (its contents only in a folder of their own; never run its scripts). Six guns, three pistols and three rifles: a rarity each, one shot at a time, far more damage and an effect of
their own (fire, a cloud's trail, water drops), found in crates and chests as the cannons are, and as seldom ("they're RARE not meant to be found easily"). All pistols can be given to the
spouse, who is hugely surprised and uses them. The Dead Reckoning has a scope that zooms further. "all rifle holding positions are still horrible so these have to be redone", "Pistol holding is also mid": new holding poses for all guns, first
and third person. The Dead Reckoning's text in the pack names Laugh Tale: reword it. Code: `gun/*`, `client/gun/*`, `client/npc/GunArms`, `gun/GunAnims`, `GunAimView`, `RifleAimView`; build.py GUN_KEYS, `tools/katana_mesh.py`.

## 6. The spouse who helps (item 33)

"The npc Exploration with the player and helping on day to day tasks like chest sorting/in the ship or not, cooking, crafting etc has to be improved so that the player can use the spouse for more than love."
See what there is first (`npc/`, `mind/`, `server/CosyServer`, the talk's choices in `npc/SeaTalk.Choice`): then propose the jobs shortly to HexB1tDev, one release or two. No item may be lost or doubled in a
chest somebody sorts, nobody else's chest is touched, and MindBudget is asked first.

## What was made in 2.2.4, for whoever touches it

- `jewel/`: `Wear` (six places packed into one int), `Smith`, `WornArt`, `CrownArt`, `JewelMesh` (the 3D pieces), `Worn` (laid on a pose), `Habit` (when a partner wears them). `client/jewel/JewelLayer`, `cosy/CosyJewels` (while two hold
  each other), `server/JewelServer` (the player), `server/JewelGifts` (the partner, the talk, the jeweler's own pieces), `npc/JewelLines` with `talk/jewels.txt`. The jeweler: `SeaTalk.Trade.JEWELER`, looks 197 to 200. Tests: `WornTests`.
- Pictures: `tools/dev/jewels.sh art|gift|sellers|body ...` (how, at its top); pages: `tools/dev/ui.sh OUT.png COLS legend legend-jewels-pack`, the market is on page `masteries`.
- Not looked at: jewelry while kneeling for a proposal or star gazing, and over a netherite chestplate.

## Learned the hard way

- `tools/dev/tests.sh` with a name that does not exist fails for all of them, and it empties `$HEXWORK/tests` first. `full.sh` is green only when its log ends "Verified hexpiece-<version>.jar ... test suites pass." and holds no "FAILED" or
  "Exception in". No `quick.sh` and no edit under `src/` while tests or static checks run; two heavy jobs at once at most.
- `tools/grand_fleet_view.py` shares a file between its runs: one at a time.
- `HexTests` forbids the word "emeralds" anywhere in the sources (the money before the Hexes), comments too.
- The numbers up to 7.2.3 were used once: a release that bears one again is tagged `v<version>-experimental`. Never change release notes that are out: it publishes that version again.
- A new kind of file in the jar needs its prefix in `build.py`'s `NEW_PREFIXES`; the network's PROTOCOL (132 now) goes up only when a message or a registry changed.
- Tests cannot use real items or saved data (the stubs throw): a server class is checked by its source text. The stub `Inventory` is no `Container`: use its list of stacks.

## Still open from before

- Should walls also stop those thrown by Thunder Bagua, the Phoenix's talon kick and some fruits' launches?
- Names for "Blazing Storm" and "Scorching Buzz Cut"; "Kingbreaker" is a provisional name. Whether one cut of the Murakumogiri may kill a player without armour.

## For HexB1tDev to check in game (rendered and tested in code, never seen in a running game; copy the world first)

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
