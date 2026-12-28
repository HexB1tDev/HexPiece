# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Crownforge art sources, in HexPiece model pixels."""
from pathlib import Path

ART = Path(__file__).resolve().parents[1] / "art" / "atelier"
ADDITIONS = (
    "crown_of_dawn",
    "sovereigns_cut",
    "cinder_dragon",
    "scarlet_corsair",
    "jade_shogun",
    "leviathan",
    "thousand_wishes",
    "heavens_compass",
)
RADII = {
    "crimson_dawn": 171,
    "silver_crane": 218,
    "obsidian_eclipse": 151,
    "azure_tide": 153,
    "jade_serpent": 160,
    "sakura_veil": 187,
    "amber_wasp": 135,
    "frostglass": 185,
    "royal_amethyst": 164,
    "copper_ronin": 130,
    "cobalt_storm": 149,
    "lotus_bloom": 222,
    "blood_moon": 124,
    "pearl_heron": 209,
    "sunfire": 138,
    "blackwater": 150,
    "emerald_thorn": 145,
    "rosegold_whisper": 198,
    "ashen_wolf": 148,
    "starfall": 177,
    "desert_mirage": 191,
    "venom_orchid": 155,
    "dragonbone": 159,
    "imperial_phoenix": 148,
    "midnight_lotus": 181,
    "crown_of_dawn": 160,
    "sovereigns_cut": 63,
    "cinder_dragon": 126,
    "scarlet_corsair": 56,
    "jade_shogun": 151,
    "leviathan": 70,
    "thousand_wishes": 175,
    "heavens_compass": 61,
}


def mesh(name):
    import katana_mesh
    return katana_mesh.parse((ART / (name + ".obj")).read_text(encoding="utf-8"))
