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
package com.hexhaki.piece.vault;

import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ruin.VaultPlan;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * An emptied vault put back (pure): the blocks of its halls that must be set for the next round, its door first. Those are all that whoever came
 * has opened, lit or laid, and whatever the new trials' chambers have otherwise than the old ones. What lies on the island stays as it is.
 */
public final class Renewal {
    /** What fills a hollow of the old chambers where the new ones have the bare rock. */
    static final String ROCK = "minecraft:stone";

    private Renewal() {
    }

    /** The vault {@code find} of {@code seed}, from what it was in round {@code round} - 1, whatever had been done in it, to round {@code round}. */
    public static List<Scene.Block> of(Find find, long seed, int round) {
        Carving now = find.carve(seed, VaultState.roll(seed, round));
        Carving was = find.carve(seed, VaultState.roll(seed, round - 1));
        VaultState opened = new VaultState(seed);
        while (opened.round < round - 1) {
            opened.renew();
        }
        opened.stage = VaultState.OPEN;
        List<Scene.Block> out = new ArrayList<>();
        Set<Long> set = new HashSet<>();
        for (int[] at : VaultPlan.seal()) {
            add(out, set, now, at[0], at[1], at[2]);
        }
        for (Scene.Block b : Scene.blocks(opened, find.look())) {
            add(out, set, now, b.x(), b.y(), b.z());
        }
        for (int y = Math.max(now.y0, was.y0); y < 0; y++) {
            for (int x = now.x0; x < now.x0 + now.nx; x++) {
                for (int z = now.z0; z < now.z0 + now.nz; z++) {
                    if (!now.block(x, y, z).equals(was.block(x, y, z))) {
                        add(out, set, now, x, y, z);
                    }
                }
            }
        }
        return out;
    }

    private static void add(List<Scene.Block> out, Set<Long> set, Carving now, int x, int y, int z) {
        if (!set.add((x + 512L) << 40 | (y + 512L) << 20 | z + 512L)) {
            return;
        }
        String to = now.block(x, y, z);
        out.add(new Scene.Block(x, y, z, to.equals("#air") ? "" : to.isEmpty() ? ROCK : to, 0));
    }
}
