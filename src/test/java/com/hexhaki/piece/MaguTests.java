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
import com.hexhaki.piece.magu.MaguArt;
import com.hexhaki.piece.magu.MaguSounds;
import com.hexhaki.piece.magu.MeigoArt;
import com.hexhaki.piece.server.MaguMoves;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The Magu Magu no Mi: magma pours, bursts and burns as a liquid does and never costs a phone's frame; a burst in midair pours to every side
 * and lays nothing on a floor that is not there; burning ground lies where the ground lies; nobody stoops in its clips; one sound a blow,
 * with the explosion other moves share left as it was; the lump other art borrows left as it was.
 */
public final class MaguTests {
    private MaguTests() {
    }

    static final String SRC = "src/main/java/com/hexhaki/piece/";

    public static void main(String[] args) throws Exception {
        burst();
        meigo();
        pool();
        fist();
        whole();
        moves();
        shared();
        Clips.upright("magu_", 11);
        sounds();
        Check.done("MaguTests");
    }

    /** A burst: cheap at every age, over when it says; on the ground nothing of it under the ground, in midair as much below as above. */
    static void burst() {
        for (double radius : new double[] {1.2, 2.8, 5.0, 8.0}) {
            double most = 0;
            for (double age = 0.0; age <= MaguArt.burstLife(radius) + 1.0; age += 1.0) {
                double t = age;
                double[] on = drawn((sink) -> MaguArt.burst(sink, 0, 0, 30, radius, 1.0, t, 9, 0.0));
                double[] air = drawn((sink) -> MaguArt.burst(sink, 0, 0, 30, radius, 1.0, t, 9, -1.0E6));
                most = Math.max(most, Math.max(on[0], air[0]));
                Check.that(age < 8.0 || on[2] > -1.0, "none of it goes on falling under the ground at " + age + " (" + on[2] + " of " + radius + ")");
            }
            Check.that(most > 60 && most < 7000, "a burst of " + radius + " is cheap (" + most + " quads)");
            double over = MaguArt.burstLife(radius) + 0.5;
            Check.that(drawn((sink) -> MaguArt.burst(sink, 0, 0, 30, radius, 1.0, over, 9, 0.0))[0] == 0, "and gone once it is over");
        }
        double[] air = drawn((sink) -> MaguArt.burst(sink, 0, 0, 30, 5.0, 1.0, 6.0, 9, -1.0E6));
        Check.that(air[2] < -2.0 && air[3] > 2.0, "in midair it pours to every side (" + air[2] + " to " + air[3] + ")");
    }

    /** Meigo: the arm turns, goes through, holds, bursts and is an arm again, each when the clip, the hand and the server have it so. */
    static void meigo() throws Exception {
        Check.that(MeigoArt.grown(0, -1) < 0.01 && MeigoArt.grown(MeigoArt.WIND, -1) > 0.99, "the arm is magma by the lunge");
        Check.that(MeigoArt.out(-1) == 0.0 && MeigoArt.out(2) > 0.95 && MeigoArt.out(MeigoArt.HOLD) > 0.95 && MeigoArt.out(MeigoArt.HOLD + 4) < 0.01, "through them, held there, and drawn back");
        double end = MeigoArt.HOLD + MeigoArt.COOL;
        Check.that(MeigoArt.grown(60, end) < 0.01 && MeigoArt.hot(end) < 0.12, "black and crumbled at the end");
        double was = 0.0;
        for (double t = 0.0; t <= MeigoArt.HOLD; t += 1.0) {
            Check.that(MeigoArt.size(t) > was - 0.05 && MeigoArt.size(t) < 0.85, "the fist only swells while they hang on it (" + MeigoArt.size(t) + " at " + t + ")");
            was = MeigoArt.size(t);
        }
        for (double at = 0.0; at < end; at += 1.0) {
            double t = at;
            double[] arm = drawn(sink -> MeigoArt.arm(sink, 0.3, -0.3, 5.0, 0.3, -0.4, 5.3, 0.1, -0.4, 7.4, 1.0, 1.0, MeigoArt.size(t), MeigoArt.hot(t), 1.0, t, 7));
            Check.that(arm[0] > 60 && arm[0] < 5200, "the arm is cheap at " + t + " (" + arm[0] + " quads)");
        }
        for (double at = 0.0; at <= MeigoArt.BLAST_LIFE; at += 2.0) {
            double t = at;
            double[] blast = drawn(sink -> MeigoArt.blast(sink, 0, 0, 14.0, 0, 0, 1, 3.6, t, -1.0, 7));
            Check.that(blast[0] < 26000, "the burst is cheap at " + t + " (" + blast[0] + " quads)");
        }
        Check.that(drawn(sink -> MeigoArt.blast(sink, 0, 0, 14.0, 0, 0, 1, 3.6, MeigoArt.BLAST_LIFE, -1.0, 7))[0] < 40, "nothing of the burst is left hanging");
        String moves = Files.readString(Path.of(SRC + "server/MaguMoves.java"));
        Check.that(moves.contains("held = !BossGuard.immovable(target);"), "a boss is not held on the arm");
        Check.that(moves.split("STATES.get\\(player.m_20148_\\(\\)\\) == s", -1).length == 3, "a fruit lost on the way ends the move");
        String clip = Files.readString(Path.of("tools/magu_anims.py"));
        Check.that(MeigoArt.HOLD == 9 && clip.contains("(10, \"linear\", p(thrust, rightArm={\"pitch\": -91}"), "the clip is thrown back as the fist bursts");
    }

    /** Burning ground: inside its radius, on the heights it is told, nothing where there is no ground, gone when its life is over. */
    static void pool() {
        for (double radius : new double[] {1.6, 2.4, 4.5, MaguMoves.ERUPT_RADIUS}) {
            int places = MaguArt.poolPlaces(radius);
            Check.that(places > 6 && places < 200, "a few places to look the ground up at (" + places + ")");
            for (int seed = 1; seed < 40; seed++) {
                for (int k = 0; k < places; k++) {
                    double[] at = MaguArt.poolPlace(seed, k, radius);
                    Check.that(at[1] >= 0.0 && at[1] <= radius * 1.25, "each inside it or on its charred rim (" + at[1] + " of " + radius + ")");
                }
            }
            double[] low = new double[places];
            java.util.Arrays.fill(low, -1.0);
            double[] none = new double[places];
            java.util.Arrays.fill(none, Double.NaN);
            double[] flat = drawn((sink) -> MaguArt.pool(sink, 0, 0, 30, radius, 20.0, 100.0, 5));
            double[] down = drawn((sink) -> MaguArt.pool(sink, 0, 0, 30, radius, 20.0, 100.0, 5, low));
            double[] off = drawn((sink) -> MaguArt.pool(sink, 0, 0, 30, radius, 20.0, 100.0, 5, none));
            Check.that(flat[0] > 50 && flat[0] < 5000, "burning ground of " + radius + " is cheap (" + flat[0] + " quads)");
            Check.that(down[2] < -0.5 && flat[2] > -0.35, "it lies where the ground lies (" + down[2] + ", " + flat[2] + ")");
            Check.that(off[0] < flat[0] * 0.5, "and hangs over no edge (" + off[0] + " of " + flat[0] + ")");
            Check.that(drawn((sink) -> MaguArt.pool(sink, 0, 0, 30, radius, 100.5, 100.0, 5))[0] == 0, "gone when its life is over");
        }
    }

    /** The fist: as big as it is told all its flight long, its stream behind it and nothing of it ahead. */
    static void fist() {
        for (double age = 0.0; age <= 24.0; age += 2.0) {
            double t = age;
            double[] now = drawn((sink) -> MaguArt.fist(sink, 0, 0, 40, 0, 0, 1, 2.2, t, 7));
            Check.that(now[0] > 100 && now[0] < 6000, "the giant fist is cheap at " + age + " (" + now[0] + " quads)");
            Check.that(now[5] < 40.0 + 2.2 * 2.0, "nothing of it flies ahead of it at " + age + " (" + now[5] + ")");
        }
        double was = 0.0;
        for (double age = 0.0; age <= 40.0; age += 1.0) {
            double now = MaguArt.swollen(age);
            Check.that(now >= was - 1.0E-9 && now <= 0.65, "the held fist only ever swells (" + now + ")");
            was = now;
        }
        Check.that(was > 0.5, "all the way (" + was + ")");
    }

    /** Every effect at every half tick of its life and past it, with many seeds: every point drawn is a number. */
    static void whole() {
        for (int seed = 0; seed < 24; seed++) {
            int s = seed;
            for (double at = -1.0; at <= 60.0; at += 0.5) {
                double age = at;
                double charge = seed / 23.0;
                double pitch = Math.toRadians(seed * 7.5 - 86.0);
                double uy = Math.sin(pitch);
                double uz = Math.cos(pitch);
                drawn(sink -> MaguArt.fist(sink, 0.4, -0.2, 3.0, 0, uy, uz, 0.6 + 2.0 * charge, age, s));
                drawn(sink -> MaguArt.burst(sink, 0, -1.0, 12.0, 1.0 + 8.0 * charge, charge, age, s, s % 2 == 0 ? -1.0 : -30.0));
                drawn(sink -> MaguArt.pool(sink, 0, -1.6, 10.0, 1.0 + 4.0 * charge, age, 60, s));
                drawn(sink -> MaguArt.swell(sink, 0.4, -0.4, 1.0, 0, uy, uz, MaguArt.swollen(age), age, s));
                drawn(sink -> MaguArt.meteor(sink, 0, 10, 18.0, 0, -2.2, 0.2 * charge, 0.9, age, s));
                drawn(sink -> MaguArt.hound(sink, 0, 0.4, 6.0, 0, uy, uz, MaguMoves.HOUND_SCALE, age, s));
                drawn(sink -> MeigoArt.pierce(sink, 0, -0.4, 3.0, 0, uy, uz, 0.6 + 0.4 * charge, age, -1.6, s));
                drawn(sink -> MeigoArt.blast(sink, 0, -0.4, 6.0, 0, uy, uz, 1.0 + 4.0 * charge, age, s % 2 == 0 ? -1.6 : -30.0, s));
                double since = age - 9.0;
                drawn(sink -> MeigoArt.arm(sink, 0.3, -0.3, 2.0, 0.3, -0.3 - 0.4 * charge, 2.0, 0.3, -0.3 + 2.0 * uy, 2.0 + 2.0 * uz, MeigoArt.grown(age, since), 0.4 + 0.6 * charge, MeigoArt.size(since), MeigoArt.hot(since),
                    charge, age, s));
                drawn(sink -> MaguArt.geyser(sink, 5, -1.6, 2, MaguMoves.GEYSER_HEIGHT, age, s));
                double[] way = new double[12 * 3];
                for (int i = 0; i < 12; i++) {
                    way[i * 3] = Math.sin(i * 0.4 + s) * charge;
                    way[i * 3 + 1] = -1.6;
                    way[i * 3 + 2] = 3.0 + i * 1.6 * charge;
                }
                drawn(sink -> MaguArt.stream(sink, way, 12, age, s));
            }
        }
    }

    /** What makes them easier to land: a quick tap, meteors and geysers that find those who stand in their reach. */
    static void moves() throws Exception {
        String moves = Files.readString(Path.of(SRC + "server/MaguMoves.java"));
        Check.that(moves.contains("60 + (int) (80 * charge) : 11);"), "the tap's pause");
        Check.that(moves.contains("LivingEntity foe = led ? one(level, PikaMoves.foes(player, centre, spread)) : null;"), "some of the meteors fall on a foe");
        Check.that(moves.contains("this.age % (2 * GEYSER_EVERY) == 0 ? one(level, PikaMoves.foes(player, centre, ERUPT_RADIUS)) : null;"),
            "every other geyser breaks out under a foe");
        Check.that(MaguMoves.THROW_FIRST == 3 && MaguMoves.THROW_EVERY == 6 && MaguMoves.THROWS_MOST == 15, "the beats tools/magu_anims.py keeps");
        String fx = Files.readString(Path.of(SRC + "client/magu/MaguFx.java"));
        Check.that(fx.contains("poolPlaces(") && fx.contains("NO_GROUND"), "the client looks the ground up for the pools and the bursts");
    }

    /** The lump of magma the clash's sparks are made of: drawn exactly as it always was. */
    static void shared() {
        double[] now = {0, 0, 0};
        MaguArt.lump((xyz, argb) -> {
            now[0]++;
            for (double v : xyz) {
                now[1] += v;
            }
            for (int c : argb) {
                now[2] += (c >>> 24) + (c & 0xFF);
            }
        }, 1.0, 2.0, 9.0, 0.6, 0.1, 0.4, 0.2, 1.5, 0.7, 0.9, 3.0, 21);
        Check.that(now[0] == LUMP[0] && Math.abs(now[1] - LUMP[1]) < 1.0E-2 && Math.abs(now[2] - LUMP[2]) <= 4.0,
            "the shared lump is as it was (" + now[0] + ", " + now[1] + ", " + now[2] + ")");
    }

    /** {quads, the sum of its points, the sum of its colours' alpha and blue}. */
    static final double[] LUMP = {250.0, 11735.031605297125, 248952.0};

    /** One sound a blow; the shared explosion keeps its recording; the great ones play the fruit's own. */
    static void sounds() throws Exception {
        String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        for (String event : new String[] {MaguSounds.BUBBLE, MaguSounds.WHOOSH, MaguSounds.FLOW, MaguSounds.BURST, MaguSounds.BOOM, MaguSounds.SIZZLE}) {
            Check.that(entry(json, event).contains("\"hexhaki:piece/owner/"), event + ": its recording");
        }
        for (String event : new String[] {MaguSounds.FLING, MaguSounds.ERUPT, MaguSounds.BLAST, MaguSounds.ROAR}) {
            Check.that(entry(json, event).contains("\"hexhaki:piece/magu/"), event + ": the fruit's own");
        }
        String moves = Files.readString(Path.of(SRC + "server/MaguMoves.java"));
        Check.that(!moves.contains("MaguSounds.BOOM"), "no shared explosion among the fruit's own");
        for (String file : new String[] {"server/Dreadfall.java", "server/WarlordMoves.java", "npc/RedDragon.java"}) {
            Check.that(Files.readString(Path.of(SRC + file)).contains("MaguSounds.BOOM"), file + " keeps it");
        }
    }

    static String entry(String json, String event) {
        return json.substring(json.indexOf("\"" + event + "\": {")).split("\n  }")[0];
    }

    interface Draw {
        void draw(FireMesh.Sink sink);
    }

    /** {quads, the summed alpha of every corner, the lowest y drawn, the highest, the least z, the most z}. */
    static double[] drawn(Draw draw) {
        double[] out = {0, 0, Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE};
        draw.draw((xyz, argb) -> {
            out[0]++;
            for (int k = 0; k < 4; k++) {
                Check.that(Double.isFinite(xyz[k * 3] + xyz[k * 3 + 1] + xyz[k * 3 + 2]), "every point is somewhere");
                out[1] += (argb[k] >>> 24) / 255.0;
                if ((argb[k] >>> 24) > 24) {
                    out[2] = Math.min(out[2], xyz[k * 3 + 1]);
                    out[3] = Math.max(out[3], xyz[k * 3 + 1]);
                    out[4] = Math.min(out[4], xyz[k * 3 + 2]);
                    out[5] = Math.max(out[5], xyz[k * 3 + 2]);
                }
            }
        });
        return out;
    }
}
