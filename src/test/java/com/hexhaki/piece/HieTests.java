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
import com.hexhaki.piece.hie.GlacierArt;
import com.hexhaki.piece.server.HieKit;
import com.hexhaki.piece.server.HieMoves;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Ice fruit: no trace of the Ice Saber, the Ice Glove in its place (N); Ice Road a held skate on real ice that freezes under the skates;
 * Ice Age's field of spires, each drawn round its core of real ice; every block of ice the fruit lays put back as it was; partisans that
 * each fly at what is aimed at as they leave; shards off whatever is smashed; nobody stooping in any clip; cooldowns in the Gura fruit's
 * range.
 */
public final class HieTests {
    private HieTests() {
    }

    static final String SRC = "src/main/java/com/hexhaki/piece/";

    public static void main(String[] args) throws Exception {
        saberGone();
        glove();
        road();
        ice();
        field();
        blows();
        upright();
        drawn();
        Check.done("HieTests");
    }

    /** No trace of the Ice Saber: no move, no clip, no art, no message. */
    static void saberGone() throws Exception {
        for (String f : new String[] {"server/HieKit.java", "server/HieMoves.java", "hie/HieArt.java", "client/hie/HieFx.java",
            "client/hie/HieClient.java", "progress/MoveBook.java", "style/HandMoves.java", "server/HieFreeze.java"}) {
            String src = Files.readString(Path.of(SRC + f));
            Check.that(!src.contains("hie_saber") && !src.contains("SABER_ON") && !src.contains("saberUntil") && !src.contains("HieArt.saber")
                && !src.contains("Ice Saber\", \"[N]"), f + ": the Ice Saber gone");
        }
        for (String clip : new String[] {"hie_saber_draw", "hie_saber_cut_1", "hie_saber_cut_2"}) {
            Check.that(!Files.exists(Path.of("src/main/resources/assets/hexhaki/player_animation/" + clip + ".json")), clip + " removed");
        }
    }

    static void glove() throws Exception {
        Check.that(HieKit.GLOVE.name().equals("Ice Glove") && HieKit.MOVES.contains(HieKit.GLOVE), "the Ice Glove is the fruit's N");
        Check.that(HieMoves.GLOVE_AT <= 8, "the Glove's blow lands within 0.4 s of the key: " + HieMoves.GLOVE_AT);
        Check.that(HieMoves.GLOVE_REACH >= 4.0 && HieMoves.GLOVE_BLAST >= 8.0, "it reaches the one in front, its cone further");
        Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/player_animation/hie_glove.json"))
            && com.hexhaki.piece.style.HandMoves.moves("hie_glove"), "its clip and its first-person hand move");
        String moves = Files.readString(Path.of(SRC + "server/HieMoves.java"));
        Check.that(moves.contains("HieFreeze.freeze(player, struck, GLOVE_HOLD") && moves.contains("ConquerorAura.mixed(player, hand"),
            "the one struck frozen solid; the Conqueror's lightning out of the blow");
        Check.that(com.hexhaki.piece.progress.MoveBook.seconds(HieKit.GLOVE) >= 8.0, "it rests by its weight");
    }

    /** Ice Road held: skated while B is held, the ice laid under the skates, the punch at its end; nothing shot along the ground. */
    static void road() throws Exception {
        Check.that(HieKit.ICE_ROAD.key().contains("hold"), "Ice Road is a held move");
        String moves = Files.readString(Path.of(SRC + "server/HieMoves.java"));
        Check.that(moves.contains("static void skateTick(") && moves.contains("static void skateEnd(")
            && moves.contains("slot == HieKit.ICE_ROAD.slot() && s.skateFrom >= 0"), "skated while held, the fist driven in when let go");
        Check.that(HieMoves.SKATE_SPEED >= 0.8 && HieMoves.SKATE_SPEED <= 1.6 && HieMoves.SKATE_MOST >= 40, "a fast skate, a few seconds long");
        String fx = Files.readString(Path.of(SRC + "client/hie/HieFx.java"));
        Check.that(!fx.contains("ROADS") && fx.contains("GlacierArt.skate(") && fx.contains("static void skate("),
            "no road drawn shooting out along the ground; the skater's spray drawn where it is; its own client carries it");
        Check.that(fx.contains("input.f_108572_ &= skating;") && fx.contains("self.f_19862_ && self.m_20096_() ? HOP"),
            "a skater may jump, and hops a ledge of one block");
    }

    /** Every block of ice the fruit lays goes back as it was, after a while (server/Scars); Ice Age has its freezing wind. */
    static void ice() throws Exception {
        String moves = Files.readString(Path.of(SRC + "server/HieMoves.java"));
        Matcher m = Pattern.compile("freezeColumn\\(player, [^;]*\\);").matcher(moves);
        int n = 0;
        while (m.find()) {
            Check.that(m.group().contains("GROUND_BACK"), "laid ice goes back: " + m.group());
            n++;
        }
        Check.that(n >= 2, "Ice Age's ground and the road's both go back (" + n + ")");
        Check.that(HieMoves.GROUND_BACK > 0 && HieMoves.GROUND_BACK <= 200, "the ice melts back after a while: " + HieMoves.GROUND_BACK / 20.0 + " s");
        Matcher c = Pattern.compile("cool\\(player, HieKit\\.(\\w+), (\\d+)\\)").matcher(moves);
        int k = 0;
        while (c.find()) {
            int ticks = Integer.parseInt(c.group(2));
            Check.that(ticks <= 200, c.group(1) + ": its cooldown " + ticks / 20.0 + " s");
            k++;
        }
        Check.that(k >= 6, "every cooldown checked (" + k + ")");
        // the Ice Ball holds whoever it closes on for the ball's whole life: never shortened, never broken by blows from others
        String freeze = Files.readString(Path.of(SRC + "server/HieFreeze.java"));
        Check.that(freeze.contains("if (ball) {") && freeze.contains("if (!CrowdControl.allow(body, owner, ticks)) {"),
            "an Ice Ball's hold is all or nothing on the ladder, never cut short inside a ball still standing");
        Check.that(freeze.contains("if (hold.taken >= BREAKS && !hold.ball) {"), "an Ice Ball's crystal is not broken by blows: it stands its life");
        Check.that(moves.contains("HieFreeze.freeze(player, body, BALL_HOLD, true);"), "the ball's hold lasts as long as the ball");
    }

    /** Ice Age's spires: inside the cone, never on the caster, never in rows, and the server's cores of ice under the clients' spires. */
    static void field() throws Exception {
        for (int seed = 1; seed <= 40; seed++) {
            double[][] all = new double[GlacierArt.AGE_SPIRES][];
            int cores = 0;
            for (int k = 0; k < all.length; k++) {
                double[] p = GlacierArt.ageSpire(seed, k, HieMoves.AGE_HALF, HieMoves.AGE_REACH);
                all[k] = p;
                Check.that(Math.abs(p[0]) <= HieMoves.AGE_HALF && p[1] >= 3.0 && p[1] <= HieMoves.AGE_REACH, "spire " + k + " stands in the cone, clear of the caster");
                Check.that(p[2] > 0.5 && p[2] < 5.5, "its height: " + p[2]);
                int core = GlacierArt.ageCore(k, p[1]);
                Check.that(core >= 0 && core <= 2 && core < p[2] * 0.56, "its core of ice stands inside it: " + core + " in " + p[2]);
                cores += core > 0 ? 1 : 0;
            }
            Check.that(cores >= 9 && cores <= 14, "the great ones are real to climb and hide behind: " + cores);
            // scattered: no lane an eighth of the cone wide holds more than a third of them
            for (int lane = 0; lane < 8; lane++) {
                int in = 0;
                for (double[] p : all) {
                    in += (int) Math.min(7.0, (p[0] / HieMoves.AGE_HALF * 0.5 + 0.5) * 8.0) == lane ? 1 : 0;
                }
                Check.that(in * 3 <= all.length, "scattered, not in rows: " + in + " in lane " + lane);
            }
        }
        String moves = Files.readString(Path.of(SRC + "server/HieMoves.java"));
        String fx = Files.readString(Path.of(SRC + "client/hie/HieFx.java"));
        Check.that(moves.contains("GlacierArt.ageSpire(seed, k, AGE_HALF, AGE_REACH)") && moves.contains("GlacierArt.ageCore(k, spire[1])")
            && fx.contains("GlacierArt.ageSpire(seed, k, half, reach)"), "the server's cores and the clients' spires come of the same field");
        Check.that(HieMoves.cell(-3, 7) != HieMoves.cell(7, -3) && HieMoves.cell(-3, -7) != HieMoves.cell(-3, 7) && HieMoves.cell(0, -1) != HieMoves.cell(-1, 0),
            "a column's number is its own");
        Check.that(GlacierArt.AGE_AFTER <= HieMoves.GROUND_BACK, "the spires break before the ground goes back");
    }

    /** The blows: each partisan at what is aimed at as it leaves; shards off what is smashed, never at the body itself or a frozen one. */
    static void blows() throws Exception {
        String moves = Files.readString(Path.of(SRC + "server/HieMoves.java"));
        Check.that(moves.contains("spear(player, from, aim(player, SPEAR_RANGE), slot + 1, 4.0F);"), "each partisan is aimed as it leaves");
        String shards = moves.substring(moves.indexOf("static void shards("), moves.indexOf("static void shards(") + 420);
        Check.that(shards.contains("body != but && !HieFreeze.frozen(body)"), "shards strike whoever else stands near");
        String freeze = Files.readString(Path.of(SRC + "server/HieFreeze.java"));
        Check.that(freeze.contains("if (hold.smashed && hold.owner.m_6084_()) {") && freeze.contains("HieMoves.shards(hold.owner, middle, HieMoves.SHARDS, body);"),
            "only a smashing blow throws them");
    }

    /** No clip of the fruit bends its body forward more than a few degrees, nor keys its legs or head. */
    static void upright() throws Exception {
        int clips = 0;
        try (java.util.stream.Stream<Path> list = Files.list(Path.of("src/main/resources/assets/hexhaki/player_animation"))) {
            for (Path file : (Iterable<Path>) list::iterator) {
                if (!file.getFileName().toString().startsWith("hie_")) {
                    continue;
                }
                clips++;
                String json = Files.readString(file);
                Check.that(!json.contains("\"leftLeg\"") && !json.contains("\"rightLeg\"") && !json.contains("\"head\""), file.getFileName() + ": no leg, no head");
                Matcher body = Pattern.compile("\"(?:torso|body)\"\\s*:\\s*\\{[^}]*\"bend\"\\s*:\\s*(-?[0-9.]+)").matcher(json);
                int bends = 0;
                while (body.find()) {
                    bends++;
                    Check.that(Math.abs(Double.parseDouble(body.group(1))) <= 11.0, file.getFileName() + " stands upright: " + body.group(1));
                }
                Check.that(bends > 0 || !json.contains("\"bend\"") || !json.contains("\"body\""), file.getFileName() + ": its back was read");
            }
        }
        Check.that(clips >= 12, "every clip looked at: " + clips);
    }

    /** What strikes is drawn: finite, inside its life, gone after it, and never too much. */
    static void drawn() {
        int[] count = new int[1];
        boolean[] finite = {true};
        FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        for (double age = 0.0; age <= 70.0; age += 0.5) {
            count[0] = 0;
            GlacierArt.blow(sink, 0, -1, 8, 0, 1, 0, 5.0, 0.85, age, 3);
            Check.that(count[0] < 2600, "a pheasant's crown fits the budget at " + age + ": " + count[0]);
            Check.that(age <= GlacierArt.blowLife(5.0) || count[0] == 0, "and is gone after its life: " + age);
            count[0] = 0;
            GlacierArt.pheasant(sink, 0, 0, 8, 0, 0, 1, HieMoves.PHEASANT_SCALE, age, 3);
            GlacierArt.pheasant(sink, 0, 0, 8, 0, -1, 0, HieMoves.PHEASANT_SCALE, age, 3); // straight down
            Check.that(count[0] < 1600, "two pheasants: " + count[0]);
            count[0] = 0;
            GlacierArt.gloveBlow(sink, 0, 0, 1, 0, 0, 1, HieMoves.GLOVE_BLAST, age, 3);
            Check.that(count[0] < 2600 && (age <= GlacierArt.GLOVE_LIFE || count[0] == 0), "the Glove's blow at " + age + ": " + count[0]);
            GlacierArt.scatter(sink, 0, 0, 3, 1.8, age, 3);
            GlacierArt.mark(sink, 0, 0, 3, 2.0, age, 3);
            GlacierArt.mark(sink, 0, 0, 0, 2.0, age, 3); // on the eye itself
            GlacierArt.snow(sink, 0, 0, 3, 2.0, 20, age, 30.0, 3);
            GlacierArt.fog(sink, 0, 0, 3, 0.3, 2.0, 8, age, 16.0, 3);
            GlacierArt.breath(sink, 0, 0, 1, 0, 1, age, 3);
        }
        Check.that(finite[0], "every point drawn is a number");
    }
}
