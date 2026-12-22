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
package com.hexhaki.piece.island;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The islands anyone has found (pure), in the order they were: who found each, on which day, and where its town stands. */
public final class Atlas {
    /** One found: by whom, on the world's day {@code day}, its town at (townX, townZ) if it has one. */
    public record Found(String by, int day, boolean town, int townX, int townZ) {
    }

    private final Map<Long, Found> found = new LinkedHashMap<>();

    public Found of(long island) {
        return this.found.get(island);
    }

    public List<Long> islands() {
        return new ArrayList<>(this.found.keySet());
    }

    /** {@code island} is found: true if no one had before. */
    public boolean find(long island, Found by) {
        return this.found.putIfAbsent(island, by) == null;
    }

    /** As it is saved. */
    public String text() {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<Long, Found> one : this.found.entrySet()) {
            Found f = one.getValue();
            out.append(out.length() > 0 ? ";" : "").append(one.getKey()).append(',').append(f.by.replaceAll("[,;]", "")).append(',').append(f.day)
                .append(',').append(f.town ? 1 : 0).append(',').append(f.townX).append(',').append(f.townZ);
        }
        return out.toString();
    }

    /** Read back; what cannot be read is left out. */
    public static Atlas read(String text) {
        Atlas a = new Atlas();
        for (String part : text.split(";")) {
            String[] p = part.split(",");
            try {
                a.found.put(Long.parseLong(p[0]), new Found(p[1], Integer.parseInt(p[2]), p[3].equals("1"), Integer.parseInt(p[4]), Integer.parseInt(p[5])));
            } catch (RuntimeException unreadable) {
                // the rest of the chart is still good
            }
        }
        return a;
    }
}
