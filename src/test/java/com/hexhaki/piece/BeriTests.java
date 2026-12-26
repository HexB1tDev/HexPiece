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

import com.hexhaki.piece.beri.BerryArt;
import com.hexhaki.piece.beri.BerrySounds;
import com.hexhaki.piece.beri.BodyBalls;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.server.BeriKit;
import com.hexhaki.piece.style.HandMoves;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * The Beri Beri no Mi: the fifteen balls standing as a body does, each wrapped in its own part of the skin (the face to the front), the loose
 * ones staying round their user, over the ground and back in their places in time; the dodge from where the body was to where it goes; its four
 * clips and seven sounds; Z pressed again asked before the rest; what the server tells known to the client; its air light, finite and gone when over.
 */
public final class BeriTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final List<String> CLIPS = List.of("beri_split", "beri_clap", "beri_scatter", "beri_strike");

    private BeriTests() {
    }

    public static void main(String[] args) throws Exception {
        clips();
        sounds();
        body();
        wrapped();
        loose();
        dodge();
        rules();
        kinds();
        air();
        Check.done("BeriTests");
    }

    static String read(String name) throws Exception {
        return Files.readString(SRC.resolve(name));
    }

    static void clips() throws Exception {
        Clips.upright("beri_", 4);
        String kit = read("server/BeriKit.java");
        for (String clip : CLIPS) {
            Check.that(kit.contains("animate(player, \"" + clip + "\")"), clip + " is played");
            Check.that(HandMoves.moves(clip), "the first-person hand moves with " + clip);
        }
        String hand = read("client/FirstPersonHand.java");
        Check.that(hand.contains("BeriFx.handAway(") && hand.contains("event.setCanceled(true);"), "the hand is out of the view while it is one of the balls");
    }

    static void sounds() throws Exception {
        Check.that(BerrySounds.EVENTS.length == 7 && read("PieceSounds.java").contains("com.hexhaki.piece.beri.BerrySounds.EVENTS"), "seven sounds, registered");
        String kit = read("server/BeriKit.java");
        for (String name : new String[] {"SPLIT", "JOIN", "CLAP", "SCATTER", "SHOOT", "HIT", "BOUNCE"}) {
            Check.that(kit.contains("BerrySounds." + name + ","), "played: " + name);
        }
        Check.that(Arrays.stream(BerrySounds.EVENTS).allMatch(e -> e[0].startsWith("piece.beri.") && e.length > 1), "each with clips of its own");
    }

    /** At rest the balls stand as a body does. */
    static void body() {
        double[] p = new double[3];
        double top = 0;
        double low = 9;
        for (int i = 0; i < BodyBalls.COUNT; i++) {
            BodyBalls.rest(i, 0, 1, p, 0);
            double r = BodyBalls.radius(i);
            top = Math.max(top, p[1] + r);
            low = Math.min(low, p[1] - r);
            Check.that(Math.abs(p[0]) + r < 0.55 && Math.abs(p[2]) + r < 0.35, "ball " + i + " within the body's breadth");
            // looking along +z the right hand is on -x
            if (i >= BodyBalls.RIGHT_ARM && i < BodyBalls.LEFT_ARM || i >= BodyBalls.RIGHT_LEG && i < BodyBalls.LEFT_LEG) {
                Check.that(p[0] < 0, "ball " + i + " on the right");
            } else if (i >= BodyBalls.LEFT_ARM) {
                Check.that(p[0] > 0, "ball " + i + " on the left");
            }
        }
        Check.that(top > 1.8 && top < 2.0 && low > -0.05 && low < 0.05, "as tall as a body, on its feet: " + low + " to " + top);
        double[] far = new double[3];
        BodyBalls.rest(BodyBalls.RIGHT_ARM, 1, 0, far, 0);
        Check.that(far[2] > 0, "turned with the body");
        Check.that(BodyBalls.shot(0, 0, 0) == 1.0 && BodyBalls.shot(1, 0, 0) > 1.5 && Math.abs(BodyBalls.shot(2, 9, 1) - 1.0) < 1.0E-9, "a ball shot out swells and is its own size again at home");
        Check.that(1.5 + 0.07 - 0 > 1.0 && BodyBalls.lowered(1.57) < 1.05, "their own eyes look over the floating balls");
    }

    /** Each ball wears its own part of the skin: inside the picture, inside its part, the face to the front. */
    static void wrapped() {
        int[][] parts = {{0, 0, 32, 16}, {16, 16, 40, 32}, {40, 16, 56, 32}, {32, 48, 48, 64}, {0, 16, 16, 32}, {16, 48, 32, 64}};
        int[][] outer = {{32, 0, 64, 16}, {16, 32, 40, 48}, {40, 32, 56, 48}, {48, 48, 64, 64}, {0, 32, 16, 48}, {0, 48, 16, 64}};
        int[] wears = {0, 1, 1, 2, 2, 2, 3, 3, 3, 4, 4, 4, 5, 5, 5};
        double[] axes = new double[9];
        BodyBalls.axes(0, 1, 0, 0, axes);
        for (int i = 0; i < BodyBalls.COUNT; i++) {
            for (int layer = 0; layer < 2; layer++) {
                int[] in = (layer == 0 ? parts : outer)[wears[i]];
                int[] n = {0, 0};
                double r = 0.2 * (layer == 0 ? 1.0 : 1.075);
                int at = i;
                BodyBalls.ball((xyz, uv, normal) -> {
                    n[0]++;
                    double nz = 0;
                    double u = 0;
                    double v = 0;
                    for (int k = 0; k < 4; k++) {
                        double du = uv[k * 2] * 64;
                        double dv = uv[k * 2 + 1] * 64;
                        u += du / 4;
                        v += dv / 4;
                        nz += normal[k * 3 + 2] / 4;
                        Check.that(du >= in[0] && du <= in[2] && dv >= in[1] && dv <= in[3], "ball " + at + " wears its own part: " + du + ", " + dv);
                        double off = Math.sqrt(Math.pow(xyz[k * 3], 2) + Math.pow(xyz[k * 3 + 1], 2) + Math.pow(xyz[k * 3 + 2] - 5, 2));
                        Check.that(Math.abs(off - r) < 1.0E-9, "round");
                    }
                    Check.that(nz < 0.35, "only what faces the eye");
                    n[1]++;
                }, i, 0, 0, 5, 0.2, axes, 4, i % 2 == 0, layer == 1);
                Check.that(n[0] > 24 && n[0] < 60, "about half of the ball is seen: " + n[0]);
            }
        }
        // the head's front: seen by an eye the body looks at, it shows the face (the skin's 8 to 16 across and down)
        BodyBalls.axes(0, -1, 0, 0, axes);
        int[] face = {0, 0};
        BodyBalls.ball((xyz, uv, normal) -> {
            boolean front = normal[2] < -0.75 && normal[5] < -0.75 && normal[8] < -0.75 && normal[11] < -0.75;
            if (front) {
                face[0]++;
                boolean on = true;
                for (int k = 0; k < 4; k++) {
                    on &= uv[k * 2] * 64 >= 8 && uv[k * 2] * 64 <= 16 && uv[k * 2 + 1] * 64 >= 8 && uv[k * 2 + 1] * 64 <= 16;
                }
                // the eye looks along +z: its right is -x; the picture runs to its right
                on &= uv[0] < uv[2] && xyz[3] < xyz[0] && uv[1] < uv[5] && xyz[7] < xyz[1];
                face[1] += on ? 1 : 0;
            }
        }, BodyBalls.HEAD, 0, 0, 5, 0.27, axes, 6, false, false);
        Check.that(face[0] >= 4 && face[0] == face[1], "the head's front shows the face, the right way round: " + face[1] + " of " + face[0]);
        for (int far = 1; far < 80; far++) {
            Check.that(BodyBalls.cells(far) >= BodyBalls.cells(far + 1), "coarser far off");
        }
    }

    /** The loose balls: thrown out, round their user, over the ground, with them when they run, home when called. */
    static void loose() {
        for (int seed = 0; seed < 12; seed++) {
            BodyBalls.Loose l = new BodyBalls.Loose();
            l.burst(10, 64, -5, 0, 1, 0.42, seed);
            Check.that(l.apart(10, 64, -5, 0, 1) < 0.01, "they start where they belong");
            double x = 10;
            for (int t = 1; t <= 140; t++) {
                x += t > 60 && t < 100 ? 0.28 : 0.0; // running
                l.step(x, 64, -5, 0, 1, 0, 64);
                for (int i = 0; i < BodyBalls.COUNT; i++) {
                    double y = l.at[i * 3 + 1];
                    double off = Math.hypot(l.at[i * 3] - x, l.at[i * 3 + 2] + 5);
                    Check.that(y - BodyBalls.radius(i) >= 64 - 1.0E-6 && y < 66.9, "over the ground: " + (y - 64));
                    Check.that(off < 3.4, "round their user: " + off + " at " + t);
                }
            }
            Check.that(l.apart(x, 64, -5, 0, 1) > 0.45, "apart: " + l.apart(x, 64, -5, 0, 1));
            Check.that(l.size > 1.25, "swollen while loose");
            l.step(x + 200, 80, -5, 0, 1, 0, 80);
            Check.that(l.apart(x + 200, 80, -5, 0, 1) < 1.6, "carried along when their user is moved far off");
            for (int t = 1; t <= 9; t++) {
                double g = t / 9.0;
                l.step(x + 200, 80, -5, 0, 1, g * g, 80);
            }
            Check.that(l.apart(x + 200, 80, -5, 0, 1) < 0.01, "home at the end by themselves: " + l.apart(x + 200, 80, -5, 0, 1));
            // called: four ticks from anywhere round the user
            for (int t = 0; t < 30; t++) {
                l.step(x, 64, -5, 0, 1, 0, 64);
            }
            for (int t = 1; t <= BeriKit.CLAP_TICKS; t++) {
                double g = (double) t / BeriKit.CLAP_TICKS;
                l.step(x, 64, -5, 0, 1, g * g, 64);
            }
            Check.that(l.apart(x, 64, -5, 0, 1) < 0.01, "home for the clap: " + l.apart(x, 64, -5, 0, 1));
        }
    }

    static void dodge() {
        double[] p = new double[3];
        double[] rest = new double[3];
        for (int i = 0; i < BodyBalls.COUNT; i++) {
            BodyBalls.rest(i, 0, 1, rest, 0);
            for (int seed = 0; seed < 20; seed++) {
                BodyBalls.dodge(i, 0, 3, 1, -4, 0, 1, seed, p);
                Check.that(Math.abs(p[0] - rest[0]) + Math.abs(p[1] - rest[1]) + Math.abs(p[2] - rest[2]) < 1.0E-9, "from where it was");
                BodyBalls.dodge(i, 1, 3, 1, -4, 0, 1, seed, p);
                Check.that(Math.abs(p[0] - rest[0] - 3) + Math.abs(p[1] - rest[1] - 1) + Math.abs(p[2] - rest[2] + 4) < 1.0E-6, "to where it goes, ball " + i);
                for (double t = 0; t <= 1; t += 0.05) {
                    BodyBalls.dodge(i, t, 0, 0, -5, 0, 1, seed, p);
                    Check.that(p[1] >= BodyBalls.radius(i) - 1.0E-6 && p[1] < 3.0, "over the ground: " + p[1]);
                }
            }
        }
    }

    static void rules() throws Exception {
        String kit = read("server/BeriKit.java");
        Check.that(kit.contains("ability == SPLIT.slot() && again(player) || Lesser.busy(player)"), "Z again is asked before the move's rest");
        Check.that(BeriKit.CLAP_READY >= 8 && kit.contains("s.clapAt >= 0) {\n            return false;"), "never within the press that split it, and once");
        Check.that(kit.contains("player.m_21195_(MobEffects.f_19606_);") && kit.contains("player.m_21195_(MobEffects.f_19603_);"), "together early, what being apart gave is gone");
        Check.that(kit.contains("if (!s.shots.isEmpty() || !Lesser.ready(player, STRIKE))"), "no second volley while the arms are out");
        Check.that(kit.contains("b.age > 40"), "a ball that cannot catch its user ends all the same");
        Check.that(BeriKit.STRIKE_DAMAGE * BeriKit.BALLS <= 12.0F && BeriKit.CLAP_DAMAGE <= 6.0F, "a Common fruit's blows");
        Check.that(kit.contains("Vec3 v = s.going;") && kit.contains("follow(Lesser.state(player), player.m_20182_());") && !kit.contains("m_20184_"),
            "the dodge goes the way the user walks: told from their steps, not from the server's motion of a player");
        String lesser = read("server/Lesser.java");
        Check.that(lesser.contains("BeriKit.scattered(s) && source.m_7639_() != null && !haki"), "only Haki strikes the scattered balls");
        Check.that(!read("client/lesser/LesserFx.java").contains("RenderPlayerEvent"), "one place hides the body");
        for (var move : BeriKit.MOVES) {
            Check.that(move.description().length() > 20, move.name() + ": described");
        }
    }

    static void kinds() throws Exception {
        String fx = read("client/beri/BeriFx.java");
        String route = read("client/lesser/LesserFx.java");
        for (String kind : new String[] {"SPLIT_FX", "JOIN", "SCATTER_FX", "VOLLEY", "LEG", "KNOCK", "BOUNCED"}) {
            Check.that(Pattern.compile("BeriKit\\." + kind + "\\b").matcher(fx).find() && route.contains("BeriKit." + kind), "the client knows " + kind);
        }
        Check.that(fx.contains("static final int DRAWN = 3;") && read("server/BeriKit.java").contains("static final int DRAWN = 3;"), "burst and heard on the same tick");
        Check.that(fx.contains("AFTER_ENTITIES") && fx.contains("player.m_108560_()"), "the balls drawn with the bodies, in the user's own skin");
        Check.that(fx.split("player\\.m_20145_\\(\\)", -1).length >= 3, "nothing of an invisible user");
        Check.that(fx.contains("clear();\n    }\n}") && fx.contains("LoggingOut"), "all of it forgotten on leaving");
    }

    private static int count;

    private static final FireMesh.Sink COUNTED = (xyz, argb) -> {
        count++;
        for (double v : xyz) {
            Check.that(Double.isFinite(v) && Math.abs(v) < 40, "finite, near");
        }
        for (int c : argb) {
            Check.that((c >>> 24) <= 255, "a colour");
        }
    };

    private static int drawn(Runnable r) {
        count = 0;
        r.run();
        return count;
    }

    static void air() {
        FireMesh.quality = 1.0;
        int most = 0;
        for (double age = 0; age <= 20; age += 0.5) {
            double a = age;
            most = Math.max(most, drawn(() -> BerryArt.pop(COUNTED, 0.3, -0.6, 5, 1.25, a, 3)));
            most = Math.max(most, drawn(() -> BerryArt.knock(COUNTED, 0.3, 0, 5, 0, 0, 1, 1.0, a, 3)));
            most = Math.max(most, drawn(() -> BerryArt.clap(COUNTED, 0.3, -1.6, 5, a, 3)) / 2);
            most = Math.max(most, drawn(() -> BerryArt.rush(COUNTED, 0.3, -0.3, 4, 0, 0, 1, 0.2, a, 1.0, a, 3)) * 3);
        }
        Check.that(most > 60 && most < 1100, "light: " + most + " pieces at the most");
        Check.that(drawn(() -> BerryArt.pop(COUNTED, 0, 0, 5, 1, BerryArt.POP_LIFE, 1)) + drawn(() -> BerryArt.knock(COUNTED, 0, 0, 5, 0, 0, 1, 1, BerryArt.KNOCK_LIFE, 1))
            + drawn(() -> BerryArt.clap(COUNTED, 0, 0, 5, BerryArt.CLAP_LIFE, 1)) == 0, "gone when over");
        Check.that(drawn(() -> BerryArt.rush(COUNTED, 0, -0.2, 0.8, 0, 0, 1, 0.2, 2, 1, 3, 1)) == 0, "clear of the eye the balls leave");
        Check.that(drawn(() -> BerryArt.pop(COUNTED, 0, 0, 5, 1, -1, 1)) == 0, "nothing before its time");
    }
}
