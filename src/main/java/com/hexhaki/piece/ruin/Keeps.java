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

import java.util.ArrayList;
import java.util.List;

/** Where a find's chests and barrels were set in the world (pure): what server/RuinChests goes to. */
public final class Keeps {
    private Keeps() {
    }

    /** The places {x, y, z} of {@code site}'s chests and barrels. */
    public static List<int[]> of(OldWorld.Site site) {
        Carving c = site.find.carve(site.seed);
        List<int[]> out = new ArrayList<>();
        for (int x = c.x0; x < c.x0 + c.nx; x++) {
            for (int z = c.z0; z < c.z0 + c.nz; z++) {
                for (int y = c.y0; y < c.y0 + c.ny; y++) {
                    if (store(c.meant(x, y, z))) {
                        out.add(new int[] {site.x + OldWorld.turnX(site.turn, x, z), site.y + y, site.z + OldWorld.turnZ(site.turn, x, z)});
                    }
                }
            }
        }
        return out;
    }

    /** Whether {@code state} is a chest or a barrel. */
    public static boolean store(String state) {
        return state.startsWith("minecraft:chest") || state.startsWith("minecraft:barrel");
    }
}
