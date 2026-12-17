# The Grand Fleet clothing: notes for integration

HexB1tDev's request: "Delete literally every single piece of clothing in the game, and add these ... make sure they adapt to the female
chest area and to all our animations (fruit, style, sword, etc)". Delivered as two commits, the deletion LAST and on its own:

1. **"The Grand Fleet: HexB1tDev's 30 outfits as wearable clothing, ..."**: the Grand Fleet added beside the old clothing (works alone).
2. **"The old clothing removed: the Grand Fleet is HexPiece's only clothing"**: every older piece removed. Take it or drop it as
   HexB1tDev decides (the Sea Living pack lists 57 legacy pieces to keep); the Grand Fleet works either way.

THE CREDIT RULE and POINT ONE stand: everything published is in HexB1tDev's voice, no trace of AI, commits as HexB1tDev with no
trailers, the disclaimers kept. The Grand Fleet is HexB1tDev's own work (CREDITS.md lists only third-party work; nothing added).

## What was built (commit 1)

- **Items**: 90 pieces, `hexhaki:sl_<outfit>_<slot>` (slots chest, legs, feet), exactly the ids of the Sea Living catalog
  (`Sea-Living/catalog.json` "outfits"), names from `Sea-Living/integration/en_us.merge.json` ("<Outfit> Top/Legwear/Footwear"),
  in the "HexPiece Armor" tab after the old pieces, outfit by outfit. No cloth or insignia items, no recipes (the Sea Living work).
- **Protection** (armor/GrandFleet.Tier, on the old clothing's conventions: cloth, leather's sound, mended with leather, enchantability
  15; a chest piece never under chainmail's 5; knockback on a legend's chest alone):
  - RECRUIT 5/4/2, no toughness, durability factor 13 (the Marine uniform's): Marine Recruit, East Blue Helmsman.
  - OFFICER 6/5/2, chest toughness 1, factor 25: Loguetown Officer, G-5 Smoke Chaser, Petal Lieutenant, Cobalt Fist, Black Cage,
    Winter Watch, Cipher Escort, Dawn Commodore, Royal Guard.
  - CAPTAIN 7/5/2, toughness 2/1/1, factor 33: Grand Inspector, Onyx Strategist, Pearl Crane, Red Wake, Desert Broker, Midnight Heart,
    Rebel Gale, Rose Carnival, Hawk at Dusk, Deep Sea Regent, Lunar Surgeon, Storm Empress.
  - LEGEND 8/6/3, toughness 3/2/2, chest knockback 0.1, factor 37 (netherite's numbers): Red Hound, Blue Pheasant, Yellow Monkey,
    Wisteria Tiger, Verdant Bull, Fleet Sovereign, Whale King.
  These ranks are a design choice (the pack and the catalog give none): HexB1tDev may want to confirm them.
- **Resources** (build.py `grand_fleet_assets`, both packs pinned by SHA-256): from `input/grand_fleet/GrandFleet-Full.tar.xz` the 180
  geometries and 60 atlases, under the pack's own namespace (`assets/hexpiece/geo|textures/grand_fleet/<outfit>/<fit>/...`); from
  `input/sea_living/Sea-Living.zip` (committed in the lead's branch at ebc6b537) the 90 icons (`textures/item/sea_living/sl_*.png`, 64 px)
  and item models. The pack's manifest is checked against the catalog (same 30 outfits in order, same mantles, same geometry per
  slot and fit). The pack's optional mantle clip is not packed (one driver: the pose's). Nothing extracted into `src/`.
- **armor/ClothGeo** (pure): a piece's Bedrock geometry built exactly as GeckoLib builds it (its vertex set, face corners, per-face
  UVs and flips, cube turns), carried into the player model's frame; root bones bound by name (armorBody + yoke + mantle -> torso,
  armorRight/LeftArm -> arms, armorRight/LeftLeg and armorRight/LeftBoot -> legs) relative to their authored pivots (Alex's arms on the
  2.5 px shoulder). The mantle's authored 11 degrees is not baked.
- **armor/ClothDrape** (pure; the game, the previews and the tests run it): lays a piece on the pose exactly as Minecraft,
  PlayerAnimator and bendy-lib draw the skin under it: each part's pose (ModelPart order: pivot, Z/Y/X, scale); the torso's cloth
  folded with bendy-lib's own fold (torso bend + body bend, upper half turned about the mid-torso, mitre joint, ported from
  `IBendable.applyBend`); both arms carried by the body bend (PlayerAnimator's `rotateMatrixStack`); elbows and knees folded with each
  limb's bend; a woman's build (hips 1.25, thighs 1.1, a wide skin's arms 0.75 as `FemalePlayers`); her bust (FemaleBody's wedge, its
  tip bouncing with `FemaleFigure.jiggle`) and, while she is carrying, her belly (the profile moved from FemaleFigure into FemaleBody,
  `BELLY_PROFILE`), the torso faces cut at every fold so the cloth takes the exact shape; normals from where the faces land.
- **Finding (why "adapt to all our animations" failed before)**: PlayerAnimator marks `HumanoidArmorLayer` as not an upper part
  (`ArmorFeatureRendererMixin`), so the armor layer's matrices never carry the body bend. The old `ClothesModel` assumed they did:
  its sleeves and upper torso ignored the body bend and its trousers were turned back the other way in every bent clip, while
  `tools/clothes_view.py` showed the intended result. ClothDrape applies every bend itself, and the preview runs that same code.
- **armor/MantleDrive** (pure): the one mantle driver. The pack's MantlePose walk pitch (11 at rest, +20 walking, +6 at full stride;
  the stride read from the limbs swung back, so a guard held out in front does not lift the coat), let down by the torso's forward
  lean (a crouch), eased (rise tau 1.5 ticks, settle tau 5 ticks, so `walkAmount` easing out on stopping settles the coat), never under
  the clearance: the least pitch at which every mantle face across a limb passes behind that limb's box (arms, legs, hips), so a kick
  thrown back or arms held behind the back lift the coat instead of going through it (capped at 80 degrees).
- **client/armor/GrandFleetClient + GrandFleetModel**: Forge's armour hook; the fit from the skin model (`slim` -> Alex; a sea fighter
  Alex, Shanks Steve; anything else Steve); the frame's pose read from the armor model (copied from the wearer's), the bends from
  `SwordLayer.bend` (PlayerAnimator), her build, bounce and belly, the mantle state per entity; drawn through `Bulk` into the armor
  layer's cutout render type (nearest texels). The atlas per fit comes from `GrandFleetItem.getArmorTexture` through a fit rule the
  client installs (server-safe: the item names no client class outside the DistExecutor lambda).
- `client/armor/ClothesUnder` hides the skin's jacket and sleeves under a Grand Fleet top and the trouser layer under its legwear
  (the cloth sits within a quarter pixel on its inner faces). `SeaFighterRenderer.Bust` does not draw a fighter's skin bust and belly
  through a Grand Fleet top (the top carries her shape).
- **Tools**: `tools/grand_fleet_view.py` (contact sheets: outfits x fits x female x poses, any views; poses stand, walk, walk2,
  walkmid, sprint, sneak, sneakwalk, stop, `clip:NAME@TICK` sampled by tools/anim.py) and `tools/preview/GrandFleetDump.java` (runs
  ClothGeo/ClothDrape/MantleDrive and folds the skin boxes with the same code).
- **Tests**: `GrandFleetTests`.

## The deletion (commit 2)

Removed: `armor/PieceArmor`, `PieceArmorItem`, `PieceMaterial`, `client/armor/ArmorClient`, `ClothesModel`; `art/clothes/` (115 baked
meshes and the atlas); `tools/wardrobe_bake.py`, `tools/clothes_view.py`, the wardrobe part of `tools/katana_mesh.py`; build.py's
`ARMOR_KEYS`, `ARMOR_ICONS`, `CLOTHES_*`, `clothes_assets`; the 57 item models, the 57 icons (`textures/item/armor/`), the 57 names;
`ArmorTests` (its creative-tab naming check moved to GrandFleetTests). The tab holds the Grand Fleet alone (icon: the Marine Recruit
Top); Marines wear the Marine Recruit set (no head piece any more). HexB1tDev's input files for the old clothing
(`input/wardrobe/`, `input/OnePiece_Armor_1.20.1.zip`) are kept unaltered, as the yokai fruits' inputs were; `git rm` them if wanted.

The 57 removed item ids: `hexhaki:` marine_cap, marine_shirt, marine_trousers, marine_boots, admiral_coat, blackbeard_coat,
doflamingo_coat, mihawk_coat, straw_hat, aces_flame_hat, sabos_goggle_top_hat, laws_spotted_cap, choppers_pink_cross_hat,
buggys_captain_hat, rogers_pirate_bicorne, usopps_sniper_cap, karasus_crow_mask, wano_pilgrim_kasa, sky_island_pilot_cap,
twin_cape_keepers_souwester, water_7_foremans_cap, shanks_black_captain_cape, dragons_hooded_cloak, whitebeards_captain_mantle,
wano_night_watch_cloak, alabasta_dune_cloak, kuja_serpent_cape, dressrosa_matador_cape, skypiea_cloud_mantle,
crocodiles_fur_collar_overcoat, kids_crimson_fur_coat, corazons_black_feather_coat, pedros_forest_cloak, drum_island_shearling,
zou_snow_scout_mantle, red_hair_quartermaster_pelt, elbaf_wolf_pelt_cloak, sabos_revolutionary_tailcoat,
sanjis_black_double_breasted_suit, luffys_red_vest_sash, laws_heart_pirate_hoodie, buggys_ringmaster_coat, brooks_concert_frock_coat,
heart_pirates_deck_coveralls, galley_la_shipwright_jacket, sabaody_bubble_mechanic_jacket, revolutionary_courier_bolero,
water_7_dock_boss_waistcoat, punk_hazard_thermal_parka, zoros_green_wano_robe, jinbes_wave_kimono, hancocks_kuja_dress,
robins_archaeologist_field_shirt, usopps_sniper_overalls, fish_man_island_coral_tunic, alabasta_oasis_wrap, elbaf_shieldbearer_tunic.
These are exactly the 57 the Sea Living catalog's "legacy" list names.

A save's old items: when a world saved with them loads, Forge finds no item for those ids, logs them as missing and reads their stacks
as empty: the pieces disappear from inventories, chests and armour slots (nothing crashes). Marines loaded from such a save have a bare
chest, and `SeaFighter.restore` -> `setup` dresses every bare-chested Marine in the Marine Recruit set, so they are re-dressed on load
(their old cap is simply gone). If HexB1tDev wants players' old pieces carried over, a `MissingMappingsEvent` handler could remap
them (e.g. the Marine shirt, trousers and boots to the Marine Recruit set); not done (it needs new Forge API proofs and HexB1tDev's
choice of what maps to what).

## Renders judged (all through the game's own drape code)

Rendered with `tools/grand_fleet_view.py` into `/tmp/claude-0/s/093592692837/scratchpad/cl/renders/` (session scratch; regenerate
with the commands below), each looked at, fixed and rendered again:
- `all_1.png`, `all_2.png`, `all_3.png`: all 30 outfits, Steve and Alex, standing, front / three-quarter / back.
- `t1.png`, `t2.png`: Loguetown Officer and Marine Recruit standing; the back's lettering and the left-breast pin read the right way
  round (the Bedrock x mirror handled).
- `female_stand.png`, `female_big.png`: Marine Recruit, Storm Empress, Loguetown Officer on the female body, both fits; the bust a full
  wedge under the shirt with the scarf and lapels riding on it. (First render showed a spike: shared corners of the cut faces were
  carried twice; fixed.)
- `sov_move.png`, `sov_walk_big.png`: Fleet Sovereign and Loguetown Officer standing, walking (both feet), mid-stride, sprinting,
  sneaking, sneak-walking, Steve and Alex. (First version lifted the coat to 55 degrees at a walk because the clearance used one inner
  face for the whole mantle; made per face: now 37-39 at a walk's peak, 28 mid-stride, 45-47 sprinting, 0 sneaking.)
- `clips_mantle.png`, `stance_big.png`: Grand Inspector in style_black_leg_stance, style_six_powers_rankyaku (Six Powers kick),
  style_brawler_m1_straight (Iron Fist punch), sword_advancing_cut (sword swing), gura_punch (fruit), style_black_leg_collier,
  style_six_powers_stance.
- `clips_bend.png`, `bend_big.png`: East Blue Helmsman and Cipher Escort in sword_advancing_cut@4 (20 degrees of body bend) and the
  Iron Fist straight, Steve/Alex, male/female: sleeves on the arms, the shirt folded with the torso, trousers on the legs.
- `female_moves.png`: Storm Empress on the female body walking, sprinting, sneaking, in the Six Powers kick and the Black Leg collier.

Commands (after compiling `src/main/java` into a classes dir):
`python3 tools/grand_fleet_view.py OUT.png --outfits=fleet_sovereign,marine_recruit --fits=steve,alex --female=0,1
--poses=stand,walk,sprint,sneak,clip:style_six_powers_rankyaku@5 --views=front,three,side,back --classes=DIR`

## Risks for integration

- Never tested in game. Points to watch: the cloth over the skin in first and third person; a slim skin wearing the Alex fit; a
  woman with a wide skin (Steve fit narrowed to her 0.75 arms); the coat in sneak and while riding/swimming/flying (not rendered).
- The Sea Living catalog's texture path for every fit is one shared `hexpiece:textures/grand_fleet/cloth.png` (a 2048 x 1024 RGB atlas
  in that pack, with its geometry re-mapped onto it). The geometry is identical to the Grand Fleet pack's (checked: only the UVs
  differ); this work uses the Grand Fleet pack's per-outfit, per-fit RGBA atlases (`GrandFleet.Outfit.texture`). When the Sea Living
  work lands, keep one pair: either these, or that pack's geometry with its shared atlas (change `texture()` then).
- `grand_fleet_assets` already packs the 90 Grand Fleet icons and item models from Sea-Living.zip: the Sea Living integration should
  extend it rather than pack those 90 again (build.py refuses an entry written twice).
- The mantle lifts to about 40 degrees in stances that hold the arms behind the back (Black Leg, Six Powers): that is the clearance
  keeping the coat over the arms instead of through them; HexB1tDev may prefer less (lower `MantleDrive.MOST` or the clearance).
- The fit rule: `GrandFleetItem.getArmorTexture` asks the client's rule, installed from `initializeClient`; on a dedicated server the
  rule stays Steve's (the texture is never asked there).
- `ModelPart.copyFrom` and the female scales: the drape sets her scales explicitly, so it does not depend on whether the armor model
  received them.
- After the deletion commit no head piece exists (the Grand Fleet has none); the Marines' cap is gone.

## Suites run

Compiled `src/main/java` with build.py's strict flags (`-Xlint:all -Werror`: clean); PieceVerify over the compiled classes on the
patched base ("every reference proven", server safety); build.py `check_srg_shapes` and `check_notices` (pass).
- Commit 1: GrandFleetTests 3331 checks passed; ArmorTests 1294 passed; BattleTests, ClashTests, FamilyTests, ProgressTests,
  SoruTests, SwordTests, WillTests pass.
- Commit 2: GrandFleetTests 3521 passed; every other suite that runs without the built jar passes. BeastTests, BossTests,
  CookingTests, DeckTests, DragonTests, EventTests, FleetTests, HudTests, LucciTests, TalkTests, TreasureTests, UshiTests and
  WildTests read the built jar's generated data (seafood, fleet, Kaku, Lucci, wildlife, dragon, maps) and stop on its absence in a run
  without the jar (their messages name the missing data): the lead's full build runs them.
- Not run: `python3 build.py` (the lead's).
