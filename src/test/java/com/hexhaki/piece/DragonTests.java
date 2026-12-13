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

import com.hexhaki.piece.dragon.DragonForm;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * 2.7.0: the Uo Uo no Mi's dragon, as the built jar carries it (the owner's model, tools/dragon_mesh.py) and dragon/DragonForm poses and
 * places it: the owner's "at least 6 times bigger than the player", the claws never under the player's feet in the hover, and no jump
 * anywhere (the transformation into the hover, the hover's loop, the flight blend, the hover into the way back), the dragon growing
 * out of the player's chest and shrinking back into it, and facing Minecraft's way.
 */
public final class DragonTests {
    static DragonModel model;
    static DragonForm.Shape shape;

    /**
     * 2.7.5 (the owner: "the keys HUD a ton of them say No slot"): the panel and the log ask for a move's key by its ability, which is
     * its default slot ({@code FruitMove.slot}, as the original's FruitHud reads it), never its place in the list. Every Uo move with a
     * quick slot sits on it in the original's default layout (in each form), the form's moves on slots of their own; M1 has none.
     */
    static void keys() {
        java.util.List<java.util.List<com.hexhaki.fruit.FruitMove>> forms = java.util.List.of(com.hexhaki.piece.server.UoKit.HUMAN,
            com.hexhaki.piece.server.UoKit.DRAGON);
        boolean outOfOrder = false;
        for (java.util.List<com.hexhaki.fruit.FruitMove> moves : forms) {
            int[] layout = com.hexhaki.binds.Binds.defaults(com.hexhaki.fruit.Fruit.UO, moves);
            java.util.Set<Integer> taken = new java.util.HashSet<>();
            for (int i = 0; i < moves.size(); i++) {
                com.hexhaki.fruit.FruitMove move = moves.get(i);
                int slot = move.slot();
                if (move.key().startsWith("[LMB")) {
                    Check.that(slot < 0, move.name() + " is on M1, no quick slot");
                    continue;
                }
                Check.that(slot >= 0 && slot < 9 && layout[slot] == slot, move.name() + " is on its quick slot " + move.key());
                Check.that(taken.add(slot), move.name() + " has a slot of its own");
                outOfOrder |= slot != i;
            }
        }
        Check.that(outOfOrder, "the moves are listed out of slot order (the case the HUD got wrong)");
    }

    /**
     * 2.9.6: the Light fruit's Z (the body gone as light): its head, its ribbon, a reflection, its flashes and the streaks seen from inside
     * it are finite and, all at once with two reflections showing, well within a phone's budget, every tick of their lives.
     */
    static void lightTravel() {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        double[] pts = new double[16 * 3];
        for (int i = 0; i < 16; i++) {
            pts[i * 3] = 2.0 - i * 3.0;
            pts[i * 3 + 1] = i < 6 ? 1.0 + i * 0.6 : 4.6 - (i - 6) * 0.6;
            pts[i * 3 + 2] = 8.0 + i * 0.5;
        }
        for (int age = 0; age <= 12; age++) {
            count[0] = 0;
            com.hexhaki.piece.pika.LightArt.ribbon(sink, pts, 16, 0.8, 1.0);
            com.hexhaki.piece.pika.LightArt.head(sink, pts[0], pts[1], pts[2], 1, 0, 0, age, 3);
            com.hexhaki.piece.pika.LightArt.reflect(sink, -4.0, 0.1, 9.0, 0, 1, 0, 1.0, age, 5);
            com.hexhaki.piece.pika.LightArt.reflect(sink, -20.0, 5.0, 16.0, 1, 0, 0, 1.0, age * 0.5, 6);
            com.hexhaki.piece.pika.LightArt.flare(sink, -40.0, 1.0, 20.0, 1.6, age, 7);
            com.hexhaki.piece.pika.LightArt.rush(sink, 0, 0, 1, age, 8);
            com.hexhaki.piece.pika.LightArt.star(sink, 0, 0, 0.1, 2.0, 0, 1.0); // at the eye: nothing (never round the eye)
            Check.that(finite[0], "the light's travel is finite at " + age);
            Check.that(count[0] > 200 && count[0] < 8000, "the light's travel fits a phone's budget at " + age + " (" + count[0] + " quads)");
        }
        Check.that(com.hexhaki.piece.server.PikaMoves.LIGHT_SPEED < 10.0, "the light goes under the server's movement check (10 blocks a tick)");
    }

    /**
     * 3.1.1: the Gura fruit's quakes (gura/GuraArt) fit a phone's budget at every moment, all of a move's pieces at once (a full Kaishin:
     * the crack, the shock, five craters; Kabutowari's landing; Shima Yurashi held with its two cracks and let go; the rift; the tsunami;
     * the bubble near the eye), every vertex finite; the leap and the dash go under the server's movement check.
     */
    static void guraQuakes() {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        double speed = com.hexhaki.piece.server.GuraMoves.SHOCK_SPEED;
        double[] heights = new double[40];
        for (int age = 0; age <= 64; age += 2) {
            count[0] = 0;
            com.hexhaki.piece.gura.GuraArt.crack(sink, 0.3, -0.2, 1.6, 0, 0, 1, 5.0, age, 7);
            com.hexhaki.piece.gura.GuraArt.shock(sink, 0.3, -0.2, 1.0, 0, 0, 1, 40.0, 0.48, 1.0, speed, age, 5);
            for (int k = 0; k < 5; k++) {
                com.hexhaki.piece.gura.GuraArt.quake(sink, 0.3, -1.6, 6.0 + 7.0 * k, 4.5, 0.8, age - k * 2.3, 20 + k);
            }
            com.hexhaki.piece.gura.GuraArt.bubble(sink, 0.4, -0.4, 1.0, 0.22, age, 3);
            Check.that(finite[0], "Kaishin is finite at " + age);
            Check.that(count[0] < 16000, "a full Kaishin fits a phone's budget at " + age + " (" + count[0] + " quads)");
            count[0] = 0;
            com.hexhaki.piece.gura.GuraArt.crack(sink, 0, 0.7, 4.0, 0, 0, -1, 2.4, age, 12);
            com.hexhaki.piece.gura.GuraArt.quake(sink, 0, -1.6, 4.0, 7.0, 1.0, age, 13);
            com.hexhaki.piece.gura.GuraArt.shake(sink, 0, -1.6, 0, com.hexhaki.piece.server.GuraMoves.SHAKE_RADIUS, age, 10, 6);
            com.hexhaki.piece.gura.GuraArt.crack(sink, 1.3, 0, 0.3, 1, 0, 0, 1.7, Math.min(age, 7.5), 8);
            com.hexhaki.piece.gura.GuraArt.crack(sink, -1.3, 0, 0.3, -1, 0, 0, 1.7, Math.min(age, 7.5), 9);
            com.hexhaki.piece.gura.GuraArt.tilt(sink, 0, -1.6, 0, com.hexhaki.piece.server.GuraMoves.SHAKE_RADIUS, 1.0, speed, age, 6);
            com.hexhaki.piece.gura.GuraArt.rift(sink, 0, -1.6, 1.4, 0, 1, com.hexhaki.piece.server.GuraMoves.RIFT_LENGTH,
                com.hexhaki.piece.server.GuraMoves.RIFT_STEP, heights, age, 8);
            for (int side = -1; side <= 1; side += 2) {
                com.hexhaki.piece.gura.GuraArt.tsunami(sink, -side * com.hexhaki.piece.server.GuraMoves.TSUNAMI_SIDE, -1.6,
                    com.hexhaki.piece.server.GuraMoves.TSUNAMI_AHEAD, side * com.hexhaki.piece.server.GuraMoves.TSUNAMI_SPEED, 0,
                    com.hexhaki.piece.server.GuraMoves.TSUNAMI_LENGTH, com.hexhaki.piece.server.GuraMoves.TSUNAMI_HEIGHT,
                    com.hexhaki.piece.server.GuraMoves.TSUNAMI_LIFE, com.hexhaki.piece.server.GuraMoves.TSUNAMI_RISE,
                    com.hexhaki.piece.server.GuraMoves.TSUNAMI_RISE, age, 11 + side);
            }
            com.hexhaki.piece.gura.GuraArt.tremor(sink, 2, -1.6, 2, 6.0, age, 4);
            Check.that(finite[0], "the ground's quakes are finite at " + age);
            Check.that(count[0] < 16000, "every ground quake at once fits a phone's budget at " + age + " (" + count[0] + " quads)");
        }
        Check.that(com.hexhaki.piece.server.GuraMoves.SHOCK_SPEED * 2 < 10.0 && com.hexhaki.piece.server.GuraMoves.TSUNAMI_SPEED < 10.0,
            "the Gura fruit's own moves go under the server's movement check (10 blocks a tick)");
    }

    /**
     * 3.1.6: the Gura ultimate fits a phone's budget at every moment: its wave over the cone at the longest reach (with Ryou on), the
     * air's crack, the shock, the five fissures and the craters, the bubble at its biggest, under 16,000 see-through quads; the heaving
     * ground's blocks drawn at once stay near {@link com.hexhaki.piece.gura.Heave#MOST_DRAWN} whatever the reach (and are cut there);
     * every plate rests before and after its life and moves within bounds; no tap (a full charge only), five minutes to recover.
     */
    static void guraUltimate() {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        double reach = com.hexhaki.piece.gura.Heave.REACH * 1.6;
        double speed = com.hexhaki.piece.gura.Heave.WAVE;
        double[] heights = new double[80];
        for (int age = 0; age <= 90; age += 2) {
            count[0] = 0;
            com.hexhaki.piece.gura.GuraArt.heave(sink, 0, -1.62, 0, 0, 1, com.hexhaki.piece.gura.Heave.CONE, reach, speed, age, 9);
            com.hexhaki.piece.gura.GuraArt.crack(sink, 0.3, -0.2, 1.6, 0, 0, 1, 3.2, age, 7);
            com.hexhaki.piece.gura.GuraArt.shock(sink, 0.3, -0.2, 1.0, 0, 0, 1, reach, 0.7, 1.0, com.hexhaki.piece.server.GuraMoves.SHOCK_SPEED,
                age, 5);
            for (int k = -2; k <= 2; k++) {
                double a = Math.toRadians(com.hexhaki.piece.gura.Heave.CONE * 0.4 * k);
                com.hexhaki.piece.gura.GuraArt.rift(sink, Math.sin(a) * 3.0, -1.6, Math.cos(a) * 3.0, Math.sin(a), Math.cos(a), reach * 0.9,
                    com.hexhaki.piece.server.GuraMoves.RIFT_STEP, heights, 0.55, age, 30 + k);
            }
            for (int k = 0; k < 4; k++) {
                double d = 8.0 + reach / 4.0 * k;
                com.hexhaki.piece.gura.GuraArt.quake(sink, 0.3, -1.6, d, 2.4 * 1.3 * 1.4, 0.9, age - d / speed, 40 + k);
            }
            com.hexhaki.piece.gura.GuraArt.bubble(sink, 0.6, -0.1, 1.2, 1.05, age, 3);
            Check.that(finite[0], "the ultimate is finite at " + age);
            Check.that(count[0] < 16000, "the ultimate fits a phone's budget at " + age + " (" + count[0] + " quads)");
        }
        for (double r : new double[] {com.hexhaki.piece.gura.Heave.REACH, reach}) {
            java.util.List<com.hexhaki.piece.gura.Heave.Plate> plates = com.hexhaki.piece.gura.Heave.plates(0.5, 0.5, 0.3, 1.0,
                com.hexhaki.piece.gura.Heave.CONE, r, speed, 77);
            Check.that(plates.size() > 40, "the ultimate breaks the ground into many squares (" + plates.size() + " at reach " + r + ")");
            int most = 0;
            for (double t = 0; t < r / speed + com.hexhaki.piece.gura.Heave.LIFE + 4; t += 0.5) {
                most = Math.max(most, com.hexhaki.piece.gura.Heave.drawn(plates, t));
            }
            Check.that(most <= com.hexhaki.piece.gura.Heave.MOST_DRAWN * 1.5, "the heaving blocks stay near the budget at reach " + r
                + " (" + most + " at most)");
            for (com.hexhaki.piece.gura.Heave.Plate p : plates) {
                Check.that(com.hexhaki.piece.gura.Heave.lift(p, p.delay() - 0.5) == 0.0
                    && com.hexhaki.piece.gura.Heave.lift(p, p.delay() + com.hexhaki.piece.gura.Heave.LIFE + 0.1) == 0.0
                    && com.hexhaki.piece.gura.Heave.tip(p, p.delay() + com.hexhaki.piece.gura.Heave.LIFE + 0.1) == 0.0,
                    "a plate rests before the wave and after its life");
                for (double u = 0; u < com.hexhaki.piece.gura.Heave.LIFE; u += 1.0) {
                    double h = com.hexhaki.piece.gura.Heave.lift(p, p.delay() + u);
                    double tip = com.hexhaki.piece.gura.Heave.tip(p, p.delay() + u);
                    Check.that(Double.isFinite(h) && Math.abs(h) <= 1.5 && Math.abs(tip) < Math.toRadians(23.0), "a plate moves within bounds");
                }
            }
        }
        Check.that(com.hexhaki.piece.server.GuraUltimate.COOLDOWN == 6000 && com.hexhaki.piece.server.GuraUltimate.FULL >= 40,
            "the ultimate needs a full charge and takes five minutes to recover");
        // 3.1.8: the Conqueror's lightning out of a blast is the release's own bolts, short-lived, within a phone's budget
        int[] bq = {0};
        com.hexhaki.piece.haki.BoltMesh.Sink boltSink = (glow, xyz, argb) -> bq[0]++;
        java.util.List<com.hexhaki.piece.haki.Bolt> blast = com.hexhaki.piece.haki.ConquerorStorm.blast(9.0, 14, -0.5, 21L, 1.35);
        int blastMost = 0;
        float widest = 0;
        float leaving = 0;
        for (com.hexhaki.piece.haki.Bolt b : blast) {
            Check.that(b.duration <= 16, "a blast's bolt snaps quickly (" + b.duration + " ticks)");
            for (float w : b.widths) {
                widest = Math.max(widest, w);
            }
            leaving = Math.max(leaving, b.widths[0]);
        }
        for (double age = 0; age < 20; age += 1) {
            bq[0] = 0;
            for (com.hexhaki.piece.haki.Bolt b : blast) {
                com.hexhaki.piece.haki.BoltMesh.build(b, com.hexhaki.piece.haki.BoltMesh.Frame.at(0, -1.6, -10), age, 0.002, boltSink);
            }
            blastMost = Math.max(blastMost, bq[0]);
        }
        // 3.6.0 (the owner: "more croocked"): a kink every three blocks or so costs a quarter more than the old long runs (was < 1600)
        Check.that(blastMost < 2200, "the biggest blast's lightning fits (" + blastMost + " quads)");
        // 3.2.5 (the owner: "The lightning is to be exactly the same as the one in Conqueror's Haki release"): a release bolt cut short:
        // as thin where it leaves the blast as the release's leaves the player (WIDEST x 0.12 x 1.35), never wider than the release's
        // widest (WIDEST x 1.35), and it swells as it goes (to over a quarter of WIDEST); 3.6.0 (the owner: "JESUS WHY IS THE LIGHTNING SO
        // THICK"): WIDEST 0.9 blocks (was 3.6), the release's and every blast's together
        double most = com.hexhaki.piece.haki.ConquerorStorm.WIDEST;
        Check.that(most <= 1.0, "the one Haki lightning is never the fat ribbons again (" + most + " blocks at its widest)");
        Check.that(leaving < most * 0.12 * 1.35 * 1.3, "a blast's bolts leave it as thin as the release's leave the player (" + leaving + " blocks)");
        Check.that(widest > most * 0.28 && widest <= most * 1.35 + 0.01, "a blast's bolts swell as the release's do (" + widest + " blocks)");
        // 3.1.8: the ground bent (Heave.bend); 3.2.2: in the cone (the owner: "in a cone ... you made a sphere, like a circle"): a trench
        // deepening forward with heaved sides, squares lifted and sunk, nothing behind the feet or out past the cone's sides
        for (double length : new double[] {com.hexhaki.piece.gura.Heave.REACH, com.hexhaki.piece.gura.Heave.BEND_MOST}) {
            int deepest = 0;
            int highest = 0;
            int up = 0;
            int down = 0;
            int moved = 0;
            boolean outside = false;
            double deepAt = 0.0;
            for (int x = -70; x <= 70; x++) {
                for (int z = -70; z <= 70; z++) {
                    int o = com.hexhaki.piece.gura.Heave.bend(z + 0.5, x + 0.5, x, z, length, com.hexhaki.piece.gura.Heave.CONE, 5);
                    if (o < deepest) {
                        deepAt = z + 0.5;
                    }
                    double off = Math.toDegrees(Math.atan2(Math.abs(x + 0.5), z + 0.5));
                    outside |= o != 0 && (z + 0.5 <= 0.0 || off > com.hexhaki.piece.gura.Heave.CONE + 14.0);
                    deepest = Math.min(deepest, o);
                    highest = Math.max(highest, o);
                    up += o > 0 ? 1 : 0;
                    down += o < 0 ? 1 : 0;
                    moved += o != 0 ? 1 : 0;
                    outside |= o != 0 && (z + 0.5 < -6.0 || Math.hypot(x + 0.5, z + 0.5) > length + 8.0);
                }
            }
            Check.that(deepest <= -4 && deepest >= -com.hexhaki.piece.gura.Heave.SINK_MOST && highest >= 2
                && highest <= com.hexhaki.piece.gura.Heave.LIFT_MOST, "the ground sinks into a trench and its sides heave up at " + length + " ("
                + deepest + " to " + highest + ")");
            Check.that(deepAt > length * 0.3, "the trench is deepest out in the cone at " + length + " (" + deepAt + " blocks ahead)");
            Check.that(up > 100 && down > 400, "parts of the ground lift and parts sink at " + length + " (" + up + " up, " + down + " down)");
            Check.that(!outside && moved < 4200, "the bent ground stays in the cone at " + length + " (" + moved + " columns)");
        }
    }

    /**
     * 3.1.3: the Magma fruit's effects (magu/MaguArt) fit a phone's budget: a giant fist flying near the eye with its burst, the burning
     * ground, three meteors, the hound, two geysers, the stream, the spike and the swelling fist all at once stay under 16,000 quads,
     * every vertex finite.
     */
    static void maguMagma() {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        double[] stream = new double[14 * 3];
        for (int i = 0; i < 14; i++) {
            stream[i * 3] = 2.0;
            stream[i * 3 + 1] = -1.6;
            stream[i * 3 + 2] = 3.0 + i * 1.6;
        }
        for (int age = 0; age <= 60; age += 3) {
            // Dai Funka at a full charge: the giant fist near the eye, its blast, the burning ground round it
            count[0] = 0;
            com.hexhaki.piece.magu.MaguArt.fist(sink, 0.4, -0.2, 3.0 + age * 1.7, 0, 0, 1, 2.2, age, 7);
            com.hexhaki.piece.magu.MaguArt.burst(sink, 0, -1.0, 12.0, 8.0, 1.0, age, 9);
            com.hexhaki.piece.magu.MaguArt.pool(sink, 0, -1.6, 10.0, 4.5, age, 160, 4);
            for (int k = 0; k < 4; k++) {
                com.hexhaki.piece.magu.MaguArt.pool(sink, -5 + 3 * k, -1.6, 13.0, 2.4, age, 120, 5 + k);
            }
            com.hexhaki.piece.magu.MaguArt.swell(sink, 0.4, -0.4, 1.0, 0.22, age, 3);
            check(count[0], finite[0], "Dai Funka", age);
            // Ryusei Kazan: three meteors falling, three bursting, the ground burning where six fell, the fist up in the sky
            count[0] = 0;
            for (int k = 0; k < 3; k++) {
                com.hexhaki.piece.magu.MaguArt.meteor(sink, -6 + 6 * k, 10.0 - (age % 12), 18.0, 0, -2.2, 0, 0.9, age, 20 + k);
                com.hexhaki.piece.magu.MaguArt.burst(sink, -5 + 5 * k, -1.2, 14.0 + k, 2.8, 0.35, (age + k * 4) % 40, 30 + k);
            }
            for (int k = 0; k < 6; k++) {
                com.hexhaki.piece.magu.MaguArt.pool(sink, -6 + 2.4 * k, -1.6, 12.0 + (k % 2) * 4, 1.6, age, 60, 40 + k);
            }
            com.hexhaki.piece.magu.MaguArt.meteor(sink, 0, 4.0 + age, 1.0, 0, 2.6, 0, 0.6, age, 50);
            check(count[0], finite[0], "Ryusei Kazan", age);
            // Inugami Guren, Magma Flow and Meigo near each other
            count[0] = 0;
            com.hexhaki.piece.magu.MaguArt.hound(sink, 0, 0.4, 6.0 + age * 0.4, 0, -0.2, 1, com.hexhaki.piece.server.MaguMoves.HOUND_SCALE, age, 11);
            com.hexhaki.piece.magu.MaguArt.stream(sink, stream, 14, age, 6);
            com.hexhaki.piece.magu.MaguArt.pierce(sink, 0, -0.4, 3.0, 0, 0, 1, 1.0, age % 16, 8);
            check(count[0], finite[0], "the hound, the stream and Meigo", age);
            // Bakuretsu Kazan: the boiling ground round the eye and the six geysers alive at once (one every 5 ticks, 28 ticks each)
            count[0] = 0;
            com.hexhaki.piece.magu.MaguArt.pool(sink, 0, -1.6, 0.0, com.hexhaki.piece.server.MaguMoves.ERUPT_RADIUS, age, 100, 12);
            for (int k = 0; k < 6; k++) {
                double ga = k * 1.05;
                com.hexhaki.piece.magu.MaguArt.geyser(sink, Math.cos(ga) * 5.0, -1.6, Math.sin(ga) * 5.0 + 2.0, com.hexhaki.piece.server.MaguMoves.GEYSER_HEIGHT,
                    (age + k * 5) % 28, 3 + k);
            }
            check(count[0], finite[0], "Bakuretsu Kazan", age);
        }
    }

    /**
     * 3.1.9: the Ice fruit's drawn ice (hie/HieArt, the smooth glassy look) fits a phone's budget at every moment: Partisan's eight spears
     * round the eye and eight flying with their trails and bursts; the pheasant close by with its big burst; the Ice Ball's orb, its mist
     * and its breaking; Ice Age's mist row; a saber cut, the ice fist and the body of ice scattering; every vertex finite.
     */
    /**
     * 3.3.4: the Noro fruit's photons at their busiest stay within a phone's budget: the beam its whole length off the mirror, a fan of
     * seven bursts, twenty slowed bodies, the dome, releases; and the mirror bounces a way back as a mirror does.
     */
    static void noroPhotons() {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        for (int age = 0; age <= 40; age += 4) {
            count[0] = 0;
            com.hexhaki.piece.noro.NoroArt.beam(sink, 0, -0.4, 0.7, 0, -0.4, com.hexhaki.piece.server.NoroMoves.BEAM_RANGE, age);
            for (int k = 0; k < 7; k++) {
                com.hexhaki.piece.noro.NoroArt.shot(sink, -3 + k, 0, 4 + age, 0, 0, 1, age);
                com.hexhaki.piece.noro.NoroArt.pop(sink, -3 + k, 0, 20, age % 10, true);
            }
            for (int b = 0; b < 20; b++) {
                com.hexhaki.piece.noro.NoroArt.aura(sink, -10 + b, 0, 12, 0.6, 1.9, age, 1.0);
            }
            com.hexhaki.piece.noro.NoroArt.dome(sink, 0, -1.6, 0, com.hexhaki.piece.server.NoroMoves.FIELD_RADIUS, age, 160);
            com.hexhaki.piece.noro.NoroArt.mirror(sink, 0, 0, 2.2, new com.hexhaki.piece.noro.NoroMirror(0, 0, 2.2, 0, 0, -1), age, 100);
            for (int r = 0; r < 4; r++) {
                com.hexhaki.piece.noro.NoroArt.release(sink, -4 + r * 2, 0, 10, 1.0, (age + r * 3) % 18);
            }
            check(count[0], finite[0], "Noro photons", age);
        }
        com.hexhaki.piece.noro.NoroMirror m = new com.hexhaki.piece.noro.NoroMirror(0, 0, 5, 0, 0, -1);
        double t = m.hit(0, 0, 0, 0, 0, 1, 20);
        Check.that(Math.abs(t - 5) < 1.0E-9, "the mirror is met where it stands (" + t + ")");
        Check.that(m.hit(3, 0, 0, 0, 0, 1, 20) < 0, "a way past the mirror's edge misses it");
        double[] d = {0.3, 0, 0.95};
        m.reflect(d);
        Check.that(Math.abs(d[2] + 0.95) < 1.0E-9 && Math.abs(d[0] - 0.3) < 1.0E-9, "the mirror turns a way back as a mirror does");
    }

    /**
     * 3.3.5: the Supa fruit's cuts in the air (supa/SupaArt) under the budget at every moment (a crowd of slashes, Xs, sparks, glances,
     * wakes and a spin at once), finite; the katana steel's reshape (supa/SupaBlades.Shape) keeps the spine where it is, widens the edge
     * out, and tools/supa_view.py draws the arm blade by the very same numbers.
     */
    /**
     * 3.3.6: the Horo fruit's ghosts at their busiest stay within a phone's budget: everything one user can have on screen at once (a
     * stream of five Negative Hollows, gloom over eight bodies, Ghost Network's watchers, an astral spirit's light, and either the four
     * Mini Hollows clinging and the Toku Hollow drifting, or their bursts: a burst takes its ghost's place); every vertex finite; the
     * Minis cling round a body and the watchers spread out from their user.
     */
    static void horoGhosts() {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        float[][] pose = new float[8][8];
        double[] out = new double[6];
        for (int age = 0; age <= 40; age += 4) {
            count[0] = 0;
            for (int k = 0; k < com.hexhaki.piece.server.HoroMoves.STREAM_MOST; k++) {
                com.hexhaki.piece.horo.HoroArt.ghost(sink, -2 + k, 0, 3 + k, 0, 0, 1, com.hexhaki.piece.server.HoroMoves.GHOST_SIZE,
                    com.hexhaki.piece.horo.HoroArt.NEGATIVE, age, 1.0, k);
            }
            int ghosts = count[0];
            for (int k = 0; k < 4; k++) {
                com.hexhaki.piece.horo.HoroArt.cling(k, age, 0.6, 1.8, out);
                com.hexhaki.piece.horo.HoroArt.ghost(sink, out[0], out[1] - 1.6, 6 + out[2], out[3], out[4], out[5], 0.32,
                    com.hexhaki.piece.horo.HoroArt.MINI, age, 1.0, k);
            }
            com.hexhaki.piece.horo.HoroArt.ghost(sink, 0, 0.6, 5, 0, 0, 1, com.hexhaki.piece.server.HoroMoves.TOKU_SIZE,
                com.hexhaki.piece.horo.HoroArt.TOKU, age, 1.0, 9);
            int whole = count[0] - ghosts;
            count[0] = ghosts;
            com.hexhaki.piece.horo.HoroArt.burst(sink, 0, 0, 12, com.hexhaki.piece.server.HoroMoves.TOKU_RADIUS, age % 30, 3);
            for (int k = 0; k < 4; k++) {
                com.hexhaki.piece.horo.HoroArt.burst(sink, -3 + 2 * k, 0, 8, 1.0, (age + 3 * k) % 16, k);
            }
            count[0] = Math.max(count[0], ghosts + whole);
            for (int b = 0; b < 8; b++) {
                com.hexhaki.piece.horo.HoroArt.gloom(sink, -8 + 2 * b, 0.3, 10, 0.6, 1.8, age, 1.0);
            }
            for (int k = 0; k < com.hexhaki.piece.horo.HoroArt.WATCHERS; k++) {
                com.hexhaki.piece.horo.HoroArt.watch(k, age, out);
                com.hexhaki.piece.horo.HoroArt.ghost(sink, out[0], out[1] - 1.6, out[2], out[3], out[4], out[5],
                    com.hexhaki.piece.horo.HoroArt.WATCHER_SIZE, com.hexhaki.piece.horo.HoroArt.MINI, age, 0.9, k);
            }
            com.hexhaki.piece.horo.AstralArt.floating(age, 10, 20, pose);
            com.hexhaki.piece.horo.AstralArt.spirit(null, sink, pose, new com.hexhaki.piece.style.StyleShow.Place(2, -1.2, 4, 0.3), 1.0);
            check(count[0], finite[0], "Horo ghosts", age);
        }
        for (int k = 0; k < 4; k++) {
            com.hexhaki.piece.horo.HoroArt.cling(k, 30, 0.6, 1.8, out);
            double r = Math.hypot(out[0], out[2]);
            Check.that(r > 0.3 && r < 0.9 && out[1] > 0.5 && out[1] < 1.8, "a Mini Hollow clings round the body (" + r + ", " + out[1] + ")");
        }
        com.hexhaki.piece.horo.HoroArt.watch(0, 0, out);
        double near = Math.hypot(out[0], out[2]);
        com.hexhaki.piece.horo.HoroArt.watch(0, 40, out);
        Check.that(Math.hypot(out[0], out[2]) > near + 1.5, "Ghost Network's watchers spread out from their user");
        // the spirit's skin: only the faces turned to the eye (a see-through body shows one skin, not its far side through its near
        // one): seen from in front and from behind, at most about half of its 112 faces (56 boxes' faces, inner and outer layer) each
        // time, every one of them turned to the eye
        int[] faces = {0};
        boolean[] toward = {true};
        com.hexhaki.piece.horo.AstralArt.Skin skin = (xyz, uv, argb, nx, ny, nz) -> {
            faces[0]++;
            toward[0] &= nx * (xyz[0] + xyz[6]) + ny * (xyz[1] + xyz[7]) + nz * (xyz[2] + xyz[8]) <= 0.0;
        };
        com.hexhaki.piece.horo.AstralArt.asleep(pose);
        com.hexhaki.piece.horo.AstralArt.spirit(skin, null, pose, new com.hexhaki.piece.style.StyleShow.Place(0, -1, 4, 0), 1.0);
        int behind = faces[0];
        faces[0] = 0;
        com.hexhaki.piece.horo.AstralArt.spirit(skin, null, pose, new com.hexhaki.piece.style.StyleShow.Place(0, -1, -4, 0), 1.0);
        Check.that(toward[0] && behind > 30 && faces[0] > 30 && behind <= 60 && faces[0] <= 60,
            "the spirit shows only the faces turned to the eye (" + behind + " from behind, " + faces[0] + " from in front)");
    }

    /**
     * 3.3.7: the Ito fruit's strings at their busiest stay within a phone's budget: everything one user can have on screen at once (the
     * Birdcage round them, a burst of bullets, a lash, Overheat, Parasite, the web, hits, a sky step, stitches, the knight's light, and
     * the Awakening: 3.5.0 the string ground and spikes bare or the tentacles coated, one key), coated and not; every vertex finite; the cage closes from the owner's 40 to 10 over 45 seconds; a
     * string ends in a point (the owner: "sharper in the end too not just square ends").
     */
    static void itoStrings() {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        for (int coat = 0; coat < 2; coat++) {
            boolean c = coat == 1;
            for (int age = 0; age <= 40; age += 4) {
                count[0] = 0;
                // 3.4.2: one user holds one charge at a time: the Birdcage's stream (no cage of theirs stands while it pours) and
                // Overheat's knot (no beam of theirs flies while it winds), or else the cage (spreading, then closing taut) and a beam
                boolean held = (age / 4) % 2 == 1;
                double close = Math.max(0, age - 20) * 2.5;
                if (held) {
                    com.hexhaki.piece.ito.ItoArt.stream(sink, -0.36, 0.7, 0.1, 0, 38.4, 0, 40, age, c, 3);
                    com.hexhaki.piece.ito.ItoArt.knot(sink, -0.36, -0.25, 0.95, 0, 0, 1, Math.min(1.0, age / 40.0), age, c, 3);
                } else {
                    com.hexhaki.piece.ito.ItoArt.cage(sink, 0, -1.6, 0, com.hexhaki.piece.server.ItoMoves.cageRadius(40, close, 100),
                        Math.min(1.0, age / 20.0), Math.min(1.0, close / 100.0), 1.0, c);
                    com.hexhaki.piece.ito.ItoArt.beam(sink, -0.36, -0.25, 1.0, 0, 0, 1, 40, 1.0, age % 20, 8, c, 3);
                }
                if (!c) {
                    // 3.5.0: the Awakening is one key: the string ground and its spikes bare, the tentacles with Armament (below)
                    com.hexhaki.piece.ito.ItoArt.stringGround(sink, 0, -1.6, 0, com.hexhaki.piece.ito.ItoAwaken.FIELD_RADIUS,
                        com.hexhaki.piece.ito.ItoArt.FIELD_RAYS, com.hexhaki.piece.ito.ItoArt.FIELD_RINGS, null, age + 20,
                        com.hexhaki.piece.ito.ItoAwaken.FIELD_TICKS, c);
                    for (int k = 0; k < 6; k++) {
                        com.hexhaki.piece.ito.ItoArt.spike(sink, -5 + 2 * k, -1.6, 6, com.hexhaki.piece.ito.ItoAwaken.SPIKE_HEIGHT, (age + k * 3) % 16, c, k);
                    }
                }
                for (int k = 0; k < 6; k++) {
                    com.hexhaki.piece.ito.ItoArt.bullet(sink, -0.3, -0.3, 1 + 2.4 * ((age + k * 4) % 16), 0, 0, 1, age, c);
                }
                com.hexhaki.piece.ito.ItoArt.lash(sink, -0.36, -0.45, 0.35, 0, 1, 4.5, age % 2, age % 8, c);
                com.hexhaki.piece.ito.ItoArt.scatter(sink, 0, -0.2, 41, 7.6, true, age % 18, c, 3, false);
                com.hexhaki.piece.ito.ItoArt.scatter(sink, 2, -0.6, 5, 6.3, false, age % 18, c, 4, false);
                com.hexhaki.piece.ito.ItoArt.goshiki(sink, -0.36, 0.8, 0.5, 0, -1.6, 0, 0, 1, 22, age, 44, c, 5);
                com.hexhaki.piece.ito.ItoArt.woven(sink, 1.5, -1.6, 3, 1.8, age, c, 2);
                double[] at = {0, 0.2, 5, 0.3, -0.3, 5, -0.3, -0.3, 5, 0.15, -1.4, 5, -0.15, -1.4, 5};
                com.hexhaki.piece.ito.ItoArt.parasite(sink, -0.36, -0.45, 0.35, at, age, 1.0, c);
                com.hexhaki.piece.ito.ItoArt.web(sink, 0, -0.5, 2.2, 0, 0, 1, 2.4, age, 120, c, 1.0);
                if (c) {
                    // 3.5.0: the Haki Awakening: its string round the feet and three tentacles at once, one out of a tree
                    com.hexhaki.piece.ito.ItoArt.stringGround(sink, 0, -1.6, 0, 6.0, 8, 2, null, age + 20, 6000, c);
                    for (int k = 0; k < com.hexhaki.piece.ito.ItoAwaken.TENTACLES; k++) {
                        com.hexhaki.piece.ito.ItoArt.tentacle(sink, -6 + 6 * k, -1.6 + (k == 2 ? 5 : 0), 10, -6 + 6 * k, 6, 14, age, k == 2, k);
                    }
                }
                for (int k = 0; k < 4; k++) {
                    com.hexhaki.piece.ito.ItoArt.hit(sink, -2 + k, -0.4, 4, 0, 0, -1, 1.0, (age + k * 2) % 10, c, k);
                }
                // 3.5.2: a Sky Road runner holds one string at a time (a swing or the hang) with the one it let go fading, or climbs on
                // steps of string with none (one every 5 ticks, each showing 18); its feet's streak
                if ((age / 4) % 2 == 0) {
                    com.hexhaki.piece.ito.ItoArt.sky(sink, 1.4, -0.6, 2, 6, 16, 12, 0.8, (age % 8) / 8.0, true, c);
                    com.hexhaki.piece.ito.ItoArt.sky(sink, 0.4, -0.6, 2, 2, 15, -6, 0.3, 0.0, false, c);
                } else {
                    for (int k = 0; k < 4; k++) {
                        com.hexhaki.piece.ito.ItoArt.tread(sink, 0.5, -1.6 - k, 2 - 0.55 * k, 0.0, (age % 5) + 5 * k, c);
                    }
                }
                double[] feet = {0.7, -1.5, 2, 0.7, -1.5, 1.2, 0.7, -1.5, 0.4, 0.7, -1.5, -0.4, 0.7, -1.5, -1.2, 0.7, -1.5, -2.0, 0.7, -1.5, -2.8,
                    0.7, -1.5, -3.6};
                com.hexhaki.piece.ito.ItoArt.streak(sink, feet, 8, 0, 0, 0, 1.0, c);
                com.hexhaki.piece.ito.ItoArt.stitch(sink, 0, -0.6, 0, 1.8, age, 60, 9);
                check(count[0], finite[0], "Ito strings" + (c ? " (coated)" : ""), age);
            }
        }
        // 3.4.2 (the owner: "the longer you hold it the bigger it gets (max is the current size), when recasting it, the bird cage
        // slowly closes"): the hold sizes it up to 40, the recast shuts it, slowly at first
        Check.that(com.hexhaki.piece.server.ItoMoves.cageSize(0) == com.hexhaki.piece.server.ItoMoves.CAGE_LEAST
            && com.hexhaki.piece.server.ItoMoves.cageSize(1000) == 40.0 && com.hexhaki.piece.server.ItoMoves.cageSize(40) > 20.0
            && com.hexhaki.piece.server.ItoMoves.cageSize(40) < 30.0, "the Birdcage grows with the hold, at most 40");
        Check.that(com.hexhaki.piece.server.ItoMoves.cageRadius(40, 0, 100) == 40 && Math.abs(com.hexhaki.piece.server.ItoMoves.cageRadius(40, 100, 100)
            - com.hexhaki.piece.server.ItoMoves.CAGE_SHUT) < 1.0E-9 && 40 - com.hexhaki.piece.server.ItoMoves.cageRadius(40, 10, 100) < 1.5,
            "the Birdcage closes when recast, slowly at first, to its middle");
        Check.that(com.hexhaki.piece.server.ItoMoves.heatCharge(0) > 0.1 && com.hexhaki.piece.server.ItoMoves.heatCharge(1000) == 1.0,
            "Overheat: a tap still fires, the hold fills it");
        // a string's last stretch narrows to a point: its last quads' far corners meet on its line
        double[] last = new double[12];
        com.hexhaki.piece.dragon.FireMesh.Sink tip = (xyz, argb) -> System.arraycopy(xyz, 0, last, 0, 12);
        com.hexhaki.piece.ito.ItoArt.line(tip, 0, 0, 5, 0, 0, 9, 0.05, false, 1.0, 1.0, 1.0, 6);
        Check.that(Math.abs(last[3] - last[6]) < 1.0E-9 && Math.abs(last[4] - last[7]) < 1.0E-9 && Math.abs(last[5] - last[8]) < 1.0E-9,
            "a string ends in a point, not a square end");
        // 3.5.1: the tentacle is massive (a giant rope, not a lattice): its widest point well over a block across; and it never bursts
        // out under the user: toward them only while they are far, beside a near body otherwise
        double[] box = {Double.MAX_VALUE, -Double.MAX_VALUE};
        com.hexhaki.piece.dragon.FireMesh.Sink foot = (xyz, argb) -> {
            for (int v = 0; v < 4; v++) {
                if (xyz[v * 3 + 1] > -1.6 && xyz[v * 3 + 1] < 0.0) {
                    box[0] = Math.min(box[0], xyz[v * 3]);
                    box[1] = Math.max(box[1], xyz[v * 3]);
                }
            }
        };
        com.hexhaki.piece.ito.ItoArt.tentacle(foot, 0, -1.6, 10, 0, 6, 14, 20, false, 0);
        Check.that(box[1] - box[0] > 1.5, "the tentacle is massive at its foot: " + (box[1] - box[0]));
        double[] far = com.hexhaki.piece.ito.ItoAwaken.root(1, 0, 12, 1);
        double[] near = com.hexhaki.piece.ito.ItoAwaken.root(1, 0, 4, 1);
        Check.that(Math.abs(far[0] - com.hexhaki.piece.ito.ItoAwaken.GROUND_ROOT) < 1.0E-9 && Math.abs(far[1]) < 1.0E-9,
            "a far user's tentacle bursts out between them and the body");
        Check.that(Math.hypot(near[0] - 4, near[1]) >= com.hexhaki.piece.ito.ItoAwaken.GROUND_ROOT
            && Math.abs(Math.hypot(near[0], near[1]) - com.hexhaki.piece.ito.ItoAwaken.GROUND_ROOT) < 1.0E-9,
            "a near body's tentacle bursts out beside it, never under the user");
    }

    static void supaCuts() throws Exception {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        for (int age = 0; age <= 40; age += 4) {
            count[0] = 0;
            for (int k = 0; k < 6; k++) {
                com.hexhaki.piece.supa.SupaArt.slash(sink, -3 + k, 0, 4 + age * 0.5, 0, 0, 1, 0, 1.0 + 0.3 * k, age, k % 2);
                com.hexhaki.piece.supa.SupaArt.sparks(sink, -3 + k, 0, 8, 0, 0, -1, 1.0, age % 10, k);
                com.hexhaki.piece.supa.SupaArt.glance(sink, -3 + k, 0, 6, 0, -1, age % 8, k);
            }
            for (int k = 0; k < 3; k++) {
                com.hexhaki.piece.supa.SupaArt.cross(sink, -2 + 2 * k, 0, 6 + age * 0.4, 0, 0, 1, 1.6, age, 0);
                com.hexhaki.piece.supa.SupaArt.clawMarks(sink, -2 + 2 * k, 0, 3, 0, 1, k % 2, 1.6, age % 6, 0);
            }
            com.hexhaki.piece.supa.SupaArt.drillTrail(sink, 0, 0, -12, 0, 0, 0, age % 12, 0);
            com.hexhaki.piece.supa.SupaArt.daisyTrail(sink, 2, 0, -14, 2, 0, 0, age % 12, 0);
            com.hexhaki.piece.supa.SupaArt.spin(sink, 0, 0, 3, com.hexhaki.piece.server.SupaMoves.BREAK_REACH, age, 0);
            for (int m = 0; m < 80; m++) {
                com.hexhaki.piece.supa.SupaArt.mark(sink, m * 0.3, -1.6, 2, m * 0.3 + 0.3, -1.6, 2, 0.5);
            }
            check(count[0], finite[0], "Supa cuts", age);
        }
        com.hexhaki.piece.supa.SupaBlades.Shape arm = com.hexhaki.piece.supa.SupaBlades.ARM;
        Check.that(Math.abs(arm.x(1.0F, 5.0F, 1.0F, -0.5F, 40.0F) - arm.curve()) < 1.0E-5F, "the steel's spine stays on its (eased) curve");
        Check.that(arm.x(-0.5F, 5.0F, 1.0F, -0.5F, 40.0F) < -0.5F * arm.widen() + 1.0F * arm.curve() + 0.5F, "the edge widened out past the katana's");
        // 3.4.2 (the owner: "the blades have to be dramaticly sharper with a pointy tip. all of them"): every blade narrows to a needle
        for (com.hexhaki.piece.supa.SupaBlades.Shape shape : new com.hexhaki.piece.supa.SupaBlades.Shape[] {arm,
            com.hexhaki.piece.supa.SupaBlades.CLAW, com.hexhaki.piece.supa.SupaBlades.DRILL, com.hexhaki.piece.supa.SupaBlades.SKATE}) {
            Check.that(shape.taper(40.0F, 40.0F) == 0.0F && shape.taper(10.0F, 40.0F) == 1.0F && shape.point() >= 0.3F,
                "the " + shape.id() + " blade ends in a long point");
            Check.that(Math.abs(shape.x(-0.5F, 40.0F, 1.0F, -0.5F, 40.0F) - shape.curve()) < 1.0E-5F, "the " + shape.id() + " blade's edge meets its spine at the tip");
            Check.that(shape.y(40.0F, 40.0F) > 40.0F * shape.length(), "the " + shape.id() + " blade's point drawn out");
        }
        String view = java.nio.file.Files.readString(java.nio.file.Path.of("tools/supa_view.py"));
        Check.that(view.contains("ARM = dict(widen=" + arm.widen() + ", thick=" + arm.thick() + ", length=" + arm.length() + ", wave="
            + arm.wave() + ", period=" + arm.period() + ", curve=" + arm.curve() + ", point=" + arm.point() + ")")
            && view.contains("STRETCH = " + com.hexhaki.piece.supa.SupaBlades.STRETCH), "tools/supa_view.py draws the arm blade by SupaBlades.ARM");
    }

    static void hieIce() {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        double[] row = new double[9 * 3];
        for (int i = 0; i < 9; i++) {
            row[i * 3] = -8 + 2 * i;
            row[i * 3 + 1] = -1.0;
            row[i * 3 + 2] = 10.0;
        }
        for (int age = 0; age <= 60; age += 3) {
            count[0] = 0;
            for (int k = 0; k < com.hexhaki.piece.server.HieMoves.SPEARS_MOST; k++) {
                double[] slot = com.hexhaki.piece.hie.HieArt.slot(k);
                com.hexhaki.piece.hie.HieArt.spear(sink, -slot[0], slot[1] - 1.62, -slot[2], 0, 0, 1, com.hexhaki.piece.hie.HieArt.SPEAR_LENGTH,
                    age / 4.0, 1.0, 40 + k);
                com.hexhaki.piece.hie.HieArt.spear(sink, -3 + k, 0.5, 3.0 + age * 2.4, 0, 0, 1, com.hexhaki.piece.hie.HieArt.SPEAR_LENGTH, 1.0, 1.0, 50 + k);
                com.hexhaki.piece.hie.HieArt.trail(sink, -3 + k, 0.5, 2.0 + age * 2.4, 0, 0, 2.4, 0.16, age, 50 + k);
                com.hexhaki.piece.hie.HieArt.burst(sink, -3 + k, 0.0, 14.0, 0.9, 0.3, (age + k * 2) % 34, 60 + k);
            }
            check(count[0], finite[0], "Partisan", age);
            count[0] = 0;
            com.hexhaki.piece.hie.HieArt.pheasant(sink, 0, 0.5, 6.0 + age * 0.4, 0, 0, 1, com.hexhaki.piece.server.HieMoves.PHEASANT_SCALE, age, 13);
            com.hexhaki.piece.hie.HieArt.trail(sink, 0, 0.5, 6.0 + age * 0.4, 0, 0, 1.6, 1.4, age, 13);
            com.hexhaki.piece.hie.HieArt.burst(sink, 0, -0.5, 12.0, 4.5, 1.0, age, 14);
            check(count[0], finite[0], "Pheasant Beak", age);
            count[0] = 0;
            com.hexhaki.piece.hie.HieArt.gather(sink, 0.4, -0.3, 0.8, 0.35, age % 12, 15);
            com.hexhaki.piece.hie.HieArt.orb(sink, 0, 0, 3.0 + age * 1.6, 0.35, age, 16);
            com.hexhaki.piece.hie.HieArt.trail(sink, 0, 0, 3.0 + age * 1.6, 0, 0, 1.6, 0.35, age, 16);
            com.hexhaki.piece.hie.HieArt.shatter(sink, 0, -0.5, 8.0, com.hexhaki.piece.server.HieMoves.BALL_RADIUS * 1.2, age % 32, 17);
            for (int k = 0; k < 3; k++) {
                com.hexhaki.piece.hie.HieArt.mist(sink, -2 + 2 * k, -1.2, 8.0, 1.0, 0.3, age, 18 + k);
            }
            com.hexhaki.piece.hie.HieArt.mistRow(sink, row, 9, 1.6, 0.5, age, 19);
            check(count[0], finite[0], "Ice Ball and Ice Age", age);
            count[0] = 0;
            com.hexhaki.piece.hie.HieArt.slash(sink, 0, -0.35, 0, 0, 1, 0, 0.5, 2.4, age % 13, 20);
            com.hexhaki.piece.hie.HieArt.coat(sink, 0.4, -0.3, 0.8, 0, 0, 1, 1.0, age, 21);
            com.hexhaki.piece.hie.HieArt.scatter(sink, 0, -0.7, 3.0, 1.8, age % 15, 22);
            com.hexhaki.piece.hie.HieArt.burst(sink, 0, -0.4, 3.0, 2.4, 1.0, age, 23);
            check(count[0], finite[0], "the saber, the ice fist and the ice body", age);
            // 3.2.2: a crowd frozen in crystal by Ice Age (client/hie/HieFx: FULL_FROZEN in full, the rest lite), shattering (FULL_SHATTERS
            // in full), with the Ice Ball's prison breaking beside them
            count[0] = 0;
            for (int k = 0; k < 24; k++) {
                com.hexhaki.piece.hie.HieArt.lite = k >= 6;
                com.hexhaki.piece.hie.HieArt.block(sink, -9 + (k % 8) * 2.5, -1.6, 6.0 + (k / 8) * 3.0, 0.3, 1.9, age, 80, 30 + k);
            }
            for (int k = 0; k < 12; k++) {
                com.hexhaki.piece.hie.HieArt.lite = k >= 4;
                com.hexhaki.piece.hie.HieArt.crystalShatter(sink, -6 + k, -0.6, 9.0, 1.3, age % 32, 60 + k);
            }
            com.hexhaki.piece.hie.HieArt.lite = false;
            com.hexhaki.piece.hie.HieArt.prison(sink, 0, -0.5, 7.0, com.hexhaki.piece.server.HieMoves.BALL_RADIUS, age, 80, 80);
            check(count[0], finite[0], "a crowd frozen in crystal and shattering", age);
            // the frost on a dozen bodies (FULL_FROSTS in full), half of it from the arm
            count[0] = 0;
            for (int k = 0; k < 12; k++) {
                com.hexhaki.piece.hie.HieArt.lite = k >= 6;
                if (k % 2 == 0) {
                    com.hexhaki.piece.hie.HieArt.frost(sink, -6 + k, -1.6, 5.0, 0.3, 1.9, 0.75, age, 90 + k);
                } else {
                    com.hexhaki.piece.hie.HieArt.armFrost(sink, -6 + k, -1.6, 5.0, -1, 0, 0.3, 1.9, 0.75, age, 90 + k);
                }
            }
            com.hexhaki.piece.hie.HieArt.lite = false;
            check(count[0], finite[0], "a dozen frosted bodies", age);
        }
    }

    /**
     * 3.5.5: the Mochi fruit at its busiest stays within a phone's budget (one user: the Awakening's ground with the dome, the rain, the
     * donuts' fists, the wave and the walls at once; or the base moves: the Anemone punching, a punch, Tsuki's drill, the club, a blast,
     * splats, a glob and a body stuck), coated and not, every vertex finite. The owner's rule: "The black fist is only with haki on,
     * without haki on its fully white, and with haki on the entire fist and arm (thing connecting to the fist) as well are black".
     */
    static void mochiArt() {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        // 3.6.3: every move of the kit the reference's (the old moves and their art are gone), each from its press to its last
        // splat, seen from the user's own eye (the closest view: the most detail), under the phone's budget
        double feet = -1.6;
        int[] air = com.hexhaki.piece.mochi.MochiDraw.LOTUS_AIR;
        for (int coat = 0; coat < 2; coat++) {
            boolean c = coat == 1;
            for (int age = -40; age <= 170; age += 2) {
                // Grilled Mochi: held (the swell), thrown (the puff, the fist on fire), its blast at the full hold
                count[0] = 0;
                if (age < 0) {
                    com.hexhaki.piece.mochi.MochiDraw.swell(sink, -0.36, -0.3, 0.2, 0, 0, 1, Math.min(1.0, (age + 40) / 40.0), age + 60, c, 2, feet);
                } else {
                    com.hexhaki.piece.mochi.MochiDraw.yakiPuff(sink, -0.36, -0.3, 1.0, 0, 0, 1, age, 13);
                    com.hexhaki.piece.mochi.MochiDraw.yaki(sink, -0.36, -0.3, 1.0 + age * 2.2, 0, 0, 1, age, c, 2, 1.0);
                    com.hexhaki.piece.mochi.MochiDraw.boom(sink, 0, -0.6, 8, com.hexhaki.piece.server.MochiMoves.yakiRadius(1.0) * 0.65, age - 4, 5);
                    com.hexhaki.piece.mochi.MochiDraw.splat(sink, 0, -0.6, 8, 0, 0, -1, 1.6, age - 4, 6);
                }
                check(count[0], finite[0], "Grilled Mochi" + (c ? " (coated)" : ""), age);
                // the left click's punch
                count[0] = 0;
                com.hexhaki.piece.mochi.MochiDraw.punch(sink, -0.36, -0.2, 0, 0, 0, 1, 6, ((age % 9) + 9) % 9, c, 9);
                check(count[0], finite[0], "Mochi Punch" + (c ? " (coated)" : ""), age);
                // Mochi Muddle: the dive, the splash, the pool, the puddle running out, one stuck in it
                count[0] = 0;
                com.hexhaki.piece.mochi.MochiDraw.muddle(sink, 0, feet, 0, 0, 1, age, 3);
                com.hexhaki.piece.mochi.MochiDraw.stuck(sink, 0.4, feet, 6, 1.8, 1.0, age, 4);
                check(count[0], finite[0], "Mochi Muddle", age);
                // Lotus Mochi Combo: the donut, its punch, the launch, the blows in the air, the giant fist and the ground
                count[0] = 0;
                double by = com.hexhaki.piece.mochi.MochiDraw.lotusHeight(Math.max(0, age));
                double[] d = com.hexhaki.piece.mochi.MochiDraw.lotusAt(0, 1, new double[3]);
                com.hexhaki.piece.mochi.MochiDraw.lotusRise(sink, 0, by + feet, 7, feet, age - com.hexhaki.piece.mochi.MochiDraw.LOTUS_LAUNCH, 41);
                com.hexhaki.piece.mochi.MochiDraw.lotus(sink, 0.4, -0.3, 0.3, d[0], d[1] + feet, d[2], 0, 1, 0, feet + 1.0, 7, feet, age, c, 5);
                double[] bodyAt = com.hexhaki.piece.mochi.MochiDraw.lotusBody(Math.max(0, age), 0, 1, new double[3]);
                double[] dn = new double[6];
                for (int k = 0; k < air.length; k++) {
                    com.hexhaki.piece.mochi.MochiDraw.lotusDonut(k, 0, 1, dn);
                    com.hexhaki.piece.mochi.MochiDraw.lotusChain(sink, dn[0], dn[1] + feet, dn[2] + 7, dn[3], dn[4], dn[5], bodyAt[0], bodyAt[1] + feet + 1.0,
                        bodyAt[2] + 7, age - air[k], c, 11 + k);
                }
                com.hexhaki.piece.mochi.MochiDraw.lotusSlam(sink, 0, com.hexhaki.piece.mochi.MochiDraw.LOTUS_HIGH + 7.0 + feet, 7, 0, by + feet, 7, feet,
                    age - com.hexhaki.piece.mochi.MochiDraw.LOTUS_DROP, c, 21);
                com.hexhaki.piece.mochi.MochiDraw.lotusGround(sink, 0, feet, 7, age - com.hexhaki.piece.mochi.MochiDraw.LOTUS_GROUND, 31);
                check(count[0], finite[0], "Lotus Mochi Combo" + (c ? " (coated)" : ""), age);
                // Chestnut Mochi: the comet up, the spiked disc firing, its fall and splat
                count[0] = 0;
                double[] at = com.hexhaki.piece.mochi.MochiDraw.chestnutOffset(0.0, 1.8, new double[3]);
                double fire = com.hexhaki.piece.mochi.MochiDraw.CHESTNUT_FORM + com.hexhaki.piece.mochi.MochiDraw.CHESTNUT_FIRE;
                double ended = age > fire ? age - fire : -1.0;
                double fired = ((age - com.hexhaki.piece.mochi.MochiDraw.CHESTNUT_FORM) % 4.0 + 4.0) % 4.0;
                com.hexhaki.piece.mochi.MochiDraw.chestnut(sink, at[0], at[1] + feet, at[2], -0.4, -0.2, 0.2, 0, 1, feet, Math.max(0, age), ended, fired,
                    c, 7);
                com.hexhaki.piece.mochi.MochiDraw.spike(sink, at[0], at[1] + feet, at[2], 1.0, -0.6, 8.0, fired);
                check(count[0], finite[0], "Chestnut Mochi" + (c ? " (coated)" : ""), age);
                // Mochi Anemone: its donuts over the place aimed at, a dozen bars striking at once, then the burst and the splats
                count[0] = 0;
                double[] strikes = new double[12 * 5];
                for (int k = 0; k < 12; k++) {
                    strikes[k * 5] = (k * 7) % com.hexhaki.piece.mochi.MochiDraw.ANEMONE_DONUTS;
                    strikes[k * 5 + 1] = Math.cos(k * 1.3) * 1.6;
                    strikes[k * 5 + 2] = feet + 0.3;
                    strikes[k * 5 + 3] = 8.0 + Math.sin(k * 1.3) * 1.6;
                    strikes[k * 5 + 4] = (age + k) % 7;
                }
                boolean held = age < 100;
                com.hexhaki.piece.mochi.MochiDraw.anemoneArea(sink, 0, feet, 8, com.hexhaki.piece.server.MochiMoves.ANEMONE_RADIUS, 1.0, strikes,
                    held ? 12 : 0, c, Math.max(0, age), 9, held ? -1.0 : age - 100);
                check(count[0], finite[0], "Mochi Anemone" + (c ? " (coated)" : ""), age);
            }
        }
        // Buzz Cut Mochi at its heaviest: the wheel at speed over its whole torn way, then from the catch the mace, the whirl's vortex,
        // the slam's crater with its rubble (and the blow's splat), every tick of the cinematic
        int pathMost = com.hexhaki.piece.mochi.MochiDraw.BUZZ_PATH_MOST;
        double[] path = new double[pathMost * 3];
        double[] ages = new double[pathMost];
        for (int k = 0; k < pathMost; k++) {
            path[k * 3] = Math.sin(k * 0.05) * 3.0;
            path[k * 3 + 1] = feet;
            path[k * 3 + 2] = -k * com.hexhaki.piece.mochi.MochiDraw.BUZZ_TILE_GAP;
            ages[k] = k * 0.5;
        }
        for (int age = 0; age <= 30; age += 2) {
            count[0] = 0;
            com.hexhaki.piece.mochi.MochiDraw.buzzTiles(sink, path, ages, pathMost, 5);
            com.hexhaki.piece.mochi.MochiDraw.buzzWheel(sink, 0, feet + com.hexhaki.piece.mochi.MochiDraw.BUZZ_WHEEL, 2.5, 0, 1, age * 0.9, 1.0,
                1.0, age, 3);
            check(count[0], finite[0], "Buzz Cut Mochi's wheel", age);
        }
        double[] arm = new double[8];
        double[] bend = new double[4];
        for (int t = 0; t <= (int) com.hexhaki.piece.mochi.MochiDraw.BUZZ_END + 30; t++) {
            count[0] = 0;
            com.hexhaki.piece.mochi.MochiDraw.buzzTiles(sink, path, ages, pathMost, 5);
            com.hexhaki.piece.mochi.MochiDraw.buzzArm(t, 0, feet, 0, 0.0, arm);
            com.hexhaki.piece.mochi.MochiDraw.buzzBend(t, 0.0, bend);
            com.hexhaki.piece.mochi.MochiDraw.buzzMace(sink, arm[0], arm[1], arm[2] + 4, arm[3], arm[4], arm[5], arm[6],
                com.hexhaki.piece.mochi.MochiDraw.buzzSwell(t), bend[0], bend[1], bend[2], bend[3], t, 7);
            com.hexhaki.piece.mochi.MochiDraw.buzzVortex(sink, 0, feet, 4, Math.atan2(arm[5], arm[3]), arm[6], 1.0);
            com.hexhaki.piece.mochi.MochiDraw.splat(sink, arm[0] + arm[3] * arm[6], arm[1], arm[2] + arm[5] * arm[6] + 4, 0, 1, 0, 1.6,
                t - com.hexhaki.piece.mochi.MochiDraw.BUZZ_HIT, 9);
            com.hexhaki.piece.mochi.MochiDraw.buzzCrater(sink, 0, feet, 4 + com.hexhaki.piece.mochi.MochiDraw.BUZZ_REACH_SLAM,
                t - com.hexhaki.piece.mochi.MochiDraw.BUZZ_SLAM, 11);
            check(count[0], finite[0], "Buzz Cut Mochi's cinematic", t);
        }
        // 3.6.4: the Awakening's burst at its heaviest
        for (int age = 0; age <= 20; age++) {
            count[0] = 0;
            com.hexhaki.piece.mochi.MochiV2.awaken(sink, 0, feet, 0, age, 3);
            check(count[0], finite[0], "the Awakening's burst", age);
        }
        // 3.6.6: Power Mochi at its heaviest: both donuts forming (splash, fireball, the donut out of it) and every tick of a punch from
        // one of them (its burst, the bar with its seams and flames, the blow), in third person and right by the eye
        for (double eye : new double[] {6.0, 2.5}) {
            for (int age = 0; age <= 70; age++) {
                count[0] = 0;
                for (int k = 0; k < 2; k++) {
                    double px = k == 0 ? -1.4 : 1.4;
                    double punch = age >= 40 ? age - 40.0 : -1.0;
                    com.hexhaki.piece.mochi.MochiV2.powerDonut(sink, px, 1.75 - 1.6, eye, 0, 0, 1, age, -1.0,
                        k == 0 && punch >= 0 ? com.hexhaki.piece.mochi.MochiV2.powerOut(punch) : 0.0, 3 + k * 7);
                    if (k == 0 && punch >= 0) {
                        com.hexhaki.piece.mochi.MochiV2.powerPunch(sink, px, 0.15, eye, 0.3, -0.5, eye + 7.0, punch, 9);
                    }
                }
                check(count[0], finite[0], "Power Mochi", age);
            }
        }
        // 3.6.6: Elastic Lasso: the whirl, the throw's burst, the band out to 12 with its loop, the arrival's burst, every tick
        for (int age = 0; age <= (int) com.hexhaki.piece.mochi.MochiV2.LASSO_LIFE + 4; age++) {
            count[0] = 0;
            double t = age - com.hexhaki.piece.mochi.MochiV2.LASSO_THROW;
            com.hexhaki.piece.mochi.MochiV2.lassoWhirl(sink, 0, -1.6, 2.0, -0.4, 0.6, 2.4, age, 1.0, 1.0, 3);
            com.hexhaki.piece.mochi.MochiV2.pinkBurst(sink, -0.4, -0.2, 2.8, 1.4, t * 2.0, 4);
            com.hexhaki.piece.mochi.MochiV2.lassoBand(sink, -0.4, -0.2, 2.4, 0.2, -0.6, 14.0, t, true, -1.0, 5);
            com.hexhaki.piece.mochi.MochiV2.pinkBurst(sink, 0.2, -0.6, 14.0, 0.8, t - 3.0, 6);
            com.hexhaki.piece.mochi.MochiV2.pinkBurst(sink, 0.2, -0.6, 3.6, 1.8, t - 12.0, 7);
            check(count[0], finite[0], "Elastic Lasso", age);
        }
        // 3.6.6: Oblivion: every tick from the stomp to the last shard, near and far
        for (double eye : new double[] {4.0, 9.0}) {
            for (int age = 0; age <= (int) com.hexhaki.piece.mochi.MochiV2.OBL_LIFE; age++) {
                count[0] = 0;
                com.hexhaki.piece.mochi.MochiV2.oblivion(sink, 0, -1.6, 1.0, 0.3, -1.6, eye, age, 3);
                check(count[0], finite[0], "Oblivion", age);
            }
        }
        // 3.6.6: Blazing Storm: every tick, near and far (six arms, their smears, the explosion)
        for (double eye : new double[] {4.0, 9.0}) {
            for (int age = 0; age <= (int) com.hexhaki.piece.mochi.MochiV2.STORM_LIFE; age++) {
                count[0] = 0;
                com.hexhaki.piece.mochi.MochiV2.storm(sink, 0, -1.6, 1.0, 0, 1, 0.2, -0.6, eye + 4.0, age, 3);
                check(count[0], finite[0], "Blazing Storm", age);
            }
        }
        // 3.6.6: Scorching Buzz Cut: its fire over Buzz Cut's heaviest (the wheel at speed, the whirl, the column, the ball, the slam)
        // 4.8.2: the slam's blast from the slam on (the long whirl and the blast never at once), to the blast's end
        for (int t = 0; t <= com.hexhaki.piece.mochi.MochiDraw.BUZZ_SLAM + (int) com.hexhaki.piece.mochi.MochiDraw.BUZZ_CRATER_LIFE; t++) {
            count[0] = 0;
            com.hexhaki.piece.mochi.MochiDraw.buzzWheel(sink, 0, -0.3, 6.0, 0, 1, t * 0.9, 1.0, 1.0, t, 3);
            com.hexhaki.piece.mochi.MochiV2.scorchWheel(sink, 0, -0.3, 6.0, 0, 1, t * 0.9, 1.0, 1.0, t, 3);
            double[] sArm = com.hexhaki.piece.mochi.MochiDraw.buzzArm(t, 0, -1.6, 8.0, 0.0, new double[8]);
            double[] sBend = com.hexhaki.piece.mochi.MochiDraw.buzzBend(t, 0.0, new double[4]);
            com.hexhaki.piece.mochi.MochiDraw.buzzMace(sink, sArm[0], sArm[1], sArm[2], sArm[3], sArm[4], sArm[5], sArm[6],
                com.hexhaki.piece.mochi.MochiDraw.buzzSwell(t), sBend[0], sBend[1], sBend[2], sBend[3], t, 4);
            com.hexhaki.piece.mochi.MochiV2.scorchBall(sink, sArm[0] + sArm[3] * sArm[6], sArm[1] + sArm[4] * sArm[6], sArm[2] + sArm[5] * sArm[6],
                com.hexhaki.piece.mochi.MochiDraw.buzzBall(t), t, 4);
            com.hexhaki.piece.mochi.MochiDraw.buzzVortex(sink, 0, -1.6, 8.0, Math.atan2(sArm[5], sArm[3]), sArm[6], 1.0);
            com.hexhaki.piece.mochi.MochiV2.scorchWhirl(sink, 0, -1.6, 8.0, Math.atan2(sArm[5], sArm[3]), sArm[6], 1.0, t, 5);
            com.hexhaki.piece.mochi.MochiV2.scorchColumn(sink, 0, -1.6, 8.0, 6.5, 1.0, t, 6);
            com.hexhaki.piece.mochi.MochiDraw.buzzCrater(sink, 0, -1.6, 14.0, t - com.hexhaki.piece.mochi.MochiDraw.BUZZ_SLAM, 7);
            com.hexhaki.piece.mochi.MochiV2.scorchCrater(sink, 0, -1.6, 14.0, t - com.hexhaki.piece.mochi.MochiDraw.BUZZ_SLAM, 8);
            check(count[0], finite[0], "Scorching Buzz Cut (every piece at once)", t);
        }
        // 3.6.6: Grilled Lance: every tick of its charge, its flight, and everything where it strikes (both blasts), near and far
        for (double eye : new double[] {3.0, 8.0}) {
            for (int age = 0; age <= com.hexhaki.piece.mochi.MochiV2.LANCE_MOST; age++) {
                count[0] = 0;
                com.hexhaki.piece.mochi.MochiV2.lanceCharge(sink, 0.4, -0.3, eye * 0.3, 0, 0, 1, age, 4);
                com.hexhaki.piece.mochi.MochiV2.lanceFly(sink, 0.4, -0.3, eye, 0, 0, 1, age, 4);
                check(count[0], finite[0], "Grilled Lance held and flying", age);
            }
            for (int age = 0; age <= com.hexhaki.piece.mochi.MochiV2.LANCE_LIFE; age++) {
                count[0] = 0;
                com.hexhaki.piece.mochi.MochiV2.lanceHit(sink, 0, -0.6, eye, -1.6, age, 4);
                check(count[0], finite[0], "Grilled Lance's strike and blasts", age);
            }
        }
        // 3.5.6 (the owner: "the arms are like squares. They're like basically rectangles that with the fist at the very edge"): the
        // arm's section at the shoulder is a square (its corners stand out from its middle as a square's do, a round tube's would not),
        // one flat face up, the same width all the way, and the fist is its very end
        java.util.List<double[]> near = new java.util.ArrayList<>();
        double[] far = {0};
        com.hexhaki.piece.dragon.FireMesh.Sink section = (xyz, argb) -> {
            for (int k = 0; k < 4; k++) {
                if (Math.abs(xyz[k * 3 + 2]) < 1.0E-6) {
                    near.add(new double[] {xyz[k * 3], xyz[k * 3 + 1]});
                }
                far[0] = Math.max(far[0], xyz[k * 3 + 2]);
            }
        };
        com.hexhaki.piece.mochi.MochiDraw.punch(section, 0, 0, 0, 0, 0, 1, 6, com.hexhaki.piece.mochi.MochiDraw.PUNCH_OUT + 3.0, false, 9);
        double least = 1e9;
        double most = 0;
        double top = 0;
        for (double[] v : near) {
            double d = Math.hypot(v[0], v[1]);
            if (d > 1.0E-6) {
                least = Math.min(least, d);
                most = Math.max(most, d);
                top = Math.max(top, v[1]);
            }
        }
        Check.that(most / least > 1.25 && Math.abs(top - com.hexhaki.piece.mochi.MochiDraw.PUNCH_ARM) < 0.01,
            "the mochi arm is a square bar, one flat face up (" + most / least + ")");
        Check.that(far[0] > 6.0 && far[0] < 6.0 + com.hexhaki.piece.mochi.MochiDraw.PUNCH_FIST,
            "the fist is the arm's very end (" + far[0] + ")");
        // the owner's rule: a punch's arm and fist all white without Haki, all black with it (no white left on it, no black without)
        for (int coat = 0; coat < 2; coat++) {
            boolean c = coat == 1;
            int[] light = {0};
            int[] dark = {0};
            com.hexhaki.piece.dragon.FireMesh.Sink colours = (xyz, argb) -> {
                for (int v : argb) {
                    int r = (v >>> 16) & 255;
                    int g = (v >>> 8) & 255;
                    int b = v & 255;
                    int lum = (r * 3 + g * 6 + b) / 10;
                    // white mochi: light and grey-white (Haki's blue shine streak, light but blue, is not white)
                    if (lum > 150 && Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) < 70) {
                        light[0]++;
                    } else if (lum < 90) {
                        dark[0]++;
                    }
                }
            };
            com.hexhaki.piece.mochi.MochiDraw.punch(colours, -0.36, -0.2, 0, 0, 0, 1, 6, 4, c, 9);
            if (c) {
                Check.that(light[0] == 0 && dark[0] > 0, "with Haki the whole fist and arm are black (" + light[0] + " white corners)");
            } else {
                Check.that(dark[0] == 0 && light[0] > 0, "without Haki the fist and arm are fully white (" + dark[0] + " dark corners)");
            }
        }
    }

    /**
     * 3.6.9: the owner's phoenix: every one of its 213 parts kept, its 21 bones and its take; light enough for the phone (the dragon is
     * about 10k faces); every flight state posed and skinned finite; its fire (the tongues off every fire point, the forming burst) under
     * the effect budget beside the model; 3.7.0: it opens out of the human turned to fire, grows slowly to its size, and closes back into it.
     */
    /**
     * 3.9.4: the Itsumade: its rig found whole; its faces within the budget; every pose of every state, at many moments, finite and torn
     * nowhere (the owner, of the black ribbon: "HOW DOES THIS PASS": no edge longer than at rest by more than STRETCH units in any of
     * them); the change grows from nothing to its full size never shrinking, and goes back down to nothing. 4.0.5 (the owner's rigged
     * model): its own bones (the 15-joint tail, the eleven-joint neck, the mane's locks, the wings' cambers); the black ribbon's arch
     * keeps its exact shape in every pose (the owner: "The Ribbon should have ALWAYS A PERFECT SHAPE"); nothing but its toes goes under
     * the ground it stands on; its mouth is at its beak and the beak looks ahead.
     */
    /**
     * After 4.8.2 (the owner, of the Itsumade's form: "create ability replacements like you did to Phoenix"): its new moves' fire
     * (itsumade/ItsuOmen) finite and within a phone's budget beside its own model (ITSU_FACES), every tick of each: the swarm's wisps
     * (forty at once) and their bursts and leaps, the swept beam's black fire on the ground (twenty patches), the eruption, the gathering
     * and the nova; and the moves on their keys in its form (B the rebirth, new).
     */
    static void itsuOmens() {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        for (int t = 0; t <= 70; t++) {
            count[0] = 0;
            for (int w = 0; w < 40; w++) {
                com.hexhaki.piece.itsumade.ItsuOmen.wisp(sink, w * 0.5, 3, 10 + w, 0, 0, 1.7, t, w);
            }
            for (int b = 0; b < 6; b++) {
                double k = Math.min(1.0, t / com.hexhaki.piece.itsumade.ItsuOmen.BURST_LIFE);
                com.hexhaki.piece.itsumade.ItsuOmen.burst(sink, b * 2, 1, 30, 1.0, k, t, b);
                com.hexhaki.piece.itsumade.ItsuOmen.chain(sink, b * 2, 1, 30, b * 2 + 3, 1, 31, Math.min(1.0, t / 8.0), t, b);
            }
            check(count[0] + ITSU_FACES, ITSU_FACES + 16000, finite[0], "the Itsumade's Ill Omen Swarm", t);
            count[0] = 0;
            for (int g = 0; g < 20; g++) {
                com.hexhaki.piece.itsumade.ItsuOmen.groundFire(sink, g * 1.5, -2, 20, 1.4, Math.min(0.99, (t + g * 3) / 70.0), t, g);
            }
            com.hexhaki.piece.itsumade.ItsuOmen.eruption(sink, 0, -2, 30, 5.0, Math.min(0.99, t / 40.0), t, 5);
            check(count[0] + ITSU_FACES, ITSU_FACES + 16000, finite[0], "the Itsumade's Calamity Sweep and Death's Plunge", t);
            count[0] = 0;
            // (the gathering and the nova one after the other, never together)
            com.hexhaki.piece.itsumade.ItsuOmen.gather(sink, 0, 4, 8, 5.0, Math.min(0.99, t / 12.0), t, 5);
            check(count[0] + ITSU_FACES, ITSU_FACES + 16000, finite[0], "the Itsumade's Ill Omen Rebirth gathering", t);
            count[0] = 0;
            com.hexhaki.piece.itsumade.ItsuOmen.nova(sink, 0, 4, 8, 14.0, Math.min(0.99, t / 18.0), t, 5);
            check(count[0] + ITSU_FACES, ITSU_FACES + 16000, finite[0], "the Itsumade's Ill Omen Rebirth nova", t);
        }
        Check.that(com.hexhaki.piece.server.ItsuKit.FORM_MOVES.contains(com.hexhaki.piece.server.ItsuKit.REBIRTH)
            && com.hexhaki.piece.server.ItsuKit.REBIRTH.key().equals("[B]") && !com.hexhaki.piece.server.ItsuKit.HUMAN_MOVES.contains(
            com.hexhaki.piece.server.ItsuKit.REBIRTH) && com.hexhaki.piece.server.ItsuKit.BOW.name().contains("Swarm")
            && com.hexhaki.piece.server.ItsuKit.BITE.name().contains("Plunge") && com.hexhaki.piece.server.ItsuKit.YOKAI_BEAM.name().contains("Sweep")
            && com.hexhaki.piece.server.ItsuMoves.REBIRTH < 480 && com.hexhaki.piece.server.ItsuMoves.EMBER_CHAIN > com.hexhaki.piece.server.ItsuMoves.EMBER_HIT,
            "the Itsumade's form: X Ill Omen Swarm, C Death's Plunge, V Calamity Sweep, B Ill Omen Rebirth (its messages the Itsumade's own)");
    }

    /**
     * 5.8.5 (the owner: "While in fruit mode the player a black flame ribbon appears around the player exactly like gear 5 (nika fruit)
     * but made of flames and black. it slowly manifests when fruit mode is triggered and vanishes when switching to another mode."): the
     * ribbon (itsumade/ItsuSash) finite and light (under 7000 quads) at every presence and clock, standing, swimming and gliding; nothing
     * drawn when it is gone; it comes in over GROW ticks ("slowly") and goes over FADE; it arches over the head and behind it as Gear 5's
     * does (its highest point over the head, behind the face) but low (the owner: "it has 1 extra ribbon for some reason, and it's too
     * tall": one strand, its top under 2.45 blocks, the head's top 1.88) and turns with the body; its drift is against the body's move and held.
     */
    static void itsuSash() {
        int[] count = {0};
        boolean[] finite = {true};
        double[] top = {0, -1e9, 0};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (int i = 0; i < xyz.length; i++) {
                finite[0] &= Double.isFinite(xyz[i]);
                if (i % 3 == 1 && xyz[i] > top[1]) {
                    top[0] = xyz[i - 1];
                    top[1] = xyz[i];
                    top[2] = xyz[i + 1];
                }
            }
        };
        double[] still = new double[3];
        for (float presence = 0.05F; presence <= 1.001F; presence += 0.19F) {
            for (int t = 0; t < 60; t += 7) {
                for (float pitch : new float[] {0.0F, -90.0F, -130.0F}) {
                    count[0] = 0;
                    com.hexhaki.piece.itsumade.ItsuSash.draw(sink, 3, 64, -2, t * 9.0F, presence, t, still, 1.0, pitch, pitch < -100, t % 2 == 0,
                        5);
                    Check.that(finite[0] && count[0] > 0 && count[0] < 7000, "the Itsumade eater's ribbon is finite and light (presence "
                        + presence + ", tick " + t + ", pitch " + pitch + ": " + count[0] + " quads)");
                }
            }
        }
        count[0] = 0;
        com.hexhaki.piece.itsumade.ItsuSash.draw(sink, 0, 0, 0, 0.0F, 0.0F, 10, still, 1.0, 0.0F, false, false, 5);
        Check.that(count[0] == 0, "the ribbon draws nothing once gone");
        // slowly in, quicker out
        float p = 0.0F;
        int in = 0;
        while (p < 1.0F && in < 1000) {
            p = com.hexhaki.piece.itsumade.ItsuSash.step(p, true);
            in++;
        }
        int out = 0;
        while (p > 0.0F && out < 1000) {
            p = com.hexhaki.piece.itsumade.ItsuSash.step(p, false);
            out++;
        }
        Check.that(in >= 30 && in <= 60 && out >= 8 && out < in, "the ribbon comes in slowly (" + in + " ticks) and goes (" + out + ")");
        // facing +z (yaw 0): its top over the head (2.0 to 2.45 blocks: the head's top is at 1.88) and behind the face (z under 0.1);
        // facing +x (yaw -90): behind is -x
        top[1] = -1e9;
        com.hexhaki.piece.itsumade.ItsuSash.draw(sink, 0, 0, 0, 0.0F, 1.0F, 10, still, 1.0, 0.0F, false, false, 5);
        Check.that(top[1] > 2.0 && top[1] < 2.45 && top[2] < 0.1, "the ribbon arches over the head and behind it (top at " + top[0] + ", "
            + top[1] + ", " + top[2] + ")");
        double behindZ = top[2];
        top[1] = -1e9;
        com.hexhaki.piece.itsumade.ItsuSash.draw(sink, 0, 0, 0, -90.0F, 1.0F, 10, still, 1.0, 0.0F, false, false, 5);
        Check.that(Math.abs(top[0] - behindZ) < 0.25 && Math.abs(top[2]) < 0.25, "the ribbon turns with the body (top at " + top[0] + ", "
            + top[2] + ")");
        // the drift: running ahead (+z facing +z) streams it back (+z of the shape), held within DRIFT_MOST
        double[] drift = new double[3];
        for (int i = 0; i < 80; i++) {
            com.hexhaki.piece.itsumade.ItsuSash.drift(drift, 0.0, 0.0, 0.6, 0.0F);
        }
        Check.that(drift[2] > 0.25 && drift[2] <= com.hexhaki.piece.itsumade.ItsuSash.DRIFT_MOST + 1e-9 && Math.abs(drift[0]) < 1e-9,
            "the ribbon streams back as the body runs (" + java.util.Arrays.toString(drift) + ")");
        for (int i = 0; i < 80; i++) {
            com.hexhaki.piece.itsumade.ItsuSash.drift(drift, 0.6, 0.0, 0.0, 0.0F);
        }
        Check.that(drift[0] < -0.25 && Math.abs(drift[2]) < 0.01, "the ribbon streams away from a sideways move (" + java.util.Arrays.toString(
            drift) + ")");
    }

    /**
     * 5.8.4 (the owner: "improve the Beam so its brighter, more detailed and better looking ... instead of explosing in the end it goes
     * through blocks"; then: "its ONLY FIRE"): the beam (itsumade/ItsuArt.beam) finite and within a phone's budget beside the Itsumade's
     * own model at every age, width and length it is poured at (the Yokai Blast 0.7 to 1.2 wide and 28 to 40 long, the Yokai Beam 1.6 to
     * 4 wide and 40 to 100 long), its molten rings included; and where it goes into walls found right
     * (ItsuArt.crossings): two walls across it each marked where it goes in, the same once the server has bored its tunnel through them,
     * nothing marked where it starts inside a wall or skims over the ground, never more than CROSSINGS.
     */
    static void itsuBeam() {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        double[] w = {0.6, -0.1, 0.79};
        double l = Math.sqrt(w[0] * w[0] + w[1] * w[1] + w[2] * w[2]);
        w = new double[] {w[0] / l, w[1] / l, w[2] / l};
        double[] cross = {8, 14, 20, 26};
        for (double width : new double[] {0.7, 1.2, 1.6, 4.0}) {
            for (double reach : new double[] {2.0, 28.0, 64.0, 100.0}) {
                for (int t = 0; t <= 40; t += 3) {
                    for (boolean eye : new boolean[] {false, true}) {
                        count[0] = 0;
                        com.hexhaki.piece.itsumade.ItsuArt.beam(sink, 0, 1, 0, w, reach, width, t > 34 ? (40 - t) / 6.0 : 1.0, t + 0.5, 7, 4.0,
                            eye, cross);
                        check(count[0] + ITSU_FACES, ITSU_FACES + 12000, finite[0] && count[0] > 0, "the Itsumade's beam (width " + width
                            + ", reach " + reach + (eye ? ", from the eye" : "") + ")", t);
                    }
                }
            }
        }
        double[] along = {1, 0, 0};
        // two walls across it: x 10 to 12 and 20 to 21
        com.hexhaki.piece.itsumade.ItsuArt.Solid walls = (x, y, z) -> (x >= 10 && x < 12) || (x >= 20 && x < 21);
        double[] found = com.hexhaki.piece.itsumade.ItsuArt.crossings(0.5, 64.5, 0.5, along, 30.0, 1.6, walls);
        Check.that(found.length == 2 && Math.abs(found[0] - 10.0) <= 0.5 && Math.abs(found[1] - 20.0) <= 0.5,
            "the beam marks where it goes into each of two walls (" + java.util.Arrays.toString(found) + ")");
        // the same once the server has bored its tunnel (TUNNEL: half its width round) through them
        com.hexhaki.piece.itsumade.ItsuArt.Solid bored = (x, y, z) -> walls.at(x, y, z)
            && (y - 64.5) * (y - 64.5) + (z - 0.5) * (z - 0.5) > 0.8 * 0.8;
        found = com.hexhaki.piece.itsumade.ItsuArt.crossings(0.5, 64.5, 0.5, along, 30.0, 1.6, bored);
        Check.that(found.length == 2 && Math.abs(found[0] - 10.0) <= 0.5 && Math.abs(found[1] - 20.0) <= 0.5,
            "the beam marks the walls it has bored through (" + java.util.Arrays.toString(found) + ")");
        // poured from inside a wall (x below 3) it marks only the one it meets later; over the ground (below y 64), none
        found = com.hexhaki.piece.itsumade.ItsuArt.crossings(0.5, 64.5, 0.5, along, 30.0, 1.6, (x, y, z) -> x < 3 || (x >= 20 && x < 21));
        Check.that(found.length == 1 && Math.abs(found[0] - 20.0) <= 0.5, "a beam poured from inside a wall marks only the next one");
        found = com.hexhaki.piece.itsumade.ItsuArt.crossings(0.5, 64.5, 0.5, along, 30.0, 1.6, (x, y, z) -> y < 64);
        Check.that(found.length == 0, "a beam skimming over the ground marks nothing");
        found = com.hexhaki.piece.itsumade.ItsuArt.crossings(0.5, 64.5, 0.5, along, 64.0, 1.6, (x, y, z) -> ((int) Math.floor(x)) % 4 == 3);
        Check.that(found.length == com.hexhaki.piece.itsumade.ItsuArt.CROSSINGS, "a beam marks at most CROSSINGS walls");
    }

    static void itsumade(com.hexhaki.piece.dragon.DragonModel m) {
        com.hexhaki.piece.itsumade.ItsuForm.Shape sh = new com.hexhaki.piece.itsumade.ItsuForm.Shape(m);
        // 5.8.4 (the owner: "New Itsumade model, adapt it to our fruit"): their Blockbench Lite rig, whole, with their five clips
        Check.that(sh.root >= 0 && sh.chest >= 0 && sh.head >= 0 && sh.jaw >= 0 && sh.tail.length == 8 && sh.neck.length == 2
            && sh.neck[0] >= 0 && sh.neck[1] >= 0 && sh.wing[0][3] >= 0 && sh.wing[1][3] >= 0 && sh.leg[0][3] >= 0 && sh.leg[1][3] >= 0
            && sh.toes[0][3][1] >= 0 && sh.toes[1][3][1] >= 0 && sh.mane.length == 2 && sh.mane[0] >= 0 && sh.mane[1] >= 0,
            "the Itsumade's rig is whole (" + m.bones() + " bones, " + sh.tail.length + " tail joints)");
        Check.that(sh.walk != null && sh.bite != null && sh.slow != null && sh.fast != null && sh.roar != null,
            "the owner's Walk, Bite, Flight - Slow, Flight - Fast and Bill and throat study clips all in");
        // the owner's Walk run by the ground walked: a cycle of it as long as its feet's two steps (3 blocks or so at its size)
        Check.that(sh.strideBlocks > 2.0F && sh.strideBlocks < 4.5F, "the Itsumade's stride its Walk's own (" + sh.strideBlocks + " blocks)");
        // the Yokai Beam: pouring, the beak aimed down the look, and the server's start where the beak is drawn
        for (boolean ground : new boolean[] {true, false}) {
            for (float look : new float[] {-30.0F, 0.0F, 35.0F}) {
                com.hexhaki.piece.dragon.DragonPose bp = new com.hexhaki.piece.dragon.DragonPose(m);
                com.hexhaki.piece.itsumade.ItsuForm.Motion bmo = new com.hexhaki.piece.itsumade.ItsuForm.Motion();
                bmo.perch = ground ? 1.0F : 0.0F;
                bmo.look = look;
                bmo.pour = 1.0F;
                com.hexhaki.piece.itsumade.ItsuForm.pose(m, sh, bp, bmo, 0.0F);
                float[] beak = new float[6];
                com.hexhaki.piece.itsumade.ItsuForm.mouth(sh, bp, beak);
                double want = -Math.sin(Math.toRadians(look));
                Check.that(Math.abs(beak[4] - want) < 0.12 && beak[5] < -0.5F, "the beam's beak down the look (" + (ground ? "standing" : "hovering")
                    + ", look " + look + ": " + beak[3] + ", " + beak[4] + ", " + beak[5] + ")");
            }
        }
        // the Enormous Bite: the jaws wide before the server's snap (ItsuMoves.BITE_AT of BITE_TICKS), shut just after it
        {
            com.hexhaki.piece.dragon.DragonPose bp = new com.hexhaki.piece.dragon.DragonPose(m);
            com.hexhaki.piece.itsumade.ItsuForm.Motion bmo = new com.hexhaki.piece.itsumade.ItsuForm.Motion();
            bmo.perch = 1.0F;
            bmo.mouth = 0.0F;
            float snap = (float) com.hexhaki.piece.server.ItsuMoves.BITE_AT / com.hexhaki.piece.server.ItsuMoves.BITE_TICKS;
            bmo.bite = snap * 0.7F;
            com.hexhaki.piece.itsumade.ItsuForm.pose(m, sh, bp, bmo, 0.0F);
            float wide = com.hexhaki.piece.itsumade.ItsuForm.gape(sh, bp);
            bmo.bite = snap + 0.04F;
            com.hexhaki.piece.itsumade.ItsuForm.pose(m, sh, bp, bmo, 0.0F);
            float shut = com.hexhaki.piece.itsumade.ItsuForm.gape(sh, bp);
            Check.that(wide > shut * 1.8F, "the bite's jaws wide before the server's snap, shut after it (" + wide + " then " + shut + ")");
        }
        int faces = 0;
        for (com.hexhaki.piece.dragon.DragonModel.Part part : m.parts) {
            faces += part.quads.length / 4;
            Check.that(part.col != null && part.bone16 != null, part.name + ": a colour a vertex, 16-bit bones (version 3)");
        }
        Check.that(faces <= ITSU_FACES, "the Itsumade within its budget (" + faces + " faces)");
        String[] states = {"stand", "walk", "hover", "fly", "fast", "glide", "dive", "flare", "land", "bite", "carry", "gape", "turn", "form",
            "takeoff", "unform"};
        com.hexhaki.piece.dragon.DragonPose pose = new com.hexhaki.piece.dragon.DragonPose(m);
        com.hexhaki.piece.dragon.DragonPose rest = new com.hexhaki.piece.dragon.DragonPose(m);
        rest.solve();
        float worst = 0.0F;
        String where = "";
        float sunk = 0.0F;
        String sunkWhere = "";
        float bent = 0.0F;
        float[] foot = new float[3];
        float[] mouth = new float[6];
        for (String st : states) {
            com.hexhaki.piece.itsumade.ItsuForm.Motion mo = new com.hexhaki.piece.itsumade.ItsuForm.Motion();
            for (int f = 0; f < 16; f++) {
                float t = f * 0.41F;
                mo.speed = mo.glide = mo.dive = mo.perch = mo.walk = mo.flare = mo.land = mo.bite = mo.grip = 0.0F;
                mo.mouth = -1.0F;
                mo.takeoff = -1.0F;
                mo.turnRate = 0.0F;
                switch (st) {
                    case "stand" -> mo.perch = 1;
                    case "walk" -> {
                        mo.perch = 1;
                        mo.walk = 1;
                        mo.stride = t * 4.2F;
                    }
                    case "hover" -> mo.speed = 0;
                    case "fly" -> mo.speed = 0.45F;
                    case "fast" -> mo.speed = 1;
                    case "glide" -> {
                        mo.speed = 0.8F;
                        mo.glide = 1;
                    }
                    case "dive" -> {
                        mo.speed = 1;
                        mo.dive = 1;
                    }
                    case "flare" -> {
                        mo.speed = 0.2F;
                        mo.flare = 1;
                    }
                    case "land" -> {
                        mo.perch = 1;
                        mo.land = (float) Math.sin(f / 15.0 * Math.PI);
                    }
                    case "bite" -> {
                        mo.perch = 1;
                        mo.bite = f / 16.0F;
                    }
                    case "carry" -> {
                        mo.speed = 0.45F;
                        mo.grip = 1;
                    }
                    case "gape" -> {
                        mo.perch = 1;
                        mo.mouth = 1;
                    }
                    case "turn" -> {
                        mo.speed = 0.6F;
                        mo.turnRate = f < 8 ? 80.0F : -60.0F;
                    }
                    case "takeoff" -> {
                        // 4.1.4: leaving the ground: the take-off's run, the perch easing away as the game eases it
                        mo.takeoff = f / 15.0F;
                        mo.perch = (float) Math.pow(0.82, f / 15.0F * com.hexhaki.piece.itsumade.ItsuForm.TAKEOFF_TICKS);
                    }
                    case "form" -> {
                        mo.perch = 1;
                        com.hexhaki.piece.itsumade.ItsuForm.change(com.hexhaki.piece.itsumade.ItsuForm.FORMING, f * 4.0F, mo);
                    }
                    default -> {
                        mo.perch = 1;
                        com.hexhaki.piece.itsumade.ItsuForm.change(com.hexhaki.piece.itsumade.ItsuForm.UNFORMING, f * 2.0F, mo);
                    }
                }
                for (int k = 0; k < 8; k++) {
                    com.hexhaki.piece.itsumade.ItsuForm.step(mo, 0.05F); // the springs swung by the turn
                }
                com.hexhaki.piece.itsumade.ItsuForm.pose(m, sh, pose, mo, t);
                boolean grown = !st.equals("form") && !st.equals("unform");
                boolean ground = mo.perch > 0.5F && grown;
                com.hexhaki.piece.itsumade.ItsuForm.footing(sh, pose, foot);
                com.hexhaki.piece.itsumade.ItsuForm.mouth(sh, pose, mouth);
                Check.that(Float.isFinite(mouth[0] + mouth[1] + mouth[2] + mouth[3] + mouth[4] + mouth[5]), st + ": the mouth finite");
                if (grown && !st.equals("bite") && !st.equals("dive")) {
                    // the beak looks ahead (the model faces -z): its way never turned back past the side
                    Check.that(mouth[5] < 0.2F, st + ": the beak looks ahead (" + mouth[3] + ", " + mouth[4] + ", " + mouth[5] + ")");
                }
                for (int i = 0; i < m.parts.length; i++) {
                    com.hexhaki.piece.dragon.DragonModel.Part p = m.parts[i];
                    float[] pos = new float[p.vertices() * 3];
                    float[] nrm = new float[p.vertices() * 3];
                    pose.skin(p, pos, nrm);
                    com.hexhaki.piece.itsumade.ItsuForm.fold(sh, pose, mo, i, pos, nrm);
                    com.hexhaki.piece.itsumade.ItsuForm.flow(sh, i, pos, nrm, t, 0, 1, 0, 0, 0, 1, 0.5F, 1.0F);
                    // the ribbon as the game draws it (ribbonGrown)
                    com.hexhaki.piece.itsumade.ItsuForm.ribbonGrown(sh, pose, i, pos, 1.0F);
                    for (float c : pos) {
                        Check.that(Float.isFinite(c), st + ": " + p.name + " finite");
                    }
                    if (!grown) {
                        continue; // growing, the parts scale from nothing: their edges shrink, they never tear
                    }
                    for (int q = 0; q < p.quads.length; q += 4) {
                        for (int k = 0; k < 4; k++) {
                            int a = p.quads[q + k];
                            int b = p.quads[q + (k + 1) % 4];
                            float d = len(pos, a, b) - len(p.pos, a, b);
                            if (d > worst) {
                                worst = d;
                                where = st + " " + p.name;
                            }
                        }
                    }
                    if (p.name.startsWith("Black flame arch")) {
                        // the arch rigid (5.8.4: the owner's own, "mine looks good enough", carried whole by the chest, never bent): every
                        // pair of its points as far apart as modelled
                        int nv = p.vertices();
                        for (int a = 0; a < nv; a += 7) {
                            int b = (a * 31 + 17) % nv;
                            bent = Math.max(bent, Math.abs(len(pos, a, b) - len(p.pos, a, b)));
                        }
                    }
                    if (ground && !p.name.contains("talons")) {
                        for (int v = 0; v < p.vertices(); v++) {
                            float d = foot[1] - pos[v * 3 + 1];
                            if (d > sunk) {
                                sunk = d;
                                sunkWhere = st + " " + p.name;
                            }
                        }
                    }
                }
            }
        }
        Check.that(worst <= ITSU_STRETCH, "the Itsumade torn nowhere: worst stretch " + worst + " (" + where + ")");
        Check.that(bent < 0.01F, "the black ribbon's arch always its arch (bent " + bent + ")");
        Check.that(sunk <= ITSU_SUNK, "nothing but its toes under the ground: " + sunk + " (" + sunkWhere + ")");
        float last = 0.0F;
        for (float t = 0; t <= com.hexhaki.piece.itsumade.ItsuForm.FORM_TICKS; t += 0.5F) {
            float s = com.hexhaki.piece.itsumade.ItsuForm.size(com.hexhaki.piece.itsumade.ItsuForm.FORMING, t);
            Check.that(s + 1.0E-4F >= last && s <= 1.0F, "the Itsumade grows, never shrinking, to its size (" + t + ")");
            last = s;
        }
        Check.that(last > 0.999F, "full grown at the change's end");
        Check.that(com.hexhaki.piece.itsumade.ItsuForm.size(com.hexhaki.piece.itsumade.ItsuForm.UNFORMING,
            com.hexhaki.piece.itsumade.ItsuForm.UNFORM_TICKS) == 0.0F, "gone at the way back's end");
        Check.that(!com.hexhaki.piece.itsumade.ItsuForm.humanHidden(com.hexhaki.piece.itsumade.ItsuForm.FORMING, 10.0F)
            && com.hexhaki.piece.itsumade.ItsuForm.humanHidden(com.hexhaki.piece.itsumade.ItsuForm.ITSU, 0.0F), "the human hidden only once out");
        // 4.0.5: the tail swings out against a turn and comes back when the turning stops
        com.hexhaki.piece.itsumade.ItsuForm.Motion spin = new com.hexhaki.piece.itsumade.ItsuForm.Motion();
        spin.speed = 0.6F;
        spin.turnRate = 90.0F;
        for (int k = 0; k < 60; k++) {
            com.hexhaki.piece.itsumade.ItsuForm.step(spin, 0.05F);
        }
        com.hexhaki.piece.itsumade.ItsuForm.pose(m, sh, pose, spin, 1.0F);
        float swungX = pose.global[sh.tail[sh.tail.length - 1] * 12 + 3];
        spin.turnRate = 0.0F;
        for (int k = 0; k < 120; k++) {
            com.hexhaki.piece.itsumade.ItsuForm.step(spin, 0.05F);
        }
        com.hexhaki.piece.itsumade.ItsuForm.pose(m, sh, pose, spin, 1.0F);
        float backX = pose.global[sh.tail[sh.tail.length - 1] * 12 + 3];
        Check.that(Math.abs(swungX - backX) > 0.8F, "the tail swings after a turn and comes back (" + swungX + " vs " + backX + ")");
    }

    /**
     * 4.0.5: the Itsumade's faces (true quads now: each tube of the owner's resampled on its own grid, tools/itsumade_rig_bake.py): the
     * dragon is about 10k; the owner's rigged model keeps its head whole (its painted eyes) and its ribbon's outline (its perfect arch),
     * about 30k corner-quads (the CPU draws four corners a face: ~120k a frame, a quarter more than 3.9.4's model). 4.3.4: the owner's
     * Blockbench model (140k faces) cut by tools/mesh_reduce.py to about 84k with no visible loss (its feathers' outlines, its painted
     * face and its colours kept: judged in close-ups against the whole model); the bones' pose and the skinning measured at ~4 ms a frame
     * on a desktop (the old model ~1.7 ms). 5.8.4: the owner's Blockbench Lite model, 13k faces as they made it.
     */
    static final int ITSU_FACES = 20000;
    /** The most anything but its toes may go under the ground it stands on (units: a third of a block at its size). */
    static final float ITSU_SUNK = 0.2F;

    /** The most a triangle's edge may grow in any pose (units). */
    static final float ITSU_STRETCH = 0.9F;

    static float len(float[] p, int a, int b) {
        float dx = p[a * 3] - p[b * 3];
        float dy = p[a * 3 + 1] - p[b * 3 + 1];
        float dz = p[a * 3 + 2] - p[b * 3 + 2];
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    static final int PHOENIX_FACES = 26000;
    /**
     * After 4.8.2: the phone's budget with the phoenix's moves drawn (was 16000 with the old model's 11,551 faces): the new model's
     * faces over the old's added.
     */
    static final int PHOENIX_BUDGET = 16000 + PHOENIX_FACES - 11551;

    static void phoenix(com.hexhaki.piece.dragon.DragonModel m) {
        // after 4.8.2: the owner's new file (Marco_Phoenix.blend: its flight feathers, articulated raptor's feet and new body; 311 parts,
        // 53 bones); was 213 parts on 21 bones
        Check.that(m.parts.length == 311 && m.bones() == 53 && m.clips.containsKey("soar"), "the phoenix: every part, its rig and its take ("
            + m.parts.length + " parts, " + m.bones() + " bones)");
        int faces = 0;
        boolean painted = false;
        for (com.hexhaki.piece.dragon.DragonModel.Part part : m.parts) {
            faces += part.quads.length / 4;
            painted |= part.col != null && part.name.contains("swept primary");
        }
        // after 4.8.2: about 25k (the feathers and the tails' chain links kept as true quads, tools/phoenix_bake.py); was 11.5k. The
        // Itsumade, drawn the same way, is 84k (DragonTests.ITSU_FACES)
        Check.that(faces < PHOENIX_FACES && painted, "the phoenix is light enough for the phone (" + faces + " faces), its feathers painted");
        com.hexhaki.piece.phoenix.PhoenixForm.Shape shape = new com.hexhaki.piece.phoenix.PhoenixForm.Shape(m);
        // 3.7.0 (the owner: "less particles, more skin moving itself like it's made of fire"): 24 fire points, was 64
        Check.that(shape.anchors.length / 2 >= 20 && shape.anchors.length / 2 <= com.hexhaki.piece.phoenix.PhoenixForm.TONGUES
            && shape.feet > shape.floor - 1.0E-3 && shape.chest > shape.feet && shape.shoulder > shape.chest - 2.0F,
            "the phoenix's fire points (fewer), its claws, its chest and its wings' roots");
        com.hexhaki.piece.dragon.DragonPose pose = new com.hexhaki.piece.dragon.DragonPose(m);
        // 3.7.7 (the owner: "Transformed M1, shall make the bird open it's beak and act as a flamethrower"): the bill split along its mouth
        // line into two jaws (no face lost, a few vertices copied, the split stable when done again), the hinge at the mouth's corners
        // behind the tips; opened, the lower jaw's tip drops under the shut one and the upper bill stays; the gape found between them
        int faces2 = 0;
        for (com.hexhaki.piece.dragon.DragonModel.Part part : m.parts) {
            faces2 += part.quads.length / 4;
        }
        int lower = 0;
        for (boolean j : shape.jaw) {
            lower += j ? 1 : 0;
        }
        com.hexhaki.piece.dragon.DragonModel.Part bill = shape.bill < 0 ? null : m.parts[shape.bill];
        int billVertices = bill == null ? 0 : bill.vertices();
        com.hexhaki.piece.phoenix.PhoenixForm.Shape again = new com.hexhaki.piece.phoenix.PhoenixForm.Shape(m);
        // 4.8.4 (the owner, of the tails: "be, like, better circles"): every tail link round in its own plane (a second Shape leaves it
        // as it is), and the wrist curls known (the arms' wings leave them out)
        int links = 0;
        int curls = 0;
        double worst = 1.0;
        double mean = 0.0;
        for (int i = 0; i < m.parts.length; i++) {
            curls += shape.wristCurl[i] ? 1 : 0;
            if (!shape.link[i]) {
                continue;
            }
            links++;
            float[] lp = m.parts[i].pos;
            int nv = m.parts[i].vertices();
            double gx = 0;
            double gy = 0;
            double gz = 0;
            for (int v = 0; v < nv; v++) {
                gx += lp[v * 3];
                gy += lp[v * 3 + 1];
                gz += lp[v * 3 + 2];
            }
            gx /= nv;
            gy /= nv;
            gz /= nv;
            double far = 0;
            double[] at = null;
            for (int v = 0; v < nv; v++) {
                double d = Math.hypot(Math.hypot(lp[v * 3] - gx, lp[v * 3 + 1] - gy), lp[v * 3 + 2] - gz);
                if (d > far) {
                    far = d;
                    at = new double[] {lp[v * 3] - gx, lp[v * 3 + 1] - gy, lp[v * 3 + 2] - gz};
                }
            }
            // the outer edge as far out every way round: the farthest point a quarter turn round (in the ring's plane) as far as the farthest
            double across = 0;
            for (int v = 0; v < nv; v++) {
                double dx = lp[v * 3] - gx;
                double dy = lp[v * 3 + 1] - gy;
                double dz = lp[v * 3 + 2] - gz;
                double d = Math.hypot(Math.hypot(dx, dy), dz);
                double cos = (dx * at[0] + dy * at[1] + dz * at[2]) / Math.max(1.0E-9, d * far);
                if (Math.abs(cos) < 0.2) {
                    across = Math.max(across, d);
                }
            }
            worst = Math.min(worst, across / far);
            mean += across / far;
        }
        mean /= Math.max(1, links);
        Check.that(links >= 60 && worst > 0.75 && mean > 0.88, "the tails' links round (" + links + " links: on average " + mean
            + " as wide as long, the narrowest " + worst + ")");
        Check.that(curls == 2, "the two wrist curls known (" + curls + ")");
        Check.that(bill != null && faces2 == faces && lower >= 20 && lower < billVertices / 2 && shape.jaw.length == billVertices
            && again.bill == shape.bill && m.parts[shape.bill].vertices() == billVertices && shape.billTip >= 0 && shape.jawTip >= 0
            && shape.hingeZ > bill.pos[shape.jawTip * 3 + 2] + 0.5F, "the phoenix's bill split into two jaws (" + lower + " of "
            + billVertices + " vertices the lower jaw's)");
        pose.rest();
        pose.solve();
        com.hexhaki.piece.phoenix.PhoenixForm.Motion shut = new com.hexhaki.piece.phoenix.PhoenixForm.Motion();
        com.hexhaki.piece.phoenix.PhoenixForm.Motion open = new com.hexhaki.piece.phoenix.PhoenixForm.Motion();
        open.beak = 1.0F;
        float[] p0 = new float[billVertices * 3];
        float[] p1 = new float[billVertices * 3];
        float[] nn = new float[billVertices * 3];
        com.hexhaki.piece.phoenix.PhoenixForm.skin(shape, pose, shape.bill, bill, p0, nn, shut, 0.0F);
        com.hexhaki.piece.phoenix.PhoenixForm.skin(shape, pose, shape.bill, bill, p1, nn, open, 0.0F);
        int jt = shape.jawTip * 3;
        int bt = shape.billTip * 3;
        float[] lineA = new float[m.parts[shape.corners[0]].vertices() * 3];
        float[] lineB = new float[m.parts[shape.corners[2]].vertices() * 3];
        pose.skin(m.parts[shape.corners[0]], lineA, new float[lineA.length]);
        pose.skin(m.parts[shape.corners[2]], lineB, new float[lineB.length]);
        double[] gape = new double[6];
        boolean found = com.hexhaki.piece.phoenix.PhoenixForm.gape(shape, p1, lineA, lineB, gape);
        Check.that(p1[jt + 1] < p0[jt + 1] - 0.3F && Math.abs(p1[bt + 1] - p0[bt + 1]) < 1.0E-4F && found && gape[5] < -0.8
            && gape[1] < p1[bt + 1] + 0.3 && gape[1] > p1[jt + 1] - 0.3, "the phoenix's beak opens (the lower jaw " + (p0[jt + 1] - p1[jt + 1])
            + " down), the flame's gape between the jaws, facing ahead");
        String[] states = {"hover", "fly", "fast", "glide", "dive", "perch", "human", "walk", "flare", "land", "landseq"};
        // 3.7.1 (the owner: "when flying the tails should go straight"): every one of the three streamers' flames has its straight line
        // in the air and lying on the ground, ordered root to tip
        int laid = 0;
        for (int i = 0; i < m.parts.length; i++) {
            if (m.parts[i].name.startsWith("Tail ")) {
                laid += shape.straight[i] != null && shape.lying[i] != null && shape.along[i] >= 0.0F && shape.along[i] <= 1.0F ? 1 : 0;
            } else {
                Check.that(shape.straight[i] == null, "only the tail's streamers are laid straight (" + m.parts[i].name + ")");
            }
        }
        Check.that(laid == 98, "the three tail streamers' 98 flames laid straight (" + laid + ")");
        // 3.7.4 (the owner: "I dont like the walk animations and the feet of the bird"): both feet found (each with its shank, palm, three
        // forward toes laid flat by lifting their tips, the rear toe by letting its tip down), standing on flat feet higher than on
        // the curled claws, legs long enough to walk on, a stride the feet can keep up with
        int feet = 0;
        int shanks = 0;
        boolean toes = true;
        for (int i = 0; i < m.parts.length; i++) {
            if (shape.footSide[i] >= 0) {
                feet++;
                shanks += shape.shank[i] ? 1 : 0;
                String name = m.parts[i].name;
                // after 4.8.2: the new file's toes ("L · foretoe 2", "L · opposing hallux"), each with its scutes and talon riding on it
                if (name.matches("[LR] · foretoe \\d")) {
                    toes &= shape.toeFlat[i] > 20.0F && shape.toeFlat[i] < 70.0F;
                } else if (name.matches("[LR] · opposing hallux")) {
                    toes &= shape.toeFlat[i] < -20.0F;
                }
            }
        }
        Check.that(feet == 2 * 42 && shanks == 2 && toes && shape.feetStand > shape.feet && shape.legLength > 0.6F
            && com.hexhaki.piece.phoenix.PhoenixForm.stride(shape) > 0.8F && com.hexhaki.piece.phoenix.PhoenixForm.stride(shape) < 3.5F, // after 4.8.2: the new file's longer legs, was 3
            "the phoenix's feet laid flat to stand on, its legs and stride (" + feet + " parts, stand " + shape.feetStand + ", leg "
                + shape.legLength + ", stride " + com.hexhaki.piece.phoenix.PhoenixForm.stride(shape) + ")");
        Check.that(com.hexhaki.piece.phoenix.PhoenixForm.landing(-1.0F) == 0.0F && com.hexhaki.piece.phoenix.PhoenixForm.landing(3.0F) > 0.99F
            && com.hexhaki.piece.phoenix.PhoenixForm.landing(14.0F) < 0.01F, "the touchdown rises in 3 ticks and is gone by 14");
        for (String state : states) {
            for (int k = 0; k < 8; k++) {
                float[] place = new float[12];
                com.hexhaki.piece.phoenix.PhoenixForm.preview(m, shape, pose, state, k * 0.13F, place);
                boolean ok = true;
                for (int i = 0; i < m.parts.length; i++) {
                    com.hexhaki.piece.dragon.DragonModel.Part part = m.parts[i];
                    float[] pos = new float[part.vertices() * 3];
                    float[] nrm = new float[part.vertices() * 3];
                    com.hexhaki.piece.phoenix.PhoenixForm.skin(shape, pose, i, part, pos, nrm, com.hexhaki.piece.phoenix.PhoenixForm.LAST_MOTION,
                        k * 0.13F);
                    com.hexhaki.piece.phoenix.PhoenixForm.flame(shape, i, part, pos, nrm, k * 0.13F);
                    for (float v : pos) {
                        ok &= Float.isFinite(v);
                    }
                }
                Check.that(ok, "the phoenix posed " + state + " is finite");
            }
        }
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        int n = shape.anchors.length / 2;
        double[] points = new double[n * 3];
        for (int k = 0; k < n; k++) {
            points[k * 3] = Math.cos(k) * 3.0;
            points[k * 3 + 1] = 1.0 + Math.sin(k * 0.7);
            points[k * 3 + 2] = 6.0 + Math.sin(k);
        }
        // 3.7.0: the whole change, both ways, every tick: the tongues, the glow, the figure of fire and the burst beside the model
        double[] glow = new double[9 * 3];
        for (int k = 0; k < 9; k++) {
            glow[k * 3] = Math.sin(k) * 3.0;
            glow[k * 3 + 1] = 1.5;
            glow[k * 3 + 2] = 6.0 + Math.cos(k);
        }
        int[] phases = {com.hexhaki.piece.phoenix.PhoenixForm.FORMING, com.hexhaki.piece.phoenix.PhoenixForm.UNFORMING,
            com.hexhaki.piece.phoenix.PhoenixForm.PHOENIX};
        for (int phase : phases) {
            for (int t = 0; t <= 40; t++) {
                count[0] = 0;
                com.hexhaki.piece.phoenix.PhoenixFire.burn(sink, points, shape.anchorSize, n, t, 0.0, 0.0, 0.3, 1.0, 5);
                com.hexhaki.piece.phoenix.PhoenixFire.glow(sink, glow, 9, 3.2 * com.hexhaki.piece.phoenix.PhoenixLook.SCALE, t);
                com.hexhaki.piece.phoenix.PhoenixFire.change(sink, 0.0, -1.2, 4.0, 180.0F, phase, t, 5);
                com.hexhaki.piece.phoenix.PhoenixFire.touchdown(sink, 0.0, -1.2, 4.0, t * 0.5, 5);
                // after 4.8.2: the new model's own faces over the old budget (its 13k) given to it
                check(count[0] + faces, PHOENIX_BUDGET, finite[0], "the phoenix with its fire (phase " + phase + ")", t);
            }
        }
        // 3.7.0 (the owner: "the players body slowly becomes the phoenix, arms become the wings"): nothing of it until the human is fire,
        // then it grows from the arms' width, never shrinking, to its size; the human hidden only once the fire has taken all of them,
        // shown again inside the figure of fire going; the arms out level as wings while the phoenix takes their place
        int forming = com.hexhaki.piece.phoenix.PhoenixForm.FORMING;
        int going = com.hexhaki.piece.phoenix.PhoenixForm.UNFORMING;
        float last = 0.0F;
        boolean grows = true;
        boolean covered = true;
        float[] burnt = new float[3];
        for (float t = 0; t <= com.hexhaki.piece.phoenix.PhoenixForm.FORM_TICKS; t += 0.5F) {
            float g = com.hexhaki.piece.phoenix.PhoenixForm.grow(forming, t);
            grows &= g >= last - 1.0E-4F && g <= 1.0001F;
            last = g;
            com.hexhaki.piece.phoenix.PhoenixForm.burning(forming, t, burnt);
            if (com.hexhaki.piece.phoenix.PhoenixForm.humanHidden(forming, t) && t < com.hexhaki.piece.phoenix.PhoenixForm.HUMAN_GONE + 1.0F) {
                covered &= burnt[0] > com.hexhaki.piece.phoenix.PhoenixForm.ARMS_TAKEN && burnt[1] > com.hexhaki.piece.phoenix.PhoenixForm.LEGS_TAKEN
                    && burnt[2] > 0.5F;
            }
        }
        Check.that(com.hexhaki.piece.phoenix.PhoenixForm.grow(forming, com.hexhaki.piece.phoenix.PhoenixForm.BIRD_IN - 1.0F) == 0.0F && grows
            && Math.abs(com.hexhaki.piece.phoenix.PhoenixForm.grow(forming, com.hexhaki.piece.phoenix.PhoenixForm.BIRD_IN)
            - com.hexhaki.piece.phoenix.PhoenixForm.SMALL) < 0.01F
            && Math.abs(com.hexhaki.piece.phoenix.PhoenixForm.grow(forming, com.hexhaki.piece.phoenix.PhoenixForm.FORM_TICKS) - 1.0F) < 0.01F
            && com.hexhaki.piece.phoenix.PhoenixForm.grow(going, com.hexhaki.piece.phoenix.PhoenixForm.UNFORM_TICKS) < 0.02F && covered,
            "the phoenix opens out of the human turned to fire, grows slowly to its size, and closes back into it");
        Check.that(com.hexhaki.piece.phoenix.PhoenixForm.shaped(forming, com.hexhaki.piece.phoenix.PhoenixForm.HUMAN_GONE) < 0.01F
            && com.hexhaki.piece.phoenix.PhoenixForm.armRaise(forming, com.hexhaki.piece.phoenix.PhoenixForm.BIRD_IN) > 85.0F
            && com.hexhaki.piece.phoenix.PhoenixForm.armRaise(going, com.hexhaki.piece.phoenix.PhoenixForm.UNFORM_TICKS) < 6.0F
            && !com.hexhaki.piece.phoenix.PhoenixForm.humanHidden(going, com.hexhaki.piece.phoenix.PhoenixForm.HUMAN_BACK)
            && com.hexhaki.piece.phoenix.PhoenixForm.grow(going, com.hexhaki.piece.phoenix.PhoenixForm.HUMAN_BACK) > 0.0F,
            "the phoenix shaped as the human where it takes the human's place, the arms out as wings, let down as it goes");
        // 3.7.6 (the owner: "the arms of the player SHOULD become the wings"): each wing laid along its arm, a true turn (no mirror), the
        // wing's parts on both sides, its root on the shoulder and its length down the arm past the hand
        com.hexhaki.piece.dragon.DragonPose armPose = new com.hexhaki.piece.dragon.DragonPose(m);
        com.hexhaki.piece.phoenix.PhoenixForm.Motion armMo = new com.hexhaki.piece.phoenix.PhoenixForm.Motion();
        armMo.form = 0.0F;
        com.hexhaki.piece.phoenix.PhoenixForm.pose(m, shape, armPose, armMo, 0.0F, 0.0F);
        int[] sides = new int[2];
        for (int i = 0; i < m.parts.length; i++) {
            if (shape.wingSide[i] >= 0) {
                sides[shape.wingSide[i]]++;
            }
        }
        Check.that(sides[0] > 0 && sides[0] == sides[1], "the wing parts split evenly between the arms (" + sides[0] + ", " + sides[1] + ")");
        for (int side = 0; side < 2; side++) {
            for (float droop : new float[] {0.0F, 1.0F, -1.0F}) {
                float[] a = new float[12];
                com.hexhaki.piece.phoenix.PhoenixForm.armWing(armPose, shape, side, 0.18F, droop, 0.0F, a);
                double det = a[0] * (a[5] * a[10] - a[6] * a[9]) - a[1] * (a[4] * a[10] - a[6] * a[8]) + a[2] * (a[4] * a[9] - a[5] * a[8]);
                int tip = shape.wing[side][4];
                float tx = armPose.global[tip * 12 + 3];
                float ty = armPose.global[tip * 12 + 7];
                float tz = armPose.global[tip * 12 + 11];
                double down = a[4] * tx + a[5] * ty + a[6] * tz + a[7];
                Check.that(det > 0.0 && Math.abs(Math.cbrt(det) - 0.18) < 1.0E-3 && down > 0.9,
                    "wing " + side + " laid along its arm, turned not mirrored, its tip down the arm past the hand (" + det + ", " + down + ")");
            }
        }
        // 3.7.6 (the owner: "burn and shape into the wings like the full transformation, not just shrink into being"): the arms catch fire,
        // go into it, the wing takes shape from the shoulder; it burns away from the tip, the arms come back burning, the fire dies off
        float held = 24.0F;
        float armLast = held + com.hexhaki.piece.phoenix.PhoenixForm.ARM_LAST;
        boolean shapes = true;
        float before = 0.0F;
        for (float t = 0.0F; t < held; t += 0.5F) {
            float shownNow = com.hexhaki.piece.phoenix.PhoenixForm.wingShown(t, held);
            shapes &= shownNow >= before;
            before = shownNow;
        }
        Check.that(com.hexhaki.piece.phoenix.PhoenixForm.armFire(0.0F, held) == 0.0F && !com.hexhaki.piece.phoenix.PhoenixForm.armHidden(0.0F, held)
            && com.hexhaki.piece.phoenix.PhoenixForm.wingShown(0.0F, held) == 0.0F && shapes
            && com.hexhaki.piece.phoenix.PhoenixForm.armHidden(held - 1.0F, held) && com.hexhaki.piece.phoenix.PhoenixForm.wingShown(held - 1.0F, held) == 1.0F
            && com.hexhaki.piece.phoenix.PhoenixForm.wingShown(held + com.hexhaki.piece.phoenix.PhoenixForm.ARM_BURN, held) == 0.0F
            && com.hexhaki.piece.phoenix.PhoenixForm.armFire(held + com.hexhaki.piece.phoenix.PhoenixForm.ARM_BACK + 1.0F, held) > 0.5F
            && !com.hexhaki.piece.phoenix.PhoenixForm.armHidden(armLast - 2.0F, held) && com.hexhaki.piece.phoenix.PhoenixForm.armFire(armLast, held) == 0.0F
            && !com.hexhaki.piece.phoenix.PhoenixForm.armHidden(armLast, held),
            "the arms burn into the wings and back as the whole change does (no growing or shrinking)");
        phoenixMoves(faces, shape.anchors.length / 2, shape.anchorSize, points);
    }

    /**
     * 3.7.2: the Phoenix's moves (server/PhoenixMoves, phoenix/PhoenixMoveArt): every frame of every move's fire under the phone's budget
     * beside the phoenix and its own fire (the ram's trail, comet and spray at once; the rush's streaks, comet, whirl; Talon Slam's leg,
     * wind and blast), finite; the forms' lists in the panel.
     */
    /**
     * 5.7.0 (the owner: "the Phoenix eyes have to be redone. And I asked it to just change the model's eyes, and it just decided to paint
     * over them"): the full phoenix's own eyes reworked on its model (phoenix/PhoenixEye): every piece of the owner's eye found (its
     * inner corners in the bill's part too) and recoloured (no pale white, no teal iris left), the eye cut into a scowl toward the beak
     * (its back as tall as before), shut by its blink into a line, and the painted overlay of 5.6.7 gone.
     */
    static void phoenixEyes(com.hexhaki.piece.dragon.DragonModel m) throws Exception {
        com.hexhaki.piece.phoenix.PhoenixForm.Shape shape = new com.hexhaki.piece.phoenix.PhoenixForm.Shape(m);
        Check.that(shape.eyePart >= 0 && shape.beakPart >= 0 && shape.eye != null, "the full phoenix's eye found");
        Check.that(shape.eye.slot(shape.eyePart) >= 0 && shape.eye.slot(shape.beakPart) >= 0, "its eye in the eye part and the bill's");
        Check.that(new com.hexhaki.piece.phoenix.PhoenixForm.Shape(m).eye == shape.eye, "reworked once (its colours painted once)");
        int[] parts = {shape.eyePart, shape.beakPart};
        for (int index : parts) {
            com.hexhaki.piece.dragon.DragonModel.Part part = m.parts[index];
            for (int v = 0; v < part.vertices(); v++) {
                float r = part.col[v * 3];
                float g = part.col[v * 3 + 1];
                float b = part.col[v * 3 + 2];
                Check.that(!(Math.abs(r - 0.86F) < 0.02F && Math.abs(g - 0.98F) < 0.02F) && !(Math.abs(r - 0.31F) < 0.02F && Math.abs(g - 0.75F) < 0.02F)
                    && !(Math.abs(r - 0.28F) < 0.02F && Math.abs(g - 0.44F) < 0.02F), "no piece of the drowsy eye left: " + m.parts[index].name + " " + v);
            }
        }
        // open: its back as tall as before, its inner corner narrower; shut: a line (every piece pressed within a sliver)
        com.hexhaki.piece.dragon.DragonModel.Part eye = m.parts[shape.eyePart];
        float[] open = new float[eye.vertices() * 3];
        float[] shut = new float[eye.vertices() * 3];
        com.hexhaki.piece.phoenix.PhoenixEye.shape(shape.eye, shape.eye.slot(shape.eyePart), eye, 0.0F, open);
        com.hexhaki.piece.phoenix.PhoenixEye.shape(shape.eye, shape.eye.slot(shape.eyePart), eye, 1.0F, shut);
        // its thickness: the most it spans up and down at any one depth (z, in slices), each side
        float[] tall = new float[2];
        float[] line = new float[2];
        float[] was = new float[2];
        for (int side = 0; side < 2; side++) {
            tall[side] = thickness(eye, open, side);
            line[side] = thickness(eye, shut, side);
            was[side] = thickness(eye, eye.pos, side);
        }
        Check.that(tall[0] > 0.8F * was[0] && tall[1] > 0.8F * was[1], "open, its eye as big as the owner's");
        Check.that(line[0] < 0.35F * was[0] && line[1] < 0.35F * was[1], "shut, a line: " + line[0] + " of " + was[0]);
        Check.near(tall[0], tall[1], 0.02, "both eyes alike");
        Check.that(com.hexhaki.piece.phoenix.PhoenixEye.blink(0.0, 7) >= 0.0F && com.hexhaki.piece.phoenix.PhoenixEye.blink(100.0, 7) <= 1.0F, "its blink");
        int shutFor = 0;
        for (int k = 0; k < 2000; k++) {
            shutFor += com.hexhaki.piece.phoenix.PhoenixEye.blink(k * 0.01, 3) > 0.5F ? 1 : 0;
        }
        Check.that(shutFor > 0 && shutFor < 200, "it blinks now and then, never long: " + shutFor);
        String fx = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/phoenix/PhoenixFx.java"));
        Check.that(!fx.contains("EYE_TRIS") && !java.nio.file.Files.exists(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/phoenix/PhoenixEyes.java")),
            "5.6.7's painted eyes gone");
    }

    /** The most the eye's pieces on {@code side} span up and down within any slice of depth (0.03 model units). */
    static float thickness(com.hexhaki.piece.dragon.DragonModel.Part eye, float[] pos, int side) {
        java.util.Map<Integer, float[]> slices = new java.util.HashMap<>();
        for (int v = 0; v < eye.vertices(); v++) {
            if ((eye.pos[v * 3] < 0.0F) != (side == 0) || Math.abs(eye.pos[v * 3]) < 0.27F) {
                continue;
            }
            float[] r = slices.computeIfAbsent((int) Math.floor(eye.pos[v * 3 + 2] / 0.03F), k -> new float[] {Float.MAX_VALUE, -Float.MAX_VALUE});
            r[0] = Math.min(r[0], pos[v * 3 + 1]);
            r[1] = Math.max(r[1], pos[v * 3 + 1]);
        }
        float most = 0.0F;
        for (float[] r : slices.values()) {
            most = Math.max(most, r[1] - r[0]);
        }
        return most;
    }

    static void phoenixMoves(int faces, int n, float[] sizes, double[] points) {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        double[] glow = new double[9 * 3];
        for (int k = 0; k < 9; k++) {
            glow[k * 3] = Math.sin(k) * 3.0;
            glow[k * 3 + 1] = 1.5;
            glow[k * 3 + 2] = 6.0 + Math.cos(k);
        }
        int wind = com.hexhaki.piece.phoenix.PhoenixMoveArt.FUJI_WIND;
        for (int t = 0; t <= 90; t++) {
            // 3.7.5, the phoenix's X: the fire tornado (its foot 4 blocks ahead of the phoenix, the camera 4 behind it, then running
            // on), the Conqueror's size, with the wind-up's flames off the phoenix
            count[0] = 0;
            com.hexhaki.piece.phoenix.PhoenixFire.burn(sink, points, sizes, n, t, 0.0, 0.0, 0.3, 1.0, 5);
            com.hexhaki.piece.phoenix.PhoenixFire.glow(sink, glow, 9, 1.8, t);
            if (t < wind) {
                com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiCharge(sink, 0, 1, 4, t, 2.2, 5);
            }
            double age = t - wind;
            com.hexhaki.piece.phoenix.PhoenixBlast.tornado(sink, 0, -2, 8 + 0.5 * Math.max(0.0, age), age, Math.min(1.0, age / 8.0), 1.4, 5);
            check(count[0] + faces, PHOENIX_BUDGET, finite[0], "the phoenix's fire tornado", t);
        }
        for (int t = 0; t <= 60; t++) {
            // 3.7.7: the flamethrower (M1 held 40 ticks, then let go), out of the beak 6 blocks ahead of the eye, beside the phoenix
            count[0] = 0;
            com.hexhaki.piece.phoenix.PhoenixFire.burn(sink, points, sizes, n, t, 0.0, 0.0, 0.3, 1.0, 5);
            com.hexhaki.piece.phoenix.PhoenixFire.glow(sink, glow, 9, 1.8, t);
            double[] beak = {0.3, 1.2, 6.0, 0.0, -0.1, 0.995, 0.0, -0.25, 0.97};
            com.hexhaki.piece.phoenix.PhoenixBlast.breath(sink, (ago, out) -> System.arraycopy(beak, 0, out, 0, 9), t, t > 40 ? t - 40 : -1.0,
                24.0, 5);
            check(count[0] + faces, PHOENIX_BUDGET, finite[0], "the phoenix's flamethrower", t);
        }
        for (int t = 0; t <= 40; t++) {
            // Hawk Rush: the flash, then the streaks and comet round the rushing phoenix
            count[0] = 0;
            com.hexhaki.piece.phoenix.PhoenixFire.burn(sink, points, sizes, n, t, 0.0, 0.0, 0.3, 1.0, 5);
            com.hexhaki.piece.phoenix.PhoenixFire.glow(sink, glow, 9, 1.8, t);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.hawkFlash(sink, 0, 1, 6, t);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.hawkStreaks(sink, 0, 1, 6, 0, 0, 1, t, 5);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiSheath(sink, 0, 1, 6, 0, 0, 1, t, 1.3, 5);
            check(count[0] + faces, PHOENIX_BUDGET, finite[0], "Hawk Rush", t);
            // 3.7.5: the seize (its flash and ring), the carry, the throw's blast at the one thrown
            count[0] = 0;
            com.hexhaki.piece.phoenix.PhoenixFire.burn(sink, points, sizes, n, t, 0.0, 0.0, 0.3, 1.0, 5);
            com.hexhaki.piece.phoenix.PhoenixFire.glow(sink, glow, 9, 1.8, t);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.hawkWhirl(sink, 0, 1, 6, t);
            com.hexhaki.piece.phoenix.PhoenixFire.touchdown(sink, 0, -1, 6, t * 0.7, 5);
            com.hexhaki.piece.phoenix.PhoenixBlast.explosion(sink, 0, 0, 8, 2.6, t - com.hexhaki.piece.phoenix.PhoenixMoveArt.HAWK_WHIRL, 5);
            check(count[0] + faces, PHOENIX_BUDGET, finite[0], "Hawk Rush's throw", t);
        }
        for (int t = 0; t <= com.hexhaki.piece.phoenix.PhoenixMoveArt.TALON_CRATER; t++) {
            // the human's: Fujiazami (the charge, trail, comet, spray at once) and Talon Slam (the leap, wind, leg, blast at once)
            count[0] = 0;
            com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiCharge(sink, 0, -1, 6, t, 1.0, 5);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiTrail(sink, 0, -1, 4, 0, 0, 12, Math.min(1.0, t / 6.0), t, 1.0, 5);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiSheath(sink, 0, 0, 6, 0, 0, 1, t, 1.0, 5);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiBurst(sink, 0, 0, 8, 0, 1, t - 6, 1.0, 5);
            // (the human's at once, far over what any frame holds: no phoenix model beside it)
            com.hexhaki.piece.phoenix.PhoenixMoveArt.talonLeap(sink, 0, -1, 6, t);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.talonWind(sink, 0, 4, 6, t);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.legFire(sink, 0.1, 3.75, 6, 0.1, 3.4, 5.4, t, 1.0, 5);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.talonBlast(sink, 0, -1, 4, t, com.hexhaki.piece.phoenix.PhoenixMoveArt.TALON_RADIUS, 5);
            check(count[0], finite[0], "the human's Fujiazami and Talon Slam", t);
        }
        // 3.7.3: the phoenix's Phoenix Inferno (the whirlpool, then the blast) and Bluebird (the gathering and orb, then four balls in
        // flight and blowing up), each frame beside the phoenix
        for (int t = 0; t <= com.hexhaki.piece.phoenix.PhoenixMoveArt.VORTEX + 6; t++) {
            count[0] = 0;
            com.hexhaki.piece.phoenix.PhoenixFire.burn(sink, points, sizes, n, t, 0.0, 0.0, 0.3, 1.0, 5);
            com.hexhaki.piece.phoenix.PhoenixFire.glow(sink, glow, 9, 1.8, t);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.vortex(sink, 0, -2, 8, t, com.hexhaki.piece.phoenix.PhoenixMoveArt.VORTEX_RADIUS, 5);
            check(count[0] + faces, PHOENIX_BUDGET, finite[0], "the phoenix's whirlpool", t);
            // (the blast comes after the rise and the dive: the whirlpool is gone by then)
            count[0] = 0;
            com.hexhaki.piece.phoenix.PhoenixFire.burn(sink, points, sizes, n, t, 0.0, 0.0, 0.3, 1.0, 5);
            com.hexhaki.piece.phoenix.PhoenixFire.glow(sink, glow, 9, 1.8, t);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.vortexBlast(sink, 0, -2, 8, t, com.hexhaki.piece.phoenix.PhoenixMoveArt.VORTEX_BLAST, 5);
            check(count[0] + faces, PHOENIX_BUDGET, finite[0], "the phoenix's Phoenix Inferno blast", t);
            count[0] = 0;
            com.hexhaki.piece.phoenix.PhoenixFire.burn(sink, points, sizes, n, t, 0.0, 0.0, 0.3, 1.0, 5);
            com.hexhaki.piece.phoenix.PhoenixFire.glow(sink, glow, 9, 1.8, t);
            // 3.7.6: one sphere of flames (3.7.5's ball, 3.7.3's four), charged to its full size, flying, its blast ten blocks off
            if (t < 30) {
                com.hexhaki.piece.phoenix.PhoenixMoveArt.fujiCharge(sink, 0, 0, 6, t, 2.4, 5);
                com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBall(sink, 0, 2, 4, 0.6 + 1.6 * Math.min(1.0, t / 24.0), t, 5);
            } else if (t < 38) {
                com.hexhaki.piece.phoenix.PhoenixMoveArt.blueFlying(sink, 0, 2, 4 + (t - 30), 0, 0, 1, t, 2.2, 5);
            }
            com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBoom(sink, 0, 2, 12, t - 38, 7.0, 5);
            check(count[0] + faces, PHOENIX_BUDGET, finite[0], "the phoenix's Bluebird", t);
            // the human's: the kicks and the bursts, the ball and its blast (no model beside them)
            count[0] = 0;
            com.hexhaki.piece.phoenix.PhoenixMoveArt.burst(sink, 0, 0, 6, t, 1.0, 5);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.kick(sink, 0.1, -0.5, 6, 0, 1, t % 6, t % 2 == 0, 5);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBall(sink, 0, 0, 7, com.hexhaki.piece.phoenix.PhoenixMoveArt.blueSize(t), t, 5);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.blueFlying(sink, 0, 0, 9, 0, 0, 1, t, 1.6, 5);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBoom(sink, 0, 0, 12, t, 5.7, 5);
            check(count[0], finite[0], "the human's Phoenix Inferno and Bluebird", t);
        }
        // after 4.8.2 (the owner, of the phoenix's V and B: "lame very lame, in every way"): the Phoenix Brand's climb, flare, mark, meteor
        // and trail, its impact and pillar, with the phoenix's own model; the Phoenix Cannon's charge, flash, shot and beam
        for (int t = 0; t <= com.hexhaki.piece.phoenix.PhoenixStrike.DIVE_PILLAR; t++) {
            count[0] = 0;
            com.hexhaki.piece.phoenix.PhoenixStrike.diveRise(sink, 0, -2, 6, t, 5);
            com.hexhaki.piece.phoenix.PhoenixStrike.diveTop(sink, 0, 8, 6, t, 5);
            com.hexhaki.piece.phoenix.PhoenixStrike.diveMark(sink, 0, -2, 20, t, 12, 5);
            com.hexhaki.piece.phoenix.PhoenixStrike.diveMeteor(sink, 0, 6, 14, 0, -0.6, 0.8, t, 5);
            com.hexhaki.piece.phoenix.PhoenixStrike.diveTrail(sink, 0, 10, 6, 0, 2, 18, Math.max(0.0, 1.0 - t / 20.0), t, 5);
            check(count[0] + faces, PHOENIX_BUDGET, finite[0], "the phoenix's Phoenix Brand diving", t);
            count[0] = 0;
            com.hexhaki.piece.phoenix.PhoenixStrike.diveRings(sink, 0, -2, 20, t, com.hexhaki.piece.phoenix.PhoenixStrike.DIVE_RADIUS);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBoom(sink, 0, -1, 20, t, com.hexhaki.piece.phoenix.PhoenixStrike.DIVE_RADIUS, 5);
            com.hexhaki.piece.phoenix.PhoenixStrike.divePillar(sink, 0, -2, 20, t, 5);
            com.hexhaki.piece.phoenix.PhoenixStrike.diveTrail(sink, 0, 10, 6, 0, -1, 20, Math.max(0.0, 1.0 - t / 16.0), t, 5);
            check(count[0] + faces, PHOENIX_BUDGET, finite[0], "the phoenix's Phoenix Brand's impact and pillar", t);
            count[0] = 0;
            double charge = com.hexhaki.piece.phoenix.PhoenixStrike.charge(t);
            com.hexhaki.piece.phoenix.PhoenixStrike.cannonCharge(sink, 0, 1, 4, 0, 0, 1, t, charge, 5);
            com.hexhaki.piece.phoenix.PhoenixStrike.cannonMuzzle(sink, 0, 1, 4, 0, 0, 1, t, 5);
            com.hexhaki.piece.phoenix.PhoenixStrike.cannonShot(sink, 0, 1, 4 + 3.2 * t, 0, 0, 1, t, 1.0, 5);
            com.hexhaki.piece.phoenix.PhoenixStrike.cannonTrail(sink, 0, 1, 4, 0, 1, 4 + Math.min(64.0, 3.2 * t), 1.0, 1.0, t, 5);
            com.hexhaki.piece.phoenix.PhoenixMoveArt.blueBoom(sink, 0, 1, 40, t, com.hexhaki.piece.phoenix.PhoenixStrike.cannonRadius(1.0), 5);
            check(count[0] + faces, PHOENIX_BUDGET, finite[0], "the phoenix's Phoenix Cannon", t);
        }
        Check.that(com.hexhaki.piece.phoenix.PhoenixStrike.charge(com.hexhaki.piece.phoenix.PhoenixStrike.CANNON_MOST) > 0.99
            && com.hexhaki.piece.phoenix.PhoenixStrike.charge(com.hexhaki.piece.phoenix.PhoenixStrike.CANNON_LEAST) < 0.25
            && com.hexhaki.piece.server.PhoenixMoves.CANNON != com.hexhaki.piece.server.PhoenixMoves.DIVE
            && com.hexhaki.piece.server.PhoenixMoves.DIVE < 420 && com.hexhaki.piece.server.PhoenixMoves.CANNON >= 400,
            "the Phoenix Cannon charges from a fifth to full; its and the Phoenix Brand's messages are the Phoenix's own");
        Check.that(com.hexhaki.piece.server.PhoenixKit.HUMAN.size() == 5 && com.hexhaki.piece.server.PhoenixKit.PHOENIX.size() == 6
            && com.hexhaki.piece.server.PhoenixKit.HUMAN.get(3).key().equals("[V]") && com.hexhaki.piece.server.PhoenixKit.HUMAN.get(4).key().equals("[B] hold")
            && com.hexhaki.piece.server.PhoenixKit.PHOENIX.get(3).key().equals("[V]") && com.hexhaki.piece.server.PhoenixKit.PHOENIX.get(4).key().equals("[B] hold")
            && com.hexhaki.piece.phoenix.PhoenixMoveArt.INFERNO_LAST == com.hexhaki.piece.phoenix.PhoenixMoveArt.INFERNO_FORM
            + com.hexhaki.piece.phoenix.PhoenixMoveArt.INFERNO_KICKS * com.hexhaki.piece.phoenix.PhoenixMoveArt.INFERNO_EVERY
            && com.hexhaki.piece.phoenix.PhoenixMoveArt.blueSize(com.hexhaki.piece.phoenix.PhoenixMoveArt.BLUE_MOST)
            > com.hexhaki.piece.phoenix.PhoenixMoveArt.blueSize(0), "Phoenix Inferno on V, Bluebird held on B (its ball bigger the longer)");
        Check.that(com.hexhaki.piece.server.PhoenixKit.HUMAN.size() == 5 && com.hexhaki.piece.server.PhoenixKit.PHOENIX.size() == 6
            && com.hexhaki.piece.server.PhoenixKit.HUMAN.get(1).key().equals("[X]") && com.hexhaki.piece.server.PhoenixKit.HUMAN.get(2).key().equals("[C]")
            && com.hexhaki.piece.server.PhoenixKit.PHOENIX.get(1).key().equals("[X]") && com.hexhaki.piece.server.PhoenixKit.PHOENIX.get(2).key().equals("[C] hold")
            && com.hexhaki.piece.server.PhoenixKit.MOVES.containsAll(com.hexhaki.piece.server.PhoenixKit.PHOENIX)
            && com.hexhaki.piece.server.PhoenixKit.MOVES.containsAll(com.hexhaki.piece.server.PhoenixKit.HUMAN),
            "the Phoenix's moves: X Fujiazami (the phoenix: the fire tornado), C Talon Slam (the phoenix: Hawk Rush, held), V, B, each form's"
                + " list in the same keys");
        // 3.7.7: M1 held as the phoenix, the flamethrower (its message among the Phoenix's 400 to 419)
        Check.that(com.hexhaki.piece.server.PhoenixKit.PHOENIX.get(5) == com.hexhaki.piece.server.PhoenixKit.FLAMETHROWER
            && com.hexhaki.piece.server.PhoenixKit.FLAMETHROWER.key().equals("[LMB] hold") && !com.hexhaki.piece.server.PhoenixKit.HUMAN.contains(
            com.hexhaki.piece.server.PhoenixKit.FLAMETHROWER) && com.hexhaki.piece.server.PhoenixMoves.FLAME >= 400
            && com.hexhaki.piece.server.PhoenixMoves.FLAME < 420 && com.hexhaki.piece.server.PhoenixMoves.FLAME_HURT > 0.0F
            && com.hexhaki.piece.server.PhoenixMoves.FLAME_RANGE > 10.0, "the phoenix's M1 held: its flamethrower");
        Check.that(com.hexhaki.piece.server.PhoenixKit.PHOENIX.get(1).name().contains("Tornado")
            && com.hexhaki.piece.phoenix.PhoenixBlast.TORNADO_TALL > com.hexhaki.piece.dragon.UoFire.TORNADO_TALL
            && com.hexhaki.piece.phoenix.PhoenixBlast.TORNADO_HIGH > com.hexhaki.piece.dragon.UoFire.TORNADO_HIGH
            && com.hexhaki.piece.server.PhoenixMoves.TORNADO_HURT > 0.0F && com.hexhaki.piece.server.PhoenixMoves.CANNON_HURT
            > com.hexhaki.piece.server.PhoenixMoves.BLUE_HURT && com.hexhaki.piece.server.PhoenixMoves.DIVE_HURT
            > com.hexhaki.piece.server.PhoenixMoves.INFERNO_LAST_HURT, "3.7.5: the phoenix's X a fire tornado bigger than the dragon's; after"
                + " 4.8.2 its V the Phoenix Brand and its B the Phoenix Cannon, harder than the human's");
        Check.that(com.hexhaki.piece.server.PhoenixMoves.FUJI_HURT > 0.0F && com.hexhaki.piece.server.PhoenixMoves.FUJI_RAM_HURT
            > com.hexhaki.piece.server.PhoenixMoves.FUJI_HURT && com.hexhaki.piece.server.PhoenixMoves.TALON_SLAM_HURT
            > com.hexhaki.piece.server.PhoenixMoves.TALON_LEAP_HURT, "the phoenix's moves harder than the human's");
    }

    /** 3.7.2: the clip phoenix_talon's right leg keys match PhoenixMoveArt.talonLeg (the burning leg is drawn where the leg is). */
    static void talonLeg(ZipFile zip) throws Exception {
        String json;
        try (InputStream in = zip.getInputStream(zip.getEntry("assets/hexhaki/player_animation/phoenix_talon.json"))) {
            json = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\{\\s*\"tick\":\\s*(\\d+),\\s*\"easing\":\\s*\"[a-z]+\",\\s*\"rightLeg\":\\s*\\{\\s*\"pitch\":\\s*(-?[0-9.]+)")
            .matcher(json);
        int found = 0;
        while (m.find()) {
            int tick = Integer.parseInt(m.group(1));
            float pitch = Float.parseFloat(m.group(2));
            // after 4.8.2: the clip re-timed with the move (tools/phoenix_anims.py talon: the leap's, the raised leg's and the slam's keys)
            int top = com.hexhaki.piece.phoenix.PhoenixMoveArt.TALON_CROUCH + com.hexhaki.piece.phoenix.PhoenixMoveArt.TALON_RISE;
            int hang = com.hexhaki.piece.phoenix.PhoenixMoveArt.TALON_HANG;
            if (tick == top - 4 || tick == top + hang - 1 || tick == top + hang + 4) {
                found++;
                Check.that(Math.abs(com.hexhaki.piece.phoenix.PhoenixMoveArt.talonLeg(tick) - pitch) < 1.5F,
                    "Talon Slam's burning leg where the clip's leg is at " + tick + " (" + com.hexhaki.piece.phoenix.PhoenixMoveArt.talonLeg(tick) + " vs " + pitch + ")");
            }
        }
        Check.that(found == 3, "phoenix_talon keys its right leg at the leap, the raised leg and the slam (" + found + ")");
    }

    /**
     * Iron Fist's heaviest frames: Galaxy Impact's blast (the dome with its quake, rings, dust and rocks, the force, the galaxy across
     * the ground) and its sky (the galaxy, its streams and the fist at their busiest), Galaxy Divide, the cannonball.
     */
    static void ironArt() {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        double dome = com.hexhaki.piece.ironfist.IronMove.IMPACT_DOME;
        double[] t = new double[4];
        for (int age = 0; age <= 60; age += 2) {
            count[0] = 0;
            double u = Math.min(1.0, age / (double) com.hexhaki.piece.ironfist.IronMove.IMPACT_DOME_TICKS);
            double grow = 1.0 - (1.0 - u) * (1.0 - u);
            com.hexhaki.piece.ironfist.IronArt.point(sink, 0, 0.5, 0, 1.2 + age * 0.3, 1.0, age, 19);
            com.hexhaki.piece.gura.GuraArt.quake(sink, 0, 0, 0, dome, 1.0, age * 0.8, 19);
            com.hexhaki.piece.ironfist.IronArt.dome(sink, 0, 0, 0, Math.max(0.5, dome * grow), 1.0, age, 19);
            for (double reach : new double[] {dome * 1.05, 90.0, 140.0}) {
                com.hexhaki.piece.ironfist.IronArt.groundRing(sink, 0, 0, 0, reach * grow, 0.8);
            }
            // the game's wall of dust (client/ironfist/GalaxyFx.strike), the force still falling and the galaxy across the ground, all at once
            com.hexhaki.piece.ironfist.IronArt.dustWall(sink, 0, 0, 0, dome * grow * 0.96, 6.0 + 8.0 * grow, 0.75, age, 19);
            // (ages from the force landing: the punch was thrown 70 / IMPACT_FALL ticks before)
            double punched = age + 70.0 / com.hexhaki.piece.ironfist.IronMove.IMPACT_FALL;
            com.hexhaki.piece.ironfist.GalaxyArt.force(sink, 0, 70, 0, 70.0, punched, com.hexhaki.piece.ironfist.IronMove.IMPACT_FALL, 1.0, age, 3);
            com.hexhaki.piece.ironfist.GalaxyArt.burst(sink, 0, 70, 0, punched, 1.0);
            com.hexhaki.piece.ironfist.GalaxyArt.bloom(sink, 0, 0, 0, age, age, 23);
            // the rocks in the air at once: the jump's 18 gone by then, three throws of at most 10 (debris caps a throw at 24)
            for (int k = 0; k < 30; k++) {
                com.hexhaki.piece.ironfist.IronArt.thrown(k, 5, 30.0, 12.0, age, t);
                com.hexhaki.piece.ironfist.IronArt.chunk(sink, t[0], t[1], t[2], 0.6, t[3], 5 + k, 1.0);
            }
            check(count[0], finite[0], "Galaxy Impact", age);
            Check.that(count[0] < 9000, "Galaxy Impact's blast stays well under the budget at " + age + " (" + count[0] + ")");
            count[0] = 0;
            com.hexhaki.piece.ironfist.GalaxyArt.Beat sky = new com.hexhaki.piece.ironfist.GalaxyArt.Beat();
            sky.t = com.hexhaki.piece.ironfist.IronMove.IMPACT_TOP + age * 2.5;
            sky.release = 150.0;
            sky.punch = sky.t >= 162.0 ? 162.0 : Double.NaN;
            sky.charge = 0.7;
            sky.sinceHit = 2.0;
            com.hexhaki.piece.ironfist.GalaxyArt.scene(sink, sky, 0, 70, 0, -0.45, 72, -0.2, 72.0, age, 23);
            com.hexhaki.piece.ironfist.IronArt.fistGlow(sink, -0.45, 72, -0.2, 1.0, age, 17);
            check(count[0], finite[0], "Galaxy Impact's sky", age);
            Check.that(count[0] < 9000, "Galaxy Impact's sky stays well under the budget at " + sky.t + " (" + count[0] + ")");
            count[0] = 0;
            double flown = Math.min(1.0, age / 5.0);
            com.hexhaki.piece.ironfist.IronArt.divideBeam(sink, 0, 2, 1, 0, 2, 40, flown, Math.max(0.0, age - 5.0) / 10.0, age, 13);
            com.hexhaki.piece.ironfist.IronArt.divideSplit(sink, 0, 2, 40, 0, 1, 20.0, age % (com.hexhaki.piece.ironfist.IronMove.DIVIDE_SPLIT + 1), age, 13);
            com.hexhaki.piece.ironfist.IronArt.cannonball(sink, 0, 2, age * 4.0, 0.85, age, age, 3);
            com.hexhaki.piece.ironfist.IronArt.trail(sink, 0, 2, age * 4.0, 0, 0, 1, 4.2, 0.85, age, 3);
            com.hexhaki.piece.ironfist.IronArt.afterimages(sink, 0, 1.3, 0, 0, 1, Math.min(1.0, age / 40.0), age, 15);
            com.hexhaki.piece.ironfist.IronArt.pressure(sink, 0, 1.5, 3, 0, 0, 1, 2.4, age % 8, 8.0);
            check(count[0], finite[0], "Galaxy Divide, Meteor Fist and the barrage", age);
            // the punches' chain: a few blows landing at once, coated, from a few players
            count[0] = 0;
            for (int k = 0; k < 8; k++) {
                int step = k % 4;
                com.hexhaki.piece.ironfist.IronArt.blow(sink, k, 1.5, 3, 0, 0.2, 0.98, step, k % 3 != 2, true,
                    (age * 0.25 + k) % (com.hexhaki.piece.ironfist.IronArt.BLOW_LIFE[step] + 1), 31 + k);
            }
            check(count[0], finite[0], "the punches", age);
            Check.that(count[0] < 4000, "eight blows of the punches at once stay small at " + age + " (" + count[0] + ")");
        }
    }

    /**
     * The Six Powers' own art: four fighters' Moon Walk kicks, a breakdance at full charge and four blades in flight (Armament Haki on,
     * the widest) with the bodies they cut, all at once, finite and inside the budget.
     */
    static void sixArt() {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        double widest = com.hexhaki.piece.sixpowers.Rankyaku.width(1.0, true);
        for (int age = 0; age <= 16; age++) {
            count[0] = 0;
            for (int k = 0; k < 4; k++) {
                com.hexhaki.piece.sixpowers.SixArt.geppo(sink, k, 3, 0, (age + k) % 11, k, k % 2 == 0, 5 + k);
            }
            com.hexhaki.piece.sixpowers.SixArt.charge(sink, 0, 0, 0, 1.0, age * 3.0, true, 9);
            for (int k = 0; k < 4; k++) {
                double dy = -0.3 * k;
                double l = Math.sqrt(1.0 + dy * dy);
                double[] f = com.hexhaki.piece.sixpowers.Rankyaku.frame(0, dy / l, 1.0 / l);
                com.hexhaki.piece.sixpowers.SixArt.blade(sink, 0, 1.15, age * 2.2, 0, dy / l, 1.0 / l, f[0], f[1], f[2], widest, age + k,
                    Math.max(0.0, (age - 13) / 3.0), true, 7 + k);
                com.hexhaki.piece.sixpowers.SixArt.cut(sink, k, 1.1, 8, 0, dy / l, 1.0 / l, f[0], f[1], f[2], age % 9, true, 3 + k);
            }
            check(count[0], 6000, finite[0], "the Six Powers' own art", age);
        }
    }

    /**
     * Black Leg's Diable Jambe: two burning legs close up (swung and still, red and blue), their swings' fire and their blows' bursts stay
     * finite and within a phone's budget at every age, and the fire dies to nothing as it is put out.
     */
    static void legFire() {
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        for (int age = 0; age <= 16; age++) {
            count[0] = 0;
            for (int k = 0; k < 2; k++) { // two burning fighters at each other, close
                double swing = k * 0.6;
                com.hexhaki.piece.blackleg.LegFire.leg(sink, 0.2 * k, -0.9, 1.2, 0.2 * k + 0.1, -1.25, 1.5, swing, 0.1, swing, 1.0, age * 1.3, k == 1,
                    3 + k);
                com.hexhaki.piece.blackleg.LegFire.scorch(sink, k, 0.0, 2.0, 0.0, 0.0, 1.0, age * 0.7, k == 1, 9 + k);
                double[] a = com.hexhaki.piece.blackleg.LegFire.arc(com.hexhaki.piece.style.StyleMove.BL_NECK, k == 1, k);
                com.hexhaki.piece.blackleg.LegFire.swipe(sink, 0.0, a[4] - 1.62, 0.5 * k, 0.0, 1.0, a[0], a[1], a[2], a[3], age * 0.6, k == 1,
                    13 + k);
            }
            check(count[0], 16000, finite[0], "Diable Jambe's fire", age);
        }
        for (int age = 0; age <= 11; age++) {
            count[0] = 0;
            for (int k = 0; k < 3; k++) { // Sky Walk: three burning strides up the air in a row, each a few ticks after the last
                com.hexhaki.piece.blackleg.LegFire.leg(sink, 0.1, -0.9 + 0.6 * k, 1.2, 0.1, -1.25 + 0.6 * k, 1.5, 0.0, -0.2, 0.0, 1.0, age, false, 3);
                com.hexhaki.piece.blackleg.LegFire.stride(sink, 0.0, -1.6 + 0.6 * k, 1.0 + 0.8 * k, age - 4.0 * k, k, k == 2, 20 + k);
            }
            check(count[0], 16000, finite[0], "Sky Walk's burning strides", age);
        }
        Check.that(com.hexhaki.piece.blackleg.LegFire.power(com.hexhaki.piece.blackleg.LegFire.CATCH, false) > 0.99,
            "the leg is fully alight once it has caught");
        Check.that(com.hexhaki.piece.blackleg.LegFire.power(com.hexhaki.piece.blackleg.LegFire.CATCH, true) < 0.01,
            "the leg's fire is gone once it has died");
        count[0] = 0;
        com.hexhaki.piece.blackleg.LegFire.leg(sink, 0, -0.9, 1.2, 0, -1.25, 1.5, 0, 0, 0, 0.0, 5, false, 1);
        com.hexhaki.piece.blackleg.LegFire.scorch(sink, 0, 0, 2, 0, 0, 1, com.hexhaki.piece.blackleg.LegFire.SCORCH_LIFE, false, 1);
        com.hexhaki.piece.blackleg.LegFire.swipe(sink, 0, 0, 2, 0, 1, 1.3, 0, 90, -90, com.hexhaki.piece.blackleg.LegFire.SWIPE_LIFE, false, 1);
        com.hexhaki.piece.blackleg.LegFire.stride(sink, 0, -1.6, 1, com.hexhaki.piece.blackleg.LegFire.STRIDE_LIFE, 0, false, 1);
        Check.that(count[0] == 0, "a leg put out, a spent burst, a spent swing and a spent stride draw nothing");
    }

    static void check(int quads, boolean finite, String what, int age) {
        check(quads, 16000, finite, what, age);
    }

    static void check(int quads, int budget, boolean finite, String what, int age) {
        Check.that(finite, what + " is finite at " + age);
        Check.that(quads < budget, what + " fits a phone's budget at " + age + " (" + quads + " quads)");
    }

    /**
     * 4.6.7 (the owner, item 18: the full forms "don't really demonstrate pain"): the flinch sharp at the blow and gone by the end of the
     * hurt time; rearing in the air, cowering standing (a tail on the ground never sunk into it); a person's grunt told from other
     * sounds; the forms' cries are registered events of Minecraft's sounds.
     */
    static void formPain() throws Exception {
        Check.that(FormPain.flinch(0, 0.0F) == 0.0F && FormPain.flinch(11, 0.0F) == 0.0F, "no flinch unhurt");
        float peak = 0.0F;
        int at = -1;
        for (int since = 0; since < FormPain.HURT; since++) {
            float f = FormPain.flinch(FormPain.HURT - since, 0.0F);
            Check.that(f >= 0.0F && f <= 1.0F, "flinch within 0..1");
            if (f > peak) {
                peak = f;
                at = since;
            }
        }
        Check.that(at == 1 && peak > 0.7F, "the flinch peaks a tick after the blow: " + at + " " + peak);
        for (int since = 1; since < FormPain.HURT - 1; since++) {
            Check.that(FormPain.flinch(FormPain.HURT - since, 0.0F) > FormPain.flinch(FormPain.HURT - since - 1, 0.0F),
                "it eases out after the peak");
        }
        Check.that(FormPain.flinch(1, 0.99F) < 0.02F, "gone by the end of the hurt time");
        Check.that(FormPain.rear(0.0F) == 1.0F && FormPain.rear(1.0F) < 0.0F, "rears in the air, cowers standing");
        Check.that(FormPain.humanHurt("minecraft", "entity.player.hurt") && FormPain.humanHurt("minecraft", "entity.player.hurt_on_fire")
            && !FormPain.humanHurt("minecraft", "entity.player.attack.strong") && !FormPain.humanHurt("hexhaki", "entity.player.hurt"),
            "a person's hurt grunt told from other sounds");
        String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        for (String cry : FormPain.SOUNDS) {
            int i = json.indexOf("\"" + cry + "\"");
            Check.that(i >= 0 && json.indexOf("\"minecraft:entity.", i) > i && json.indexOf("\"minecraft:entity.", i) < i + 400,
                cry + ": a creature's hurt sound of Minecraft's");
        }
    }

    /**
     * 4.9.2 (the owner: "Tori Tori No mi's wings in untransformed state still feel like paper sheets with horrible animation the flapping
     * is attrocious"): the arms' wings fold on the upstroke only, the outer wing past the wrist turned toward the body's tail (the root
     * untouched); laid onto the arm's line (its own rise all but taken out); folding back and a little down upright, down the body leaning
     * into the flight; shaded as a solid thing (the lit face brighter, the face turned away darker, never under the glow kept).
     */
    static void armWings() {
        Check.that(com.hexhaki.piece.phoenix.PhoenixForm.foldFor(0.0F) == 0.0F && com.hexhaki.piece.phoenix.PhoenixForm.foldFor(-9.0F) == 0.0F
            && com.hexhaki.piece.phoenix.PhoenixForm.foldFor(com.hexhaki.piece.phoenix.PhoenixForm.FOLD_SPEED) == 1.0F,
            "the wing folds only on the upstroke, all the way when the arm rises fast");
        // a wing along +x from the root (0, 0, 0), 10 long: a point by the root and the tip
        float[] pos = {1.0F, 0.0F, 0.0F, 10.0F, 0.0F, 0.0F};
        float[] nrm = {0.0F, -1.0F, 0.0F, 0.0F, -1.0F, 0.0F};
        com.hexhaki.piece.phoenix.PhoenixForm.fold(pos, nrm, 2, 0.0F, 0.0F, 0.0F, 1.0F, 10.0F, 1.0F, 0.0F, 1.0F);
        Check.that(pos[0] == 1.0F && pos[2] == 0.0F, "by the root the wing is never folded");
        Check.that(pos[5] > 3.0F && pos[3] < 10.0F && Math.abs(pos[4]) < 1.0E-4F, "the tip folded back toward the tail (" + pos[3] + ", " + pos[5] + ")");
        Check.that(Math.abs(nrm[4] + 1.0F) < 1.0E-4F, "its face turned with it (about the axis square to the fold)");
        // the right side (span -1) folds the same way
        float[] right = {-10.0F, 0.0F, 0.0F};
        com.hexhaki.piece.phoenix.PhoenixForm.fold(right, new float[] {0.0F, -1.0F, 0.0F}, 1, 0.0F, 0.0F, 0.0F, -1.0F, 10.0F, 1.0F, 0.0F, 1.0F);
        Check.that(right[2] > 3.0F && right[0] > -10.0F, "the other wing folds back as well (" + right[0] + ", " + right[2] + ")");
        // laid on the arm: a wing rising 40 degrees keeps under a sixth of it
        double r = Math.toRadians(40.0);
        float[] tip = {(float) (10.0 * Math.cos(r)), (float) (-10.0 * Math.sin(r)), 0.0F};
        float rise = com.hexhaki.piece.phoenix.PhoenixForm.rise(0.0F, 0.0F, tip[0], tip[1]);
        Check.near(rise, r, 1.0E-4, "the wing's own rise read off its tip");
        com.hexhaki.piece.phoenix.PhoenixForm.level(tip, new float[] {0.0F, -1.0F, 0.0F}, 1, 0.0F, 0.0F, 1.0F, rise);
        float left = com.hexhaki.piece.phoenix.PhoenixForm.rise(0.0F, 0.0F, tip[0], tip[1]);
        Check.near(left, r * (1.0 - com.hexhaki.piece.phoenix.PhoenixForm.LEVEL), 1.0E-3, "laid onto the arm: its own rise all but gone");
        Check.near(Math.hypot(tip[0], tip[1]), 10.0, 1.0E-3, "the wing as long as it was");
        // where the fold goes: upright, back more than down; lying into the flight, down the body more than its back
        float[] upright = com.hexhaki.piece.phoenix.PhoenixForm.tail(4.0F);
        float[] flat = com.hexhaki.piece.phoenix.PhoenixForm.tail(66.0F);
        Check.that(upright[1] > upright[0] && upright[0] > 0.0F, "hovering upright the wings fold back and a little down");
        Check.that(flat[0] > 1.0F && Math.abs(flat[1]) < 0.1F, "lying into the flight they fold down the body (never up over its back)");
        // shaded: the lit face brighter than the face turned from the light; a face seen from behind taken as its other side
        float[] l = com.hexhaki.piece.phoenix.PhoenixLook.ARM_LIGHT;
        float lit = com.hexhaki.piece.phoenix.PhoenixLook.armShade(l[0], l[1], l[2], l[0], l[1], l[2], l);
        float dark = com.hexhaki.piece.phoenix.PhoenixLook.armShade(-l[0], -l[1], -l[2], -l[0], -l[1], -l[2], l);
        float flipped = com.hexhaki.piece.phoenix.PhoenixLook.armShade(l[0], l[1], l[2], -l[0], -l[1], -l[2], l);
        Check.that(lit > 0.95F && dark < lit - 0.3F && dark >= com.hexhaki.piece.phoenix.PhoenixLook.ARM_GLOW, "lit bright, the far side darker, "
            + "never under its glow (" + lit + ", " + dark + ")");
        Check.that(Math.abs(flipped - dark) < 1.0E-5F, "a wing seen from its other side shows that side's shade (an underside from below: dark)");
    }

    public static void main(String[] args) throws Exception {
        formPain();
        armWings();
        Path jar;
        try (var files = Files.list(Path.of("build"))) {
            // 4.3.4: the jar just built (the newest: older versions may still lie in build/)
            jar = files.filter(p -> p.getFileName().toString().matches("hexpiece-.*\\.jar"))
                .max(java.util.Comparator.comparingLong(p -> p.toFile().lastModified())).orElseThrow();
        }
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            ZipEntry entry = zip.getEntry("assets/hexhaki/dragon/seiryu.sry");
            Check.that(entry != null, "the jar carries the dragon");
            Check.that(zip.getEntry("assets/hexhaki/textures/piece/dragon/seiryu.png") != null, "and its texture");
            Check.that(zip.getEntry("assets/hexhaki/textures/item/uo_uo_no_mi.png") != null, "and the fruit's icon");
            Check.that(zip.getEntry("assets/hexhaki/textures/item/hie_hie_no_mi.png") != null
                && zip.getEntry("assets/hexhaki/models/item/hie_hie_no_mi.json") != null, "the Ice fruit's icon and model");
            Check.that(zip.getEntry("assets/hexhaki/textures/item/noro_noro_no_mi.png") != null
                && zip.getEntry("assets/hexhaki/models/item/noro_noro_no_mi.json") != null, "the Noro fruit's icon and model");
            Check.that(zip.getEntry("assets/hexhaki/textures/item/supa_supa_no_mi.png") != null
                && zip.getEntry("assets/hexhaki/models/item/supa_supa_no_mi.json") != null, "the Supa fruit's icon and model");
            Check.that(zip.getEntry("assets/hexhaki/textures/item/horo_horo_no_mi.png") != null
                && zip.getEntry("assets/hexhaki/models/item/horo_horo_no_mi.json") != null, "the Horo fruit's icon and model");
            Check.that(zip.getEntry("assets/hexhaki/textures/mob_effect/gloom.png") != null, "Gloom's icon");
            // 3.4.5: Broken Bones' icon and the owner's X-ray sheet (tools/bones_texture.py: 12 frames, 4 across, 3 down, 356 x 358 each)
            Check.that(zip.getEntry("assets/hexhaki/textures/mob_effect/broken_bones.png") != null, "Broken Bones' icon");
            ZipEntry bones = zip.getEntry("assets/hexhaki/textures/gui/broken_bones.png");
            Check.that(bones != null, "the owner's bone-fracture X-ray in the jar");
            try (InputStream in = zip.getInputStream(bones)) {
                java.awt.image.BufferedImage sheet = javax.imageio.ImageIO.read(in);
                Check.that(sheet.getWidth() == 356 * 4 && sheet.getHeight() == 358 * 3 && sheet.getColorModel().hasAlpha(),
                    "the X-ray sheet: 12 frames of 356 x 358 with its black see-through");
                Check.that((sheet.getRGB(2, 2) >>> 24) == 0, "the X-ray's black background clear");
            }
            Check.that(zip.getEntry("assets/hexhaki/textures/item/ito_ito_no_mi.png") != null
                && zip.getEntry("assets/hexhaki/models/item/ito_ito_no_mi.json") != null, "the Ito fruit's icon and model");
            // 3.6.9: the owner's phoenix (tools/phoenix_bake.py), its icon and model
            Check.that(zip.getEntry("assets/hexhaki/textures/item/tori_tori_no_mi.png") != null
                && zip.getEntry("assets/hexhaki/models/item/tori_tori_no_mi.json") != null
                && zip.getEntry("assets/hexhaki/textures/piece/phoenix/marco.png") != null, "the Phoenix fruit's icon, model and atlas");
            try (InputStream in = zip.getInputStream(zip.getEntry("assets/hexhaki/phoenix/marco.sry"))) {
                phoenix(com.hexhaki.piece.dragon.DragonModel.read(in));
            }
            try (InputStream in = zip.getInputStream(zip.getEntry("assets/hexhaki/phoenix/marco_full.sry"))) {
                phoenixEyes(com.hexhaki.piece.dragon.DragonModel.read(in));
            }
            // 3.9.4: the owner's Itsumade (tools/itsumade_bake.py), its icon and model
            Check.that(zip.getEntry("assets/hexhaki/textures/item/itsu_itsu_no_mi.png") != null
                && zip.getEntry("assets/hexhaki/models/item/itsu_itsu_no_mi.json") != null
                && zip.getEntry("assets/hexhaki/textures/piece/itsumade/itsumade.png") != null
                && zip.getEntry("assets/hexhaki/player_animation/itsu_form.json") != null
                && zip.getEntry("assets/hexhaki/player_animation/itsu_unform.json") != null, "the Itsumade's icon, model, atlas and clips");
            try (InputStream in = zip.getInputStream(zip.getEntry("assets/hexhaki/itsumade/itsumade.sry"))) {
                itsumade(com.hexhaki.piece.dragon.DragonModel.read(in));
                itsuOmens();
                itsuBeam();
                itsuSash();
            }
            {
                talonLeg(zip);
            }
            Check.that(zip.getEntry("assets/hexhaki/textures/item/mochi_mochi_no_mi.png") != null
                && zip.getEntry("assets/hexhaki/models/item/mochi_mochi_no_mi.json") != null, "the Mochi fruit's icon and model");
            try (InputStream in = zip.getInputStream(entry)) {
                model = DragonModel.read(in);
            }
        }
        shape = new DragonForm.Shape(model);
        keys();
        fire();
        lightTravel();
        guraQuakes();
        guraUltimate();
        maguMagma();
        hieIce();
        noroPhotons();
        supaCuts();
        horoGhosts();
        itoStrings();
        mochiArt();
        ironArt();
        sixArt();
        legFire();
        Check.that(model.parts.length == 6 && model.bones() >= 92, "every mesh and bone of the owner's model");
        for (String clip : new String[] {"idle", "form", "unform"}) {
            Check.that(model.clips.get(clip) != null, "the take " + clip);
        }
        Check.near(model.clips.get("form").seconds(), DragonForm.FORM_TICKS / 20.0, 0.051, "the transformation is its take's length");
        Check.near(model.clips.get("unform").seconds(), DragonForm.UNFORM_TICKS / 20.0, 0.051, "the way back is its take's length");
        int glow = 0;
        for (DragonModel.Part part : model.parts) {
            glow += part.kind == DragonModel.GLOW ? 1 : 0;
        }
        Check.that(glow == 2, "the two flames are drawn as fire");

        // the hover over the player: at least six players tall, the claws at the feet, the head over the player's
        float[] lo = {1e9F, 1e9F, 1e9F};
        float[] hi = {-1e9F, -1e9F, -1e9F};
        for (float t = 0.0F; t < model.clips.get("idle").seconds(); t += 0.25F) {
            float[][] p = placed(DragonForm.DRAGON, 0.0F, t, 0.0F, 0.0F);
            for (float[] part : p) {
                for (int v = 0; v < part.length; v += 3) {
                    for (int k = 0; k < 3; k++) {
                        lo[k] = Math.min(lo[k], part[v + k]);
                        hi[k] = Math.max(hi[k], part[v + k]);
                    }
                }
            }
        }
        Check.that(hi[1] - lo[1] >= 6.0F * 1.8F, "the hover is at least six players tall (" + (hi[1] - lo[1]) + " blocks)");
        Check.that(lo[1] >= -0.35F, "the claws never hang under the player's feet (" + lo[1] + ")");
        Check.that(hi[2] - lo[2] >= 20.0F, "and long (" + (hi[2] - lo[2]) + " blocks)");

        // no jumps: the transformation's end is the hover's start; the hover's start is the way back's
        Check.that(gap(placed(DragonForm.FORMING, model.clips.get("form").seconds(), 0.0F, 0.0F, 0.0F),
            placed(DragonForm.DRAGON, 0.0F, 0.0F, 0.0F, 0.0F)) < 0.6F, "the transformation lands in the hover");
        for (float hover : new float[] {0.0F, 0.7F, 1.9F}) {
            for (float fly : new float[] {0.0F, 0.6F, 1.0F}) {
                Check.that(gap(placed(DragonForm.DRAGON, 0.0F, hover, fly, hover), placed(DragonForm.UNFORMING, 0.0F, hover, fly, hover)) < 0.02F,
                    "the way back starts where the dragon is (hover " + hover + ", flight " + fly + ")");
            }
        }
        float loop = model.clips.get("idle").seconds();
        Check.that(gap(placed(DragonForm.DRAGON, 0.0F, 0.0F, 0.0F, 0.0F), placed(DragonForm.DRAGON, 0.0F, loop, 0.0F, 0.0F)) < 0.05F,
            "the hover loops without a seam");
        // smooth in time and in the flight's blend (at 40 frames a second: no vertex further than the takes' own fastest)
        for (int phase : new int[] {DragonForm.FORMING, DragonForm.UNFORMING}) {
            float length = DragonForm.length(phase) / 20.0F;
            float[][] before = placed(phase, 0.0F, 1.0F, 0.0F, 0.0F);
            for (float t = 0.025F; t <= length; t += 0.025F) {
                float[][] now = placed(phase, t, 1.0F, 0.0F, 0.0F);
                Check.that(gap(before, now) < 4.5F, "phase " + phase + " moves smoothly at " + t + " s");
                before = now;
            }
        }
        // the flight uncoils the 65-block body: its tail's tip sweeps about 60 blocks over the whole blend, a few each twentieth, and
        // never jumps (a step far out of line with the one before would be a rotation taking the long way round)
        float[][] before = placed(DragonForm.DRAGON, 0.0F, 1.0F, 0.0F, 1.0F);
        float last = -1.0F;
        for (float fly = 0.05F; fly <= 1.0001F; fly += 0.05F) {
            float[][] now = placed(DragonForm.DRAGON, 0.0F, 1.0F, fly, 1.0F);
            float step = gap(before, now);
            Check.that(step < 5.0F, "the flight blends in smoothly at " + fly + " (" + step + ")");
            Check.that(last < 0.0F || step < last * 1.6F + 0.3F, "and evenly at " + fly + " (" + step + " after " + last + ")");
            last = step;
            before = now;
        }

        // 2.7.0 (the owner: "careful with the cape, the body cant clip through"): in flight the mantle never enters the body's tube
        // (its radius the body mesh's half height about the straight bind's spine), at any moment of the wave, blended in or full
        int coat = -1;
        int bodyPart = -1;
        for (int i = 0; i < model.parts.length; i++) {
            coat = model.parts[i].name.equals("coat") ? i : coat;
            bodyPart = model.parts[i].name.equals("body") ? i : bodyPart;
        }
        DragonModel.Part body = model.parts[bodyPart];
        float radius = 0.0F;
        for (int v = 0; v < body.vertices(); v++) {
            if (Math.abs(body.pos[v * 3]) < 1.2F) {
                radius = Math.max(radius, Math.abs(body.pos[v * 3 + 1]));
            }
        }
        String[] spine = new String[25];
        spine[0] = "Body_Chest";
        spine[1] = "Body_Pelvis";
        for (int i = 1; i <= 23; i++) {
            spine[i + 1] = String.format("Body_%02d", i);
        }
        for (float fly : new float[] {0.5F, 0.75F, 1.0F}) {
            for (float age = 0.0F; age < 1.6F; age += 0.1F) {
                DragonPose pose = new DragonPose(model);
                DragonForm.pose(model, shape, pose, DragonForm.DRAGON, 0.0F, 1.0F, fly, age, new float[3]);
                float[][] points = new float[spine.length][3];
                for (int i = 0; i < spine.length; i++) {
                    pose.origin(model.bone(spine[i]), points[i]);
                }
                DragonModel.Part mantle = model.parts[coat];
                float[] pos = new float[mantle.vertices() * 3];
                pose.skin(mantle, pos, new float[pos.length]);
                float nearest = Float.MAX_VALUE;
                for (int v = 0; v < pos.length; v += 3) {
                    for (int i = 0; i + 1 < spine.length; i++) {
                        nearest = Math.min(nearest, segment(pos, v, points[i], points[i + 1]));
                    }
                }
                Check.that(nearest >= radius, "the mantle stays out of the body (flight " + fly + ", " + age + " s: " + nearest + " < " + radius + ")");
            }
        }

        // 2.7.2: the jaw and the bite: the jaw opens (the mouth moves), the bite never jumps and ends back on the hover exactly
        Check.that(gap(posed(0.0F, -1.0F), posed(1.0F, -1.0F)) > 0.5F, "the jaw opens");
        Check.that(gap(posed(0.0F, -1.0F), posed(0.0F, 1.0F)) < 0.01F, "the bite ends where the hover is");
        float[][] was = posed(0.0F, 0.0F);
        Check.that(gap(posed(0.0F, -1.0F), was) < 0.01F, "the bite starts where the hover is");
        for (float b = 0.025F; b <= 1.0001F; b += 0.025F) {
            float[][] now = posed(0.0F, b);
            Check.that(gap(was, now) < 2.5F, "the bite moves smoothly at " + b);
            was = now;
        }

        // out of the chest and back into it
        float[] chest = {0.0F, 1.0F, 0.0F};
        Check.that(far(placed(DragonForm.FORMING, 0.0F, 0.0F, 0.0F, 0.0F), chest) < 1.6F, "the dragon starts inside the player");
        Check.that(far(placed(DragonForm.UNFORMING, DragonForm.UNFORM_TICKS / 20.0F, 1.0F, 0.0F, 0.0F), chest) < 1.6F,
            "and ends inside the player");
        Check.that(!DragonForm.humanHidden(DragonForm.FORMING, 0.0F) && DragonForm.humanHidden(DragonForm.DRAGON, 0.0F)
            && !DragonForm.humanHidden(DragonForm.UNFORMING, DragonForm.UNFORM_TICKS / 20.0F), "the human until it comes out, after it goes in");
        Check.that(DragonForm.grow(DragonForm.FORMING, DragonForm.HUMAN_GONE_AT) > 0.1F, "the human goes once the dragon outgrows it");

        // Minecraft's facing: yaw 0 looks to +z, 90 to -x (the model's front is its +z: the third column)
        float[] place = new float[12];
        DragonForm.placement(shape.hoverHead, new float[3], 1.0F, 0.0F, 0.0F, 0.0F, place);
        Check.that(place[2 * 4 + 2] > 0.99F * DragonForm.SCALE, "yaw 0: the front to +z");
        DragonForm.placement(shape.hoverHead, new float[3], 1.0F, 90.0F, 0.0F, 0.0F, place);
        Check.that(place[0 * 4 + 2] < -0.99F * DragonForm.SCALE && Math.abs(place[2 * 4 + 2]) < 1e-4, "yaw 90: the front to -x");
        DragonForm.placement(shape.hoverHead, new float[3], 1.0F, 0.0F, 30.0F, 0.0F, place);
        Check.that(place[1 * 4 + 2] < -0.49F * DragonForm.SCALE, "looking down pitches the front down");
        Check.near(DragonForm.flightTarget(0.0), 0.0, 1e-6, "no flight standing still");
        Check.near(DragonForm.flightTarget(0.55), 1.0, 1e-6, "all of it at creative flight's pace");
        wave();
        Check.done("DragonTests");
    }

    /**
     * 2.7.6 (the owner: the fire "coming from inside the mouth not from anywhere else", "bright and glowy", "all of it must be 3d"):
     * the roar opens the jaw wide and the inside of the gape lies between the jaws behind the closed mouth's tip; the breath's first
     * fire is born there, small enough for the gape, and its far end is out along the aim; every move's quads are finite, the same
     * each time for the same moment, and within a budget a phone can draw; the bands are hot to cold in order.
     */
    static void fire() {
        Check.that(DragonForm.jawAngle(0.0F, -1.0F) == 0.0F && DragonForm.jawAngle(1.0F, -1.0F) >= 55.0F, "the roar throws the jaw wide");
        DragonPose pose = new DragonPose(model);
        float[] anchor = new float[3];
        DragonForm.pose(model, shape, pose, DragonForm.DRAGON, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, -1.0F, anchor);
        float[] in = new float[6];
        Check.that(DragonForm.mouth(shape, pose, DragonForm.jawAngle(1.0F, -1.0F), in), "the dragon has a mouth");
        Check.near(Math.sqrt(in[3] * in[3] + in[4] * in[4] + in[5] * in[5]), 1.0, 1.0E-4, "the mouth's way is a direction");
        int jaw = model.bone("jaw");
        float[] g = pose.global;
        double hinge = Math.sqrt(Math.pow(in[0] - g[jaw * 12 + 3], 2) + Math.pow(in[1] - g[jaw * 12 + 7], 2) + Math.pow(in[2] - g[jaw * 12 + 11], 2));
        Check.near(hinge, DragonForm.MOUTH_DEEP, 1.0E-3, "the fire starts inside the gape, behind the jaw's tip");
        // the open jaw's way and the mouth's way are half the opening apart (the mouth's middle)
        double jx = g[jaw * 12 + 2];
        double jy = g[jaw * 12 + 6];
        double jz = g[jaw * 12 + 10];
        double jl = Math.sqrt(jx * jx + jy * jy + jz * jz);
        double apart = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, (jx * in[3] + jy * in[4] + jz * in[5]) / jl))));
        Check.near(apart, DragonForm.jawAngle(1.0F, -1.0F) / 2.0, 1.0, "the fire leaves between the jaws");

        // the breath, the mouth 30 blocks ahead of the eye looking along +z
        double[] mouth = {0.0, -2.0, 30.0};
        double[] way = {0.0, -0.6, 0.8};
        com.hexhaki.piece.dragon.UoFire.Aim aim = (ago, out) -> {
            out[0] = mouth[0];
            out[1] = mouth[1];
            out[2] = mouth[2];
            out[3] = 0.0;
            out[4] = 0.0;
            out[5] = 1.0;
            out[6] = way[0];
            out[7] = way[1];
            out[8] = way[2];
        };
        double[] box = {1e9, 1e9, 1e9, -1e9, -1e9, -1e9};
        int[] count = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (int k = 0; k < 12; k++) {
                finite[0] &= Double.isFinite(xyz[k]);
                box[k % 3] = Math.min(box[k % 3], xyz[k]);
                box[3 + k % 3] = Math.max(box[3 + k % 3], xyz[k]);
            }
        };
        // a moment after it starts: all of it is still at the mouth (within the gape and the first blocks out of it)
        com.hexhaki.piece.dragon.UoFire.breath(sink, aim, 0.4, -1.0, 35.0, 3);
        Check.that(count[0] > 0 && finite[0], "the breath starts at once");
        double far = Math.max(Math.abs(box[3] - mouth[0]), Math.abs(box[0] - mouth[0]));
        Check.that(far < 2.5 && box[1] > mouth[1] - 2.5 && box[5] < mouth[2] + 3.0 && box[2] > mouth[2] - 2.5,
            "the breath's first fire is at the mouth, nowhere else (" + java.util.Arrays.toString(box) + ")");
        // in full: out to the aim's end, within the budget
        java.util.Arrays.fill(box, 0, 3, 1e9);
        java.util.Arrays.fill(box, 3, 6, -1e9);
        count[0] = 0;
        com.hexhaki.piece.dragon.UoFire.breath(sink, aim, 20.0, -1.0, 35.0, 3);
        Check.that(finite[0] && box[5] > mouth[2] + 30.0, "the breath reaches out along the aim (" + box[5] + ")");
        Check.that(count[0] < 16000, "the breath fits a phone's budget (" + count[0] + " quads)");
        int full = count[0];
        count[0] = 0;
        com.hexhaki.piece.dragon.UoFire.breath(sink, aim, 20.0, -1.0, 35.0, 3);
        Check.that(count[0] == full, "the same moment draws the same fire");
        // the rest: finite, within budget
        String[] moves = {"orb", "blast", "explosion", "air", "airBurst", "tornado", "bite"};
        for (String move : moves) {
            for (double age = 0.0; age <= 30.0; age += 2.5) {
                count[0] = 0;
                switch (move) {
                    case "orb" -> com.hexhaki.piece.dragon.UoFire.orb(sink, aim, age * 2.0, Math.min(1.0, age / 30.0), 5);
                    case "blast" -> com.hexhaki.piece.dragon.UoFire.fireball(sink, 0, 0, 20 + age, 0, 0, 3.6, 2.4, age, age * 3.6, true, 5);
                    case "explosion" -> com.hexhaki.piece.dragon.UoFire.explosion(sink, 0, -3, 25, 8.0, age, 5);
                    case "air" -> com.hexhaki.piece.dragon.UoFire.airShot(sink, 0, 0, 10 + age, 0, 0, 4.2, 1.3, age, age * 4.2, 5);
                    case "airBurst" -> com.hexhaki.piece.dragon.UoFire.airBurst(sink, 0, 0, 12, 0, 0, 1, 1.6, age / 3.0, 5);
                    case "tornado" -> com.hexhaki.piece.dragon.UoFire.tornado(sink, 0, -3, 20, age, Math.min(1.0, age / 6.0), 5);
                    default -> com.hexhaki.piece.dragon.UoFire.bite(sink, aim, age / 30.0, 5);
                }
                Check.that(finite[0], move + " is finite at " + age);
                Check.that(count[0] < 16000, move + " fits a phone's budget at " + age + " (" + count[0] + " quads)");
            }
        }
        // 2.7.7 (the owner: Blast Breath "a longer line of fire, like wayyyy longer"): as it bursts 35 blocks out, its whole way burns
        java.util.Arrays.fill(box, 0, 3, 1e9);
        java.util.Arrays.fill(box, 3, 6, -1e9);
        count[0] = 0;
        com.hexhaki.piece.dragon.UoFire.line(sink, 0, 0, 5, 0, 0, 1, 3.2, 35.0 / 3.2, 35.0, 1.05, 14.0, 0, 0, 0, 9);
        Check.that(finite[0] && box[2] < 5.0 + 3.0 && box[5] > 5.0 + 32.0, "Blast Breath's line of fire runs its whole way (" + box[2] + " to "
            + box[5] + ")");
        Check.that(count[0] < 16000, "the line fits a phone's budget (" + count[0] + " quads)");
        count[0] = 0;
        com.hexhaki.piece.dragon.UoFire.line(sink, 0, 0, 5, 0, 0, 1, 3.2, 35.0 / 3.2 + 15.0, 35.0, 1.05, 14.0, 0, 0, 0, 9);
        Check.that(count[0] == 0, "and burns out after");
        int[] bands = com.hexhaki.piece.dragon.FireMesh.BAND;
        for (int i = 1; i < bands.length; i++) {
            int a = bands[i - 1];
            int b = bands[i];
            Check.that(((a >> 16) & 255) + ((a >> 8) & 255) + (a & 255) < ((b >> 16) & 255) + ((b >> 8) & 255) + (b & 255),
                "the fire's bands brighten from cold to hot");
        }
    }

    /** The hovering dragon (model units) with its jaw {@code mouth} open and {@code bite} into its bite. */
    static float[][] posed(float mouth, float bite) {
        DragonPose pose = new DragonPose(model);
        DragonForm.pose(model, shape, pose, DragonForm.DRAGON, 0.0F, 1.0F, 0.0F, 1.0F, mouth, bite, new float[3]);
        float[][] out = new float[model.parts.length][];
        for (int i = 0; i < model.parts.length; i++) {
            out[i] = new float[model.parts[i].vertices() * 3];
            pose.skin(model.parts[i], out[i], new float[out[i].length]);
        }
        return out;
    }

    /** The dragon's points placed at the player's feet (blocks), facing yaw 0. */
    static float[][] placed(int phase, float seconds, float hover, float flight, float age) {
        DragonPose pose = new DragonPose(model);
        float[] anchor = new float[3];
        DragonForm.pose(model, shape, pose, phase, seconds, hover, flight, age, anchor);
        float[] shift = new float[3];
        DragonForm.shift(shape, phase, seconds, shift);
        float[] place = new float[12];
        DragonForm.placement(anchor, shift, DragonForm.grow(phase, seconds), 0.0F, 0.0F, 0.0F, place);
        float[][] out = new float[model.parts.length][];
        for (int i = 0; i < model.parts.length; i++) {
            DragonModel.Part part = model.parts[i];
            float[] pos = new float[part.vertices() * 3];
            float[] nrm = new float[part.vertices() * 3];
            pose.skin(part, pos, nrm);
            for (int v = 0; v < pos.length; v += 3) {
                float x = pos[v];
                float y = pos[v + 1];
                float z = pos[v + 2];
                for (int k = 0; k < 3; k++) {
                    pos[v + k] = place[k * 4] * x + place[k * 4 + 1] * y + place[k * 4 + 2] * z + place[k * 4 + 3];
                }
            }
            out[i] = pos;
        }
        return out;
    }

    /** The distance from point {@code o} of {@code p} to the segment a-b. */
    static float segment(float[] p, int o, float[] a, float[] b) {
        float abx = b[0] - a[0];
        float aby = b[1] - a[1];
        float abz = b[2] - a[2];
        float apx = p[o] - a[0];
        float apy = p[o + 1] - a[1];
        float apz = p[o + 2] - a[2];
        float t = Math.max(0.0F, Math.min(1.0F, (apx * abx + apy * aby + apz * abz) / Math.max(1e-9F, abx * abx + aby * aby + abz * abz)));
        float dx = apx - abx * t;
        float dy = apy - aby * t;
        float dz = apz - abz * t;
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** The furthest any point moved between two posings (blocks). */
    static float gap(float[][] a, float[][] b) {
        float most = 0.0F;
        for (int i = 0; i < a.length; i++) {
            for (int v = 0; v < a[i].length; v += 3) {
                float dx = a[i][v] - b[i][v];
                float dy = a[i][v + 1] - b[i][v + 1];
                float dz = a[i][v + 2] - b[i][v + 2];
                most = Math.max(most, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
            }
        }
        return most;
    }

    /** The furthest point from {@code c}. */
    static float far(float[][] a, float[] c) {
        float most = 0.0F;
        for (float[] part : a) {
            for (int v = 0; v < part.length; v += 3) {
                float dx = part[v] - c[0];
                float dy = part[v + 1] - c[1];
                float dz = part[v + 2] - c[2];
                most = Math.max(most, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
            }
        }
        return most;
    }

    /**
     * 2.8.5 (the owner: "make them higher ... up and down more, like more angular", "I don't mean like increase the amount of
     * wobbles"): the flight wave rises and falls about twice as far as 2.8.4's (2.5 + 4 degrees a segment, the neck 1.5), sharper than a
     * sine (straighter runs, sharper turns), its period and length unchanged.
     */
    static void wave() {
        Check.that(DragonForm.WAVE_UP >= 2.0F * 2.5F && DragonForm.WAVE_UP + DragonForm.WAVE_UP_TAIL >= 2.0F * 6.5F, "the wave twice as high");
        Check.that(DragonForm.NECK_UP >= 2.0F * 1.5F, "and the neck's");
        Check.near(DragonForm.WAVE_PERIOD, 1.6, 1e-6, "as many waves a second as before");
        Check.near(DragonForm.WAVE_SEGMENTS, 11.0, 1e-6, "and as long");
        for (int i = 0; i <= 64; i++) {
            double x = i * Math.PI * 2.0 / 64.0;
            float v = DragonForm.shape(x);
            Check.that(Math.abs(v) <= 1.0F + 1e-6F, "the wave's shape stays within its height");
            Check.that(Math.signum(v) == Math.signum((float) Math.sin(x)) || Math.abs(v) < 1e-6F, "and rises and falls with the sine");
        }
        // angular: halfway up a rise it is straighter (closer to a line) than the sine, so the turns at the top are sharper
        Check.that(DragonForm.shape(Math.PI / 6.0) < Math.sin(Math.PI / 6.0) + 0.06 && DragonForm.shape(Math.PI / 6.0) > 0.3, "straighter runs");
    }
}
