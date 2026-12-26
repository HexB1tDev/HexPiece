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
import com.hexhaki.piece.mochi.Dough;
import com.hexhaki.piece.mochi.MochiArt;
import com.hexhaki.piece.mochi.MochiDraw;
import com.hexhaki.piece.mochi.MochiSounds;
import com.hexhaki.piece.mochi.MochiV2;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * The Mochi Mochi no Mi: its clips stand upright; one sound for each thing the dough does, every one played; the dough lies on the ground as
 * the ground lies; everything it is made of is finite, light and gone when over; a wheel that meets nobody rests far less than one that does.
 */
public final class MochiTests {
    private MochiTests() {
    }

    static int quads;
    static final FireMesh.Sink COUNTED = (xyz, argb) -> {
        quads++;
        for (double v : xyz) {
            if (Double.isNaN(v) || Double.isInfinite(v) || Math.abs(v) > 500.0) {
                throw new AssertionError("a corner at " + v);
            }
        }
    };

    public static void main(String[] args) throws Exception {
        Clips.upright("mochi_", 20);
        sounds();
        lie();
        matter();
        moves();
        cold();
        rules();
        Check.done("MochiTests");
    }

    static String read(String name) throws Exception {
        return Files.readString(Path.of("src/main/java/com/hexhaki/piece/").resolve(name));
    }

    static String between(String text, String from, String to) {
        int a = text.indexOf(from);
        return text.substring(a, text.indexOf(to, a));
    }

    static void sounds() throws Exception {
        String played = read("server/MochiMoves.java") + read("client/mochi/MochiFx.java");
        int names = 0;
        for (Field field : MochiSounds.class.getFields()) {
            if (field.getType() == String.class) {
                names++;
                Object event = field.get(null);
                Check.that(Arrays.stream(MochiSounds.EVENTS).anyMatch(e -> e[0].equals(event) && e.length > 1), field.getName() + " has clips");
                Check.that(played.contains("MochiSounds." + field.getName() + ",") || played.contains("MochiSounds." + field.getName() + " "), field.getName() + " is played");
            }
        }
        Check.that(names == MochiSounds.EVENTS.length, "every sound named: " + names);
        // one sound for a slam: the blast and the ball's weight in a single clip
        String slam = between(read("server/MochiMoves.java"), "Craters.open(this.level, this.owner, ground", "return false;");
        Check.that(slam.split("sound\\(this\\.owner", -1).length == 3 && slam.contains("MochiSounds.SCORCH") && slam.contains("MochiSounds.CRASH")
            && !slam.contains("playAt("), "one sound for either slam");
        // the whirl is heard once a turn, over all its turns
        int heard = 0;
        int round = 0;
        for (int t = (int) MochiDraw.BUZZ_HIT; t < MochiDraw.BUZZ_WHIRL + 2; t++) {
            int turned = (int) Math.floor(MochiDraw.buzzTurn(t) / (2.0 * Math.PI) + 1.0E-6);
            if (turned > round) {
                heard++;
                round = turned;
            }
        }
        Check.that(heard == (int) MochiDraw.BUZZ_TURNS, "a whoosh for every turn: " + heard);
    }

    /** Dough over a step lies on both its levels and slopes between them; over a cliff it hangs, never falls away. */
    static void lie() {
        Dough.Lie step = new Dough.Lie(4.0, (dx, dz) -> dx < 0 ? 0.0 : 1.0);
        Check.that(step.at(-3, 1) == 0.0 && step.at(3, -1) == 1.0, "each level of a step");
        double before = 0.0;
        for (double x = -4; x <= 4; x += 0.05) {
            double h = step.at(x, 0.3);
            Check.that(h >= before - 1.0E-9 && h - before < 0.12, "a slope over the step at " + x);
            before = h;
        }
        Dough.Lie cliff = new Dough.Lie(3.0, (dx, dz) -> dx < 1 ? 0.0 : Double.NaN);
        Check.that(cliff.at(3, 0) >= -2.5 && cliff.at(3, 0) < -1.0 && cliff.at(-3, 0) == 0.0, "hung over an edge");
        Check.that(Dough.Lie.FLAT.at(0, 0) == 0.0 && Dough.Lie.FLAT.at(9, -7) == 0.0, "flat where nothing was read");
        Check.that(Double.isFinite(new Dough.Lie(400.0, (dx, dz) -> 0.0).at(1.0E6, -1.0E6)), "bounded");
    }

    static int drawn(Runnable drawing) {
        quads = 0;
        drawing.run();
        return quads;
    }

    /** Heavier than {@code most} or never seen: a fault. */
    static void light(String name, int most, double from, double to, java.util.function.DoubleConsumer at) {
        int heaviest = 0;
        for (double age = from; age <= to; age += 0.5) {
            double a = age;
            heaviest = Math.max(heaviest, drawn(() -> at.accept(a)));
        }
        Check.that(heaviest > 20 && heaviest <= most, name + ": " + heaviest + " pieces at the most (of " + most + ")");
    }

    static void matter() {
        FireMesh.quality = 1.0;
        light("a crown of dough", 1000, 0, Dough.CROWN_LIFE, a -> Dough.crown(COUNTED, 0, -1.5, 5, 0, 1, 0, 1.2, a, MochiArt.MOCHI, 3));
        light("a slap of dough", 1200, 0, 16, a -> Dough.slap(COUNTED, 0, -1.5, 5, 0, 1, 0, 1.0, -1.6, a, 16, MochiArt.MOCHI, 3));
        light("a will's light", 1500, 0, Dough.WILL_LIFE, a -> Dough.will(COUNTED, 0, 0, 6, 1.2, a, 3));
        light("a bang", 4500, 0, Dough.bangLife(5.0), a -> Dough.bang(COUNTED, 0, 0, 12, 5.0, a, 3));
        light("a grilled blast", 6500, 0, Dough.blastLife(3.0), a -> Dough.blast(COUNTED, 0, 0, 9, 3.0, a, 3));
        light("dust", 4500, 0, 60, a -> Dough.dust(COUNTED, 0, -1.6, 12, 5.0, a, 60, 3));
        Check.that(drawn(() -> Dough.crown(COUNTED, 0, 0, 5, 0, 1, 0, 1, Dough.CROWN_LIFE, MochiArt.MOCHI, 1)) + drawn(() -> Dough.will(COUNTED, 0, 0, 6, 1, Dough.WILL_LIFE, 1))
            + drawn(() -> Dough.bang(COUNTED, 0, 0, 9, 3, Dough.bangLife(3.0) + 0.1, 1)) + drawn(() -> Dough.blast(COUNTED, 0, 0, 9, 3, Dough.blastLife(3.0), 1)) + drawn(() -> Dough.dust(COUNTED, 0, -1.6, 12, 5, 60, 60, 1)) == 0, "gone when over");
    }

    static void moves() {
        FireMesh.quality = 1.0;
        Dough.Lie stairs = new Dough.Lie(6.0, (dx, dz) -> Math.floor(dx) * 0.5);
        light("Oblivion on stairs", 9000, 0, MochiV2.OBL_LIFE, a -> MochiV2.oblivion(COUNTED, 0, -1.6, 0.5, 0, -1.6, 6, stairs, a, 5));
        light("the claw on stairs", 9000, 0, 60, a -> MochiDraw.claw(COUNTED, 0, -1.6, 8, 0, 1, a, true, 5, stairs));
        light("the swing's blow", 1500, 0, 12, a -> MochiDraw.buzzBlow(COUNTED, 0, 0, 6, a, 5));
        light("Grilled Lance's blasts", 11500, 0, MochiV2.LANCE_LIFE, a -> MochiV2.lanceHit(COUNTED, 0, 0, 12, -1.6, a, 5));
        light("Scorching's slam", 9000, 0, 60, a -> MochiV2.scorchCrater(COUNTED, 0, -1.6, 14, a, 5));
        Check.that(drawn(() -> MochiV2.oblivion(COUNTED, 0, -1.6, 0, 0, -1.6, 6, stairs, MochiV2.OBL_LIFE + 1, 5)) == 0
            && drawn(() -> MochiV2.lanceHit(COUNTED, 0, 0, 12, -1.6, MochiV2.LANCE_LIFE + 1, 5)) == 0, "the moves gone when over");
    }

    static int hot;
    /** Counts what is drawn in the colours of a flame: orange and yellow, not cream, dust, pink or crimson. */
    static final FireMesh.Sink FLAMES = (xyz, argb) -> {
        for (int c : argb) {
            int r = c >> 16 & 0xFF;
            int g = c >> 8 & 0xFF;
            int b = c & 0xFF;
            if (c >>> 24 > 30 && r > 190 && r - b > 95 && g - b > 35) {
                hot++;
                return;
            }
        }
    };

    static int burning(double to, java.util.function.DoubleConsumer at) {
        hot = 0;
        for (double age = 0.0; age <= to; age += 1.0) {
            at.accept(age);
        }
        return hot;
    }

    /** Only the two grilled moves on Z burn: nothing else of the fruit is drawn in fire, set alight by the server or heard burning. */
    static void cold() throws Exception {
        FireMesh.quality = 1.0;
        Check.that(burning(MochiV2.LANCE_LIFE, a -> MochiV2.lanceHit(FLAMES, 0, 0, 12, -1.6, a, 5)) > 1000, "Grilled Lance burns");
        Check.that(burning(20, a -> MochiDraw.boom(FLAMES, 0, 0, 12, 3.0, a, 5)) > 1000, "Grilled Mochi's blast burns");
        String[] names = {"the Awakening", "Power Mochi", "its end", "its fists", "Blazing Storm", "Oblivion", "Scorching's wheel", "its whirl", "its rise", "its slam", "its ground", "a bang"};
        int[] fire = {
            burning(40, a -> MochiV2.awaken(FLAMES, 0, -1.6, 4, a, 5)),
            burning(60, a -> MochiV2.powerDonut(FLAMES, 1, 0, 4, 0, 0, 1, a, -1, 0, 5)),
            burning(14, a -> MochiV2.powerDonut(FLAMES, 1, 0, 4, 0, 0, 1, 80 + a, a, 0, 5)),
            burning(MochiV2.POWER_LIFE, a -> MochiV2.powerPunch(FLAMES, 1, 0, 4, 0, 0, 10, a, 5)),
            burning(MochiV2.STORM_LIFE, a -> MochiV2.storm(FLAMES, 0, -1.6, 3, 0, 1, 0, 0, 12, a, 5)),
            burning(MochiV2.OBL_LIFE, a -> MochiV2.oblivion(FLAMES, 0, -1.6, 0.5, 0, -1.6, 6, a, 5)),
            burning(40, a -> MochiV2.scorchWheel(FLAMES, 0, 0, 8, 0, 1, a * 0.7, 1.0, 1.0, a, 5)),
            burning(40, a -> MochiV2.scorchWhirl(FLAMES, 0, -1.6, 12, a * 0.5, 7, 1.0, a, 5)),
            burning(40, a -> MochiV2.scorchColumn(FLAMES, 0, -1.6, 8, 6.5, 1.0, a, 5)),
            burning(46, a -> MochiV2.scorchCrater(FLAMES, 0, -1.6, 14, a, 5)),
            burning(60, a -> MochiDraw.buzzCrater(FLAMES, 0, -1.6, 14, a, 5, MochiDraw.SCORCH_CRATER_SCALE)),
            burning(46, a -> Dough.bang(FLAMES, 0, 0, 14, 8.0, a, 5)),
        };
        for (int i = 0; i < fire.length; i++) {
            Check.that(fire[i] == 0, names[i] + " never burns: " + fire[i]);
        }
        String moves = read("server/MochiMoves.java");
        Check.that(moves.split("m_20254_\\(", -1).length == 2 && moves.split("MochiSounds\\.FIRE", -1).length == 4, "only whom the lance holds is set alight, only the two fists on Z are heard burning");
        String fx = read("client/mochi/MochiFx.java");
        Check.that(fx.split("MochiDraw\\.boom\\(", -1).length == 2 && fx.contains("Dough.bang("), "the slam's blast is dough");
    }

    static void rules() throws Exception {
        String moves = read("server/MochiMoves.java");
        String missed = between(moves, "void missed(long now) {", "void catchThem(");
        Check.that(missed.contains("busyUntil = now + 6") && missed.contains("BUZZ_MISS_COOLDOWN") && moves.split("missed\\(now\\);", -1).length == 4,
            "a wheel that met nobody: free at once, a short rest");
        String fx = read("client/mochi/MochiFx.java");
        Check.that(fx.contains("o.lie, now - o.born"), "Oblivion's dough lies on the ground there");
        for (String file : new String[] {"mochi/MochiDraw.java", "mochi/MochiV2.java", "mochi/Dough.java", "client/mochi/MochiFx.java"}) {
            Check.that(!read(file).contains("the owner"), file + ": design notes only");
        }
    }
}
