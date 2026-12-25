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
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.joml.Matrix4f;

/** What the one effect pass keeps, also with a shader pack drawing the hand and the shadows at other times than the game does. */
public final class GlowTests {
    private static final double[] QUAD = {0, 0, 0, 1, 0, 0, 1, 1, 0, 0, 1, 0};
    private static final int[] LIGHT = {0x80FFFFFF, 0x80FFFFFF, 0x80FFFFFF, 0x80FFFFFF};
    private static final int[] SOLID = {0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF};

    public static void main(String[] args) throws Exception {
        window();
        hand();
        units();
        sorted();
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

    /** What is worn for show is drawn as one thing: at its own distance, in its own order, whatever stands before and behind it. */
    static void units() {
        Matrix4f here = null; // placed already
        Glow.stage(true, false);
        Glow.stage(false, true);
        Glow.take(here, at(3), LIGHT); // 0
        Glow.take(here, at(9), LIGHT); // 1
        Glow.unit(here, 0, 0, 5, false);
        for (double far : new double[] {4.9, 5.4, 4.6}) { // 2, 3, 4
            Glow.take(here, at(far), LIGHT);
        }
        Glow.whole();
        Glow.take(here, at(5.2), LIGHT); // 5
        Glow.unit(here, 0, 0, 7, true);
        for (double far : new double[] {6.0, 8.0, 7.0}) { // 6, 7, 8
            Glow.take(here, at(far), LIGHT);
        }
        Glow.whole();
        Glow.take(here, at(5.2), LIGHT); // 9: as far as 5, given after it
        Check.that(Arrays.equals(Glow.order(), new int[] {1, 7, 8, 6, 5, 9, 2, 3, 4, 0}), "units whole, in their places: " + Arrays.toString(Glow.order()));
        Glow.stage(true, false);
        Glow.stage(false, true);
        java.util.Random random = new java.util.Random(4);
        for (int i = 0; i < 20_000; i++) { // far more than the arrays begin with
            if (i % 200 == 0) {
                Glow.unit(here, 0, 0, 1 + random.nextInt(40), i % 400 == 0);
            } else if (i % 200 == 150) {
                Glow.whole();
            }
            Glow.take(here, at(1 + 40 * random.nextDouble()), LIGHT);
        }
        int[] all = Glow.order();
        boolean[] drawn = new boolean[all.length];
        for (int q : all) {
            Check.that(!drawn[q], "no quad twice: " + q);
            drawn[q] = true;
        }
        Check.that(all.length == 20_000, "every quad once");
        Glow.stage(true, false);
    }

    /** A frame without anything worn: far to near, as they came where they are as far; what nobody can see is not kept. */
    static void sorted() {
        Matrix4f here = null; // placed already
        Glow.stage(true, false);
        Glow.stage(false, true);
        java.util.Random random = new java.util.Random(9);
        double[] far = new double[30_000]; // far more than the arrays begin with
        for (int i = 0; i < far.length; i++) {
            far[i] = 1 + random.nextInt(4_000) * 0.01;
            Check.that(Glow.take(here, at(far[i]), i % 3 == 0 ? SOLID : LIGHT), "kept");
        }
        Check.that(Glow.sorted() == far.length, "every quad once");
        for (int i = 1; i < far.length; i++) {
            int a = Glow.drawn(i - 1);
            int b = Glow.drawn(i);
            Check.that(far[a] > far[b] || far[a] == far[b] && a < b, "far to near, as they came: " + a + " then " + b);
        }
        Glow.stage(true, false);
        Glow.stage(false, true);
        Check.that(Glow.take(here, at(-3), LIGHT) && Glow.kept() == 0, "a quad behind the eye is not kept");
        double[] through = at(-3);
        through[2] = -1.0;
        Check.that(Glow.take(here, through, LIGHT) && Glow.kept() == 4, "one that reaches past the eye is");
        Check.that(Glow.take(here, at(3), new int[] {0x00FFFFFF, 0x00FFFFFF, 0, 0}) && Glow.kept() == 4, "a quad with no light is not kept");
        for (int k = 0; k < 8; k++) {
            Check.that(Glow.vertex(here, k, 0, k < 4 ? 2 : -2, 1, 1, 1, 0.5F), "a writer that gives corner after corner is still collected");
        }
        Check.that(Glow.kept() == 8 && Glow.sorted() == 2, "and only its quad behind the eye let go");
        Glow.stage(true, false);
    }

    private static double[] at(double far) {
        return new double[] {-1, -1, -far, 1, -1, -far, 1, 1, -far, -1, 1, -far}; // (ahead of the eye: it looks down -z)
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
