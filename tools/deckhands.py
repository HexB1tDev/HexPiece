# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Common patrol equipment, in native HexPiece model pixels."""
import json
from pathlib import Path

ART = Path(__file__).resolve().parents[1] / "art" / "deckhands"
KEYS = (
    "dock_katana",
    "reed_katana",
    "kiln_katana",
    "watch_katana",
    "ash_katana",
    "deck_cutlass",
    "patrol_saber",
    "hook_saber",
    "galley_hanger",
    "bosun_saber",
    "wharf_club",
    "cooper_mallet",
    "flanged_mace",
    "bilge_maul",
    "stud_mace",
)
RADII = {
    "dock_katana": 174,
    "reed_katana": 224,
    "kiln_katana": 143,
    "watch_katana": 187,
    "ash_katana": 259,
    "deck_cutlass": 52,
    "patrol_saber": 77,
    "hook_saber": 49,
    "galley_hanger": 66,
    "bosun_saber": 68,
}


def mesh(name):
    import katana_mesh
    return katana_mesh.parse((ART / (name + ".obj")).read_text(encoding="utf-8"))


def assets():
    import katana_mesh
    entries = {}
    root = "assets/hexhaki/"
    texture = (ART / "forge.png").read_bytes()
    for key in KEYS:
        for part in (("", "_sheath") if key in RADII else ("",)):
            for lod in ("", "_mid", "_far"):
                name = key + part + lod
                entries[root + "katana/" + name + ".hkm"] = katana_mesh.encode(*mesh(name))
        entries[root + "textures/katana/" + key + ".png"] = texture
        icon = "item/katana/" + key + "_icon"
        entries[root + "textures/" + icon + ".png"] = (ART / "icons" / (key + "_icon.png")).read_bytes()
        sprite = "hexhaki:" + icon
        model = {
            "loader": "forge:separate_transforms",
            "gui_light": "front",
            "textures": {"particle": sprite},
            "base": {"parent": "minecraft:builtin/entity"},
            "perspectives": {"gui": {"parent": "minecraft:item/generated", "textures": {"layer0": sprite}}},
        }
        entries[root + "models/item/katana_" + key + ".json"] = json.dumps(model, indent=2).encode("utf-8")
    return entries
