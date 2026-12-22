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
package com.hexhaki.piece.client.fx;

import com.hexhaki.piece.Check;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** What the one effect pass keeps, also with a shader pack drawing the hand and the shadows at other times than the game does. */
public final class GlowTests {
    private static final double[] QUAD = {0, 0, 0, 1, 0, 0, 1, 1, 0, 0, 1, 0};
    private static final int[] LIGHT = {0x80FFFFFF, 0x80FFFFFF, 0x80FFFFFF, 0x80FFFFFF};
    private static final int[] SOLID = {0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF};

    public static void main(String[] args) throws Exception {
        window();
        hand();
        packs();
        biomes();
        Check.done("GlowTests");
    }

    static void window() {
        Check.that(!Glow.on() && !Glow.take(null, QUAD, LIGHT), "before the sky a writer draws for itself");
        Glow.stage(true, false);
        Check.that(Glow.on() && Glow.kept() == 0, "the sky opens the frame's pass, empty");
        Check.that(!Glow.take(null, QUAD, SOLID), "a solid quad drawn with the entities is right where it is");
    }

    /** A shader pack draws the hand inside the level: nothing on the fist goes through the world's projection. */
    static void hand() {
        Glow.stage(true, false);
        Glow.handPass();
        Check.that(!Glow.on() && !Glow.take(null, QUAD, LIGHT) && !Glow.vertex(null, 0, 0, 0, 1, 1, 1, 0.5F) && Glow.kept() == 0,
            "an effect on the first-person hand is drawn with the hand");
        Glow.stage(false, false);
        Check.that(Glow.on(), "the level's next stage collects again");
        Glow.handPass();
        Glow.stage(false, true);
        Check.that(Glow.on() && Glow.kept() == 0, "the particle stage draws what the frame kept: it is not begun anew");
    }

    static void packs() {
        Check.that(!Shaders.inUse() && !Shaders.shadowPass() && !Shaders.plainQuadsDimmed(), "without a shader loader every answer is no");
        Check.that(Shaders.dims("photon_v1.2a.zip") && Shaders.dims("Photon-1.1") && !Shaders.dims("ComplementaryUnbound_r5.6.1.zip")
            && !Shaders.dims(null), "the pack that dims plain quads is known by its name");
    }

    /** Biomes O' Plenty's plants and biomes are optional entries: the data loads without it. */
    static void biomes() throws Exception {
        Path data = Path.of("src/main/resources/data/hexhaki/tags");
        List<Path> tags;
        try (var walk = Files.walk(data)) {
            tags = walk.filter(p -> p.toString().endsWith(".json")).toList();
        }
        Pattern other = Pattern.compile("(.*)\"biomesoplenty:[a-z_]+\"(.*)");
        int named = 0;
        for (Path tag : tags) {
            String s = Files.readString(tag).replaceAll("\\s+", " ").replace("{ \"id\"", "\n{ \"id\"").replace("},", "},\n");
            for (String line : s.split("\n")) {
                Matcher found = other.matcher(line);
                if (found.matches()) {
                    named++;
                    Check.that(line.contains("\"required\": false"), tag + ": an entry of a mod that may be absent is optional: " + line);
                }
            }
        }
        Check.that(named > 30, "the plants and biomes of Biomes O' Plenty are named: " + named);
        for (String biome : new String[] {"forested_field", "old_growth_woodland", "origin_valley", "wintry_origin_valley", "tropics",
            "volcanic_plains", "volcano", "wasteland", "wasteland_steppe"}) {
            boolean lived = false;
            for (Path tag : tags) {
                lived |= tag.toString().replace('\\', '/').contains("biome/wild/") && Files.readString(tag).contains("\"biomesoplenty:" + biome + "\"");
            }
            Check.that(lived, biome + " has HexPiece's animals");
        }
    }
}
