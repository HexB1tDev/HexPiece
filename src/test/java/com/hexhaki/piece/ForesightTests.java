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

import com.hexhaki.piece.haki.Foresight;
import com.hexhaki.piece.haki.ForesightArt;
import com.hexhaki.piece.npc.WarlordRules;
import com.hexhaki.piece.npc.WarlordRules.Who;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.ProgressConfig;
import java.nio.file.Files;
import java.nio.file.Path;

/** Visual Haki's foresight: every point sees further, the blow is told for the moment it lands, and nobody is shown through a wall. */
public final class ForesightTests {
    static final String SRC = "src/main/java/com/hexhaki/piece/";

    public static void main(String[] args) throws Exception {
        grows();
        walks();
        strikes();
        warlords();
        ring();
        plainSight();
        Check.done("ForesightTests");
    }

    static void grows() {
        int cap = ProgressConfig.get().cap(Attribute.VISUAL);
        for (int p = 1; p <= cap; p++) {
            Check.that(Foresight.ahead(p, false) >= Foresight.ahead(p - 1, false) && Foresight.range(p, false) > Foresight.range(p - 1, false)
                && Foresight.echo(p, false) >= Foresight.echo(p - 1, false) && Foresight.most(p, false) >= Foresight.most(p - 1, false),
                "point " + p + " sees no less than the one before");
        }
        Check.that(Foresight.ahead(0, false) == Foresight.AHEAD_LEAST && Foresight.ahead(cap, false) == Foresight.AHEAD_MOST
            && Foresight.ahead(cap * 9, false) == Foresight.AHEAD_MOST, "from half a second to over one, and no further with Legend ranks");
        Check.that(Foresight.ahead(cap, true) > Foresight.ahead(cap, false) && Foresight.range(cap, true) > Foresight.range(cap, false)
            && Foresight.echo(cap, true) > Foresight.echo(cap, false) && Foresight.most(cap, true) > Foresight.most(cap, false), "Future Sight sees the furthest");
        Check.that(Foresight.ahead(cap, true) < 128 && Foresight.most(cap, true) <= 32, "what it sees fits its message");
        Check.that(Foresight.seconds(24).equals("1.2 s"), "told in seconds");
    }

    static void walks() {
        double[] on = Foresight.steer(0.2, 0.0, 0.2, 0.0, 4.0, 14.0);
        Check.near(on[0], 2.8, 1.0E-6, "a straight walk goes on straight");
        Check.near(on[1], 0.0, 1.0E-6, "and never aside");
        // round a circle of four blocks: where it stands fourteen ticks on, seen from two stretches of four ticks
        double turn = 0.05;
        double pace = 0.2;
        double[] at = new double[2];
        double[] v = new double[2];
        double[] w = new double[2];
        for (int t = -8; t < 14; t++) {
            double dx = Math.cos(turn * (t + 0.5)) * pace;
            double dz = Math.sin(turn * (t + 0.5)) * pace;
            double[] into = t < -4 ? w : t < 0 ? v : at;
            into[0] += dx / (t < 0 ? 4.0 : 1.0);
            into[1] += dz / (t < 0 ? 4.0 : 1.0);
        }
        double[] round = Foresight.steer(v[0], v[1], w[0], w[1], 4.0, 14.0);
        Check.that(Math.hypot(round[0] - at[0], round[1] - at[1]) < 0.45, "a circle goes on round: off by " + Math.hypot(round[0] - at[0], round[1] - at[1]));
        double[] back = Foresight.steer(-0.2, 0.0, 0.2, 0.0, 4.0, 10.0);
        Check.near(back[0], -2.0, 1.0E-6, "an about-turn is a new line, not a circle");
        Check.that(Math.hypot(Foresight.steer(0.0, 0.0, 0.2, 0.0, 4.0, 20.0)[0], 0.0) == 0.0, "whoever stands still stays");
        Check.that(Foresight.drift(1.0, 0.0, 200.0)[0] < 11.2 && Foresight.drift(1.0, 0.0, 1.0)[0] == 1.0, "a throw is slowed by the air");
    }

    static void strikes() {
        Check.near(Foresight.strikes(1.5, 2.0, 0.0, 7.0), 7.0, 0.0, "within reach: once its arm is ready");
        Check.near(Foresight.strikes(4.0, 2.0, 0.25, 3.0), 8.0, 1.0E-9, "walking up: once it is there");
        Check.near(Foresight.strikes(3.0, 2.0, 0.25, 9.0), 9.0, 0.0, "there before its arm is ready: when that is");
        Check.that(Foresight.strikes(4.0, 2.0, 0.0, 0.0) < 0.0 && Foresight.strikes(4.0, 2.0, -0.2, 0.0) < 0.0, "not coming: no blow");
        Check.that(Foresight.strikes(12.0, 2.0, 0.2, 0.0) < 0.0, "too far to tell: no blow");
        Check.that(Foresight.caught(2.3, 2.0) && !Foresight.caught(2.5, 2.0), "a step back out of reach is seen");
    }

    /** A warlord's blade is told of for where and when it truly passes. */
    static void warlords() {
        for (Who who : Who.values()) {
            for (WarlordRules.Act act : who.acts()) {
                for (WarlordRules.Stroke s : act.strokes()) {
                    for (WarlordRules.Blow b : s.blows()) {
                        if (b.hit() == WarlordRules.Hit.BLADE) {
                            double[] swings = com.hexhaki.piece.server.WarlordMoves.swings(who, s, b);
                            Check.that(swings[0] < swings[1] && swings[1] > 2.0 && swings[1] < 14.0 && swings[2] >= 0.0 && swings[2] <= b.to() - b.at(),
                                who.label + "'s " + s.clip() + ": " + java.util.Arrays.toString(swings));
                            Check.that(swings[0] == 0.0 || who.size > 2.0, who.label + "'s blade finds whoever is close, unless he is a giant");
                        }
                    }
                }
            }
        }
    }

    static void ring() {
        Check.that(ForesightArt.tint(40.0, 1.0) != ForesightArt.tint(0.0, 1.0) && ForesightArt.tint(0.0, 1.0) == ForesightArt.DANGER,
            "the ring is red as the blow lands");
        Check.that(ForesightArt.tint(0.0, 0.0) != ForesightArt.DANGER, "and pale for whoever is out of its reach");
        double last = 0.0;
        for (double d = 0.0; d < 40.0; d += 0.5) {
            Check.that(ForesightArt.met(d) >= last && ForesightArt.met(d) <= 1.0, "a shot's ring never fills the view close up");
            last = ForesightArt.met(d);
        }
    }

    static String code(String file) throws Exception {
        return Files.readString(Path.of(SRC + file)).replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\n]*", "");
    }

    static void plainSight() throws Exception {
        String sight = code("server/Foreseer.java");
        int look = sight.indexOf("static void look(");
        Check.that(look > 0 && sight.indexOf("if (!seen(player, body, sight, now))", look) < sight.indexOf("marks.add(mark)", look)
            && sight.indexOf("if (!seen(player, body, sight, now))", look) > look, "nobody is told of without a clear line of sight");
        Check.that(sight.contains("Hulls.clip("), "blocks and ships' hulls are both in the way of it");
        for (String file : new String[] {"client/haki/ForesightFx.java", "client/haki/Echoes.java", "client/haki/Foreseen.java"}) {
            String fx = code(file);
            Check.that(!fx.contains("disableDepthTest") && !fx.contains("f_110111_") && !fx.contains("NO_DEPTH") && !fx.contains("GL_ALWAYS")
                && !fx.contains("m_69465_"), file + " never draws over what is in front of it");
        }
        for (String gone : new String[] {"client/haki/ObservationFlames.java", "haki/ObservationFlame.java"}) {
            Check.that(!Files.exists(Path.of(SRC + gone)), gone + " is gone");
        }
        Check.that(!code("server/ObservationServer.java").contains("m_142572_") && code("server/ObservationServer.java").contains("Foreseer.look("),
            "the server looks ahead for whoever has it on");
    }
}
