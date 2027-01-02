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

import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.sword.BladePaths;
import com.hexhaki.piece.sword.Grade;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.KatanaItem;
import com.hexhaki.piece.sword.NamedArt;
import com.hexhaki.piece.sword.NamedEdge;
import com.hexhaki.piece.sword.BladeSparks;
import com.hexhaki.piece.sword.SwingView;
import com.hexhaki.piece.sword.SwordAnims;
import com.hexhaki.piece.sword.SwordCombo;
import com.hexhaki.piece.sword.SwordMove;
import com.hexhaki.piece.sword.SwordMove.Branch;
import com.hexhaki.piece.sword.SwordRules;
import com.hexhaki.piece.sword.SwordSounds;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 2.1.4: the Swordsman (pure): the katanas, the moves and their animations and blade paths, the strings, the charge's numbers. */
public final class SwordTests {
    static final Path ANIMATIONS = Path.of("src/main/resources/assets/hexhaki/player_animation");

    public static void main(String[] args) throws Exception {
        names();
        categories();
        katanas();
        moves();
        animations();
        steadyGrip();
        combo();
        flurry();
        sparks();
        rules();
        koiguchi();
        bigSlash();
        wave();
        sounds();
        dragonSounds();
        holster();
        wholeArms();
        drawView();
        swingView();
        maces();
        wifi();
        bagua();
        iai();
        aim();
        mastery();
        traits();
        bladesPage();
        bladeWiring();
        namedEdges();
        namedArt();
        Check.done("SwordTests");
    }

    /**
     * A swing from the eye (sword/SwingView): every one the body plays is seen there; it takes the blade up where it was and lays it back in the
     * held blade's place, never jumping; a cut is a broad one, the hand never turning on the handle; the arm's
     * cut-off end is never on the screen.
     */
    static void swingView() {
        List<Integer> all = new ArrayList<>(List.of(SwordAnims.RELEASE, SwordAnims.QUICK_DRAW, SwordAnims.QUICK_CUT, SwordAnims.CLASH, SwordAnims.FLURRY, SwordAnims.FLURRY_END));
        for (SwordMove m : SwordMove.values()) {
            all.add(SwordAnims.MOVES + m.ordinal());
        }
        for (Katana k : new Katana[] {Katana.CRIMSON_DAWN, Katana.GRYPHON, Katana.YORU, Katana.IRON_MACE, Katana.COOPER_MALLET, Katana.MURAKUMOGIRI}) {
            SwingView.Seen held = SwingView.held(k);
            for (int anim : all) {
                Check.that(SwingView.shows(anim), "seen from the eye: " + anim);
                String who = k + " " + SwordAnims.name(anim, k);
                double end = SwordAnims.duration(anim, k) * SwordAnims.pace(SwordAnims.name(anim, k));
                Check.that(apart(SwingView.at(k, anim, 0.0, held, false), held) < 0.02, who + " begins where the blade is: " + apart(SwingView.at(k, anim, 0.0, held, false), held));
                if (anim != SwordAnims.FLURRY) {
                    Check.that(apart(SwingView.at(k, anim, end, held, false), held) < 0.02, who + " ends in the held blade's place");
                }
                SwingView.Seen last = held;
                List<double[]> ways = new ArrayList<>();
                for (double t = 0.0; t <= end; t += 0.125) {
                    SwingView.Seen now = SwingView.at(k, anim, t, held, false);
                    double[] point = blade(now);
                    Check.that(Double.isFinite(point[0] + point[1] + point[2] + now.right().p()[0]), who + " finite at " + t);
                    Check.that(apart(now, last) < 0.66, who + " jumps at " + t + ": " + apart(now, last));
                    last = now;
                    double[] hold = SwingView.hold(now);
                    Check.that(Math.abs(hold[0]) < 1.0 && hold[1] > -27.0 && hold[1] < 97.0, who + " the hand closed on the handle at " + t + ": " + hold[0] + " aside, " + hold[1]);
                    ways.add(point);
                    for (boolean slim : new boolean[] {false, true}) {
                        GunTests.screen(new com.hexhaki.piece.gun.GunAimView.View(new float[0][], now.pose(k, slim, 0.0F, 0.0F).right(), null, null, new double[3], new double[3], -1.0F, 0.0), slim,
                            who + " at " + t);
                    }
                }
                if (anim != SwordAnims.CLASH && anim != SwordAnims.MOVES + SwordMove.TSUKI.ordinal()) {
                    double broad = 0.0;
                    for (double[] a : ways) {
                        for (double[] b : ways) {
                            broad = Math.max(broad, Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, a[0] * b[0] + a[1] * b[1] + a[2] * b[2])))));
                        }
                    }
                    Check.that(broad > 105.0, who + " is a broad cut: " + broad + " degrees");
                }
            }
        }
    }

    /**
     * A mace from the eye: what is seen of a blow is its head. It crosses the middle of the view, stands in sight where the blow has
     * stopped it, and is out of it only while it is swung back; held ready for the charged blow it is in sight all the while.
     */
    static void maces() {
        List<Integer> all = new ArrayList<>(List.of(SwordAnims.RELEASE));
        for (SwordMove.Branch branch : SwordMove.Branch.values()) {
            for (SwordMove m : com.hexhaki.piece.sword.SwordCombo.string(branch)) {
                all.add(SwordAnims.MOVES + m.ordinal());
            }
        }
        for (Katana k : Katana.values()) {
            if (k.category() != Katana.Category.MACE || k == Katana.NAPOLEON) {
                continue;
            }
            SwingView.Seen held = SwingView.held(k);
            for (int anim : all) {
                String name = SwordAnims.name(anim, k);
                double end = SwordAnims.duration(anim, k) * SwordAnims.pace(name);
                double nearest = 90.0;
                int gone = 0;
                int longest = 0;
                for (double t = 0.0; t <= end; t += 0.25) {
                    double[] at = head(SwingView.at(k, anim, t, held, false), k);
                    nearest = Math.min(nearest, Math.hypot(at[0], at[1]));
                    gone = Math.abs(at[0]) < 50.0 && Math.abs(at[1]) < 36.0 ? 0 : gone + 1;
                    longest = Math.max(longest, gone);
                }
                Check.that(nearest < 14.0, k + " " + name + ": the head goes over the crosshair, " + nearest + " degrees off");
                Check.that(longest * 0.25 <= 0.36 * end, k + " " + name + ": the head is out of sight for " + longest * 0.25 + " of " + end + " ticks");
            }
            for (float t = 0.0F; t < 60.0F; t += 0.5F) {
                double[] at = head(SwingView.of(com.hexhaki.piece.sword.DrawView.charge(k, false, t, 0.0F, t)), k);
                Check.that(Math.abs(at[0]) < 45.0 && at[1] < 32.0, k + ": the head in sight while a blow is charged (" + at[0] + ", " + at[1] + ")");
            }
        }
    }

    /** The iai held with the blade already out: taken from the hold, seen to build in the view the whole time, and its cut running on from it. */
    private static void coiled(Katana katana) {
        SwingView.Seen held = SwingView.held(katana);
        Check.that(angle(SwingView.coil(katana, 0.0, null), held) < 1.0, katana + ": the iai with the blade out begins at the hold");
        Check.that(angle(SwingView.coil(katana, 8.0, null), held) > 40.0, katana + ": the blade is brought round into it at once");
        for (double t = 6.0; t <= 60.0; t += 1.0) {
            SwingView.Seen s = SwingView.coil(katana, t, null);
            double[] p = s.blade().p();
            double[] way = blade(s);
            double mid = 6.0 * katana.size() / 16.0;
            double ahead = -(p[2] + way[2] * mid);
            double side = Math.toDegrees(Math.atan2(p[0] + way[0] * mid, ahead));
            double up = Math.toDegrees(Math.atan2(p[1] + way[1] * mid, ahead));
            Check.that(ahead > 0.1 && Math.abs(side) < 40.0 && up < -2.0 && up > -32.0, katana + ": the blade in sight under the crosshair, held "
                + t + " ticks (" + side + ", " + up + ")");
        }
        Check.that(angle(SwingView.coil(katana, 10.0, null), SwingView.coil(katana, 40.0, null)) > 3.0, katana + ": and drawn in as it builds");
        Check.that(SwingView.gleam(katana, 40.0) > 0.95F, katana + ": gleaming when it is full");
        SwingView.Seen last = SwingView.coil(katana, 30.0, null);
        Check.that(angle(SwingView.at(katana, SwordAnims.QUICK_CUT, 0.0, last, false), last) < 1.0, katana + ": its cut begins where it was held");
    }

    /** The angle between two seen blades (degrees). */
    private static double angle(SwingView.Seen a, SwingView.Seen b) {
        double[] u = blade(a);
        double[] v = blade(b);
        return Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, u[0] * v[0] + u[1] * v[1] + u[2] * v[2]))));
    }

    /** Where the middle of a mace's head is seen: degrees right of the crosshair, and up. */
    private static double[] head(SwingView.Seen s, Katana k) {
        double[] way = blade(s);
        double far = (k.tip() - (k == Katana.IRON_MACE ? 8.0 : 4.0)) * k.size() / 16.0; // (the Kanabo is spiked half its length)
        double[] p = s.blade().p();
        double ahead = Math.max(0.05, -(p[2] + way[2] * far));
        return new double[] {Math.toDegrees(Math.atan2(p[0] + way[0] * far, ahead)), Math.toDegrees(Math.atan2(p[1] + way[1] * far, ahead))};
    }

    /** The way a seen blade points (its model's +y). */
    private static double[] blade(SwingView.Seen s) {
        double[] q = s.blade().q();
        return new double[] {2.0 * (q[0] * q[1] - q[3] * q[2]), 1.0 - 2.0 * (q[0] * q[0] + q[2] * q[2]), 2.0 * (q[1] * q[2] + q[3] * q[0])};
    }

    /** How far two views of a blade are apart: of its way and its place, whichever is more (blocks). */
    private static double apart(SwingView.Seen a, SwingView.Seen b) {
        double[] x = blade(a);
        double[] y = blade(b);
        double[] p = a.blade().p();
        double[] q = b.blade().p();
        return Math.max(Math.sqrt((x[0] - y[0]) * (x[0] - y[0]) + (x[1] - y[1]) * (x[1] - y[1]) + (x[2] - y[2]) * (x[2] - y[2])),
            Math.sqrt((p[0] - q[0]) * (p[0] - q[0]) + (p[1] - q[1]) * (p[1] - q[1]) + (p[2] - q[2]) * (p[2] - q[2])));
    }

    /**
     * 6.7.4: each blade's own mastery (sword/BladeMastery): ten levels, each dearer than the last and dearer for a finer blade, a level
     * read back from the experience that reaches it; the gates in order and Napoleon's all open; a little sharper each level; a cut and
     * a fall worth a bounded amount; the next gate named.
     */
    static void mastery() {
        Check.that(com.hexhaki.piece.sword.BladeMastery.SLASH < com.hexhaki.piece.sword.BladeMastery.TRAIT
            && com.hexhaki.piece.sword.BladeMastery.TRAIT < com.hexhaki.piece.sword.BladeMastery.WIFI
            && com.hexhaki.piece.sword.BladeMastery.WIFI < com.hexhaki.piece.sword.BladeMastery.MAX
            && com.hexhaki.piece.sword.BladeMastery.MAX == 10, "the slash, the character, WiFi Haki, then the top at 10");
        for (Katana k : Katana.values()) {
            Check.that(com.hexhaki.piece.sword.BladeMastery.need(k, 0) == 0 && com.hexhaki.piece.sword.BladeMastery.level(k, 0) == 0, k + ": starts at 0");
            for (int l = 1; l <= com.hexhaki.piece.sword.BladeMastery.MAX; l++) {
                int need = com.hexhaki.piece.sword.BladeMastery.need(k, l);
                int step = need - com.hexhaki.piece.sword.BladeMastery.need(k, l - 1);
                Check.that(step > 0 && (l == 1 || step > com.hexhaki.piece.sword.BladeMastery.need(k, l - 1) - com.hexhaki.piece.sword.BladeMastery.need(k, l - 2)),
                    k + ": each level dearer than the last (" + l + ")");
                Check.that(com.hexhaki.piece.sword.BladeMastery.level(k, need) == l && com.hexhaki.piece.sword.BladeMastery.level(k, need - 1) == l - 1,
                    k + ": level " + l + " read back from its experience");
                Check.that(com.hexhaki.piece.sword.BladeMastery.progress(k, need) == 0.0F || l == com.hexhaki.piece.sword.BladeMastery.MAX, k + ": a level begins empty");
            }
            Check.that(com.hexhaki.piece.sword.BladeMastery.level(k, Integer.MAX_VALUE) == com.hexhaki.piece.sword.BladeMastery.MAX
                && com.hexhaki.piece.sword.BladeMastery.progress(k, Integer.MAX_VALUE) == 1.0F, k + ": never past the top");
            boolean napoleon = k == Katana.NAPOLEON;
            Check.that(com.hexhaki.piece.sword.BladeMastery.open(k, 0, com.hexhaki.piece.sword.BladeMastery.SLASH) == napoleon,
                k + ": the slash shut at 0" + (napoleon ? ", except the Soru fruit's own blade" : ""));
            Check.that(com.hexhaki.piece.sword.BladeMastery.open(k, com.hexhaki.piece.sword.BladeMastery.MAX, com.hexhaki.piece.sword.BladeMastery.WIFI) == (k.category() == Katana.Category.KATANA)
                && com.hexhaki.piece.sword.BladeMastery.wifi(k) == (k.category() == Katana.Category.KATANA)
                && com.hexhaki.piece.sword.BladeMastery.open(k, com.hexhaki.piece.sword.BladeMastery.WIFI, com.hexhaki.piece.sword.BladeMastery.SLASH),
                k + ": a gate open at and past its level, WiFi Haki's a katana's alone");
        }
        Check.that(com.hexhaki.piece.sword.BladeMastery.need(Katana.SILVER_CRANE, 5) < com.hexhaki.piece.sword.BladeMastery.need(Katana.CRIMSON_DAWN, 5)
            && com.hexhaki.piece.sword.BladeMastery.need(Katana.CRIMSON_DAWN, 5) < com.hexhaki.piece.sword.BladeMastery.need(Katana.COBALT_STORM, 5)
            && com.hexhaki.piece.sword.BladeMastery.need(Katana.COBALT_STORM, 5) < com.hexhaki.piece.sword.BladeMastery.need(Katana.YORU, 5),
            "a finer blade asks more");
        Check.that(com.hexhaki.piece.sword.BladeMastery.damage(0) == 1.0F && Math.abs(com.hexhaki.piece.sword.BladeMastery.damage(10) - 1.2F) < 1e-6
            && com.hexhaki.piece.sword.BladeMastery.damage(99) == com.hexhaki.piece.sword.BladeMastery.damage(10), "2% sharper a level, a fifth at the top");
        for (float d = 0; d < 200; d += 0.5F) {
            int h = com.hexhaki.piece.sword.BladeMastery.hit(d);
            Check.that(h >= 1 && h <= com.hexhaki.piece.sword.BladeMastery.HIT_MOST, "a cut is worth 1 to " + com.hexhaki.piece.sword.BladeMastery.HIT_MOST);
            int f = com.hexhaki.piece.sword.BladeMastery.kill(d * 10);
            Check.that(f >= com.hexhaki.piece.sword.BladeMastery.KILL_LEAST && f <= com.hexhaki.piece.sword.BladeMastery.KILL_MOST, "a fall is bounded");
        }
        Check.that(com.hexhaki.piece.sword.BladeMastery.kill(20) < com.hexhaki.piece.sword.BladeMastery.kill(600), "a bigger foe teaches more");
        // a plain blade's slash after some forty fallen fighters, its top after a few hundred
        int fight = 6 * com.hexhaki.piece.sword.BladeMastery.hit(6.0F) + com.hexhaki.piece.sword.BladeMastery.kill(20);
        Check.that(com.hexhaki.piece.sword.BladeMastery.need(Katana.SILVER_CRANE, 3) / fight >= 15
            && com.hexhaki.piece.sword.BladeMastery.need(Katana.SILVER_CRANE, 3) / fight <= 60, "the slash takes a few dozen fights");
        Check.that(com.hexhaki.piece.sword.BladeMastery.need(Katana.YORU, 10) / fight >= 200, "Yoru's top takes hundreds");
        Check.that(com.hexhaki.piece.sword.BladeMastery.nextGate(Katana.FROSTGLASS, 0) == com.hexhaki.piece.sword.BladeMastery.SLASH
            && com.hexhaki.piece.sword.BladeMastery.nextGate(Katana.FROSTGLASS, 3) == com.hexhaki.piece.sword.BladeMastery.TRAIT
            && com.hexhaki.piece.sword.BladeMastery.nextGate(Katana.FROSTGLASS, 9) == com.hexhaki.piece.sword.BladeMastery.MAX
            && com.hexhaki.piece.sword.BladeMastery.nextGate(Katana.FROSTGLASS, 10) > com.hexhaki.piece.sword.BladeMastery.MAX
            && com.hexhaki.piece.sword.BladeMastery.nextGate(Katana.FROSTGLASS, 5) == com.hexhaki.piece.sword.BladeMastery.WIFI
            && com.hexhaki.piece.sword.BladeMastery.nextGate(Katana.YORU, 5) == com.hexhaki.piece.sword.BladeMastery.MAX, "the next gate, Yoru's without WiFi Haki");
        for (Katana k : new Katana[] {Katana.YORU, Katana.GRYPHON, Katana.IRON_MACE, Katana.MURAKUMOGIRI, Katana.NAPOLEON}) {
            Check.that(!com.hexhaki.piece.sword.BladeMastery.wifi(k) && com.hexhaki.piece.sword.BladeMastery.opens(k, com.hexhaki.piece.sword.BladeMastery.WIFI).isEmpty(), k + ": no WiFi Haki");
        }
        Check.that(com.hexhaki.piece.sword.BladeMastery.wifi(Katana.YAKUZA_KASEN) && !com.hexhaki.piece.sword.BladeMastery.wifi(null), "the cane's katana has it, an empty hand not");
        for (int l = 0; l <= com.hexhaki.piece.sword.BladeMastery.MAX; l++) {
            boolean gate = l == 3 || l == 5 || l == 8 || l == 10;
            Check.that(com.hexhaki.piece.sword.BladeMastery.opens(Katana.FROSTGLASS, l).isEmpty() != gate, "a gate names what it opens (" + l + ")");
            Check.that(!com.hexhaki.piece.sword.BladeMastery.rank(l).isEmpty(), "every level named");
        }
        Check.that(com.hexhaki.piece.sword.BladeMastery.opens(Katana.IRON_MACE, 3).equals("Thunder Bagua")
            && com.hexhaki.piece.sword.BladeMastery.opens(Katana.FROSTGLASS, 5).contains("Frostbite"), "a Kanabo's slash is its Thunder Bagua");
        int[] saved = com.hexhaki.piece.sword.BladeMastery.latest;
        com.hexhaki.piece.sword.BladeMastery.latest = new int[0];
        Check.that(com.hexhaki.piece.sword.BladeMastery.xp(Katana.YORU) == 0 && com.hexhaki.piece.sword.BladeMastery.xp(null) == 0, "nothing before the server's word");
        int[] some = new int[Katana.values().length];
        some[Katana.YORU.ordinal()] = 777;
        com.hexhaki.piece.sword.BladeMastery.latest = some;
        Check.that(com.hexhaki.piece.sword.BladeMastery.xp(Katana.YORU) == 777 && com.hexhaki.piece.sword.BladeMastery.xp(Katana.SUNFIRE) == 0, "the client's copy read");
        com.hexhaki.piece.sword.BladeMastery.latest = saved;
    }

    /**
     * 6.7.4: each blade's character (sword/BladeTrait): every blade has one, from its temper and its story; fifteen kinds, each named
     * once in its own colour; asleep before the mastery wakes it, at full strength at the top; the numbers sane.
     */
    static void traits() {
        Set<String> labels = new HashSet<>();
        Set<Integer> colours = new HashSet<>();
        EnumSet<com.hexhaki.piece.sword.BladeTrait> used = EnumSet.noneOf(com.hexhaki.piece.sword.BladeTrait.class);
        for (com.hexhaki.piece.sword.BladeTrait t : com.hexhaki.piece.sword.BladeTrait.values()) {
            Check.that(labels.add(t.label) && colours.add(t.colour) && (t.colour >>> 24) == 0xFF && t.text.endsWith("."),
                t + ": its own name and colour, a sentence of what it does");
        }
        for (Katana k : Katana.values()) {
            used.add(com.hexhaki.piece.sword.BladeTrait.of(k));
        }
        Check.that(used.size() == com.hexhaki.piece.sword.BladeTrait.values().length, "every character belongs to a blade");
        Check.that(com.hexhaki.piece.sword.BladeTrait.of(Katana.FROSTGLASS) == com.hexhaki.piece.sword.BladeTrait.FROST
            && com.hexhaki.piece.sword.BladeTrait.of(Katana.SUNFIRE) == com.hexhaki.piece.sword.BladeTrait.BURN
            && com.hexhaki.piece.sword.BladeTrait.of(Katana.COBALT_STORM) == com.hexhaki.piece.sword.BladeTrait.SHOCK
            && com.hexhaki.piece.sword.BladeTrait.of(Katana.VENOM_ORCHID) == com.hexhaki.piece.sword.BladeTrait.VENOM
            && com.hexhaki.piece.sword.BladeTrait.of(Katana.YORU) == com.hexhaki.piece.sword.BladeTrait.SUNDER, "a blade's character fits its name");
        Check.that(com.hexhaki.piece.sword.BladeTrait.strength(4) == 0.0F && com.hexhaki.piece.sword.BladeTrait.strength(5) == 1.0F
            && com.hexhaki.piece.sword.BladeTrait.strength(9) == 1.0F && com.hexhaki.piece.sword.BladeTrait.strength(10) == 1.5F, "asleep, awake, full");
        Check.that(com.hexhaki.piece.sword.BladeTrait.KEEN_CHANCE > 0 && com.hexhaki.piece.sword.BladeTrait.KEEN_CHANCE * 1.5 < 0.5
            && com.hexhaki.piece.sword.BladeTrait.DRAIN_SHARE * 1.5F < 0.3F && com.hexhaki.piece.sword.BladeTrait.SUNDER_SHARE * 1.5F < 0.5F
            && com.hexhaki.piece.sword.BladeTrait.SWIFT_COOLDOWN > 0.5 && com.hexhaki.piece.sword.BladeTrait.SWIFT_COOLDOWN < 1.0, "no character overwhelms the fight");
        Check.that(com.hexhaki.piece.sword.BladeTrait.ticks(40, 1.5F) == 60 && com.hexhaki.piece.sword.BladeTrait.ticks(40, 0.0F) == 0, "durations scaled");
    }

    /**
     * 6.7.4: the log's Blades section (ui/AbilitiesPage.blades): the blade in the hand first, then the most learnt; nothing unlearnt but
     * the one held; a placeholder when none; each line its mastery as the key and its character in its line; and the board's lines
     * (ui/AbilityPanel): the flying slash and WiFi Haki dim until the held blade's mastery opens them, the note naming the blade.
     */
    static void bladesPage() {
        List<com.hexhaki.piece.ui.AbilitiesPage.Blade> learnt = List.of(new com.hexhaki.piece.ui.AbilitiesPage.Blade(Katana.FROSTGLASS, 4000),
            new com.hexhaki.piece.ui.AbilitiesPage.Blade(Katana.SUNFIRE, 0), new com.hexhaki.piece.ui.AbilitiesPage.Blade(Katana.YORU, 9000),
            new com.hexhaki.piece.ui.AbilitiesPage.Blade(Katana.SILVER_CRANE, 200));
        com.hexhaki.piece.ui.LogbookView.Section s = com.hexhaki.piece.ui.AbilitiesPage.blades(learnt, Katana.SILVER_CRANE);
        Check.that(s.entries().size() == 3, "the unlearnt left out");
        Check.that(s.entries().get(0).name().equals("Silver Crane") && s.entries().get(1).name().equals("Yoru")
            && s.entries().get(2).name().equals("Frostglass"), "the held first, then the most learnt");
        Check.that(s.status().equals("Silver Crane 1/10"), "its status the held blade's: " + s.status());
        com.hexhaki.piece.ui.LogbookView.Entry frost = s.entries().get(2);
        int level = com.hexhaki.piece.sword.BladeMastery.level(Katana.FROSTGLASS, 4000);
        Check.that(frost.key().equals(level + "/10") && frost.info().contains("Frostbite") && frost.open(), "a line: its mastery, its character");
        Check.that(frost.description().contains("% harder") && frost.description().contains("Frostbite"), "picked: the whole of it");
        com.hexhaki.piece.ui.LogbookView.Section held = com.hexhaki.piece.ui.AbilitiesPage.blades(List.of(), Katana.SUNFIRE);
        Check.that(held.entries().size() == 1 && held.entries().get(0).key().equals("0/10")
            && held.entries().get(0).info().contains("wakes at 5"), "the held blade listed though unlearnt");
        com.hexhaki.piece.ui.LogbookView.Section none = com.hexhaki.piece.ui.AbilitiesPage.blades(List.of(), null);
        Check.that(none.entries().size() == 1 && !none.entries().get(0).open() && none.progress() == 0.0F, "none yet: a placeholder");
        com.hexhaki.piece.ui.LogbookView.Section max = com.hexhaki.piece.ui.AbilitiesPage.blades(List.of(
            new com.hexhaki.piece.ui.AbilitiesPage.Blade(Katana.NAPOLEON, Integer.MAX_VALUE)), null);
        Check.that(max.entries().get(0).key().equals("MAX") && max.progress() == 1.0F, "the top: MAX");
        com.hexhaki.piece.ui.AbilitiesPage.Keys keys = new com.hexhaki.piece.ui.AbilitiesPage.Keys("LMB", "RMB", "N", "M", "");
        com.hexhaki.piece.ui.LogbookView.Section low = com.hexhaki.piece.ui.AbilitiesPage.section(keys, true, false, Katana.SUNFIRE, 4);
        com.hexhaki.piece.ui.LogbookView.Section high = com.hexhaki.piece.ui.AbilitiesPage.section(keys, true, false, Katana.SUNFIRE, 8);
        Check.that(!low.entries().get(3).open() && low.entries().get(3).lock().contains("Sunfire at mastery 8") && high.entries().get(3).open(),
            "WiFi Haki shut until the blade's mastery 8");
        Check.that(com.hexhaki.piece.ui.AbilitiesPage.section(keys, true, false).entries().get(3).open(), "no blade held: as before");
        com.hexhaki.piece.ui.LogbookView.Section saber = com.hexhaki.piece.ui.AbilitiesPage.section(keys, true, false, Katana.GRYPHON, 10);
        Check.that(!saber.entries().get(3).open() && saber.entries().get(3).lock().contains("a katana"), "a saber, mastered: WiFi Haki needs a katana");
        java.util.Map<String, String> k = new java.util.HashMap<>();
        k.put("attack", "LMB");
        k.put("use", "RMB");
        k.put("extra_n", "N");
        k.put("extra_m", "M");
        for (int l : new int[] {2, 3, 7, 8}) {
            com.hexhaki.piece.ui.AbilityPanel.Input in = new com.hexhaki.piece.ui.AbilityPanel.Input(k, "", 0xFFFFFFFF, true,
                List.of(), "drawn", null, 0, false, List.of(), true, true, false, false,
                List.of(new com.hexhaki.piece.ui.AbilityPanel.Move("G", "King's Awakening", "", 0, 0)), 50, 100, false, false, false,
                "Sunfire", l);
            com.hexhaki.piece.ui.AbilityPanel.Panel p = com.hexhaki.piece.ui.AbilityPanel.of(in);
            String slash = p.rows().get(1).name();
            Check.that(slash.equals(l >= 3 ? "Haki slash" : "Charged cut"), "the flying slash at mastery 3 (" + l + ": " + slash + ")");
            com.hexhaki.piece.ui.AbilityPanel.Row wifi = p.rows().get(3);
            Check.that(wifi.name().equals("WiFi Haki") && (wifi.colour() == com.hexhaki.piece.ui.AbilityPanel.DIM) == (l < 8), "WiFi Haki lit at 8 (" + l + ")");
            com.hexhaki.piece.ui.AbilityPanel.Panel yoru = com.hexhaki.piece.ui.AbilityPanel.of(new com.hexhaki.piece.ui.AbilityPanel.Input(k, "",
                0xFFFFFFFF, true, List.of(), "drawn", null, 0, false, List.of(), true, true, false, false,
                List.of(new com.hexhaki.piece.ui.AbilityPanel.Move("G", "King's Awakening", "", 0, 0)), 50, 100, false, false, false, "Yoru", 10));
            Check.that(yoru.rows().stream().noneMatch(r -> r.name().equals("WiFi Haki")), "no WiFi Haki on Yoru's board");
            Check.that(p.subtitle().equals("Sunfire  mastery " + l), "the note names the blade: " + p.subtitle());
        }
    }

    /**
     * 6.7.4: the server's wiring (sources read): a cut is shaped by its blade before it lands and followed after; the flying slash and
     * WiFi Haki gated by the blade's mastery; Swift Hand on the cooldowns; the experience kept in the profile; the client told.
     */
    static void bladeWiring() throws Exception {
        String src = "src/main/java/com/hexhaki/piece/";
        String sword = Files.readString(Path.of(src + "server/SwordServer.java"));
        int strike = sword.indexOf("static boolean strike(");
        String body = sword.substring(strike, sword.indexOf("\n    }\n", strike));
        Check.that(body.indexOf("BladeServer.shape(") > 0 && body.indexOf("BladeServer.shape(") < body.indexOf("target.m_6469_(source, damage)")
            && body.indexOf("BladeServer.follow(") > body.indexOf("target.m_6469_(source, damage)"), "shaped before the cut lands, followed after");
        Check.that(body.contains("dir.f_82481_, tint != 0 || !lit ? tint : light("), "the cut's sparks wear the character's colour, else the blade's");
        Check.that(sword.contains("BladeServer.opens(player, state.katana, com.hexhaki.piece.sword.BladeMastery.SLASH)")
            && sword.contains("BladeServer.sharpen(player, state.katana)") && sword.contains("BladeServer.cooldown(player, state.katana)"),
            "the slash gated and sharpened, the cooldowns swift");
        Check.that(Files.readString(Path.of(src + "server/HakiQuick.java")).contains("com.hexhaki.piece.sword.BladeMastery.WIFI"), "WiFi Haki gated");
        String quick = Files.readString(Path.of(src + "server/HakiQuick.java"));
        Check.that(quick.indexOf("BladeMastery.wifi(blade)") > 0 && quick.indexOf("BladeMastery.wifi(blade)") < quick.indexOf("sovereignStrike(player)"),
            "a katana's alone, op mode or not");
        String keys = Files.readString(Path.of(src + "client/StyleInput.java"));
        Check.that(keys.contains("KatanaItem.of(minecraft.f_91074_.m_21205_()) == wifiBlade"), "another blade in the hand lets it go");
        String blade = Files.readString(Path.of(src + "server/BladeServer.java"));
        Check.that(blade.contains("ProfileServer.root(player)") && blade.contains("\"Blades\"") && blade.contains("new S2CBlades("),
            "kept in the persisted profile, the client told");
        Check.that(Files.readString(Path.of(src + "network/PieceNetwork.java")).contains("S2CBlades.class"), "the message registered");
    }

    /**
     * 4.8.9 (the owner: "its kinda hard to aim with swords and maces, can we adapt the camera to the M2 moves?"): every M2 held or
     * under way (the iai's stance and dash, a charge, the release) puts one's camera behind and over the head, the move's line up the
     * middle of the view; the cuts, the guard and the sheathing leave it over the shoulder.
     */
    static void aim() throws Exception {
        for (int anim : new int[] {SwordAnims.IAI, SwordAnims.IAI_DRAWN, SwordAnims.CHARGE, SwordAnims.CHARGE_DRAW, SwordAnims.RELEASE,
            SwordAnims.QUICK_DRAW, SwordAnims.QUICK_CUT}) {
            Check.that(SwordAnims.aims(anim), SwordAnims.name(anim) + ": aimed from behind and over the head");
        }
        for (int anim : new int[] {SwordAnims.NONE, SwordAnims.GUARD, SwordAnims.SHEATHE, SwordAnims.DRAW, SwordAnims.CLASH,
            SwordAnims.of(SwordMove.KESA)}) {
            Check.that(!SwordAnims.aims(anim), anim + ": the camera stays over the shoulder");
        }
        String camera = Files.readString(Path.of("src/main/java/com/hexhaki/piece/client/sword/SwordCamera.java"));
        Check.that(camera.contains("double side = SHOULDER * e * (1.0 - f);") && camera.contains("AIM_UP = 1.4") && camera.contains("AIM_BACK = 3.8"),
            "aimed, the camera is in the middle (no shoulder), over the head and behind");
        Check.that(camera.contains("drawn = drawn(player) || aiming;"), "aimed with the blade still in its saya (the iai's stance) it is third person too");
    }

    /**
     * The iai, the right click of every katana: its stance is held until let go (from the saya the blade stays home, with it out it stays
     * out); the dash only marks and the cut lands at the sheathing's click; the swordsman is held still with their keys, never a slowness.
     * A saber has its flurry, Yoru its slash and the heavy weapons their own; an NPC captain flings the Haki slash only off Yoru.
     */
    static void iai() throws Exception {
        Check.that(SwordAnims.loops(SwordAnims.IAI) && SwordAnims.loops(SwordAnims.IAI_DRAWN), "the iai's stance is held until let go");
        Katana katana = null;
        for (Katana k : Katana.values()) {
            if (k.category() == Katana.Category.KATANA && !k.legend()) {
                katana = k;
                break;
            }
        }
        Check.that(katana != null, "a katana to hold it with");
        for (float t = 0.0F; t < 90.0F; t += 0.5F) {
            Check.that(!SwordAnims.drawn(SwordAnims.IAI, SwordAnims.frame(SwordAnims.IAI, t), katana),
                "from the saya the blade stays home while the stance is held (" + t + ")");
            Check.that(SwordAnims.drawn(SwordAnims.IAI_DRAWN, SwordAnims.frame(SwordAnims.IAI_DRAWN, t), katana),
                "with the blade out it stays out (" + t + ")");
        }
        Check.that("sword_iai".equals(SwordAnims.name(SwordAnims.IAI, katana)) && BladePaths.notoOut("sword_iai") != null,
            "a katana's stance from the saya, the guard pushed out along its line");
        for (String name : new String[] {"sword_iai", "sword_iai_drawn"}) {
            String clip = Files.readString(ANIMATIONS.resolve(name + ".json"));
            Check.that(!clip.contains("\"head\""), name + ": the head is free (it looks where the player looks)");
        }
        String server = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/SwordServer.java"));
        String which = server.substring(server.indexOf("static boolean iai(State state)"), server.indexOf("static double iaiDistance("));
        Check.that(which.contains("Katana.Category.KATANA") && !which.contains("Katana.Category.SABER") && !which.contains("YORU")
            && !which.contains("MACE"), "every katana does the iai; a saber has its flurry, Yoru keeps its slash, the mace its slam");
        String charge = server.substring(server.indexOf("static void charge(ServerPlayer"), server.indexOf("static void release(ServerPlayer"));
        Check.that(charge.indexOf("iaiHold(") >= 0 && charge.indexOf("iaiHold(") < charge.indexOf("drawFirst("),
            "the right click of a katana is the iai, never drawn into the charged cut first");
        String dash = server.substring(server.indexOf("static void tickIai("), server.indexOf("/** The guard's click"));
        Check.that(!dash.contains("strike(") && !dash.contains("along(") && dash.contains("iaiMarked.add("),
            "the dash only marks: nobody is cut until the sheathing's click");
        int pending = server.indexOf("if (state.iaiPending) {");
        Check.that(pending > 0 && server.substring(pending, pending + 400).contains("sheathed(state, now)")
            && server.substring(pending, pending + 400).contains("iaiCut("), "the cut lands as the blade goes home in its saya");
        String root = server.substring(server.indexOf("static void root(ServerPlayer"), server.indexOf("/** Every sword action dropped at once"));
        Check.that(root.contains("S2CHold") && !root.contains("f_19597_"), "held still with the movement keys taken, never a slowness (it narrows the view)");
        Check.that(server.contains("IAI_FAR = 15.0") && server.contains("IAI_NEAR = 5.0"),
            "a tap runs as far as the quick draw (5 blocks), held full three times as far");
        String npc = Files.readString(Path.of("src/main/java/com/hexhaki/piece/npc/SeaFighter.java"));
        Check.that(npc.contains("return this.rank() >= 2 && katana == Katana.YORU;") && !npc.contains("this.rank() >= 2 && tick == 2"),
            "an NPC captain's Haki slash flies only off Yoru");
    }

    /**
     * 4.8.6 (the owner, of Thunder Bagua's charge: "both hands should be gripping the base of the handle"; "why are the player's legs
     * being locked while charging ... it's just the top half of the body"; "the sound should be using lightning sounds from Conquer"):
     * the held clip keys no leg, no head and never lowers the body (with the legs free it would sink); the release and the blast play
     * only the Conqueror's sounds; a tap throws far less than the longest hold.
     */
    static void bagua() throws Exception {
        String clip = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/sword_charge_mace_haki.json"));
        Check.that(!clip.contains("\"rightLeg\"") && !clip.contains("\"leftLeg\"") && !clip.contains("\"head\""),
            "Thunder Bagua's charge keys neither leg nor the head");
        java.util.regex.Matcher lowered = java.util.regex.Pattern.compile("\"body\": \\{\\s*\"y\": (-?[0-9.]+)").matcher(clip);
        int ys = 0;
        while (lowered.find()) {
            ys++;
            Check.that(Math.abs(Double.parseDouble(lowered.group(1))) < 1.0E-6, "Thunder Bagua's charge never lowers the body (" + lowered.group(1) + ")");
        }
        Check.that(ys > 0, "Thunder Bagua's charge holds the body at its height");
        String server = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/SwordServer.java"));
        int from = server.indexOf("static void thunderBagua(");
        int to = server.indexOf("/** Thunder Bagua's length");
        String bagua = server.substring(from, to);
        // 5.0.3 (the owner: one sound a moment, the old ones gone): its blow is the owner's own Thunder Bagua alone, its crash the owner's
        // Conqueror's (piece.conqueror.explosion), nothing borrowed and no old strike, rumble or crackle under them
        Check.that(!bagua.contains("IronSounds") && !bagua.contains("clash_wind") && !bagua.contains("clash_impact")
            && bagua.contains("OwnerSounds.THUNDER_BAGUA") && !bagua.contains("CONQUEROR_RELEASE") && !bagua.contains("CONQUEROR_SUPREME"),
            "Thunder Bagua plays the owner's own sounds, nothing borrowed, nothing old");
        Check.that(bagua.contains("S2CSwordFx.DUST") && bagua.contains("ConquerorAura.sky("), "Thunder Bagua's crash: the dust and the bolts into the sky");
    }

    /**
     * 3.5.9 (the owner: "The user (while holding the key) slowly unsheaths the sword JUST A LITTLE BIT, the lightning emergers from the
     * opening in the sheath"): the blade eases out a little and slowly, never further than a few pixels, held while the key is, home
     * after; the clip's hands are the draw's at the tick its blade is as far out; it keys neither the head nor the legs.
     */
    static void wifi() throws Exception {
        Check.that(com.hexhaki.piece.sword.WifiDraw.push(0) == 0.0F && com.hexhaki.piece.sword.WifiDraw.push(com.hexhaki.piece.sword.WifiDraw.GRIP) == 0.0F,
            "WiFi Haki: the hand on the hilt before anything moves");
        float last = 0.0F;
        for (double t = 0; t <= com.hexhaki.piece.sword.WifiDraw.OUT; t += 0.5) {
            float out = com.hexhaki.piece.sword.WifiDraw.push(t);
            Check.that(out >= last - 1.0E-5F && out - last < 0.25F, "WiFi Haki: the blade eases out slowly at " + t);
            double d = com.hexhaki.piece.sword.WifiDraw.drawTick(t);
            if (t >= com.hexhaki.piece.sword.WifiDraw.GRIP) {
                Check.that(Math.abs(com.hexhaki.piece.sword.WifiDraw.drawOut(d) - out) < 0.02,
                    "WiFi Haki's hands are the draw's where its blade is as far out, at " + t);
            }
            last = out;
        }
        Check.that(Math.abs(com.hexhaki.piece.sword.WifiDraw.push(com.hexhaki.piece.sword.WifiDraw.OUT) - com.hexhaki.piece.sword.WifiDraw.MOST) < 1.0E-4
            && com.hexhaki.piece.sword.WifiDraw.MOST < 4.0F && com.hexhaki.piece.sword.WifiDraw.MOST > com.hexhaki.piece.sword.Koiguchi.OUT,
            "WiFi Haki: just a little bit out (more than the thumb's push, under a quarter block)");
        for (double t = com.hexhaki.piece.sword.WifiDraw.OUT; t < com.hexhaki.piece.sword.WifiDraw.OUT + 40; t += 0.5) {
            float out = com.hexhaki.piece.sword.WifiDraw.push(t);
            Check.that(out <= com.hexhaki.piece.sword.WifiDraw.MOST + 1.0E-4 && out >= com.hexhaki.piece.sword.WifiDraw.MOST - 0.1F,
                "WiFi Haki held: the blade stays there, trembling, at " + t);
        }
        Check.that(com.hexhaki.piece.sword.WifiDraw.home(2.9F, 0) == 2.9F && com.hexhaki.piece.sword.WifiDraw.home(2.9F,
            com.hexhaki.piece.sword.WifiDraw.HOME) == 0.0F, "let go: home again");
        String json = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/player_animation/wifi_haki.json"));
        Check.that(json.contains("\"isLoop\": true") && json.contains("\"returnTick\": " + com.hexhaki.piece.sword.WifiDraw.OUT)
            && json.contains("\"endTick\": " + (com.hexhaki.piece.sword.WifiDraw.OUT + com.hexhaki.piece.sword.WifiDraw.LOOP)),
            "WiFi Haki's clip holds while the key is (tools/wifi_anims.py)");
        Check.that(!json.contains("\"head\"") && !json.contains("\"rightLeg\"") && !json.contains("\"leftLeg\""),
            "WiFi Haki's clip keys neither the head nor the legs");
    }

    /** Every blade, gun, armour piece and creature registered has a name of its own in the language file, its blade's the one it is known by. */
    static void names() throws Exception {
        String lang = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        for (Katana katana : Katana.values()) {
            String key = katana == Katana.NAPOLEON ? "napoleon" : "katana_" + katana.key();
            Check.that(lang.contains("\"item.hexhaki." + key + "\": \"" + katana.display()), katana + " is named " + katana.display());
        }
        for (com.hexhaki.piece.gun.Gun gun : com.hexhaki.piece.gun.Gun.values()) {
            Check.that(lang.contains("\"item.hexhaki.gun_" + gun.key() + "\": \""), gun + " has a name");
        }
        for (com.hexhaki.piece.armor.GrandFleet.Piece piece : com.hexhaki.piece.armor.GrandFleet.pieces()) {
            Check.that(lang.contains("\"item.hexhaki." + piece.itemId() + "\": \""), piece.itemId() + " has a name");
        }
        java.util.regex.Matcher made = java.util.regex.Pattern.compile("ENTITIES\\.register\\(\\s*\"([a-z0-9_]+)\"").matcher(
            Files.readString(Path.of("src/main/java/com/hexhaki/piece/PieceEntities.java")));
        int creatures = 0;
        while (made.find()) {
            creatures++;
            Check.that(lang.contains("\"entity.hexhaki." + made.group(1) + "\": \""), made.group(1) + " has a name");
        }
        Check.that(creatures > 15, "the registered creatures are read (" + creatures + ")");
    }

    /**
     * Murakumogiri's cuts: heavy and slow, and hard for it: each clip twice its move's length, no clip keying a leg or the head (no head
     * spun with a swing), no swing turning the body more than a heavy blow does but the full turn of the pivot cut, one always in the
     * shoulder's rest at its start and its end, the blade far ahead inside its window, and a cut worth more than two of a katana's.
     */
    static void naginataSwings() throws Exception {
        Katana pole = Katana.MURAKUMOGIRI;
        Check.that(com.hexhaki.piece.sword.SwordRules.NAGINATA_SLOW == 2 && com.hexhaki.piece.sword.SwordRules.NAGINATA_HEFT >= 2.0F
            && com.hexhaki.piece.sword.SwordRules.NAGINATA_BLEED_DEEP > com.hexhaki.piece.sword.SwordRules.NAGINATA_BLEED
            && com.hexhaki.piece.sword.SwordRules.NAGINATA_BLEED > com.hexhaki.piece.sword.BladeTrait.BLEED_AMOUNT, "slow, heavy, its cuts bleed");
        for (String rest : new String[] {"sword_guard_naginata", "sword_idle_naginata", "sword_charge_naginata", "sword_release_naginata",
            "sword_draw_naginata", "sword_sheathe_naginata", "sword_charge_draw_naginata", "sword_kesa", null}) {
            Check.that(!com.hexhaki.piece.sword.SwordAnims.heavy(rest), rest + ": on its own clock");
        }
        for (com.hexhaki.piece.sword.SwordMove move : com.hexhaki.piece.sword.SwordMove.values()) {
            if (move.draw()) {
                continue;
            }
            String name = com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.of(move), pole);
            String clip = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/" + name + ".json"));
            Check.that(clip.contains("\"endTick\": " + move.duration() * com.hexhaki.piece.sword.SwordRules.NAGINATA_SLOW + ","), name + ": written twice as long");
            Check.that(!clip.contains("\"rightLeg\"") && !clip.contains("\"leftLeg\"") && !clip.contains("\"head\"") && !clip.contains("\"torso\""),
                name + ": the walk and the look stay the player's");
            float[] path = BladePaths.of(name);
            double far = 0.0;
            for (com.hexhaki.piece.sword.SwordMove.Cut cut : move.cuts()) {
                for (int k = (cut.from() - 1) * 2; k <= cut.to() * 2; k++) {
                    far = Math.max(far, path[k * 6 + 5]);
                }
            }
            Check.that(far > 1.6 || move == com.hexhaki.piece.sword.SwordMove.PLUNGE, name + ": its blade goes far out ahead as it lands (" + far + ")");
            for (int k = 0; k < 6; k++) {
                // (a cut fades in over two ticks from wherever the arms are, so its first tick may already be on its way back)
                float rest = BladePaths.of("sword_guard_naginata")[k];
                Check.near(path[k], rest, 0.45, name + ": from the shoulder's rest");
                Check.near(path[path.length - 6 + k], rest, 0.03, name + ": and back onto it");
            }
        }
    }

    /**
     * 6.8.5: the Supreme Blades (input/supreme_blades): as rare as Yoru (never a patrol's, the legendary gold line, the top grade), after
     * every older blade; Murakumogiri a naginata worn on the back with no rope, its own clips, the Kanabo's slam as its right click and
     * a short, wide Haki slash that never cuts anyone in half; Yakuza Kasen a katana in everything, its cane its saya at the hip. Yoru
     * stays uncontested.
     */
    static void supreme() throws Exception {
        Katana pole = Katana.MURAKUMOGIRI;
        Katana cane = Katana.YAKUZA_KASEN;
        Check.that(pole.ordinal() == 29 && cane.ordinal() == 30, "the Supreme Blades after every older blade (sent by ordinal)");
        Check.that(pole.supreme() && cane.supreme() && pole.rare() && cane.rare() && !Katana.SUNFIRE.rare() && Katana.YORU.rare(),
            "both as rare as Yoru");
        Check.that(pole.grade() == com.hexhaki.piece.sword.Grade.SAIJO_O_WAZAMONO && cane.grade() == com.hexhaki.piece.sword.Grade.SAIJO_O_WAZAMONO,
            "both of the top grade");
        Check.that(pole.category() == Katana.Category.NAGINATA && pole.carry() == Katana.Carry.BACK && pole.legend() && pole.blackens()
            && pole.size() == 1.0F && pole.tip() == 40.0F && pole.heel() > 20.0F, "Murakumogiri: a naginata on the back, its head coated");
        Check.that(cane.category() == Katana.Category.KATANA && cane.carry() == Katana.Carry.HIP && !cane.legend() && cane.blackens()
            && cane.size() == Katana.SIZE && cane.tip() == 23.6F && cane.heel() == 0.0F, "Yakuza Kasen: a katana, its cane at the hip");
        Check.that(pole.edge() < Katana.YORU.edge() && pole.reach() < Katana.YORU.reach() && cane.edge() < Katana.YORU.edge()
            && cane.reach() < Katana.YORU.reach(), "Yoru stays uncontested (" + pole.reach() + ", " + Katana.YORU.reach() + ")");
        int naginata = com.hexhaki.piece.sword.SwordAnims.of(com.hexhaki.piece.sword.SwordMove.KESA);
        Check.that("sword_kesa_naginata".equals(com.hexhaki.piece.sword.SwordAnims.name(naginata, pole))
            && "sword_guard_naginata".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.GUARD, pole))
            && "sword_charge_naginata".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.CHARGE, pole))
            && "sword_release_naginata".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.RELEASE, pole))
            && "sword_idle_naginata".equals(com.hexhaki.piece.sword.SwordAnims.idle(pole))
            && "sword_draw_yoru".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.DRAW, pole)),
            "the naginata plays its own clips, and comes off the back on Yoru's timings");
        Check.that("sword_kesa".equals(com.hexhaki.piece.sword.SwordAnims.name(naginata, cane))
            && "sword_draw".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.DRAW, cane)),
            "Yakuza Kasen swings and draws as every katana");
        for (com.hexhaki.piece.sword.SwordMove move : com.hexhaki.piece.sword.SwordMove.values()) {
            String name = com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.of(move), pole);
            float[] path = BladePaths.of(name);
            float[] katanas = name.endsWith("_naginata")
                ? BladePaths.of(name.substring(0, name.length() - "_naginata".length())) : null;
            Check.that(path != null && katanas != null && path.length == katanas.length,
                name + ": the naginata's cut has its own path, every half tick of the move");
            Check.that(com.hexhaki.piece.sword.SwordAnims.heavy(name) && com.hexhaki.piece.sword.SwordAnims.slowed(name),
                name + ": swung on the slow clock");
        }
        naginataSwings();
        Check.that(com.hexhaki.piece.sword.SupremePaths.backGlide("sword_draw_yoru") != null
            && com.hexhaki.piece.sword.SupremePaths.backGlide("sword_sheathe_yoru") != null
            && com.hexhaki.piece.sword.SupremePaths.SLAM_AHEAD > 2.3 && com.hexhaki.piece.sword.SupremePaths.SLAM_AHEAD < 5.0,
            "the naginata's glide off the back, and its slam further out than a club's (" + com.hexhaki.piece.sword.SupremePaths.SLAM_AHEAD + ")");
        Check.that(com.hexhaki.piece.sword.SwordRules.NAGINATA_SLASH_RANGE_MAX < com.hexhaki.piece.sword.SwordRules.SLASH_RANGE_MAX / 4.0
            && com.hexhaki.piece.sword.SwordRules.NAGINATA_SLASH_HEIGHT_MAX < com.hexhaki.piece.sword.SwordRules.SLASH_HEIGHT_MAX
            && com.hexhaki.piece.sword.SwordRules.NAGINATA_SLASH_WIDE > 1.0, "its slash: much shorter, wider");
        com.hexhaki.piece.sword.SlashMesh.Frame wide = com.hexhaki.piece.sword.SlashMesh.Frame.of(new double[3], 1, 0, 8.0, 1.0, 3.0);
        com.hexhaki.piece.sword.SlashMesh.Frame plain = com.hexhaki.piece.sword.SlashMesh.Frame.of(new double[3], 1, 0, 8.0, 1.0);
        Check.that(Math.abs(wide.across(0.2) - 3.0 * plain.across(0.2)) < 1.0E-9 && plain.wide() == 1.0, "a wide slash is drawn that much wider");
        for (int rank = 0; rank < 3; rank++) {
            for (int pick = 0; pick < 60; pick++) {
                Check.that(!SeaRules.katana(rank, pick).rare(), "no patrol carries a Supreme Blade");
            }
        }
    }

    /**
     * The crews' fifteen: the only common and uncommon blades there are, five of each kind, the clips and the timing of their kind and
     * nothing of their own; every pirate carries one of them and nothing else.
     */
    static void crews() throws Exception {
        Check.that(Katana.values().length == 54, "39 blades and the crews' fifteen");
        java.util.Map<Katana.Category, Integer> kinds = new java.util.EnumMap<>(Katana.Category.class);
        int[] ranks = new int[5];
        for (Katana k : Katana.values()) {
            Check.that(k.patrol() == (k.rank() < 2), k + ": a common or an uncommon blade is a crew's, every other one rare at the least");
            Check.that(k.learnt().ordinal() <= k.grade().ordinal(), k + ": no harder to learn for being rarer");
            if (!k.patrol()) {
                continue;
            }
            kinds.merge(k.category(), 1, Integer::sum);
            ranks[k.rank()]++;
            boolean mace = k.category() == Katana.Category.MACE;
            Check.that(!k.rare() && !k.jeweled() && !k.supreme() && NamedEdge.of(k) == null && !com.hexhaki.piece.sword.BladeGlint.of(k)
                && com.hexhaki.piece.sword.BladeTrait.of(k) == com.hexhaki.piece.sword.BladeTrait.PLAIN, k + ": no glint, no character, no named edge");
            Check.that(com.hexhaki.piece.sword.BladeSparks.look(k, 0).equals(com.hexhaki.piece.sword.BladeSparks.look(null, 0)), k + ": bare steel's sparks");
            Check.that(com.hexhaki.piece.sword.BladeMastery.opens(k, com.hexhaki.piece.sword.BladeMastery.TRAIT).isEmpty()
                && com.hexhaki.piece.sword.BladeMastery.opens(k, com.hexhaki.piece.sword.BladeMastery.MAX).isEmpty(), k + ": its mastery promises no character");
            Check.that(k.patrolMace() == mace && k.stays() == mace && (k.carry() == Katana.Carry.BACK) == mace && (k.curveRadius() > 0.0) == !mace,
                k + ": a mace on the back, a blade in its saya at the hip");
            Check.that(k.edge() <= com.hexhaki.piece.sword.Grade.O_WAZAMONO.edge() && k.edge() >= k.grade().edge(), k + ": never harder than a rare blade");
            Check.that(k.kindLine().startsWith(mace ? "Mace" : k.category().label) && Katana.byKey(k.key()) == k, k + ": its kind on its tooltip");
            // a crewman moves as a player does with the same blade, and every clip of theirs is one an NPC can play
            Katana twin = mace ? Katana.IRON_MACE : k.category() == Katana.Category.SABER ? Katana.GRYPHON : Katana.SUNFIRE;
            for (int anim = 1; anim < 1000; anim++) {
                String clip = com.hexhaki.piece.sword.SwordAnims.name(anim, k);
                Check.that(java.util.Objects.equals(clip, com.hexhaki.piece.sword.SwordAnims.name(anim, twin)), k + ": " + clip + " is its kind's own");
            }
        }
        Check.that(kinds.equals(java.util.Map.of(Katana.Category.KATANA, 5, Katana.Category.SABER, 5, Katana.Category.MACE, 5)) && ranks[0] == 9 && ranks[1] == 6,
            "five of each kind, nine common and six uncommon: " + kinds);
        for (int rank = 0; rank < 3; rank++) {
            java.util.Set<Katana> carried = new java.util.HashSet<>();
            for (int pick = 0; pick < 64; pick++) {
                Katana k = SeaRules.katana(rank, pick);
                carried.add(k);
                Check.that(k.patrol() && (rank == 1 || k.rank() == (rank == 0 ? 0 : 1)), "a pirate of rank " + rank + " carries " + k);
            }
            Check.that(carried.size() == new int[] {9, 15, 6}[rank], "a crew's blades are mixed: " + carried);
        }
        String fighter = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/npc/SeaFighter.java"));
        Check.that(fighter.contains("!katana.patrol() && this.leader.isEmpty()") && fighter.contains("FamilyServer.spouse(this).isEmpty()"),
            "a pirate of an older world takes a crew's blade, a spouse or a companion keeps their own");
    }

    static void katanas() throws Exception {
        crews();
        Check.that(Katana.GRYPHON.ordinal() == 25 && Katana.YAKUZA_KASEN.ordinal() == 30, "original blade IDs");
        int jewels = 0;
        for (Katana k : Katana.values()) {
            if (k.jeweled()) {
                jewels++;
                Check.that(k.rare() && k.edge() < Katana.GRYPHON.edge() && k.reach() < Katana.GRYPHON.reach(),
                    k + " belongs below Gryphon");
            }
        }
        Check.that(jewels == 8, "eight jeweled weapons");
        supreme();
        // 5.3.2: Napoleon's blade (the owner's spec: "the same heavy weapon category as Kaido's Kanabo ... Higher damage than Kaido's
        // Kanabo"), never above Yoru, coated with Haki (the owner: "blade gets also coated with haki, remember that")
        Check.that(Katana.NAPOLEON.category() == Katana.Category.MACE && Katana.NAPOLEON.edge() > Katana.IRON_MACE.edge()
            && Katana.NAPOLEON.edge() < Katana.YORU.edge(), "Napoleon: a Kanabo, harder than Kaido's club, never Yoru's equal");
        // 5.3.3 (the owner: "It is a very, very big blade"): the longest blade there is, reaching as far as his steel does (no reach of
        // his own past it); Yoru still hits hardest and swings at a blade's pace
        Check.that(Katana.NAPOLEON.tip() > Katana.YORU.tip() && Katana.NAPOLEON.tip() > 45.0F, "Napoleon: the longest blade");
        Check.that(Katana.NAPOLEON.reach() > Katana.YORU.reach() && Katana.NAPOLEON.reach() < 2.2,
            "Napoleon: he reaches as far as his blade, no further (" + Katana.NAPOLEON.reach() + ")");
        Check.that(!com.hexhaki.piece.sword.SwordAnims.paced(Katana.NAPOLEON) && com.hexhaki.piece.sword.SwordAnims.paced(Katana.IRON_MACE),
            "Napoleon swings slow even with Haki (the owner: \"it's a big sword\"); Kaido's club at a blade's pace with Haki");
        Check.that(Katana.NAPOLEON.blackens() && Katana.NAPOLEON.legend() && Katana.NAPOLEON.carry() == Katana.Carry.BACK,
            "Napoleon: his steel takes the Armament coat; a legend (no patrol carries him, always out while he is a blade)");
        Check.that("sword_idle_mace".equals(com.hexhaki.piece.sword.SwordAnims.idle(Katana.NAPOLEON)),
            "Napoleon stands in the Kanabo's stance");
        // 3.8.7: the Iron Mace (category Mace): on the back like Yoru, off it with Yoru's slow draw, idle on the right shoulder; never
        // above Yoru (the owner: "Yoru ... is uncontested the strongest blade that will ever be added")
        Check.that(Katana.IRON_MACE.edge() < Katana.YORU.edge() && Katana.IRON_MACE.reach() < Katana.YORU.reach(), "Yoru stays uncontested");
        Check.that(Katana.IRON_MACE.carry() == Katana.Carry.BACK && !Katana.IRON_MACE.blackens() && Katana.IRON_MACE.legend(),
            "the mace on the back, black iron already, drawn whenever one fights");
        Check.that("sword_draw_yoru".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.DRAW, Katana.IRON_MACE))
            && "sword_sheathe_yoru".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.SHEATHE,
                Katana.IRON_MACE)), "the mace comes off the back and goes back on as Yoru does (slowly)");
        Check.that("sword_idle_mace".equals(com.hexhaki.piece.sword.SwordAnims.idle(Katana.IRON_MACE))
            && "sword_guard_mace".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.GUARD, Katana.IRON_MACE)),
            "the mace rests on the right shoulder, standing and walking");
        Check.that(com.hexhaki.piece.sword.SwordRules.drawTicks(Katana.IRON_MACE) == com.hexhaki.piece.sword.SwordRules.drawTicks(Katana.YORU),
            "its pull out as slow as Yoru's");
        // 2.2.7: Gryphon and Yoru, the two strongest blades, Yoru the strongest; Yoru on the back, never black, the longest reach
        float best = 0.0F;
        for (Katana katana : Katana.values()) {
            if (!katana.legend()) {
                best = Math.max(best, katana.edge());
                Check.that(katana.edge() == katana.grade().edge() && katana.carry() == Katana.Carry.HIP && katana.blackens(),
                    katana + ": a katana keeps its grade's edge, its saya at the hip, and Armament blackens it");
            }
        }
        Check.that(Katana.GRYPHON.edge() > best && Katana.YORU.edge() > Katana.GRYPHON.edge(), "the two strongest, Yoru the strongest");
        Check.that(Katana.YORU.carry() == Katana.Carry.BACK && Katana.GRYPHON.carry() == Katana.Carry.HIP, "Yoru on the back, Gryphon at the hip");
        Check.that(!Katana.YORU.blackens() && Katana.GRYPHON.blackens(), "Yoru never turns black");
        Check.that(Katana.YORU.reach() > Katana.GRYPHON.reach() && Katana.GRYPHON.reach() >= 0.0, "Yoru reaches furthest");
        reach();
        Check.that(Katana.YORU.ordinal() == 26 && Katana.GRYPHON.ordinal() == 25 && Katana.IRON_MACE.ordinal() == 27,
            "new blades at the end (saved by key, sent by ordinal)");
        for (int rank = 0; rank < 3; rank++) {
            for (int pick = 0; pick < 60; pick++) {
                Check.that(!SeaRules.katana(rank, pick).rare() && SeaRules.katana(rank, pick).rank() < 3, "no patrol carries a legendary blade");
            }
        }
        // 2.3.2: the animation names (the owner: "Just copy. They're all the same."): every blade plays the katanas' one set; Yoru
        // alone has its own draw, sheathing and draw into the charge, off its back and onto it
        Check.that("sword_draw_yoru".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.DRAW, Katana.YORU))
            && "sword_sheathe_yoru".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.SHEATHE, Katana.YORU))
            && "sword_charge_draw_yoru".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.CHARGE_DRAW,
                Katana.YORU))
            && "sword_draw".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.DRAW, Katana.GRYPHON))
            && "sword_guard".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.GUARD, Katana.YORU))
            && "sword_draw".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.DRAW, Katana.values()[0]))
            // 3.9.0: the Saber's own kesa (its own coil: the katanas' put Gryphon's handle through the body)
            && "sword_kesa_saber".equals(com.hexhaki.piece.sword.SwordAnims.name(
                com.hexhaki.piece.sword.SwordAnims.of(com.hexhaki.piece.sword.SwordMove.KESA), Katana.GRYPHON))
            && "sword_kesa".equals(com.hexhaki.piece.sword.SwordAnims.name(
                com.hexhaki.piece.sword.SwordAnims.of(com.hexhaki.piece.sword.SwordMove.KESA), Katana.YORU)),
            "one set for every blade, Yoru's own off its back");
        for (String name : new String[] {"sword_draw_yoru", "sword_sheathe_yoru", "sword_charge_draw_yoru"}) {
            Check.that(BladePaths.of(name) != null, name + ": its blade path is written");
        }
        Check.that(BladePaths.drawTick("sword_draw_yoru") > 0
            && BladePaths.sheathTick("sword_sheathe_yoru") > 0, "Yoru's draw and sheathe hand it over mid-way");
        Check.that(com.hexhaki.piece.sword.SwordRules.drawTicks(Katana.GRYPHON) == com.hexhaki.piece.sword.SwordRules.DRAW_TICKS
            && com.hexhaki.piece.sword.SwordRules.sheatheTicks(Katana.GRYPHON) == com.hexhaki.piece.sword.SwordRules.SHEATHE_TICKS,
            "Gryphon's saber is drawn and sheathed as a katana is");
        // 2.3.2: each blade slides out of its own saya along its own curve (sword/SayaSlide, fitted from its mesh)
        for (Katana katana : Katana.values()) {
            float[] home = com.hexhaki.piece.sword.SayaSlide.at(katana, 0.0F);
            Check.that(Math.abs(home[0]) < 0.05F && Math.abs(home[1]) < 0.05F && Math.abs(home[2]) < 0.05F, katana + ": home in its saya");
            if (katana.carry() == Katana.Carry.HIP) {
                float[] out = com.hexhaki.piece.sword.SayaSlide.at(katana, 10.0F);
                // the shikomizue's blade is straight: it leaves its cane along a straight line
                boolean straight = katana == Katana.YAKUZA_KASEN;
                Check.that(out[2] < -9.0F && out[2] > -10.5F && (straight ? Math.abs(out[0]) < 0.05F : out[0] > 0.0F),
                    katana + ": drawn out of the mouth, turning with its curve");
            }
        }
        Check.that(com.hexhaki.piece.sword.SayaSlide.at(Katana.GRYPHON, 10.0F)[0] > 2.0F * com.hexhaki.piece.sword.SayaSlide.at(Katana.values()[0], 10.0F)[0],
            "Gryphon's saber curves far harder than a katana (the owner: its pull-out was broken)");
        // the game's back frame and the animations' (tools/sword_rig.py) are the same, or a draw would not close on the handle
        try {
            String rig = Files.readString(Path.of("tools/sword_rig.py"));
            Matcher guard = Pattern.compile("BACK_GUARD = \\(([-0-9.]+), ([-0-9.]+), ([-0-9.]+)\\)").matcher(rig);
            Matcher tilt = Pattern.compile("BACK_TILT = ([-0-9.]+)").matcher(rig);
            Matcher lean = Pattern.compile("BACK_LEAN = ([-0-9.]+)").matcher(rig);
            Check.that(guard.find() && tilt.find() && lean.find(), "the rig's back frame is found");
            Check.near(Double.parseDouble(lean.group(1)), com.hexhaki.piece.sword.BackCarry.LEAN, 1e-9, "the back lean agrees with the rig");
            for (int i = 0; i < 3; i++) {
                Check.near(Double.parseDouble(guard.group(i + 1)), com.hexhaki.piece.sword.BackCarry.GUARD[i], 1e-9, "the back frame agrees with the rig");
            }
            Check.near(Double.parseDouble(tilt.group(1)), com.hexhaki.piece.sword.BackCarry.TILT, 1e-9, "the back tilt agrees with the rig");
        } catch (java.io.IOException failure) {
            throw new AssertionError("tools/sword_rig.py unreadable", failure);
        }
        // the ropes: closed tubes round the torso, over the blade where they cross it, never inside the body
        java.util.List<com.hexhaki.piece.sword.BackCarry.Quad> ropes = com.hexhaki.piece.sword.BackCarry.ropes();
        Check.that(ropes.size() > 200, "two ropes (" + ropes.size() + " quads)");
        for (com.hexhaki.piece.sword.BackCarry.Quad quad : ropes) {
            for (int k = 0; k < 4; k++) {
                float x = quad.xyz()[k * 3];
                float y = quad.xyz()[k * 3 + 1];
                float z = quad.xyz()[k * 3 + 2];
                Check.that(Math.abs(x) > 4.2F || Math.abs(z) > 2.2F || y < -0.1F, "a rope never goes through the body (" + x + ", " + y + ", " + z + ")");
            }
        }
        for (java.util.List<double[]> rope : java.util.List.of(com.hexhaki.piece.sword.BackCarry.baldric(), com.hexhaki.piece.sword.BackCarry.waist())) {
            boolean crosses = false;
            for (double[] p : rope) {
                double[] blade = com.hexhaki.piece.sword.BackCarry.fromBlade(p[0], p[1]);
                if (p[2] > 0 && blade[0] < 0.9) {
                    crosses = true;
                    Check.that(p[2] - com.hexhaki.piece.sword.BackCarry.ROPE > blade[1] + 0.3,
                        "a rope lies over the blade where it crosses it, not through it (" + p[2] + " over " + blade[1] + ")");
                }
            }
            Check.that(crosses, "each rope crosses the blade on the back (it holds it)");
        }
        Set<String> keys = new HashSet<>();
        EnumSet<Grade> grades = EnumSet.noneOf(Grade.class);
        for (Katana katana : Katana.values()) {
            Check.that(keys.add(katana.key()), katana + ": its own model key");
            Check.that(!katana.kindLine().isBlank(), katana + ": its tooltip's second line");
            Check.that(Katana.byKey(katana.key()) == katana, katana + ": found by its key");
            Check.that(!katana.hamon().isBlank() && katana.description().length() > 40, katana + ": a hamon and a description");
            grades.add(katana.grade());
            Check.that(KatanaItem.wrap(katana.description(), 38).stream().allMatch(line -> line.length() <= 38 || !line.contains(" ")),
                katana + ": its description wraps");
        }
        Check.that(grades.size() == 4, "every grade is given");
        for (Grade grade : Grade.values()) {
            Check.that(grade.edge() >= 1.0F && grade.rarity() == grade.ordinal(), grade + ": rarity and edge in order");
        }
    }

    /**
     * 2.4.5 (the owner: "Different swords should have different range (Yoru is the biggest)"): every blade its own reach, by its
     * length and its grade, without an animation of its own: Yoru furthest, Gryphon next, past every graded blade; each grade's blades
     * further on average than the grade below; none so short that a cut ends before the path's own blade (the sweep still reaches past
     * the tip); the numbers the release notes give.
     */
    static void reach() {
        double graded = 0.0;
        for (Katana katana : Katana.values()) {
            if (!katana.legend()) {
                graded = Math.max(graded, katana.reach());
                Check.that(SwordRules.extend(katana) + katana.reach() > 0.5, katana + ": its cut still reaches past its point");
                Check.that(katana.tip() > 15.0F && katana.tip() < 30.0F, katana + ": a katana's length");
            }
        }
        Check.that(Katana.GRYPHON.reach() > graded && Katana.YORU.reach() > Katana.GRYPHON.reach() + 0.5,
            "Gryphon past every graded blade, Yoru far past Gryphon");
        double previous = -1.0;
        for (Grade grade : Grade.values()) {
            double sum = 0.0;
            int count = 0;
            for (Katana katana : Katana.values()) {
                if (!katana.legend() && katana.grade() == grade) {
                    sum += katana.reach();
                    count++;
                }
            }
            Check.that(count > 0 && sum / count > previous, grade + ": its blades reach further on average than the grade below");
            previous = sum / count;
        }
        // 2.6.2: the paths are written with the 1.25 times bigger katana (5.25 px longer): Yoru's past them is less, its reach the same
        Check.that(Math.abs(Katana.YORU.reach() - 1.55) < 0.02 && Math.abs(Katana.GRYPHON.reach() - 0.855) < 0.02,
            "Yoru +1.55 and Gryphon +0.855 blocks past the 2.6.2 paths (" + Katana.YORU.reach() + ", " + Katana.GRYPHON.reach() + ")");
    }

    static void moves() {
        Set<String> animations = new HashSet<>();
        int attacks = 0;
        for (SwordMove move : SwordMove.values()) {
            Check.that(animations.add(move.animation()), move + ": its own animation (a distinct motion, not a recolour)");
            Check.that(move.duration() > 0 && move.cancel() <= move.duration(), move + ": its cancel is inside it");
            Check.that(move.cuts().length > 0, move + ": it cuts");
            int last = -1;
            for (SwordMove.Cut cut : move.cuts()) {
                Check.that(cut.from() > last && cut.from() <= cut.to() && cut.to() < move.duration(), move + ": windows in order, inside");
                last = cut.to();
                Check.that(cut.damage() > 0 && cut.damage() <= 14, move + ": damage in range");
            }
            attacks++;
        }
        Check.that(attacks >= 12, "at least twelve distinct sword attacks (" + attacks + ")");
        Check.that(SwordMove.AERIAL_CROSS.cuts().length == 2, "a move with two cuts has two windows");
        for (Branch branch : Branch.values()) {
            Check.that(SwordCombo.DRAWS[branch.ordinal()].draw() && SwordCombo.DRAWS[branch.ordinal()].branch() == branch,
                branch + ": its own draw from the saya");
            for (SwordMove move : SwordCombo.string(branch)) {
                Check.that(!move.draw() && move.branch() == branch, move + ": a drawn cut of its own string");
            }
        }
        Check.that(FightingStyle.SWORDSMAN.sword() && FightingStyle.SWORDSMAN.ordinal() == FightingStyle.values().length - 1,
            "Swordsman is the last style (sent by ordinal)");
        Check.that(java.util.Arrays.asList(FightingStyle.choices()).contains(FightingStyle.SWORDSMAN), "Swordsman can be picked");
    }

    static void animations() throws Exception {
        Pattern end = Pattern.compile("\"endTick\":\\s*(\\d+)");
        for (int anim = 1; anim < SwordAnims.MOVES + SwordMove.values().length; anim++) {
            String name = SwordAnims.name(anim);
            if (name == null) {
                continue;
            }
            Path file = ANIMATIONS.resolve(name + ".json");
            Check.that(Files.exists(file), name + ": its animation exists");
            String json = Files.readString(file);
            Matcher m = end.matcher(json);
            Check.that(m.find() && Integer.parseInt(m.group(1)) == SwordAnims.duration(anim), name + ": as long as the server says");
            Check.that(json.contains("\"rightItem\":"), name + ": the wrist is animated (the blade follows the hand)");
            float[] path = BladePaths.of(name);
            Check.that(path != null && path.length == (SwordAnims.duration(anim) * 2 + 1) * 6, name + ": its blade path, every half tick");
            Check.that(SwordAnims.loops(anim) == json.contains("\"isLoop\": true"), name + ": loops as the server holds it");
        }
        // every cut's window sweeps the blade: its tip moves far enough to cut
        for (SwordMove move : SwordMove.values()) {
            float[] path = BladePaths.of(move.animation());
            for (SwordMove.Cut cut : move.cuts()) {
                double swept = 0;
                for (int h = Math.max(0, cut.from() * 2 - 2); h < cut.to() * 2; h++) {
                    double dx = path[(h + 1) * 6 + 3] - path[h * 6 + 3];
                    double dy = path[(h + 1) * 6 + 4] - path[h * 6 + 4];
                    double dz = path[(h + 1) * 6 + 5] - path[h * 6 + 5];
                    swept += Math.sqrt(dx * dx + dy * dy + dz * dz);
                }
                Check.that(swept > 0.6 || move == SwordMove.TSUKI || move == SwordMove.PLUNGE || move == SwordMove.PIVOT_CUT,
                    move + ": the blade is moving in its cut window (" + swept + " blocks)");
            }
        }
        // the draws: the blade in the saya before its draw tick, in the hand after; the sheathing the other way round
        for (SwordMove move : SwordMove.values()) {
            int draw = BladePaths.drawTick(move.animation());
            Check.that(move.draw() == (draw > 0), move + ": a draw has a draw tick");
            if (move.draw()) {
                Check.that(!SwordAnims.drawn(SwordAnims.of(move), 0) && SwordAnims.drawn(SwordAnims.of(move), move.cuts()[0].from()),
                    move + ": in the saya at first, in the hand by its cut");
                Check.that(BladePaths.notoOut(move.animation()) != null, move + ": drawn out along the saya's line");
            }
        }
        Check.that(SwordAnims.drawn(SwordAnims.SHEATHE, 0) && !SwordAnims.drawn(SwordAnims.SHEATHE, SwordAnims.duration(SwordAnims.SHEATHE)),
            "the sheathing ends in the saya");
        // 2.2.1 (the owner: "the sheath and unsheath is too fast ... Don't make the blade usable until it's fully unsheathed ... Unless
        // it's a quick draw"): a slow sheathing, a slow draw that ends drawn, both a second or so; the quick draw as fast as ever
        Check.that(SwordAnims.duration(SwordAnims.SHEATHE) >= 16 && SwordAnims.duration(SwordAnims.SHEATHE) <= 24, "a slow sheathing, about a second");
        Check.that(SwordAnims.duration(SwordAnims.DRAW) == SwordRules.DRAW_TICKS && SwordRules.DRAW_TICKS >= 24 && SwordRules.DRAW_TICKS <= 32,
            "a slow draw, about a second and a half");
        // 2.3.2 (the owner: "The pull out animation is way too fast on some swords, yoru should be slower than all")
        Check.that(SwordRules.drawTicks(Katana.YORU) > SwordRules.drawTicks(Katana.GRYPHON)
            && SwordRules.drawTicks(Katana.GRYPHON) == SwordRules.drawTicks(Katana.values()[0])
            && SwordRules.drawTicks(Katana.values()[0]) == SwordRules.DRAW_TICKS && SwordRules.drawTicks(null) == SwordRules.DRAW_TICKS,
            "Yoru draws slowest of all; Gryphon as a katana (they share the draw)");
        Check.that(SwordRules.sheatheTicks(Katana.YORU) > SwordRules.sheatheTicks(Katana.GRYPHON)
            && SwordRules.sheatheTicks(Katana.GRYPHON) == SwordRules.SHEATHE_TICKS, "and sheathes likewise");
        // every blade's every animation exists, as long as the server holds it, its blade path written; a blade that stays out never plays
        // a draw from a saya (it would be in the hand and out of the saya at once)
        for (Katana katana : new Katana[] {Katana.values()[0], Katana.GRYPHON, Katana.YORU}) {
            for (int anim = 1; anim < SwordAnims.MOVES + SwordMove.values().length; anim++) {
                String name = SwordAnims.name(anim, katana);
                if (name == null) {
                    continue;
                }
                Path file = ANIMATIONS.resolve(name + ".json");
                Check.that(Files.exists(file), name + ": its animation exists");
                Matcher m = end.matcher(Files.readString(file));
                Check.that(m.find(), name + ": its length");
                int length = Integer.parseInt(m.group(1));
                if (name.equals(SwordAnims.name(anim) + SwordAnims.suffix(anim, katana))) {
                    Check.that(length == SwordAnims.duration(anim, katana), name + ": as long as the server holds it");
                }
                float[] path = BladePaths.of(name);
                Check.that(path != null && path.length == (length * 2 + 1) * 6, name + ": its blade path, every half tick");
                if (katana.stays()) {
                    Check.that(name.endsWith("_yoru") == (katana == Katana.YORU && SwordAnims.back(anim)),
                        name + ": the shared set, Yoru's own off its back");
                    boolean draws = anim == SwordAnims.DRAW || katana == Katana.YORU && anim == SwordAnims.CHARGE_DRAW;
                    Check.that(draws == (BladePaths.drawTick(name) > 0), name + ": a blade that stays out is drawn only by its own draw");
                }
            }
            Check.that(Files.exists(ANIMATIONS.resolve(SwordAnims.idle(katana) + ".json")), katana + ": its idle");
        }
        Check.that(!SwordAnims.drawn(SwordAnims.DRAW, 0) && !SwordAnims.drawn(SwordAnims.DRAW, BladePaths.drawTick("sword_draw") - 1)
            && SwordAnims.drawn(SwordAnims.DRAW, SwordRules.DRAW_TICKS), "the draw: in the saya until its point leaves the mouth, in the hand at its end");
        Check.that(BladePaths.drawTick("sword_draw") >= 12, "the blade comes out slowly, not at once");
        Check.that(BladePaths.notoOut("sword_draw") != null, "drawn out along the saya's line");
        Check.that(BladePaths.drawTick("sword_quick_draw") <= 3, "the quick draw is out of the saya as fast as ever");
        Check.that(Files.exists(ANIMATIONS.resolve("sword_draw.json")), "the slow draw's animation");
        Check.that(Files.exists(ANIMATIONS.resolve("style_swordsman_stance.json")), "the relaxed stance: the left hand on the hilt");
    }

    /**
     * Held, a blade never slides along its own handle: the hand keeps its place on it through every tick of a guard, an idle, a held
     * charge or stance and a clash, and only passes down it once, evenly, on the way into and out of the saya.
     */
    static void steadyGrip() throws Exception {
        Pattern place = Pattern.compile("\"tick\":\\s*(\\d+)[^{}]*\"rightItem\":\\s*\\{[^}]*\"y\":\\s*(-?[0-9.]+)");
        java.util.Set<String> held = new java.util.TreeSet<>();
        java.util.Set<String> passing = new java.util.TreeSet<>();
        for (Katana katana : Katana.values()) {
            if (katana.category() != Katana.Category.KATANA && katana.category() != Katana.Category.SABER) {
                continue;
            }
            held.add(SwordAnims.idle(katana));
            for (int anim : new int[] {SwordAnims.GUARD, SwordAnims.CHARGE, SwordAnims.IAI_DRAWN, SwordAnims.CLASH}) {
                held.add(SwordAnims.name(anim, katana));
            }
            passing.add(SwordAnims.name(SwordAnims.DRAW, katana));
            passing.add(SwordAnims.name(SwordAnims.SHEATHE, katana));
        }
        Check.that(held.contains("sword_guard") && held.contains("sword_guard_saber") && held.contains("sword_idle") && held.contains("sword_idle_saber"),
            "the guards and idles of the blades worn at the hip: " + held);
        held.addAll(passing);
        for (String name : held) {
            java.util.TreeMap<Integer, Double> keys = new java.util.TreeMap<>();
            Matcher m = place.matcher(Files.readString(ANIMATIONS.resolve(name + ".json")));
            while (m.find()) {
                keys.put(Integer.parseInt(m.group(1)), Double.parseDouble(m.group(2)));
            }
            Check.that(keys.size() > 2, name + ": the hand's place on the handle is written");
            double low = java.util.Collections.min(keys.values());
            double high = java.util.Collections.max(keys.values());
            if (!passing.contains(name)) {
                Check.that(high - low < 0.05, name + ": the hand keeps its place on the handle (" + low + " to " + high + " px)");
                continue;
            }
            List<Double> at = new ArrayList<>(keys.values());
            for (int k = 2; k < at.size(); k++) {
                double there = at.get(k - 1) - at.get(k - 2);
                double back = at.get(k) - at.get(k - 1);
                Check.that(there * back >= 0.0 || Math.min(Math.abs(there), Math.abs(back)) < 0.3,
                    name + ": the blade does not hop in the hand at key " + (k - 1));
            }
        }
    }

    static void combo() {
        // sheathed: the branch's draw; then the string in order; it wraps after its last cut
        Check.that(SwordCombo.next(Branch.GROUND, true, null, 0, 0) == SwordMove.DRAW_CUT, "sheathed on the ground: the draw cut");
        Check.that(SwordCombo.next(Branch.AIR, true, null, 0, 0) == SwordMove.AERIAL_DRAW, "sheathed in the air: the falling draw");
        Check.that(SwordCombo.next(Branch.GROUND, false, SwordMove.DRAW_CUT, 100, 105) == SwordMove.KESA, "after the draw: the kesa");
        SwordMove[] ground = SwordCombo.string(Branch.GROUND);
        for (int i = 0; i + 1 < ground.length; i++) {
            Check.that(SwordCombo.next(Branch.GROUND, false, ground[i], 100, 100 + SwordCombo.WINDOW) == ground[i + 1], "the string goes on");
        }
        Check.that(SwordCombo.next(Branch.GROUND, false, SwordMove.MAKKO, 100, 101) == SwordMove.KESA, "after the finisher: from the top");
        Check.that(SwordCombo.next(Branch.GROUND, false, SwordMove.YOKO, 100, 100 + SwordCombo.WINDOW + 1) == SwordMove.KESA,
            "the window expired: from the top");
        Check.that(SwordCombo.next(Branch.MOVING, false, SwordMove.YOKO, 100, 101) == SwordMove.ADVANCING_CUT,
            "another branch: its own string");
        Check.that(SwordCombo.branch(false, 0.0) == Branch.AIR && SwordCombo.branch(true, 0.25) == Branch.MOVING
            && SwordCombo.branch(true, 0.05) == Branch.GROUND, "the branch from the movement");
        // one press kept, never early: the buffer
        SwordMove kesa = SwordMove.KESA;
        Check.that(SwordCombo.buffered(kesa, 100, 100) == -1, "a press at the start of a cut is dropped");
        Check.that(SwordCombo.buffered(kesa, 100, 100 + kesa.cancel() - SwordCombo.BUFFER) == 100 + kesa.cancel(), "a press just before "
            + "the cancel tick is kept for it");
        Check.that(SwordCombo.buffered(kesa, 100, 100 + kesa.cancel() + 1) == 100 + kesa.cancel() + 1, "after the cancel tick: at once");
    }

    /** The flurry, a saber's right click: a slash every {@link SwordRules#FLURRY_STEP} ticks, each with a path that moves, then a last wide cut. */
    static void flurry() throws Exception {
        for (Katana k : Katana.values()) {
            boolean saber = k.category() == Katana.Category.SABER;
            Check.that(k.stays() == (k.legend() && !saber), k + ": a saber is sheathed at rest as a katana is");
            Check.that(SwordRules.extend(k) == (k.category() == Katana.Category.MACE || k.category() == Katana.Category.NAGINATA ? SwordRules.EXTEND
                : SwordRules.EXTEND_LONG), k + ": how far past its point it cuts");
        }
        int anim = SwordAnims.FLURRY;
        Check.that("sword_flurry_saber".equals(SwordAnims.name(anim, Katana.GRYPHON))
            && "sword_flurry_end_saber".equals(SwordAnims.name(SwordAnims.FLURRY_END, Katana.GRYPHON)), "the sabers' own clips");
        Check.that(SwordAnims.loops(anim) && !SwordAnims.loops(SwordAnims.FLURRY_END) && SwordAnims.aims(anim) && SwordAnims.aims(SwordAnims.FLURRY_END),
            "held, it goes round; aimed from behind");
        Check.that(SwordRules.FLURRY_LOOP % SwordRules.FLURRY_STEP == 0 && SwordRules.FLURRY_MOST % SwordRules.FLURRY_STEP == 0
            && SwordRules.FLURRY_LEAST % SwordRules.FLURRY_STEP == 0, "it begins and ends on whole slashes");
        float[] path = BladePaths.of("sword_flurry_saber");
        Check.that(path != null && path.length / 6 >= (SwordRules.FLURRY_IN + SwordRules.FLURRY_LOOP) * 2 + 1, "a path as long as its round");
        for (int i = 0; i < SwordRules.FLURRY_LOOP / SwordRules.FLURRY_STEP; i++) {
            double swept = 0.0;
            for (int h = (SwordRules.FLURRY_IN + i * SwordRules.FLURRY_STEP) * 2; h < (SwordRules.FLURRY_IN + (i + 1) * SwordRules.FLURRY_STEP) * 2; h++) {
                double dx = path[(h + 1) * 6 + 3] - path[h * 6 + 3];
                double dy = path[(h + 1) * 6 + 4] - path[h * 6 + 4];
                double dz = path[(h + 1) * 6 + 5] - path[h * 6 + 5];
                swept += Math.sqrt(dx * dx + dy * dy + dz * dz);
            }
            Check.that(swept > 0.6, "slash " + i + " of the flurry moves its point (" + swept + " blocks)");
        }
        // held as long as it goes it deals about what the string's cuts deal in the time it takes, its pause counted
        double all = SwordRules.FLURRY_MOST / SwordRules.FLURRY_STEP * SwordRules.FLURRY_DAMAGE + SwordRules.FLURRY_LAST;
        double ticks = SwordRules.FLURRY_IN + SwordRules.FLURRY_MOST + SwordRules.FLURRY_END + SwordRules.FLURRY_COOLDOWN;
        double string = 0.0;
        double time = 0.0;
        for (SwordMove move : SwordCombo.string(Branch.GROUND)) {
            for (SwordMove.Cut cut : move.cuts()) {
                string += cut.damage();
            }
            time += move.cancel();
        }
        Check.that(all / ticks < string / time, "a flurry is no better than the string over its whole time (" + all / ticks + " against " + string / time + ")");
        String server = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/SwordServer.java"));
        String slashes = server.substring(server.indexOf("static void tickFlurry("), server.indexOf("static Vec3 ahead("));
        Check.that(slashes.contains("Hit.Weight.LIGHT, 0.03, 0.0, 0,") && slashes.contains("Clashes.landing("),
            "its small slashes hold nobody; its last cut can be met");
    }

    /** Nothing is drawn after a swung blade (Napoleon's ribbon aside); what a cut throws where it lands is seen for a moment, near it, in few faces. */
    static void sparks() throws Exception {
        String fx = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/sword/SwordFx.java"));
        String record = fx.substring(fx.indexOf("static void record("), fx.indexOf("TRAILS.computeIfAbsent("));
        Check.that(record.contains("!= Katana.NAPOLEON") && fx.indexOf("TRAILS.computeIfAbsent(") == fx.lastIndexOf("TRAILS.computeIfAbsent("),
            "no blade but Napoleon leaves a ribbon");
        for (Katana katana : new Katana[] {null, Katana.values()[0], Katana.GRYPHON, Katana.YORU}) {
            BladeSparks.Look look = BladeSparks.look(katana, 0);
            for (int weight = 0; weight < 4; weight++) {
                int most = 0;
                for (double t = 0.0; t < BladeSparks.landed(weight) + 3.0; t += 0.25) {
                    int faces = faces(weight, t, look);
                    most = Math.max(most, faces);
                    Check.that(t < BladeSparks.landed(weight) || faces == 0, "the sparks of a cut are gone soon after (" + weight + ", " + t + ")");
                }
                Check.that(most > 0 && most < 260, "a cut that lands is seen, in few enough faces (" + most + ")");
            }
        }
    }

    /** How many faces a cut that landed {@code t} ticks ago is drawn in; every corner within five blocks of it. */
    private static int faces(int weight, double t, BladeSparks.Look look) {
        int[] out = new int[1];
        BladeSparks.landed((xyz, argb) -> {
            for (int i = 0; i + 2 < xyz.length; i += 3) {
                double far = Math.sqrt(xyz[i] * xyz[i] + xyz[i + 2] * xyz[i + 2] + xyz[i + 1] * xyz[i + 1]);
                Check.that(Double.isFinite(far) && far < 5.0, "a spark stays near what was cut (" + far + ")");
            }
            out[0]++;
        }, 0.0, 0.0, 0.0, 0.0, 1.0, weight, t, look, 7);
        return out[0];
    }

    static void rules() {
        Check.near(SwordRules.charge(0, 40), 0.0, 1e-9, "no charge is the least");
        Check.near(SwordRules.charge(40, 40), 1.0, 1e-9, "40 ticks is the full charge");
        Check.near(SwordRules.charge(400, 40), 1.0, 1e-9, "a charge is clamped at its maximum");
        Check.that(SwordRules.lerp(SwordRules.SLASH_HEIGHT_MIN, SwordRules.SLASH_HEIGHT_MAX, 1.0) > SwordRules.lerp(SwordRules.SLASH_HEIGHT_MIN,
            SwordRules.SLASH_HEIGHT_MAX, 0.2), "a longer charge, a taller slash");
        Check.that(SwordRules.CHARGE_MAX == 40, "the charge defaults to 40 ticks");
        Check.that(SwordRules.SHEATHE_DELAY == 200, "a katana or a saber at rest for ten seconds is sheathed");
        Check.that(SwordRules.CUT_BREAKS_PER_TICK > 0 && SwordRules.CUT_CHECKS_PER_TICK >= SwordRules.CUT_BREAKS_PER_TICK,
            "the terrain cut is budgeted");
    }

    /** 2.1.5: the thumb on the guard while standing ready. */
    static void koiguchi() {
        Check.that(com.hexhaki.piece.sword.Koiguchi.push(-1) == 0.0F, "not standing ready: the seal stays shut");
        Check.that(com.hexhaki.piece.sword.Koiguchi.push(10) == 0.0F, "settling into the stance first");
        float most = 0.0F;
        int open = 0;
        for (int t = 0; t < 600; t++) {
            float p = com.hexhaki.piece.sword.Koiguchi.push(t);
            Check.that(p >= 0.0F && p <= com.hexhaki.piece.sword.Koiguchi.OUT + 0.1F, "a thumb's width at most (" + p + ")");
            most = Math.max(most, p);
            if (p > 0.0F) {
                open++;
            }
        }
        Check.that(most > 1.1F, "the guard does break the seal");
        Check.that(open > 40 && open < 120, "now and then, not all the time (" + open + " of 600 ticks)");
        for (double t = 40; t < 600; t += 0.25) {
            float a = com.hexhaki.piece.sword.Koiguchi.push(t);
            float b = com.hexhaki.piece.sword.Koiguchi.push(t + 0.25);
            Check.that(Math.abs(a - b) < 0.6F, "it eases out and home, never jumps (" + t + ")");
        }
    }

    /** 2.2.0: the Haki slash at full charge (the owner: "meant to be at max charge like 100 times this"). */
    static void bigSlash() {
        Check.that(SwordRules.SLASH_HEIGHT_MAX >= 60 && SwordRules.SLASH_RANGE_MAX >= 200, "a full slash is huge (64 tall, 220 long)");
        Check.that(SwordRules.SLASH_HEIGHT_MAX * SwordRules.SLASH_RANGE_MAX >= 50 * 6.0 * 36.0, "dozens of times the 2.1.x slash's area");
        for (double height : new double[] {2, 6, 20, 64}) {
            double bottom = SwordRules.slashCentre(height) - height / 2.0 + 1.6;
            Check.that(bottom <= 0.0 && bottom >= -2.51, "the plane stands up from just under the feet (" + bottom + " at " + height + ")");
            // 2.4.9 (the owner: "the sword slash width on all charges should always be 1 block wide, 1x1, never more")
            Check.near(SwordRules.slashThickness(height), 1.0, 1e-9, "a " + height + " slash hits with a wall one block thick");
            for (double v = 0.0; v <= 1.0; v += 0.1) {
                Check.that(SwordRules.trenchAt(height, v) <= 1.0 + 1e-9, "the trench is at most one block wide");
                Check.that(Math.max(1, (int) Math.ceil(SwordRules.trenchAt(height, v) / SwordRules.TRENCH_MAX - 1.0E-9)) == 1,
                    "one cell a row of the trench");
            }
        }
        Check.that(SwordRules.NPC_SLASH_HEIGHT_MAX <= 8 && SwordRules.NPC_SLASH_RANGE_MAX <= 40, "a pirate captain's slash stays small");
        // 2.5.4 (the owner: "vastly increase the cooldown of the sword slash projection move"): 30 seconds between Haki slashes, ten
        // times the 2.1.4 three, and far longer than the steel cut's
        Check.that(SwordRules.SLASH_COOLDOWN == 600 && SwordRules.SLASH_COOLDOWN >= 10 * SwordRules.CUT_COOLDOWN, "the Haki slash cools for 30 s");
    }

    /**
     * 2.2.4: the Haki slash as the manga's energy wave: its solid quads all face the eye (they survive back-face culling: no holes),
     * its glow is there, its body is exactly as thick as the trench the server cuts at every height, and it reaches from the trench
     * to its peak.
     */
    static void wave() {
        for (double height : new double[] {2.0, 6.0, 24.0, 64.0}) {
            for (double[] eye : new double[][] {{-30, 10, -40}, {-12, 3, -2}, {40, 30, 0}, {10, 2, 60}}) {
                com.hexhaki.piece.sword.SlashMesh.Quads solid = new com.hexhaki.piece.sword.SlashMesh.Quads();
                com.hexhaki.piece.sword.SlashMesh.Quads glow = new com.hexhaki.piece.sword.SlashMesh.Quads();
                double[] base = {20 - eye[0], -2 - eye[1], 0 - eye[2]};
                com.hexhaki.piece.sword.SlashMesh.Frame frame = com.hexhaki.piece.sword.SlashMesh.Frame.of(base, 1, 0, height, 1.0);
                com.hexhaki.piece.sword.SlashMesh.wave(solid, glow, frame, 9L, 0x2CF6D2, 12.0, 1.0);
                // 2.2.6: light, not a solid: nothing opaque, every corner see-through, the world shows through it
                Check.that(solid.n == 0 && glow.n > 2000, "a " + height + " wave is all light (" + solid.n + " solid, " + glow.n + ")");
                double top = -Double.MAX_VALUE;
                double bottom = Double.MAX_VALUE;
                int most = 0;
                for (int q = 0; q < glow.n; q++) {
                    for (int k = 0; k < 4; k++) {
                        most = Math.max(most, glow.c[q * 4 + k] >>> 24);
                        top = Math.max(top, glow.v[q * 12 + k * 3 + 1] - base[1]);
                        bottom = Math.min(bottom, glow.v[q * 12 + k * 3 + 1] - base[1]);
                    }
                }
                Check.that(most <= 0.92 * 255 && most >= 0.6 * 255, "see-through everywhere, bright somewhere (" + most + ")");
                // it flows: the same wave a few ticks on is lit differently
                com.hexhaki.piece.sword.SlashMesh.Quads later = new com.hexhaki.piece.sword.SlashMesh.Quads();
                com.hexhaki.piece.sword.SlashMesh.wave(new com.hexhaki.piece.sword.SlashMesh.Quads(), later, frame, 9L, 0x2CF6D2, 14.5, 1.0);
                int changed = 0;
                for (int q = 0; q < Math.min(later.n, glow.n) * 4; q++) {
                    changed += later.c[q] != glow.c[q] ? 1 : 0;
                }
                Check.that(changed > glow.n, "its light moves from tick to tick (" + changed + ")");
                // drawn in layers: the sort keeps each layer together, the far skin before the tongues before the near skin
                later.sortBackToFront();
                for (int q = 1; q < later.n; q++) {
                    Check.that(later.layers[q] >= later.layers[q - 1], "layers in order after the sort");
                }
                Check.that(top >= height * 0.98 && bottom >= -0.2 - height * 0.01, "the wave rises from its trench to its peak (" + height + ")");
                // 2.4.9: never wider than a block: every corner of everything drawn within half a block of its line sideways
                double widest = 0.0;
                for (com.hexhaki.piece.sword.SlashMesh.Quads q : new com.hexhaki.piece.sword.SlashMesh.Quads[] {glow, later}) {
                    for (int c = 0; c < q.n * 4; c++) {
                        widest = Math.max(widest, Math.abs((q.v[c * 3] - base[0]) * frame.side()[0] + (q.v[c * 3 + 2] - base[2]) * frame.side()[2]));
                    }
                }
                Check.that(widest <= 0.5 + 1e-9, "a " + height + " wave is drawn within one block's width (" + widest + " each side)");
            }
            com.hexhaki.piece.sword.SlashMesh.Frame frame = com.hexhaki.piece.sword.SlashMesh.Frame.of(new double[3], 0, 1, height, 1.0);
            for (double v = 0.0; v <= 1.0; v += 0.05) {
                Check.near(frame.across(v) * 2.0, SwordRules.slashThicknessAt(height, v), 1e-9, "the body is the trench's width " + v + " up");
                Check.that(frame.front(v) > frame.back(v), "the body has length along its flight " + v + " up");
            }
            Check.that(SwordRules.slashThicknessAt(height, 0.0) >= SwordRules.slashThicknessAt(height, 0.5)
                && SwordRules.slashThicknessAt(height, 0.5) >= SwordRules.slashThicknessAt(height, 0.95), "widest in the ground, thin at the peak");
        }
        Check.near(SwordRules.slashThicknessAt(64, 0.0), SwordRules.SLASH_BODY, 1e-9, "a full wave's body is the body's width in the ground");
    }

    /** How far a triangle turns its back on the eye at the origin: 0 facing it (or edge on, or a sliver), up to 1 facing away. */
    static double awayShare(double[] a, double[] b, double[] c) {
        double nx = (b[1] - a[1]) * (c[2] - a[2]) - (b[2] - a[2]) * (c[1] - a[1]);
        double ny = (b[2] - a[2]) * (c[0] - a[0]) - (b[0] - a[0]) * (c[2] - a[2]);
        double nz = (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]);
        double mx = a[0] + b[0] + c[0];
        double my = a[1] + b[1] + c[1];
        double mz = a[2] + b[2] + c[2];
        double n = Math.sqrt(nx * nx + ny * ny + nz * nz);
        double m = Math.sqrt(mx * mx + my * my + mz * mz);
        if (n < 1e-12 || m < 1e-12) {
            return 0.0;
        }
        return Math.max(0.0, (nx * mx + ny * my + nz * mz) / (n * m));
    }
    /**
     * 2.2.9 (the owner: "grab sounds from the web for the swords unsheath, swipe, etc, all the sounds must come from the web (be free
     * for use)"): every beat is a registered sound inside its animation, every cut swings, each beat is heard once on its tick, and
     * every clip is defined, mono and credited to its free source.
     */
    static void sounds() throws Exception {
        Set<String> all = new HashSet<>(java.util.Arrays.asList(SwordSounds.ALL));
        Check.that(all.size() == SwordSounds.ALL.length, "no sound event twice");
        // 6.8.5: Yakuza Kasen is drawn from and sheathed in its wooden cane: every draw and sheathing beat sounds of wood, never of steel
        for (int anim : new int[] {com.hexhaki.piece.sword.SwordAnims.DRAW, com.hexhaki.piece.sword.SwordAnims.SHEATHE}) {
            int wood = 0;
            for (SwordSounds.Beat beat : SwordSounds.of(anim, Katana.YAKUZA_KASEN)) {
                Check.that(!beat.sound().equals(SwordSounds.DRAW) && !beat.sound().equals(SwordSounds.GUARD_CLICK)
                    && !beat.sound().equals(SwordSounds.SHEATHE), "Yakuza Kasen: no saya's sound in its draw or sheathing");
                if (beat.sound().startsWith("piece.sword.cane_")) {
                    wood++;
                    Check.that(beat.volume() > 0.0F && beat.volume() <= 1.0F, "Yakuza Kasen: its wood heard at a sane volume");
                }
            }
            Check.that(wood >= 2, "Yakuza Kasen: its cane clicks and glides (" + wood + ")");
        }
        Check.that(SwordSounds.of(SwordSounds.DRAW, Katana.values()[0]).equals(SwordSounds.DRAW), "every other katana keeps its saya's sounds");
        Pattern end = Pattern.compile("\"endTick\":\\s*(\\d+)");
        Katana[] blades = {null, Katana.values()[0], Katana.GRYPHON, Katana.YORU};
        int heard = 0;
        for (Katana katana : blades) {
            for (int anim = 1; anim < SwordAnims.MOVES + SwordMove.values().length; anim++) {
                String name = SwordAnims.name(anim, katana);
                if (name == null) {
                    continue;
                }
                Matcher m = end.matcher(Files.readString(ANIMATIONS.resolve(name + ".json")));
                Check.that(m.find(), name + ": its length is found");
                int length = Integer.parseInt(m.group(1));
                SwordSounds.Beat[] beats = SwordSounds.of(anim, katana);
                int last = -1;
                for (SwordSounds.Beat beat : beats) {
                    Check.that(all.contains(beat.sound()), name + ": " + beat.sound() + " is a registered sound");
                    Check.that(beat.tick() >= 0 && beat.tick() < length, name + ": its beat at " + beat.tick() + " falls inside it");
                    Check.that(beat.tick() >= last, name + ": its beats in order");
                    Check.that(beat.volume() > 0.0F && beat.volume() <= 1.5F, name + ": a sane volume");
                    Check.that(beat.pitch() >= 0.5F && beat.pitch() <= 2.0F, name + ": a pitch the game plays (0.5 to 2)");
                    last = beat.tick();
                    heard++;
                }
                int draw = BladePaths.drawTick(name);
                for (SwordSounds.Beat beat : beats) {
                    if (beat.sound().equals(SwordSounds.DRAW)) {
                        Check.that(draw >= 0 && beat.tick() <= draw, name + ": the blade slides out of the saya before it is out");
                    }
                }
                if (anim >= SwordAnims.MOVES) {
                    // every cut swings at the start of its window, the heavy ones deep and ringing
                    for (SwordMove.Cut cut : SwordMove.byOrdinal(anim - SwordAnims.MOVES).cuts()) {
                        boolean heavy = cut.weight().ordinal() >= com.hexhaki.piece.style.Hit.Weight.HEAVY.ordinal();
                        boolean swings = false;
                        boolean rings = false;
                        for (SwordSounds.Beat beat : beats) {
                            swings |= beat.tick() == cut.from() && beat.sound().equals(SwordSounds.swing(heavy));
                            rings |= beat.tick() == cut.from() && beat.sound().equals(SwordSounds.SHING);
                        }
                        Check.that(swings && rings == heavy, name + ": its cut at " + cut.from() + " swings" + (heavy ? " and rings" : ""));
                    }
                }
            }
        }
        Check.that(heard > 100, "the sword is heard");
        // the draw, the sheathe and the release are heard; Yoru's great sword lower than a katana, Gryphon's saber higher
        for (int anim : new int[] {SwordAnims.DRAW, SwordAnims.SHEATHE, SwordAnims.CHARGE_DRAW, SwordAnims.RELEASE, SwordAnims.QUICK_DRAW}) {
            Check.that(SwordSounds.of(anim, null).length > 0 && SwordSounds.of(anim, Katana.YORU).length > 0, anim + ": heard");
        }
        SwordSounds.Beat katanaCut = SwordSounds.of(SwordAnims.of(SwordMove.KESA), Katana.values()[0])[0];
        Check.that(SwordSounds.of(SwordAnims.of(SwordMove.KESA), Katana.YORU)[0].pitch() < katanaCut.pitch()
            && SwordSounds.of(SwordAnims.of(SwordMove.KESA), Katana.GRYPHON)[0].pitch() > katanaCut.pitch(), "each blade its own voice");
        String[] sheathes = {"sword_sheathe", "sword_sheathe_yoru"};
        for (String name : sheathes) {
            SwordSounds.Beat[] beats = SwordSounds.of(name);
            SwordSounds.Beat close = beats[beats.length - 1];
            Check.that(close.sound().equals(SwordSounds.GUARD_CLICK) && close.tick() >= BladePaths.sheathTick(name) - 1,
                name + ": the guard clicks home as the blade goes in");
        }

        // the cursor: each beat once, on its tick; a skipped tick plays it one late; a new start plays them again
        for (Katana katana : blades) {
            for (int anim = 1; anim < SwordAnims.MOVES + SwordMove.values().length; anim++) {
                SwordSounds.Beat[] beats = SwordSounds.of(anim, katana);
                for (int every = 1; every <= 2; every++) {
                    SwordSounds.Cursor cursor = new SwordSounds.Cursor();
                    java.util.List<SwordSounds.Beat> got = new java.util.ArrayList<>();
                    long start = 1000;
                    for (long now = start; now < start + 40; now += every) {
                        for (SwordSounds.Beat beat : cursor.advance(anim, start, now, katana)) {
                            Check.that(now - start >= beat.tick() && now - start <= beat.tick() + every - 1, anim + ": on its tick");
                            got.add(beat);
                        }
                        Check.that(cursor.advance(anim, start, now, katana).length == 0, anim + ": never twice in a tick");
                    }
                    Check.that(got.size() == beats.length, anim + ": every beat heard once (" + got.size() + " of " + beats.length + ")");
                }
            }
        }
        int draw = SwordAnims.DRAW;
        SwordSounds.Cursor cursor = new SwordSounds.Cursor();
        for (SwordSounds.Beat beat : cursor.advance(draw, 0, 12, null)) {
            Check.that(beat.tick() >= 12 - SwordSounds.CATCH_UP, "an animation first seen halfway through: its old beats are not played late");
        }
        cursor = new SwordSounds.Cursor();
        int first = 0;
        for (long now = 0; now < 30; now++) {
            first += cursor.advance(draw, 0, now, null).length;
        }
        int again = 0;
        for (long now = 30; now < 60; now++) {
            again += cursor.advance(draw, 30, now, null).length;
        }
        Check.that(first > 0 && first == again, "drawn again: heard again");

        // the files: every event in sounds.json with its subtitle, every clip there, mono Ogg Vorbis, credited
        String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        String lang = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        for (String name : SwordSounds.ALL) {
            Check.that(json.contains("\"" + name + "\": {"), name + ": defined in sounds.json");
            Check.that(lang.contains("\"subtitles.hexhaki." + name + "\""), name + ": its subtitle");
        }
        Matcher event = Pattern.compile("\"(piece\\.[a-z_.]+)\": \\{").matcher(json);
        while (event.find()) {
            Check.that(all.contains(event.group(1)) || event.group(1).equals(com.hexhaki.piece.clash.ClashRules.SOUND)
                || java.util.Arrays.asList(com.hexhaki.piece.haki.RageRoar.SOUNDS).contains(event.group(1))
                || event.group(1).equals(com.hexhaki.piece.haki.ConquerorMix.EXPLOSION)
                || event.group(1).equals(com.hexhaki.piece.haki.ConquerorMix.CHARGE)
                || event.group(1).equals(com.hexhaki.piece.haki.ConquerorMix.CHARGE_HOLD)
                || java.util.Arrays.asList(com.hexhaki.piece.cosy.LoveSounds.ALL).contains(event.group(1))
                || java.util.Arrays.stream(com.hexhaki.piece.dragon.UoSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.asList(com.hexhaki.piece.dragon.UoSounds.SHARED).contains(event.group(1))
                || java.util.Arrays.stream(com.hexhaki.piece.pika.PikaSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.gura.GuraSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.magu.MaguSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.hie.HieSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.hie.HieSounds.OWN).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.gear.GearSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.noro.NoroSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.vault.VaultSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.beri.BerrySounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.kuku.KukuSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.LesserSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1))) // 5.0.7
                || java.util.Arrays.stream(com.hexhaki.piece.soru.SoruSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1))) // 5.2.8
                || java.util.Arrays.stream(com.hexhaki.piece.supa.SupaSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.horo.HoroSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.ito.ItoSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.mochi.MochiSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.gun.GunSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.ironfist.IronSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.stream(com.hexhaki.piece.style.FightSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1))) // 6.0.5
                || java.util.Arrays.asList(com.hexhaki.piece.server.WillGates.SOUNDS).contains(event.group(1))
                || com.hexhaki.piece.beast.BeastRules.sounds().contains(event.group(1))
                || java.util.Arrays.asList(com.hexhaki.piece.family.KibbleRules.SOUNDS).contains(event.group(1))
                || java.util.Arrays.asList(com.hexhaki.piece.haki.ConquerorMix.CLASH).contains(event.group(1))
                || java.util.Arrays.asList(com.hexhaki.piece.FormPain.SOUNDS).contains(event.group(1))
                || java.util.Arrays.asList(com.hexhaki.piece.fleet.FleetSounds.ALL).contains(event.group(1))
                || java.util.Arrays.asList(com.hexhaki.piece.OwnerSounds.ALL).contains(event.group(1))
                || event.group(1).equals(com.hexhaki.piece.PieceSounds.DODGE)
                || event.group(1).equals(com.hexhaki.piece.gear.GearSounds.SONG) // Gear 5's song
                || event.group(1).equals(com.hexhaki.piece.haki.GustRules.SOUND) // the Conqueror's gust
                || event.group(1).equals(com.hexhaki.piece.progress.ProgressRules.SOUND) // 5.5.7: a level gained
                || java.util.Arrays.stream(com.hexhaki.piece.boss.BossSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1))) // 5.6.2
                || java.util.Arrays.stream(com.hexhaki.piece.mera.MeraSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1)))
                || java.util.Arrays.asList(com.hexhaki.piece.suna.Suna.SOUNDS).contains(event.group(1)) // the Suna Suna no Mi's
                || java.util.Arrays.stream(com.hexhaki.piece.jiki.JikiSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1))) // the Jiki Jiki no Mi's
                || java.util.Arrays.asList(com.hexhaki.piece.jiki.JikiSounds.PUNK).contains(event.group(1)) // and Damned Punk's recordings
                || java.util.Arrays.stream(com.hexhaki.piece.yami.YamiSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1))) // the Yami Yami no Mi's
                || java.util.Arrays.stream(com.hexhaki.piece.allo.AlloSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1))) // the Ryu Ryu no Mi's
                || java.util.Arrays.stream(com.hexhaki.piece.lucci.LucciSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1))) // the Neko Neko no Mi's
                || java.util.Arrays.stream(com.hexhaki.piece.ushi.UshiSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1))) // the Ushi Ushi no Mi's
                || java.util.Arrays.stream(com.hexhaki.piece.phoenix.ToriSounds.EVENTS).anyMatch(e -> e[0].equals(event.group(1))) // the Tori Tori no Mi, Model: Phoenix's
                || com.hexhaki.piece.wild.WildSounds.events().contains(event.group(1)), // 6.1.9: the wildlife's
                event.group(1) + ": registered");
        }
        // 6.0.5: the blades' and the fighting styles' own sound effects (tools/fight_sounds.py): the old sword folder is gone
        Check.that(!Files.exists(Path.of("src/main/resources/assets/hexhaki/sounds/piece/sword")) && !json.contains("\"hexhaki:piece/sword/"),
            "the old sword clips are gone, none played");
        ownSounds("blade", json, 20);
        ownSounds("fight", json, 50);
        ownSounds("quake", json, 12); // the Gura Gura no Mi's booms, its water and its hum
        ownSounds("wild", json, 40); // 6.1.9: the wildlife's (tools/wild_data.py)
        List<String[]> own = new ArrayList<>(Arrays.asList(com.hexhaki.piece.style.FightSounds.EVENTS));
        own.addAll(Arrays.asList(com.hexhaki.piece.ironfist.IronSounds.EVENTS));
        for (String[] mine : own) {
            Check.that(json.contains("\"" + mine[0] + "\": {") && lang.contains("\"subtitles.hexhaki." + mine[0] + "\""),
                mine[0] + ": defined, subtitled");
            List<String> played = new ArrayList<>();
            Matcher each = Pattern.compile("\"name\": \"hexhaki:piece/([a-z0-9_/]+)\"")
                .matcher(json.substring(json.indexOf("\"" + mine[0] + "\": {")).split("\n  }")[0]);
            while (each.find()) {
                played.add(each.group(1));
            }
            Check.that(played.equals(Arrays.asList(mine).subList(1, mine.length)), mine[0] + ": plays exactly its clips " + played);
        }
        for (String name : new String[] {SwordSounds.DRAW, SwordSounds.DRAW_RING, SwordSounds.GUARD_CLICK, SwordSounds.SHEATHE,
            SwordSounds.SWING, SwordSounds.SWING_HEAVY, SwordSounds.SHING, SwordSounds.CLASH, SwordSounds.CUT}) {
            Check.that(json.substring(json.indexOf("\"" + name + "\": {")).split("\n  }")[0].contains("\"hexhaki:piece/blade/"),
                name + ": the blades' own sound");
        }
        ownerSounds();
        // the Rage's roar: defined, subtitled, each a mono 44.1 kHz Ogg Vorbis file, credited
        Path conqueror = Path.of("src/main/resources/assets/hexhaki/sounds/piece/conqueror");
        String credits = Files.readString(conqueror.resolve("sources.txt"));
        for (String name : com.hexhaki.piece.haki.RageRoar.SOUNDS) {
            String file = name.substring("piece.conqueror.".length());
            Check.that(json.contains("\"" + name + "\": {") && json.contains("\"hexhaki:piece/conqueror/" + file + "\""), name + ": defined");
            Check.that(lang.contains("\"subtitles.hexhaki.piece.conqueror." + file.replaceAll("_(male|female)$", "") + "\""), name + ": its subtitle");
            byte[] data = Files.readAllBytes(conqueror.resolve(file + ".ogg"));
            int at = indexOf(data, "\u0001vorbis".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
            Check.that(data[0] == 'O' && data[1] == 'g' && data[2] == 'g' && data[3] == 'S' && at >= 0 && data[at + 11] == 1,
                file + ".ogg: mono Ogg Vorbis");
            Check.that(credits.contains(file + ".ogg: "), file + ".ogg: credited in sources.txt (the owner's own clip)");
        }
    }

    /**
     * 6.0.5: a folder of HexPiece's own sound effects ({@code sounds/piece/<folder>}): every clip an event names there exists; every clip
     * there is played by an event, credited in its sources.txt as HexPiece's own, and a mono 44.1 kHz Ogg Vorbis file; at least
     * {@code least} of them.
     */
    static void ownSounds(String folder, String json, int least) throws Exception {
        Path dir = Path.of("src/main/resources/assets/hexhaki/sounds/piece/" + folder);
        String sources = Files.readString(dir.resolve("sources.txt"));
        Set<String> used = new HashSet<>();
        Matcher clip = Pattern.compile("\"hexhaki:piece/" + folder + "/([a-z0-9_]+)\"").matcher(json);
        while (clip.find()) {
            used.add(clip.group(1));
            Check.that(Files.exists(dir.resolve(clip.group(1) + ".ogg")), folder + "/" + clip.group(1) + ".ogg exists");
        }
        int files = 0;
        try (java.util.stream.Stream<Path> list = Files.list(dir)) {
            for (Path file : (Iterable<Path>) list::iterator) {
                String name = file.getFileName().toString();
                if (!name.endsWith(".ogg")) {
                    continue;
                }
                files++;
                Check.that(used.contains(name.substring(0, name.length() - 4)), folder + "/" + name + ": played by some sound event");
                Check.that(Pattern.compile("(?m)^" + Pattern.quote(name) + ": HexPiece's own sound effect, created for HexPiece by HexB1tDev$")
                    .matcher(sources).find(), folder + "/" + name + ": credited in sources.txt as HexPiece's own");
                byte[] data = Files.readAllBytes(file);
                int at = indexOf(data, "\u0001vorbis".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
                Check.that(data.length > 4 && data[0] == 'O' && data[1] == 'g' && data[2] == 'g' && data[3] == 'S' && at >= 0,
                    folder + "/" + name + ": Ogg Vorbis");
                Check.that(data[at + 11] == 1, folder + "/" + name + ": mono (the game places only mono sounds in the world)");
                int rate = (data[at + 12] & 0xFF) | (data[at + 13] & 0xFF) << 8 | (data[at + 14] & 0xFF) << 16 | (data[at + 15] & 0xFF) << 24;
                Check.that(rate == 44100, folder + "/" + name + ": 44.1 kHz");
            }
        }
        Check.that(files == used.size() && files >= least, folder + ": every clip is played (" + files + " clips)");
    }

    /**
     * 5.0.2 (the owner: "move on to the new sounds that I currently just made"): the owner's own recordings (tools/owner_sounds.py,
     * sounds/piece/owner): every new event defined with its subtitle; every clip an event names there; every clip there played by an
     * event, a mono 44.1 kHz Ogg Vorbis file credited as the owner's own; the ship's way and the loops played round without streaming.
     */
    static void ownerSounds() throws Exception {
        Path dir = Path.of("src/main/resources/assets/hexhaki/sounds/piece/owner");
        String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        String lang = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        String sources = Files.readString(dir.resolve("sources.txt"));
        for (String name : com.hexhaki.piece.OwnerSounds.ALL) {
            Check.that(json.contains("\"" + name + "\": {"), name + ": defined in sounds.json");
            Check.that(lang.contains("\"subtitles.hexhaki." + name + "\""), name + ": its subtitle");
            Check.that(json.substring(json.indexOf("\"" + name + "\": {")).split("\n  }")[0].contains("hexhaki:piece/owner/"),
                name + ": plays the owner's own recording");
        }
        Check.that(json.substring(json.indexOf("\"" + com.hexhaki.piece.fleet.FleetSounds.SAILING + "\": {")).split("\n  }")[0]
            .contains("hexhaki:piece/owner/ship_sailing"), "her way through the sea is the owner's sailing");
        Set<String> used = new HashSet<>();
        Matcher clip = Pattern.compile("\"hexhaki:piece/owner/([a-z0-9_]+)\"").matcher(json);
        while (clip.find()) {
            used.add(clip.group(1));
            Check.that(Files.exists(dir.resolve(clip.group(1) + ".ogg")), "owner/" + clip.group(1) + ".ogg exists");
        }
        // or laid under a fruit's own mix (tools/fruit_sounds.py)
        Matcher laid = Pattern.compile("layer\\(\"owner:([a-z0-9_]+)\"").matcher(Files.readString(Path.of("tools/fruit_sounds.py")));
        while (laid.find()) {
            used.add(laid.group(1));
        }
        int files = 0;
        try (java.util.stream.Stream<Path> list = Files.list(dir)) {
            for (Path file : (Iterable<Path>) list::iterator) {
                String name = file.getFileName().toString();
                if (!name.endsWith(".ogg")) {
                    continue;
                }
                files++;
                Check.that(used.contains(name.substring(0, name.length() - 4)), "owner/" + name + ": played by some event");
                Check.that(Pattern.compile("(?m)^" + Pattern.quote(name) + ": HexB1tDev's own recording \\(.+\\.mp3.*\\)$").matcher(sources).find(),
                    "owner/" + name + ": credited as HexB1tDev's own");
                byte[] data = Files.readAllBytes(file);
                int at = indexOf(data, "\u0001vorbis".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
                Check.that(data[0] == 'O' && data[1] == 'g' && data[2] == 'g' && data[3] == 'S' && at >= 0 && data[at + 11] == 1,
                    "owner/" + name + ": mono Ogg Vorbis");
                int rate = (data[at + 12] & 0xFF) | (data[at + 13] & 0xFF) << 8 | (data[at + 14] & 0xFF) << 16 | (data[at + 15] & 0xFF) << 24;
                Check.that(rate == 44100, "owner/" + name + ": 44.1 kHz");
            }
        }
        Check.that(files == used.size() && files >= 30, "every owner clip is played (" + files + " clips)");
        Check.that(!json.contains("\"stream\": true") || !json.substring(json.indexOf("\"piece.conqueror.clash_wind\": {")).split("\n  }")[0]
            .contains("stream"), "the clash's bed goes round without a gap (not streamed)");
    }

    /**
     * The fruits' sounds: every event defined with its subtitle, every clip there and played, each a mono 44.1 kHz Ogg Vorbis file with
     * its sources.txt.
     */
    static void dragonSounds() throws Exception {
        fruitSounds("uo", com.hexhaki.piece.dragon.UoSounds.EVENTS, 30);
        // the Pika Pika no Mi's: HexPiece's own (tools/fruit_sounds.py)
        fruitSounds("pika", com.hexhaki.piece.pika.PikaSounds.EVENTS, 28);
        fruitSounds("ice", com.hexhaki.piece.hie.HieSounds.OWN, 12);
        // the Gura Gura no Mi's own (tools/fruit_sounds.py; its booms, its water and its hum: ownSounds("quake"))
        fruitSounds("gura", java.util.Arrays.stream(com.hexhaki.piece.gura.GuraSounds.EVENTS).filter(e -> java.util.Set.of("piece.gura.strike", "piece.gura.crack",
            "piece.gura.fall", "piece.gura.quake", "piece.gura.tilt").contains(e[0])).toArray(String[][]::new), 8);
        // the Magu Magu no Mi's own, over its recordings in sounds/piece/owner (tools/fruit_sounds.py)
        fruitSounds("magu", com.hexhaki.piece.magu.MaguSounds.EVENTS, 7);
        // the Mera Mera no Mi's own (tools/fruit_sounds.py; what it shares with others is Minecraft's)
        fruitSounds("mera", com.hexhaki.piece.mera.MeraSounds.EVENTS, 15);
        fruitSounds("yami", com.hexhaki.piece.yami.YamiSounds.EVENTS, 46);
        fruitSounds("noro", com.hexhaki.piece.noro.NoroSounds.EVENTS, 18);
        // the vaults' own (tools/fruit_sounds.py; those shared with others of the mod: VaultTests)
        fruitSounds("vault", java.util.Arrays.stream(com.hexhaki.piece.vault.VaultSounds.EVENTS).filter(e -> !e[1].contains("/")).toArray(String[][]::new), 21);
        fruitSounds("beri", com.hexhaki.piece.beri.BerrySounds.EVENTS, 12);
        fruitSounds("kuku", com.hexhaki.piece.kuku.KukuSounds.EVENTS, 14);
        fruitSounds("mochi", com.hexhaki.piece.mochi.MochiSounds.EVENTS, 21);
        fruitSounds("ito", com.hexhaki.piece.ito.ItoSounds.EVENTS, 27);
        fruitSounds("horo", com.hexhaki.piece.horo.HoroSounds.EVENTS, 12);
        fruitSounds("jiki", com.hexhaki.piece.jiki.JikiSounds.EVENTS, 19);
        fruitSounds("ryu", com.hexhaki.piece.allo.AlloSounds.EVENTS, 22);
        fruitSounds("lucci", com.hexhaki.piece.lucci.LucciSounds.EVENTS, 29);
        fruitSounds("ushi", com.hexhaki.piece.ushi.UshiSounds.EVENTS, 25);
        fruitSounds("supa", com.hexhaki.piece.supa.SupaSounds.EVENTS, 23);
        fruitSounds("tori", com.hexhaki.piece.phoenix.ToriSounds.EVENTS, 20);
        // 3.1.9: the Hie Hie no Mi's (tools/hie_sounds.py)
        webSounds("hie", com.hexhaki.piece.hie.HieSounds.EVENTS, 11);
        // 3.2.3: the Nika fruit's transformation drums (tools/gear_sounds.py)
        webSounds("gear", com.hexhaki.piece.gear.GearSounds.EVENTS, 8);
        // 3.4.9 (the owner: "we also need a sound redesign for most of the abilities ... mostly like cartoony sounds, so go get them from
        // the web"): the original's Gear 5 events play CC0 recordings (tools/gear_sounds.py, sounds/piece/nika)
        redone("nika", com.hexhaki.piece.gear.GearSounds.REDONE, 10);
        // 3.8.8: the guns' (tools/gun_sounds.py: six of their own; a ball striking the mod's own clash impacts)
        mixedSounds("gun", com.hexhaki.piece.gun.GunSounds.EVENTS, 6);
        // 3.5.8: Iron Fist's: every clip one of the mod's own already (folder and name), each event subtitled
        String sjson = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        String slang = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        for (String[] event : com.hexhaki.piece.ironfist.IronSounds.EVENTS) {
            Check.that(sjson.contains("\"" + event[0] + "\": {") && slang.contains("\"subtitles.hexhaki." + event[0] + "\""), event[0] + ": defined, subtitled");
            for (int i = 1; i < event.length; i++) {
                Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/sounds/piece/" + event[i] + ".ogg"))
                    && sjson.contains("\"hexhaki:piece/" + event[i] + "\""), event[0] + ": plays " + event[i]);
            }
        }
    }

    /**
     * 3.5.5: a fruit whose events play clips of other folders too ({@code events}: the event, then its clips as folder/name under
     * sounds/piece): every clip played exists, every event subtitled, every clip of its own folder played, credited and mono.
     */
    static void mixedSounds(String folder, String[][] events, int least) throws Exception {
        Path root = Path.of("src/main/resources/assets/hexhaki/sounds/piece");
        Path dir = root.resolve(folder);
        String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        String lang = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        String sources = Files.readString(dir.resolve("sources.txt"));
        Set<String> played = new HashSet<>();
        for (String[] event : events) {
            Check.that(json.contains("\"" + event[0] + "\": {"), event[0] + ": defined in sounds.json");
            Check.that(lang.contains("\"subtitles.hexhaki." + event[0] + "\""), event[0] + ": its subtitle");
            if (vanilla(json, event[0]) || owned(json, event[0])) {
                continue;
            }
            for (int i = 1; i < event.length; i++) {
                Check.that(event[i].contains("/"), event[0] + ": " + event[i] + " names its folder");
                Check.that(json.contains("\"hexhaki:piece/" + event[i] + "\""), event[0] + ": plays " + event[i]);
                Check.that(Files.exists(root.resolve(event[i] + ".ogg")), event[i] + ".ogg exists");
                played.add(event[i]);
            }
        }
        int files = 0;
        try (java.util.stream.Stream<Path> list = Files.list(dir)) {
            for (Path file : (Iterable<Path>) list::iterator) {
                String name = file.getFileName().toString();
                if (!name.endsWith(".ogg")) {
                    continue;
                }
                files++;
                Check.that(played.contains(folder + "/" + name.substring(0, name.length() - 4))
                    || json.contains("\"hexhaki:piece/" + folder + "/" + name.substring(0, name.length() - 4) + "\""), name + ": played by some event");
                Matcher credit = Pattern.compile("(?m)^" + Pattern.quote(name)
                    + ": \".+\" by \\S+, https://freesound\\.org/people/\\S+/sounds/\\d+/ \\(CC0 1\\.0\\)").matcher(sources);
                Check.that(credit.find(), name + ": credited in sources.txt (its title, author, page and CC0 licence)");
                byte[] data = Files.readAllBytes(file);
                int at = indexOf(data, "\u0001vorbis".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
                Check.that(data[0] == 'O' && data[1] == 'g' && data[2] == 'g' && data[3] == 'S' && at >= 0 && data[at + 11] == 1,
                    name + ": mono Ogg Vorbis");
            }
        }
        Check.that(files <= least + 64, "every " + folder + " clip of its own is played (" + files + " clips)");
    }

    /**
     * 3.9.6 (the owner: "from now on all devil fruits are now gonna have minecraft sounds, (except explosions and haki related things)"):
     * whether {@code event}'s sounds.json entry plays Minecraft's own sound events (tools/vanilla_sounds.py): then every sound of it names
     * one ({"name": "minecraft:...", "type": "event"}) and it plays no recording of ours.
     */
    /**
     * 5.0.2: whether {@code event} plays the owner's own recordings (tools/owner_sounds.py: checked by ownerSounds) or, since 6.1.7, the
     * Gura Gura no Mi's own sound effects (sounds/piece/quake, tools/fight_sounds.py: checked by ownSounds).
     */
    static boolean owned(String json, String event) {
        int at = json.indexOf("\"" + event + "\": {");
        if (at < 0) {
            return false;
        }
        int end = json.indexOf("\n  }", at);
        String entry = json.substring(at, end < 0 ? json.length() : end);
        return entry.contains("\"hexhaki:piece/owner/") || entry.contains("\"hexhaki:piece/quake/") || entry.contains("\"hexhaki:piece/gura/");
    }

    static boolean vanilla(String json, String event) {
        int at = json.indexOf("\"" + event + "\": {");
        if (at < 0) {
            return false;
        }
        int end = json.indexOf("\n  }", at);
        String entry = json.substring(at, end < 0 ? json.length() : end);
        if (!entry.contains("\"type\": \"event\"")) {
            return false;
        }
        Check.that(entry.contains("\"name\": \"minecraft:") && !entry.contains("\"hexhaki:piece/"), event + ": only Minecraft's own sounds");
        return true;
    }

    /** One fruit's own sounds (tools/fruit_sounds.py): its events defined, subtitled and playing their clips, and each clip its own. */
    static void fruitSounds(String folder, String[][] events, int least) throws Exception {
        String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        String lang = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        for (String[] event : events) {
            int at = json.indexOf("\"" + event[0] + "\": {");
            Check.that(at >= 0 && lang.contains("\"subtitles.hexhaki." + event[0] + "\""), event[0] + ": defined, subtitled");
            String entry = json.substring(at, json.indexOf("\n  }", at));
            for (int i = 1; i < event.length; i++) {
                Check.that(entry.contains("\"hexhaki:piece/" + folder + "/" + event[i] + "\""), event[0] + ": plays " + event[i]);
            }
            Check.that(event.length > 1 || entry.contains("\"hexhaki:piece/owner/") || vanilla(json, event[0]), event[0] + ": plays its own clips, a shared one or Minecraft's");
        }
        ownSounds(folder, json, least);
    }

    /** One fruit's web sounds (sounds/piece/{folder}): as {@link #dragonSounds} checks them, at least {@code least} clips. */
    static void webSounds(String folder, String[][] events, int least) throws Exception {
        Path dir = Path.of("src/main/resources/assets/hexhaki/sounds/piece/" + folder);
        String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        String lang = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        String sources = Files.readString(dir.resolve("sources.txt"));
        Set<String> played = new HashSet<>();
        for (String[] event : events) {
            Check.that(json.contains("\"" + event[0] + "\": {"), event[0] + ": defined in sounds.json");
            Check.that(lang.contains("\"subtitles.hexhaki." + event[0] + "\""), event[0] + ": its subtitle");
            if (vanilla(json, event[0]) || owned(json, event[0])) {
                continue;
            }
            for (int i = 1; i < event.length; i++) {
                Check.that(json.contains("\"hexhaki:piece/" + folder + "/" + event[i] + "\""), event[0] + ": plays " + event[i]);
                played.add(event[i]);
            }
        }
        int files = 0;
        try (java.util.stream.Stream<Path> list = Files.list(dir)) {
            for (Path file : (Iterable<Path>) list::iterator) {
                String name = file.getFileName().toString();
                if (!name.endsWith(".ogg")) {
                    continue;
                }
                files++;
                // 3.9.6: or by another of our events (a fruit's own event may be Minecraft's now while its clip serves another)
                Check.that(played.contains(name.substring(0, name.length() - 4))
                    || json.contains("\"hexhaki:piece/" + folder + "/" + name.substring(0, name.length() - 4) + "\""), name + ": played by some event");
                Matcher credit = Pattern.compile("(?m)^" + Pattern.quote(name)
                    + ": \".+\" by \\S+, https://freesound\\.org/people/\\S+/sounds/\\d+/ \\(CC0 1\\.0\\)").matcher(sources);
                Check.that(credit.find(), name + ": credited in sources.txt (its title, author, page and CC0 licence)");
                byte[] data = Files.readAllBytes(file);
                int at = indexOf(data, "\u0001vorbis".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
                Check.that(data[0] == 'O' && data[1] == 'g' && data[2] == 'g' && data[3] == 'S' && at >= 0 && data[at + 11] == 1,
                    name + ": mono Ogg Vorbis");
            }
        }
        Check.that(files >= played.size(), "every " + folder + " clip is played (" + files + " clips)");
    }

    /**
     * 3.4.9: the original's own events given new recordings ({@code events}: the original's event, then its clips in sounds/piece/{folder}):
     * each overridden in sounds.json with only those clips, its subtitle kept; every clip in the folder played, credited and mono.
     */
    static void redone(String folder, String[][] events, int least) throws Exception {
        Path dir = Path.of("src/main/resources/assets/hexhaki/sounds/piece/" + folder);
        String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        String sources = Files.readString(dir.resolve("sources.txt"));
        Set<String> played = new HashSet<>();
        for (String[] event : events) {
            int at = json.indexOf("\"" + event[0] + "\": {");
            Check.that(at >= 0, event[0] + ": overridden in sounds.json");
            int end = json.indexOf("\n  }", at);
            String entry = json.substring(at, end);
            Check.that(entry.contains("\"subtitles.hexhaki." + event[0] + "\""), event[0] + ": its own subtitle kept");
            Check.that(!entry.contains("\"hexhaki:" + event[0] + "\""), event[0] + ": the original's recording no longer played");
            if (vanilla(json, event[0]) || owned(json, event[0])) {
                continue;
            }
            for (int i = 1; i < event.length; i++) {
                Check.that(entry.contains("\"hexhaki:piece/" + folder + "/" + event[i] + "\""), event[0] + ": plays " + event[i]);
                played.add(event[i]);
            }
        }
        int files = 0;
        try (java.util.stream.Stream<Path> list = Files.list(dir)) {
            for (Path file : (Iterable<Path>) list::iterator) {
                String name = file.getFileName().toString();
                if (!name.endsWith(".ogg")) {
                    continue;
                }
                files++;
                // 3.9.6: or by another of our events (a fruit's own event may be Minecraft's now while its clip serves another)
                Check.that(played.contains(name.substring(0, name.length() - 4))
                    || json.contains("\"hexhaki:piece/" + folder + "/" + name.substring(0, name.length() - 4) + "\""), name + ": played by some event");
                Matcher credit = Pattern.compile("(?m)^" + Pattern.quote(name)
                    + ": \".+\" by \\S+, https://freesound\\.org/people/\\S+/sounds/\\d+/ \\(CC0 1\\.0\\)").matcher(sources);
                Check.that(credit.find(), name + ": credited in sources.txt (its title, author, page and CC0 licence)");
                byte[] data = Files.readAllBytes(file);
                int at = indexOf(data, "\u0001vorbis".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
                Check.that(data[0] == 'O' && data[1] == 'g' && data[2] == 'g' && data[3] == 'S' && at >= 0 && data[at + 11] == 1,
                    name + ": mono Ogg Vorbis");
            }
        }
        Check.that(files >= played.size(), "every " + folder + " clip is played (" + files + " clips)");
    }

    static int indexOf(byte[] data, byte[] what) {
        outer:
        for (int i = 0; i + what.length <= data.length; i++) {
            for (int j = 0; j < what.length; j++) {
                if (data[i + j] != what[j]) {
                    continue outer;
                }
            }
            return i;
        }
        return -1;
    }
    /**
     * 2.5.4 (the owner: "if the sword is holstered the hand should be resting on the holster too ... the first persons are meant to
     * reflect exactly what the player is doing"): the first-person sheathed katana and the left hand on it (sword/HolsterView), seen by
     * the game's first-person hand camera (70 degrees top to bottom), on a 16:9 screen and a phone's 20:9: the guard and the pommel on
     * the screen, the handle rising up and right from the guard, the edge up, the fist closed round the handle's middle (a saber's
     * shorter than a katana's, its bow over the knuckles), the arm coming up from below the screen, everything sinking as the sword is taken up.
     */
    static void holster() {
        double[][] k = com.hexhaki.piece.sword.HolsterView.matrix(com.hexhaki.piece.sword.HolsterView.katana(0.0F, 0.0F));
        double[] guard = apply(k, 0, 0, 0);
        double[] pommel = apply(k, 0, -6.5 * Katana.SIZE / 16.0, 0); // 2.6.2: drawn Katana.SIZE times its mesh
        double[] edge = sub3(apply(k, -1.0 / 16.0, 0, 0), guard);
        for (double aspect : new double[] {16.0 / 9.0, 20.0 / 9.0}) {
            Check.that(onScreen(guard, aspect, 0.98) && onScreen(pommel, aspect, 0.9), "the guard and the pommel in view (" + aspect + ")");
        }
        double[] g = screen(guard);
        double[] p = screen(pommel);
        Check.that(p[0] > g[0] + 0.05 && p[1] > g[1] + 0.05, "the handle rises up and right from the guard");
        Check.that(g[0] < -0.2 && g[1] < -0.6, "the hilt at the bottom left");
        Check.that(edge[1] > 0.5 / 16.0, "the edge up, as a katana is worn");
        for (Katana katana : new Katana[] {Katana.CRIMSON_DAWN, Katana.DOCK_KATANA, Katana.GRYPHON, Katana.SOVEREIGNS_CUT, Katana.PATROL_SABER}) {
            for (boolean slim : new boolean[] {false, true}) {
                rests(katana, slim, guard, apply(k, 0, -(katana.category() == Katana.Category.SABER ? 5.4 : 6.3) * Katana.SIZE / 16.0, 0));
            }
        }
        double[] lowered = apply(com.hexhaki.piece.sword.HolsterView.matrix(com.hexhaki.piece.sword.HolsterView.katana(1.0F, 0.0F)), 0, 0, 0);
        Check.near(lowered[1], guard[1] - 0.6, 1e-6, "taken up, it rises from 0.6 below, as the game's hands");
    }

    /** The left hand on the sheathed {@code katana}, whose handle ends at {@code pommel}. */
    private static void rests(Katana katana, boolean slim, double[] guard, double[] pommel) {
        double[][] a = com.hexhaki.piece.sword.HolsterView.matrix(com.hexhaki.piece.sword.HolsterView.arm(katana, slim, 0.0F, 0.0F));
        // the game's renderLeftHand: the part moves to its pivot and sways -0.1 about z; the fist's centre and the shoulder in it
        double[][] part = com.hexhaki.piece.sword.HolsterView.mul(a, com.hexhaki.piece.sword.HolsterView.step(new float[] {0, 5.0F / 16,
            (slim ? 2.5F : 2.0F) / 16, 0}));
        part = com.hexhaki.piece.sword.HolsterView.mul(part, com.hexhaki.piece.sword.HolsterView.step(new float[] {3,
            (float) Math.toDegrees(-0.1)}));
        double[] fist = apply(part, (slim ? 0.5 : 1.0) / 16.0, 8.5 / 16.0, 0);
        double[] shoulder = apply(part, (slim ? 0.5 : 1.0) / 16.0, -2.0 / 16.0, 0);
        double off = distanceToSegment(fist, guard, pommel) * 16.0;
        Check.that(off < 0.3, "the handle goes through the fist (" + off + " px beside it, " + katana + ")");
        double along = dot3(sub3(fist, guard), sub3(pommel, guard)) / dot3(sub3(pommel, guard), sub3(pommel, guard));
        Check.that(along > 0.45 && along < 0.65, "at its middle, never on its end (" + along + ", " + katana + ")");
        double[] across = sub3(apply(part, (slim ? 0.5 : 1.0) / 16.0, 8.5 / 16.0, 1.0 / 16.0), fist);
        double[] line = sub3(pommel, guard);
        double turned = Math.abs(dot3(across, line)) / Math.sqrt(dot3(across, across) * dot3(line, line));
        Check.that(turned > 0.8, "from side to side of the fist, not along the forearm (" + turned + ")");
        Check.that(onScreen(fist, 16.0 / 9.0, 0.95), "the fist in view");
        Check.that(screen(shoulder)[1] < -1.0, "the arm comes up from below the screen");
    }

    /** A clip of the first person: what is seen of {@code katana} at a tick. */
    private interface Clip {
        com.hexhaki.piece.sword.DrawView.Pose at(Katana katana, boolean slim, float tick);
    }

    /** No arm's open end is ever seen, whatever the blade does, and the fist never leaves the handle for it. */
    static void wholeArms() {
        for (Katana katana : Katana.values()) {
            if (katana == Katana.NAPOLEON) {
                continue;
            }
            float draw = SwordAnims.duration(SwordAnims.DRAW, katana);
            float home = SwordAnims.duration(SwordAnims.SHEATHE, katana);
            int free = Math.max(0, BladePaths.drawTick(SwordAnims.name(SwordAnims.DRAW, katana)));
            int in = Math.max(0, BladePaths.sheathTick(SwordAnims.name(SwordAnims.SHEATHE, katana)));
            whole("held", katana, 0, (k, slim, t) -> com.hexhaki.piece.sword.DrawView.held(k, slim, 0.0F, t));
            whole("charge", katana, 60, (k, slim, t) -> com.hexhaki.piece.sword.DrawView.charge(k, slim, t, 0.0F, t));
            whole("iai held, drawn", katana, 60, (k, slim, t) -> SwingView.coil(k, t, null).pose(k, slim, 0.0F, t, SwingView.gleam(k, t)));
            coiled(katana);
            if (katana.carry() == Katana.Carry.BACK) {
                whole("draw", katana, draw, (k, slim, t) -> com.hexhaki.piece.sword.DrawView.backDraw(k, slim, t, free, 0.0F, t));
                whole("sheathing", katana, home, (k, slim, t) -> com.hexhaki.piece.sword.DrawView.backSheathe(k, slim, t, in, 0.0F, t));
                whole("draw into the charge", katana, 20, (k, slim, t) -> com.hexhaki.piece.sword.DrawView.backCharge(k, slim, t,
                    Math.max(0, BladePaths.drawTick(SwordAnims.name(SwordAnims.CHARGE_DRAW, k))), 0.0F, t));
            } else {
                whole("rest", katana, 0, (k, slim, t) -> com.hexhaki.piece.sword.DrawView.holster(k, slim, 0.0F, t));
                whole("draw", katana, draw, (k, slim, t) -> com.hexhaki.piece.sword.DrawView.draw(k, slim, t, draw, free, 0.0F, t));
                whole("sheathing", katana, home, (k, slim, t) -> com.hexhaki.piece.sword.DrawView.sheathe(k, slim, t, home, in, 0.0F, t));
                whole("draw into the charge", katana, 20, (k, slim, t) -> com.hexhaki.piece.sword.DrawView.chargeDraw(k, slim, t, 0.0F, t));
            }
            for (int anim = 0; anim < 64; anim++) {
                int swing = anim;
                if (SwingView.shows(anim)) {
                    whole("swing " + anim, katana, Math.max(1, SwordAnims.duration(anim, katana)), (k, slim, t) -> SwingView.at(k, swing, t,
                        SwingView.held(k), false).pose(k, slim, 0.0F, t));
                }
            }
        }
    }

    private static void whole(String clip, Katana katana, float length, Clip seen) {
        for (boolean slim : new boolean[] {false, true}) {
            for (float t = 0.0F; t <= length; t += 0.5F) {
                com.hexhaki.piece.sword.DrawView.Pose pose = seen.at(katana, slim, t);
                for (boolean right : new boolean[] {true, false}) {
                    float[][] steps = pose == null ? null : right ? pose.right() : pose.left();
                    if (steps == null) {
                        continue;
                    }
                    String what = clip + " of " + katana + " at " + t + (right ? ", the right arm" : ", the left arm") + (slim ? " (slim)" : "");
                    int way = right ? -1 : 1;
                    double[][] arm = com.hexhaki.piece.sword.HolsterView.matrix(steps);
                    arm = com.hexhaki.piece.sword.HolsterView.mul(arm, com.hexhaki.piece.sword.HolsterView.step(new float[] {0, way * 5.0F / 16, (slim ? 2.5F : 2.0F) / 16, 0}));
                    arm = com.hexhaki.piece.sword.HolsterView.mul(arm, com.hexhaki.piece.sword.HolsterView.step(new float[] {3, (float) Math.toDegrees(-way * 0.1)}));
                    double middle = way * (slim ? 0.5 : 1.0);
                    double[] fist = apply(arm, middle / 16.0, 8.5 / 16.0, 0);
                    Check.near(Math.sqrt(dot3(sub3(fist, new double[] {steps[0][1], steps[0][2], steps[0][3]}), sub3(fist, new double[] {steps[0][1], steps[0][2], steps[0][3]}))),
                        0.0, 1e-4, "the fist stays where it holds (" + what + ")");
                    double half = slim ? 1.5 : 2.0;
                    // (out of the view: all of it past one edge; what is behind the eye is never drawn)
                    int[] past = new int[4];
                    int behind = 0;
                    for (int corner = 0; corner < 4; corner++) {
                        double[] end = apply(arm, (middle + ((corner & 1) == 0 ? -half : half)) / 16.0, -2.0 / 16.0, (corner < 2 ? -2.0 : 2.0) / 16.0);
                        if (end[2] > -0.05) {
                            behind++;
                            continue;
                        }
                        double[] at = screen(end);
                        past[0] += at[0] > 21.0 / 9.0 ? 1 : 0;
                        past[1] += at[0] < -21.0 / 9.0 ? 1 : 0;
                        past[2] += at[1] > 1.0 ? 1 : 0;
                        past[3] += at[1] < -1.0 ? 1 : 0;
                    }
                    Check.that(Arrays.stream(past).max().getAsInt() + behind == 4, "the open end of an arm is never seen (" + what + ")");
                }
            }
        }
    }

    static double[] apply(double[][] m, double x, double y, double z) {
        return new double[] {m[0][0] * x + m[0][1] * y + m[0][2] * z + m[0][3], m[1][0] * x + m[1][1] * y + m[1][2] * z + m[1][3],
            m[2][0] * x + m[2][1] * y + m[2][2] * z + m[2][3]};
    }

    /** Where a view point lands, the screen's half height 1 (the first-person hand's 70 degrees), x the same scale. */
    static double[] screen(double[] v) {
        double f = 1.0 / Math.tan(Math.toRadians(35.0));
        return new double[] {f * v[0] / -v[2], f * v[1] / -v[2]};
    }

    static boolean onScreen(double[] v, double aspect, double margin) {
        double[] s = screen(v);
        return v[2] < 0 && Math.abs(s[0]) < aspect * margin && Math.abs(s[1]) < margin;
    }

    static double[] sub3(double[] a, double[] b) {
        return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    static double dot3(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    static double distanceToSegment(double[] p, double[] a, double[] b) {
        double[] ab = sub3(b, a);
        double t = Math.max(0, Math.min(1, dot3(sub3(p, a), ab) / dot3(ab, ab)));
        double[] c = {a[0] + ab[0] * t, a[1] + ab[1] * t, a[2] + ab[2] * t};
        double[] d = sub3(p, c);
        return Math.sqrt(dot3(d, d));
    }
    /**
     * 2.5.6 (the owner: "the pull out animation needs to be really gorgeous to look at, sheath and unsheath both", first person):
     * sword/DrawView: the draw starts exactly where the sheathed view rests and ends exactly where the drawn blade is held, the
     * sheathing the other way round; nothing jumps between frames (a quarter of a tick); the right fist stays on the handle while it
     * holds it; everything stays in front of the eye; the blade is clear of the saya by the tick the server lets it cut and home by the
     * tick it counts it sheathed. Every hip blade, wide and slim arms.
     */
    static void drawView() {
        drawSmooth();
        bladeCoat();
        for (Katana katana : new Katana[] {Katana.CRIMSON_DAWN, Katana.GRYPHON}) {
            for (boolean slim : new boolean[] {false, true}) {
                float drawLength = com.hexhaki.piece.sword.SwordAnims.duration(com.hexhaki.piece.sword.SwordAnims.DRAW, katana);
                float sheatheLength = com.hexhaki.piece.sword.SwordAnims.duration(com.hexhaki.piece.sword.SwordAnims.SHEATHE, katana);
                com.hexhaki.piece.sword.DrawView.Pose rest = com.hexhaki.piece.sword.DrawView.holster(katana, slim, 0.0F, 0.0F);
                com.hexhaki.piece.sword.DrawView.Pose held = com.hexhaki.piece.sword.DrawView.held(katana, slim, 0.0F, 0.0F);
                String drawName = com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.DRAW, katana);
                String sheatheName = com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.SHEATHE, katana);
                int drawTick = BladePaths.drawTick(drawName);
                int sheathTick = BladePaths.sheathTick(sheatheName);
                Check.that(drawTick > 0 && drawTick < drawLength && sheathTick > 0 && sheathTick < sheatheLength, "the server's draw and sheath ticks");
                com.hexhaki.piece.sword.DrawView.Pose first = com.hexhaki.piece.sword.DrawView.draw(katana, slim, 0.0F, drawLength, drawTick, 0.0F, 0.0F);
                com.hexhaki.piece.sword.DrawView.Pose last = com.hexhaki.piece.sword.DrawView.draw(katana, slim, drawLength, drawLength, drawTick, 0.0F, 0.0F);
                Check.that(same(first.blade(), rest.blade()) && same(first.left(), rest.left()), "the draw starts at rest");
                Check.that(same(last.blade(), held.blade()) && same(last.right(), held.right()), "the draw ends where the blade is held");
                com.hexhaki.piece.sword.DrawView.Pose s0 = com.hexhaki.piece.sword.DrawView.sheathe(katana, slim, 0.0F, sheatheLength, sheathTick, 0.0F, 0.0F);
                com.hexhaki.piece.sword.DrawView.Pose s1 = com.hexhaki.piece.sword.DrawView.sheathe(katana, slim, sheatheLength, sheatheLength, sheathTick, 0.0F, 0.0F);
                Check.that(same(s0.blade(), held.blade()) && same(s0.right(), held.right()), "the sheathing starts where the blade is held");
                Check.that(same(s1.blade(), rest.blade()) && same(s1.left(), rest.left()), "the sheathing ends at rest");
                double[] mouth = origin(rest.blade());
                for (int phase = 0; phase < 2; phase++) {
                    float length = phase == 0 ? drawLength : sheatheLength;
                    double[] lastGuard = null;
                    double[] lastTip = null;
                    double[] lastFist = null;
                    for (float t = 0.0F; t <= length + 1e-4; t += 0.25F) {
                        com.hexhaki.piece.sword.DrawView.Pose p = phase == 0
                            ? com.hexhaki.piece.sword.DrawView.draw(katana, slim, t, length, drawTick, 0.0F, 0.0F)
                            : com.hexhaki.piece.sword.DrawView.sheathe(katana, slim, t, length, sheathTick, 0.0F, 0.0F);
                        double[][] m = com.hexhaki.piece.sword.HolsterView.matrix(p.blade());
                        double[] guard = apply(m, 0, 0, 0);
                        double[] tip = apply(m, 0, katana.tip() * katana.size() / 16.0, 0);
                        double[] grip = apply(m, 0, (katana == Katana.GRYPHON ? -2.9 : -3.5) * katana.size() / 16.0, 0); // the middle of the handle
                        Check.that(guard[2] < -0.3 && tip[2] < -0.05, "in front of the eye (" + katana + " t" + t + ")");
                        if (lastGuard != null) {
                            Check.that(distance(guard, lastGuard) < 0.4 && distance(tip, lastTip) < 1.0, "no jump at t" + t + " (" + katana + ")");
                        }
                        if (p.right() != null) {
                            double[] fist = origin(p.right());
                            boolean holding = phase == 0 ? t * 19.5F / drawTick >= 6.0F : t < sheathTick;
                            if (holding) {
                                Check.that(distance(fist, grip) < 1e-4, "the right fist on the handle at t" + t);
                            }
                            if (lastFist != null) {
                                Check.that(distance(fist, lastFist) < 0.4, "the right hand never jumps (t" + t + ")");
                            }
                            lastFist = fist;
                        }
                        if (phase == 0 && Math.abs(t - drawTick) < 1e-4) {
                            // the point at the saya's mouth (where the mouth is now: the left hand draws the saya back) on the very tick
                            // the server lets the blade cut
                            // (measured along the blade's straight line: Gryphon's saber curves hard, its real point a few px off it)
                            Check.that(distance(tip, origin(p.saya())) < (katana == Katana.GRYPHON ? 0.26 : 0.12),
                                "the point leaves the mouth on the server's draw tick ("
                                + katana + ", " + distance(tip, origin(p.saya())) + ")");
                        }
                        if (phase == 1 && sheathTick >= 0 && t >= sheathTick) {
                            Check.that(distance(guard, mouth) < 0.02, "home when the server counts it sheathed (t" + t + ")");
                        }
                        lastGuard = guard;
                        lastTip = tip;
                    }
                }
            }
        }
    }

    /**
     * 2.6.1 (the owner, on 2.6.0's first-person draw: "wtf is this sequence", the blade up, then right with the handle out of the fist's
     * left, then up again within a tick and a half; then "as smooth as possible without buggy frames"): every blade, every quarter tick
     * of the draw and the sheathing:
     * <ul>
     *   <li>the blade never points at (or away from) the eye: at least two fifths of it across the view (2.6.0 shrank it to a stub);</li>
     *   <li>it never turns more than 26 degrees in a quarter tick, nor does the right fist (2.6.0's fist spun 85 degrees in one as the
     *       held blade came to lie along the forearm);</li>
     *   <li>once the point leaves the mouth the draw's blade turns one way only (clockwise in the view, the point rising) to the held
     *       blade, and the sheathing's snap one way only (counterclockwise) down to the left: no back and forth.</li>
     * </ul>
     */
    static void drawSmooth() {
        for (Katana katana : Katana.values()) {
            if (katana.carry() == Katana.Carry.BACK) {
                continue; // Yoru: its own moves over the shoulder (checked below)
            }
            float drawLength = com.hexhaki.piece.sword.SwordAnims.duration(com.hexhaki.piece.sword.SwordAnims.DRAW, katana);
            float sheatheLength = com.hexhaki.piece.sword.SwordAnims.duration(com.hexhaki.piece.sword.SwordAnims.SHEATHE, katana);
            int drawTick = BladePaths.drawTick(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.DRAW, katana));
            int sheathTick = BladePaths.sheathTick(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.SHEATHE, katana));
            for (int phase = 0; phase < 2; phase++) {
                float length = phase == 0 ? drawLength : sheatheLength;
                double[][] lastBlade = null;
                double[][] lastRight = null;
                double lastAngle = Double.NaN;
                for (float t = 0.0F; t <= length + 1e-4; t += 0.25F) {
                    com.hexhaki.piece.sword.DrawView.Pose p = phase == 0
                        ? com.hexhaki.piece.sword.DrawView.draw(katana, false, t, length, drawTick, 0.0F, 0.0F)
                        : com.hexhaki.piece.sword.DrawView.sheathe(katana, false, t, length, sheathTick, 0.0F, 0.0F);
                    String at = (phase == 0 ? "draw" : "sheathe") + " t" + t + " (" + katana + ")";
                    double[][] m = com.hexhaki.piece.sword.HolsterView.matrix(p.blade());
                    double[] way = {m[0][1], m[1][1], m[2][1]};
                    double across = Math.hypot(way[0], way[1]) / Math.sqrt(dot3(way, way));
                    Check.that(across >= 0.4, "the blade never points at the eye: " + at + " (" + across + ")");
                    double angle = Math.toDegrees(Math.atan2(way[1], way[0]));
                    if (lastBlade != null) {
                        Check.that(turn(m, lastBlade) <= 26.0, "the blade turns at most 26 degrees a quarter tick: " + at + " (" + turn(m, lastBlade) + ")");
                        double step = angle - lastAngle;
                        step = step > 180 ? step - 360 : step < -180 ? step + 360 : step;
                        if (phase == 0 && t > drawTick + 0.25F) {
                            Check.that(step <= 0.5, "the drawn blade's point rises one way only: " + at + " (" + step + " degrees)");
                        }
                        if (phase == 1 && t * 21.0F / sheathTick <= 4.0F) {
                            Check.that(step >= -0.5, "the sheathing's snap goes one way only: " + at + " (" + step + " degrees)");
                        }
                    }
                    if (p.right() != null) {
                        double[][] r = com.hexhaki.piece.sword.HolsterView.matrix(p.right());
                        if (lastRight != null) {
                            Check.that(turn(r, lastRight) <= 34.0, "the right fist never spins: " + at + " (" + turn(r, lastRight) + ")");
                        }
                        lastRight = r;
                    } else {
                        lastRight = null;
                    }
                    lastBlade = m;
                    lastAngle = angle;
                }
            }
        }
        // 2.6.1: the right click's charge (from the held blade, and drawn from the saya), every blade: the same limits, and it starts
        // where the blade is held (from the held blade) or at rest (from the saya)
        for (Katana katana : Katana.values()) {
            boolean back = katana.carry() == Katana.Carry.BACK;
            int free = Math.max(0, BladePaths.drawTick(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.CHARGE_DRAW, katana)));
            if (back) {
                // off the back into the very hold it is kept in, and from that hold back onto it
                Check.that(same(com.hexhaki.piece.sword.DrawView.backDraw(katana, false, 40.0F, 12.0F, 0.0F, 0.0F).blade(),
                    com.hexhaki.piece.sword.DrawView.held(katana, false, 0.0F, 0.0F).blade())
                    && same(com.hexhaki.piece.sword.DrawView.backSheathe(katana, false, 0.0F, 22.0F, 0.0F, 0.0F).blade(),
                    com.hexhaki.piece.sword.DrawView.held(katana, false, 0.0F, 0.0F).blade()), "drawn into its hold, and put away from it (" + katana + ")");
            }
            Check.that(same(com.hexhaki.piece.sword.DrawView.charge(katana, false, 0.0F, 0.0F, 0.0F).blade(),
                com.hexhaki.piece.sword.DrawView.held(katana, false, 0.0F, 0.0F).blade()), "the charge starts where the blade is held (" + katana + ")");
            if (!back) {
                Check.that(same(com.hexhaki.piece.sword.DrawView.chargeDraw(katana, false, 0.0F, 0.0F, 0.0F).blade(),
                    com.hexhaki.piece.sword.DrawView.holster(katana, false, 0.0F, 0.0F).blade()), "the charge from the saya starts at rest (" + katana + ")");
            }
            for (int from = 0; from < 2; from++) {
                double[][] lastBlade = null;
                double[][] lastRight = null;
                for (float t = 0.0F; t <= 60.0F; t += 0.25F) {
                    com.hexhaki.piece.sword.DrawView.Pose p = from == 0 ? com.hexhaki.piece.sword.DrawView.charge(katana, false, t, 0.0F, 0.0F)
                        : back ? com.hexhaki.piece.sword.DrawView.backCharge(katana, false, t, free, 0.0F, 0.0F)
                        : com.hexhaki.piece.sword.DrawView.chargeDraw(katana, false, t, 0.0F, 0.0F);
                    if (p.blade() == null) {
                        lastBlade = null;
                        lastRight = null;
                        continue;
                    }
                    String at = (from == 0 ? "charge" : "charge from the saya") + " t" + t + " (" + katana + ")";
                    double[][] m = com.hexhaki.piece.sword.HolsterView.matrix(p.blade());
                    double[] way = {m[0][1], m[1][1], m[2][1]};
                    Check.that(Math.hypot(way[0], way[1]) / Math.sqrt(dot3(way, way)) >= 0.5, "the blade never points at the eye: " + at);
                    if (lastBlade != null) {
                        Check.that(turn(m, lastBlade) <= 26.0, "the blade turns at most 26 degrees a quarter tick: " + at + " (" + turn(m, lastBlade) + ")");
                    }
                    if (p.right() != null) {
                        double[][] r = com.hexhaki.piece.sword.HolsterView.matrix(p.right());
                        if (lastRight != null) {
                            Check.that(turn(r, lastRight) <= 34.0, "the right fist never spins: " + at + " (" + turn(r, lastRight) + ")");
                        }
                        lastRight = r;
                    }
                    lastBlade = m;
                }
            }
        }
        // Yoru, over the shoulder: the same limits on its turn
        Katana yoru = java.util.Arrays.stream(Katana.values()).filter(k -> k.carry() == Katana.Carry.BACK).findFirst().orElse(null);
        if (yoru != null) {
            int free = Math.max(0, BladePaths.drawTick(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.DRAW, yoru)));
            double[][] last = null;
            for (float t = free; t <= free + 8; t += 0.25F) {
                double[][] m = com.hexhaki.piece.sword.HolsterView.matrix(com.hexhaki.piece.sword.DrawView.backDraw(yoru, false, t, free, 0.0F, 0.0F).blade());
                if (last != null) {
                    Check.that(turn(m, last) <= 26.0, "Yoru turns at most 26 degrees a quarter tick (t" + t + ": " + turn(m, last) + ")");
                }
                last = m;
            }
        }
    }

    /**
     * 2.6.1 (the owner: "Haki coating is ONLY on the blade of the swords, never on the handle or saya", "progressive not instant (like
     * the arms slowly turning black)"): the blade's coat waits for the fist, runs up from the guard to the point over about a second,
     * a point of the steel at a time, and draws back from the point.
     */
    static void bladeCoat() {
        Check.near(com.hexhaki.piece.sword.BladeCoat.progress(true, 0L, 0.0F), 0.0, 1e-6, "not at once");
        Check.near(com.hexhaki.piece.sword.BladeCoat.progress(true, com.hexhaki.piece.sword.BladeCoat.DELAY_NANOS, 0.0F), 0.0, 1e-6,
            "the fist first: the blade waits");
        Check.near(com.hexhaki.piece.sword.BladeCoat.progress(true, com.hexhaki.piece.sword.BladeCoat.DELAY_NANOS
            + com.hexhaki.piece.sword.BladeCoat.ON_NANOS, 0.0F), 1.0, 1e-6, "all black after the delay and its run");
        Check.that(com.hexhaki.piece.sword.BladeCoat.progress(true, 0L, 0.4F) > 0.39F, "turned round part way: no new wait");
        Check.near(com.hexhaki.piece.sword.BladeCoat.progress(false, com.hexhaki.piece.sword.BladeCoat.OFF_NANOS, 1.0F), 0.0, 1e-6,
            "off: drawn back within its time");
        float last = -1;
        for (long ms = 0; ms <= 1600; ms += 50) {
            float p = com.hexhaki.piece.sword.BladeCoat.progress(true, ms * 1_000_000L, 0.0F);
            Check.that(p >= last, "the coat only spreads while on (" + ms + " ms)");
            last = p;
        }
        int blackGuard = 0;
        int blackPoint = 0;
        for (int seed = 0; seed < 400; seed++) {
            Check.near(com.hexhaki.piece.sword.BladeCoat.at(0.5F, seed, 0.0F), 0.0, 1e-6, "bare at 0");
            Check.near(com.hexhaki.piece.sword.BladeCoat.at(0.5F, seed, 1.0F), 1.0, 1e-6, "black at 1");
            float before = 0;
            for (float p = 0; p <= 1.0001F; p += 0.02F) {
                float at = com.hexhaki.piece.sword.BladeCoat.at(0.3F, seed, p);
                Check.that(at >= before - 1e-6, "a point of the steel only darkens as the coat spreads");
                before = at;
            }
            blackGuard += com.hexhaki.piece.sword.BladeCoat.at(0.05F, seed, 0.45F) > 0.99F ? 1 : 0;
            blackPoint += com.hexhaki.piece.sword.BladeCoat.at(0.95F, seed, 0.45F) > 0.01F ? 1 : 0;
        }
        Check.that(blackGuard == 400 && blackPoint == 0, "half way: black at the guard, bare at the point (" + blackGuard + ", " + blackPoint + ")");
        // out of step: the same height turns at different moments, point by point
        java.util.Set<Integer> moments = new java.util.HashSet<>();
        for (int seed = 0; seed < 50; seed++) {
            moments.add(Math.round(com.hexhaki.piece.sword.BladeCoat.reveal(0.5F, seed) * 100));
        }
        Check.that(moments.size() > 5, "the front is ragged, not a line (" + moments.size() + " moments)");
    }

    /** The angle (degrees) between two frames' turns (their 3x3 parts, columns scaled out). */
    static double turn(double[][] a, double[][] b) {
        double[][] na = new double[3][3];
        double[][] nb = new double[3][3];
        for (int j = 0; j < 3; j++) {
            double la = Math.sqrt(a[0][j] * a[0][j] + a[1][j] * a[1][j] + a[2][j] * a[2][j]);
            double lb = Math.sqrt(b[0][j] * b[0][j] + b[1][j] * b[1][j] + b[2][j] * b[2][j]);
            for (int i = 0; i < 3; i++) {
                na[i][j] = a[i][j] / la;
                nb[i][j] = b[i][j] / lb;
            }
        }
        double trace = 0;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                trace += na[i][j] * nb[i][j];
            }
        }
        return Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, (trace - 1.0) / 2.0))));
    }

    static boolean same(float[][] a, float[][] b) {
        if (a == null || b == null) {
            return a == b;
        }
        double[][] ma = com.hexhaki.piece.sword.HolsterView.matrix(a);
        double[][] mb = com.hexhaki.piece.sword.HolsterView.matrix(b);
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 4; j++) {
                if (Math.abs(ma[i][j] - mb[i][j]) > 2e-3) {
                    return false;
                }
            }
        }
        return true;
    }

    static double[] origin(float[][] steps) {
        return new double[] {steps[0][1], steps[0][2], steps[0][3]};
    }

    static double distance(double[] a, double[] b) {
        double[] d = sub3(a, b);
        return Math.sqrt(dot3(d, d));
    }

    /** 3.8.6: every katana a Katana, Gryphon the Saber, Yoru the Yoru; the tooltip says so. */
    static void categories() {
        for (com.hexhaki.piece.sword.Katana k : com.hexhaki.piece.sword.Katana.values()) {
            com.hexhaki.piece.sword.Katana.Category c = k.category();
            if (k == com.hexhaki.piece.sword.Katana.GRYPHON) {
                Check.that(c == com.hexhaki.piece.sword.Katana.Category.SABER, "Gryphon is a Saber");
            } else if (k == Katana.SOVEREIGNS_CUT || k == Katana.SCARLET_CORSAIR || k == Katana.LEVIATHAN || k == Katana.HEAVENS_COMPASS) {
                Check.that(c == Katana.Category.SABER && k.legend(), k + " uses saber cuts");
            } else if (k.patrol()) {
                Check.that(!k.rare() && (k.patrolMace() == (c == Katana.Category.MACE))
                    && k.stays() == k.patrolMace(), k + " has the correct carry and draw");
            } else if (k == com.hexhaki.piece.sword.Katana.YORU) {
                Check.that(c == com.hexhaki.piece.sword.Katana.Category.YORU, "Yoru is the Yoru");
            } else if (k == com.hexhaki.piece.sword.Katana.NAPOLEON) {
                Check.that(c == com.hexhaki.piece.sword.Katana.Category.MACE, "Napoleon's blade is a Kanabo");
            } else if (k == com.hexhaki.piece.sword.Katana.IRON_MACE) {
                Check.that(c == com.hexhaki.piece.sword.Katana.Category.MACE && k.carry() == com.hexhaki.piece.sword.Katana.Carry.BACK,
                    "the Iron Mace is a Mace, worn on the back");
            } else if (k == com.hexhaki.piece.sword.Katana.MURAKUMOGIRI) {
                Check.that(c == com.hexhaki.piece.sword.Katana.Category.NAGINATA && k.carry() == com.hexhaki.piece.sword.Katana.Carry.BACK,
                    "Murakumogiri is a Naginata, worn on the back");
            } else {
                Check.that(c == com.hexhaki.piece.sword.Katana.Category.KATANA, k + " is a Katana");
            }
            Check.that(k.kindLine().startsWith(k.patrolMace() ? "Mace" : c.label), k + "'s tooltip leads with its category");
        }
        // a saber plays its own cuts and guard, a fencer's; its draw and its sheathing are the katanas'
        com.hexhaki.piece.sword.Katana g = com.hexhaki.piece.sword.Katana.GRYPHON;
        int saber = 0;
        for (com.hexhaki.piece.sword.SwordMove move : com.hexhaki.piece.sword.SwordMove.values()) {
            int anim = com.hexhaki.piece.sword.SwordAnims.MOVES + move.ordinal();
            String name = com.hexhaki.piece.sword.SwordAnims.name(anim, g);
            String plain = com.hexhaki.piece.sword.SwordAnims.name(anim, com.hexhaki.piece.sword.Katana.CRIMSON_DAWN);
            Check.that(plain == null || !plain.endsWith("_saber"), "a katana never plays a Saber's cut");
            if (name != null && name.endsWith("_saber")) {
                saber++;
                Check.that(BladePaths.of(name) != null, name + " has its blade's path (the server sweeps it)");
                String base = name.substring(0, name.length() - "_saber".length());
                Check.that(BladePaths.drawTick(name) == BladePaths.drawTick(base)
                    && BladePaths.of(name).length == BladePaths.of(base).length,
                    name + " keeps the katanas' timing");
            }
        }
        Check.that(saber >= 8, "the Saber plays its own cuts (" + saber + ")");
        Check.that("sword_guard_saber".equals(SwordAnims.name(SwordAnims.GUARD, g)) && "sword_idle_saber".equals(SwordAnims.idle(g)), "a saber's own guard and rest");
        for (int anim : new int[] {com.hexhaki.piece.sword.SwordAnims.DRAW, com.hexhaki.piece.sword.SwordAnims.SHEATHE}) {
            String name = com.hexhaki.piece.sword.SwordAnims.name(anim, g);
            Check.that(name == null || !name.endsWith("_saber"), "a saber's draw and sheathing are the katanas'");
        }
    }

    /** The named edges: one to every legendary and mythical blade but Napoleon, none to any other; short, fair between players, and never damage. */
    static void namedEdges() throws Exception {
        Set<String> labels = new HashSet<>();
        int found = 0;
        for (Katana k : Katana.values()) {
            NamedEdge edge = NamedEdge.of(k);
            boolean finest = k.rank() >= com.hexhaki.piece.sword.BladeGlint.LEGENDARY && k != Katana.NAPOLEON;
            Check.that(finest == (edge != null), k + (finest ? " has no named edge" : " has one it should not have"));
            if (edge == null) {
                continue;
            }
            found++;
            Check.that(labels.add(edge.label), edge.label + " is one blade's alone");
            Check.that(edge.text.length() > 30 && edge.text.length() < 130 && edge.text.endsWith("."), edge.label + ": one sentence or two of what it does");
            for (NamedEdge.Met met : NamedEdge.Met.values()) {
                if (!edge.deed.own()) {
                    Check.that(edge.ticks(met) <= 100 && edge.ticks(met) * 1.0 < NamedEdge.SAFE, edge.label + ": over long before the next can take the same one");
                }
            }
            Check.that(edge.slows(NamedEdge.Met.PLAYER) <= 1 && (edge.slows(NamedEdge.Met.PLAYER) < 0 || edge.ticks(NamedEdge.Met.PLAYER) <= 40),
                edge.label + ": a player is slowed for two seconds at most and always walks");
            Check.that(edge.moves(NamedEdge.Met.BOSS) == 0.0 && edge.slows(NamedEdge.Met.BOSS) <= 0, edge.label + ": a boss is neither moved nor held");
            Check.that(edge.moves(NamedEdge.Met.PLAYER) <= 0.5 && edge.moves(NamedEdge.Met.PLAYER) <= edge.moves(NamedEdge.Met.ANYBODY), edge.label + ": a player is moved gently");
            boolean blinds = edge.deed == NamedEdge.Deed.DARK || edge.deed == NamedEdge.Deed.DAZZLE;
            Check.that(!blinds || edge.ticks(NamedEdge.Met.PLAYER) <= 30, edge.label + ": a player sees again within a second and a half");
            String sounds = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
            Check.that(sounds.contains("\"" + edge.heard().sound() + "\""), edge.label + " is heard by a sound of the jar: " + edge.heard().sound());
        }
        Check.that(found == NamedEdge.values().length && found == 19, "19 named edges, one to a blade: " + found);
        Check.that(NamedEdge.SAFE > NamedEdge.REST, "two wielders cannot keep one player in them by turns");
        String server = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/NamedEdges.java"));
        Check.that(!server.contains("m_6469_") && !server.contains("m_21153_") && !server.contains("m_7911_"), "a named edge never does damage of its own");
        Check.that(server.contains("FruitUtil.foe(player, e)"), "and those beside its target are thrown only when they are foes");
        String sword = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/SwordServer.java"));
        int hurt = sword.indexOf("if (!target.m_6469_(source, damage)) {");
        Check.that(hurt > 0 && sword.indexOf("NamedEdges.landed(wielder, maceState.katana") > hurt, "it follows a cut that has hurt, never one that was stopped");
        Check.that(sword.contains("NamedEdges.landed(player, state.katana, body, flat)"), "the Kanabo's Thunder Bagua sets its own free");
        Check.that(Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/HakiSlashes.java")).contains("NamedEdges.landed(wielder, slash.named"), "and so does a flying slash");
    }

    /** How the named edges look: finite, near whoever they stand round, gone at their end, nothing lying on the eye of the one inside, no great number of faces. */
    static void namedArt() {
        for (NamedEdge edge : NamedEdge.values()) {
            int[] most = new int[1];
            for (double[] size : new double[][] {{0.3, 1.8}, {1.6, 4.5}}) {
                boolean seen = false;
                for (double age = 0.0; age < NamedEdge.SEEN + 3.0; age += 0.5) {
                    int[] n = new int[1];
                    final double[] far = new double[1];
                    final boolean[] bad = new boolean[1];
                    NamedArt.draw((xyz, argb) -> {
                        n[0]++;
                        for (int i = 0; i < 12; i += 3) {
                            double x = xyz[i] - 3.0;
                            double y = xyz[i + 1] + 1.6;
                            double z = xyz[i + 2] - 5.0;
                            bad[0] |= !Double.isFinite(x + y + z);
                            far[0] = Math.max(far[0], Math.sqrt(x * x + y * y + z * z));
                        }
                    }, edge, new NamedArt.Body(3.0, -1.6, 5.0, size[0], size[1], 0.6, 0.8), age, 99);
                    Check.that(!bad[0], edge.label + " is drawn with real numbers at " + age);
                    Check.that(far[0] < 3.6 + 2.6 * size[1] + 2.0 * size[0], edge.label + " stays round the one it is for: " + far[0]);
                    Check.that(age < NamedEdge.SEEN || n[0] == 0, edge.label + " is gone at its end");
                    most[0] = Math.max(most[0], n[0]);
                    seen |= n[0] > 40;
                }
                Check.that(seen, edge.label + " is seen");
            }
            Check.that(most[0] < 14000, edge.label + " costs " + most[0] + " faces");
            // from inside, by the eye of whoever it stands round
            for (double age = 0.5; age < NamedEdge.SEEN; age += 1.0) {
                final double[] near = {9.0};
                NamedArt.draw((xyz, argb) -> {
                    for (int i = 0; i < 12; i += 3) {
                        near[0] = Math.min(near[0], Math.sqrt(xyz[i] * xyz[i] + xyz[i + 1] * xyz[i + 1] + xyz[i + 2] * xyz[i + 2]));
                    }
                }, edge, new NamedArt.Body(0.0, -1.62, 0.0, 0.3, 1.8, 0.0, 1.0), age, 5);
                Check.that(near[0] >= 0.94, edge.label + " leaves the eye inside it clear: " + near[0]);
            }
        }
    }
}
