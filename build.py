# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Patch the original HexHaki 2.1.0 JAR, compile the HexPiece expansion and verify the result.

The original Gradle project was never available and Minecraft cannot be downloaded in the cloud sessions, so (as in HexGhoul) the
build works on the supplied jar itself. Pipeline (Java 17+ and Python 3, no downloads):
  1. check the version rule (x.y.0 .. x.y.9, then x.(y+1).0) and the SHA-256 of the supplied 2.1.0 JAR,
  2. compile and run the ASM patcher (patch/PiecePatch) -> build/base.jar,
  3. compile compile-only API stubs (stubs/) -> build/stubs   (never packaged),
  4. compile src/main/java against build/base.jar + stubs with --release 17 -> build/classes,
  5. assemble build/hexpiece-<version>.jar with src/main/resources (lang keys and sound events merged, animations replaced),
  6. verify bytecode, every external API reference, server safety (patch/PieceVerify) and the archive scope; every SRG member's
     descriptor against MCPConfig's (verify/srg-shapes.txt, 2.5.1),
  7. check the Imu fruit is gone from the code while its assets are kept,
  8. compile and run the pure-logic tests in src/test/java.
The owner's katanas (input/Hex_Katana_Atelier_1.20.1.zip, 2.1.4) are packed into the jar at step 5 (tools/katana_mesh.py: every OBJ
whole, as compact meshes; the atlases as they are; one item model per katana), cached under build/ by the zip's SHA-256.
"""
from pathlib import Path
import hashlib
import io
import json
import os
import re
import shutil
import struct
import subprocess
import sys
import zipfile

ROOT = Path(__file__).resolve().parent
VERSION = "2.5.9"
# What a release of this version is called after its number (its GitHub releases' titles; "" for none): "HexPiece 1.0.0 Experimental".
# A release with a name of its own ("HexPiece Chapter 1") bears that alone: its notes' heading says so (.github/release-notes-<version>.md).
STAGE = "Experimental"
INPUT = ROOT / "input" / "hexhaki-2.1.0.jar"
EXPECTED_INPUT_SHA256 = "cfe23e6723dd81fd2a8286d6899d40966d5d1fc6b3bb85b93d40eaa287944278"
# 2.2.7: the owner's two legendary blades (Gryphon with its scabbard, Yoru), never altered.
LEGENDS_ZIP = ROOT / "input" / "Yoru_Gryphon_Models_Textures_1.20.1.zip"
EXPECTED_LEGENDS_SHA256 = "03669b1bb759458fe873a3ebe225e403a67db2c86aefdb8fab0bac4a0c7a9a2e"
LEGEND_KEYS = ["gryphon", "yoru"]
# 3.8.7: the owner's maces (art/mace, baked by tools/mace_bake.py)
MACE_KEYS = ["iron_mace"]
# 5.3.2: Napoleon's blade (sword/Katana.NAPOLEON): no katana model of his own, the Soru Soru no Mi's living hat (sword/NapoleonItem,
# hexhaki:napoleon, its model under src/main/resources, drawn by client/sword/NapoleonItemRenderer from soru/homies.hom)
SORU_KEYS = ["napoleon"]
# 6.8.5: the Supreme Blades (input/supreme_blades/HexPiece-Supreme-Blades-V2.zip, read by tools/supreme_blades.py): the naginata
# Murakumogiri and the cane sword Yakuza Kasen, after every other blade so the older ones keep their numbers
SUPREME_KEYS = ["murakumogiri", "yakuza_kasen"]
# 6.2.4: HexB1tDev's Azure Dragon for the Uo Uo no Mi (one Blockbench project: its 1,244 cubes on a 63-bone rig, its twelve clips and its
# atlas; input/dragon/NewDragon.zip holds its maker's renders of each clip), never altered: packed at build time by tools/azure_bake.py
# (the project's pixels scaled to blocks) and cached under build/ by the file's SHA-256. The one and only dragon: the old model is gone.
DRAGON_FILE = ROOT / "input" / "dragon" / "Azure_Dragon.bbmodel"
EXPECTED_DRAGON_SHA256 = "035ffcb56c17ece80872b6397edf2a058d664d7c0affce546e0b44fe86c7a009"
DRAGON_MODEL = "assets/hexhaki/dragon/seiryu.sry"
DRAGON_TEXTURE = "assets/hexhaki/textures/piece/dragon/seiryu.png"
# 2.1.4: the owner's katana collection ("Hex Katana Atelier": 25 katanas, 25 saya, 25 atlases), never altered.
KATANA_ZIP = ROOT / "input" / "Hex_Katana_Atelier_1.20.1.zip"
EXPECTED_KATANA_SHA256 = "fece809eb8699a7f5a562b3975da753bb929089d1a93b75896d25b734e6d9d28"
KATANA_MESHES = "assets/hexhaki/katana/"
KATANA_TEXTURES = "assets/hexhaki/textures/katana/"
KATANA_MODELS = "assets/hexhaki/models/item/katana_"
# 3.8.8: the guns (art/gun, baked by tools/gun_bake.py from the owner's First_gun.blend): their meshes, atlas, item models and icons
GUN_MESHES = "assets/hexhaki/gun/"
GUN_TEXTURES = "assets/hexhaki/textures/gun/"
GUN_MODELS = "assets/hexhaki/models/item/gun_"
GUN_ICONS = "assets/hexhaki/textures/item/gun/"
GUN_KEYS = ["flintlock", "longarm", "reef_ripper", "cloudburst", "onis_grin", "dead_reckoning", "justice_tide", "sakura_storm"]
# 2.2.6: the katanas' inventory icons, where the item atlas finds them (textures/item/...)
KATANA_ICONS = "assets/hexhaki/textures/item/katana/"
ICONS = "src/main/resources/" + KATANA_ICONS
# 2.5.6: the blades' tempered atlases (tools/katana_temper.py; Yoru keeps its own)
TEMPERED = ROOT / "textures" / "tempered"
BUILD = Path(os.environ.get("HEXPIECE_BUILD_DIR", ROOT / "build"))
OUTPUT = BUILD / f"hexpiece-{VERSION}.jar"
BASE = BUILD / "base.jar"
TOOLS = BUILD / "patch-classes"
STUBS = BUILD / "stubs"
CLASSES = BUILD / "classes"
TEST_CLASSES = BUILD / "test-classes"
CHANGED_LIST = BUILD / "changed.txt"
# the classes whose handlers and ticks the build guards (patch/Guarded): the original's (written by PiecePatch), then the expansion's
GUARDED_LIST = BUILD / "guarded.txt"
EXPORTS = [
    "--add-exports", "java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED",
    "--add-exports", "java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED",
    "--add-exports", "java.base/jdk.internal.org.objectweb.asm.tree.analysis=ALL-UNNAMED",
    "--add-exports", "java.base/jdk.internal.org.objectweb.asm.commons=ALL-UNNAMED",
]
LANG = "assets/hexhaki/lang/en_us.json"
SOUNDS = "assets/hexhaki/sounds.json"
ANIMATIONS = "assets/hexhaki/player_animation/"
# Original entries the patch changes on purpose (besides the merged JSON and the reworked animations).
PATCHED = {
    "com/hexhaki/HexHaki.class",
    # 6.7.7: HakiData.flag reads Armament as off inside one Scrap Arm hit (PiecePatch.bareMetal, jiki/BareMetal)
    "com/hexhaki/data/HakiData.class",
    # 5.7.0: the original's mastery gains trampolined to server/OnePower (HakiProgression's award, its passive gain and its unlocks; Gear
    # 5's XP), and its messages (PiecePatch.messages): none on the action bar, its chat lines said by server/OldLines
    "com/hexhaki/gameplay/HakiProgression.class",
    # 7.0.5: what a fruit eaten says, in the chat's own look (server/OldLines)
    "com/hexhaki/fruit/FruitItem.class",
    "com/hexhaki/devilfruit/NikaFruitItem.class",
    "com/hexhaki/devilfruit/data/GearData.class",
    "com/hexhaki/dongun/DonGunServer.class",
    "com/hexhaki/fruit/pika/LightKit.class",
    "com/hexhaki/patch/HakiProjection.class",
    "com/hexhaki/client/vfx/HakiVfx.class",
    "com/hexhaki/client/vfx/HakiFx.class",  # 2.3.3: its bolt painter handed to HakiLightning.fxBolt (the 3D lightning)
    "com/hexhaki/fx/client/ImpactClient.class",  # 2.5.5: its flash drawn through ImpactReset (a stale one from another world: the white screen)
    "com/hexhaki/client/devilfruit/render/GearJacketSkin.class",  # 2.3.4: its skins pass through HakiSkin (Armament's black hands)
    "com/hexhaki/gameplay/ConquerorLightningPath.class",
    "com/hexhaki/command/HakiCommands.class",
    "com/hexhaki/fruit/client/FruitKeys.class",
    "com/hexhaki/fruit/FruitServer.class",  # 3.0.9: its sea check asks the Light fruit (no sea while the body is light: PikaMoves.inWater)
    "com/hexhaki/fruit/FruitData.class",  # 5.5.7: its moves' lock is the player's Fruit points (progress/FruitUnlocks)
    "com/hexhaki/client/HakiKeys$ForgeBus.class",  # 2.2.4: Haki's keys ignore the fruit's "powers off" (PiecePatch CALL_REDIRECTS)
    # 2.2.2: the original's HUDs give way to the one abilities panel (PiecePatch HUDS_REPLACED)
    "com/hexhaki/client/HakiHud.class",
    "com/hexhaki/fruit/client/FruitHud.class",
    "com/hexhaki/client/devilfruit/GearHud.class",  # 2.1.3: R swaps the kit and the style (PiecePatch CALL_REDIRECTS)
    "com/hexhaki/patch/HudSkin.class",  # 2.4.7: the original's reskinned board gives way to the abilities panel too
    # 5.5.2: the Observation letterbox and its FUTURE SIGHT words give way to the panel's Visual Haki key (PiecePatch HUDS_REPLACED)
    "com/hexhaki/client/render/PerceptionRenderer.class",
    # 2.1.3 Ryou (PiecePatch: CALL_REDIRECTS, WIDENED, TRAMPOLINES, AFTER_ARMAMENT, FLOATS, TEXTS)
    "com/hexhaki/client/render/HakiHandLayer.class",
    "com/hexhaki/client/render/HakiRenderHooks$ForgeBus.class",
    "com/hexhaki/client/render/HakiPhysiqueLayer.class",
    "com/hexhaki/client/render/HakiChestLayer.class",
    "com/hexhaki/gameplay/HakiServerController.class",
    "com/hexhaki/fruit/FruitUtil.class",  # whom a player's moves take: never their own family (server/Kin)
    "com/hexhaki/gameplay/HakiEvents.class",  # the Observation rework: its shot hook catches for J's holder, its catch made public
    "com/hexhaki/client/devilfruit/render/GearCloudLayer.class",  # 6.9.1: the cloud ribbon without its inner strand (gear/NikaRibbon)
    "com/hexhaki/devilfruit/gameplay/GearServerController.class",  # 3.1.5: its effects throw the Conqueror's lightning (gearLightning)
    "com/hexhaki/client/devilfruit/GearClientState.class",  # 1.0.1: the Nika fruit's moves are open once bought (NikaKeys.unlocked)
    # 3.2.3: the Nika fruit on the fruit keys Z X C V B N M (nikaKeys), its stretch moves untransformed (gearUntransformed), drums
    "com/hexhaki/client/devilfruit/GearKeys.class",
    # what the server last said of a body, on a clock that stops with the game (PiecePatch.pausedClock, client/PlayClock)
    "com/hexhaki/client/devilfruit/RemoteGearStates.class",
    "com/hexhaki/client/devilfruit/RemoteGearStates$State.class",
    "com/hexhaki/client/RemoteHakiStates.class",
    "com/hexhaki/client/devilfruit/RubberBendStates$Bend.class",
    # 3.3.2: Sky Bounce gone (GearMovement's Shift + Space), Rubber World on everyone else (GearFields' bounce emptied), Buoyancy's text
    "com/hexhaki/client/devilfruit/GearMovement.class",
    "com/hexhaki/devilfruit/gameplay/GearFields.class",
    # 3.4.9: Gear 5's white outline off (client/gear/NikaSmokeFx's smoke in its place)
    "com/hexhaki/client/devilfruit/render/GearAuraLayer.class",
    "com/hexhaki/devilfruit/data/GearUpgrade.class",
    # 3.2.6: the Bajrang Gun's rounded giant fist, swept down from overhead (nikaFist)
    "com/hexhaki/client/devilfruit/render/BajrangFistLayer.class",
    # 3.3.9: Dawn Pistol's ballooned Haki-black fist on the stretched arm (pistolArm)
    "com/hexhaki/client/devilfruit/render/RubberLimbLayer.class",
    # 3.2.8: the Giant holds a body in its fist (PiecePatch.giantHold, server/GiantHold)
    "com/hexhaki/patch/GiantGrab.class",
    # 3.2.9: Star Gun's struck body as rubber (PiecePatch.starRubberStates, starRubberDeformer; client/gear/NikaBendClient)
    "com/hexhaki/client/devilfruit/RubberBendStates.class",
    "com/hexhaki/client/devilfruit/render/RubberBendDeformer.class",
    # 2.9.4: Gear 5's and the thunderstorm's lightning through the 3D Haki lightning
    "com/hexhaki/client/devilfruit/GearVfx.class",
    "com/hexhaki/patch/ThunderstormImpact.class",
    "com/hexhaki/client/devilfruit/StormLanceVfx.class",
    # 2.7.0: the Uo Uo no Mi joins the fruit enum (PiecePatch.uoFruit), its client kit the original's map, its dragon the camera hook
    "com/hexhaki/fruit/Fruit.class",
    "com/hexhaki/fruit/client/ClientKits.class",
    "com/hexhaki/mixin/CameraMixin.class",
    # 2.7.1: the owner's key layout (PiecePatch.keyDefaults, slotLetters, QuickKeys' fruit abilities in fruit mode, Pika's M move on H)
    "com/hexhaki/client/HakiKeys.class",
    # 5.5.2: only the owner's keys in Controls (PiecePatch.hiddenKeys: the original's spare keys no longer registered)
    "com/hexhaki/client/HakiKeys$ModBus.class",
    "com/hexhaki/binds/Binds.class",
    "com/hexhaki/binds/client/QuickKeys.class",
    "com/hexhaki/fruit/pika/LightMoves.class",
    "com/hexhaki/data/HakiTechnique.class",
    "com/hexhaki/binds/client/AbilityBook.class",
    # 2.8.2: the style moves' (and Pika's, Uo's) arms shown in first person (PiecePatch.firstPersonArms)
    "com/hexhaki/client/anim/HakiAnimations.class",
    # 2.8.8: the rebuilt Light fruit's and the Uo Uo no Mi's clips on the fruit's own layer (PiecePatch.fruitClips)
    "com/hexhaki/fruit/client/FruitAnimations.class",
    "META-INF/mods.toml",
    "META-INF/MANIFEST.MF",
}
# New entries may only live under these prefixes.
NEW_PREFIXES = (
    "com/hexhaki/piece/",
    # the Hexes' icons (input/hexes/Hexes-64x64-H.zip)
    "assets/hexhaki/models/item/hexes",
    "assets/hexhaki/textures/item/hexes",
    "assets/hexhaki/textures/piece/",
    "assets/hexhaki/player_animation/",
    "assets/hexhaki/sounds/piece/",
    "assets/hexhaki/lang/",
    "data/hexhaki/",
    # 3.8.3: the archipelago world generation (tools/archipelago_data.py): the overworld's terrain inputs replaced
    "data/minecraft/worldgen/density_function/overworld/",
    # 7.0.5: the chat: how a player's line reads (their name with what stands before it, a colon, their words) and the mod's own symbols,
    # drawn as a font (tools/glyphs.py)
    "data/minecraft/chat_type/chat.json",
    "assets/hexhaki/font/", "assets/hexhaki/textures/font/",
    "assets/hexhaki/dragon/",
    # 6.1.9: HexB1tDev's wildlife (tools/animals_bake.py: input/animals baked into GeckoLib's own files)
    "assets/hexhaki/geo/wild/", "assets/hexhaki/animations/wild/", "assets/hexhaki/textures/entity/wild/",
    # 6.2.7: HexB1tDev's Kaku hybrid for the Ushi Ushi no Mi (tools/animals_bake.py kaku_assets: input/kaku baked as the wildlife are)
    "assets/hexhaki/geo/ushi/", "assets/hexhaki/animations/ushi/", "assets/hexhaki/textures/entity/ushi/",
    # 4.9.5: the owner's fleet (input/fleet/HexPiece_Modular_Fleet.zip, packed by fleet_pack()): the ships' GeckoLib models, clips and
    # atlases, their definitions, the spawn items' models, and HexPiece's own Mixin config (com/hexhaki/piece/mixin)
    "assets/hexpiece/",
    "data/hexpiece/ships/",
    "assets/hexhaki/models/item/fleet_",
    # 5.0.4: the shipwright's hammer (fleet/ShipwrightHammerItem); 5.1.1: the fleet's item icons under textures/item/fleet (only
    # textures/item and textures/block are stitched into the item atlas: under textures/piece they drew as the missing texture)
    "assets/hexhaki/textures/item/fleet/",
    "assets/hexhaki/models/item/shipwright_hammer.json",
    # 7.1.9: the parts a ship is built from (fleet/ShipParts; tools/ship_parts.py)
    "assets/hexhaki/models/item/ship_",
    # 5.1.1: the fittings' kits
    "assets/hexhaki/models/item/deck_cannon_kit.json", "assets/hexhaki/models/item/triple_turret_kit.json",
    "assets/hexhaki/models/item/berth_kit.json", "assets/hexhaki/models/item/cargo_chest_kit.json",
    # 5.1.8: the fleet's cannonball (fleet/CannonballItem, hexhaki:fleet_cannonball: never the old ships' hexhaki:cannonball, OLD_SHIPS;
    # its icon tools/kit_icons.py, its recipe data/hexhaki/recipes/fleet_cannonball.json)
    "assets/hexhaki/models/item/fleet_cannonball.json",
    # the guns' bullets (gun/BulletItem; their icon tools/bullet_icon.py, beside the guns', their recipe data/hexhaki/recipes/bullet.json)
    "assets/hexhaki/models/item/bullet.json",
    # 5.4.4: the treasure maps (treasure/TreasureMapItem; their icons tools/treasure_icons.py)
    "assets/hexhaki/models/item/treasure_map_",
    "assets/hexhaki/textures/item/treasure/",
    # 5.0.7: the lesser fruits' item models and the owner's logos for them (build.py NEW_LOGOS)
    "assets/hexhaki/models/item/kiro_kiro_no_mi.json", "assets/hexhaki/models/item/sube_sube_no_mi.json",
    "assets/hexhaki/models/item/bane_bane_no_mi.json", "assets/hexhaki/models/item/bomu_bomu_no_mi.json",
    "assets/hexhaki/textures/item/kiro_kiro_no_mi.png", "assets/hexhaki/textures/item/sube_sube_no_mi.png",
    "assets/hexhaki/textures/item/bane_bane_no_mi.png", "assets/hexhaki/textures/item/bomu_bomu_no_mi.png",
    "assets/hexhaki/models/item/shari_shari_no_mi.json", "assets/hexhaki/models/item/beri_beri_no_mi.json",
    "assets/hexhaki/models/item/kuku_kuku_no_mi.json", "assets/hexhaki/textures/item/shari_shari_no_mi.png",
    "assets/hexhaki/textures/item/beri_beri_no_mi.png", "assets/hexhaki/textures/item/kuku_kuku_no_mi.png",
    "assets/hexhaki/models/item/fuku_fuku_no_mi.json", "assets/hexhaki/textures/item/fuku_fuku_no_mi.png",
    # 5.2.8: the Soru Soru no Mi: its item (its icon tools/soru_icon.py from the owner's next.png), the owner's homies (tools/soru_bake.py)
    "assets/hexhaki/models/item/soru_soru_no_mi.json", "assets/hexhaki/textures/item/soru_soru_no_mi.png", "assets/hexhaki/soru/",
    # 6.2.8: the Neko Neko no Mi, Model: Leopard (Rob Lucci's): its forms and atlas (tools/lucci_bake.py, from HexB1tDev's
    # input/neko_v5/HexPiece-Leopard-v71.zip since 6.6.6), its item and its icon (input/neko_v2's Logo/neko_neko_no_mi_leopard_64x64.png)
    "assets/hexhaki/lucci/", "assets/hexhaki/textures/piece/lucci/",
    # 6.6.7: the Ryu Ryu no Mi, Model: Allosaurus (X Drake's): its forms, their paths and atlas (tools/allo_bake.py, from HexB1tDev's
    # input/ryu/HexPiece-Allosaurus-v31.zip), its item and its icon (6.7.5: HexB1tDev's own 64 x 64 icon, input/fruit_icons's
    # allosaurus_no_mi.png; tools/ryu_icon.py drew the first)
    "assets/hexhaki/allo/", "assets/hexhaki/textures/piece/allo/",
    "assets/hexhaki/models/item/ryu_ryu_no_mi.json", "assets/hexhaki/textures/item/ryu_ryu_no_mi.png",
    # the Suna Suna no Mi (Sir Crocodile's): its item and icon (HexB1tDev's Suna pack, input/suna); its clips, sounds,
    # Photon effects and particle textures come out of the same pack (tools/suna_bake.py)
    "assets/hexhaki/models/item/suna_suna_no_mi.json", "assets/hexhaki/textures/item/suna_suna_no_mi.png",
    # 6.7.7: the Jiki Jiki no Mi (Eustass Kid's): its item and icon (HexB1tDev's Jiki pack, input/jiki_v2); its cannon's clips, Photon
    # effects, particle textures and scrap rig come out of the same pack (tools/jiki_bake.py)
    "assets/hexhaki/models/item/jiki_jiki_no_mi.json", "assets/hexhaki/textures/item/jiki_jiki_no_mi.png",
    # the Yami Yami no Mi: its item and its icon, HexB1tDev's own 64 x 64 (input/yami/yami_yami_no_mi.png, as it is)
    "assets/hexhaki/models/item/yami_yami_no_mi.json", "assets/hexhaki/textures/item/yami_yami_no_mi.png",
    "assets/hexhaki/textures/mob_effect/darkness_held.png",
    "assets/hexhaki/models/item/neko_neko_no_mi.json", "assets/hexhaki/textures/item/neko_neko_no_mi.png",
    # 6.2.7: the Ushi Ushi no Mi, Model: Giraffe: its item, its icon HexB1tDev's logo (input/kaku/logo.zip, giraffe_fruit_64x64.png)
    "assets/hexhaki/models/item/ushi_ushi_no_mi.json", "assets/hexhaki/textures/item/ushi_ushi_no_mi.png",
    # 6.5.7: the Mera Mera no Mi: its item, its icon HexB1tDev's logo (input/mera/Reference__Icon2d.zip, mera_mera_no_mi_ICON.png)
    "assets/hexhaki/models/item/mera_mera_no_mi.json", "assets/hexhaki/textures/item/mera_mera_no_mi.png",
    # the Grand Fleet's icons and item models (the Sea Living pack's, grand_fleet_assets)
    "assets/hexhaki/textures/item/sea_living/sl_", "assets/hexhaki/models/item/sl_",
    "assets/hexhaki/models/item/napoleon.json",  # 5.3.2: Napoleon, the Soru fruit's living hat (drawn by his own renderer)
    "hexpiece.mixins.json",
    # 4.5.2: the wanted poster (tools/poster_icon.py), brought by a seagull
    "assets/hexhaki/models/item/wanted_poster.json",
    "assets/hexhaki/textures/item/wanted_poster.png",
    # 4.2.7: what the sea's people say by the player's standing (npc/SeaLines)
    "assets/hexhaki/talk/",
    "assets/hexhaki/textures/mob_effect/transformed.png",
    "assets/hexhaki/textures/mob_effect/gloom.png",
    # 6.9.9: Rage's icon (tools/rage_icon.py)
    "assets/hexhaki/textures/mob_effect/rage.png",
    # 3.4.5: Broken Bones' icon (tools/bones_icon.py) and the owner's bone-fracture GIF laid out for the X-ray (tools/bones_texture.py)
    "assets/hexhaki/textures/mob_effect/broken_bones.png",
    "assets/hexhaki/textures/gui/broken_bones.png",
    # the album's two sheets of pictures of the old world's finds (tools/dev/album.sh draws them; ui/FindsView, ui/ChartMarks)
    "assets/hexhaki/textures/gui/finds",
    # 4.8.1 (the owner, item 27): the clash cut-in's lettering (tools/clash_font.py: Bangers, SIL OFL 1.1, its licence beside it)
    "assets/hexhaki/textures/gui/clash_font.png",
    "assets/hexhaki/textures/gui/clash_font_ofl.txt",
    "assets/hexhaki/models/item/uo_uo_no_mi.json",
    "assets/hexhaki/textures/item/uo_uo_no_mi.png",
    # 3.1.9: the Hie Hie no Mi's item (PiecePatch.uoFruit adds it to the original's fruits); 6.7.5: its icon HexB1tDev's own 64 x 64
    # icon (input/fruit_icons's yeti_no_mi.png; tools/hie_icon.py drew the first)
    "assets/hexhaki/models/item/hie_hie_no_mi.json",
    "assets/hexhaki/textures/item/hie_hie_no_mi.png",
    # 3.3.4: the Noro Noro no Mi's item
    "assets/hexhaki/models/item/noro_noro_no_mi.json",
    "assets/hexhaki/textures/item/noro_noro_no_mi.png",
    # 3.3.5: the Supa Supa no Mi's item
    "assets/hexhaki/models/item/supa_supa_no_mi.json",
    "assets/hexhaki/textures/item/supa_supa_no_mi.png",
    # 3.3.6: the Horo Horo no Mi's item
    "assets/hexhaki/models/item/horo_horo_no_mi.json",
    "assets/hexhaki/textures/item/horo_horo_no_mi.png",
    # 3.3.7: the Ito Ito no Mi's item
    "assets/hexhaki/models/item/ito_ito_no_mi.json",
    "assets/hexhaki/textures/item/ito_ito_no_mi.png",
    # 3.5.5: the Mochi Mochi no Mi's item
    "assets/hexhaki/models/item/mochi_mochi_no_mi.json",
    "assets/hexhaki/textures/item/mochi_mochi_no_mi.png",
    # 3.6.9: the Tori Tori no Mi, Model: Phoenix's item
    "assets/hexhaki/models/item/tori_tori_no_mi.json",
    "assets/hexhaki/textures/item/tori_tori_no_mi.png",
    # 6.9.0: the Magical Root (tools/root_icon.py)
    "assets/hexhaki/models/item/magical_root.json",
    "assets/hexhaki/textures/item/magical_root.png",
    # the relics that open the vaults of the old world (their icons: input/jewels/HexPiece70.zip)
    "assets/hexhaki/models/item/relic_", "assets/hexhaki/textures/item/relic_",
    # the sea's jewelry (jewel/Jewel; pictures: input/jewels/HexPiece70.zip)
    "assets/hexhaki/models/item/jewel_", "assets/hexhaki/textures/item/jewel_",
    # the ten named treasures (jewel/Trove; pictures: tools/trove_icons.py)
    "assets/hexhaki/models/item/trove_", "assets/hexhaki/textures/item/trove_",
    # the ancient cannons (ancient/AncientGun; their icons: tools/ancient_icons.py)
    "assets/hexhaki/models/item/ancient_", "assets/hexhaki/textures/item/ancient_",
    # the Golden Den Den Mushi (buster/GoldenDenDenItem; its icon: tools/snail_icon.py)
    "assets/hexhaki/models/item/golden_den_den_mushi", "assets/hexhaki/textures/item/golden_den_den_mushi",
    # the sea's four small finds (find/FindRules; their icons and models: tools/find_icons.py)
    "assets/hexhaki/models/item/seastone_cuffs", "assets/hexhaki/textures/item/seastone_cuffs", "assets/hexhaki/models/item/impact_dial", "assets/hexhaki/textures/item/impact_dial",
    "assets/hexhaki/models/item/vivre_card", "assets/hexhaki/textures/item/vivre_card", "assets/hexhaki/models/item/eternal_pose", "assets/hexhaki/textures/item/eternal_pose",
    "assets/hexhaki/textures/mob_effect/seastone.png",
    # the gilded stone of the old world's statues (tools/gilt_textures.py)
    "assets/hexhaki/blockstates/gilded_stone.json", "assets/hexhaki/blockstates/worn_gilded_stone.json",
    "assets/hexhaki/models/block/gilded_stone_", "assets/hexhaki/models/block/worn_gilded_stone_",
    "assets/hexhaki/textures/block/gilded_stone_", "assets/hexhaki/textures/block/worn_gilded_stone_",
    "assets/hexhaki/models/item/gilded_stone.json", "assets/hexhaki/models/item/worn_gilded_stone.json",
    "data/minecraft/tags/blocks/mineable/pickaxe.json",
    # the fruit of the ships' trees, HexB1tDev's twelve icons (tools/orchard.py, input/orchard_fruits)
    "assets/hexhaki/models/item/orchard_", "assets/hexhaki/textures/item/orchard_",
    # 4.2.6: the Love Kibble (tools/kibble_icon.py)
    "assets/hexhaki/models/item/love_kibble.json",
    "assets/hexhaki/textures/item/love_kibble.png",
    KATANA_MESHES,
    KATANA_TEXTURES,
    KATANA_MODELS,
    KATANA_ICONS,
    GUN_MESHES,
    GUN_TEXTURES,
    GUN_MODELS,
    GUN_ICONS,
)
# Original lang keys the expansion may change (renamed controls).
RENAMED = {LANG: {"key.categories.hexhaki", "key.hexhaki.mastery", "key.hexhaki.armament", "key.hexhaki.acoc",
                  # 5.5.2 (the owner: "Haki: g- Conqueror h- Visual j- Armement / Ryou"): the Haki keys as Controls names them now
                  "key.hexhaki.conqueror", "key.hexhaki.observation",
                  # 3.2.0 (the owner: the fruits' rarity "in the name and everything"): the fruits' names in their rank's colour
                  "item.hexhaki.pika_pika_no_mi", "item.hexhaki.magu_magu_no_mi", "item.hexhaki.gura_gura_no_mi",
                  "item.hexhaki.nika_fruit",
                  "subtitles.hexhaki.acoc_on", "subtitles.hexhaki.acoc_off"},
           # 2.9.4 (the owner: "remove this fuck ass sound for the Rio sound"; "Give Conqueror's Haiku release a new proper sound ...
           # Go search around the web"): Ryou's on and off sounds silenced, the Conqueror's events playing CC0 web recordings
           SOUNDS: {"acoc_on", "acoc_off", "conqueror_charge", "conqueror_release", "conqueror_supreme_blast", "conqueror_supreme_rumble",
                    "conqueror_supreme_snap",
                    # 3.2.3 (the owner: "give the transformation just the drum sounds and just get rid of the music because of
                    # copyright"): Gear 5's transformation music silenced (the drum is server/NikaAwakening's)
                    "gear5_ambient_transformation",
                    # 3.4.9 (the owner: "a sound redesign for most of the abilities ... mostly like cartoony sounds"): Gear 5's moves on
                    # cartoon CC0 recordings (gear/GearSounds.REDONE, tools/gear_sounds.py)
                    "gear5_pistol", "gear5_impact", "gear5_gatling", "gear5_rocket", "gear5_dodge", "gear5_giant", "gear5_whip",
                    "gear5_bajrang_charge", "gear5_bajrang_slam", "gear5_bajrang_impact", "gear5_coil", "gear5_sky_bounce",
                    "gear5_rubber_world",
                    # 3.6.0 (the owner: "all lightning sounds are to change to new more bass boosted ones (get from the web) and be
                    # lowered in volume (ONLY the lightning sounds)"): the Haki zap and the storm's thunder on CC0 web recordings
                    # (tools/lightning_sounds.py), quieter
                    "armament_ambient_zap", "last_stand_lightning",
                    # 5.0.2 (the owner's own recordings, tools/owner_sounds.py): Armament Haki turned on, the Haki punch
                    "armament_on", "haki_punch", "armament_off"}}
# 2.1.1 (the owner: "Get rid of the Imu fruit (Devil Devil fruit). Get rid of it ENTIRELY, but keep it's assets, for future use on other
# things"): no code, text or file name of the jar may name it; its assets (the Black Soul texture, model and name) stay.
IMU = re.compile(rb"(?<![A-Za-z])(imu|Imu|IMU)(?![A-Za-z])|Akuma Akuma|akuma_akuma|AKUMA_AKUMA|Devil Devil|devil_devil")
IMU_ASSETS = (
    "assets/hexhaki/textures/item/black_soul.png",
    "assets/hexhaki/models/item/black_soul.json",
)


def run(*args):
    subprocess.run([str(a) for a in args], cwd=ROOT, check=True)


def run_together(commands):
    """Runs commands that do not depend on each other side by side, as many at once as there are processors (at most four: each is a
    Java machine of its own); what each says is printed whole, in the order given. The first that fails fails the build."""
    from concurrent.futures import ThreadPoolExecutor

    def quietly(args):
        return subprocess.run([str(a) for a in args], cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)

    failed = None
    with ThreadPoolExecutor(max(1, min(4, os.cpu_count() or 1))) as pool:
        for args, done in zip(commands, pool.map(quietly, commands)):
            print(done.stdout, end="", flush=True)
            if done.returncode and failed is None:
                failed = subprocess.CalledProcessError(done.returncode, [str(a) for a in args])
    if failed is not None:
        raise failed


def sources(directory):
    return sorted(str(p) for p in (ROOT / directory).rglob("*.java"))


def clean(path):
    if path.exists():
        shutil.rmtree(path)
    path.mkdir(parents=True)


def javac(*args):
    run("javac", "-encoding", "UTF-8", "-proc:none", "-nowarn", *args)


def check_version(version):
    """Every number after the first runs 0..9, then the one before it goes up."""
    parts = version.split(".")
    if len(parts) != 3 or not all(p.isdigit() for p in parts):
        raise RuntimeError(f"Version {version} is not x.y.z")
    if int(parts[1]) > 9 or int(parts[2]) > 9:
        raise RuntimeError(f"Version {version} breaks the rule: after x.y.9 comes x.(y+1).0, after x.9.9 comes (x+1).0.0")


# The stubs' fields that hold a constant of the game's own, the same in every world.
STUB_CONSTANTS = {("GL11.java", "GL_TEXTURE_2D"), ("GL11.java", "GL_TEXTURE_WIDTH"), ("GL11.java", "GL_TEXTURE_HEIGHT"),
                  ("GL11.java", "GL_TEXTURE_BINDING_2D"), ("OverlayTexture.java", "f_118083_"), ("Tag.java", "f_178203_")}


def check_stub_constants():
    """No stub gives a final field a value: javac writes such a value into every class that reads the field, and the game's own is never
    looked at (a chunk's x and z, stubbed as 0, had every new town built nowhere from 2.1.2 to 2.4.6)."""
    problems = []
    for path in sorted((ROOT / "stubs").rglob("*.java")):
        text = re.sub(r"/\*.*?\*/|//[^\n]*", " ", path.read_text(encoding="utf-8"), flags=re.S)
        # (every field of an interface is final, said or not)
        final = r"\b" if re.search(r"\binterface\s", text) else r"\bfinal\s+(?:static\s+)?"
        for m in re.finditer(final + r"(?:int|long|float|double|boolean|byte|short|char|String)\s+(\w+)\s*=", text):
            if (path.name, m.group(1)) not in STUB_CONSTANTS:
                problems.append(f"{path.relative_to(ROOT)}: {m.group(1)}")
    if problems:
        raise RuntimeError("Stubs whose final fields hold a value of their own, which the compiler copies in the game's place: " + ", ".join(problems))


def check_ship_book(entries):
    """The Sea Living book's Ships tab (assets/hexhaki/cooking/ships.tsv) shows every recipe of a ship as the jar has it."""
    sys.path.insert(0, str(ROOT / "tools"))
    import ship_book  # noqa: E402
    if entries[ship_book.ENTRY] != ship_book.table(entries):
        raise RuntimeError("The Ships tab's table is not the jar's recipes': python3 tools/ship_book.py build/<the last jar>")


def merged_json(name, original_bytes):
    """Original keys stay exactly as they are (but the few in RENAMED); the expansion may only add new ones."""
    original = json.loads(original_bytes.decode("utf-8"))
    path = ROOT / "src/main/resources" / name
    additions = json.loads(path.read_text(encoding="utf-8")) if path.exists() else {}
    renamed = RENAMED.get(name, set())
    missing = sorted(k for k in renamed if k not in original)
    if missing:
        raise RuntimeError(f"RENAMED names entries the original {name} does not have: {missing}")
    clash = sorted(k for k in additions if k in original and original[k] != additions[k] and k not in renamed)
    if clash:
        raise RuntimeError(f"Expansion keys in {name} would change original entries: {clash}")
    merged = dict(original)
    merged.update(additions)
    return (json.dumps(merged, indent=2, ensure_ascii=False) + "\n").encode("utf-8")


def katana_keys():
    """The katanas the game registers (sword/Katana.java), checked against the owner's poster order (tools/katana_names.py)."""
    sys.path.insert(0, str(ROOT / "tools"))
    from katana_names import KATANAS
    import deckhands
    import crownforge
    java = (ROOT / "src/main/java/com/hexhaki/piece/sword/Katana.java").read_text(encoding="utf-8")
    keys = re.findall(r'^    [A-Z_]+\("([a-z_]+)", "', java, re.M)
    if keys != [k for k, _, _ in KATANAS] + LEGEND_KEYS + MACE_KEYS + SORU_KEYS + SUPREME_KEYS + list(crownforge.ADDITIONS) + list(deckhands.KEYS):
        raise RuntimeError(f"sword/Katana.java lists other blades than the art packs: {keys}")
    return keys[:len(KATANAS)] + list(crownforge.ADDITIONS)


def atelier_assets():
    """Reforged katanas and jeweled swords in the same mesh and GUI formats as the other blades."""
    keys = katana_keys()
    import crownforge
    import katana_mesh
    entries = {}
    texture = (crownforge.ART / "forge.png").read_bytes()
    for key in keys:
        for suffix in ("", "_mid", "_far", "_sheath", "_sheath_mid", "_sheath_far"):
            mesh = key + suffix
            entries[f"{KATANA_MESHES}{mesh}.hkm"] = katana_mesh.encode(*crownforge.mesh(mesh))
        entries[f"{KATANA_TEXTURES}{key}.png"] = texture
        icon = f"hexhaki:item/katana/{key}_icon"
        if not (crownforge.ART / "icons" / f"{key}_icon.png").exists():
            raise RuntimeError(f"No Crownforge inventory icon for {key}")
        model = {
            "loader": "forge:separate_transforms",
            "gui_light": "front",
            "textures": {"particle": icon},
            "base": {"parent": "minecraft:builtin/entity"},
            "perspectives": {"gui": {"parent": "minecraft:item/generated", "textures": {"layer0": icon}}},
        }
        if not icon.startswith("hexhaki:item/"):
            raise RuntimeError(f"{key}'s icon is outside textures/item: the item atlas would never stitch it (missing texture)")
        entries[f"{KATANA_MODELS}{key}.json"] = (json.dumps(model, indent=2) + "\n").encode("utf-8")
    return entries


def katana_assets():
    entries = atelier_assets()
    entries.update(legend_assets())
    entries.update(mace_assets())
    entries.update(supreme_assets())
    import deckhands
    entries.update(deckhands.assets())
    return entries


def supreme_assets():
    """6.8.5: {jar entry: bytes} for the Supreme Blades: their meshes (the cane's sheath its saya) at every level of detail, their
    atlases and icons as the pack has them (tools/supreme_blades.py resources), and one item model each, as every blade has."""
    sys.path.insert(0, str(ROOT / "tools"))
    import supreme_blades
    if list(supreme_blades.KEYS) != SUPREME_KEYS:
        raise RuntimeError(f"tools/supreme_blades.py KEYS {supreme_blades.KEYS} differ from build.py SUPREME_KEYS {SUPREME_KEYS}")
    entries = dict(supreme_blades.resources())
    for key in SUPREME_KEYS:
        icon = f"hexhaki:item/katana/{key}_icon"
        if f"{KATANA_ICONS}{key}_icon.png" not in entries:
            raise RuntimeError(f"No inventory icon for {key} in the Supreme Blades pack")
        model = {
            "loader": "forge:separate_transforms",
            "gui_light": "front",
            "textures": {"particle": icon},
            "base": {"parent": "minecraft:builtin/entity"},
            "perspectives": {"gui": {"parent": "minecraft:item/generated", "textures": {"layer0": icon}}},
        }
        entries[f"{KATANA_MODELS}{key}.json"] = (json.dumps(model, indent=2) + "\n").encode("utf-8")
    return entries


def mace_assets():
    """3.8.7: {jar entry: bytes} for the owner's mace (First_mace.blend baked by tools/mace_bake.py into art/mace: its OBJ in the
    katanas' frame and its atlas): packed as the legendary blades are, with its levels of detail; its item model and icon (tools/
    katana_render.py mace-icons)."""
    sys.path.insert(0, str(ROOT / "tools"))
    import katana_mesh
    entries = {}
    for name, data in katana_mesh.pack_maces().items():
        entries[f"{KATANA_MESHES}{name}.hkm"] = data
    for name, data in katana_mesh.mace_textures().items():
        entries[f"{KATANA_TEXTURES}{name}.png"] = data
        icon = f"hexhaki:item/katana/{name}_icon"
        if not (ROOT / ICONS / f"{name}_icon.png").exists():
            raise RuntimeError(f"No inventory icon for {name} (tools/katana_render.py mace-icons)")
        model = {
            "loader": "forge:separate_transforms",
            "gui_light": "front",
            "textures": {"particle": icon},
            "base": {"parent": "minecraft:builtin/entity"},
            "perspectives": {"gui": {"parent": "minecraft:item/generated", "textures": {"layer0": icon}}},
        }
        entries[f"{KATANA_MODELS}{name}.json"] = (json.dumps(model, indent=2) + "\n").encode("utf-8")
    return entries


def gun_assets():
    """3.8.8: {jar entry: bytes} for the guns (the owner's First_gun.blend baked by tools/gun_bake.py into art/gun): every gun's mesh
    with its levels of detail and the bullet's (the lead ball, every gun's), their atlas, each gun's item model and icon (tools/
    katana_render.py gun-icons)."""
    sys.path.insert(0, str(ROOT / "tools"))
    import katana_mesh
    if list(katana_mesh.GUNS) != GUN_KEYS:
        raise RuntimeError(f"tools/katana_mesh.py GUNS {katana_mesh.GUNS} differ from build.py GUN_KEYS {GUN_KEYS}")
    entries = {}
    for name, data in katana_mesh.pack_guns().items():
        entries[f"{GUN_MESHES}{name}.hkm"] = data
    entries[f"{GUN_TEXTURES}gun.png"] = katana_mesh.gun_texture()
    for key in GUN_KEYS:
        icon = f"hexhaki:item/gun/{key}_icon"
        if not (ROOT / "src/main/resources" / GUN_ICONS / f"{key}_icon.png").exists():
            raise RuntimeError(f"No inventory icon for the gun {key} (tools/katana_render.py gun-icons)")
        model = {
            "loader": "forge:separate_transforms",
            "gui_light": "front",
            "textures": {"particle": icon},
            "base": {"parent": "minecraft:builtin/entity"},
            "perspectives": {"gui": {"parent": "minecraft:item/generated", "textures": {"layer0": icon}}},
        }
        entries[f"{GUN_MODELS}{key}.json"] = (json.dumps(model, indent=2) + "\n").encode("utf-8")
    return entries


# HexB1tDev's Grand Fleet (input/grand_fleet/GrandFleet-Full.tar.xz, as it is): 30 outfits of chest, legs and feet in a Steve and an Alex
# fit, their Bedrock geometry and atlases packed under their own namespace (assets/hexpiece/geo|textures/grand_fleet/); the items' ids,
# names and icons are the ones HexB1tDev's Sea Living pack (input/sea_living/Sea-Living.zip) fixes for them (hexhaki:sl_<outfit>_<slot>).
GRAND_FLEET_PACK = ROOT / "input" / "grand_fleet" / "GrandFleet-Full.tar.xz"
EXPECTED_GRAND_FLEET_SHA256 = "11ce19edfdafb8efb989e106b87032e83c4360c89a79fb8a14767a78f962d67f"
SEA_LIVING_PACK = ROOT / "input" / "sea_living" / "Sea-Living.zip"
EXPECTED_SEA_LIVING_SHA256 = "ffa5ce4c0643ce7e97e83c6ff8dd0b0db04ffc388954083b8e6e2dbb8a6e2dfc"
GRAND_FLEET_SLOTS = ("chest", "legs", "feet")
GRAND_FLEET_ICONS = "assets/hexhaki/textures/item/sea_living/"
_GRAND_FLEET = {}


def grand_fleet_catalog():
    """The Sea Living catalog's 30 outfits ({outfit: entry}, in the pack's order), both packs checked against their pinned hashes."""
    for pack, expected in ((GRAND_FLEET_PACK, EXPECTED_GRAND_FLEET_SHA256), (SEA_LIVING_PACK, EXPECTED_SEA_LIVING_SHA256)):
        actual = hashlib.sha256(pack.read_bytes()).hexdigest()
        if actual != expected:
            raise RuntimeError(f"{pack.name} differs from the one inspected: {actual}")
    with zipfile.ZipFile(SEA_LIVING_PACK) as z:
        return json.loads(z.read("Sea-Living/catalog.json"))["outfits"]


def grand_fleet_assets():
    """{jar entry: bytes} for the Grand Fleet: every outfit's geometry (chest, legs, feet) and atlas in both fits from the pack's
    Resources (its optional mantle clip left out: the mantle is driven from the pose, armor/MantleDrive), each piece's icon and item
    model from the Sea Living pack. The pack's manifest is checked against the catalog: the same 30 outfits in the same order, the
    same mantles, the same geometry for each slot and fit."""
    if _GRAND_FLEET:
        return dict(_GRAND_FLEET)
    import tarfile
    catalog = grand_fleet_catalog()
    entries = {}
    with tarfile.open(GRAND_FLEET_PACK, "r:xz") as tar:
        files = {m.name: m for m in tar.getmembers() if m.isfile()}
        manifest = json.loads(tar.extractfile(files["GrandFleet/manifest.json"]).read())
        order = []
        for variant in manifest:
            key = variant["texture"].split("/")[-3]
            if key not in order:
                order.append(key)
            fit = variant["fit"]
            outfit = catalog.get(key)
            if outfit is None or outfit["name"] != variant["name"] or outfit["mantle"] != variant["mantle"]:
                raise RuntimeError(f"The Grand Fleet's {variant['name']} ({fit}) differs from the Sea Living catalog's {key}")
            if list(outfit["fits"][fit]["models"].values()) != variant["models"] or variant["slots"] != list(GRAND_FLEET_SLOTS):
                raise RuntimeError(f"The Grand Fleet's {key} {fit} geometry differs from the Sea Living catalog's")
            for location in variant["models"] + [variant["texture"]]:
                namespace, path = location.split(":", 1)
                name = f"assets/{namespace}/{path}"
                member = files.get("GrandFleet/Resources/" + name)
                if member is None:
                    raise RuntimeError(f"The Grand Fleet pack has no {name}")
                entries[name] = tar.extractfile(member).read()
        if order != list(catalog):
            raise RuntimeError(f"The Grand Fleet's outfits {order} are not the Sea Living catalog's {list(catalog)}")
    with zipfile.ZipFile(SEA_LIVING_PACK) as z:
        for key, outfit in catalog.items():
            for slot in GRAND_FLEET_SLOTS:
                item = outfit["slots"][slot].split(":", 1)[1]
                if item != f"sl_{key}_{slot}":
                    raise RuntimeError(f"The Sea Living catalog names the {key} {slot} {item}")
                entries[f"{GRAND_FLEET_ICONS}{item}.png"] = z.read(f"Sea-Living/resources/{GRAND_FLEET_ICONS}{item}.png")
                entries[f"assets/hexhaki/models/item/{item}.json"] = z.read(f"Sea-Living/resources/assets/hexhaki/models/item/{item}.json")
    _GRAND_FLEET.update(entries)
    return entries


def dragon_assets():
    """{jar entry: bytes} for the Uo Uo no Mi's dragon: HexB1tDev's Azure Dragon whole (tools/azure_bake.py: every cube, the rig, its
    clips) and its atlas. Cached under build/ by the file's SHA-256 and the tool's."""
    actual = hashlib.sha256(DRAGON_FILE.read_bytes()).hexdigest()
    if actual != EXPECTED_DRAGON_SHA256:
        raise RuntimeError(f"The dragon's project differs from the one inspected: {actual}")
    tool = hashlib.sha256((ROOT / "tools" / "azure_bake.py").read_bytes()).hexdigest()[:12]
    cache = BUILD / "dragon-cache" / (actual[:16] + "-" + tool)
    if not (cache / "done").exists():
        sys.path.insert(0, str(ROOT / "tools"))
        import azure_bake
        if cache.exists():
            shutil.rmtree(cache)
        cache.mkdir(parents=True)
        for name, data in azure_bake.pack(DRAGON_FILE).items():
            (cache / name).write_bytes(data)
        (cache / "done").write_text(actual, encoding="utf-8")
    return {DRAGON_MODEL: (cache / "seiryu.sry").read_bytes(), DRAGON_TEXTURE: (cache / "seiryu.png").read_bytes()}


FLEET_ZIP = ROOT / "input" / "fleet" / "HexPiece_Modular_Fleet.zip"
# 5.4.6: the owner's giant sea beasts (the Lord of the Coast, the Sea Cow, the Sea Lion, the Sea Zebra): GeckoLib 4 models, textures and
# clips under assets/hexpiece/, packed as they came (beast_assets()); the old Lord of the Coast is gone for good (check_old_lord())
# HexB1tDev's wildlife (6.4.1: the Wildlife Crown edition, input/wildlife_crown, kept unaltered): every Blockbench project in it baked
# into GeckoLib's own files under assets/hexhaki/ by tools/animals_bake.py (wild_assets()); the pack pinned to the one inspected
ANIMAL_ZIPS = {
    ROOT / "input" / "wildlife_crown" / "Wildlife-Crown-Blockbench.zip": "32f9188a4da4562ff1d415fd1b37adabd21fd9e5e69e80d7ef94a27fcdb1adb3",
}
# 6.2.7: HexB1tDev's Kaku hybrid (input/kaku, kept unaltered) for the Ushi Ushi no Mi, Model: Giraffe, baked by tools/animals_bake.py
# (kaku_assets(): its two side eye corners left out) and pinned to the file inspected
KAKU_FILE = ROOT / "input" / "kaku" / "HexPiece_Kaku_Unarmed_Heavy_Combat.bbmodel"
EXPECTED_KAKU_SHA256 = "b54e1c84f1836d999ca7bd7fb31e267471810894ffa55929f34fb8b5544a8256"
# 6.2.8: HexB1tDev's Neko Neko no Mi pack (input/neko_v2, kept unaltered): the fruit's icon (its forms now come from neko_v5 below),
# baked by tools/lucci_bake.py and pinned to the pack inspected
NEKO_PACK = ROOT / "input" / "neko_v2" / "FULL_NEKO_FILES.zip"
EXPECTED_NEKO_SHA256 = "60e3851b1b82621e73a766ed003daa95cfef074444b2902ce454ee1119ae68bd"
# 6.6.6: HexB1tDev's Leopard pack (input/neko_v5, kept unaltered): the hybrid, the awakened form with its black flame ribbon in its rig,
# the transformation, every clip of each and the one texture they share, in place of the earlier forms (input/neko_v2's and neko_v3's)
NEKO_FORMS = ROOT / "input" / "neko_v5" / "HexPiece-Leopard-v71.zip"
EXPECTED_NEKO_FORMS_SHA256 = "0a2feac77ebd2deac2580ada546571b09f68f6f64c7923caa69f19551985c323"
# 6.3.5: HexB1tDev's remade Heaven's Demise (input/neko_v4, kept unaltered): its clip on the awakened rig and the scene's own groups (the
# foe's track, the strike streaks, the rings of light, the beam and its shocks), baked by tools/lucci_bake.py
NEKO_DEMISE = ROOT / "input" / "neko_v4" / "Heavens-Demise-Scene.bbmodel"
EXPECTED_NEKO_DEMISE_SHA256 = "7196f07e4f67b595c5c5299526048848134fadf8ea3c9902845229e5d7ee8c81"
# 6.6.7: HexB1tDev's Allosaurus pack (input/ryu, kept unaltered) for the Ryu Ryu no Mi, Model: Allosaurus: the hybrid, the full beast, the
# changes between the forms with Extinction Event, their clips and the one texture they share, baked by tools/allo_bake.py
RYU_PACK = ROOT / "input" / "ryu" / "HexPiece-Allosaurus-v31.zip"
EXPECTED_RYU_SHA256 = "f6b80bf583001cc310f7830a621be9a6f7aa896df0c9b20ed0adf56c4947e867"
# HexB1tDev's Suna pack (input/suna, kept unaltered) for the Suna Suna no Mi: its player clips, sounds, Photon effects and their
# particle textures, taken out of the pack's runtime resources by tools/suna_bake.py (the editor projects, the preview video and the
# notes stay out of the jar)
SUNA_PACK = ROOT / "input" / "suna" / "HexPiece-Suna-Suna-no-Mi-Complete.zip"
EXPECTED_SUNA_SHA256 = "76939d57cfd91f36e5317d754f939a790d7c8d9d3fb3e8552045bffeba7eee6e"
# HexB1tDev's Jiki pack (input/jiki_v2, kept unaltered) for the Jiki Jiki no Mi: its cannon's clips, Photon effects, particle textures and
# scrap rig packed by tools/jiki_bake.py (jiki_assets()), pinned to the pack inspected
JIKI_PACK = ROOT / "input" / "jiki_v2" / "HexPiece-Jiki-Jiki-no-Mi.zip"
EXPECTED_JIKI_SHA256 = "0ee684694767c297866d5944ddbadca055fb87d12c6a037fc3a541e6779d111c"
# HexB1tDev's Light rework (input/pika_v2, kept unaltered) for the Pika Pika no Mi: its Photon effects and particle textures packed by
# tools/pika_bake.py (pika_assets()), pinned to the pack inspected; its glow atlas is the Jiki pack's, checked identical
PIKA_PACK = ROOT / "input" / "pika_v2" / "HexPiece-Pika-Light-Rework.zip"
EXPECTED_PIKA_SHA256 = "bcd9b95dcc57f68bb3863cfa0f8854cc0b0f0bf90bf3166f9ffebdb87a93bc9d"
# HexB1tDev's Marco phoenix (input/marco_v3, kept unaltered) for the Tori Tori no Mi, Model: Phoenix: its GeckoLib model, clips, texture and
# full-bright mask packed as they came under assets/hexpiece/ by tools/phoenix_pack.py (phoenix_assets()), pinned to the pack inspected
MARCO_PACK = ROOT / "input" / "marco_v3" / "Marco-HexPiece.zip"
EXPECTED_MARCO_SHA256 = "2c56c31329f1845996831a18a7889a7c15dd81b657788b988e9c88fc6cd70d5c"
BEASTS_ZIP = ROOT / "input" / "seabeasts" / "HexPiece_Giant_Sea_Beasts.zip"
BEASTS = ("lord_of_the_coast", "sea_cow", "sea_lion", "sea_zebra")
# 5.6.2: the legendary bosses: the Kraken and its tentacle, Pyrrhax the Red Dragon, packed as they came (boss_assets()):
# {pack: {model: [the clips the game plays]}}; a pack is a zip, or (a zip, the zip inside it); a tentacle wears its master's texture.
# 6.5.9: Pyrrhax from HexB1tDev's Bosses Rework (input/bosses/Bosses-Rework.zip, Pyrax-HexPiece-v5.zip inside it, pinned below): its new
# model and its clips, the charged fireball, its claws, its tail and its spawn flight among them. (Its first packs stay in input/, unused.)
BOSSES_REWORK = ROOT / "input" / "bosses" / "Bosses-Rework.zip"
EXPECTED_BOSSES_REWORK_SHA256 = "70c337b1af8f3b2abd00a2b6aacee4bbe577a1aff4c81170a73e98ab4ad93622"
BOSS_PACKS = {
    (BOSSES_REWORK, "HexPiece-Kraken-v3.zip"): {
        "kraken": ["dive", "surface", "exposed_idle", "beak_lunge", "all_arm_slam", "ripple_slam", "ink_beam", "bubble_volley",
                   "defeat"],
        "kraken_tentacle": ["emerge", "idle", "slam", "sweep", "hurt", "repelled"]},
    (BOSSES_REWORK, "Pyrax-HexPiece-v5.zip"): {
        "red_dragon": ["ground_idle", "look_around", "walk", "takeoff", "fly", "fly_fast", "glide", "land", "bite", "claw_slap_l",
                       "claw_slap_r", "fireball", "fire_breath", "roar", "tail_sweep", "air_fireball", "air_fire_breath", "spawn",
                       "charged_fireball", "charge_interrupted"]},
}
BOSS_TEXTURES = ("kraken", "red_dragon")
OLD_LORD = re.compile(rb"LordOfTheCoast|LordServer|LordRules|LordPart|LordRenderer|LordTrail|LordPose|LordAnims|LordModel|LordLook"
                      rb"|hexhaki/lord/|piece/lord/|lord_anims|lordofthecoast/Lord_of_the_Coast")
EXPECTED_FLEET_SHA256 = "f146dad11bd786fadfaf1a370a6d520708ffe405f77b2473b326717b50826298"
# 5.1.4: the owner's two shipyard collections (input/fleet/addon: their Shipyard_Addon_Prompt.md is the brief): the cabin collection's
# overrides/ are their corrected hulls and starter rigs (the room partitions, the sloop's flag and mainsail turned right, the built-in
# furniture emptied for the rooms), read over the fleet pack's own files (FleetPack); its rooms and furniture, and the hull collection's
# shells, come in later versions. Both pinned.
CABIN_ZIP = ROOT / "input" / "fleet" / "addon" / "HexPiece_Cabin_Collection.zip"
EXPECTED_CABIN_SHA256 = "2cfdbdc2822960d24a87685b1b7ff2c3d353e55fe232fb93cdc236b820cb1613"
HULL_ZIP = ROOT / "input" / "fleet" / "addon" / "HexPiece_Hull_Collection.zip"
EXPECTED_HULL_SHA256 = "a327177990bc265846433d605b3b80f5a8dad22c70ab5019c6bee08013814311"
# 5.2.6: the owner's figureheads (their START_HERE.txt: each carving fitted to every hull, "already in ship bind space"): 46 carvings and
# 8 colossal ones (tools/figureheads.py). Both pinned.
FIGUREHEADS_ZIP = ROOT / "input" / "fleet" / "HexPiece_Figureheads.zip"
EXPECTED_FIGUREHEADS_SHA256 = "ab2e1e07744d24f725b4da3b3c746724644c39d4a7f122d02815b12493f3ad62"
COLOSSAL_ZIP = ROOT / "input" / "fleet" / "HexPiece_Colossal_Figureheads.zip"
EXPECTED_COLOSSAL_SHA256 = "22c483b11429158649db2f5eb87f6c654b98c089d5c18877c4b41147a2aa3502"


class FleetPack:
    """5.1.4: the fleet pack (HexPiece_Fleet/...) read with the owner's cabin collection's overrides/ over it. 5.1.5: all of them (their
    corrected hulls and starter rigs: the room partitions with their doors, the built-in furniture emptied for the rooms, the sloop's
    flag and mainsail turned right); an entry the collection does not override is the fleet pack's own."""

    def __init__(self, fleet, cabin):
        self.fleet = fleet
        self.cabin = cabin
        self.overrides = {n[len("overrides/"):] for n in cabin.namelist() if n.startswith("overrides/") and not n.endswith("/")}
        # the Orchard designs' entries, composed from their files and the pack's own (tools/orchard_fleet.py)
        self.designs = {}

    def namelist(self):
        return self.fleet.namelist() + list(self.designs)

    def read(self, name):
        if name in self.designs:
            return self.designs[name]
        if name.startswith("HexPiece_Fleet/") and name[len("HexPiece_Fleet/"):] in self.overrides:
            return self.cabin.read("overrides/" + name[len("HexPiece_Fleet/"):])
        return self.fleet.read(name)


# 5.1.5: the furniture's names (lang key -> name) and item ids, as the last fleet_assets() found them
DOCKYARD_LANG = {}
FURNITURE_IDS = []
# 5.2.6: the carvings' names and item ids (tools/figureheads.py), as fleet_assets() made them
FIGUREHEAD_LANG = {}
FIGUREHEAD_IDS = []


def open_fleet_pack():
    """The fleet pack read through the cabin collection's overrides (both checked against their pinned hashes); close() closes both."""
    for path, want in ((FLEET_ZIP, EXPECTED_FLEET_SHA256), (CABIN_ZIP, EXPECTED_CABIN_SHA256), (HULL_ZIP, EXPECTED_HULL_SHA256)):
        actual = hashlib.sha256(path.read_bytes()).hexdigest()
        if actual != want:
            raise RuntimeError(f"{path.name} differs from the one inspected: {actual}")
    fleet = zipfile.ZipFile(FLEET_ZIP)
    cabin = zipfile.ZipFile(CABIN_ZIP)
    pack = FleetPack(fleet, cabin)
    pack.close = lambda: (fleet.close(), cabin.close())
    sys.path.insert(0, str(ROOT / "tools"))
    import orchard_fleet
    pack.designs = orchard_fleet.entries(pack.read)
    return pack

# 5.0.6 (the owner's rework file, input/rework/REWORK.zip: "Update all the 2d logos including the existing fruits with my new ones ... I
# also added new 2d icons for the Yoru, Gryphon and Mace (now renamed to Kanabo)"): each of their 64 x 64 logos in place of the icon it
# names. The only original entries the build may replace (the original's own three fruits and the Nika fruit), and only with these.
REWORK_ZIP = ROOT / "input/rework/REWORK.zip"
EXPECTED_REWORK_SHA256 = "e7c3c8c19775e4e12deec9183e9a274da9a77af6861cf8964210332777aac82e"
OWNER_LOGOS = {
    "Hito_Hito_No_Mi.png": "assets/hexhaki/textures/item/nika_fruit.png",
    "magu_magu_no_mi.png": "assets/hexhaki/textures/item/magu_magu_no_mi.png",
    "pika_pika_no_mi.png": "assets/hexhaki/textures/item/pika_pika_no_mi.png",
    "ito_ito_no_mi.png": "assets/hexhaki/textures/item/ito_ito_no_mi.png",
    "mochi_mochi_no_mi.png": "assets/hexhaki/textures/item/mochi_mochi_no_mi.png",
    "noro_noro_no_mi.png": "assets/hexhaki/textures/item/noro_noro_no_mi.png",
    "supa_supa_no_mi.png": "assets/hexhaki/textures/item/supa_supa_no_mi.png",
    "tori_tori_no_mi_model_phoenix.png": "assets/hexhaki/textures/item/tori_tori_no_mi.png",
    "uo_uo_no_mi_model_seiryu.png": "assets/hexhaki/textures/item/uo_uo_no_mi.png",
    "yoru.png": "assets/hexhaki/textures/item/katana/yoru_icon.png",
    "gryphon.png": "assets/hexhaki/textures/item/katana/gryphon_icon.png",
    "mace.png": "assets/hexhaki/textures/item/katana/iron_mace_icon.png",
}


# 5.4.9 (the owner: "New gura gura 2d logo", input/gura/GuraGura2d.zip): the owner's logos brought to an icon by a tool (tools/gura_icon.py,
# the zip's sha256 pinned there), committed under src/main/logos/, each in place of the original's icon it names (as OWNER_LOGOS are)
OWNER_LOGO_FILES = {
    "src/main/logos/gura_gura_no_mi.png": "assets/hexhaki/textures/item/gura_gura_no_mi.png",
}


# 5.0.7: the owner's logos for the lesser fruits (new textures, not replacing any: each fruit's item model names it)
NEW_LOGOS = {
    "kiro_kiro_no_mi.png": "assets/hexhaki/textures/item/kiro_kiro_no_mi.png",
    "sube_sube_no_mi.png": "assets/hexhaki/textures/item/sube_sube_no_mi.png",
    "bane_bane_no_mi.png": "assets/hexhaki/textures/item/bane_bane_no_mi.png",
    "bomu_bomu_no_mi.png": "assets/hexhaki/textures/item/bomu_bomu_no_mi.png",
    "shari_shari_no_mi.png": "assets/hexhaki/textures/item/shari_shari_no_mi.png",
    "beri_beri_no_mi.png": "assets/hexhaki/textures/item/beri_beri_no_mi.png",
    "kuku_kuku_no_mi.png": "assets/hexhaki/textures/item/kuku_kuku_no_mi.png",
    "fuku_fuku_no_mi.png": "assets/hexhaki/textures/item/fuku_fuku_no_mi.png",
}


def owner_logos():
    """5.0.6: {jar entry: the owner's logo} (REWORK.zip's New_Item_Logos, SHA pinned; each a square PNG)."""
    data = REWORK_ZIP.read_bytes()
    digest = hashlib.sha256(data).hexdigest()
    if digest != EXPECTED_REWORK_SHA256:
        raise RuntimeError(f"input/rework/REWORK.zip changed (sha256 {digest}): look at it, then pin it in build.py")
    out = {}
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        for logo, entry in {**OWNER_LOGOS, **NEW_LOGOS}.items():
            png = z.read("New_Item_Logos/" + logo)
            if png[:8] != b"\x89PNG\r\n\x1a\n":
                raise RuntimeError(f"REWORK.zip's {logo} is not a PNG")
            w, h = struct.unpack(">II", png[16:24])
            if w != h or w < 16:
                raise RuntimeError(f"REWORK.zip's {logo} is not a square icon ({w} x {h})")
            out[entry] = png
    for path, entry in OWNER_LOGO_FILES.items():
        png = (ROOT / path).read_bytes()
        w, h = struct.unpack(">II", png[16:24])
        if png[:8] != b"\x89PNG\r\n\x1a\n" or w != h or w < 16:
            raise RuntimeError(f"{path} is not a square PNG icon (run its tool)")
        out[entry] = png
    return out
# the fleet's ships by size (their deeds' order), the Orchard designs after them, then any other ship of the pack by id
FLEET_FIRST = ("cinderfin_sloop", "tern_patrol_cutter", "pirate_brig", "marine_patrol_brig", "vermilion_wyrm", "g8_breakwater",
               "pipit", "clover", "kestrel", "crownwake", "grand_clover")
FLEET_NAMES = {"vermilion_wyrm": "Vermilion Wyrm", "g8_breakwater": "G-8 Breakwater", "cinderfin_sloop": "Cinderfin Sloop",
               "tern_patrol_cutter": "Tern Patrol Cutter", "pirate_brig": "Emberwake Brig", "marine_patrol_brig": "Galeguard Patrol Brig"}
# 5.0.4: each hull's strength (her hull points: her size's), by her catalog tier (1 starter, 2 brig, 3 flagship) and side
FLEET_STRENGTH = {("pirate", 1): 450, ("marine", 1): 520, ("pirate", 2): 850, ("marine", 2): 1000, ("pirate", 3): 1400, ("marine", 3): 2000}


def fleet_ships(pack):
    """5.0.1: every ship the pack holds: a definitions/<id>.json with its geo, clips and atlas beside it (a new ship, or a new size of
    one, is in the game with her files alone)."""
    names = set(pack.namelist())
    found = []
    for name in sorted(names):
        if name.startswith("HexPiece_Fleet/definitions/") and name.endswith(".json"):
            ship = name.rsplit("/", 1)[1][:-5]
            if "solids" not in json.loads(pack.read(name)):
                continue  # 5.0.4: not a ship's (the shipyard's catalog)
            need = [f"HexPiece_Fleet/assets/hexpiece/geo/{ship}.geo.json", f"HexPiece_Fleet/assets/hexpiece/animations/{ship}.animation.json",
                    f"HexPiece_Fleet/assets/hexpiece/textures/entity/ship/{ship}.png"]
            missing = [n for n in need if n not in names]
            if missing:
                raise RuntimeError(f"Fleet ship {ship}: the pack lacks {missing}")
            if not re.fullmatch(r"[a-z0-9_]+", ship):
                raise RuntimeError(f"Fleet ship id {ship!r}: only a-z, 0-9 and _ (it names her entity and her deed)")
            found.append(ship)
    return sorted(found, key=lambda s: (FLEET_FIRST.index(s) if s in FLEET_FIRST else len(FLEET_FIRST), s))


def wild_assets():
    """6.1.9: {jar entry: bytes} for HexB1tDev's wildlife (tools/animals_bake.py), its packs checked against their pinned hashes."""
    for path, want in ANIMAL_ZIPS.items():
        actual = hashlib.sha256(path.read_bytes()).hexdigest()
        if actual != want:
            raise RuntimeError(f"{path.name} differs from the one inspected: {actual}")
    sys.path.insert(0, str(ROOT / "tools"))
    import animals_bake
    return animals_bake.assets()


def ushi_assets():
    """6.2.7: {jar entry: bytes} for the Kaku hybrid (tools/animals_bake.py kaku_assets), its project checked against its pinned hash."""
    actual = hashlib.sha256(KAKU_FILE.read_bytes()).hexdigest()
    if actual != EXPECTED_KAKU_SHA256:
        raise RuntimeError(f"{KAKU_FILE.name} differs from the one inspected: {actual}")
    sys.path.insert(0, str(ROOT / "tools"))
    import animals_bake
    return animals_bake.kaku_assets()


def phoenix_assets():
    """{jar entry: bytes} for the Tori Tori no Mi's phoenix (tools/phoenix_pack.py), the pack checked against its pinned hash."""
    actual = hashlib.sha256(MARCO_PACK.read_bytes()).hexdigest()
    if actual != EXPECTED_MARCO_SHA256:
        raise RuntimeError(f"{MARCO_PACK.name} differs from the one inspected: {actual}")
    sys.path.insert(0, str(ROOT / "tools"))
    import phoenix_pack
    return phoenix_pack.assets()


def lucci_assets():
    """6.2.8: {jar entry: bytes} for the Neko Neko no Mi (tools/lucci_bake.py), the pack checked against its pinned hash."""
    actual = hashlib.sha256(NEKO_PACK.read_bytes()).hexdigest()
    if actual != EXPECTED_NEKO_SHA256:
        raise RuntimeError(f"{NEKO_PACK.name} differs from the one inspected: {actual}")
    actual = hashlib.sha256(NEKO_FORMS.read_bytes()).hexdigest()
    if actual != EXPECTED_NEKO_FORMS_SHA256:
        raise RuntimeError(f"{NEKO_FORMS.name} differs from the one inspected: {actual}")
    actual = hashlib.sha256(NEKO_DEMISE.read_bytes()).hexdigest()
    if actual != EXPECTED_NEKO_DEMISE_SHA256:
        raise RuntimeError(f"{NEKO_DEMISE.name} differs from the one inspected: {actual}")
    sys.path.insert(0, str(ROOT / "tools"))
    import lucci_bake
    return lucci_bake.assets()


def allo_assets():
    """6.6.7: {jar entry: bytes} for the Ryu Ryu no Mi, Model: Allosaurus (tools/allo_bake.py), the pack checked against its pinned hash."""
    actual = hashlib.sha256(RYU_PACK.read_bytes()).hexdigest()
    if actual != EXPECTED_RYU_SHA256:
        raise RuntimeError(f"{RYU_PACK.name} differs from the one inspected: {actual}")
    sys.path.insert(0, str(ROOT / "tools"))
    import allo_bake
    return allo_bake.assets()


def suna_assets():
    """6.7.6: {jar entry: bytes} for the Suna Suna no Mi (tools/suna_bake.py), the pack checked against its pinned hash."""
    actual = hashlib.sha256(SUNA_PACK.read_bytes()).hexdigest()
    if actual != EXPECTED_SUNA_SHA256:
        raise RuntimeError(f"{SUNA_PACK.name} differs from the one inspected: {actual}")
    sys.path.insert(0, str(ROOT / "tools"))
    import suna_bake
    return suna_bake.assets()


def jiki_assets():
    """6.7.7: {jar entry: bytes} for the Jiki Jiki no Mi (tools/jiki_bake.py), the pack checked against its pinned hash."""
    actual = hashlib.sha256(JIKI_PACK.read_bytes()).hexdigest()
    if actual != EXPECTED_JIKI_SHA256:
        raise RuntimeError(f"{JIKI_PACK.name} differs from the one inspected: {actual}")
    sys.path.insert(0, str(ROOT / "tools"))
    import jiki_bake
    return jiki_bake.assets()


def pika_assets():
    """6.7.8: {jar entry: bytes} for the Pika Pika no Mi's visual rework (tools/pika_bake.py), the pack checked against its pinned
    hash; the glow atlas both packs carry must be the same file, the one copy coming from the Jiki pack."""
    actual = hashlib.sha256(PIKA_PACK.read_bytes()).hexdigest()
    if actual != EXPECTED_PIKA_SHA256:
        raise RuntimeError(f"{PIKA_PACK.name} differs from the one inspected: {actual}")
    sys.path.insert(0, str(ROOT / "tools"))
    import jiki_bake
    import pika_bake
    if pika_bake.shared() != jiki_bake.assets()[pika_bake.SHARED]:
        raise RuntimeError("The Light and Jiki packs carry different glow atlases")
    return pika_bake.assets()


def beast_assets():
    """5.4.6: {jar entry: bytes} for the owner's giant sea beasts (input/seabeasts/HexPiece_Giant_Sea_Beasts.zip, as they are): each one's
    GeckoLib model, texture and clips under assets/hexpiece/ (the pack's own resource ids: Integration.txt "Keep the existing resource
    IDs"), every one of the fourteen clips the game plays (beast/BeastPose) there."""
    out = {}
    with zipfile.ZipFile(BEASTS_ZIP) as pack:
        names = set(pack.namelist())
        for beast in BEASTS:
            files = [f"assets/hexpiece/geo/{beast}.geo.json", f"assets/hexpiece/animations/{beast}.animation.json",
                     f"assets/hexpiece/textures/entity/{beast}.png"]
            for name in files:
                if name not in names:
                    raise RuntimeError(f"The sea beasts' pack lacks {name}")
                out[name] = pack.read(name)
            clips = json.loads(out[files[1]])["animations"]
            need = ["idle_underwater", "swim", "chase", "surface", "surface_idle", "dive", "bite", "lunge", "breach", "hurt", "death",
                    "turn_left", "turn_right"]
            missing = [c for c in need if f"animation.{beast}.{c}" not in clips]
            if missing:
                raise RuntimeError(f"The sea beast {beast} lacks the clips {missing}")
    return out


def boss_pack(pack):
    """A boss pack opened (BOSS_PACKS' key: a zip, or a zip and the zip inside it; the Bosses Rework checked against its pinned hash)."""
    if isinstance(pack, tuple):
        outer, inner = pack
        actual = hashlib.sha256(outer.read_bytes()).hexdigest()
        if outer == BOSSES_REWORK and actual != EXPECTED_BOSSES_REWORK_SHA256:
            raise RuntimeError(f"{outer.name} differs from the one inspected: {actual}")
        with zipfile.ZipFile(outer) as z:
            return zipfile.ZipFile(io.BytesIO(z.read(inner)))
    return zipfile.ZipFile(pack)


def boss_assets():
    """5.6.2: {jar entry: bytes} for the legendary bosses (BOSS_PACKS, as they are): each model's geo and clips and the two textures
    under assets/hexpiece/, every clip the game plays (boss/BossPose) checked there."""
    out = {}
    for key, models in BOSS_PACKS.items():
        label = key[1] if isinstance(key, tuple) else key.name
        with boss_pack(key) as pack:
            names = set(pack.namelist())
            for model, need in models.items():
                files = [f"assets/hexpiece/geo/{model}.geo.json", f"assets/hexpiece/animations/{model}.animation.json"]
                if model in BOSS_TEXTURES:
                    files.append(f"assets/hexpiece/textures/entity/{model}.png")
                for name in files:
                    if name not in names:
                        raise RuntimeError(f"The boss pack {label} lacks {name}")
                    out[name] = pack.read(name)
                clips = json.loads(out[files[1]])["animations"]
                missing = [c for c in need if f"animation.{model}.{c}" not in clips]
                if missing:
                    raise RuntimeError(f"The boss {model} lacks the clips {missing}")
    return out


# 6.4.3: Sea Living, HexB1tDev's kitchen and tailoring pack (input/sea_living/Sea-Living.zip, read by tools/sea_living.py; pinned with
# the Grand Fleet's, grand_fleet_catalog): its items' icons and models (the Grand Fleet's come with its clothing), the cookbook's table and
# cover, its recipes, the cookbook's recipe and the fish tag. It replaces the 500 seafood foods (tools/cooking_data.py, no longer used).
SEA_LIVING_PREFIXES = ("assets/hexhaki/cooking/", "data/hexhaki/recipes/sea_living/", "data/hexhaki/advancements/recipes/sea_living/", "data/hexhaki/recipes/seafood/cookbook.json",
                       "data/hexhaki/tags/items/seafood/fish.json", "assets/hexhaki/models/item/cookbook.json",
                       "assets/hexhaki/textures/item/cookbook.png")


def sea_living_tool():
    sys.path.insert(0, str(ROOT / "tools"))
    import sea_living
    return sea_living


def sea_living_assets():
    """6.4.3: {jar entry: bytes} for Sea Living (tools/sea_living.py generate()), its pack checked against its pinned hash."""
    actual = hashlib.sha256(SEA_LIVING_PACK.read_bytes()).hexdigest()
    if actual != EXPECTED_SEA_LIVING_SHA256:
        raise RuntimeError(f"{SEA_LIVING_PACK.name} differs from the one inspected: {actual}")
    return sea_living_tool().generate(str(SEA_LIVING_PACK))


def check_old_lord():
    """5.4.6 (the owner: "Delete entirely the old Lord of the coast and add this one"): nothing of the old Lord of the Coast (its
    classes, its baked model and clips, its textures, its tools) is in the jar again."""
    found = []
    with zipfile.ZipFile(OUTPUT) as jar:
        for name in jar.namelist():
            if OLD_LORD.search(name.encode("utf-8")):
                found.append(f"{name} (its name)")
            if name.endswith((".png", ".ogg", ".hkm", ".sry", ".bin")):
                continue  # binary
            hit = OLD_LORD.search(jar.read(name))
            if hit:
                found.append(f"{name}: {hit.group(0).decode('utf-8', 'replace')}")
    if found:
        raise RuntimeError(f"The old Lord of the Coast is still in the jar ({len(found)}): {found[:20]}")


HULL_SHELL_CACHE = BUILD / "hull-shells"


MODEL_TOOLS = ("cabin_walls", "fleet_merge", "hull_shells", "middle_deck", "ship_fixes")


def tools_behind(*names):
    """6.9.0: the source of the named tools and of every tool they import in turn, in name order: what a kept model is made with. (Another
    tool changing, an icon's generator for one, leaves the kept models as they are.)"""
    found, waiting = {}, list(names)
    while waiting:
        name = waiting.pop()
        file = ROOT / "tools" / (name + ".py")
        if name in found or not file.exists():
            continue
        found[name] = file.read_bytes()
        for line in re.findall(r"^[ \t]*(?:import|from)[ \t]+([^\n#;]+)", found[name].decode("utf-8"), re.M):
            waiting += re.findall(r"\w+", line)
    return b"\0".join(name.encode() + b"\0" + found[name] for name in sorted(found))


def ship_model(job):
    """5.5.4: one model of one ship through every step her own takes ({@code job}: ship, her rig's model with her rail lanterns out, her
    outfit patches, her fitting choices): her fittings merged in (tools/fleet_merge.py), her sheets' faces, her middle floor
    (tools/middle_deck.py), her walls (tools/cabin_walls.py), her banners, her mending (tools/ship_fixes.py): {mended, painted,
    outfit_bones, option_bones, walls, extra}. A module function so the hull shells' models are made side by side (hull_shell_assets)."""
    sys.path.insert(0, str(ROOT / "tools"))
    import cabin_walls
    import fleet_merge
    import middle_deck
    import ship_fixes
    ship, base, outfits, options = job
    merged, ob, pb = fleet_merge.merged(base, outfits, options)
    merged = sheet_faces(merged)
    painted = merged  # (her paint groups as the pack's faces count them: a saved paint keeps its parts)
    # 5.1.9 (the owner: "the seats in the middle floor are super pointless, should be decorations, a room and lots of upgradable
    # storage"): her middle floor's seat rows out and the flagships' fore cabin's wall in (tools/middle_deck.py)
    merged = middle_deck.unseated(ship, merged)
    # (and her fittings' long parts that ran through her into her rooms cut where they go into her: the Breakwater's figurehead's
    # struts crossed her fore cabin)
    merged = middle_deck.unpierced(ship, merged)
    # 5.2.7 (the owner, of the sloop's lower deck: "there's still holes in the wall ... random like boards that are just sticking out of
    # a wall ... a random sign here that does nothing ... all the fucking walls in this place are not attached to anything or finish
    # anywhere ... there's one wall at the very front of the stairs that is not needed"): her picture rails and her hold's slanted boards
    # out of every hull, the sloop's wall at the foot of her stairs out, and every wall of her rooms run out to her side and up into her
    # deck (tools/cabin_walls.py)
    merged = cabin_walls.trimmed(ship, merged)
    walls = []
    merged = middle_deck.partitioned(ship, merged, walls)
    merged = cabin_walls.finished(ship, merged, walls)
    merged = banner_rows(merged)
    # 5.1.8 (the owner, of 5.1.7: "there can't be any glitches"): her faces that fight mended, her floating knees taken out
    # (tools/ship_fixes.py; the owner's files as they are)
    mends, extra = [], []
    merged = ship_fixes.mended(ship, merged, mends, extra)
    return {"mended": merged, "painted": painted, "outfit_bones": ob, "option_bones": pb, "walls": walls, "extra": extra}


def shell_model(job):
    """5.5.4: a hull shell's model of her working rig (ship_model on her model with the hull bone's cubes swapped for the shell's), kept
    under build/hull-shells by a hash of all it is made from (the tools, this file's steps): a rebuild need not mend her again."""
    import inspect
    sys.path.insert(0, str(ROOT / "tools"))
    import hull_shells
    ship, base, outfits, options, cubes = job
    tools = tools_behind(*MODEL_TOOLS)
    key = hull_shells.key(ship, base, tools, inspect.getsource(sheet_faces), inspect.getsource(banner_rows), inspect.getsource(ship_model),
                          json.dumps(cubes), *[p for o in outfits for p in o], *[p for o in options for p in o])
    cache = HULL_SHELL_CACHE / (key + ".json")
    if cache.exists():
        made = json.loads(cache.read_text(encoding="utf-8"))
        made["mended"] = made["mended"].encode()
        return made
    made = ship_model((ship, hull_shells.swapped(base, "hull", cubes), outfits, options))
    # (its solids as JSON gives them back: one made now and one read from the cache compare the same)
    kept = json.loads(json.dumps({"walls": made["walls"], "extra": made["extra"]}))
    HULL_SHELL_CACHE.mkdir(parents=True, exist_ok=True)
    tmp = cache.with_suffix(".tmp%d" % os.getpid())
    tmp.write_text(json.dumps(dict(kept, mended=made["mended"].decode())), encoding="utf-8")
    tmp.replace(cache)
    kept["mended"] = made["mended"]
    return kept


RIG_MODEL_CACHE = BUILD / "rig-models"


def design_model(job):
    """An Orchard design's model ({@code job} as {@link ship_model}'s): her guns merged in, her ensigns' and banner sails' faces set, her
    faces that fight and her loose parts mended as every hull's are. Her rooms and walls are her own: no step of the present hulls'
    cabins touches her, and her lawn's blades are left as they grow. Kept under build/rig-models as the others' are."""
    import inspect
    sys.path.insert(0, str(ROOT / "tools"))
    import fleet_merge
    import hull_shells
    import orchard_fleet
    import ship_fixes
    ship, base, outfits, options = job
    key = hull_shells.key(ship, base, tools_behind("fleet_merge", "ship_fixes"), inspect.getsource(sheet_faces), inspect.getsource(banner_rows),
                          inspect.getsource(design_model), *[p for o in outfits for p in o], *[p for o in options for p in o])
    cache = RIG_MODEL_CACHE / (key + ".json")
    if cache.exists():
        kept = json.loads(cache.read_text(encoding="utf-8"))
        for name in ("mended", "painted"):
            kept[name] = kept[name].encode()
        return kept
    merged, ob, pb = fleet_merge.merged(base, outfits, options)
    painted = sheet_faces(merged)
    model = json.loads(banner_rows(painted))
    lawn = [b for b in model["minecraft:geometry"][0]["bones"] if b["name"] == orchard_fleet.LAWN]
    blades = [b.pop("cubes") for b in lawn]
    mends, extra = [], []
    model = json.loads(ship_fixes.mended(ship, json.dumps(model).encode(), mends, extra))
    for b in model["minecraft:geometry"][0]["bones"]:
        if b["name"] == orchard_fleet.LAWN:
            b["cubes"] = blades.pop(0)
    made = json.dumps(model, separators=(",", ":"))
    kept = json.loads(json.dumps({"outfit_bones": ob, "option_bones": pb, "walls": [], "extra": extra}))
    RIG_MODEL_CACHE.mkdir(parents=True, exist_ok=True)
    tmp = cache.with_suffix(".tmp%d" % os.getpid())
    tmp.write_text(json.dumps(dict(kept, mended=made, painted=painted.decode(), mends=mends)), encoding="utf-8")
    tmp.replace(cache)
    return dict(kept, mended=made.encode(), painted=painted)


def hull_model(job):
    """A hull's model in one of her rigs: a design's (design_model), any other's (rig_model)."""
    import orchard_fleet
    return design_model(job) if job[0] in orchard_fleet.DESIGNS else rig_model(job)


def rig_model(job):
    """6.9.0: a ship's model in one of her rigs (ship_model), kept under build/rig-models by a hash of all it is made from, as the hull
    shells' models are (shell_model): a rebuild need not mend her again."""
    import inspect
    sys.path.insert(0, str(ROOT / "tools"))
    import hull_shells
    ship, base, outfits, options = job
    tools = tools_behind(*MODEL_TOOLS)
    key = hull_shells.key(ship, base, tools, inspect.getsource(sheet_faces), inspect.getsource(banner_rows), inspect.getsource(ship_model),
                          inspect.getsource(rig_model), *[p for o in outfits for p in o], *[p for o in options for p in o])
    cache = RIG_MODEL_CACHE / (key + ".json")
    if cache.exists():
        kept = json.loads(cache.read_text(encoding="utf-8"))
        for name in ("mended", "painted"):
            kept[name] = kept[name].encode()
        return kept
    made = ship_model(job)
    # (one made now and one read from the cache compare the same)
    kept = json.loads(json.dumps({k: v for k, v in made.items() if k not in ("mended", "painted")}))
    RIG_MODEL_CACHE.mkdir(parents=True, exist_ok=True)
    tmp = cache.with_suffix(".tmp%d" % os.getpid())
    tmp.write_text(json.dumps(dict(kept, mended=made["mended"].decode(), painted=made["painted"].decode())), encoding="utf-8")
    tmp.replace(cache)
    return dict(kept, mended=made["mended"], painted=made["painted"])


def hull_shell_assets(out, definitions, ship_rigs, shell_inputs, geos):
    """5.5.4 (the owner's list: "the hull collection", input/fleet/addon/HexPiece_Hull_Collection.zip: four hulls a ship): each ship the
    collection has hulls for gets them all in each of her rig's models (tools/hull_shells.compose: the bones a shell changes as leaf
    bones, one for each), her definition its "shells" (id, name, the bones it shows, the solids it takes away and adds, how she sails in
    it: fleet/ShipTypes) and "shell_bones"; returns each shell's grid of squares (data/hexpiece/dockyard/grid/<ship>__<shell>.json, read
    off the shell's own model and solids). The shells' models are made side by side and kept (shell_model)."""
    import multiprocessing
    sys.path.insert(0, str(ROOT / "tools"))
    import hull_shells
    grids = {}
    with zipfile.ZipFile(HULL_ZIP) as hulls:
        rows = hull_shells.catalog(hulls)
        jobs = []
        for ship, ship_rows in rows.items():
            if ship not in definitions:
                raise RuntimeError(f"hull collection: no ship {ship} in the fleet")
            base, outfits, options, _ = shell_inputs[ship]
            for row in ship_rows:
                jobs.append((ship, base, outfits, options, hull_shells.shell_cubes(hulls, row)))
    with multiprocessing.get_context("fork").Pool(min(4, os.cpu_count() or 1)) as pool:
        made = pool.map(shell_model, jobs, chunksize=1)
    by_ship = {}
    for job, m in zip(jobs, made):
        by_ship.setdefault(job[0], []).append(m)
    for ship, ship_rows in rows.items():
        definition = definitions[ship]
        standard_work = geos[ship]
        variants_work = {row["option"]: m["mended"] for row, m in zip(ship_rows, by_ship[ship])}
        pairs = hull_shells.differing(standard_work, variants_work)
        work_bones = {b["name"]: b for b in json.loads(standard_work)["minecraft:geometry"][0]["bones"]}
        shown = every = None
        for rig_id, (entry, model) in ship_rigs[ship].items():
            # every rig wears the same hull: a shell's bones in her other rigs are her working rig's (checked: those bones the same)
            variants = {}
            rig_bones = {b["name"]: b for b in json.loads(model)["minecraft:geometry"][0]["bones"]}
            for option, shell_work in variants_work.items():
                if rig_id == "working":
                    variants[option] = shell_work
                    continue
                shell_bones = {b["name"]: b for b in json.loads(shell_work)["minecraft:geometry"][0]["bones"]}
                data = json.loads(model)
                for bone in data["minecraft:geometry"][0]["bones"]:
                    if option in pairs.get(bone["name"], []):
                        if rig_bones[bone["name"]].get("cubes", []) != work_bones[bone["name"]].get("cubes", []):
                            raise RuntimeError(f"hull collection: {ship} rig {rig_id}: bone {bone['name']} is not her working rig's")
                        bone["cubes"] = shell_bones[bone["name"]].get("cubes", [])
                variants[option] = json.dumps(data, separators=(",", ":")).encode()
            composed, rig_shown, rig_every = hull_shells.compose(model, variants, pairs)
            if shown is not None and (rig_shown != shown or rig_every != every):
                raise RuntimeError(f"hull collection: {ship} rig {rig_id}: her shell bones differ from her other rigs'")
            shown, every = rig_shown, rig_every
            out[entry] = composed
        standard_solids = shell_inputs[ship][3]
        shells = [dict(id=hull_shells.STANDARD, bones=shown[hull_shells.STANDARD], remove=[], add=[],
                       **hull_shells.SHELL_TRAITS[hull_shells.STANDARD])]
        for row, m in zip(ship_rows, by_ship[ship]):
            removed, added = hull_shells.solid_delta(standard_solids, m["extra"] + m["walls"])
            remove = sorted(set(row.get("remove_solid_ids", [])) | set(removed))
            add = list(row.get("add_solids", [])) + added
            traits = dict(hull_shells.SHELL_TRAITS[row["option"]])
            traits.setdefault("name", row["label"])
            shells.append(dict(id=row["option"], bones=shown[row["option"]], remove=remove, add=add, **traits))
            # her grid of squares in this hull: its own model, her solids as this hull makes them
            shelled = json.loads(json.dumps(definition))
            shelled["solids"] = [sd for sd in shelled["solids"] if sd["id"] not in set(remove)] + add
            grids[f"data/hexpiece/dockyard/grid/{ship}__{row['option']}.json"] = deck_grid(
                ship, m["mended"], json.dumps(shelled, indent=1).encode(), name=f"{ship}__{row['option']}")
        known = {sd["id"] for sd in definition["solids"]}
        for sh in shells:
            missing = [i for i in sh["remove"] if i not in known]
            if missing:
                raise RuntimeError(f"hull collection: {ship} {sh['id']}: takes away solids she has not: {missing[:5]}")
        definition["shells"] = shells
        definition["shell_bones"] = every
        out[f"data/hexpiece/ships/{ship}.json"] = json.dumps(definition, indent=1).encode()
    return grids


def fleet_assets():
    """4.9.5: {jar entry: bytes} for the owner's fleet (input/fleet/HexPiece_Modular_Fleet.zip, the owner's models as they are): each
    ship's GeckoLib model, clips and atlas under assets/hexpiece/ (GeckoLib's own paths), and its definition (the models' contract:
    solids, decks, points, guns) as data/hexpiece/ships/<id>.json (fleet/ShipTypes). 5.0.1: every ship the pack holds, and for each her
    deed's model and simple icon (tools/fleet_icon.py: her own colours), and the fleet's index (data/hexpiece/ships/index.json: her id
    and name, what fleet/ShipTypes.IDS registers). Her names: fleet_names()."""
    sys.path.insert(0, str(ROOT / "tools"))
    import cabin_walls
    import deck_lantern
    import fleet_icon
    import middle_deck
    import multiprocessing
    import orchard_fleet
    out = {}
    geos = {}
    ship_rigs = {}
    shell_inputs = {}
    index = []
    pack = open_fleet_pack()
    definitions = {}
    try:
        ships = fleet_ships(pack)
        art = fleet_icon.ship_files(pack)
        names = set(pack.namelist())
        catalog = json.loads(pack.read("HexPiece_Fleet/definitions/shipyard_catalog.json")) \
            if "HexPiece_Fleet/definitions/shipyard_catalog.json" in names else {"tiers": {}, "rigs": {}}
        out["data/hexpiece/ships/catalog.json"] = json.dumps(catalog, indent=2).encode()
        # 5.0.4: her place in her side's line (the catalog's tiers: starter, brig, flagship) and the next hull up
        line = {}
        for side, tiers in catalog.get("tiers", {}).items():
            ordered = sorted(tiers, key=lambda t: t["tier"])
            for i, t in enumerate(ordered):
                line[t["hull"]] = {"side": side, "line": side, "tier": t["tier"], "price": t.get("price", 0),
                                   "upgrade_to": ordered[i + 1]["hull"] if i + 1 < len(ordered) else None}

        def asset(resource):
            # "hexpiece:geo/outfits/x/y.geo.json" -> the pack's entry
            ns, path = resource.split(":", 1)
            return f"HexPiece_Fleet/assets/{ns}/{path}"

        # 6.9.0: every ship's model in each of her rigs, made side by side (rig_model)
        jobs = []
        fitted = {}
        for ship in ships:
            definition = json.loads(pack.read(f"HexPiece_Fleet/definitions/{ship}.json"))
            # 5.0.4: every outfit slot's patch and every fitting choice merged in as bones of their own (tools/fleet_merge.py)
            outfits = [(slot["socket"], pack.read(asset(slot["resource"]))) for slot in definition.get("outfit_slots", [])]
            options = []
            opts_name = f"HexPiece_Fleet/customization/{ship}_options.json"
            if opts_name in names:
                for o in json.loads(pack.read(opts_name))["options"]:
                    if o["slot"] == "lantern":
                        continue  # 5.2.5: her rail lanterns are gone (crafted and placed now: tools/deck_lantern.py), their caged lamp too
                    options.append((o["slot"], o["choice"], o["operation"], pack.read("HexPiece_Fleet/customization/" + o["file"])))
            rigs = [{"id": "working", "geo": f"hexpiece:geo/{ship}.geo.json", "animation": f"hexpiece:animations/{ship}.animation.json",
                     "price": 0}]
            for rig in catalog.get("rigs", {}).get(ship, []):
                if rig["id"] != "working":
                    rigs.append(rig)
            for rig in rigs:
                # 5.2.5: her own rail lanterns out of her model: the deck lantern made of them is crafted and set on her squares
                # (tools/deck_lantern.py, tools/dockyard_assets.py)
                base, _ = deck_lantern.unlit(pack.read(asset(rig["geo"])))
                jobs.append((ship, base, outfits, options))
            fitted[ship] = (definition, outfits, options, rigs)
        with multiprocessing.get_context("fork").Pool(min(4, os.cpu_count() or 1)) as pool:
            models = iter(list(zip(jobs, pool.map(hull_model, jobs, chunksize=1))))
        for ship in ships:
            definition, outfits, options, rigs = fitted[ship]
            outfit_bones = option_bones = None
            rig_models = {}
            ship_rigs[ship] = rig_models
            for rig in rigs:
                geo_entry = asset(rig["geo"])
                (_, base, _, _), made = next(models)
                merged, ob, pb, painted = made["mended"], made["outfit_bones"], made["option_bones"], made["painted"]
                rig_models[rig["id"]] = (geo_entry[len("HexPiece_Fleet/"):], merged)
                if rig["id"] == "working":
                    geos[ship] = merged
                    mended_solids = made["extra"] + made["walls"]
                    shell_inputs[ship] = (base, outfits, options, mended_solids)
                if outfit_bones is not None and (ob != outfit_bones or pb != option_bones):
                    raise RuntimeError(f"Fleet ship {ship}: rig {rig['id']} lacks bones its fittings need")
                outfit_bones, option_bones = ob, pb
                out[geo_entry[len("HexPiece_Fleet/"):]] = merged
                anim_entry = asset(rig["animation"])
                out[anim_entry[len("HexPiece_Fleet/"):]] = pack.read(anim_entry)
            out[f"assets/hexpiece/textures/entity/ship/{ship}.png"] = pack.read(f"HexPiece_Fleet/assets/hexpiece/textures/entity/ship/{ship}.png")
            # 5.1.3: her liveries (the pack's customization/<ship>_alternate.png: a whole second atlas, the same UVs) and, where the pack
            # gives a plain sail tile, her sail cloth (its README: the heraldic sail at (0,256)-(256,512), plain canvas the tile beside it)
            liveries = ["standard"]
            alternate = f"HexPiece_Fleet/customization/{ship}_alternate.png"
            if alternate in names:
                out[f"assets/hexpiece/textures/entity/ship/{ship}_alternate.png"] = pack.read(alternate)
                liveries.append("alternate")
            design = bool(definition.get("design"))
            sail_cloth = definition.get("sail_cloth")
            if f"HexPiece_Fleet/customization/{ship}_plain_sail.png" in names:
                sail_cloth = {"heraldic": [0, 256, 256, 512], "plain": [256, 256, 512, 512]}
            # 5.0.4: a hull whose definition gives no collision to her rails (the pack's four new hulls: their solids stop at the deck,
            # their rails and bulwarks are drawn only) has it from her model's own rail cubes: walking into the rail one sees stops at it
            # (a rail is never stepped onto: fleet/Prism.rail), never through it into the sea
            if not any(sd["id"].startswith("railings/") for sd in definition["solids"]):
                definition["solids"].extend(rail_solids(json.loads(pack.read(f"HexPiece_Fleet/assets/hexpiece/geo/{ship}.geo.json")),
                                                        definition["solids"]))
            # 5.1.9: her fore cabin's wall's solids, and her seat rows' points and solids out (tools/middle_deck.py); 5.2.7: her rooms'
            # walls' new boards' solids, and the sloop's wall at the foot of her stairs out (tools/cabin_walls.py)
            definition["solids"].extend(mended_solids)
            if not design:
                middle_deck.unseat_definition(ship, definition)
                cabin_walls.trimmed_definition(ship, definition)
            place = line.get(ship, {"side": "pirate", "line": ship, "tier": definition.get("tier", 1) if design else 1,
                                    "price": definition.get("price", 0), "upgrade_to": definition.get("upgrade_to")})
            name = definition.get("name") or FLEET_NAMES.get(ship) or " ".join(w.capitalize() for w in ship.split("_"))
            definition.update({
                "name": name, "side": place["side"], "line": place["line"], "tier": place["tier"], "price": place["price"],
                "hull_strength": definition["hull_strength"] if design else FLEET_STRENGTH.get((place["side"], place["tier"]), 1400),
                "rigs": [{k: r[k] for k in ("id", "geo", "animation", "price") if k in r} | {"factors": [r.get("sail_area_factor", 1),
                          r.get("mast_mass_factor", 1), r.get("turn_response_factor", 1), r.get("extra_height_blocks", 0)]} for r in rigs],
                "outfit_bones": outfit_bones, "option_bones": option_bones,
                "paint_groups": paint_groups(json.loads(painted), orchard_fleet.PAINT if design else {}), "liveries": liveries})
            definition.update(look_tiles(json.loads(merged)))
            definition["sails"] = sail_list({r["id"]: json.loads(rig_models[r["id"]][1]) for r in rigs})
            if sail_cloth:
                definition["sail_cloth"] = sail_cloth
            if place["upgrade_to"]:
                definition["upgrade_to"] = place["upgrade_to"]
            out[f"data/hexpiece/ships/{ship}.json"] = json.dumps(definition, indent=1).encode()
            definitions[ship] = definition
            index.append({"id": ship, "name": name})
            out[f"assets/hexhaki/models/item/fleet_{ship}.json"] = json.dumps(
                {"parent": "minecraft:item/generated", "textures": {"layer0": f"hexhaki:item/fleet/{ship}"}}, indent=2).encode()
            geo, tex = art[ship]
            out[f"assets/hexhaki/textures/item/fleet/{ship}.png"] = orchard_fleet.icon(ship) if design else fleet_icon.icon_png(geo, tex)
        # 5.5.4 (the owner's list: "the hull collection"): each hull of the collection built into her models, her definition told
        # (tools/hull_shells.py); her grid of squares for each
        shell_grids = hull_shell_assets(out, definitions, ship_rigs, shell_inputs, geos)
        # 5.1.5: the cabin collection's furniture (tools/dockyard_assets.py)
        import dockyard_assets
        # 5.2.5: her deck lantern made of the Vermilion Wyrm's own rail lantern, as the pack gives it
        wyrm = ("HexPiece_Fleet/assets/hexpiece/geo/vermilion_wyrm.geo.json",
                "HexPiece_Fleet/assets/hexpiece/textures/entity/ship/vermilion_wyrm.png")
        dock, lang, ids = dockyard_assets.assets(pack.cabin, definitions, geos, (pack.read(wyrm[0]), pack.read(wyrm[1])))
        for name, data in dock.items():
            if name in out:
                raise RuntimeError(f"A furniture asset would overwrite a fleet one: {name}")
            out[name] = data
        # HexB1tDev's Orchard furnishings after the cabin collection's (tools/orchard.py)
        import orchard
        more, rows, names_, new = orchard.assets()
        clash = (set(more) & set(out)) | (set(new) & set(ids))
        if clash:
            raise RuntimeError(f"Orchard pieces would overwrite others: {sorted(clash)[:5]}")
        out.update(more)
        # and HexB1tDev's doors, one piece for each wood (tools/doors.py)
        import doors
        hung, door_rows, door_names, door_ids = doors.assets()
        clash = (set(hung) & set(out)) | (set(door_ids) & (set(ids) | set(new)))
        if clash:
            raise RuntimeError(f"Doors would overwrite other pieces: {sorted(clash)[:5]}")
        out.update(hung)
        catalogue = "data/hexpiece/dockyard/items.json"
        out[catalogue] = json.dumps(json.loads(out[catalogue]) + rows + door_rows, indent=1).encode()
        lang.update({**names_, **door_names})
        ids.extend(new + door_ids)
        DOCKYARD_LANG.clear()
        DOCKYARD_LANG.update(lang)
        FURNITURE_IDS[:] = ids
        # 5.2.6: the owner's figureheads, each carving's fitting for every hull as the owner made it (tools/figureheads.py)
        import figureheads
        for path, want in ((FIGUREHEADS_ZIP, EXPECTED_FIGUREHEADS_SHA256), (COLOSSAL_ZIP, EXPECTED_COLOSSAL_SHA256)):
            actual = hashlib.sha256(path.read_bytes()).hexdigest()
            if actual != want:
                raise RuntimeError(f"{path.name} differs from the inspected version: {actual}")
        with zipfile.ZipFile(FIGUREHEADS_ZIP) as regular, zipfile.ZipFile(COLOSSAL_ZIP) as colossal:
            # (a design wears her base hull's fittings, moved to her stem: her definition's "carvings", client/fleet/Carving)
            fitted_for = [s for s in definitions if "carvings" not in definitions[s]]
            carved, lang, ids = figureheads.assets(regular, colossal, fitted_for, geos,
                                                   {s: out[f"assets/hexpiece/textures/entity/ship/{s}.png"] for s in fitted_for})
        for name, data in carved.items():
            if name in out:
                raise RuntimeError(f"A figurehead asset would overwrite a fleet one: {name}")
            out[name] = data
        FIGUREHEAD_LANG.clear()
        FIGUREHEAD_LANG.update(lang)
        FIGUREHEAD_IDS[:] = ids
        # 5.2.4 (the owner: "distribute the entire layout of the ship into squares ... No more determined spots where everything
        # goes"): every floor of every ship as the game places furniture on it, read off her model and solids (tools/deck_grid.py)
        for ship in definitions:
            seen, told = geos[ship], out[f"data/hexpiece/ships/{ship}.json"]
            design = definitions[ship].get("design")
            if design:
                seen = orchard_fleet.floor_reading(seen)
            read = deck_grid(ship, seen, told)
            read = orchard_fleet.doorways(ship, read) if design else read
            # with her door frames, the same in every shell she wears (tools/doors.py)
            frames = doors.frames(read, definitions[ship], orchard_fleet.source(ship) if design else None)
            out[f"data/hexpiece/dockyard/grid/{ship}.json"] = doors.framed(read, frames)
            for name in [n for n in shell_grids if n.startswith(f"data/hexpiece/dockyard/grid/{ship}__")]:
                shell_grids[name] = doors.framed(shell_grids[name], frames)
        out.update(shell_grids)
    finally:
        pack.close()
    out["data/hexpiece/ships/index.json"] = json.dumps({"ships": index}, indent=2).encode()
    return out


def deck_grid(ship, geo, definition, name=None):
    """5.2.4: her grid (tools/deck_grid.py) as data/hexpiece/dockyard/grid/<ship>.json, cached under build/ by what it is read from
    (her model, her definition, the tool itself): a few seconds a ship. 5.5.4: {@code name} her hull shell's grid's ("<ship>__<shell>").
    Her floors are read as if she had no guns: a gun stands wherever it was set, and only the guns she carries take her floor
    (fleet/GunPlaces.inWay)."""
    import deck_grid as tool
    name = name or ship
    told = json.loads(definition)
    told["outfit_slots"] = []
    told.pop("sails", None)  # (what her sails are called has no bearing on her floors)
    definition = json.dumps(told, sort_keys=True).encode()
    key = hashlib.sha256(geo + b"\0" + definition + b"\0" + (ROOT / "tools" / "deck_grid.py").read_bytes()).hexdigest()[:24]
    cache = BUILD / "deck-grid-cache" / f"{name}-{key}.json"
    if not cache.exists():
        data, _, _ = tool.grid(ship, geo, json.loads(definition))
        cache.parent.mkdir(parents=True, exist_ok=True)
        for old in cache.parent.glob(f"{name}-*.json"):
            old.unlink()
        cache.write_bytes(data)
    return cache.read_bytes()


def look_tiles(geo):
    """5.1.4: where her look is written in her atlas (the pack's README's layout), found from her own model's faces: her sails' heraldic
    tile (0,256)-(256,512) when a sail samples it (the owner's drawn flag goes there in place of the emblem) and her stern's name plate
    (0,240)-(96,256) when a hull bone samples it (the starters' "CINDERFIN", "PATROL 07": her name is written there)."""
    emblem = plate = False
    plain_users = set()
    for bone in geo["minecraft:geometry"][0]["bones"]:
        for cube in bone.get("cubes", []):
            for face in (cube.get("uv") or {}).values():
                if not isinstance(face, dict):
                    continue
                u, v = face["uv"]
                du, dv = face["uv_size"]
                x0, x1 = sorted((u, u + du))
                y0, y1 = sorted((v, v + dv))
                if bone["name"].startswith("sail") and x0 >= 0 and x1 <= 256 and y0 >= 256 and y1 <= 512 and x1 - x0 >= 32:
                    emblem = True
                if not bone["name"].startswith(("sail", "flag")) and x0 >= 0 and x1 <= 96 and y0 >= 240 and y1 <= 256 and x1 - x0 >= 48:
                    plate = True
                if x0 >= 256 and x1 <= 512 and y0 >= 256 and y1 <= 512 and x1 - x0 > 2:
                    plain_users.add(bone["name"])
    out = {}
    if emblem:
        out["emblem_tile"] = [0, 256, 256, 512]
        # 5.1.8 (the owner, testing the Wyrm: "There's still a few banners that are not like our color ... Like the sales"): her drawn
        # flag fills every square sail of hers, the plain cloth's too (the brigs' topsails, the flagships' fore and mizzen sails: each
        # maps the whole plain tile (256,256)-(512,512)); a jib's triangle keeps its cloth (the starters')
        tiles = [[0, 256, 256, 512]]
        if plain_users and all(n.startswith("sail") and "jib" not in n for n in plain_users):
            tiles.append([256, 256, 512, 512])
        out["flag_tiles"] = tiles
    if plate:
        out["name_plate"] = [0, 240, 96, 256]
    return out


SAIL_WORDS = {1: [("Mainsail", "Topsail")], 2: [("Foresail", "Fore topsail"), ("Mainsail", "Main topsail")],
              3: [("Foresail", "Fore topsail"), ("Mainsail", "Main topsail"), ("Mizzen sail", "Mizzen topsail")]}


def sail_list(rigs):
    """Every sail of a ship a captain can colour by itself (fleet/SailPaint), from her rigs' models ({@code rigs}: each rig's id to its
    geo): its bone, its name (by its mast, counted from the bow, and its place on it, from the deck up), the tile of her atlas its cloth
    is drawn from, the rigs that carry it, its mast and its outline seen from ahead (x0, y0, x1, y1: blocks across her and above the
    water). The starters' jib is left out: it is never drawn (fleet/ShipPose.GONE)."""
    found = {}
    for rig, geo in rigs.items():
        for bone in geo["minecraft:geometry"][0]["bones"]:
            name = bone["name"]
            if not name.startswith("sail_") or name == "sail_jib" or not bone.get("cubes"):
                continue
            tiles, box = {}, [1e9, 1e9, -1e9, -1e9]
            for cube in bone["cubes"]:
                for face in cube["uv"].values():
                    (u, v), (du, dv) = face["uv"], face["uv_size"]
                    x0, y0 = min(u, u + du), min(v, v + dv)
                    size = 256 if y0 >= 256 else 64
                    tile = (int(x0 // size) * size, int(y0 // size) * size, size)
                    # (the sails' own tiles first; a sail that uses neither is drawn from the swatch most of it shows)
                    tiles[tile] = tiles.get(tile, 0.0) + abs(du * dv) * (1e6 if size == 256 else 1.0)
            (x, y, size) = max(tiles, key=lambda t: (tiles[t], t))
            for cube in bone["cubes"]:
                if any(x <= min(f["uv"][0], f["uv"][0] + f["uv_size"][0]) < x + size and y <= min(f["uv"][1], f["uv"][1] + f["uv_size"][1]) < y + size
                       for f in cube["uv"].values()):
                    (ox, oy, oz), (sx, sy, sz) = cube["origin"], cube["size"]
                    # (a sail set fore and aft shows its length)
                    a, b = (ox, ox + sx) if sx >= sz else (oz, oz + sz)
                    box = [min(box[0], a), min(box[1], oy), max(box[2], b), max(box[3], oy + sy)]
            sail = found.setdefault(name, {"bone": name, "tile": [x, y, x + size, y + size], "rigs": [], "at": bone["pivot"][2],
                                           "mast": bone["parent"], "box": [round(k / 16.0, 3) for k in box]})
            sail["rigs"].append(rig)
            if sail["tile"] != [x, y, x + size, y + size]:
                raise RuntimeError(f"sail {name}: her rigs draw it from different tiles")
    masts = {}
    for sail in found.values():
        masts.setdefault(sail["mast"], []).append(sail)
    order = sorted(masts, key=lambda m: min(s["at"] for s in masts[m]))
    words = SAIL_WORDS[len(order)]
    out = []
    for i, mast in enumerate(order):
        on = sorted(masts[mast], key=lambda s: s["box"][1] + s["box"][3])
        if len(on) > len(words[i]):
            raise RuntimeError(f"{mast}: {len(on)} sails, names for {len(words[i])}")
        for k, sail in enumerate(on):
            out.append({"bone": sail["bone"], "name": words[i][k], "tile": sail["tile"], "rigs": sail["rigs"], "mast": i, "box": sail["box"]})
    return out


def sheet_faces(geo_bytes):
    """5.1.4 (the owner, testing the sloop: "the sails are completely fucked, as in like they're like flipped"): the two faces of a thin
    sheet (a fore-and-aft sail, a flag: thin across her, its broad faces east and west) as GeckoLib lays them. GeckoLib reads a face's
    UV literally and mirrors the model's x itself (its BakedModelFactory and GeoQuad, 1.20.1 Forge sources): an authored face whose UV
    width is negative comes out mirrored a second time.
    - A sail whose shape is its texture's cut-out (the starters' jib and topsail: a triangle on a square sheet) must map the same
      triangle onto both faces: as authored, both faces put its upright edge at the bow (the owner's screenshot), so its east and west
      UVs are swapped (both faces then put it on the mast, as the pack's own Cinderfin_Rig_Check.jpg shows).
    - A flag reads the right way from both sides with both faces unmirrored: the pack author's own fix of the sloop's flag (the cabin
      collection's overrides), done here for every flag of every hull.
    Returns the geo (bytes) with every such face set; nothing else is touched."""
    geo = json.loads(geo_bytes)
    changed = False
    for bone in geo["minecraft:geometry"][0]["bones"]:
        name = bone["name"]
        sail = name.startswith("sail")
        flag = name.startswith("flag")
        if not (sail or flag):
            continue
        for cube in bone.get("cubes", []):
            size = cube.get("size", [0, 0, 0])
            uv = cube.get("uv")
            if not isinstance(uv, dict) or "east" not in uv or "west" not in uv or size[0] > 2.0 or min(size[1], size[2]) < 8.0:
                continue  # not a thin fore-and-aft sheet (ropes, spars and square sails keep their faces)
            east, west = uv["east"], uv["west"]
            mirrored = [f for f in ("east", "west") if uv[f]["uv_size"][0] < 0]
            if len(mirrored) != 1:
                continue
            if sail:
                uv["east"], uv["west"] = west, east
            else:
                face = mirrored[0]
                other = uv["west" if face == "east" else "east"]
                uv[face] = {"uv": list(other["uv"]), "uv_size": list(other["uv_size"])}
            changed = True
    return json.dumps(geo).encode() if changed else geo_bytes


def banner_rows(geo_bytes):
    """5.1.7 (the owner: "Make sure that they are the same as the flag, and that the flag fills the entire thing. It's like the entire
    fucking sail is the flag ... for every single one of them"): every banner sail (a sail bone drawn from her heraldic tile,
    (0,256)-(256,512), where fleet/ShipLook puts her drawn flag) shows ALL of that tile: a sail built of strips each sampling only
    part of its row (the Cinderfin Sloop's gaff mainsail, both rigs: a triangle of the tile, cutting the flag's hoist off one side and
    its fly off the other) has each strip's broad faces sample the whole row, so the whole flag (or her own banner, its border then
    tracing the sail's edges) is laid over the sail's shape; the strips' thin top and bottom edges (the pack's crimson swatch, thin
    red lines across a drawn flag) take the tile's own colour near that row's hoist (the flag's fourth column: most flags' field, the
    pack's banner its plain cloth inside its border; the middle column drew a flag's emblem across its field). Sails whose rows the tile already spans (every
    other hull's) are left as they are. Raises if a banner sail's rows still miss part of the tile. Returns the geo (bytes)."""
    geo = json.loads(geo_bytes)
    changed = False
    for bone in geo["minecraft:geometry"][0]["bones"]:
        if not bone["name"].startswith("sail"):
            continue
        rows = {}
        for c in bone.get("cubes", []):
            uv = c.get("uv")
            if not isinstance(uv, dict):
                continue
            for fn in ("north", "south", "east", "west"):
                f = uv.get(fn)
                if not f:
                    continue
                u, v = f["uv"]
                du, dv = f["uv_size"]
                x0, x1 = sorted((u, u + du))
                y0, y1 = sorted((v, v + dv))
                if x0 >= 0 and x1 <= 256 and y0 >= 256 and y1 <= 512 and x1 - x0 >= 8:
                    rows.setdefault((fn, round(y0, 3), round(y1, 3)), []).append((c, f, x0, x1))
        if not rows:
            continue

        def covered(spans):
            reach = 0.0
            for x0, x1 in sorted(spans):
                if x0 > reach + 0.5:
                    return False
                reach = max(reach, x1)
            return reach >= 255.5

        if all(covered([(x0, x1) for _, _, x0, x1 in faces]) for faces in rows.values()):
            continue
        if any(len(faces) != 1 for faces in rows.values()):
            raise RuntimeError(f"banner sail {bone['name']}: its rows are made of several faces, some missing part of the tile")
        for (fn, y0, y1), [(c, f, x0, x1)] in rows.items():
            du, dv = f["uv_size"]
            f["uv"] = [0.0 if du >= 0 else 256.0, f["uv"][1]]
            f["uv_size"] = [256.0 if du >= 0 else -256.0, dv]
            middle = int((y0 + y1) / 2)
            for edge in ("up", "down"):
                if edge in c["uv"]:
                    c["uv"][edge] = {"uv": [28.25, middle + 0.25], "uv_size": [0.5, 0.5]}
        changed = True
    return json.dumps(geo).encode() if changed else geo_bytes


RAIL_BONES = ("railings", "hull_bulwarks")

# 5.0.5: the pack's material swatches (its customization README: 64-pixel cells, rows 0-2) and what a captain may paint of them
PAINT_MATERIALS = (("oak", "dark planking", "ebony", "decking", "gold", "rope", "steel", "iron"),
                   ("crimson", "cream", "navy", "armor plate", "glass", None, "linen", "bone"),
                   ("jade", "blue", "charcoal", "parchment", None, "mahogany", "lacquer roof", "ivory"))
PAINT_WHERE = {"hull_bulwarks": "bulwarks", "main_deck": "deck", "lower_decks": "below decks", "armor_plating": "armour",
               "hull_livery": "livery", "quarter_awning": "awning", "transom_gallery": "stern", "stern_gallery": "stern",
               "hardpoint_shoes": "gun mounts", "running_tackle": "rigging", "captain_quarters": "cabin", "command_bridge": "bridge",
               "foredeck_windlass": "windlass", "signals_and_rescue": "signals", "cockpit_joinery": "cockpit"}


def paint_groups(geo, renamed=None):
    """5.0.5: the parts of a ship one can paint (fleet/ShipLook), from her model: each material swatch her own bones use enough (glass
    and lights left alone), most used first, at most ten, named by the material and where on her it is mostly; then her sails' tiles
    (the README: rows 4-7 of the atlas, heraldic and plain canvas), if her sails use them. {@code renamed}: swatches of hers that hold
    another material than the fleet's, (column, row) to its name, None for one not painted (tools/orchard_fleet.py)."""
    renamed = renamed or {}
    uses, where, sails = {}, {}, False
    for bone in geo["minecraft:geometry"][0]["bones"]:
        name = bone["name"]
        if name.startswith(("option__", "outfit__")):
            continue  # (her fittings use the same swatches: they are painted with her)
        owner = name
        if any(k in name for k in ("gun", "barrel", "turret", "carriage", "cannon")) or name.startswith(("port_", "starboard_", "chaser")):
            owner = "guns"
        for cube in bone.get("cubes", []):
            for face in (cube.get("uv") or {}).values() if isinstance(cube.get("uv"), dict) else ():
                x, y = face["uv"]
                w, h = face["uv_size"]
                x0, y0 = min(x, x + w), min(y, y + h)
                col, row = int(x0 // 64), int(y0 // 64)
                if y0 >= 256:
                    sails = True
                elif row < 3 and col < 8 and renamed.get((col, row), PAINT_MATERIALS[row][col]):
                    key = (col, row)
                    uses[key] = uses.get(key, 0) + 1
                    where.setdefault(key, {})
                    where[key][owner] = where[key].get(owner, 0) + 1
    groups = []
    for (col, row), n in sorted(uses.items(), key=lambda e: (-e[1], e[0][1], e[0][0])):
        if n < 24 or len(groups) >= 10:
            continue
        top = max(where[(col, row)].items(), key=lambda e: (e[1], e[0]))[0]
        top = PAINT_WHERE.get(top, top.replace("_", " ").rstrip("0123456789 "))
        material = renamed.get((col, row), PAINT_MATERIALS[row][col])
        groups.append({"id": material.replace(" ", "_"), "name": material.capitalize(), "where": top,
                       "rects": [[col * 64, row * 64, col * 64 + 64, row * 64 + 64]]})
    if sails:
        groups.append({"id": "sails", "name": "Sails", "where": "canvas", "rects": [[0, 256, 512, 512]]})
    return groups


def rail_solids(geo, solids):
    """5.0.4: collision for a hull's rails from her model: every cube of her rail bones (RAIL_BONES and the bones under them) that
    reaches above her deck, as a definitions solid "railings/<bone> cube_<n>" (its centre where the cube is drawn, half its size, its
    rotation as the pack's solids give theirs: (-x, -y, z) of the cube's, the conversion checked against the Vermilion Wyrm's 94 rails,
    whose definitions carry them: every centre within a ten-thousandth of a block)."""
    geometry = geo["minecraft:geometry"][0]
    bones = geometry["bones"]
    deck = max((sd["center"][1] + sd["half"][1] for sd in solids if sd["id"].startswith("main_deck/")), default=0.0)
    under = set(RAIL_BONES)
    changed = True
    while changed:
        changed = False
        for b in bones:
            if b.get("parent") in under and b["name"] not in under and not b["name"].startswith(("outfit__", "option__")):
                under.add(b["name"])
                changed = True
    out = []
    for b in bones:
        if b["name"] not in under:
            continue
        for i, c in enumerate(b.get("cubes", [])):
            size = c["size"]
            ctr = [c["origin"][k] + size[k] / 2.0 for k in range(3)]
            rot = c.get("rotation", [0.0, 0.0, 0.0])
            pivot = c.get("pivot", ctr)
            if any(abs(v) > 1e-9 for v in rot) and any(abs(pivot[k] - ctr[k]) > 1e-6 for k in range(3)):
                import math
                ax, ay, az = (math.radians(v) for v in rot)
                d = [ctr[k] - pivot[k] for k in range(3)]
                # Rz Ry Rx about the cube's pivot (Bedrock's order)
                y1 = d[1] * math.cos(ax) - d[2] * math.sin(ax)
                z1 = d[1] * math.sin(ax) + d[2] * math.cos(ax)
                x1 = d[0]
                x2 = x1 * math.cos(ay) + z1 * math.sin(ay)
                z2 = -x1 * math.sin(ay) + z1 * math.cos(ay)
                x3 = x2 * math.cos(az) - y1 * math.sin(az)
                y3 = x2 * math.sin(az) + y1 * math.cos(az)
                ctr = [pivot[0] + x3, pivot[1] + y3, pivot[2] + z2]
            centre = [-ctr[0] / 16.0, ctr[1] / 16.0, ctr[2] / 16.0]
            half = [size[0] / 32.0, size[1] / 32.0, size[2] / 32.0]
            if min(half) <= 0.0 or centre[1] + max(half) < deck + 0.05:
                continue  # below her deck: her hull's own solids hold there
            out.append({"id": f"railings/{b['name']} cube_{i}", "center": [round(v, 5) for v in centre],
                        "half": [round(v, 5) for v in half], "rotation_xyz": [-rot[0], -rot[1], rot[2]]})
    return out


def fleet_names(assets):
    """Her deed's and her entity's names for the language file, from the fleet's index."""
    index = json.loads(assets["data/hexpiece/ships/index.json"])
    names = {}
    for ship in index["ships"]:
        names[f"item.hexhaki.fleet_{ship['id']}"] = ship["name"]
        names[f"entity.hexhaki.{ship['id']}"] = ship["name"]
    return names


def lean_png(data):
    """2.7.4 (the owner: "reduce size"): a PNG with an alpha channel that is opaque everywhere saved without it (the game draws it the
    same: every pixel identical), if that is smaller; otherwise as it was."""
    from io import BytesIO
    try:
        from PIL import Image
    except ImportError:
        return data
    image = Image.open(BytesIO(data))
    image.load()
    if image.mode != "RGBA" or image.getextrema()[3] != (255, 255):
        return data
    out = BytesIO()
    image.convert("RGB").save(out, "PNG", optimize=True)
    lean = out.getvalue()
    return lean if len(lean) < len(data) else data


def tempered(key, original):
    """2.5.6 (the owner: "improve the temper on all swords but yoru, the blade is too bland not good looking at all, simply improve the
    texture thats it, same for Gryphon"): the blade's atlas with its temper repainted (textures/tempered/, made from the owner's atlas
    by tools/katana_temper.py; the owner's own atlas is never changed). The manifest holds the SHA-256 of the atlas each was made from:
    a changed atlas fails the build until the script is run again, so a stale temper never ships."""
    manifest = json.loads((TEMPERED / "manifest.json").read_text(encoding="utf-8"))
    path = TEMPERED / f"{key}.png"
    if key not in manifest or not path.exists():
        raise RuntimeError(f"No tempered atlas for {key}: run python3 tools/katana_temper.py")
    if manifest[key] != hashlib.sha256(original).hexdigest():
        raise RuntimeError(f"{key}'s atlas changed since its temper was made: run python3 tools/katana_temper.py")
    data = path.read_bytes()
    if data[:8] != b"\x89PNG\r\n\x1a\n":
        raise RuntimeError(f"textures/tempered/{key}.png is not a PNG")
    return data


def legend_assets():
    """2.2.7: {jar entry: bytes} for the owner's legendary blades: Gryphon (and its scabbard) and Yoru packed as the katanas are, in their
    frame (tools/katana_mesh.py LEGENDS), their atlases, item models and icons. Cached under build/ by the zip's SHA-256."""
    actual = hashlib.sha256(LEGENDS_ZIP.read_bytes()).hexdigest()
    if actual != EXPECTED_LEGENDS_SHA256:
        raise RuntimeError(f"The legendary blades' zip differs from the one inspected: {actual}")
    sys.path.insert(0, str(ROOT / "tools"))
    import katana_mesh
    spec = hashlib.sha256(repr(sorted(katana_mesh.LEGENDS.items())).encode()).hexdigest()[:8]
    cache = BUILD / "legend-cache" / (actual[:16] + "-" + spec + "-hkm2")
    if not (cache / "done").exists():
        if cache.exists():
            shutil.rmtree(cache)
        cache.mkdir(parents=True)
        for name, data in katana_mesh.pack_legends(LEGENDS_ZIP).items():
            (cache / f"{name}.hkm").write_bytes(data)
        for name, data in katana_mesh.legend_textures(LEGENDS_ZIP).items():
            (cache / f"{name}.png").write_bytes(data)
        (cache / "done").write_text(actual, encoding="utf-8")
    entries = {}
    meshes = {"gryphon": ("gryphon", "gryphon_sheath"), "yoru": ("yoru",)}
    for key in LEGEND_KEYS:
        for base in meshes[key]:
            for lod in ("", "_mid", "_far"):
                entries[f"{KATANA_MESHES}{base}{lod}.hkm"] = (cache / f"{base}{lod}.hkm").read_bytes()
        atlas = (cache / f"{key}.png").read_bytes()
        entries[f"{KATANA_TEXTURES}{key}.png"] = lean_png(atlas if key == "yoru" else tempered(key, atlas))
        icon = f"hexhaki:item/katana/{key}_icon"
        if not (ROOT / ICONS / f"{key}_icon.png").exists():
            raise RuntimeError(f"No inventory icon for {key} (tools/katana_render.py legend-icons)")
        model = {
            "loader": "forge:separate_transforms",
            "gui_light": "front",
            "textures": {"particle": icon},
            "base": {"parent": "minecraft:builtin/entity"},
            "perspectives": {"gui": {"parent": "minecraft:item/generated", "textures": {"layer0": icon}}},
        }
        entries[f"{KATANA_MODELS}{key}.json"] = (json.dumps(model, indent=2) + "\n").encode("utf-8")
    return entries


def assemble():
    entries = {}
    with zipfile.ZipFile(BASE) as base:
        for name in base.namelist():
            entries[name] = base.read(name)
    for path in sorted(CLASSES.rglob("*.class")):
        name = path.relative_to(CLASSES).as_posix()
        if not name.startswith("com/hexhaki/piece/"):
            raise RuntimeError(f"Expansion class outside com/hexhaki/piece: {name}")
        entries[name] = path.read_bytes()
    resources = ROOT / "src/main/resources"
    for path in sorted(p for p in resources.rglob("*") if p.is_file()):
        name = path.relative_to(resources).as_posix()
        if name in (LANG, SOUNDS):
            entries[name] = merged_json(name, entries[name])
        elif name in entries and not name.startswith(ANIMATIONS):
            raise RuntimeError(f"Resource would overwrite an original entry: {name}")
        else:
            if name.startswith(ANIMATIONS):
                json.loads(path.read_text(encoding="utf-8"))  # every animation must parse
            entries[name] = path.read_bytes()
    for name, data in katana_assets().items():
        if name in entries:
            raise RuntimeError(f"A katana asset would overwrite an entry: {name}")
        entries[name] = data
    # Replace the legacy inventory sprites in the jar only. The originals stay intact on disk.
    import crownforge
    for key in katana_keys() + SUPREME_KEYS:
        entries[f"{KATANA_ICONS}{key}_icon.png"] = (crownforge.ART / "icons" / f"{key}_icon.png").read_bytes()
    for name, data in gun_assets().items():
        if name in entries:
            raise RuntimeError(f"A gun asset would overwrite an entry: {name}")
        entries[name] = data
    for name, data in grand_fleet_assets().items():
        if name in entries:
            raise RuntimeError(f"A Grand Fleet asset would overwrite an entry: {name}")
        entries[name] = data
    for name, data in dragon_assets().items():
        if name in entries:
            raise RuntimeError(f"A dragon asset would overwrite an entry: {name}")
        entries[name] = data
    for name, data in beast_assets().items():
        if name in entries:
            raise RuntimeError(f"A sea beast asset would overwrite an entry: {name}")
        entries[name] = data
    for name, data in wild_assets().items():
        if name in entries:
            raise RuntimeError(f"A wildlife asset would overwrite an entry: {name}")
        entries[name] = data
    for name, data in ushi_assets().items():
        if name in entries:
            raise RuntimeError(f"A Kaku hybrid asset would overwrite an entry: {name}")
        entries[name] = data
    for name, data in phoenix_assets().items():
        if name in entries:
            raise RuntimeError(f"A phoenix asset would overwrite an entry: {name}")
        entries[name] = data
    for name, data in lucci_assets().items():
        if name in entries:
            raise RuntimeError(f"A Neko Neko no Mi asset would overwrite an entry: {name}")
        entries[name] = data
    for name, data in allo_assets().items():
        if name in entries:
            raise RuntimeError(f"A Ryu Ryu no Mi asset would overwrite an entry: {name}")
        entries[name] = data
    for name, data in suna_assets().items():
        if name in entries:
            raise RuntimeError(f"A Suna Suna no Mi asset would overwrite an entry: {name}")
        entries[name] = data
    for name, data in jiki_assets().items():
        if name in entries:
            raise RuntimeError(f"A Jiki Jiki no Mi asset would overwrite an entry: {name}")
        entries[name] = data
    for name, data in pika_assets().items():
        if name in entries:
            raise RuntimeError(f"A Pika Pika no Mi asset would overwrite an entry: {name}")
        entries[name] = data
    for name, data in boss_assets().items():
        if name in entries:
            raise RuntimeError(f"A legendary boss's asset would overwrite an entry: {name}")
        entries[name] = data
    for name, data in sea_living_assets().items():
        if name in entries:
            raise RuntimeError(f"A Sea Living asset would overwrite an entry: {name}")
        entries[name] = data
    fleet = fleet_assets()
    for name, data in fleet.items():
        if name in entries:
            raise RuntimeError(f"A fleet asset would overwrite an entry: {name}")
        entries[name] = data
    for ship, other in SHARED_ATLASES.items():
        for livery in ("", "_alternate"):
            one, same = (f"assets/hexpiece/textures/entity/ship/{s}{livery}.png" for s in (ship, other))
            if livery and one not in entries and same not in entries:
                continue  # (a design has the one livery)
            if entries.pop(one) != entries[same]:
                raise RuntimeError(f"The {ship}'s atlas is no longer the {other}'s: take her out of SHARED_ATLASES and ShipTypes.atlas")
    lang = json.loads(entries[LANG].decode("utf-8"))
    for key, value in list(fleet_names(fleet).items()) + list(DOCKYARD_LANG.items()) + list(FIGUREHEAD_LANG.items()):
        if key in lang:
            raise RuntimeError(f"The fleet's name {key} is already in the language file (the index names her now)")
        lang[key] = value
    for key, value in sea_living_tool().names(str(SEA_LIVING_PACK)).items():
        if key in lang and lang[key] != value:
            raise RuntimeError(f"Sea Living's name {key} differs from the language file's ({lang[key]} / {value})")
        lang[key] = value
    entries[LANG] = json.dumps(lang, indent=2, ensure_ascii=False).encode("utf-8")
    for name, data in owner_logos().items():
        if name in NEW_LOGOS.values():
            if name in entries:
                raise RuntimeError(f"The owner's new logo {name} would replace an entry")
            model = "assets/hexhaki/models/item/" + name.rsplit("/", 1)[1][:-4] + ".json"
            if model not in entries:
                raise RuntimeError(f"The owner's new logo {name} has no item model ({model})")
        elif name not in entries:
            raise RuntimeError(f"The owner's logo is for {name}, which the jar does not have")
        entries[name] = data
    place_sounds(entries)
    for name in unheard(entries[SOUNDS], list(entries)):
        del entries[name]
    for clip in UNPLAYED:
        del entries[f"{ANIMATIONS}{clip}.json"]
    check_ship_book(entries)
    pack_models(entries)
    slim(entries)
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    packed_tool().write(OUTPUT, entries)
    with zipfile.ZipFile(OUTPUT) as jar:
        if jar.namelist() != list(entries) or jar.testzip() is not None:
            raise RuntimeError("The jar does not hold what was put into it")


# Hulls whose atlases are another's, byte for byte (fleet/ShipTypes.atlas names the one each is drawn with): one copy in the jar.
SHARED_ATLASES = {"marine_patrol_brig": "g8_breakwater", "pirate_brig": "vermilion_wyrm", "kestrel": "pipit", "crownwake": "pipit", "grand_clover": "clover"}

# The original's clips that nothing plays any more (check_archive_scope proves that no class names them), left out of the jar: Gear 5's
# long transformation (server/NikaAwakening.turn takes hold in one burst) and the Last Stand (PiecePatch.noLastStand).
UNPLAYED = ("conqueror_last_stand", "gear5_awaken")


# The original's effect sounds recorded in stereo, and by how much their two sides' mean is raised to be as loud as they were (dB). The game
# places only a one-channel sound in the world: a stereo one is heard at full strength, from nowhere, however far away it was made.
STEREO = {"gear5_dawn_pistol": 1.2, "armament_crackle": 0.5, "observation_on": 0.8, "dominion_on": 0.0, "dominion_off": 2.7,
          "sovereign_strike": 0.0, "galaxy_rage_crack": 0.3, "wifi_haki_start": 0.0, "wifi_haki_pulse": 0.7, "wifi_haki_end": 0.0}
PLACED = "piece/placed/"


def place_sounds(entries):
    """Every sound of STEREO gets a one-channel copy under sounds/piece/placed, and its event plays that: it comes from where it is made and
    fades with the distance. Music (sounds/piece/theme) is the one thing left in stereo; anything else fails the build."""
    events = json.loads(entries[SOUNDS])
    told = set()
    for body in events.values():
        for i, sound in enumerate(body.get("sounds", [])):
            name = sound["name"] if isinstance(sound, dict) else sound
            bare = name.split(":", 1)[-1]
            if bare in STEREO:
                told.add(bare)
                body["sounds"][i] = {**sound, "name": f"hexhaki:{PLACED}{bare}"} if isinstance(sound, dict) else f"hexhaki:{PLACED}{bare}"
    if told != set(STEREO):
        raise RuntimeError(f"No event plays {sorted(set(STEREO) - told)} any more: take them out of STEREO")
    SLIM.mkdir(parents=True, exist_ok=True)
    for bare, gain in STEREO.items():
        data = entries[f"assets/hexhaki/sounds/{bare}.ogg"]
        cached = SLIM / f"{hashlib.sha256(data).hexdigest()}-{gain}-{SOUND_QUALITY}.mono.ogg"
        if not cached.exists():
            source, target = cached.with_suffix(".in"), cached.with_suffix(".out.ogg")
            source.write_bytes(data)
            half = 0.5 * 10 ** (gain / 20)
            subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", str(source), "-map", "0:a", "-map_metadata", "-1", "-fflags", "+bitexact",
                            "-flags:a", "+bitexact", "-af", f"pan=mono|c0={half:.4f}*c0+{half:.4f}*c1", "-c:a", "libvorbis", "-q:a",
                            str(SOUND_QUALITY), str(target)], check=True)
            source.unlink()
            target.replace(cached)
        entries[f"assets/hexhaki/sounds/{PLACED}{bare}.ogg"] = cached.read_bytes()
    entries[SOUNDS] = json.dumps(events, indent=2, ensure_ascii=False).encode("utf-8")
    with zipfile.ZipFile(INPUT) as original:
        quiet = set(unheard(entries[SOUNDS], original.namelist()))
    wide = sorted(n for n, data in entries.items() if n.endswith(".ogg") and n not in quiet and "/sounds/piece/theme/" not in n
                  and data[data.index(b"\x01vorbis") + 11] != 1)
    if wide:
        raise RuntimeError(f"Stereo sounds outside the music, which the game cannot place in the world: {wide}")


def unheard(sounds_json, names):
    """The sound files that no event of the merged sounds.json plays: the original mod's whose events HexPiece's own sounds took over or
    silenced, and the recordings that are only made into other sounds (tools/fruit_sounds.py). The game reaches a sound file only through an
    event, so these are left out of the jar. A name without a namespace counts as heard in every namespace."""
    heard = set()
    for body in json.loads(sounds_json).values():
        for sound in body.get("sounds", []):
            if isinstance(sound, dict):
                if sound.get("type") == "event":
                    continue
                sound = sound["name"]
            space, path = sound.split(":", 1) if ":" in sound else ("*", sound)
            heard.add((space, path))
    quiet = []
    for name in names:
        match = re.fullmatch(r"assets/([a-z0-9_.-]+)/sounds/(.+)\.ogg", name)
        if match and (match[1], match[2]) not in heard and ("*", match[2]) not in heard:
            quiet.append(name)
    return sorted(quiet)


SLIM = BUILD / "slim"
# Vorbis quality for a sound encoded again, and the share of its size it must save to be replaced: quality 4 is about 128 kbps in
# stereo, transparent for game sounds; a sound already near it is kept as it is, so it is never encoded twice for nothing.
SOUND_QUALITY = 4
SOUND_SAVING = 1 / 6


def packed_tool():
    try:
        import deflate  # noqa: F401 (tools/packed.py writes the jar with it)
    except ImportError:
        raise RuntimeError("build.py needs deflate to write the jar: python3 -m pip install deflate==0.9.0")
    if str(ROOT / "tools") not in sys.path:
        sys.path.insert(0, str(ROOT / "tools"))
    import packed
    return packed


def pack_models(entries):
    """The models laid out for the jar (tools/packed.py): the rigged ones by columns, the blades' and guns' meshes corner by corner from
    what their quads foretell, and each blade's atlas without the texels none of its meshes reaches. The files they come from stay as
    they are. Cached by content under build/slim, by the tool's own text too, so a change to it packs everything anew."""
    from concurrent.futures import ProcessPoolExecutor
    tool = packed_tool()
    spec = hashlib.sha256(Path(tool.__file__).read_bytes()).hexdigest()[:12]
    SLIM.mkdir(parents=True, exist_ok=True)
    blades = {}
    for name in entries:
        if name.startswith(KATANA_MESHES):
            blades.setdefault(re.sub(r"(_sheath)?(_mid|_far)?\.hkm$", "", name[len(KATANA_MESHES):]), []).append(name)
    work = {}
    for name, data in entries.items():
        if name.startswith(KATANA_TEXTURES) and name.endswith(".png"):
            meshes = [entries[m] for m in sorted(blades[name[len(KATANA_TEXTURES):-4]])]
            work[name] = (tool.atlas, data, meshes)
        elif name.endswith(".hkm"):
            work[name] = (tool.mesh, data)
        elif name.endswith((".sry", ".hom")) or name == "assets/hexpiece/jiki/foundry.bin":
            work[name] = (tool.model, data)
    kept = {}
    for name, (made, *given) in work.items():
        digest = hashlib.sha256(spec.encode() + made.__name__.encode())
        for part in [given[0], *(given[1] if len(given) > 1 else [])]:
            digest.update(hashlib.sha256(part).digest())
        kept[name] = SLIM / f"{digest.hexdigest()}.packed"
    missing = [n for n in work if not kept[n].exists()]
    if missing:
        with ProcessPoolExecutor(max_workers=os.cpu_count() or 4) as pool:
            for name, job in [(n, pool.submit(*work[n])) for n in missing]:
                kept[name].write_bytes(job.result())
    before = sum(len(entries[n]) for n in work)
    for name in work:
        entries[name] = kept[name].read_bytes()
    print(f"Packed {len(work)} models and blades' atlases ({len(missing)} anew): {before / 1e6:.2f} MB of files laid out for the jar")


def slim(entries):
    """6.8.3: the jar kept light. Every PNG HexPiece adds is recompressed losslessly (oxipng: the same pixels in a smaller file; the game
    decodes every texture to RGBA, so a narrower colour type or palette draws identically), and every Ogg Vorbis sound HexPiece adds is
    encoded again at SOUND_QUALITY, kept only where that saves SOUND_SAVING of it. The original mod's entries stay byte for byte.
    Results are cached by content under build/slim, so a rebuild redoes only what changed."""
    try:
        import oxipng
    except ImportError:
        raise RuntimeError("build.py needs pyoxipng to slim the jar's textures: python3 -m pip install pyoxipng==9.1.1")
    if shutil.which("ffmpeg") is None:
        raise RuntimeError("build.py needs ffmpeg (with libvorbis) to slim the jar's sounds")
    from concurrent.futures import ThreadPoolExecutor
    with zipfile.ZipFile(INPUT) as original:
        kept = set(original.namelist())
    SLIM.mkdir(parents=True, exist_ok=True)

    def one(digest):
        name, data = unique[digest]
        kind = name.rsplit(".", 1)[1]
        cached = SLIM / f"{digest}-{SOUND_QUALITY}.{kind}"
        if cached.exists():
            return digest, cached.read_bytes()
        if kind == "png":
            made = oxipng.optimize_from_memory(data, level=2, strip=oxipng.StripChunks.safe())
        else:
            source = SLIM / f"{digest}.in.ogg"
            target = SLIM / f"{digest}.out.ogg"
            source.write_bytes(data)
            subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", str(source), "-map", "0:a", "-map_metadata", "-1", "-fflags", "+bitexact",
                            "-flags:a", "+bitexact", "-c:a", "libvorbis", "-q:a", str(SOUND_QUALITY), str(target)], check=True)
            made = target.read_bytes()
            source.unlink()
            target.unlink()
            if len(made) > len(data) * (1 - SOUND_SAVING):
                made = data
        made = made if len(made) < len(data) else data
        cached.write_bytes(made)
        return digest, made

    names = [n for n in entries if n not in kept and n.endswith((".png", ".ogg"))]
    digests = {n: hashlib.sha256(entries[n]).hexdigest() for n in names}
    unique = {d: (n, entries[n]) for n, d in digests.items()}
    before = sum(len(entries[n]) for n in names)
    with ThreadPoolExecutor(max_workers=os.cpu_count() or 4) as pool:
        made = dict(pool.map(one, unique))
    for name in names:
        entries[name] = made[digests[name]]
    after = sum(len(entries[n]) for n in names)
    print(f"Slimmed {len(names)} textures and sounds: {before / 1e6:.2f} MB to {after / 1e6:.2f} MB")


def check_item_atlas():
    """5.1.1: every item model's own textures are ones the item atlas stitches (textures/item or textures/block, or Minecraft's):
    one under textures/piece draws as the missing texture in the inventory (the fleet's deeds and hammer did, 5.0.1 to 5.1.0)."""
    bad = []
    with zipfile.ZipFile(OUTPUT) as jar:
        for name in jar.namelist():
            if not (name.startswith("assets/hexhaki/models/item/") and name.endswith(".json")):
                continue
            model = json.loads(jar.read(name))
            for key, texture in (model.get("textures") or {}).items():
                if key == "particle" and texture.startswith("hexhaki:item/"):
                    continue
                path = texture.split(":", 1)[1] if ":" in texture else texture
                if not texture.startswith("minecraft:") and not path.startswith(("item/", "block/")) and not texture.startswith("#"):
                    bad.append(f"{name}: {key} = {texture}")
    if bad:
        raise RuntimeError("Item textures outside the item atlas (they draw as the missing texture):\n  " + "\n  ".join(bad))


def changed_entries():
    with zipfile.ZipFile(INPUT) as before, zipfile.ZipFile(OUTPUT) as after:
        old = set(before.namelist())
        return {n for n in old if n in after.namelist() and before.read(n) != after.read(n)}


def check_archive_scope():
    with zipfile.ZipFile(INPUT) as before, zipfile.ZipFile(OUTPUT) as after:
        old = set(before.namelist())
        new = set(after.namelist())
        missing = old - new
        quiet = set(unheard(after.read(SOUNDS), old)) | {f"{ANIMATIONS}{clip}.json" for clip in UNPLAYED}
        if unheard(after.read(SOUNDS), new):
            raise RuntimeError(f"Sounds nothing plays are packed: {unheard(after.read(SOUNDS), new)}")
        if missing - quiet:
            raise RuntimeError(f"Original entries were removed: {sorted(missing - quiet)}")
        if quiet - missing:
            raise RuntimeError(f"Original sounds and clips nothing plays are still packed: {sorted(quiet - missing)}")
        named = sorted(n for n in new if n.endswith(".class") and any(clip.encode() in after.read(n) for clip in UNPLAYED))
        if named:
            raise RuntimeError(f"Clips left out of the jar are still named by: {named}")
        changed = {n for n in old & new if before.read(n) != after.read(n)}
        guarded = set(GUARDED_LIST.read_text(encoding="utf-8").split())
        allowed = PATCHED | guarded | {LANG, SOUNDS} | set(OWNER_LOGOS.values()) | set(OWNER_LOGO_FILES.values())
        unexpected = sorted(n for n in changed if n not in allowed and not n.startswith(ANIMATIONS))
        if unexpected:
            raise RuntimeError(f"Unexpected changes to original entries: {unexpected}")
        if not PATCHED <= changed:
            raise RuntimeError(f"Patched entries left unchanged: {sorted(PATCHED - changed)}")
        added = new - old
        furniture = tuple(f"assets/hexhaki/models/item/{i}.json" for i in FURNITURE_IDS + FIGUREHEAD_IDS) + (
            "data/hexpiece/dockyard/", "assets/hexhaki/textures/item/furniture/",
            # 5.2.6: the figureheads' catalogue and icons (their models are under assets/hexpiece/, their recipes data/hexhaki/)
            "data/hexpiece/figureheads.json", "assets/hexhaki/textures/item/figurehead/")
        # 6.1.9: the wildlife's spawn eggs' models (tools/wild_data.py writes them)
        eggs = tuple(f"assets/hexhaki/models/item/{p.name}" for p in (ROOT / "src" / "main" / "resources" / "assets" / "hexhaki" / "models"
                                                                      / "item").glob("*_spawn_egg.json"))
        stray = sorted(n for n in added if not n.startswith(NEW_PREFIXES + furniture + SEA_LIVING_PREFIXES + eggs))
        if stray:
            raise RuntimeError(f"Unexpected new entries (stubs must never be packaged): {stray}")
        return len(added), len([n for n in changed if n.startswith(ANIMATIONS)])


# The Leopard removed in 3.9.2 is gone for good: none of its classes, assets, clips or tools may come back, by file or by text. 6.2.8's
# Neko Neko no Mi (Rob Lucci's, from HexB1tDev's new pack: lucci/, client/lucci/, Lucci* classes, assets/hexhaki/lucci/) is a new fruit
# of its own, so only the old one's remains are named here: its packages (piece/neko, client/neko), its classes (LeopardArt,
# LeopardForm, LeopardPreview, NekoKit, NekoMoves, NekoServer, NekoFx, NekoClient), its model and atlas (assets/hexhaki/neko/,
# textures/piece/neko/), its player clips (neko_form, neko_unform, neko_m1_*) and its tools (leopard_bake, neko_anims, neko_icon).
LEOPARD = re.compile(rb"piece[./](client[./])?neko[./]|hexhaki[./]neko[./]|textures[./]piece[./]neko[./]"
                     rb"|(?<![A-Za-z])(Leopard(Art|Form|Preview)|Neko(Kit|Moves|Server|Fx|Client))(?![A-Za-z])"
                     rb"|neko_(form|unform|m1_\d)|leopard_bake|neko_anims|neko_icon")


def check_leopard():
    found = []
    with zipfile.ZipFile(OUTPUT) as jar:
        for name in jar.namelist():
            if LEOPARD.search(name.encode("utf-8")):
                found.append(f"{name} (its name)")
            if name.endswith((".png", ".ogg", ".hkm", ".sry")):
                continue  # binary
            hit = LEOPARD.search(jar.read(name))
            if hit:
                found.append(f"{name}: {hit.group(0).decode('utf-8', 'replace')}")
    if found:
        raise RuntimeError(f"The Leopard is still in the jar ({len(found)}): {found[:20]}")


# The red-haired Emperor is gone for good: his body, his skin, his clips, his will, his lines, what people said of him. No boss is a character
# of the source material; the warlords (npc/WarlordRules) are HexPiece's own.
RED_HAIR = re.compile(rb"(?i)shanks|red-hair")


def check_red_hair():
    found = []
    with zipfile.ZipFile(OUTPUT) as jar:
        for name in jar.namelist():
            if RED_HAIR.search(name.encode("utf-8")):
                found.append(f"{name} (its name)")
            if name.endswith((".png", ".ogg", ".hkm", ".sry")):
                continue  # binary
            hit = RED_HAIR.search(jar.read(name))
            if hit:
                found.append(f"{name}: {hit.group(0).decode('utf-8', 'replace')}")
    if found:
        raise RuntimeError(f"Shanks is still in the jar ({len(found)}): {found[:20]}")


# Galaxy Impact (its leap into the sky, its galaxy, its ten keys, its cutscene) is gone for good: Kingbreaker (fist/KingRules) took its place on
# the keys and in the quests. Its classes, clips and name may not come back; a player's log that still has its quests is read once, by their
# old ids (quest/QuestBook.now). The keys' own run (ironfist/GalaxyKeys) is the Bajrang Gun's.
GALAXY_IMPACT = re.compile(rb"Galaxy Impact|Galaxy(Fx|Stage|Art|Clock|Visuals|Particle)(?![A-Za-z])|style_brawler_impact|galaxy_impact_v2|piece[./]client[./]galaxy")


def check_galaxy_impact():
    found = []
    with zipfile.ZipFile(OUTPUT) as jar:
        for name in jar.namelist():
            if name.endswith((".png", ".ogg", ".hkm", ".sry")) or name.startswith("com/hexhaki/") and not name.startswith("com/hexhaki/piece/"):
                continue  # binary, or the original's own classes
            hit = GALAXY_IMPACT.search(name.encode("utf-8")) or GALAXY_IMPACT.search(jar.read(name))
            if hit:
                found.append(f"{name}: {hit.group(0).decode('utf-8', 'replace')}")
    if found:
        raise RuntimeError(f"Galaxy Impact is still in the jar ({len(found)}): {found[:20]}")


# The old Tori Tori no Mi (its Blender-baked phoenix, its half form of arms turned to wings, its moves, clips and art) is gone for good:
# the fruit is HexB1tDev's GeckoLib phoenix (input/marco_v3) and its own new moves. None of the old one's classes, tools, assets, clips
# or move names may come back.
OLD_PHOENIX = re.compile(rb"Phoenix(Form|Eye|Blast|Strike|MoveArt|Look|Clips|Fire|FlightClient|WingsClient|Breath|MoveFx|Preview)"
                         rb"(?![A-Za-z])|HeadAhead|hexhaki[./]phoenix[./]|textures[./]piece[./]phoenix[./]|marco_full|marco\.sry"
                         rb"|phoenix_(bake|full_bake|arms_texture|flight_frames|fuji|talon|inferno|bluebird|fly_|form|unform|glide)"
                         rb"|Fujiazami|Hawk Rush|Phoenix Inferno|Phoenix Brand|Phoenix Cannon|Phoenix: Flamethrower|Phoenix: Fire Tornado")


def check_old_phoenix():
    found = []
    with zipfile.ZipFile(OUTPUT) as jar:
        for name in jar.namelist():
            if OLD_PHOENIX.search(name.encode("utf-8")):
                found.append(f"{name} (its name)")
            if name.endswith((".png", ".ogg", ".hkm", ".sry")):
                continue  # binary
            hit = OLD_PHOENIX.search(jar.read(name))
            if hit:
                found.append(f"{name}: {hit.group(0).decode('utf-8', 'replace')}")
    # the code and the tools (PhoenixTests names the old files only to check they are gone)
    for path in list((ROOT / "src" / "main").rglob("*.java")) + list((ROOT / "tools").rglob("*.py")) + list((ROOT / "tools").rglob("*.java")):
        hit = OLD_PHOENIX.search(path.read_bytes())
        if hit:
            found.append(f"{path.relative_to(ROOT)}: {hit.group(0).decode('utf-8', 'replace')}")
    for old in ("phoenix", "marco_phoenix.zip", "marco_phoenix_v2"):
        if (ROOT / "input" / old).exists():
            found.append(f"input/{old}")
    if found:
        raise RuntimeError(f"The old phoenix is still here ({len(found)}): {found[:20]}")


# 4.9.5 (the owner: "This is going to replace the ships we got in the game entirely. I mean, all of it. No traces are to be left of the
# current ones"): the old block-built ships (piece/ship, client/ship, their blocks, items, entities, messages, sounds and commands, the
# sides' NPC ships) may never come back. The fleet (piece/fleet, client/fleet) is the only ship.
OLD_SHIPS = re.compile(rb"piece[./](client[./])?ship[./]|ship_helm|ship_cannon|hexhaki[.:]cannonball|item/cannonball|"
                       rb"(?<![A-Za-z])(Ship(Entity|HelmBlock|CannonBlock|Grid|Assembly|Plans|Physics|Rider|Server|Client|Crowd|Crew|Damage"
                       rb"|Dry|Duel|Edit|Wreck|Blocks|Hold|Mesh|Renderer)|NpcShips|C2SShip|S2CShip|CannonballRenderer|WreckRules"
                       rb"|CrewOrders|RiderLegs|CannonAim)(?![A-Za-z])|/hexpiece ship")


def check_old_ships():
    found = []
    with zipfile.ZipFile(OUTPUT) as jar:
        for name in jar.namelist():
            if OLD_SHIPS.search(name.encode("utf-8")):
                found.append(f"{name} (its name)")
            if name.endswith((".png", ".ogg", ".hkm", ".sry")):
                continue  # binary
            hit = OLD_SHIPS.search(jar.read(name))
            if hit:
                found.append(f"{name}: {hit.group(0).decode('utf-8', 'replace')}")
    if found:
        raise RuntimeError(f"The old ships are still in the jar ({len(found)}): {found[:20]}")


def check_notices():
    """HexPiece's authorship and disclaimer notice (tools/notice.py): every Java and Python source file of HexPiece starts with it
    (HexB1tDev's copyright; HexPiece is an unofficial, non-commercial fan work based on ONE PIECE, whose rights belong to Eiichiro
    Oda, Shueisha and Toei Animation; not an official Minecraft product). `python3 tools/notice.py` adds it to new files."""
    sys.path.insert(0, str(ROOT / "tools"))
    import notice
    missing = notice.missing()
    if missing:
        raise SystemExit("these source files lack HexPiece's notice (run python3 tools/notice.py): " + ", ".join(missing[:20]))


def check_imu():
    found = []
    with zipfile.ZipFile(OUTPUT) as jar:
        names = set(jar.namelist())
        for name in names:
            if IMU.search(name.encode("utf-8")):
                found.append(f"{name} (its name)")
            if name.endswith((".png", ".ogg", ".hkm", ".sry")):
                continue  # binary (2.1.4: the katana meshes are gzip, whose bytes can spell anything)
            hit = IMU.search(jar.read(name))
            if hit:
                found.append(f"{name}: {hit.group(0).decode('utf-8', 'replace')}")
        kept = [a for a in IMU_ASSETS if a not in names]
        if kept:
            raise RuntimeError(f"The Imu fruit's assets must be kept for later: missing {kept}")
        users = [n for n in names if n.endswith(".class") and b"black_soul" in jar.read(n)]
        if users:
            raise RuntimeError(f"The Black Soul (Imu) item must not be registered or used by code: {users}")
    if found:
        raise RuntimeError(f"The Imu fruit is still named in the jar ({len(found)}): {found[:20]}")


# 6.2.3: the yokai fruits (the Itsumade, the Bakotsu and the SandWorm) are gone for good: their fruits, forms, moves, models, textures,
# clips, sounds, items and names were all removed, and nothing in the jar may name them again. Their gate teleport lives on as the Will
# of Control's Gates of Control (server/WillGates), named for the will.
YOKAI = re.compile(rb"(?i)itsumade|itsu_|itsu\.|bakotsu|bako_|bako\.|sandworm|sand worm|worm_worm|yokai|\b(Itsu|Bako|Worm)[A-Z][A-Za-z]*")


def check_yokai():
    found = []
    with zipfile.ZipFile(OUTPUT) as jar:
        for name in jar.namelist():
            if YOKAI.search(name.encode("utf-8")):
                found.append(f"{name} (its name)")
            if name.endswith((".png", ".ogg", ".hkm", ".sry")):
                continue  # binary
            hit = YOKAI.search(jar.read(name))
            if hit:
                found.append(f"{name}: {hit.group(0).decode('utf-8', 'replace')}")
    if found:
        raise RuntimeError(f"The yokai fruits are still in the jar ({len(found)}): {found[:20]}")


# The owner, on the originals' broken frames: "dont you ever pass shit like this". Every packed animation is linted (tools/anim.py, which
# reproduces PlayerAnimator + bendy-lib as verified in HexGhoul): no head off the neck, torso off the hips, arm off the shoulder or forearm
# through the head. The only exceptions are listed with why.
ANIMATION_LINT_EXCEPTIONS = {
    "haki_pain_clutch": "both hands clutch the head: the hands touch it by design",
    "light_sword_3": "a sword cut passes the forearm by the face for half a tick",
}


def check_srg_shapes():
    """2.5.1 (the owner's crash on Ryou: RenderTarget.m_83961_ was named for blitToScreen, and is another method): every SRG member
    HexPiece's classes reference has the descriptor MCPConfig's joined.tsrg gives that id (verify/srg-shapes.txt, written by
    tools/srg_shapes.py; class types compared as classes, the rest exactly)."""
    sys.path.insert(0, str(ROOT / "tools"))
    import srg_shapes  # noqa: E402
    known = {}
    for line in (ROOT / "verify" / "srg-shapes.txt").read_text(encoding="utf-8").splitlines():
        if line and not line.startswith("#"):
            parts = line.split(" ")
            known.setdefault(parts[0], set()).add(srg_shapes.shape(parts[1]) if len(parts) > 1 else "")
    problems = []
    for name, desc in sorted(srg_shapes.references(str(CLASSES))):
        if name not in known:
            problems.append(f"{name} {desc}: not in verify/srg-shapes.txt (run python3 tools/srg_shapes.py)")
        elif name.startswith("m_") and srg_shapes.shape(desc) not in known[name]:
            problems.append(f"{name} {desc}: joined.tsrg gives this id another descriptor")
    if problems:
        raise RuntimeError("SRG references that do not exist in 1.20.1:\n  " + "\n  ".join(problems))


def check_forge_patches():
    """5.2.2 (the owner's crash on start, 5.1.8 to 5.2.1: "STILL CRASHING"; 5.1.8's mixin injected into vanilla's m_280568_, which Forge's
    Entity patch removes, and Mixin stopped the game as Entity loaded): HexPiece's names checked against Minecraft as Forge patches it
    (verify/forge-patches.txt, written by tools/forge_patches.py from Forge's 1.20.1 patches): no reference or mixin target names a member
    Forge removes or re-signs; every Minecraft class referenced (and every mixin's target) was scanned; every mixin target that is not an
    SRG id is a declaration Forge adds to its target class (Forge's own names are never obfuscated), its parameters as Forge has them."""
    sys.path.insert(0, str(ROOT / "tools"))
    import forge_patches  # noqa: E402
    import srg_shapes  # noqa: E402
    scanned = set()
    removed = {}
    added = {}
    for line in (ROOT / "verify" / "forge-patches.txt").read_text(encoding="utf-8").splitlines():
        parts = line.split(" ", 3)
        if parts[0] == "scanned":
            scanned.add(parts[1])
        elif parts[0] == "removed":
            removed[parts[2]] = (parts[1], parts[3])
        elif parts[0] == "added":
            added.setdefault((parts[1], parts[2]), set()).add(parts[3])
    problems = []
    for name, desc in sorted(srg_shapes.references(str(CLASSES))):
        if name in removed:
            cls, decl = removed[name]
            problems.append(f"{name} {desc}: Forge's patch of {cls} removes or re-signs it (vanilla: {decl})")
    for owner in sorted(forge_patches.referenced(str(CLASSES))):
        if owner not in scanned:
            problems.append(f"{owner}: Forge's patch not read (run python3 tools/forge_patches.py)")
    simple = re.compile(r"\[*(?:L[\w/$]+;|[ZBCSIJFDV])")

    def typed(desc):
        # "(Lnet/x/BlockState;I)V" -> ("void", "BlockState,int") as the patches spell them
        prim = {"Z": "boolean", "B": "byte", "C": "char", "S": "short", "I": "int", "J": "long", "F": "float", "D": "double", "V": "void"}

        def one(t):
            dims = t.count("[")
            t = t.lstrip("[")
            base = prim[t] if t in prim else t[1:-1].rsplit("/", 1)[-1].rsplit("$", 1)[-1]
            return base + "[]" * dims
        inside, ret = desc[1:].split(")", 1)
        return one(ret), ",".join(one(t) for t in simple.findall(inside))

    for base, _, names in os.walk(CLASSES / "com" / "hexhaki" / "piece" / "mixin"):
        for n in names:
            if not n.endswith(".class"):
                continue
            targets, members = forge_patches.mixin_targets(os.path.join(base, n))
            for name, desc in members:
                if re.fullmatch(r"[mf]_\d+_", name) or name.startswith(("hexpiece$", "lambda$")) or not targets:
                    continue
                ret, args = typed(desc)
                want = f"{ret} {name}({args})"
                if not any(want in added.get((forge_patches.outer(t), name), ()) for t in targets):
                    problems.append(f"{n[:-6]} targets {name}{desc}: not a declaration Forge's patches add to {targets[0]} ({want})")
    if problems:
        raise RuntimeError("Names that do not exist in Minecraft as Forge patches it:\n  " + "\n  ".join(problems))


def check_animations():
    sys.path.insert(0, str(ROOT / "tools"))
    import anim
    broken = []
    with zipfile.ZipFile(OUTPUT) as jar:
        for name in sorted(jar.namelist()):
            if name.startswith(ANIMATIONS) and name.endswith(".json"):
                key = name[len(ANIMATIONS):-5]
                problems = anim.lint(anim.Anim(json.loads(jar.read(name))))
                if problems and key not in ANIMATION_LINT_EXCEPTIONS:
                    broken.append(f"{key}: {problems[0][1]} at tick {problems[0][0]} (+{len(problems) - 1} more)")
    if broken:
        raise RuntimeError(f"Animations that come apart ({len(broken)}): {broken}")
    # 3.3.1 (the owner, on a fist drawn over the face that the check above passed: "how the FUCK is that a pass"): these clips' hands
    # are never drawn over the face from the front at any quarter tick (tools/anim.face_covered). 3.3.2: the front only, since the
    # owner wants the skip's right fist raised FORWARD ("the right arm is meant to be pointing forward NOT THE SIDE"), up in front of
    # the head from the side and three-quarters by design; from the front it stays beside the head
    with zipfile.ZipFile(OUTPUT) as jar:
        for key in FACE_CLEAR_CLIPS:
            a = anim.Anim(json.loads(jar.read(ANIMATIONS + key + ".json")))
            tick = 0.0
            while tick <= a.length() + 1e-9:
                covered = anim.face_covered(a.pose(tick), views=("front",))
                if covered:
                    raise RuntimeError(f"{key}: a hand drawn over the face at tick {tick} ({covered})")
                tick += 0.25


# 3.3.1: the clips whose hands must never cover the face (the owner's target look: Gear 5's laughing skip)
FACE_CLEAR_CLIPS = ("gear5_dawn_whip", "gear5_bounce", "gear5_jump", "gear5_land", "gear5_dawn_pop", "gear5_goof_spin",
                    # 3.5.0: Sky Road's hang and tricks (the raised hand beside the head, the arms flung out by the side)
                    "ito_sky_hang", "ito_sky_backflip", "ito_sky_leap", "ito_sky_skip", "ito_sky_swing",
                    # 3.5.2: Sky Road's swing on one string, the climb like stairs, the drop
                    "ito_sky_swinging", "ito_sky_climb", "ito_sky_drop",
                    "gear5_goof_dizzy")


# 2.3.2: sword animations allowed a named problem the clearance check finds (none: every one must pass)
# the wheel carries the arm round a whole circle at the side, as a swimmer's: it passes behind the shoulder on its way
SWORD_POSE_EXCEPTIONS = {"sword_aerial_wheel": ("right shoulder bent back",), "sword_aerial_wheel_saber": ("right shoulder bent back",)}


def _clear(name):
    import sword_anims
    return name, sword_anims.clearance(sword_anims.MOVES[name])


IMPACT_FIELDS = {"flash": "int", "flashStart": "long", "flashUntil": "long", "comboCount": "int", "comboMove": "java.lang.String",
                 "comboAt": "long", "title": "java.lang.String", "titleAt": "long", "shakeUntil": "long", "shake": "float", "kick": "float", "kickBefore": "float",
                 "fovPunch": "float", "fovBefore": "float", "SHUDDER": "java.util.Map<java.lang.Integer, java.lang.Long>"}


def check_impact_fields():
    """2.5.5 (the owner's "Fishman Karate white screen": the original's hit flash left over from another world, drawn white over the
    HUD): client/fx/ImpactReset clears the original's ImpactClient by its fields' names (reflection); every one must be there, static,
    of the type it is set to, and its flash drawn through the guard (drawFlash public, hud calling ImpactReset.flash)."""
    out = subprocess.run(["javap", "-p", "-c", "-cp", str(OUTPUT), "com.hexhaki.fx.client.ImpactClient"], capture_output=True, text=True,
                         check=True).stdout
    for name, kind in IMPACT_FIELDS.items():
        if not re.search(r"^\s*private static (final )?" + re.escape(kind) + r" " + name + ";", out, re.M):
            raise RuntimeError(f"ImpactClient.{name} ({kind}) is not where ImpactReset clears it")
    if "public static void drawFlash(" not in out or "ImpactReset.flash:" not in out:
        raise RuntimeError("ImpactClient's flash is not drawn through ImpactReset.flash")
    # 2.5.7 (the owner's crash, "the crash happens in new worlds too": 2.5.6 reset the title to null, and the original's drawTitle
    # calls title.isEmpty() every frame): ImpactReset must put every field back to the original's own starting value, read from its
    # static initializer (a field it never sets starts at 0, false or null; none may be reset to null)
    start = {}
    clinit = out[out.index("static {};"):]
    pending = None
    for line in clinit.splitlines():
        m = re.search(r"//\s*(String|long|int|float)\s*(.*)$", line)
        if m and ("ldc" in line or "const" in line):
            pending = (m.group(1), m.group(2).strip())
            continue
        c = re.search(r"\b(iconst|lconst|fconst)_(\w+)", line)
        if c:
            pending = ("const", c.group(2))
            continue
        f = re.search(r"putstatic\s+#\d+\s+// Field (\w+):", line)
        if f and pending:
            start[f.group(1)] = pending
            pending = None
    java = (ROOT / "src/main/java/com/hexhaki/piece/client/fx/ImpactReset.java").read_text(encoding="utf-8")
    sets = dict(re.findall(r'set\("(\w+)", ([^)]*)\);', java))
    expected = {}
    for name, kind in IMPACT_FIELDS.items():
        if name == "SHUDDER":
            continue
        if name in start:
            what, value = start[name]
            if what == "String":
                expected[name] = '"' + value + '"'
            elif what == "long" and value.rstrip("l") == "-9223372036854775808":
                expected[name] = "Long.MIN_VALUE"
            else:
                raise RuntimeError(f"ImpactClient.{name} starts as {what} {value}: teach check_impact_fields that value")
        else:
            expected[name] = {"int": "0", "long": "0L", "float": "0.0F"}.get(kind, "null")
        if expected[name] == "null":
            raise RuntimeError(f"ImpactClient.{name} starts null: ImpactReset cannot reset it safely")
        if sets.get(name) != expected[name]:
            raise RuntimeError(f"ImpactReset sets {name} to {sets.get(name)}, the original starts it as {expected[name]}")
    print(f"Impact reset: {len(IMPACT_FIELDS)} fields of the original's ImpactClient, each reset to its own starting value, its flash "
          f"guarded")


def check_blade_tips():
    """2.4.5: Katana.tip() (each blade's length, model px from the guard to the point, which its reach is reckoned from) is each of
    the owner's meshes' own (tools/sword_view.mesh), so a mesh changed is a reach changed."""
    sys.path.insert(0, str(ROOT / "tools"))
    import sword_view
    import supreme_blades
    supreme_blades.register()  # 6.8.5: the Supreme Blades' meshes, from their own pack
    src = (ROOT / "src/main/java/com/hexhaki/piece/sword/Katana.java").read_text(encoding="utf-8")
    keys = dict(re.findall(r'^\s+([A-Z_]+)\("([a-z_]+)", "[^"]+", "[^"]*", Grade\.', src, re.M))
    tips = dict(re.findall(r'case ([A-Z_]+) -> ([\d.]+)F;', src))
    wrong = []
    for enum, key in keys.items():
        if key in SORU_KEYS:
            continue  # 5.3.2: Napoleon's blade is his own mesh (soru/SoruArt), his tip NapoleonRules.TIP (SoruTests), not the zip's
        measured = float(sword_view.mesh(key)[0][:, 1].max())
        if enum not in tips or abs(float(tips[enum]) - measured) > 0.02:
            wrong.append(f"{enum}: {tips.get(enum)} (the mesh: {measured:.2f})")
    if wrong:
        raise RuntimeError(f"Katana.tip() is not the meshes' own: {wrong}")
    print(f"Blade lengths: {len(keys)} blades, Katana.tip() is each mesh's own")


def check_sword_poses():
    """2.3.2 (the owner: "the arm is twisted in a bunch of these, how does this pass", "the sword handle clipping through the
    shoulder?"): every sword animation, every half tick, through tools/sword_anims.py's clearance check: no arm turned, folded or
    bent past what a body does (sword_rig.arm_strain), no arm through the body, the sword (its blade, guard and handle) out of the
    arms, the body and the head, no fist in the face, and on the ground no point in the floor. A failure names the animation, the
    moment and what is wrong."""
    sys.path.insert(0, str(ROOT / "tools"))
    import multiprocessing
    import sword_anims
    sword_anims.SOLVE = False
    sword_anims.build()
    names = sorted(sword_anims.MOVES)
    with multiprocessing.get_context("fork").Pool(max(1, os.cpu_count() or 1)) as pool:
        results = pool.map(_clear, names, chunksize=1)
    broken = []
    for name, problems in results:
        allowed = SWORD_POSE_EXCEPTIONS.get(name, ())
        problems = [p for p in problems if not any(a in p[1] for a in allowed)]
        if problems:
            broken.append(f"{name}: {problems[0][1]} at tick {problems[0][0]} (+{len(problems) - 1} more)")
    if broken:
        raise RuntimeError(f"Sword animations with poses no body makes ({len(broken)}): {broken}")
    print(f"Sword poses: {len(names)} animations, every half tick natural and clear")


def main():
    check_version(VERSION)
    check_notices()
    check_stub_constants()
    actual = hashlib.sha256(INPUT.read_bytes()).hexdigest()
    if actual != EXPECTED_INPUT_SHA256:
        raise RuntimeError(f"Baseline JAR differs from the inspected version: {actual}")
    for directory in (TOOLS, STUBS, CLASSES, TEST_CLASSES):
        clean(directory)

    run("java", "-m", "jdk.compiler/com.sun.tools.javac.Main", *EXPORTS, "-nowarn", "-d", TOOLS,
        "patch/PiecePatch.java", "patch/PieceVerify.java", "patch/JvmVerify.java", "patch/Guarded.java", "patch/LoopVerify.java")
    run("java", *EXPORTS, "-cp", TOOLS, "PiecePatch", INPUT, BASE, VERSION)

    javac("--release", "17", "-d", STUBS, *sources("stubs"))
    main_sources = sources("src/main/java")
    if main_sources:
        run("javac", "-encoding", "UTF-8", "-proc:none", "-Xlint:all", "-Xlint:-options", "-Xlint:-classfile", "-Xlint:-serial",
            "-Xlint:-processing", "-Werror", "--release", "17", "-cp", f"{BASE}{os.pathsep}{STUBS}", "-d", CLASSES, *main_sources)
    run("java", *EXPORTS, "-cp", TOOLS, "Guarded", CLASSES, GUARDED_LIST)

    assemble()
    CHANGED_LIST.write_text("\n".join(sorted(n for n in changed_entries() if n.endswith(".class"))) + "\n", encoding="utf-8")
    run_together([
        ["java", *EXPORTS, "-cp", TOOLS, "PieceVerify", OUTPUT, INPUT, STUBS, CHANGED_LIST,
         ROOT / "verify" / "api-allowlist.txt", ROOT / "verify" / "hexghoul-allowlist.txt"],
        # 2.8.9: the patched classes linked by the JVM's own verifier (2.8.8's missing stack map frame crashed the game at load)
        ["java", "-cp", TOOLS, "JvmVerify", OUTPUT, STUBS, CHANGED_LIST, GUARDED_LIST],
        # nothing in the mod can stop a server from inside an event or a tick, and no loop's body changes what it goes through
        ["java", *EXPORTS, "-cp", TOOLS, "Guarded", "--check", OUTPUT],
        ["java", *EXPORTS, "-cp", TOOLS, "LoopVerify", OUTPUT],
    ])
    added, animations = check_archive_scope()
    check_item_atlas()
    check_srg_shapes()
    check_forge_patches()
    check_impact_fields()
    check_imu()
    check_leopard()
    check_red_hair()
    check_galaxy_impact()
    check_old_phoenix()
    check_yokai()
    check_old_ships()
    check_old_lord()
    check_animations()
    check_sword_poses()
    check_blade_tips()

    test_sources = sources("src/test/java")
    suites = []
    if test_sources:
        javac("--release", "17", "-cp", os.pathsep.join(map(str, (CLASSES, BASE, STUBS))), "-d", TEST_CLASSES, *test_sources)
        suites = sorted(p.relative_to(ROOT / "src/test/java").with_suffix("").as_posix().replace("/", ".")
                        for p in (ROOT / "src/test/java").rglob("*Tests.java"))
        # 5.0.4: the built jar last: its generated data (the fleet's definitions as the game reads them) for the tests
        path = os.pathsep.join(map(str, (TEST_CLASSES, CLASSES, BASE, STUBS, OUTPUT)))
        run_together([["java", "-ea", "-cp", path, suite] for suite in suites])

    print(f"Verified {OUTPUT.name}: {added} new entries, {animations} original animations reworked, every external reference proven, "
          f"the Imu fruit gone (assets kept), {len(suites)} test suites pass.")


if __name__ == "__main__":
    try:
        main()
    except subprocess.CalledProcessError as failure:
        sys.exit(failure.returncode)
