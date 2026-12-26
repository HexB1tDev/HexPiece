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
package com.hexhaki.piece;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gura.GuraArt;
import com.hexhaki.piece.gura.GuraSounds;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.server.GuraKit;
import com.hexhaki.piece.server.GuraMoves;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The Gura Gura no Mi: Shima Yurashi holds its user still; the air breaks as a pane of glass does, slowly and then all at once; the ground
 * heaves up in slabs that lie where the ground lies, clear of whoever stands in the middle; the Splitter is a blade of broken air flown along
 * the look; nobody stoops in its clips; the ground another fruit's blow strikes is drawn as it always was; its own sounds, a deep layer under.
 */
public final class GuraTests {
    private GuraTests() {
    }

    static final String SRC = "src/main/java/com/hexhaki/piece/";

    public static void main(String[] args) throws Exception {
        still();
        glass();
        breaks();
        ground();
        kept();
        Clips.upright("gura_", 14);
        kaishin();
        splitter();
        sounds();
        Check.done("GuraTests");
    }

    /** Held, Shima Yurashi keeps its user where they stand: the server stills the motion, the client the keys. */
    static void still() throws Exception {
        String moves = Files.readString(Path.of(SRC + "server/GuraMoves.java"));
        String shake = moves.substring(moves.indexOf("static void shakeTick("));
        shake = shake.substring(0, shake.indexOf("\n    }\n"));
        Check.that(shake.contains("m_20334_(0.0, Math.min(0.0") && shake.contains("f_19864_ = true"), "Shima Yurashi stills its user's motion");
        String fx = Files.readString(Path.of(SRC + "client/gura/GuraFx.java"));
        Check.that(fx.contains("SHAKES.containsKey("), "its user's keys held still on their own client");
    }

    /** The air's glass: cracks that run out slowly, no farther than told; panes that hold, then all come away along the blow and are gone. */
    static void glass() {
        double radius = 2.0;
        double was = 0.0;
        for (double age = 0.0; age <= GuraArt.CRACK_LIFE + 2.0; age += 0.5) {
            double t = age;
            double[] now = drawn((sink) -> QuakeArt.glass(sink, 0, 0, 40, 0, 0, 1, radius, t, 7));
            Check.that(now[0] < 900, "a broken pane is cheap at " + age + " (" + now[0] + " quads)");
            if (age > 7.0 && age <= QuakeArt.GLASS_HOLD) {
                Check.that(now[3] >= was - 0.2 && now[3] < radius * 2.0, "its cracks only ever run on, no farther than told, at " + age + " (" + now[3] + ")");
                Check.that(now[5] < 40.0 + radius * 0.2 && now[4] > 40.0 - radius * 0.2, "it hangs flat where it was struck at " + age);
                was = now[3];
            }
        }
        double[] first = drawn((sink) -> QuakeArt.glass(sink, 0, 0, 40, 0, 0, 1, radius, 7.5, 7));
        double[] held = drawn((sink) -> QuakeArt.glass(sink, 0, 0, 40, 0, 0, 1, radius, QuakeArt.GLASS_HOLD - 1.0, 7));
        double[] flung = drawn((sink) -> QuakeArt.glass(sink, 0, 0, 40, 0, 0, 1, radius, QuakeArt.GLASS_HOLD + 8.0, 7));
        double[] gone = drawn((sink) -> QuakeArt.glass(sink, 0, 0, 40, 0, 0, 1, radius, QuakeArt.GLASS_LIFE + 0.1, 7));
        Check.that(first[0] < held[0] && held[0] > 100, "it goes on cracking after the blow (" + first[0] + " quads, then " + held[0] + ")");
        Check.that(flung[5] > 40.0 + radius * 0.4 && flung[4] > 40.0 - radius * 0.7, "its panes are flung on along the blow (" + flung[5] + ")");
        Check.that(gone[0] == 0, "and are gone");
    }

    /** The slabs a quake heaves up: clear of the middle, inside its radius, where the ground is (none where there is none), lying down again. */
    static void ground() {
        for (int seed = 1; seed < 60; seed++) {
            for (double radius : new double[] {2.6, 4.5, 7.0, 12.0}) {
                for (int k = 0; k < QuakeArt.BLOW_SLABS; k++) {
                    double[] p = QuakeArt.blowSlab(seed, k, radius);
                    Check.that(p[1] - p[3] > 0.3 * radius && p[1] + p[3] * 1.3 < radius * 1.2, "a blow's slab lies in its ring (" + p[1] + " of " + radius + ")");
                }
            }
            for (int k = 0; k < QuakeArt.WAVE_SLABS; k++) {
                double[] p = QuakeArt.waveSlab(seed, k, GuraMoves.SHAKE_RADIUS);
                Check.that(p[1] - p[3] > 1.0 && p[1] < GuraMoves.SHAKE_RADIUS, "the island's slab lies clear of its user (" + p[1] + ")");
            }
            for (int k = 0; k < QuakeArt.HELD_SLABS; k++) {
                double[] p = QuakeArt.heldSlab(seed, k, GuraMoves.SHAKE_RADIUS);
                Check.that(p[1] - p[3] > 0.8 && p[1] < GuraMoves.SHAKE_RADIUS, "a held slab lies clear of its user (" + p[1] + ")");
            }
        }
        double[] none = new double[QuakeArt.WAVE_SLABS];
        java.util.Arrays.fill(none, Double.NaN);
        int[] green = {0x7FA05A, 0x8A6245};
        for (double age = 0.0; age <= 80.0; age += 1.0) {
            double t = age;
            double[] blow = drawn((sink) -> QuakeArt.blow(sink, 0, 0, 30, 7.0, 1.0, t, 5, null, green));
            double[] land = drawn((sink) -> QuakeArt.land(sink, 0, 0, 30, 2.6, t, 5, null, green));
            double[] tilt = drawn((sink) -> QuakeArt.tilted(sink, 0, 0, 30, GuraMoves.SHAKE_RADIUS, 1.0, GuraMoves.SHOCK_SPEED, t, 5, null, green));
            double[] held = drawn((sink) -> QuakeArt.held(sink, 0, 0, 30, GuraMoves.SHAKE_RADIUS, t, 10, 5, null, green));
            Check.that(blow[0] < 1800 && land[0] < 900 && tilt[0] < 1200 && held[0] < 900, "the heaved ground is cheap at " + age + " (" + blow[0] + ", " + land[0]
                + ", " + tilt[0] + ", " + held[0] + ")");
            double[] sky = drawn((sink) -> QuakeArt.blow(sink, 0, 0, 30, 7.0, 1.0, t, 5, none, green));
            Check.that(sky[0] <= blow[0], "no slab where there is no ground");
        }
        double[] up = drawn((sink) -> QuakeArt.blow(sink, 0, 0, 30, 7.0, 1.0, 8.0, 5, null, green));
        double[] bare = drawn((sink) -> QuakeArt.blow(sink, 0, 0, 30, 7.0, 1.0, 8.0, 5, none, green));
        Check.that(up[0] - bare[0] >= QuakeArt.BLOW_SLABS * 4, "its slabs stand up, and only on ground (" + bare[0] + " of " + up[0] + " without)");
        Check.that(drawn((sink) -> QuakeArt.blow(sink, 0, 0, 30, 7.0, 1.0, QuakeArt.BLOW_LIFE + 0.1, 5, null, green))[0] == 0
            && drawn((sink) -> QuakeArt.land(sink, 0, 0, 30, 2.6, QuakeArt.LAND_LIFE + 0.1, 5, null, green))[0] == 0
            && drawn((sink) -> QuakeArt.tilted(sink, 0, 0, 30, GuraMoves.SHAKE_RADIUS, 1.0, GuraMoves.SHOCK_SPEED,
                QuakeArt.tiltLife(GuraMoves.SHAKE_RADIUS, GuraMoves.SHOCK_SPEED) + 0.1, 5, null, green))[0] == 0, "and all of it lies down again and is gone");
    }

    /** The ground another fruit's blow strikes is drawn exactly as it always was: its art's numbers, its id on the way, its own branch. */
    static void kept() throws Exception {
        double[][] was = KEPT;
        for (double[] w : was) {
            double[] now = {0, 0, 0};
            GuraArt.quake((xyz, argb) -> {
                now[0]++;
                for (double v : xyz) {
                    now[1] += v;
                }
                for (int c : argb) {
                    now[2] += (c >>> 24) + (c & 0xFF);
                }
            }, 1.0, -1.6, 9.0, w[0], w[1], w[2], 21);
            Check.that(now[0] == w[3] && Math.abs(now[1] - w[4]) < 1.0E-2 && Math.abs(now[2] - w[5]) <= 4.0,
                "the plain quake is as it was at " + w[2] + " (" + now[0] + ", " + now[1] + ", " + now[2] + ")");
        }
        for (String file : new String[] {"server/NikaWhip.java", "server/NikaPistol.java", "server/GiantThrow.java"}) {
            Check.that(Files.readString(Path.of(SRC + file)).contains("GuraMoves.fx(owner, GuraMoves.QUAKE, " + GuraMoves.PLAIN_QUAKE + ","), file + " asks for the plain quake");
        }
        String fx = Files.readString(Path.of(SRC + "client/gura/GuraFx.java"));
        Check.that(fx.contains("m.id() == GuraMoves.PLAIN_QUAKE ? null") && fx.contains("GuraArt.quake(SINK, x, y, z, s.size, s.bx, age, s.seed);")
            && fx.contains("s.lie == null ? GuraArt.QUAKE_LIFE : QuakeArt.BLOW_LIFE"), "and gets it, for as long as it always showed");
        Check.that(!Files.readString(Path.of(SRC + "server/GuraMoves.java")).contains("QUAKE, 2,"), "the fruit's own blows never ask for it");
    }

    /** The plain quake: {radius, strength, age, quads, the sum of its points, the sum of its colours' alpha and blue}. */
    static final double[][] KEPT = {
        {3.2, 1.0, 1.0, 1216, 43294.4103, 1469892},
        {3.2, 1.0, 6.0, 1443, 53025.8965, 1696664},
        {2.6, 0.8, 14.0, 1017, 37269.4286, 1131940},
        {3.0, 0.9, 30.0, 932, 35179.9044, 880744},
        {3.2, 1.0, 50.0, 73, 2485.7540, 40004},
    };

    /** A tapped Kaishin comes again soon. */
    static void kaishin() throws Exception {
        String moves = Files.readString(Path.of(SRC + "server/GuraMoves.java"));
        Check.that(moves.contains("cool(player, GuraKit.KAISHIN, 13);"), "the tap's pause");
    }

    /** The Splitter flies in the air on its own line, never along the ground. */
    static void splitter() throws Exception {
        String moves = Files.readString(Path.of(SRC + "server/GuraMoves.java"));
        String split = moves.substring(moves.indexOf("static void split("));
        split = split.substring(0, split.indexOf("/** The Splitter's blade flying along its line. */"));
        Check.that(split.contains("player.m_20154_()") && !split.contains("flat(player)") && !split.contains("new Rift("),
            "the Splitter flies along the look, not along the ground");
        Check.that(!moves.contains("craters < "), "no row of craters under Kaishin's shock");
        Check.that(GuraMoves.SPLIT_SPEED >= 2.0 && GuraMoves.SPLIT_LENGTH >= 24.0 && GuraMoves.SPLIT_AT <= 5, "a fast, far blade, let go at once");
        Check.that(GuraKit.SPLITTER.name().equals("Splitter") && !GuraKit.SPLITTER.description().contains("rift"), "its name and text");
        Check.that(moves.contains("Craters.open(this.level, this.owner, end, radius)") && moves.contains("ConquerorAura.exploded(this.owner, this.level, end"),
            "it bursts into a crater where it meets the ground or a wall, the Conqueror's lightning out of the burst");
        double[] flying = drawn((sink) -> QuakeArt.blade(sink, 0, 1, 2, 0, 0, 1, GuraMoves.SPLIT_LENGTH, GuraMoves.SPLIT_HALF,
            GuraMoves.SPLIT_SPEED, 4.0, 8));
        double[] over = drawn((sink) -> QuakeArt.blade(sink, 0, 1, 2, 0, 0, 1, 8.0, GuraMoves.SPLIT_HALF, GuraMoves.SPLIT_SPEED,
            8.0 / GuraMoves.SPLIT_SPEED + QuakeArt.BLADE_ENDS + 0.5, 8));
        Check.that(flying[0] > 100 && over[0] == 0, "the blade drawn, and gone once it has shattered");
        Check.that(flying[2] > -GuraMoves.SPLIT_HALF - 1.0, "nothing of it drawn under its own foot (" + flying[2] + ")");
        Check.that(com.hexhaki.piece.style.HandMoves.moves("gura_split"), "its first-person hand move");
    }

    /** The new sounds: every Gura event plays the fruit's own folder, and each has its deep layer where it should. */
    static void sounds() throws Exception {
        String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        for (String event : new String[] {GuraSounds.BOOM, GuraSounds.CRACK, GuraSounds.RUMBLE, GuraSounds.CHARGE, GuraSounds.QUAKE,
            GuraSounds.CRUMBLE, GuraSounds.WAVE, GuraSounds.WHOOSH, GuraSounds.HIT, GuraSounds.STRIKE, GuraSounds.FALL, GuraSounds.TILT}) {
            String entry = json.substring(json.indexOf("\"" + event + "\": {")).split("\n  }")[0];
            Check.that((entry.contains("\"hexhaki:piece/quake/") || entry.contains("\"hexhaki:piece/gura/")) && !entry.contains("piece/owner/"), event + ": the fruit's new sound");
        }
        for (String event : new String[] {GuraSounds.DEEP, GuraSounds.DEEP_CRACK, GuraSounds.DEEP_TAIL, GuraSounds.DEEP_CHARGE}) {
            String entry = json.substring(json.indexOf("\"" + event + "\": {")).split("\n  }")[0];
            Check.that(entry.contains("\"hexhaki:piece/owner/quake_"), event + ": the deep layer");
        }
        Check.that(GuraSounds.DEEP.equals(GuraSounds.deep(GuraSounds.BOOM)) && GuraSounds.DEEP.equals(GuraSounds.deep(GuraSounds.QUAKE))
            && GuraSounds.DEEP_CRACK.equals(GuraSounds.deep(GuraSounds.CRACK)) && GuraSounds.deep(GuraSounds.WHOOSH) == null,
            "the deep layer under the booms, the quakes and the cracks");
        String moves = Files.readString(Path.of(SRC + "server/GuraMoves.java"));
        Check.that(moves.contains("GuraSounds.deep(name)"), "played under them");
        // what the locked Nika fruit plays of them keeps its clips
        for (String[] kept : new String[][] {{GuraSounds.BOOM, "boom1", "boom2"}, {GuraSounds.CRUMBLE, "crumble1", "crumble2"}, {GuraSounds.HIT, "hit1", "hit2"}}) {
            String entry = json.substring(json.indexOf("\"" + kept[0] + "\": {")).split("\n  }")[0];
            Check.that(entry.contains("piece/quake/" + kept[1] + "\"") && entry.contains("piece/quake/" + kept[2] + "\""), kept[0] + ": as it was");
        }
        // a blow is one sound: the punch that breaks the air plays the one that has its glass in it, never a boom and a crack
        for (String method : new String[] {"static void punch(", "static void kaishin("}) {
            String body = moves.substring(moves.indexOf(method));
            body = body.substring(0, body.indexOf("\n    }\n"));
            Check.that(body.contains("GuraSounds.STRIKE") && !body.contains("GuraSounds.BOOM") && !body.contains("GuraSounds.CRACK"), method + " one sound");
        }
    }

    /** One break of the air a punch, where the fist strikes: none along its way, none on what it meets; the ground in the world's own light. */
    static void breaks() throws Exception {
        String moves = Files.readString(Path.of(SRC + "server/GuraMoves.java"));
        String[][] most = {{"static void punch(", "1"}, {"static void kaishin(", "1"}, {"static void gekishinLands(", "1"}, {"static void split(", "1"}, {"static final class Split ", "0"}};
        for (String[] m : most) {
            int from = moves.indexOf(m[0]);
            Check.that(from > 0, m[0] + " is there");
            String body = moves.substring(from, moves.indexOf("\n    }\n", from));
            int n = body.split(", CRACK,", -1).length - 1;
            Check.that(n == Integer.parseInt(m[1]), m[0] + " breaks the air " + m[1] + " time(s), not " + n);
        }
        Check.that(moves.contains("if (skip.isEmpty()) { // (over somebody's head"), "Kabutowari breaks it once");
        String fx = Files.readString(Path.of(SRC + "client/gura/GuraFx.java"));
        Check.that(!fx.contains("new Spot(GuraMoves.CRACK, 0"), "and the client adds none");
        double noon = com.hexhaki.piece.client.fx.GroundTone.light(0.0, 1.0, 1.0);
        double night = com.hexhaki.piece.client.fx.GroundTone.light(0.0, 1.0, 0.2);
        double lamp = com.hexhaki.piece.client.fx.GroundTone.light(14.0 / 15.0, 1.0, 0.2);
        Check.that(noon > 0.99 && night < 0.3 && lamp > 0.6, "the ground's slabs stand in the world's light: " + noon + ", by night " + night + ", by a torch " + lamp);
        Check.near(QuakeArt.light(new int[] {0, 64 << 24 | 0x204010}), 64 / 255.0, 1.0E-9, "its dust in the same light");
        Check.near(QuakeArt.light(new int[] {0x204010}), 1.0, 0.0, "colours that say nothing of it: full light");
    }

    interface Draw {
        void draw(FireMesh.Sink sink);
    }

    /** {quads, the summed alpha of every corner, the lowest y drawn, the farthest across or up, the least z, the most z}. */
    static double[] drawn(Draw draw) {
        double[] out = {0, 0, Double.MAX_VALUE, 0, Double.MAX_VALUE, -Double.MAX_VALUE};
        draw.draw((xyz, argb) -> {
            out[0]++;
            for (int k = 0; k < 4; k++) {
                Check.that(Double.isFinite(xyz[k * 3] + xyz[k * 3 + 1] + xyz[k * 3 + 2]), "every point is somewhere");
                out[1] += (argb[k] >>> 24) / 255.0;
                out[2] = Math.min(out[2], xyz[k * 3 + 1]);
                out[3] = Math.max(out[3], Math.hypot(xyz[k * 3], xyz[k * 3 + 1]));
                out[4] = Math.min(out[4], xyz[k * 3 + 2]);
                out[5] = Math.max(out[5], xyz[k * 3 + 2]);
            }
        });
        if (out[0] == 0) {
            out[2] = 0;
        }
        return out;
    }
}
