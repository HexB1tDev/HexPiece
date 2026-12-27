/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece.ruin;

/** What the land's own weather makes of a ruin (pure): moss and ferns where it is green, bare stone and dead twigs in the sand, snow in the cold. */
public enum Weather {
    GREEN, SAND, SNOW;

    /** What {@code state} is in this weather ("": nothing grows there). */
    public String of(String state) {
        if (this == GREEN || !state.startsWith("minecraft:")) {
            return state;
        }
        int cut = state.indexOf('[');
        String name = state.substring(10, cut < 0 ? state.length() : cut);
        String rest = cut < 0 ? "" : state.substring(cut);
        switch (name) {
            case "grass", "fern", "azure_bluet", "poppy", "tall_grass", "large_fern" -> {
                return this == SAND && Math.floorMod(state.hashCode(), 2) == 0 ? "minecraft:dead_bush" : "";
            }
            case "vine", "azalea_leaves", "flowering_azalea_leaves", "moss_carpet", "hanging_roots", "glow_lichen" -> {
                return this == SAND || name.equals("vine") || name.equals("moss_carpet") ? "" : state;
            }
            case "moss_block" -> {
                return this == SAND ? "minecraft:smooth_sandstone" : "minecraft:snow_block";
            }
            case "coarse_dirt", "rooted_dirt", "dirt_path" -> {
                return this == SAND ? "minecraft:smooth_sandstone" : state;
            }
            default -> {
                return this == SAND && name.startsWith("mossy_") ? "minecraft:" + name.substring(6) + rest : state;
            }
        }
    }
}
