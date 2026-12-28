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

import com.hexhaki.piece.ruin.Gilt.Cell;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Where in the warlords' strongholds gilded stone lies (pure; data/hexhaki/stronghold_gilt.txt, written by tools/strongholds.py). */
public final class KeepGilt {
    /** Each one's place in the stronghold as drawn, its level over the lowest, and what it was thought out in. */
    private static final Map<Strongholds.Keep, List<Cell>> ALL = read();

    private KeepGilt() {
    }

    private static Map<Strongholds.Keep, List<Cell>> read() {
        Map<Strongholds.Keep, List<Cell>> out = new EnumMap<>(Strongholds.Keep.class);
        try (InputStream in = KeepGilt.class.getResourceAsStream("/data/hexhaki/stronghold_gilt.txt")) {
            BufferedReader lines = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line = lines.readLine(); line != null; line = lines.readLine()) {
                String[] w = line.split(" ");
                if (w.length == 5) {
                    out.computeIfAbsent(Strongholds.Keep.valueOf(w[0]), k -> new ArrayList<>()).add(new Cell(Integer.parseInt(w[1]), Integer.parseInt(w[2]), Integer.parseInt(w[3]), w[4]));
                }
            }
        } catch (IOException | RuntimeException broken) {
            throw new IllegalStateException("stronghold_gilt.txt", broken);
        }
        return out;
    }

    /** The strongholds with any. */
    public static java.util.Set<Strongholds.Keep> keeps() {
        return ALL.keySet();
    }

    /** Its gilded stones in the world, its lowest level being {@code floor}: a structure of one piece turns about its chunk's corner. */
    public static List<Cell> of(Strongholds.Site site, int floor) {
        List<Cell> out = new ArrayList<>();
        for (Cell c : ALL.getOrDefault(site.keep(), List.of())) {
            int x = switch (site.turn()) {
                case 0 -> c.x();
                case 1 -> -c.z();
                case 2 -> -c.x();
                default -> c.z();
            };
            int z = switch (site.turn()) {
                case 0 -> c.z();
                case 1 -> c.x();
                case 2 -> -c.z();
                default -> -c.x();
            };
            out.add(new Cell(site.chunkX() * 16 + x, floor + c.y(), site.chunkZ() * 16 + z, c.state()));
        }
        return out;
    }
}
