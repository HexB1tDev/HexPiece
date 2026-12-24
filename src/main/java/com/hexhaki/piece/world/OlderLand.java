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
package com.hexhaki.piece.world;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Which of a world's land was made before the game was last closed, read from its region files' first lines alone (a region file starts
 * with a table of its 32 by 32 chunks, four bytes each, all zero for a chunk never saved). Nothing is loaded and nothing is made: a
 * stronghold is not set where the land is already there and would never hold it (world/Strongholds, server/WarlordServer). Pure.
 */
public final class OlderLand {
    private final Path regions;
    private final Map<Long, byte[]> tables = new HashMap<>();

    /** The land kept in {@code regions} (the world's "region" folder; it need not be there yet). */
    public OlderLand(Path regions) {
        this.regions = regions;
    }

    /** Whether the chunk (cx, cz) was ever saved. A file that cannot be read has none. */
    public boolean made(int cx, int cz) {
        byte[] table = this.tables.computeIfAbsent(((long) (cx >> 5) << 32) ^ (cz >> 5 & 0xFFFFFFFFL), at -> this.table(cx >> 5, cz >> 5));
        if (table.length == 0) {
            return false;
        }
        int at = ((cx & 31) + (cz & 31) * 32) * 4;
        return (table[at] | table[at + 1] | table[at + 2] | table[at + 3]) != 0;
    }

    /** Whether any of the land within {@code reach} blocks of (x, z) was. */
    public boolean about(double x, double z, double reach) {
        int least = (int) Math.floor((x - reach) / 16.0);
        int most = (int) Math.floor((x + reach) / 16.0);
        int near = (int) Math.floor((z - reach) / 16.0);
        int far = (int) Math.floor((z + reach) / 16.0);
        for (int cx = least; cx <= most; cx++) {
            for (int cz = near; cz <= far; cz++) {
                if (Math.hypot(cx * 16.0 + 8.0 - x, cz * 16.0 + 8.0 - z) <= reach + 12.0 && this.made(cx, cz)) {
                    return true;
                }
            }
        }
        return false;
    }

    private byte[] table(int rx, int rz) {
        Path file = this.regions.resolve("r." + rx + "." + rz + ".mca");
        if (!Files.isRegularFile(file)) {
            return new byte[0];
        }
        try (RandomAccessFile in = new RandomAccessFile(file.toFile(), "r")) {
            if (in.length() < 4096L) {
                return new byte[0];
            }
            byte[] table = new byte[4096];
            in.readFully(table);
            return table;
        } catch (IOException e) {
            return new byte[0];
        }
    }
}
