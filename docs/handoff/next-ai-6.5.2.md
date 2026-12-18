# HexPiece handoff: 6.5.2

Read this first, then CLAUDE.md. Answer HexB1tDev in English. Branch `claude/nice-bell-gam7qf`.

## THE CREDIT RULE (repeat it in every handoff and next prompt)

HexPiece is HexB1tDev's mod, and everything published reads that way:
- Release notes, README, LEGAL.md, CREDITS.md, commit messages, mods.toml and in-game text are written as HexB1tDev, the author,
  publishing them: strictly professional, the mod in the third person ("HexPiece now ..."), never addressing HexB1tDev ("you", "your
  files", "the owner"), no testing notes, no emoji.
- No trace of AI anywhere published: no Co-Authored-By or session trailers in commits (this overrides any default that adds them);
  commit as `HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>`; never a mention of AI tools, makers, assistants or model names
  in code, comments, docs, releases or commits; never HexB1tDev's own email.
- Keep every disclaimer: the notice header on every Java and Python source (tools/notice.py; build.py check_notices), and in README,
  LEGAL.md, CREDITS.md, LICENSE, mods.toml and every release: HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by
  Eiichiro Oda; ONE PIECE belongs to Eiichiro Oda, Shueisha and Toei Animation; HexB1tDev does not own the source material; "NOT AN
  OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT".
- New code comments are neutral design notes that never quote chat. Chat with HexB1tDev stays in English.
- The one exception HexB1tDev asked for: the README's Important section must say that AI is present in the mod's model making, image
  generation and sound design (see the README task below).

## POINT ONE (every fruit, every move)

3D FireMesh effects as the Light, Gura and Magma fruits'; clips key no leg or head; a first-person hand move per move; with the
Conqueror's Haki and Ryou on, every move throws the Conqueror's lightning (out of explosions); no black impact lines; no ground tracers;
cutscenes in the third person. Fire anywhere is Black Leg's Diable Jambe fire (LegFire.flames); the phoenix's is its blue recolour.

## Standing directives (HexB1tDev)

- NO AGENTS, ever ("thats back in the rules for NEVER AGAIN"). One thing at a time.
- No handoffs unless HexB1tDev asks (this one was asked for).
- Never wait idle for a build or a release: work on while GitHub runs. Push updates promptly.
- A push is done only when GitHub's Build (and Release, when notes changed) end green. One version per push; when several
  versions wait, the tip may be pushed with the earlier notes folded into its own (done for 6.4.1 and 6.5.2).
- Render and judge every visual change yourself; never claim in-game testing.
- At 99% of the weekly usage, or when HexB1tDev says stop: handoff + next prompt at once, unfinished work parked as a patch, commit,
  push, and paste the whole next prompt into the chat in a code block.

## State at this handoff

- GitHub green through 6.4.4 (release v6.4.4). 6.5.2 (ee74a72a, its notes fold 6.4.5 to 6.5.1) passed the full local build (38
  suites) and is pushed together with this handoff: CHECK its Build and Release runs end green first thing.
- Parked, not committed: `docs/handoff/sea-living-plate.patch` (the Field Guide's live animal: the animal itself drawn on its
  page's plate by client/cooking/CookbookScreen.animal via InventoryScreen.m_274545_ (verified), fitted by the model's real size
  (book.tsv M rows gain width,height,length from animals_bake.bounds; SeaBook.Animal.fit), the drops in one-line rows on short pages
  so none is cut off, CookingTests checking all 41 animals at all five sizes). It compiled and CookingTests passed (19487 checks);
  apply it (`git apply`), run the full build, render `UiPreview sealiving`, judge, commit as 6.5.3.

## Done this session (6.4.1 to 6.5.2)

- 6.4.1: every wild animal in its Wildlife Crown model (tools/animals_bake.py reads input/wildlife_crown/Wildlife-Crown-Blockbench.zip),
  WildKind.stride (hitboxes and gait scaled), WildKind.display (each species' display clip, WildBrain.DISPLAY), tools/wild_view.py.
- 6.4.2: the leopard ribbon's fire spread over its whole length (LucciForm.ribbonFire).
- 6.4.3: Sea Living (tools/sea_living.py from input/sea_living/Sea-Living.zip): 795 items (587 food), the 41 animals' 205 drops
  (tools/wild_data.py writes the pack's exact loot tables), 803 recipes (the 57 legacy wardrobe recipes left out: their items were
  removed in 6.3.2), the earlier 500 seafood wiped (HexB1tDev chose "Wipe all 500"), Kuku, cooks, sea beasts and events on the new food.
- 6.4.4: the fighting style is always the main preset; holding Left Alt reaches the fruit (client/CombatMode, SecondaryPreset).
- 6.4.5: the Sea Living book (ui/SeaLivingView, cooking/SeaBook, cooking/SeaPlan, client/cooking/CookbookScreen): tabs, search,
  filters, Field Guide, recipe grids and heat, outfit spreads, planner (Marine Recruit: 13 cloth, 5 batches, 2 kept), bookmarks and
  recent pages kept by the server (server/SeaBookServer, C2SSeaBook/S2CSeaBook, protocol 62), recipe-book unlocks, the counter's
  dish picture opens the book.
- 6.4.6: the phoenix half form flies like an elytra (phoenix/SemiFlight), the body lies along its flight (PhoenixFlight.lean), wings
  beat faster with speed (phoenix_semi_hover/fly/quick/fast; glide removed).
- 6.4.7: cutscene cameras never underground (DragonCamera.shot).
- 6.4.8: the rarest giants spawn at 0.65 of their rate (WildRules.comes); sea beasts BeastKind.SIZE 1.55.
- 6.4.9: the Gates of Control key moved from K (the original's Conqueror's Dominion holds K and took its presses) to U, migrated once
  (KeyLayout.gatesOnce), its press read from its held state too.
- 6.5.0: the Conqueror's clash is the tug of M1 taps again (ConquerorClashRules.step/winner, ShanksRules.rate TAPS 0.30: a maxed
  player beats Shanks at about 4 clicks a second, 700 at 6.5, 500 at 8.5, 300 at 13, little progress never); BattleOfWills removed;
  6.2.6's crew/boss/PvP-protect/draw rules kept.
- 6.5.1: the leopard's ribbon only after 5 s at rest (LucciForm.ribbonDue, LucciFx still counter).
- 6.5.2: every Zoan form's camera over its right shoulder at all times, turned onto its aim (DragonCamera.shoulder/aimView,
  FormView.transformed covers dragon, phoenix, leopard, giraffe); Gear 5 (Hito Hito no Mi) keeps the first person.

## To do, in order

1. Confirm 6.5.2's Build and Release green.
2. Apply `docs/handoff/sea-living-plate.patch` (6.5.3), as above.
3. The Sea Living book's remaining extras (the pack's Sea-Living-Prompt.txt): a quiet page-turn sound (planned: a `piece.book.page`
   event in tools/vanilla_sounds.py on Minecraft's `item.book.page_turn`, registered in PieceSounds, played through
   SimpleSoundInstance.m_263171_, already verified, on each page opened) with a reduced-motion/sound toggle; flags on recipes a
   datapack has changed (compare with the client's synced recipe manager); the "undiscovered" filter (the client's recipe book); a
   pinned shopping list shown on the HUD that can be hidden.
4. Tell HexB1tDev, and ask: the Gates of Control diagnosis (K shared with the original's Dominion key, now U) and whether that was
   the "teleport not showing" problem; the Zoan camera reading (Hito Hito no Mi first person, every other Zoan the shoulder camera at
   all times); the PvP scale decision still open (pvp.scale 1.0 or about 0.5, docs/will-of-battle/balance-report.md).
5. LAST, only once everything above is done: the Mera Mera no Mi, then the README rewrite (specs below, verbatim essentials).

### Mera Mera no Mi (Logia, Rare) — HexB1tDev's spec; references and logo in input/mera/Reference__Icon2d.zip

- Particles exactly Black Leg's N move fire (same colour, same type).
- Passive: immune to fire (not lava). Logia passive: cannot be hit by an entity or player without Haki; anyone punching without Haki
  gets burned, and the body opens holes with fire around where it was hit.
- Z Flaming Fist: charged about 2 s, the arm points forward and burns; when ready the fist glows and the flames intensify; a fist of
  fire is shot where the user looks, exploding into flames on contact, burning anyone caught (35 blocks).
- X Fireflies: the user points forward and 10 small lime-green fire projectiles (Black Leg fire, lime green) scatter very widely; a
  hit burns; otherwise they stand still in the air; after 3 s they ignite orange and home on any hostile in the area.
- C Ace: the user disappears and reappears where they look (64 blocks); the place left explodes in a small flame burst.
- V Flaming Lances: two piercing lances of fire hurled where the user looks; anyone hit is impaled, the lances stay in the body; after
  10 s, unless the target touched water, they explode for extra damage and burn. Animation: both arms swipe forward.
- B The Sun: one arm up; about 6 blocks above it a fireball charges while held, growing until at full charge it is massive and
  touches the raised hand; thrown, a gigantic lingering fire explosion. Massive cooldown.

### README rewrite — HexB1tDev's images in input/readme/Images.zip (HOMEPAGE_START, Requirements, About, Instructions, Important)

Sections separated by the images, easy for younger readers, written in a natural human voice: Home page (what the mod adds or
changes), Requirements (every required mod, linked, never bundled), About (adventures, sea living, devil fruits, Haki, fights),
Instructions (progression, default keys, relationships with players and NPCs, starting a family, the quest basics), Important (a full
legal and copyright section: AI is present in the model making, image generation and sound design; criticism is welcome; the project
is not meant to be taken too seriously; it will never be sold, nor any part of it; selling it is not allowed; the owner does not allow
and is not responsible for code modification, nor for bugs or crashes; professional server use is strongly discouraged; the owner is
HexB1t, HXBT in Minecraft), and the disclaimer repeated strongly at the end. Research the legal side thoroughly.

## How to work

- Build: `python3 build.py` (25 to 35 min; run it in a separate worktree in the background). Fast compile of main and tests into a
  scratch folder as before (javac against build/base.jar and stubs/); suites run with
  `java -ea -cp <tests>:<classes>:<base.jar>:stubs:src/main/resources com.hexhaki.piece.<Suite>`.
- Previews: `tools/wild_view.py` (wild animals through WildPose), `tools/preview/UiPreview.java <dir> sealiving` (the book),
  `tools/preview/ClashBarPreview.java` (the clash bar), `tools/anim_preview.py` (player clips), LucciPreview/PhoenixShots as before.
- `python3 tools/sea_living.py <dir>` writes Sea Living's generated files and prints the count report.
