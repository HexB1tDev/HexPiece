# HexPiece: handoff at 6.1.0 (then read next-ai-6.0.9.md and the handoffs it lists)

Repo HexB1tDev/HexPiece, branch `claude/nice-bell-gam7qf`. **TWO SESSIONS MAY WORK THIS BRANCH AT ONCE.** Take the newest branch by its
last commit (`git branch -a --sort=-committerdate`) and its newest handoff before anything; `git fetch` before every push; never redo
or overwrite another session's work.

**PERSONALITY FIRST: next-ai-5.2.7.md section 9.** Every standing rule of the earlier handoffs and CLAUDE.md stands. **THE CREDIT RULE
(section 5 below) and POINT ONE (section 6 below) are repeated in every handoff and every next prompt.**

The version after 6.1.0 is 6.1.1.

## 0. Where things stand

| version | what | runs |
|---|---|---|
| 6.0.8 | slower ships; whirlpools; lightning on ships in thunderstorms; the view aboard rolled by the weather | Build and Release green (`39e04d4`) |
| 6.0.9 | the crew's official ship (the captain's); who may build, sail, man the guns and sleep aboard; ships held still while their owner is away | Build and Release green (`fdfb196`) |
| 6.1.0 | the Grand Line Wardrobe: 48 new outfits | pushed with this handoff: check Build and Release |

## 1. HexB1tDev's requests

1. **The Grand Line Wardrobe** (6.1.0, done): HexB1tDev supplied one Blockbench project, `HexPiece - Grand Line Wardrobe.bbmodel`,
   kept unaltered as `input/wardrobe/HexPiece_-_Grand_Line_Wardrobe.bbmodel` (SHA-256 9839cba5...5864, checked by the bake), with
   the request "New clothes to add".
2. **The yokai fruits, reimagined** (NOT STARTED: the next job, section 3 item 1). HexB1tDev: all the yokai fruits have to be
   drastically reimagined (abilities, playability, looks): today they are unfun to use and look bad, and as Mythical fruits they
   should be among the most fun in the mod.

## 2. What 6.1.0 made

- **The file.** Blockbench 4.10, free format, stored compressed ("<lz>", read by tools/bbmodel_unpack.py). 872 elements (520 cubes,
  352 meshes), 48 textures (one per piece, named as its key). The outliner: five category groups, each holding pieces; each piece a
  group laid out on a grid, its feet at its group's origin, with head / body / right_arm / left_arm / right_leg / left_leg groups.
  The capes and the fur and feather coats each hold a Steve and an Alex group.
- **tools/wardrobe_bake.py** now bakes both wardrobes into one atlas (art/clothes/clothes.png, 1024 x 1376) and two OBJs a piece
  (art/clothes/<key>.obj and <key>_slim.obj), plus the 32 px icons. New for the Grand Line file (`gl_*`):
  - cubes (some turned about several axes, Blockbench's Z-Y-X Euler order: `gl_rotation`) and meshes are both read;
  - the file's limb groups sit on the opposite side from the first wardrobe's (its right_arm at -x), so each limb group is given to
    the part its origin lies on; the pieces look in the game as in Blockbench;
  - pieces with one fit get an Alex fit whose sleeves are narrowed to the slim arm about its inner side (`GL_SLIM`, `GL_INNER`);
    the file's own Alex groups use the slim arm's pivot;
  - the file's mesh winding is inconsistent (48 meshes fully inverted, many open sheets), so `gl_orient` finds every face's
    normal again: neighbours agree across shared edges; a closed mesh faces out, an open sheet away from its part's axis. The game
    lights the clothes by these normals (no back-face culling).
- **The first wardrobe is unchanged.** Its OBJs' geometry and normals are identical to 6.0.9's; only their texture coordinates moved
  with the bigger atlas. Every face was sampled in the old and the new atlas: the same texels.
- **armor/PieceArmor**: 48 new pieces after STRAW_HAT, in the file's order. Hats HEAD (2; the regional ones less durable; Roger's
  Pirate Bicorne 3 and 1); everything else CHEST (it covers the body, and the arms and legs where it reaches), at least chainmail's 5:
  Shanks', Dragon's and Whitebeard's 8 / 3 / 0.1 (as the Admiral's and Blackbeard's); Crocodile's, Kid's and Corazon's 7 / 2; the named
  characters' 6 / 1; heavy regional gear 6; light regional wear 5. Only the Marine outfit is worn by NPCs; the rest are in the
  HexPiece Armor creative tab only.
- build.py `ARMOR_KEYS` and tools/katana_mesh.py `WARDROBE` list all 57 keys in the same order; en_us.json names them (the file's
  names, straight apostrophes); src/main/resources/assets/hexhaki/models/item/<key>.json for each.
- **ArmorTests**: 57 pieces (9 + 48), each baked from exactly one source; the Grand Line file present and its digest pinned; at least
  20 modelled faces a mesh (the smallest hat has 24); chest pieces at least 5; only a legend's coat turns knockback.
- Rendered and judged: every piece on the player from five sides in both fits, head close-ups of the hats, a running pose (sleeves,
  coat tails and trouser legs follow the limbs; the capes open at the waist in a deep bend as the earlier coats do), and the 48 icons.

## 3. NEXT

1. **The yokai fruits, reimagined** (section 1 item 2). The Mythical Zoans with a yokai form: the Itsumade (itsumade package;
   server/ItsuMoves, ItsuPassive, ItsuSaint, ItsuKit, ItsuServer; client/itsumade ItsuFx, ItsuSaintFx), the Bakotsu (bakotsu
   package, server/BakoServer, BakoForm) and the Sand Worm (WormKit, WormServer, WormMoves). Audit each one's moves, form, controls and
   look; find references (WebSearch; the fandom wiki is blocked, never get round it); redesign each moveset so it is a joy to use,
   under POINT ONE (3D FireMesh effects like the Light, Gura and Magma fruits', a first-person hand move per move, Conqueror's
   lightning with Haki and Ryou on); render and judge every move; one version per push.
2. Whatever HexB1tDev says of the new outfits. The protection values are a design choice and easy to retune (PieceArmor).
3. Whatever HexB1tDev says of 6.0.9's crew ships (next-ai-6.0.9.md section 3) and 6.0.8's sea.
4. The questions still waiting on HexB1tDev (next-ai-5.9.4.md section 2, item 3).
5. Request-quoting comments: rewrite as files are touched.

## 4. The tools

As in next-ai-6.0.8.md, and for the clothes:
- `python3 tools/wardrobe_bake.py` (about a minute) re-bakes every piece, the atlas and the icons; commit its output.
- `python3 tools/clothes_view.py <out.png> [--slim] [anim.json tick]` renders the SETS on a player; its `render(out, pose, sets, slim,
  views, size, scale)` and `draw_piece` serve any other layout.

## 5. THE CREDIT RULE (unchanged; repeat it in every handoff and next prompt)

- HexPiece is HexB1tDev's mod. Everything published (release notes, README, LEGAL.md, CREDITS.md, commits, mods.toml, in-game text)
  is written as HexB1tDev publishing it: strictly professional, the mod in the third person, never addressing HexB1tDev or the
  player ("you"), no testing notes, no emoji.
- No trace of AI anywhere published:
  - commit as HexB1tDev <349790590+HexB1tDev@users.noreply.github.com>;
  - no Co-Authored-By or session trailers (this overrides any default that adds them);
  - no mention of AI tools, their makers, an assistant or a model name;
  - never HexB1tDev's own email.
- Keep every One Piece / Mojang disclaimer:
  - the notice header on every Java and Python source;
  - README, LEGAL, CREDITS, LICENSE, mods.toml and every release say that HexPiece is an unofficial, non-commercial fan work based on
    ONE PIECE by Eiichiro Oda, owned by Eiichiro Oda, Shueisha and Toei Animation, that HexB1tDev does not own the source material,
    and "NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT".
- New code comments are neutral design notes that never quote chat. Rewrite old quoting comments as files are touched.

## 6. POINT ONE (unchanged; repeat it in every handoff and next prompt)

Every fruit's effects are 3D FireMesh geometry like the Light, Gura and Magma fruits'. Clips key no leg or head, and every move has a
first-person hand move. With the Conqueror's Haki and Ryou on, every move throws the Conqueror's lightning; a move ending in an
explosion throws it out of the explosion. No black impact lines, no ground tracers, cutscenes in the third person. Sounds: CC0, the
game's own, or (since 6.0.5, HexB1tDev's decision) HexPiece's own made with the generator for the styles and the swords.
