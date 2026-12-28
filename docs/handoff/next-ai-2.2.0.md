# HexPiece handoff: 2.2.0 (the Buster Call) at the door, 2.2.1 (the four finds) begun and parked

Read this first, then CLAUDE.md, then `docs/handoff/owner-requests-2.0.md` (the list; items 17 to 27 are the balance of the server). For how `tools/dev` works and what HexB1tDev
has taught about people, effects and previews read the sections of those names in `next-ai-1.8.6.md`; for the builder's standards read "THE BUILDER" in `next-ai-2.0.8.md` (it holds for
everything that is ever built again). Where they differ, this file is right. Answer HexB1tDev in English. Work on `main` (a session that starts on a branch of its own pushes with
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
- The ships are the favourite part of the mod: never lose or change the ones there are. HexB1tDev makes the ship, cannon and decoration models.
- No characters from the show as NPCs or bosses. Players are pirates; the Marines are NPCs. Shanks, the Imu fruit, the old Leopard and Galaxy Impact never come back.
- Turned down for good: Poneglyphs and Laugh Tale. "The final step of the mod": HexB1tDev will say when. Do not ask.
- Lag is what HexB1tDev fears most: everything new in a brain asks `MindBudget` first, everything new in the world has a time budget a tick.
- No flying body parts, no string fire, no glowing ground, nobody bending forward, no pose that stays stuck, no black impact lines, no ground tracers.

Keys and secrets, word for word:
- "Never open, print or cat the env file; run `onboard check` to verify the key."
- "Never ask for an API key in chat, and never accept one pasted there."
- "Never put the key in code, or in anything that runs in the browser."
- "Never run git clean or delete untracked files."
- Never make sounds locally as a stand-in for the sound service: when it fails, say so. HexB1tDev has been reminded once that its credits are used up (nine vault sounds borrow others): do
  not remind again.

## What HexB1tDev has said lately, and what it means for everything new

- **One tag to an item, never more** (2026-12-28, picture: `one-tag.jpg`). See the first job below.
- An item's icon is a drawn item: "not a bunch of blocks zoomed out".
- Loot lies strewn in a chest, never in tidy rows (`treasure/Strewn`).
- Nothing on a server is a race but the buried treasure: whoever took a real part gets a share of their own (`treasure/Shares`, `server/Payouts`, `server/RuinChests`).
- Found items are style and small helps, never plain damage; none of them breaks what players have built.
- Beams come out of the barrel, always. Men run and cower with their arms down (owner-requests-1.8.md, 13; ShieldTests holds it); women and children may flail.
- No hint lines over the hotbar. No light that shows the way in a trial (`/hp op solve` does the trials near an operator).

## State

| Version | What | State |
| --- | --- | --- |
| 2.0.9 to 2.1.5 | the whole list of `next-ai-2.0.8.md`, the towns made anew, ruined villages, buried treasure, gilded statues | live |
| 2.1.6 | closer seas, the trade wind, the warlords in their new places | live |
| 2.1.7 | fair shares, relics and ruin chests for each player | live |
| 2.1.8 | 64 jewels, tags of rarity and rank, higher prices, the new Hexes | live |
| 2.1.9 | the ancient cannons, strewn loot | live |
| 2.2.0 | the Buster Call, everybody panics, the cannons' new names | written and checked; its last full build was running when this was written |
| 2.2.1 | first the one tag, then the Seastone Cuffs, Impact Dial, Vivre Card, Eternal Pose | begun: icons drawn, no item written yet |

**Is 2.2.0 out?** `gh api repos/HexB1tDev/HexPiece/releases/latest --jq .tag_name` and `git log --oneline -3`.
- Its commit ("HexPiece 2.2.0 Experimental: the Buster Call") is on `main`: only see that its run ended green and `v2.2.0-experimental` is out.
- It is not, and `docs/handoff/buster-call-2.2.0.patch` is still here: `git am docs/handoff/buster-call-2.2.0.patch`, then `git rm` the patch and amend, `tools/dev/full.sh LOG`, push when green.
  What had passed on it: quick.sh, 34 suites (BusterTests, ShieldTests, AncientTests, TalkTests, BlockadeTests, HeartTests and the rest that touch it), proofs 0/0/0, static, locked, notice.

## 1. FIRST: one tag to an item, and the three cannons all equal (goes into 2.2.1)

HexB1tDev, 2026-12-28, with the MYTHICAL and LEGENDARY tags crossed out behind the cannons' names (`docs/handoff/one-tag.jpg`): "they're all equal, mention that in the prompt, and only 1 tag in
items, MAX".

The cause, read in the code (not yet changed): the plate ANCIENT is part of the cannon's name (`ancient/AncientCannonItem.m_7626_`), and `client/RankTooltip` then adds the tag of
`RankTag.rank(id)` behind every name, the cannons' as well.

What to do:
1. `chat/RankTag.rank`: null for an ancient cannon, so that ANCIENT is its only tag; the same wherever a name is shown (tooltip, news, spoils, chat, market). A test over every item of the mod
   that no name with a plate in it gets a second one, so that it never comes back (found items to come, jewels, maps, fruits, relics).
2. `ancient/AncientGun`: no cannon has a rank of its own any more: one colour for the three names (they are pink, gold, gold now, from `Rank.code`), no "mythical" or "legendary" about them
   in `says()`, the README, the lang file and new release notes (those of 2.1.9 stay as they are: changing them would publish 2.1.9 again).
3. Equal to find: `AncientGun.SHARE` {4, 4, 2} becomes the same for each. Whether anything asks `gun.rank` still (`FoundItem`'s constructor, AncientTests 317) is to be seen to.
4. Equal in worth: none may be the better cannon. Now: Nature's Might recharges 60 s, reaches 96, 32 to a hull and 14 to a body a beat over 2 s; the Gravitic Cannon 35 s, 56, 38 and 16 once, and
   throws ships; the Ice Blaster 45 s, 72, 9 and 5 a beat, and holds a ship for 8 s. Work out what each does to a hull in a minute with its throw or its hold weighed in, bring them
   level, write the numbers down in AncientTests, and tell HexB1tDev the three in one short line each.
5. Draw the three names with their one tag and send the picture (`tools/dev/ui.sh`, the ChatPreview; the first picture was made of those).

## 2. 2.2.1, the four finds: what is done and how the rest is meant

Parked in `docs/handoff/finds-wip-2.2.1.patch` (`git apply` it once 2.2.0 is on `main`; delete it in the commit that ships it):
- `tools/find_icons.py NAME... [--large OUT/]`, which models and draws the icons, and the icons: `seastone_cuffs`, `impact_dial`, and 16 frames each of `vivre_card_NN`, `vivre_card_burning_NN`
  and `eternal_pose_NN` (frames run clockwise from north, as the game's compass has them). The cuffs, the dial and seven of the frames were looked at and are good; look at all 48 in one sheet.
  It is meant to replace `tools/snail_icon.py` too (then set the comment in `build.py` that names it right), but whether it draws the snail exactly as it is now has not been compared.
- `tools/preview/FrightShots.java`: the "buster" scene (a street running for the houses).

The items, each a `treasure/FoundItem` (template: `buster/GoldenDenDenItem`; `PieceItems` beside GOLDEN_DEN_DEN; creative tab; `RankTag.rank`; model, lang, loot beside `BusterRules.found` in
VaultServer and CrateLoot; one tag each). The whole sea hears only of the legendary and above.
- **Vivre Card** (rare): used once it becomes a card of its user, to be given to a friend; it points to them and burns when they are badly hurt.
- **Eternal Pose** (rare): the first use sets it for good to the island one stands on; it points there. Both by item model overrides and the game's own `CompassItemPropertyFunction` (register:
  `ItemProperties.m_174570_`, client only), `shouldCauseReequipAnimation` → `slotChanged` so that the hand does not dip.
- **Seastone Cuffs** (legendary, used again and again): on a player (only where the server lets players harm each other: `Player.m_7099_`) or a fighter who is no boss and not spared: about 7 seconds
  without a fruit's powers, then a minute in which they cannot be bound again; the cuffs rest 60 to 90 seconds. A new effect "seastone" in `PieceEffects` (as `server/Rage`: no milk cures it).
  `FruitSea.under` stays what it is for the water (Wreck asks it too); a second question "taken by the sea" (under water or bound) is asked by `PikaMoves.inWater`, JikiMoves 147, ItoMoves 1745 and 1769, FruitKeyN
  133. `NikaJumpClient` 70 is locked: the Gomu and Nika fruits only through the general gate `server/Powers.refuse`; tell HexB1tDev that a Gear 5 already begun stays. Everyone sees the cuffs on them.
- **Impact Dial** (legendary): held up it swallows one blow in a short window (`LivingAttackEvent`), up to a limit, and the next use gives it back as a blast that breaks no block; rests about 20 seconds.
- New names of the game's that are needed, with their SRG (each wants a stub, a line in `verify/api-allowlist.txt` and its shape): `ItemCooldowns.isOnCooldown` m_41519_, `Item.interactLivingEntity`
  m_6880_, `Item.useOn` m_6225_, `Item.releaseUsing` m_5551_, `LivingEntity.getUsedItemHand` m_7655_, `getUseItem` m_21211_, `addEffect` with its source m_147207_, `ItemStack.setHoverName` m_41714_, `CompassTarget.getPos`
  m_234964_, `GlobalPos.of` m_122643_. There already: `addCooldown` m_41524_, `Player.getCooldowns` m_36335_, `stopUsingItem` m_5810_, `isUsingItem` m_6117_, `addEffect` m_7292_.

## 3. After it, one release each

1. **Jewelry to wear**: rings, chains, earrings and crowns that everybody sees on the one who wears them. The 64 pieces can only be sold so far (`jewel/`, catalogue in `input/jewels`).
2. **One named treasure to each vault, warlord and beast**, about 5%, seen on the body, the finder told to the whole server. As proposed and not turned down: a sun's halo behind the back (Sun vault), a
   dragon's eye necklace that glows when foes are near (Dragon vault), a tide crown to breathe and see under water (Deep vault), each warlord's coat or mask, a dragon-scale cloak (Pyrrhax), a black
   pearl (the Kraken). Style and small helps, no damage. One tag each.
3. **Balance, all the way through**: "Just balance the game so it's fair and no exploits, and it's actually fun to play and people have a reason to keep grinding." What brings Hexes and what
   takes them, whether anything can be bought and sold in a circle, taken twice, or farmed while others sleep; five players on one server are the measure.

## Still open from before

- Should walls also stop those thrown by Thunder Bagua, the Phoenix's talon kick and some fruits' launches?
- Names for "Blazing Storm" and "Scorching Buzz Cut"; "Kingbreaker" is a provisional name. Whether one cut of the Murakumogiri may kill a player without armour.

## Learned the hard way

- `tools/dev/tests.sh` with a name that does not exist fails for all of them, and it empties `$HEXWORK/tests` first: keep logs elsewhere. `full.sh` is green only when its log ends "Verified hexpiece-<version>.jar ...
  test suites pass." and holds no "FAILED" or "Exception in".
- The numbers up to 7.2.3 were used once: a release that bears one again is tagged `v<version>-experimental`. Never change release notes that are out: it publishes that version again.
- A new kind of file in the jar needs its prefix in `build.py`'s `NEW_PREFIXES`; the network's PROTOCOL (130 now, messages to 126) goes up only when a message or a registry changed.

## For HexB1tDev to check in game (rendered and tested in code, never seen in a running game; copy the world first)

- 2.2.0: `golden_den_den_mushi` in creative, held 2 seconds on an island with a town: siren, everybody runs for a roof, two ships with four Marines each, 30 seconds of shells, then the town comes out again and nobody
  is stuck in a pose; no block broken; the family beside its player spared; one ship sunk halves it; lag.
- 2.1.9: a cannon on a gun of several ships: the beam out of the barrel while it turns, is raised and kicks back; the ring that fills while it recharges; sneaking with empty hands takes it off; loot strewn in new chests and crates.
- 2.1.8: jewels sold to a merchant and a noble; the rank's plate in chat, in the player list and over the head; a flag raised on an island and what falls back when it goes down.
- 2.1.7, with a friend: a chest each after a warlord, nothing for a single blow, loot of one's own in a ruin's chest, a relic each.
- 2.1.6: the trade wind after about 12 seconds straight out to sea, the next sea at 10,000 blocks, walking on deck at full speed, the warlords' new places.
