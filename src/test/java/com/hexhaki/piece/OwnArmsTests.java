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

import com.hexhaki.piece.style.OwnArms;
import com.hexhaki.piece.sword.DrawView;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * The two fruits whose arms are the weapon, through one's own eyes (style/OwnArms): every clip of theirs moves both arms; a move starts from the
 * game's hand and ends in it; between two ticks no arm jumps; an arm's cut-off end is never on the screen; a hand never lies on the eye; every
 * blow of a fist lands on the crosshair and every cut crosses a good part of the view.
 */
public final class OwnArmsTests {
    private OwnArmsTests() {
    }

    private static final Path CLIPS = Path.of("src/main/resources/assets/hexhaki/player_animation");
    /** Taken up from another clip, or held until another is played: not from rest, or not to it. */
    private static final TreeSet<String> TAKEN = new TreeSet<>(List.of("magu_release", "magu_release_l", "magu_meigo", "magu_sky_end", "magu_rise", "supa_release", "supa_drill_end",
        "supa_break_end", "supa_daisy_cut", "supa_daisy_back", "yami_quake_jab", "yami_quake_blow", "yami_quake_rend",
        "yami_quake_brace", "yami_quake_sky_jab", "yami_quake_sky_blow", "yami_quake_sky_down", "yami_quake_sky_rend", "yami_quake_tear",
        "yami_quake_sky_tear"));
    /** Seen from outside alone: one's own hand stays the game's. */
    private static final List<String> OUTSIDE = List.of("yami_quake_ruin", "yami_quake_end", "yami_quake_drift", "yami_quake_shown", "yami_quake_idle", "yami_quake_borne", "yami_quake_land", "yami_quake_sky_ruin");

    public static void main(String[] args) throws Exception {
        List<String> clips = new ArrayList<>();
        try (var files = Files.list(CLIPS)) {
            files.map(f -> f.getFileName().toString().replace(".json", "")).filter(n -> n.startsWith("supa_") || n.startsWith("magu_") || n.startsWith("yami_quake_") && !OUTSIDE.contains(n)).sorted().forEach(clips::add);
        }
        Check.that(clips.size() >= 35, "the clips of the fruits (" + clips.size() + ")");
        for (String clip : clips) {
            Check.that(OwnArms.track(clip) != null, clip + ": both arms move with it in the first person");
            whole(clip, length(clip));
        }
        blows();
        cuts();
        drawn();
        for (String clip : OUTSIDE) {
            Check.that(OwnArms.track(clip) == null, clip + ": the game's own hand in the first person");
        }
        for (String clip : new String[] {"yami_quake_charge", "yami_quake_wind", "yami_quake_brace", "yami_quake_sky_charge", "yami_quake_sky_wind", "yami_quake_seize",
            "yami_quake_sky_seize"}) { // one hand in the view: the one with the quake
            OwnArms.Seen seen = OwnArms.at(clip, 20.0, null);
            Check.that(seen.right().p()[1] < -0.9 && seen.leftSeen(), clip + " shows the left fist alone");
        }
        Check.that(OwnArms.track("pika_laser") == null && OwnArms.track(null) == null, "no other clip takes the hand");
        Check.done("OwnArmsTests");
    }

    /** How long the clip plays (its last key), 40 ticks of it for one that is held or loops. */
    private static double length(String clip) throws Exception {
        String s = Files.readString(CLIPS.resolve(clip + ".json"));
        int at = s.indexOf("\"endTick\"");
        double end = Double.parseDouble(s.substring(s.indexOf(':', at) + 1, s.indexOf(',', at)).trim());
        return s.replace(" ", "").contains("\"isLoop\":true") ? 40.0 : Math.min(end, 90.0);
    }

    private static void whole(String clip, double length) {
        for (OwnArms.Seen was : new OwnArms.Seen[] {null, OwnArms.still()}) {
            OwnArms.Seen last = null;
            for (double t = 0.0; t <= length; t += 0.25) {
                OwnArms.Seen seen = OwnArms.at(clip, t, was);
                for (int side = 0; side < 2; side++) {
                    DrawView.Frame f = side == 0 ? seen.right() : seen.left();
                    String what = clip + " at " + t + ", the " + (side == 0 ? "right" : "left") + " arm";
                    for (double v : new double[] {f.p()[0], f.p()[1], f.p()[2], f.q()[0], f.q()[1], f.q()[2], f.q()[3]}) {
                        Check.that(Double.isFinite(v), what + " finite");
                    }
                    cut(f, side == 0, what);
                    if (last != null) {
                        double[] p = (side == 0 ? last.right() : last.left()).p();
                        double step = Math.sqrt(sq(p[0] - f.p()[0]) + sq(p[1] - f.p()[1]) + sq(p[2] - f.p()[2]));
                        Check.that(step < 0.62, what + " never jumps (" + step + ")");
                    }
                }
                last = seen;
            }
        }
        if (!TAKEN.contains(clip)) {
            OwnArms.Seen first = OwnArms.at(clip, 0.0, null);
            Check.that(apart(first.right(), OwnArms.still().right()) < 1.0E-6, clip + ": the right hand sets out from where the game holds it");
        }
    }

    private static double sq(double v) {
        return v * v;
    }

    private static double apart(DrawView.Frame a, DrawView.Frame b) {
        return Math.sqrt(sq(a.p()[0] - b.p()[0]) + sq(a.p()[1] - b.p()[1]) + sq(a.p()[2] - b.p()[2]));
    }

    /** The arm box's shoulder face: under the bottom of a 70 degree view, out past the sides of a wide screen, or behind the eye. */
    private static void cut(DrawView.Frame f, boolean right, String what) {
        double edge = Math.tan(Math.toRadians(35.0)) - 0.025; // (a corner of it over the very rim is not seen for the hotbar)
        for (double x : new double[] {-2.0, 2.0}) {
            for (double z : new double[] {-2.0, 2.0}) {
                double[] r = DrawView.rotate(f.q(), new double[] {x / 16.0, -10.5 / 16.0, z / 16.0});
                double depth = -(f.p()[2] + r[2]);
                double up = f.p()[1] + r[1];
                double aside = f.p()[0] + r[0];
                Check.that(depth <= 0.05 || up / depth < -edge || Math.abs(aside) / depth > edge * 16.0 / 9.0,
                    what + ": its cut end off the screen (" + aside / depth + ", " + up / depth + ", " + depth + ")");
            }
        }
    }

    /** Every fist lands on the crosshair as its clip strikes. */
    private static void blows() {
        Object[][] blows = {{"magu_punch", 3.0, true}, {"magu_punch_l", 3.0, false}, {"magu_release", 3.0, true}, {"magu_release_l", 3.0, false}, {"magu_meigo", 1.5, true}, {"yami_quake_jab", 3.0, false},
            {"yami_quake_blow", 3.0, false}, {"yami_quake_sky_jab", 3.0, false}, {"yami_quake_sky_blow", 3.0, false}, {"yami_quake_sky_down", 3.0, false}};
        for (Object[] blow : blows) {
            OwnArms.Seen seen = OwnArms.at((String) blow[0], (double) blow[1], null);
            double[] p = ((boolean) blow[2] ? seen.right() : seen.left()).p();
            double off = Math.toDegrees(Math.atan2(Math.hypot(p[0], p[1]), -p[2]));
            Check.that(p[2] < -0.9 && off < 17.0, blow[0] + " lands ahead, by the crosshair (" + off + " degrees off, " + -p[2] + " out)");
        }
    }

    /** Every swing of steel is a broad one: its fist travels over a wide part of the view. */
    private static void cuts() throws Exception {
        for (String clip : new String[] {"supa_claw_1", "supa_claw_2", "supa_claw_3", "supa_slash_r", "supa_slash_l"}) {
            double widest = 0.0;
            for (int side = 0; side < 2; side++) {
                List<double[]> ways = new ArrayList<>();
                for (double t = 1.5; t <= length(clip); t += 0.25) {
                    OwnArms.Seen seen = OwnArms.at(clip, t, null);
                    ways.add(DrawView.rotate((side == 0 ? seen.right() : seen.left()).q(), new double[] {0, 1, 0}));
                }
                for (double[] a : ways) {
                    for (double[] b : ways) {
                        widest = Math.max(widest, Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, a[0] * b[0] + a[1] * b[1] + a[2] * b[2])))));
                    }
                }
            }
            Check.that(widest > 65.0, clip + ": a broad swing (" + widest + " degrees)");
        }
    }

    /** What an arm carries is drawn on the arm that is seen: on the arm's own event, another coat on it or not; the body's arcs are not one's own. */
    private static void drawn() throws Exception {
        String src = "src/main/java/com/hexhaki/piece/client/";
        String supa = Files.readString(Path.of(src + "supa/SupaFx.java"));
        String magu = Files.readString(Path.of(src + "magu/MaguFx.java"));
        for (String fx : new String[] {supa, magu}) {
            Check.that(fx.contains("RenderArmEvent event") && fx.contains("EventPriority.LOWEST, receiveCanceled = true"), "drawn on whatever arm is drawn");
        }
        Check.that(supa.contains("return; // one's own arms are elsewhere"), "no arc of the body's before one's own eyes");
        String pass = Files.readString(Path.of(src + "ArmsPass.java"));
        String hand = Files.readString(Path.of(src + "FirstPersonHand.java"));
        // whoever has no arms for a while says so before they are drawn, not after
        String fuku = Files.readString(Path.of(src + "lesser/FukuForms.java"));
        Check.that(before(magu, "public static void noHands(") && before(fuku, "public static void hand(RenderHandEvent") && hand.contains("EventPriority.HIGH)"), "no arms of a stream of magma, or of a thing");
        Check.that(pass.contains("OwnArms.at(") && hand.contains("ArmsPass."), "both arms drawn in place of the game's hand");
    }

    private static boolean before(String code, String method) {
        int at = code.indexOf(method);
        return at > 0 && code.lastIndexOf("EventPriority.HIGHEST)", at) > code.lastIndexOf("}", at);
    }
}
