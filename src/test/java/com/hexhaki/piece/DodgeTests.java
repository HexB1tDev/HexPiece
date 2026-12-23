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

import com.hexhaki.piece.haki.Dodge;
import com.hexhaki.piece.haki.DodgeRules;
import com.hexhaki.piece.haki.DodgeRules.Weight;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.function.IntUnaryOperator;

/** Visual Haki's dodges (haki/DodgeRules): the part a shot would strike leaves its line, a blow is left behind, and every one has a clip. */
public final class DodgeTests {
    static final String CLIPS = "src/main/resources/assets/hexhaki/player_animation/";
    static final IntUnaryOperator CHANCE = new Random(7)::nextInt;

    public static void main(String[] args) throws Exception {
        clips();
        shots();
        blows();
        ways();
        Check.done("DodgeTests");
    }

    static void clips() throws Exception {
        for (Dodge d : Dodge.values()) {
            Path file = Path.of(CLIPS + d.clip() + ".json");
            Check.that(Files.exists(file), d + " has its clip");
            String json = Files.readString(file);
            Check.that(!json.contains("\"tick\": 0,"), d + " eases out of whatever the body was doing (no key on its first tick)");
            Check.that(json.contains("\"isLoop\": false"), d + " ends");
            boolean legs = json.contains("\"rightLeg\"");
            if (d.kind().equals("HEAD") || d == Dodge.BOW) {
                Check.that(!legs, d + " leaves the legs to whatever they are doing");
            }
            java.util.regex.Matcher end = java.util.regex.Pattern.compile("\"endTick\": (\\d+)").matcher(json);
            Check.that(end.find() && Integer.parseInt(end.group(1)) >= d.ticks, d + "'s clip lasts its whole way");
            Check.that(Dodge.byCode(d.ordinal()) == d && (d.part() == (d.far == 0.0)), d + " by its code, going somewhere only if it takes time");
            Check.that(DodgeRules.other(DodgeRules.other(d)) == d, d + " and its other side");
        }
    }

    /** A shot along (dr, df) past (or, of) at a height, a thousand times: every answer is one of {@code fit}. */
    static void fits(String what, double dr, double df, double or, double of, double height, Dodge... fit) {
        List<Dodge> all = List.of(fit);
        java.util.Set<Dodge> seen = java.util.EnumSet.noneOf(Dodge.class);
        for (int i = 0; i < 1000; i++) {
            seen.add(DodgeRules.shot(dr, df, or, of, height, CHANCE));
        }
        Check.that(all.containsAll(seen) && seen.size() == all.size(), what + ": " + seen);
    }

    static void shots() {
        // from straight ahead (flying backward in the player's frame)
        fits("at the head, to its right side", 0, -1, 0.15, 0, 0.9, Dodge.HEAD_LEFT);
        fits("at the head, to its left side", 0, -1, -0.15, 0, 0.9, Dodge.HEAD_RIGHT);
        fits("dead between the eyes", 0, -1, 0, 0, 0.9, Dodge.HEAD_LEFT, Dodge.HEAD_RIGHT);
        fits("from behind, at the head's right", 0, 1, 0.15, 0, 0.9, Dodge.HEAD_LEFT);
        fits("across the face", 1, 0, 0, 0.12, 0.9, Dodge.HEAD_BACK);
        fits("across the back of the head", 1, 0, 0, -0.12, 0.9, Dodge.BOW);
        fits("at the right of the chest", 0, -1, 0.2, 0, 0.7, Dodge.CHEST_LEFT, Dodge.LEAN);
        fits("low at the left of the chest", 0, -1, -0.2, 0, 0.5, Dodge.CHEST_RIGHT);
        fits("across the chest", -1, 0, 0, 0.1, 0.6, Dodge.LEAN);
        fits("at the right knee", 0, -1, 0.12, 0, 0.2, Dodge.LEG_RIGHT);
        fits("at the left knee", 0, -1, -0.12, 0, 0.2, Dodge.LEG_LEFT);
        fits("across both legs", 1, 0, 0, 0.0, 0.2, Dodge.HOP);
        fits("straight down", 0, 0, 0, 0, 1.0, Dodge.BOW);
        // the part goes away from the side the shot passes on, whatever way it flies
        for (int i = 0; i < 4000; i++) {
            double a = i * 0.37;
            double dr = Math.sin(a);
            double df = Math.cos(a);
            double off = (i % 2 == 0 ? 0.2 : -0.2);
            double or = df * off;
            double of = -dr * off;
            Dodge d = DodgeRules.shot(dr, df, or, of, 0.9, CHANCE);
            double mr = d == Dodge.HEAD_LEFT ? -1 : d == Dodge.HEAD_RIGHT ? 1 : 0;
            double mf = d == Dodge.HEAD_BACK ? -1 : d == Dodge.BOW ? 1 : 0;
            Check.that(mr * or + mf * of < 0, "the head leaves the shot's side (" + i + ")");
        }
    }

    static void blows() {
        for (Weight w : Weight.values()) {
            for (int i = 0; i < 600; i++) {
                double a = i * 0.41;
                double l = 0.8 + i % 9;
                double r = Math.sin(a) * l;
                double f = Math.cos(a) * l;
                List<Dodge> some = DodgeRules.blow(w, r, f, i % 3 == 0 ? 0 : 1.8, true, i % 2 == 0 ? "STEP" : "TWIST", CHANCE);
                Check.that(some.size() >= 4 && some.stream().distinct().count() == some.size(), w + ": several to try, none twice");
                Check.that(some.stream().noneMatch(Dodge::part), w + ": every one goes somewhere");
                Check.that(!some.get(0).kind().equals(i % 2 == 0 ? "STEP" : "TWIST"), w + ": never the same kind twice running");
                boolean near = i % 3 != 0 && l <= DodgeRules.CLOSE;
                Check.that(near && f > 0 || !some.contains(Dodge.OVER), w + ": over nobody but one close ahead");
                if (Math.abs(r) > 0.6 * l) {
                    double[] go = DodgeRules.reach(some.get(0), w, r, f);
                    Dodge d = some.get(0);
                    Check.that(d.kind().equals("SPIN") || d == Dodge.OVER || go[0] * r <= 0, w + ": away from the side it came from (" + d + ")");
                }
            }
        }
        List<Dodge> air = DodgeRules.blow(Weight.LIGHT, 1, 1, 1.8, false, "", CHANCE);
        Check.that(air.stream().allMatch(d -> d.kind().equals("TWIST")), "in the air: a twist");
        Check.that(DodgeRules.weight(1, 20) == Weight.LIGHT && DodgeRules.weight(3, 20) == Weight.MIDDLING && DodgeRules.weight(8, 20) == Weight.HEAVY,
            "a blow's weight by the share of the health it would take");
        Check.that(!DodgeRules.blow(Weight.HEAVY, 0, 2, 6.0, true, "", CHANCE).contains(Dodge.OVER), "nobody flips over a giant");
    }

    static void ways() {
        for (Dodge d : Dodge.values()) {
            if (d.part()) {
                continue;
            }
            double was = -1.0E-9;
            for (int i = 0; i <= 20; i++) {
                double x = DodgeRules.along(d, i / 20.0);
                Check.that(x > was, d + " always goes on");
                was = x;
            }
            Check.that(DodgeRules.along(d, 0) == 0 && Math.abs(DodgeRules.along(d, 1) - 1) < 1.0E-9, d + " from here to its end");
            Check.that(DodgeRules.along(d, 1.0 / d.ticks) * d.far > (d.rise > 2 ? 0.25 : 0.4), d + " is off at once");
            Check.that(DodgeRules.up(0) == 0 && DodgeRules.up(1) == 0 && DodgeRules.up(0.5) == 1, "up and down again");
        }
        for (double l = 0.8; l <= DodgeRules.CLOSE; l += 0.3) {
            // round them, never through them, and ending beside them
            for (Dodge d : new Dodge[] {Dodge.SPIN_LEFT, Dodge.SPIN_RIGHT}) {
                double[] go = DodgeRules.reach(d, Weight.LIGHT, 0, l);
                Check.that((d.left() ? go[0] < 0 : go[0] > 0) && Math.abs(go[1] - l) < 1.0E-9, d + " comes out at their side");
                double least = 9.0;
                for (int i = 1; i <= 10; i++) {
                    double t = i / 10.0;
                    double along = DodgeRules.along(d, t);
                    double bow = DodgeRules.bow(d, t) * (d.left() ? -1 : 1);
                    // a direction's right hand in this frame: (f, -r)
                    double r = go[0] * along + go[1] * bow;
                    double f = go[1] * along - go[0] * bow;
                    least = Math.min(least, Math.hypot(r, f - l));
                }
                Check.that(least >= Math.min(0.75, l * 0.85), d + " keeps clear of them at " + l + " (" + least + ")");
            }
            double[] over = DodgeRules.reach(Dodge.OVER, Weight.MIDDLING, 0, l);
            Check.that(over[1] >= l + 1.5, "over them and down behind them at " + l);
        }
        Check.that(DodgeRules.grace(Dodge.BACKSPRING, true) == DodgeRules.GRACE_PVP && DodgeRules.grace(Dodge.BACKSPRING, false) == 20,
            "a dodge lets the rest of the moment by: its whole length, less against a player");
    }
}
