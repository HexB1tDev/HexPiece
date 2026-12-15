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
package com.hexhaki.piece.wild;

import com.hexhaki.piece.fleet.ShipClips;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 6.1.9: a species' clips (assets/hexhaki/animations/wild/&lt;id&gt;.animation.json), read once on whichever side asks (the server for
 * how long an action lasts, the client to pose it), as fleet/ShipClips reads them: by their last name (idle, walk, ...).
 */
public final class WildClips {
    private WildClips() {
    }

    private static final Map<String, Map<String, ShipClips.Clip>> LOADED = new HashMap<>();

    public static synchronized Map<String, ShipClips.Clip> get(WildKind kind) {
        Map<String, ShipClips.Clip> clips = LOADED.get(kind.id);
        if (clips == null) {
            try (InputStream in = WildClips.class.getResourceAsStream("/assets/hexhaki/animations/wild/" + kind.id + ".animation.json")) {
                clips = in == null ? Map.of() : ShipClips.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            } catch (java.io.IOException e) {
                clips = Map.of();
            }
            LOADED.put(kind.id, clips);
        }
        return clips;
    }

    /**
     * How long {@code clip} of {@code kind} lasts (seconds; 0 when it has none): a chain of clips ("rise+upright_swipe+lower": played
     * one after another, as a bear stands to strike and drops back on its paws) lasts them all.
     */
    public static double length(WildKind kind, String clip) {
        if (clip == null) {
            return 0.0;
        }
        double total = 0.0;
        for (String part : clip.split("\\+")) {
            ShipClips.Clip c = get(kind).get(part);
            if (c == null) {
                return 0.0;
            }
            total += c.length();
        }
        return total;
    }
}
