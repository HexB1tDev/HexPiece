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
package com.hexhaki.piece.haki;

/**
 * 3.5.9 (the owner: "Wifi haki becomes a Sword's man ability only", "Galaxy Fist Removed entirely.", "Haki Grip Removed entirely as
 * well"): the Conqueror's quick abilities on the nine quick slots (pure, tested in {@code StyleTests}). The original numbers them 100 + n
 * (com.hexhaki.binds.Binds.HAKI_BASE): the King's Awakening 100, the Haki Grip 101, WiFi Haki 102, the Galaxy Fist (Haki Projection) 103;
 * its slots are G K L H (0 to 3), then the fruit's. 5.5.2 (the owner: "All keys for the options menu ONLY these: z,x,c,v,b,n,m ... g-
 * Conqueror h- Visual j- Armement / Ryou"): K, L and H have no key any more, so only the King's Awakening stays on a quick slot (G);
 * WiFi Haki is the Swordsman's N in the Style preset (client/StyleInput, server/SwordServer), on no slot.
 */
public final class QuickSlots {
    public static final int GRIP = 101;
    public static final int WIFI = 102;
    public static final int GALAXY = 103;

    private QuickSlots() {
    }

    /** Is {@code ability} kept off every quick slot (the Haki Grip, the Galaxy Fist; 5.5.2: WiFi Haki, now the Swordsman's N)? */
    public static boolean gone(int ability) {
        return ability == GRIP || ability == GALAXY || ability == WIFI;
    }

    /** {@code layout} (nine abilities, -1 for none) as it must be: no power that has left the quick slots. */
    public static int[] clean(int[] layout) {
        int[] out = layout.clone();
        for (int i = 0; i < out.length; i++) {
            if (gone(out[i])) {
                out[i] = -1;
            }
        }
        return out;
    }
}
