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

import com.hexhaki.piece.soru.BlockHomieMesh;
import com.hexhaki.piece.soru.BlockHomieRules;
import com.hexhaki.piece.soru.ConquestMesh;
import com.hexhaki.piece.soru.ConquestRules;
import com.hexhaki.piece.soru.HomieModel;
import com.hexhaki.piece.soru.IkokuMesh;
import com.hexhaki.piece.soru.IkokuRules;
import com.hexhaki.piece.soru.MaserMesh;
import com.hexhaki.piece.soru.MaserRules;
import com.hexhaki.piece.soru.NapoleonRules;
import com.hexhaki.piece.soru.SoruArt;
import com.hexhaki.piece.soru.SoruRules;
import com.hexhaki.piece.soru.SoruSounds;
import com.hexhaki.piece.style.HandMoves;
import com.hexhaki.piece.sword.HatGrip;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 5.2.8: the Soru Soru no Mi (the owner's input/soru spec). The soul bar never overflows, underflows or duplicates; the homies' synced
 * state round-trips; they float clear of their owner's head and never over the middle of the view, even breathing fire or held out; the
 * owner's six forms are all there with their attack models told apart; the moves end on time; every sound is Minecraft's own.
 */
public final class SoruTests {
    private SoruTests() {
    }

    public static void main(String[] args) throws Exception {
        souls();
        state();
        places();
        model();
        moves();
        heaven();
        ride();
        blitz();
        napoleon();
        conquest();
        ikoku();
        maser();
        homies();
        hands();
        files();
        Check.done("SoruTests");
    }

    /**
     * The first person: every clip of the fruit moves the game's own hand, which the Haki layer leaves alone; each move starts and ends with the
     * hand at rest and never jumps in view; Napoleon stands still while the hand goes from his brim to his handle; the sleeve's end is never seen.
     */
    static void hands() throws Exception {
        int clips = 0;
        try (java.util.stream.Stream<Path> files = Files.list(Path.of("src/main/resources/assets/hexhaki/player_animation"))) {
            for (Path file : files.toList()) {
                String name = file.getFileName().toString().replace(".json", "");
                if (name.startsWith("soru_")) {
                    clips++;
                    Check.that(HandMoves.moves(name), "the first-person hand moves with " + name);
                }
            }
        }
        Check.that(clips == 11, "the fruit's eleven clips (" + clips + ")");
        String hooks = Files.readString(Path.of("src/main/java/com/hexhaki/piece/client/PieceHooks.java"));
        String hand = Files.readString(Path.of("src/main/java/com/hexhaki/piece/client/FirstPersonHand.java"));
        Check.that(hooks.contains("|| FirstPersonHand.haki(clip)") && hand.contains("return name.startsWith(\"soru_\") && HandMoves.moves(name);"),
            "their first person is the game's own hand");
        // each track: its length, then the ticks where the empty hand and the hand with him in it change places, out of the view
        track("soru_point", SoruRules.BARRAGE_LENGTH + 3);
        track("soru_napoleon", NapoleonRules.DEPLOY_TICKS, 11);
        track("soru_napoleon_back", NapoleonRules.RETRACT_TICKS, 19);
        track("soru_ikoku", IkokuRules.SWING);
        track("soru_ikoku_hat", IkokuRules.BACK + HatGrip.GONE + 4.5, HatGrip.TAKEN, IkokuRules.BACK + HatGrip.GONE);
        track("soru_maser", MaserRules.STANCE_END);
        track("soru_maser_hat", MaserRules.BACK + HatGrip.GONE + 3.5, HatGrip.TAKEN, MaserRules.BACK + HatGrip.GONE);
        double[] was = null;
        for (double t = NapoleonRules.GRIP; t <= NapoleonRules.GRIP + NapoleonRules.REGRIP; t += 0.1) {
            double[] at = seen("soru_napoleon", t, HatGrip.him(NapoleonRules.hold(NapoleonRules.DEPLOY, t)), 0.0, 0.0, 0.0);
            Check.that(was == null || far(at, was) < 0.004, "he stands still while the hand takes his handle (" + t + ")");
            was = at;
        }
        // he looks at whoever holds him before his blade shoots out, and is the right way up
        double[] him = HatGrip.him(NapoleonRules.hold(NapoleonRules.DEPLOY, 24));
        double[] foot = seen("soru_napoleon", 24, him, 0, 0, 0);
        Check.that(seen("soru_napoleon", 24, him, 0, 0, 1)[2] > foot[2] + 0.05 && seen("soru_napoleon", 24, him, 0, 1, 0)[1] > foot[1] + 0.05, "he is held up face to face");
        // Ikoku Sovereignty passes before the view as the wave leaves, from the right to the left; the Maser Cannon points where the look goes
        him = HatGrip.him(0.0);
        double before = way("soru_ikoku", 6.5, him)[0];
        double[] on = way("soru_ikoku", IkokuRules.LAUNCH, him);
        Check.that(before > 0.8 && on[2] < -0.75 && way("soru_ikoku", 12.5, him)[0] < -0.8, "the swing: right, ahead at the wave, left");
        for (String maser : new String[] {"soru_maser", "soru_maser_hat"}) {
            Check.that(way(maser, 20, him)[2] < -0.95 && way(maser, 60, him)[2] < -0.95, "levelled ahead: " + maser);
        }
        for (String[] of : new String[][] {{"soru_napoleon", "11", "54"}, {"soru_napoleon_back", "0", "19"}, {"soru_ikoku", "0", "26"}, {"soru_ikoku_hat", "3", "22.5"},
            {"soru_maser", "0", "76"}, {"soru_maser_hat", "3", "77.5"}}) {
            for (double t = Double.parseDouble(of[1]); t < Double.parseDouble(of[2]); t += 0.1) {
                sleeve(of[0], t);
            }
        }
    }

    /** {@code clip}'s track from rest to rest over {@code length} ticks, its hand never jumping but at {@code swaps}. */
    static void track(String clip, double length, double... swaps) {
        double[] m = new double[6];
        for (double t : new double[] {0.0, length}) {
            HandMoves.at(clip, t, m);
            Check.that(Math.abs(m[0]) + Math.abs(m[1]) + Math.abs(m[2]) < 1.0E-3 && turned(m) < 0.1, clip + " has the hand at rest at " + t);
        }
        double[][] was = null;
        double[] out = new double[3];
        for (double t = 0.0; t < length; t += 0.05) {
            HandMoves.at(clip, t, m);
            double[][] now = new double[3][];
            for (int k = 0; k < 3; k++) {
                double[] p = HandMoves.PIVOT.clone();
                p[k] += 0.3;
                HandMoves.apply(m, p, out);
                now[k] = out.clone();
            }
            boolean swap = false;
            for (double at : swaps) {
                swap |= Math.abs(t - at) < 0.06;
            }
            for (int k = 0; k < 3 && was != null && !swap; k++) {
                Check.that(far(now[k], was[k]) < 0.075, clip + " never jumps (" + t + ": " + far(now[k], was[k]) + ")");
            }
            was = now;
        }
    }

    static double turned(double[] m) {
        double[] a = new double[3];
        double[] p = HandMoves.PIVOT.clone();
        p[0] += 1.0;
        HandMoves.apply(new double[] {0, 0, 0, m[3], m[4], m[5]}, p, a);
        double[] b = new double[3];
        double[] q = HandMoves.PIVOT.clone();
        q[1] += 1.0;
        HandMoves.apply(new double[] {0, 0, 0, m[3], m[4], m[5]}, q, b);
        return far(a, p) + far(b, q);
    }

    static double far(double[] a, double[] b) {
        return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }

    /** Where a point of him is in the view {@code t} ticks into {@code clip}, held as {@code him} says. */
    static double[] seen(String clip, double t, double[] him, double x, double y, double z) {
        double[] m = new double[6];
        double[] out = new double[3];
        HandMoves.at(clip, t, m);
        HandMoves.apply(m, HatGrip.point(him, x, y, z), out);
        return out;
    }

    /** Which way his blade points in the view. */
    static double[] way(String clip, double t, double[] him) {
        double[] a = seen(clip, t, him, 0, 0, 0);
        double[] b = seen(clip, t, him, 0, 1, 0);
        double l = far(a, b);
        return new double[] {(b[0] - a[0]) / l, (b[1] - a[1]) / l, (b[2] - a[2]) / l};
    }

    /** The arm holding him {@code t} ticks into {@code clip}: its top corners outside a 16 by 9 view 70 degrees tall, or behind the eye. */
    static void sleeve(String clip, double t) {
        double[] m = new double[6];
        HandMoves.at(clip, t, m);
        float[][] right = com.hexhaki.piece.sword.DrawView.held(com.hexhaki.piece.sword.Katana.NAPOLEON, false, 0.0F, 0.0F).right();
        double[] turn = new double[8];
        HatGrip.forearm(right, m, turn);
        double[] arm = HatGrip.steps(right, 1.0);
        double c = Math.cos(HatGrip.LEAN);
        double s = Math.sin(HatGrip.LEAN);
        double[] out = new double[3];
        for (int k = 0; k < 4; k++) {
            // the part's corner over the shoulder, along the arm's lean, drawn out to its reach
            double x = ((k & 1) == 0 ? -3.25 : 1.25) / 16.0;
            double y = -2.25 / 16.0;
            double z = ((k & 2) == 0 ? -2.25 : 2.25) / 16.0;
            double px = -5.0 / 16.0 + x * c - y * s - HatGrip.FIST[0];
            double py = 2.0 / 16.0 + x * s + y * c - HatGrip.FIST[1];
            double ax = px * c + py * s;
            double ay = (-px * s + py * c) * turn[7];
            double[] p = HatGrip.point(arm, ax * c - ay * s + HatGrip.FIST[0], ax * s + ay * c + HatGrip.FIST[1], z);
            // turned about the fist (Rodrigues)
            double[] v = {p[0] - turn[0], p[1] - turn[1], p[2] - turn[2]};
            double cos = Math.cos(turn[3]);
            double sin = Math.sin(turn[3]);
            double dot = v[0] * turn[4] + v[1] * turn[5] + v[2] * turn[6];
            double[] w = {v[0] * cos + (turn[5] * v[2] - turn[6] * v[1]) * sin + turn[4] * dot * (1.0 - cos) + turn[0],
                v[1] * cos + (turn[6] * v[0] - turn[4] * v[2]) * sin + turn[5] * dot * (1.0 - cos) + turn[1],
                v[2] * cos + (turn[4] * v[1] - turn[5] * v[0]) * sin + turn[6] * dot * (1.0 - cos) + turn[2]};
            HandMoves.apply(m, w, out);
            double ahead = -out[2];
            double tall = Math.tan(Math.toRadians(35.0));
            Check.that(ahead < 0.05 || Math.abs(out[1]) / ahead > tall || Math.abs(out[0]) / ahead > tall * 16.0 / 9.0,
                clip + ": the sleeve's end is out of the view (" + Math.round(t * 10.0) / 10.0 + ": " + out[0] / ahead + ", " + out[1] / ahead + ")");
        }
    }

    /** The owner: "Maximum capacity: 7 souls ... Prevent soul duplication, overflow and consumption below zero." */
    static void souls() {
        int s = 0;
        for (int i = 0; i < 20; i++) {
            s = SoruRules.gained(s);
            Check.that(s >= 0 && s <= SoruRules.MOST_SOULS, "souls: never past seven taking one after another");
        }
        Check.that(s == SoruRules.MOST_SOULS, "souls: the bar fills to seven");
        Check.that(SoruRules.gained(SoruRules.MOST_SOULS) == SoruRules.MOST_SOULS, "souls: none taken when full");
        Check.that(SoruRules.spent(1, 2) == 1, "souls: a cost one cannot pay takes nothing");
        Check.that(SoruRules.spent(3, 2) == 1 && SoruRules.spent(3, 3) == 0, "souls: paid exactly");
        Check.that(!SoruRules.affords(1, 2) && SoruRules.affords(2, 2) && SoruRules.affords(0, 0), "souls: affords");
        Check.that(SoruRules.clamp(-5) == 0 && SoruRules.clamp(99) == SoruRules.MOST_SOULS, "souls: a corrupt save is clamped");
        Check.that(SoruRules.gained(-3) >= 0, "souls: never below none");
    }

    static void state() {
        for (int p = 0; p < 2; p++) {
            for (int z = 0; z < 2; z++) {
                for (int shown = 0; shown < 2; shown++) {
                    int packed = SoruRules.pack(p, z, shown == 1);
                    Check.that(SoruRules.prometheus(packed) == p && SoruRules.zeus(packed) == z && SoruRules.shown(packed) == (shown == 1),
                        "state: each homie's own state and whether they show round-trip (" + p + z + shown + ")");
                }
            }
        }
    }

    /** Where they float: clear of the head, at the sides; breathing fire, above the line of sight at every pitch and yaw. */
    static void places() {
        double[] at = new double[3];
        for (int yaw = -180; yaw < 180; yaw += 15) {
            for (int k = 0; k < 2; k++) {
                SoruRules.anchor(10, 64, -5, yaw, k == 0, 0.0, at);
                double side = Math.hypot(at[0] - 10, at[2] + 5);
                Check.that(side >= SoruRules.SIDE - 1.0E-6, "places: a homie floats beside its owner, not over the head");
                Check.that(at[1] - 64 > 1.8 + 0.5, "places: a homie floats above its owner's head");
                // Prometheus on the right: the body's right is the facing crossed with up
                double r = Math.toRadians(yaw);
                double rx = -Math.cos(r);
                double rz = -Math.sin(r);
                double along = (at[0] - 10) * rx + (at[2] + 5) * rz;
                Check.that(k == 0 ? along > 1.0 : along < -1.0, "places: Prometheus right, Zeus left (yaw " + yaw + ")");
            }
            for (int pitch = -80; pitch <= 80; pitch += 20) {
                SoruRules.beamHome(0, 0, 0, yaw, pitch, at);
                double r = Math.toRadians(yaw);
                double p = Math.toRadians(pitch);
                double lx = -Math.sin(r) * Math.cos(p);
                double ly = -Math.sin(p);
                double lz = Math.cos(r) * Math.cos(p);
                double along = at[0] * lx + at[1] * ly + at[2] * lz;
                double off = Math.sqrt(Math.max(0.0, at[0] * at[0] + at[1] * at[1] + at[2] * at[2] - along * along));
                double angle = Math.toDegrees(Math.atan2(off, along));
                Check.that(angle > 45.0, "places: Prometheus breathing is well off the middle of the view (" + yaw + ", " + pitch + "): "
                    + angle);
            }
        }
        Check.that(Math.atan2(SoruRules.FIRST_LEFT, SoruRules.FIRST_AHEAD) > Math.toRadians(45.0),
            "places: Zeus held is at the edge of one's own view");
        Check.near(SoruRules.lungeAt(0), 0.0, 1e-9, "lunge: starts home");
        Check.near(SoruRules.lungeAt(SoruRules.STRIKE_AT), 1.0, 1e-9, "lunge: furthest as it strikes");
        Check.near(SoruRules.lungeAt(SoruRules.STRIKE_LENGTH), 0.0, 1e-9, "lunge: home again when over");
        Check.that(SoruRules.lunge(100) <= SoruRules.LUNGE_MOST, "lunge: never far from its owner");
    }

    /** The owner's six forms: Prometheus and Zeus each a normal and an attack model, Napoleon's hat and blade, mouths to breathe from. */
    static void model() throws Exception {
        HomieModel model;
        try (FileInputStream in = new FileInputStream("src/main/resources/assets/hexhaki/soru/homies.hom")) {
            model = HomieModel.read(in);
        }
        for (String name : new String[] {HomieModel.PROMETHEUS_CALM, HomieModel.PROMETHEUS_ENRAGED, HomieModel.ZEUS_CALM, HomieModel.ZEUS_ENRAGED,
            HomieModel.NAPOLEON_HAT, HomieModel.NAPOLEON_SWORD}) {
            HomieModel.Form form = model.form(name);
            Check.that(form != null && form.triangles() > 100, "model: the owner's " + name + " is there");
        }
        for (String name : new String[] {HomieModel.PROMETHEUS_CALM, HomieModel.PROMETHEUS_ENRAGED, HomieModel.ZEUS_CALM,
            HomieModel.ZEUS_ENRAGED}) {
            HomieModel.Form form = model.form(name);
            boolean eyes = false;
            boolean mouth = false;
            for (HomieModel.Part p : form.parts) {
                eyes |= p.motion == HomieModel.EYE;
                mouth |= p.motion == HomieModel.MOUTH || p.motion == HomieModel.JAW || p.motion == HomieModel.CAVITY;
            }
            Check.that(eyes, "model: " + name + " blinks (its eyes are found)");
            Check.that(mouth, "model: " + name + " breathes from its mouth (found)");
            Check.that(form.triangles() != model.form(name.endsWith("calm") ? name.replace("calm", "enraged") : name.replace("enraged", "calm"))
                .triangles(), "model: " + name + "'s attack model is its own, not the normal one recoloured");
        }
        // the faces only blink (the owner: "revert the smile and just make them blink"): shut within a blink, open between
        boolean shut = false;
        boolean open = false;
        for (int t = 0; t < 400; t++) {
            double b = SoruArt.blink(t, 5);
            shut |= b > 0.9;
            open |= b < 0.01;
        }
        Check.that(shut && open, "model: they blink and open their eyes again");
    }

    static void moves() throws Exception {
        Check.that(SoruRules.BEAM_LEAST < SoruRules.BEAM_MAX, "moves: the fire is held within its longest");
        int last = SoruRules.BOLT_TICKS[SoruRules.BOLT_TICKS.length - 1];
        Check.that(last < SoruRules.BARRAGE_LENGTH && SoruRules.BOLT_TICKS.length == SoruRules.BARRAGE_MOST, "moves: every bolt before the barrage ends");
        Check.that(SoruRules.POCUS_REACH == 2.0, "Soul Pocus: whoever is within two blocks (the owner's)");
        Check.that(SoruRules.POCUS_GRACE == 20, "Soul Pocus: one second of immortality");
        Check.that(SoruRules.POCUS_BREAK == 15.0, "Soul Pocus: fifteen blocks away and the soul slips back");
        Check.that(SoruRules.pull(true) == 400 && SoruRules.pull(false) == 200,
            "Soul Pocus: twenty seconds from a player, ten from anything else (5.3.7: the owner's \"double the time\")");
        java.util.regex.Matcher pullEnd = java.util.regex.Pattern.compile("\"endTick\":\\s*(\\d+)").matcher(
            Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/soru_pull.json")));
        Check.that(pullEnd.find() && Integer.parseInt(pullEnd.group(1)) >= SoruRules.pull(true),
            "Soul Pocus: the pull's clip is held as long as the longest pull");
        Check.that(SoruRules.POCUS_COOL_SNAPPED > SoruRules.POCUS_COOL && SoruRules.POCUS_COOL > SoruRules.POCUS_COOL_MISSED,
            "Soul Pocus: a soul slipped back cools longer");
        Check.near(SoruRules.STRIKE_CHANCE, 0.1, 1e-9, "companions: one chance in ten");
        Check.that(SoruRules.STRIKE_EVERY == 100, "companions: every five seconds");
        Check.that(com.hexhaki.piece.server.SoruKit.MOVES.size() == 12,
            "kit: fire, barrage, Soul Pocus, Napoleon, Ikoku Sovereignty, Heavenly Fire, Thundercloud Rider, its storm, Heavenly Feuer Blitz,"
                + " Maser Cannon, the Block Homies and the companions");
        // 5.3.3 (the owner: "a tap right click turns him into the dark variant ... not repeatedly, just occasionally ... it lasts about 15
        // seconds and goes on cooldown")
        Check.that(SoruRules.STORM_LENGTH == 300, "ride storm: fifteen seconds");
        Check.that(SoruRules.STORM_COOL > 0, "ride storm: then a cooldown");
        for (double r = 0.0; r <= 1.0; r += 0.05) {
            int gap = SoruRules.stormGap(r);
            Check.that(gap >= SoruRules.STORM_GAP_MIN && gap <= SoruRules.STORM_GAP_MAX && gap >= 10,
                "ride storm: a bolt now and then, never a stream");
        }
        Check.that(SoruRules.STORM_LENGTH / SoruRules.STORM_GAP_MAX >= 8 && SoruRules.STORM_LENGTH / SoruRules.STORM_GAP_MIN <= 25,
            "ride storm: about ten to twenty bolts in all");
        // 5.3.3 (the owner: the homies "should be protecting the user")
        Check.that(SoruRules.DEFEND_EVERY < SoruRules.STRIKE_LENGTH && SoruRules.DEFEND_EVERY * 5 <= SoruRules.STRIKE_EVERY,
            "companions: a threat to the user is answered at once, again and again, not one chance in ten every five seconds");
        Check.that(SoruRules.THREAT_MEMORY >= 100, "companions: an attacker stays a threat for seconds");
        // 5.3.3 (the owner: "Heavenly Feuer Blitz ... It's not working"): N reaches the server as 40, never as a quick slot
        Check.that(com.hexhaki.piece.server.SoruKit.BLITZ.key().startsWith("[N]"), "kit: Heavenly Feuer Blitz is on N");
        Check.that(com.hexhaki.piece.server.SoruKit.pressed(com.hexhaki.piece.server.SoruKit.N_SLOT) == com.hexhaki.piece.server.SoruKit.BLITZ,
            "kit: N (ability 40) starts Heavenly Feuer Blitz");
        Check.that(com.hexhaki.piece.server.SoruKit.pressed(com.hexhaki.piece.server.SoruKit.M_SLOT) == com.hexhaki.piece.server.SoruKit.MASER,
            "kit: M (ability 41) starts Maser Cannon");
        Check.that(com.hexhaki.piece.server.SoruKit.N_SLOT == 40 && com.hexhaki.piece.server.SoruKit.M_SLOT == 41,
            "kit: N and M as client/FruitKeyN sends them");
    }

    /**
     * 5.2.9, V Heavenly Fire: Prometheus swells over the head (clear of it, his flames too), is thrown and flies there in time, lands
     * where aimed, blows up and burns, and comes home; his clip ends with the move and the ground fires stay in their disc.
     */
    static void heaven() {
        double[] at = new double[3];
        for (int yaw = -180; yaw < 180; yaw += 30) {
            SoruRules.heavenHome(4, 70, -2, yaw, at);
            Check.that(at[1] - 70 == SoruRules.HEAVEN_UP, "Heavenly Fire: he hangs high over the head");
        }
        Check.near(SoruRules.heavenSwell(0), SoruRules.ENRAGED_GROWTH, 1e-9, "Heavenly Fire: he starts at his attack size");
        double most = 0.0;
        for (double t = 0.0; t <= SoruRules.HEAVEN_THROW; t += 0.25) {
            double sw = SoruRules.heavenSwell(t);
            most = Math.max(most, sw);
            Check.that(sw >= SoruRules.ENRAGED_GROWTH - 1e-9, "Heavenly Fire: never smaller than his attack size while swelling");
        }
        Check.that(most > SoruRules.HEAVEN_GROWTH && most < SoruRules.HEAVEN_GROWTH * 1.2, "Heavenly Fire: a throb past full size, not a jump");
        // the swollen sun's lowest flame (client/soru/SoruFx: his body SUN_BODY 1.9 times his scale; SoruArt.sunAura's licks out to
        // 1.85 of it) stays over the head: eyes at 0, the head's top 0.2 above them
        double radius = SoruRules.PROMETHEUS_SCALE * most * 1.9;
        Check.that(SoruRules.HEAVEN_UP - radius * 1.85 > 0.2 + 1.0, "Heavenly Fire: the sun and its flames clear the head by a block");
        Check.that(SoruRules.HEAVEN_RISE < SoruRules.HEAVEN_THROW, "Heavenly Fire: swollen before he is thrown");
        Check.that(SoruRules.heavenFlight(0) == SoruRules.HEAVEN_FLIGHT_LEAST && SoruRules.heavenFlight(10_000) == SoruRules.HEAVEN_FLIGHT_MOST,
            "Heavenly Fire: his flight clamped");
        Check.that(SoruRules.heavenFlight(SoruRules.HEAVEN_RANGE) <= SoruRules.HEAVEN_FLIGHT_MOST, "Heavenly Fire: the longest throw in time");
        Check.near(SoruRules.heavenAlong(0), 0.0, 1e-9, "Heavenly Fire: thrown from where he hung");
        Check.near(SoruRules.heavenAlong(1), 1.0, 1e-9, "Heavenly Fire: lands where aimed");
        Check.near(SoruRules.heavenAlong(2), 1.0, 1e-9, "Heavenly Fire: never past the end");
        double prev = 0.0;
        for (double u = 0.05; u <= 1.0; u += 0.05) {
            double a = SoruRules.heavenAlong(u);
            Check.that(a > prev, "Heavenly Fire: always flying on");
            Check.that(a - prev >= SoruRules.heavenAlong(u - 0.05) - SoruRules.heavenAlong(Math.max(0, u - 0.1)) - 1e-9,
                "Heavenly Fire: gathering speed");
            prev = a;
        }
        Check.near(SoruRules.heavenBow(0, 40), 0.0, 1e-9, "Heavenly Fire: the bow starts on the line");
        Check.near(SoruRules.heavenBow(1, 40), 0.0, 1e-9, "Heavenly Fire: and lands on it");
        Check.that(SoruRules.heavenBow(0.5, 1000) <= 3.0, "Heavenly Fire: a bow, never a lob");
        Check.near(SoruRules.heavenHomeAt(0), 0.0, 1e-9, "Heavenly Fire: home from the blast");
        Check.near(SoruRules.heavenHomeAt(SoruRules.HEAVEN_HOME), 1.0, 1e-9, "Heavenly Fire: at the shoulder when home");
        Check.that(SoruRules.heavenFlight(SoruRules.HEAVEN_RANGE) + SoruRules.HEAVEN_THROW <= 60,
            "Heavenly Fire: the clip (60 ticks) outlasts the move, and is cleared when it ends");
        Check.that(SoruRules.HEAVEN_BURN <= com.hexhaki.piece.dragon.UoFire.BOMB_LIFE, "Heavenly Fire: the ground burns as long as the fire is drawn");
        Check.that(SoruRules.HEAVEN_BURN_RADIUS < SoruRules.HEAVEN_RADIUS + 0.01, "Heavenly Fire: the burning ground within the blast");
        double[] spot = new double[2];
        for (int i = 0; i < SoruArt.GROUND_FLAMES; i++) {
            SoruArt.groundFlame(i, 77, SoruRules.HEAVEN_BURN_RADIUS, spot);
            Check.that(Math.hypot(spot[0], spot[1]) <= SoruRules.HEAVEN_BURN_RADIUS + 1e-9, "Heavenly Fire: every ground fire within the burn");
        }
        Check.that(SoruRules.HEAVEN_COOL >= 200, "Heavenly Fire: a long cooldown for the big one");
    }

    /**
     * 5.3.0, B Thundercloud Rider: the riding bit round-trips beside the rest; Zeus swells smoothly under the feet, the rider on his top
     * and his foot clear of the ground at the hover height; the hover lifts softly below it and never pulls down; he leans, banks and
     * squashes within bounds; a full bar carries the rider a good while.
     */
    static void ride() throws Exception {
        for (int r = 0; r < 2; r++) {
            for (int shown = 0; shown < 2; shown++) {
                int packed = SoruRules.pack(SoruRules.ENRAGED, SoruRules.CALM, shown == 1, r == 1);
                Check.that(SoruRules.riding(packed) == (r == 1) && SoruRules.shown(packed) == (shown == 1)
                    && SoruRules.prometheus(packed) == SoruRules.ENRAGED && SoruRules.zeus(packed) == SoruRules.CALM,
                    "ride: riding round-trips beside the homies' state (" + r + shown + ")");
            }
        }
        Check.that(!SoruRules.riding(SoruRules.pack(1, 1, true)), "ride: the old packing is never riding");
        Check.near(SoruRules.rideScale(0), 1.0, 1e-9, "ride: his own size before");
        Check.near(SoruRules.rideScale(1), SoruRules.RIDE_GROWTH, 1e-9, "ride: swollen when ridden");
        double prev = 0.0;
        for (double g = 0.0; g <= 1.0001; g += 0.05) {
            double sc = SoruRules.rideScale(g);
            Check.that(sc >= prev - 1e-9, "ride: he swells without a jump back");
            prev = sc;
        }
        HomieModel model;
        try (FileInputStream in = new FileInputStream("src/main/resources/assets/hexhaki/soru/homies.hom")) {
            model = HomieModel.read(in);
        }
        HomieModel.Form zeus = model.form(HomieModel.ZEUS_CALM);
        double scale = SoruRules.ZEUS_SCALE * SoruRules.RIDE_GROWTH;
        Check.near(-zeus.lo[1], SoruRules.ZEUS_FOOT, 0.05, "ride: Zeus's foot as the owner's model has it");
        double top = -SoruRules.rideDrop(1) + zeus.hi[1] * scale;
        Check.that(top > 0.0 && top < 0.4, "ride: the rider stands on his top, the feet a little in the fluff: " + top);
        double foot = SoruRules.rideDrop(1) + SoruRules.ZEUS_FOOT * scale * 1.05;
        Check.that(foot <= SoruRules.RIDE_HOVER + 0.05, "ride: hovering, his foot never sinks into the ground (squashed a little too): " + foot);
        Check.that(SoruRules.RIDE_GROWTH * SoruRules.ZEUS_SCALE * (zeus.hi[0] - zeus.lo[0]) > 2.5, "ride: much bigger than his own size");
        // the hover
        Check.near(SoruRules.rideLift(SoruRules.RIDE_HOVER + 1, -0.2), -0.2, 1e-9, "ride: over the hover height, falling as one flies");
        Check.near(SoruRules.rideLift(SoruRules.RIDE_HOVER, 0.0), 0.0, 1e-9, "ride: at the hover height, nothing");
        Check.that(SoruRules.rideLift(SoruRules.RIDE_HOVER - 0.5, -0.3) > 0.0, "ride: below it, lifted");
        Check.that(SoruRules.rideLift(0.0, -1.0) <= 0.42 + 1e-9, "ride: lifted softly, never a jolt");
        Check.that(SoruRules.rideLift(0.5, 0.6) == 0.6, "ride: never slowing a climb");
        for (double a = 0.0; a < SoruRules.RIDE_HOVER; a += 0.1) {
            Check.that(SoruRules.rideLift(a, -0.5) >= SoruRules.rideLift(a + 0.1, -0.5) - 1e-9, "ride: the lower, the firmer");
        }
        // the flight he answers to
        Check.that(SoruRules.rideLean(0.0) == 0.0 && SoruRules.rideLean(5.0) <= 14.0 && SoruRules.rideLean(-5.0) >= -10.0,
            "ride: a lean, never a dive");
        Check.that(Math.abs(SoruRules.rideBank(90)) <= 18.0 && SoruRules.rideBank(0) == 0.0, "ride: a bank, never a roll over");
        Check.that(SoruRules.rideBank(5) < 0 && SoruRules.rideBank(-5) > 0, "ride: into the turn");
        Check.that(Math.abs(SoruRules.rideSquash(9)) <= 0.22 && SoruRules.rideSquash(0.1) > 0 && SoruRules.rideSquash(-0.1) < 0,
            "ride: stretched climbing, squashed dropping, within bounds");
        Check.that(SoruRules.RIDE_MOST >= 600, "ride: half a minute at least");
        Check.that(SoruRules.RIDE_SPEED > 0.05F && SoruRules.RIDE_SPEED < 0.12F, "ride: a little faster than creative flight, never wild");
        Check.that(SoruRules.RIDE_SWOOP > 0 && SoruRules.RIDE_SWOOP <= 20, "ride: under the feet within a second");
    }

    /**
     * 5.3.1, N Heavenly Feuer Blitz: two souls; the homies get there before the storm, circle it on opposite sides (Zeus over the
     * funnel's top, Prometheus outside its flames, both clear of the ground); the storm rises, rages and dies within the move; its wind
     * swirls everyone round inside it and nothing outside; burns and bolts come within it; the clip outlasts the move (cleared at its end).
     */
    static void blitz() {
        Check.that(SoruRules.BLITZ_SOULS == 2, "Blitz: two souls (the owner's)");
        Check.that(SoruRules.affords(2, SoruRules.BLITZ_SOULS) && !SoruRules.affords(1, SoruRules.BLITZ_SOULS), "Blitz: paid only with two");
        Check.near(SoruRules.blitzFlight(0), 0.0, 1e-9, "Blitz: off from where they were");
        Check.near(SoruRules.blitzFlight(SoruRules.BLITZ_FLY), 1.0, 1e-9, "Blitz: there as the storm starts");
        Check.that(SoruRules.blitzStrength(0) == 0.0 && SoruRules.blitzStrength(SoruRules.BLITZ_STORM) == 0.0, "Blitz: no storm before or after");
        Check.that(SoruRules.blitzStrength(SoruRules.BLITZ_STORM / 2.0) == 1.0, "Blitz: raging in the middle");
        double prev = 0.0;
        for (int t = 0; t <= 16; t++) {
            double st = SoruRules.blitzStrength(t);
            Check.that(st >= prev - 1e-9, "Blitz: it roars up without a dip");
            prev = st;
        }
        double[] a = new double[3];
        double[] b = new double[3];
        for (double t = 0; t < SoruRules.BLITZ_STORM; t += 3) {
            SoruRules.blitzSeat(0, 64, 0, t, true, a);
            SoruRules.blitzSeat(0, 64, 0, t, false, b);
            Check.that(b[1] > a[1] + 3.0, "Blitz: Zeus over the funnel, Prometheus below in it");
            Check.that(b[1] - 64 > SoruRules.BLITZ_TALL, "Blitz: Zeus over the funnel's top (the fire rises into his cloud)");
            Check.that(a[1] - 64 > 2.0, "Blitz: Prometheus clear of the ground");
            double rp = Math.hypot(a[0], a[2]);
            Check.that(rp > SoruRules.BLITZ_RADIUS * 0.5 && rp < SoruRules.BLITZ_RADIUS, "Blitz: Prometheus round the funnel, inside the storm");
            Check.that(a[0] * b[0] + a[2] * b[2] <= 1e-9, "Blitz: on opposite sides");
        }
        double[] w = new double[3];
        SoruRules.blitzWind(SoruRules.BLITZ_RADIUS + 0.5, 0, 1.0, w);
        Check.that(w[0] == 0 && w[1] == 0 && w[2] == 0, "Blitz: no wind outside the storm");
        SoruRules.blitzWind(4, 0, 1.0, w);
        Check.that(w[2] > 0.2 && w[1] > 0.0, "Blitz: round it and a little up");
        SoruRules.blitzWind(7, 0, 1.0, w);
        Check.that(w[0] < 0.0, "Blitz: drawn in from its edge");
        SoruRules.blitzWind(1, 0, 1.0, w);
        Check.that(w[0] > 0.0, "Blitz: pushed out from its eye to the ring");
        SoruRules.blitzWind(4, 0, 0.0, w);
        Check.that(w[0] == 0 && w[1] == 0 && w[2] == 0, "Blitz: no wind with no storm");
        Check.that(SoruRules.BLITZ_EVERY > 0 && SoruRules.BLITZ_BOLT_EVERY > 0 && SoruRules.BLITZ_STORM / SoruRules.BLITZ_BOLT_EVERY >= 10,
            "Blitz: repeated burns and many bolts");
        Check.that(SoruRules.blitzLength() <= 156, "Blitz: the clip (156 ticks) outlasts the move, and is cleared when it ends");
        Check.that(SoruRules.BLITZ_RANGE >= 30.0 && SoruRules.BLITZ_RADIUS >= 12.0 && SoruRules.BLITZ_TALL >= 12.0,
            "Blitz: a large area, cast far (5.3.7, the owner: \"It should be a bigger AoE\")");
    }

    /**
     * 5.3.2, X, Napoleon (the owner's spec, section 5 and X): his clock and his clips agree, he never jumps between the head and the hand
     * nor between his brim and his handle, his blade comes out with the snap and goes back in, and the X ends exactly on the
     * Kanabo's stance (the owner: "Transition directly into the existing Kanabo heavy weapon combat stance").
     */
    static void napoleon() throws Exception {
        String deploy = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/soru_napoleon.json"));
        String back = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/soru_napoleon_back.json"));
        Check.that(deploy.contains("\"endTick\": " + (NapoleonRules.DEPLOY_TICKS + NapoleonRules.CLIP_HOLD) + ","),
            "Napoleon: the X's clip lasts the X and holds its last frame past it");
        // 5.3.3 (the owner: "it flashes forward ... Just one frame"): the clip is let go only once the stance is under it, and before
        // its own hold runs out
        Check.that(NapoleonRules.HANDOVER >= 3 && NapoleonRules.HANDOVER_FADE >= 2
            && NapoleonRules.HANDOVER + NapoleonRules.HANDOVER_FADE <= NapoleonRules.CLIP_HOLD,
            "Napoleon: the X's clip is let go after the stance starts under it, before its hold runs out");
        // 5.3.3 (the owner: "it shrinks instead of like keeping the size or increasing ... It is a very, very big blade"): he never
        // changes size in the X
        Check.near(NapoleonRules.HAT_SCALE, NapoleonRules.WORN_SCALE, 1e-9, "Napoleon: the hat at his guard is the worn hat's size");
        for (double t = 0.0; t <= NapoleonRules.DEPLOY_TICKS; t += 0.5) {
            Check.near(NapoleonRules.size(NapoleonRules.DEPLOY, t), NapoleonRules.WORN_SCALE, 1e-9, "Napoleon: no shrink in the X");
        }
        Check.that(back.contains("\"endTick\": " + NapoleonRules.RETRACT_TICKS + ","), "Napoleon: the X again's clip lasts it");
        Check.that(NapoleonRules.GRAB < NapoleonRules.ANGRY && NapoleonRules.ANGRY < NapoleonRules.SNAP && NapoleonRules.SNAP < NapoleonRules.GRIP
            && NapoleonRules.GRIP < NapoleonRules.STANCE && NapoleonRules.STANCE < NapoleonRules.DEPLOY_TICKS, "Napoleon: the eight steps in order");
        Check.that(NapoleonRules.SHEATHE < NapoleonRules.CALM && NapoleonRules.CALM < NapoleonRules.SET && NapoleonRules.SET < NapoleonRules.RETRACT_TICKS,
            "Napoleon: the X again in order");
        // the clip ends on the Kanabo's idle's first frame
        // 5.3.3: his own (tools/napoleon_clips.py: the Kanabo's, his arm eased out so his great guard clears the head)
        String idle = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/sword_idle_napoleon.json"));
        java.util.Map<String, Double> end = frame(deploy, NapoleonRules.DEPLOY_TICKS);
        java.util.Map<String, Double> stance = frame(idle, 0);
        for (String key : new String[] {"rightArm.pitch", "rightArm.yaw", "rightArm.roll", "rightArm.bend", "leftArm.pitch", "leftArm.yaw",
            "leftArm.roll", "leftArm.bend", "body.yaw", "body.bend", "rightItem.pitch", "rightItem.yaw", "rightItem.roll"}) {
            Check.that(end.containsKey(key) && stance.containsKey(key) && Math.abs(end.get(key) - stance.get(key)) < 0.01,
                "Napoleon: the X ends on the Kanabo's stance (" + key + " " + end.get(key) + " / " + stance.get(key) + ")");
        }
        // his blade: in until the snap, out with a switchblade's overshoot, all out by the stance; back in after the sheathe
        Check.near(NapoleonRules.blade(NapoleonRules.DEPLOY, NapoleonRules.SNAP - 0.5), 0.0, 1e-9, "Napoleon: no blade before the snap");
        double most = 0.0;
        for (double t = NapoleonRules.SNAP; t < NapoleonRules.DEPLOY_TICKS; t += 0.25) {
            most = Math.max(most, NapoleonRules.blade(NapoleonRules.DEPLOY, t));
        }
        Check.that(most > 1.0 && most < 1.1, "Napoleon: his blade overshoots a little as it snaps out");
        Check.near(NapoleonRules.blade(NapoleonRules.DEPLOY, NapoleonRules.GRIP), 1.0, 1e-9, "Napoleon: his blade all out by the grip");
        Check.near(NapoleonRules.blade(NapoleonRules.RETRACT, NapoleonRules.CALM), 0.0, 1e-9, "Napoleon: his blade in by the calm");
        Check.that(!NapoleonRules.angry(NapoleonRules.DEPLOY, NapoleonRules.ANGRY - 0.5) && NapoleonRules.angry(NapoleonRules.DEPLOY, NapoleonRules.ANGRY)
            && NapoleonRules.angry(NapoleonRules.RETRACT, 0) && !NapoleonRules.angry(NapoleonRules.RETRACT, NapoleonRules.CALM),
            "Napoleon: angry from step 4, calm again in the X again");
        // the head to the hand: never back, never a jump
        double last = 0.0;
        for (double t = 0; t <= NapoleonRules.DEPLOY_TICKS; t += 0.25) {
            double u = NapoleonRules.inHand(NapoleonRules.DEPLOY, t);
            Check.that(u >= last && u - last < 0.2, "Napoleon: lifted off the head smoothly (t" + t + ")");
            last = u;
        }
        Check.that(NapoleonRules.inHand(NapoleonRules.DEPLOY, NapoleonRules.GRAB) == 0.0 && NapoleonRules.inHand(NapoleonRules.DEPLOY,
            NapoleonRules.GRAB + NapoleonRules.LIFT) == 1.0, "Napoleon: taken at the grab, in the hand once lifted");
        last = 1.0;
        for (double t = 0; t <= NapoleonRules.RETRACT_TICKS; t += 0.25) {
            double u = NapoleonRules.inHand(NapoleonRules.RETRACT, t);
            Check.that(u <= last && last - u < 0.2, "Napoleon: set back on the head smoothly (t" + t + ")");
            last = u;
        }
        Check.that(NapoleonRules.inHand(NapoleonRules.RETRACT, NapoleonRules.SET) == 0.0, "Napoleon: on the head when he is set there");
        // the grip: by his brim while a hat, by his handle once his blade is out, the hand moving between before he is lifted again
        Check.that(NapoleonRules.hold(NapoleonRules.DEPLOY, NapoleonRules.SNAP + NapoleonRules.SHOOT) == 1.0
            && NapoleonRules.hold(NapoleonRules.DEPLOY, NapoleonRules.STANCE) == 0.0, "Napoleon: the grip taken on his handle at step 8");
        Check.that(NapoleonRules.hold(NapoleonRules.RETRACT, NapoleonRules.SHEATHE - NapoleonRules.REGRIP_BACK) == 0.0
            && NapoleonRules.hold(NapoleonRules.RETRACT, NapoleonRules.SET - NapoleonRules.LIFT) == 1.0,
            "Napoleon: the X again takes him by the brim before he is lifted to the head");
        Check.that(NapoleonRules.blade(NapoleonRules.RETRACT, NapoleonRules.SHEATHE) == 1.0
            && NapoleonRules.hold(NapoleonRules.RETRACT, NapoleonRules.SHEATHE) == 1.0,
            "Napoleon: the hand has his brim before his blade starts going in");
        // his size: the worn hat's until his blade shoots out, his guard's once it is out, grown back as it goes in
        Check.near(NapoleonRules.size(NapoleonRules.DEPLOY, NapoleonRules.SNAP), NapoleonRules.WORN_SCALE, 1e-9,
            "Napoleon: held up at the worn hat's size until the snap");
        Check.near(NapoleonRules.size(NapoleonRules.DEPLOY, NapoleonRules.SNAP + NapoleonRules.SHOOT), NapoleonRules.HAT_SCALE, 1e-9,
            "Napoleon: at his fighting size once his blade is out");
        Check.near(NapoleonRules.size(NapoleonRules.RETRACT, NapoleonRules.SHEATHE), NapoleonRules.HAT_SCALE, 1e-9,
            "Napoleon: at his fighting size until his blade goes in");
        Check.near(NapoleonRules.size(NapoleonRules.RETRACT, NapoleonRules.SET - NapoleonRules.LIFT), NapoleonRules.WORN_SCALE, 1e-9,
            "Napoleon: at the worn hat's size before he is set on the head");
        for (double t = 0; t < NapoleonRules.DEPLOY_TICKS; t += 0.25) {
            Check.that(NapoleonRules.size(NapoleonRules.DEPLOY, t + 0.25) <= NapoleonRules.size(NapoleonRules.DEPLOY, t),
                "Napoleon: never grows in the X (t" + t + ")");
            Check.that(NapoleonRules.hold(NapoleonRules.DEPLOY, t) == 1.0 || NapoleonRules.size(NapoleonRules.DEPLOY, t) == NapoleonRules.HAT_SCALE,
                "Napoleon: at his fighting size before the hand leaves his brim (t" + t + ")");
        }
        // held: his handle's frame and his brim's at the ends, one turn and one size between
        double[] a = new double[8];
        double[] b = new double[8];
        NapoleonRules.held(0.0, NapoleonRules.HAT_SCALE, a);
        Check.near(a[7], NapoleonRules.PX, 1e-6, "Napoleon: held by his handle at his own size");
        NapoleonRules.held(1.0, NapoleonRules.WORN_SCALE, b);
        Check.near(b[7], NapoleonRules.WORN_SCALE * 16.0 / NapoleonRules.GUARD, 1e-6, "Napoleon: held by his brim at the worn hat's size");
        NapoleonRules.held(1.0, NapoleonRules.HAT_SCALE, b);
        Check.near(b[7], NapoleonRules.PX, 1e-6, "Napoleon: by his brim at his fighting size, he is the size he is by his handle");
        double[] m = new double[8];
        for (double h = 0.0; h <= 1.0; h += 0.05) {
            NapoleonRules.held(h, NapoleonRules.HAT_SCALE, m);
            Check.near(m[7], NapoleonRules.PX, 1e-6, "Napoleon: the regrip never changes his size");
        }
        // between(): its ends are its frames
        double[] ra = {1, 0, 0, 2, 0, 1, 0, 3, 0, 0, 1, 4};
        double[] rb = {0, 0, 2, 5, 0, 2, 0, 6, -2, 0, 0, 7};
        double[] o = new double[8];
        NapoleonRules.between(ra, rb, 0.0, o);
        Check.that(Math.abs(o[0] - 2) < 1e-9 && Math.abs(o[3]) < 1e-6 && Math.abs(o[7] - 1) < 1e-9, "between(): u 0 is the first frame");
        NapoleonRules.between(ra, rb, 1.0, o);
        Check.that(Math.abs(o[0] - 5) < 1e-9 && Math.abs(o[3] - Math.PI / 2) < 1e-6 && Math.abs(o[5] - 1) < 1e-6 && Math.abs(o[7] - 2) < 1e-9,
            "between(): u 1 is the second (a quarter turn about y, twice the size)");
        // sizes: the worn hat a great bicorne; 5.3.3 (the owner: "It is a very, very big blade"): his point past Yoru's, about
        // three blocks from the guard
        Check.that(NapoleonRules.WORN_SCALE * 5.08 > 1.1 && NapoleonRules.WORN_SCALE * 5.08 < 1.4, "Napoleon: worn about 1.25 blocks wide");
        Check.that(NapoleonRules.TIP > 45.0F && NapoleonRules.TIP < 56.0F, "Napoleon: his point about three blocks out (" + NapoleonRules.TIP + ")");
        Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/models/item/napoleon.json")), "Napoleon: his item model");
        String lang = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        Check.that(lang.contains("\"item.hexhaki.napoleon\": \"Napoleon, the Sentient Bicorne\""), "Napoleon: named (5.3.7: the owner's \"better looking name\")");
        Check.that(!com.hexhaki.piece.sword.Katana.NAPOLEON.description().contains("Big Mom") && !lang.contains("Big Mom"),
            "Napoleon: his description a sentient hat's, never Big Mom's (the owner: \"I don't want it to mention Big Mom anywhere\")");
    }

    /** A clip's keyed values at {@code tick} ("part.channel"), read from its JSON as tools/soru_anims.py writes it. */
    static java.util.Map<String, Double> frame(String json, int tick) {
        java.util.Map<String, Double> out = new java.util.HashMap<>();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
            "\"tick\":\\s*" + tick + ",\\s*\"easing\":\\s*\"\\w+\",\\s*\"(\\w+)\":\\s*\\{\\s*\"(\\w+)\":\\s*(-?[0-9.]+)").matcher(json);
        while (m.find()) {
            out.put(m.group(1) + "." + m.group(2), Double.parseDouble(m.group(3)));
        }
        return out;
    }

    /**
     * Conquest of the Sea, 5.3.7's drill (the owner: "you can't aim it ... it's getting smaller and small ... instead of being like a big
     * vortex ... it's a drill move ... go through everything that it touches and then self repair afterwards ... it should come from the
     * right where the sword is ... whatever is like caught in it is gonna continuously take damage"): the swing lets it go before it ends,
     * from over the right shoulder; its point bores far and stops; it holds, unwinds and is gone within its life; it hurts often (not
     * only at an end), a longer hold is bigger and harder; the client draws one long body from the blade to its point, as thick all
     * along, and the server drags along the same girth; no explosion is left; the swing keys no head and no leg; the owner's let-go
     * recording is played as it is let go (the release's message comes between ticks: never from a swing tick 0).
     */
    static void conquest() throws Exception {
        Check.that(ConquestRules.LAUNCH > 0 && ConquestRules.LAUNCH < ConquestRules.SWING, "conquest: let go inside its swing");
        Check.that(ConquestRules.RIGHT > 0.5 && ConquestRules.UP > 0.3, "conquest: it leaves from over the right shoulder (the blade's side)");
        Check.that(ConquestRules.REACH >= 30.0 && ConquestRules.length(ConquestRules.DRILL) == ConquestRules.REACH
            && ConquestRules.length(ConquestRules.DRILL + 30) == ConquestRules.REACH && ConquestRules.length(-3) == 0.0
            && ConquestRules.length(10) == 10 * ConquestRules.SPEED, "conquest: its point bores on to its reach and stops there");
        Check.that(ConquestRules.unwound(ConquestRules.DRILL + ConquestRules.HOLD) == 0.0 && ConquestRules.unwound(ConquestRules.LIFE) == 1.0
            && ConquestRules.LIFE == ConquestRules.DRILL + ConquestRules.HOLD + ConquestRules.FADE, "conquest: bores, holds, unwinds, gone");
        Check.that(ConquestRules.HURT_EVERY <= 6 && ConquestRules.LIFE / ConquestRules.HURT_EVERY >= 15,
            "conquest: whoever it holds is hurt all the while, not at an end");
        Check.that(ConquestRules.radius(1.0) > ConquestRules.radius(0.0) && ConquestRules.hurt(1.0) > ConquestRules.hurt(0.0),
            "conquest: a longer hold is bigger and harder");
        Check.that(ConquestRules.radius(-5) == ConquestRules.radius(0) && ConquestRules.radius(9) == ConquestRules.radius(1),
            "conquest: the hold is clamped");
        Check.that(ConquestRules.REPAIR > 0 && ConquestRules.TUNNEL > 0.5 && ConquestRules.TUNNEL <= 1.0,
            "conquest: it bores a tunnel near its own size, grown back after it is gone");
        // as thick all along (the owner: "it's getting smaller and small"): the same girth halfway as near its point, only its point
        // and its neck at the blade thinner
        double r = ConquestRules.radius(0.5);
        double len = ConquestRules.REACH;
        Check.that(Math.abs(ConquestMesh.girth(len * 0.5, len, r, 0.0) - r) < r * 0.07
            && Math.abs(ConquestMesh.girth(len * 0.85, len, r, 0.0) - r) < r * 0.07
            && ConquestMesh.girth(0.0, len, r, 0.0) < 0.05 && ConquestMesh.girth(len, len, r, 0.0) < r * 0.35
            && ConquestMesh.girth(len + 1, len, r, 0.0) == 0.0, "conquest: one long vortex, as thick all along, a point, a neck");
        Check.that(ConquestMesh.drawnLength(ConquestRules.DRILL) == ConquestRules.REACH && ConquestMesh.drawnLength(ConquestRules.LIFE) == 0.0
            && ConquestMesh.drawnFade(ConquestRules.LIFE) == 0.0 && ConquestMesh.drawnFade(ConquestRules.DRILL) == 1.0,
            "conquest: drawn whole until it unwinds, gone at its end");
        double[] box = {1e9, -1e9};
        int[] quads = {0};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            quads[0]++;
            for (int k = 0; k < 4; k++) {
                box[0] = Math.min(box[0], xyz[k * 3 + 2]);
                box[1] = Math.max(box[1], xyz[k * 3 + 2]);
            }
        };
        ConquestMesh.vortex(sink, 0, 0, 100, 0, 0, 1, len, r, 20.0, 1.0, 7);
        Check.that(quads[0] > 1000 && quads[0] < 9000, "conquest: the vortex is a full mesh, not too heavy (" + quads[0] + " quads)");
        Check.that(box[1] < 100.5 && box[0] > 100 - len - 1.0 && box[0] < 100 - len + 1.0,
            "conquest: drawn from its point back to the blade (" + box[0] + " to " + box[1] + ")");
        quads[0] = 0;
        ConquestMesh.vortex(sink, 0, 0, 100, 0, 0, 1, len, r, 20.0, 0.0, 7);
        Check.that(quads[0] == 0, "conquest: faded out, nothing drawn");
        String server = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/ConquestServer.java"));
        Check.that(!server.contains("explode(") && !server.contains("Craters.open") && server.contains("scars.tear("),
            "conquest: no explosion, it bores (and the tunnel grows back)");
        String sword = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/SwordServer.java"));
        Check.that(sword.contains("ConquestServer.begin(player)") && !server.contains("tick == 0"),
            "conquest: the owner's recording is played as it is let go, never from a tick that never comes");
        // the swing
        Check.that("sword_conquest".equals(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.CONQUEST,
            com.hexhaki.piece.sword.Katana.NAPOLEON)), "conquest: Napoleon plays sword_conquest");
        Check.that(com.hexhaki.piece.sword.SwordAnims.duration(com.hexhaki.piece.sword.SwordAnims.CONQUEST) == ConquestRules.SWING,
            "conquest: the swing lasts as the server holds it");
        Check.that(com.hexhaki.piece.sword.SwordAnims.CONQUEST > com.hexhaki.piece.sword.SwordAnims.MOVES
            + com.hexhaki.piece.sword.SwordMove.values().length, "conquest: its number past every move's");
        String clip = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/sword_conquest.json"));
        Check.that(!clip.contains("\"head\"") && !clip.contains("\"rightLeg\"") && !clip.contains("\"leftLeg\""),
            "conquest: its swing keys no head and no leg");
        java.util.regex.Matcher end = java.util.regex.Pattern.compile("\"endTick\":\\s*(\\d+)").matcher(clip);
        Check.that(end.find() && Integer.parseInt(end.group(1)) == ConquestRules.SWING, "conquest: the clip is as long as the swing");
        // the owner's let-go recording
        String sounds = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        Check.that(sounds.contains("\"" + OwnerSounds.CONQUEST + "\"") && sounds.contains("\"hexhaki:piece/owner/conquest_release\"")
            && Files.exists(Path.of("src/main/resources/assets/hexhaki/sounds/piece/owner/conquest_release.ogg")),
            "conquest: the owner's let-go recording is played");
        Check.that(java.util.Arrays.asList(OwnerSounds.ALL).contains(OwnerSounds.CONQUEST), "conquest: its sound is registered");
    }

    /**
     * 5.3.5, C Ikoku Sovereignty (the owner's spec: "Napoleon transforms into his weapon form ... a powerful forward slash, releasing an
     * enormous travelling shockwave ... Returns Napoleon to his previous state after execution"): C starts it; Napoleon is in the hand
     * through the slash wherever he came from and back where he was by the end, never anywhere twice; the shockwave is wide, travels
     * far and is drawn as the server cuts; the swing keys no head or leg and lasts as the server holds it.
     */
    static void ikoku() throws Exception {
        com.hexhaki.fruit.FruitMove c = com.hexhaki.piece.server.SoruKit.IKOKU;
        Check.that("[C]".equals(c.key()) && com.hexhaki.piece.server.SoruKit.pressed(c.slot()) == c && c.slot() >= 0
            && c.slot() < com.hexhaki.piece.server.SoruKit.N_SLOT, "ikoku: on C, one of the original's quick slots");
        Check.that(IkokuRules.FLY < IkokuRules.OUT && IkokuRules.OUT < IkokuRules.LAUNCH && IkokuRules.LAUNCH < IkokuRules.BACK
            && IkokuRules.END <= IkokuRules.SWING, "ikoku: in the hand and his blade out before the slash, back in after it, within the swing");
        for (int from = IkokuRules.FROM_HEAD; from <= IkokuRules.FROM_BLADE; from++) {
            for (double t = IkokuRules.OUT; t < IkokuRules.BACK; t += 0.25) {
                Check.that(IkokuRules.inHand(from, t) == 1.0 && IkokuRules.appear(from, t) == 1.0
                    && IkokuRules.turn(from, t) == NapoleonRules.BLADE, "ikoku: his blade fully in the hand through the slash (" + from + ")");
                Check.that(NapoleonRules.blade(IkokuRules.turn(from, t), IkokuRules.turnAge(from, t)) == 1.0
                    && NapoleonRules.hold(IkokuRules.turn(from, t), IkokuRules.turnAge(from, t)) == 0.0, "ikoku: held by his handle, out");
            }
        }
        // the X's own steps in the hand, sped up: angry, his blade out, the grip taken, by OUT; back in and calm before he hops back
        Check.that(NapoleonRules.angry(IkokuRules.turn(IkokuRules.FROM_HEAD, IkokuRules.FLY), IkokuRules.turnAge(IkokuRules.FROM_HEAD,
            IkokuRules.FLY)), "ikoku: angry as he lands in the hand");
        double inAt = IkokuRules.BACK + IkokuRules.SHEATHE - 0.01;
        Check.that(NapoleonRules.blade(IkokuRules.turn(IkokuRules.FROM_HEAD, inAt), IkokuRules.turnAge(IkokuRules.FROM_HEAD, inAt)) < 0.01,
            "ikoku: his blade in before he leaves the hand");
        Check.that(IkokuRules.inHand(IkokuRules.FROM_HEAD, 0.0) == 0.0 && IkokuRules.inHand(IkokuRules.FROM_HEAD, IkokuRules.END) == 0.0,
            "ikoku: from the head and back on it");
        Check.that(IkokuRules.appear(IkokuRules.FROM_PACK, 0.0) == 0.0 && IkokuRules.appear(IkokuRules.FROM_PACK, IkokuRules.END) == 0.0,
            "ikoku: out of the pack and back into it");
        Check.that(IkokuRules.end(IkokuRules.FROM_BLADE) == IkokuRules.SWING && IkokuRules.end(IkokuRules.FROM_HEAD) == IkokuRules.END,
            "ikoku: already the blade he stays it to the swing's end");
        for (double t = 0.0; t <= IkokuRules.END; t += 0.25) {
            double u = IkokuRules.inHand(IkokuRules.FROM_HEAD, t);
            Check.that(u >= 0.0 && u <= 1.0, "ikoku: between the head and the hand, never past either");
            Check.that(IkokuRules.turn(IkokuRules.FROM_HEAD, t) == NapoleonRules.HAT || IkokuRules.turn(IkokuRules.FROM_HEAD, t) == NapoleonRules.DEPLOY
                || u >= 1.0 || t < IkokuRules.FLY, "ikoku: only a hat flies");
        }
        // the shockwave
        double run = IkokuRules.SPEED * IkokuRules.LIFE;
        Check.that(run >= 25.0 && run <= 40.0, "ikoku: a powerful ranged attack, 25 to 40 blocks (" + run + ")");
        Check.that(IkokuRules.WIDTH >= 7.0, "ikoku: an enormous shockwave");
        Check.that(IkokuRules.SPEED * 0.5 < IkokuRules.DEPTH, "ikoku: its half-steps are shorter than its depth: no one slips through it");
        Check.that(IkokuRules.travelled(30, 4.0) == 4.0 && IkokuRules.travelled(-2, -1.0) == 0.0, "ikoku: stops where a wall broke it");
        Check.that(IkokuRules.tall(0.0) == IkokuRules.TALL && IkokuRules.tall(1.0) == 0.0 && IkokuRules.bow(0.0) == 0.0
            && IkokuRules.bow(1.0) == IkokuRules.BOW && IkokuRules.bow(-1.0) == IkokuRules.BOW, "ikoku: a crescent, tallest at its middle, tips swept back");
        int[] quads = {0};
        double[] span = {1e9, -1e9};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            quads[0]++;
            for (int k = 0; k < 4; k++) {
                span[0] = Math.min(span[0], xyz[k * 3]);
                span[1] = Math.max(span[1], xyz[k * 3]);
            }
        };
        IkokuMesh.wave(sink, 0, 0, 0, 0, 1, IkokuRules.WIDTH, 6.0, 1.0, 0.0, 7);
        Check.that(quads[0] > 300 && quads[0] < 4000, "ikoku: the shockwave is a full mesh, not too heavy (" + quads[0] + " quads)");
        Check.near(span[1] - span[0], IkokuRules.WIDTH, 0.6, "ikoku: drawn as wide as it cuts");
        quads[0] = 0;
        IkokuMesh.wave(sink, 0, 0, 0, 0, 1, IkokuRules.WIDTH, 6.0, 0.0, 0.0, 7);
        Check.that(quads[0] == 0, "ikoku: faded out, nothing drawn");
        // the swing
        String clip = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/soru_ikoku.json"));
        Check.that(!clip.contains("\"head\"") && !clip.contains("\"rightLeg\"") && !clip.contains("\"leftLeg\""),
            "ikoku: its swing keys no head and no leg");
        java.util.regex.Matcher end = java.util.regex.Pattern.compile("\"endTick\":\\s*(\\d+)").matcher(clip);
        Check.that(end.find() && Integer.parseInt(end.group(1)) == IkokuRules.SWING, "ikoku: the clip is as long as the swing");
        Check.that(clip.contains("\"rightItem\""), "ikoku: the clip turns the wrist that holds him");
    }

    static void maser() throws Exception {
        com.hexhaki.fruit.FruitMove m = com.hexhaki.piece.server.SoruKit.MASER;
        Check.that("[M]".equals(m.key()) && com.hexhaki.piece.server.SoruKit.pressed(com.hexhaki.piece.server.SoruKit.M_SLOT) == m,
            "maser: on M");
        Check.that(MaserRules.SOULS == 3 && SoruRules.affords(3, MaserRules.SOULS) && !SoruRules.affords(2, MaserRules.SOULS),
            "maser: three souls");
        Check.that(MaserRules.COOL >= 600, "maser: a long cooldown");
        Check.that(MaserRules.GATHER < MaserRules.CHARGE && MaserRules.CHARGE >= 20 && MaserRules.CHARGE <= 40,
            "maser: a brief charge after the homies gather");
        Check.that(MaserRules.BACK > MaserRules.CHARGE + MaserRules.FIRE && MaserRules.END > MaserRules.BACK
            && MaserRules.end(IkokuRules.FROM_BLADE) == MaserRules.STANCE_END && MaserRules.end(IkokuRules.FROM_HEAD) == MaserRules.END,
            "maser: Napoleon goes back only after the beam");
        for (int from = IkokuRules.FROM_HEAD; from <= IkokuRules.FROM_BLADE; from++) {
            for (double t = IkokuRules.OUT; t < MaserRules.BACK; t += 0.25) {
                Check.that(MaserRules.inHand(from, t) == 1.0 && MaserRules.appear(from, t) == 1.0
                    && MaserRules.turn(from, t) == NapoleonRules.BLADE, "maser: his blade in the hands through the charge and the beam");
                Check.that(NapoleonRules.blade(MaserRules.turn(from, t), MaserRules.turnAge(from, t)) == 1.0,
                    "maser: his blade out all the while");
            }
        }
        double inAt = MaserRules.BACK + IkokuRules.SHEATHE - 0.01;
        Check.that(NapoleonRules.blade(MaserRules.turn(IkokuRules.FROM_HEAD, inAt), MaserRules.turnAge(IkokuRules.FROM_HEAD, inAt)) < 0.01,
            "maser: his blade in before he leaves the hand");
        Check.that(MaserRules.inHand(IkokuRules.FROM_HEAD, 0.0) == 0.0 && MaserRules.inHand(IkokuRules.FROM_HEAD, MaserRules.END) == 0.0,
            "maser: from the head and back on it");
        Check.that(MaserRules.appear(IkokuRules.FROM_PACK, MaserRules.END) == 0.0, "maser: back into the pack");
        // the beam
        Check.that(MaserRules.charge(MaserRules.GATHER) == 0.0 && MaserRules.charge(MaserRules.CHARGE) == 1.0, "maser: charged at the let-go");
        Check.that(MaserRules.strength(MaserRules.CHARGE - 1) == 0.0 && MaserRules.strength(MaserRules.CHARGE + 10) == 1.0
            && MaserRules.strength(MaserRules.CHARGE + MaserRules.FIRE + 1) == 0.0, "maser: pours only after the charge, for its time");
        Check.that(MaserRules.RANGE >= 48.0, "maser: a long range");
        Check.that(MaserRules.front(2.0, 100.0) == 2.0 * MaserRules.RUN && MaserRules.front(50.0, 12.0) == 12.0
            && MaserRules.front(-1.0, 12.0) == 0.0, "maser: its front runs out to where it strikes, no further");
        Check.that(MaserRules.HURT / MaserRules.HURT_EVERY * 20.0 >= 12.0 && MaserRules.IMPACT_HURT >= 20.0F,
            "maser: an ultimate's damage (" + MaserRules.HURT / MaserRules.HURT_EVERY * 20.0 + " a second)");
        Check.near(MaserRules.follow(0.0, 90.0), MaserRules.TURN, 1e-9, "maser: its aim follows slowly");
        Check.near(MaserRules.follow(179.0, -179.0), 181.0, 1e-9, "maser: the short way round");
        double[] hilt = new double[3];
        double[] tip = new double[3];
        MaserRules.blade(0, 0, 0, 0.0, 0.0, hilt);
        MaserRules.blade(0, 0, 0, 0.0, 1.0, tip);
        Check.that(tip[2] > hilt[2] + 2.5 && Math.abs(tip[0]) < 0.3 && tip[1] < 0.0 && hilt[1] < tip[1],
            "maser: held forward along the facing, under the eye, his point a hair up");
        Check.near(Math.sqrt(Math.pow(tip[0] - hilt[0], 2) + Math.pow(tip[1] - hilt[1], 2) + Math.pow(tip[2] - hilt[2], 2)),
            (NapoleonRules.BLADE_POINT - NapoleonRules.GUARD_Y) * NapoleonRules.PX / 16.0 * 0.9375, 0.05,
            "maser: as long as his blade (the player drawn at 15/16)");
        Check.that(hilt[0] < 0.0, "maser: his guard by the right fist (facing +z, the right is -x)");
        double[] pr = new double[3];
        double[] ze = new double[3];
        MaserRules.homie(0, 0, 0, 0.0, true, 0.0, pr);
        MaserRules.homie(0, 0, 0, 0.0, false, 0.0, ze);
        // facing +z (yaw 0) the right is -x
        Check.that(pr[0] < -0.8 && ze[0] > 0.8 && pr[2] > hilt[2] && ze[2] > hilt[2] && pr[1] > hilt[1] && ze[1] > hilt[1],
            "maser: Prometheus by the blade's right, Zeus by its left, over it");
        int[] quads = {0};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> quads[0]++;
        MaserMesh.beam(sink, 0, 0, 4, 0, 0, 1, 40.0, 40.0, 1.0, 10.0, 3);
        Check.that(quads[0] > 500 && quads[0] < 30000, "maser: the beam is a full mesh, not too heavy (" + quads[0] + " quads)");
        quads[0] = 0;
        MaserMesh.beam(sink, 0, 0, 4, 0, 0, 1, 40.0, 40.0, 0.0, 10.0, 3);
        Check.that(quads[0] == 0, "maser: no strength, nothing drawn");
        MaserMesh.charge(sink, 0, -0.6, 0.6, 0, -0.4, 3.7, 0.7, 20.0, 1.0, 3);
        Check.that(quads[0] > 100, "maser: the charge round the blade is drawn (" + quads[0] + " quads)");
        double[] c0 = new double[3];
        double[] c1 = new double[3];
        MaserMesh.coil(0, 0, 1, 5.0, 0.0, 1.0, 1.5, 2.0, 0, c0);
        MaserMesh.coil(0, 0, 1, 5.0, 0.0, 1.0, 1.5, 2.0, 1, c1);
        Check.near(Math.hypot(c0[0], c0[1]), 2.0, 1e-9, "maser: its lightning coils round it");
        Check.near(c1[2] - c0[2], 1.5, 1e-9, "maser: and runs out along it");
        // the hold
        String clip = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/soru_maser.json"));
        Check.that(!clip.contains("\"head\"") && !clip.contains("\"rightLeg\"") && !clip.contains("\"leftLeg\""),
            "maser: its hold keys no head and no leg");
        java.util.regex.Matcher end = java.util.regex.Pattern.compile("\"endTick\":\\s*(\\d+)").matcher(clip);
        Check.that(end.find() && Integer.parseInt(end.group(1)) == MaserRules.STANCE_END, "maser: the clip lasts to the stance");
        Check.that(clip.contains("\"leftArm\"") && clip.contains("\"rightItem\""), "maser: both hands on him");
    }

    /**
     * 5.3.7, the Block Homies (the owner's spec: "Remain alive for exactly 60 seconds ... Consume one soul only upon successful creation ...
     * Exclude containers, bedrock and protected blocks ... return to their original block form ... Prevent block duplication ... highly
     * expressive, detailed and properly animated"): their life and cost, the blocks that may live, the block kept turned the way it will be
     * put back, a plain block when it stands up and when it sits down, a punch that winds up and lands, its faces from the sheet, its limbs.
     */
    static void homies() throws Exception {
        Check.that(BlockHomieRules.LIFE == 1200, "homies: they live exactly 60 seconds");
        Check.that(BlockHomieRules.SOULS == 1 && BlockHomieRules.MOST == SoruRules.MOST_SOULS, "homies: one soul each, the bar's own most");
        Check.that(BlockHomieRules.INFUSE < BlockHomieRules.TREMBLE && BlockHomieRules.TREMBLE < BlockHomieRules.WAKE
            && BlockHomieRules.WAKE < BlockHomieRules.LIFE - BlockHomieRules.DROWSY && BlockHomieRules.SIT < BlockHomieRules.SETTLE,
            "homies: the soul goes in, it trembles, it wakes, long before it gets sleepy and sits back down");
        // which blocks may live
        Check.that(BlockHomieRules.eligible(false, false, false, 0.5F, true, true, true, false), "homies: dirt may live");
        Check.that(BlockHomieRules.eligible(false, false, false, 50.0F, true, true, true, false), "homies: obsidian may live");
        Check.that(!BlockHomieRules.eligible(true, false, false, 0.0F, true, true, true, false), "homies: never air");
        Check.that(!BlockHomieRules.eligible(false, true, false, 100.0F, true, true, true, false), "homies: never a fluid");
        Check.that(!BlockHomieRules.eligible(false, false, true, 2.5F, true, true, true, false), "homies: never a container (a chest)");
        Check.that(!BlockHomieRules.eligible(false, false, false, -1.0F, true, true, true, false), "homies: never bedrock");
        Check.that(!BlockHomieRules.eligible(false, false, false, 0.2F, false, true, true, false), "homies: never half a door or a bed");
        Check.that(!BlockHomieRules.eligible(false, false, false, 0.5F, true, false, true, false), "homies: only a block drawn as a model");
        Check.that(!BlockHomieRules.eligible(false, false, false, 0.5F, true, true, false, false), "homies: never one it could not drop");
        Check.that(!BlockHomieRules.eligible(false, false, false, 0.5F, true, true, true, true), "homies: never a block a move put there");
        Check.that(BlockHomieRules.health(0.5F) < BlockHomieRules.health(1.5F) && BlockHomieRules.health(1.5F) < BlockHomieRules.health(50.0F)
            && BlockHomieRules.health(50.0F) <= 40.0F, "homies: the harder the block, the tougher, to obsidian's 40");
        Check.that(BlockHomieRules.punch(0.5F) < BlockHomieRules.punch(1.5F) && BlockHomieRules.punch(50.0F) <= 7.0F,
            "homies: the harder the block, the harder it hits, to 7");
        Check.that(BlockHomieRules.dark(0x191919) && !BlockHomieRules.dark(0x976D4D) && !BlockHomieRules.dark(0x707070),
            "homies: obsidian takes the pale-ink face, dirt and stone the dark");
        // its block kept as it faces south, put back turned as it faces: the same block both ways
        for (float yaw = -720.0F; yaw <= 720.0F; yaw += 7.0F) {
            int q = BlockHomieRules.quarters(yaw);
            Check.that(q >= 0 && q <= 3, "homies: a quarter turn count 0 to 3 at yaw " + yaw);
            Check.that(q == BlockHomieRules.quarters(BlockHomieRules.square(yaw)), "homies: squared, it turns its block the same at " + yaw);
            Check.that(Math.floorMod(BlockHomieRules.quarters(yaw) + BlockHomieRules.quarters(-BlockHomieRules.square(yaw)), 4) == 0,
                "homies: kept and put back are one round trip at " + yaw);
        }
        Check.that(BlockHomieRules.quarters(0.0F) == 0 && BlockHomieRules.quarters(90.0F) == 1 && BlockHomieRules.quarters(-90.0F) == 3
            && BlockHomieRules.quarters(180.0F) == 2 && BlockHomieRules.quarters(46.0F) == 1, "homies: the quarter turns");
        Check.that(Math.abs(BlockHomieRules.turn(170.0F, -170.0F, 1.0F) - 190.0F) < 1.0E-3
            && Math.abs(BlockHomieRules.turn(10.0F, 350.0F, 0.5F)) < 1.0E-3, "homies: it turns the short way round");
        // a plain block when the soul goes in and when it leaves
        for (double age : new double[] {0.0, BlockHomieRules.INFUSE - 0.5, BlockHomieRules.LIFE}) {
            BlockHomieRules.Pose p = BlockHomieRules.pose(age, 0.0, 0.0, -1.0, false, 0.0, 3, null);
            Check.that(p.rise == 0.0 && p.size == 1.0 && p.arms == 0.0 && p.bodyY == 0.0 && p.face == BlockHomieRules.NONE
                && p.sx == 1.0 && p.sy == 1.0 && p.yaw == 0.0 && p.pitch == 0.0 && p.roll == 0.0,
                "homies: at age " + age + " it is exactly its block, faceless");
            int[] parts = new int[3];
            BlockHomieMesh.build(p, false, (xyz, uv, nx, ny, nz, part) -> parts[Math.min(part, 2)]++);
            Check.that(parts[BlockHomieMesh.LIMB] == 0 && parts[BlockHomieMesh.FACE] == 0, "homies: no limbs and no face at age " + age);
            double[] m = BlockHomieMesh.body(p, null);
            double[] corners = {0, 0, 0, 1, 1, 1};
            BlockHomieMesh.apply(m, corners);
            Check.that(Math.abs(corners[0] + 0.5) < 1.0E-9 && Math.abs(corners[1]) < 1.0E-9 && Math.abs(corners[2] + 0.5) < 1.0E-9
                && Math.abs(corners[3] - 0.5) < 1.0E-9 && Math.abs(corners[4] - 1.0) < 1.0E-9 && Math.abs(corners[5] - 0.5) < 1.0E-9,
                "homies: at age " + age + " its body fills its cell exactly");
        }
        BlockHomieRules.Pose last = BlockHomieRules.pose(BlockHomieRules.LIFE - 1.0, 0.0, 0.0, -1.0, false, 0.0, 3, null);
        Check.that(last.arms == 0.0 && last.face == BlockHomieRules.NONE && last.size > 0.99 && last.bodyY < 0.3,
            "homies: its last tick it has all but sat down, limbs in, faceless");
        BlockHomieRules.Pose up = BlockHomieRules.pose(BlockHomieRules.WAKE + 30.0, 0.0, 0.0, -1.0, false, 0.0, 3, null);
        Check.that(up.rise == 1.0 && up.arms == 1.0 && Math.abs(up.size - BlockHomieRules.BODY / 16.0) < 1.0E-9
            && Math.abs(up.bodyY - BlockHomieRules.LEG_H) < 1.0E-9, "homies: awake it stands on its legs, its arms out");
        // a punch: it winds up, lands at PUNCH_HIT, and comes back
        Check.that(BlockHomieRules.lands(BlockHomieRules.PUNCH_HIT) && !BlockHomieRules.lands(BlockHomieRules.PUNCH_HIT - 1)
            && BlockHomieRules.PUNCH_EVERY >= BlockHomieRules.PUNCH, "homies: one blow a punch, never two punches at once");
        double age = BlockHomieRules.WAKE + 100.0;
        double wind = BlockHomieRules.pose(age, 0.0, 0.0, 2.5, false, 0.0, 3, null).armR;
        double hit = BlockHomieRules.pose(age, 0.0, 0.0, BlockHomieRules.PUNCH_HIT, false, 0.0, 3, null).armR;
        double held = BlockHomieRules.pose(age, 0.0, 0.0, 5.5, false, 0.0, 3, null).armR;
        double back = BlockHomieRules.pose(age, 0.0, 0.0, BlockHomieRules.PUNCH - 0.01, false, 0.0, 3, null).armR;
        BlockHomieRules.Pose leftHit = BlockHomieRules.pose(age, 0.0, 0.0, 5.5, true, 0.0, 3, null);
        Check.that(wind < -20.0 && hit > 50.0 && held > 90.0 && Math.abs(back) < 5.0, "homies: the right fist winds back, strikes, comes back"
            + " (" + wind + ", " + hit + ", " + held + ", " + back + ")");
        Check.that(leftHit.armL > 90.0 && leftHit.armR < 0.0, "homies: the left fist strikes with the left arm");
        Check.that(BlockHomieRules.pose(age, 0.0, 0.0, 5.5, false, 0.0, 3, null).face == BlockHomieRules.ANGRY
            && BlockHomieRules.pose(age, 0.0, 0.0, -1.0, false, 0.6, 3, null).face == BlockHomieRules.HURT,
            "homies: angry as it punches, hurt as it is struck");
        Check.that(BlockHomieRules.pose(BlockHomieRules.LIFE - 30.0, 0.0, 0.0, -1.0, false, 0.0, 3, null).face == BlockHomieRules.SLEEPY
            || BlockHomieRules.pose(BlockHomieRules.LIFE - 30.0, 0.0, 0.0, -1.0, false, 0.0, 3, null).face == BlockHomieRules.DOZE,
            "homies: sleepy its last seconds");
        boolean laughs = false;
        for (int t = BlockHomieRules.WAKE + 40; t < BlockHomieRules.LIFE - BlockHomieRules.DROWSY && !laughs; t++) {
            laughs = BlockHomieRules.pose(t, 0.0, 0.0, -1.0, false, 0.0, 3, null).face == BlockHomieRules.LAUGH;
        }
        Check.that(laughs, "homies: it laughs now and then");
        // its face from the sheet: 4 frames across, 4 down, the pale ink in the bottom two rows
        Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/soru/block_homie_face.png")), "homies: the face sheet");
        for (int frame : new int[] {BlockHomieRules.OPEN, BlockHomieRules.LAUGH, BlockHomieRules.DOZE,
            BlockHomieRules.LAUGH + BlockHomieRules.PALE, BlockHomieRules.DOZE + BlockHomieRules.PALE}) {
            BlockHomieRules.Pose p = BlockHomieRules.pose(age, 0.0, 0.0, -1.0, false, 0.0, 3, null);
            p.face = frame;
            double[] box = {9, 9, -9, -9};
            int[] faces = {0};
            BlockHomieMesh.build(p, false, (xyz, uv, nx, ny, nz, part) -> {
                if (part == BlockHomieMesh.FACE) {
                    faces[0]++;
                    for (int i = 0; i < 8; i += 2) {
                        box[0] = Math.min(box[0], uv[i]);
                        box[1] = Math.min(box[1], uv[i + 1]);
                        box[2] = Math.max(box[2], uv[i]);
                        box[3] = Math.max(box[3], uv[i + 1]);
                    }
                }
            });
            double u0 = (frame % 4) / 4.0;
            double v0 = (frame / 4) / 4.0;
            Check.that(faces[0] == 1 && Math.abs(box[0] - u0) < 1.0E-9 && Math.abs(box[1] - v0) < 1.0E-9
                && Math.abs(box[2] - u0 - 0.25) < 1.0E-9 && Math.abs(box[3] - v0 - 0.25) < 1.0E-9, "homies: face " + frame + " is its frame");
        }
        // its limbs: two arms and two legs of its own block, its feet on the ground as it walks
        for (double walk = 0.0; walk < 10.0; walk += 0.37) {
            BlockHomieRules.Pose p = BlockHomieRules.pose(age, walk, 1.0, -1.0, false, 0.0, 3, null);
            int[] limbs = {0, 0};
            double[] low = {9.0};
            BlockHomieMesh.build(p, false, (xyz, uv, nx, ny, nz, part) -> {
                if (part == BlockHomieMesh.LIMB) {
                    limbs[0]++;
                    for (int i = 1; i < 12; i += 3) {
                        low[0] = Math.min(low[0], xyz[i]);
                    }
                    for (double c : uv) {
                        if (c < -1.0E-9 || c > 16.0 + 1.0E-9) {
                            limbs[1]++;
                        }
                    }
                }
            });
            Check.that(limbs[0] == 24, "homies: two arms and two legs, six sides each (walk " + walk + ": " + limbs[0] + ")");
            Check.that(limbs[1] == 0, "homies: its limbs cut inside its block's texture (walk " + walk + ")");
            Check.that(low[0] > -0.02 && low[0] < 0.08, "homies: its feet on the ground as it walks (walk " + walk + ": " + low[0] + ")");
        }
    }

    static void files() throws Exception {
        String sounds = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        String lang = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        for (String[] event : SoruSounds.EVENTS) {
            Check.that(sounds.contains("\"" + event[0] + "\"") && sounds.contains("\"minecraft:" + event[1] + "\""),
                "sounds: " + event[0] + " is Minecraft's own " + event[1]);
            Check.that(lang.contains("\"subtitles.hexhaki." + event[0] + "\""), "sounds: " + event[0] + " has a subtitle");
        }
        Check.that(lang.contains("\"item.hexhaki.soru_soru_no_mi\""), "lang: the fruit is named");
        for (String clip : new String[] {"soru_beam", "soru_point", "soru_grab", "soru_pull", "soru_heaven", "soru_ride", "soru_blitz",
            "soru_napoleon", "soru_napoleon_back"}) {
            String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/" + clip + ".json"));
            Check.that(!json.contains("\"head\"") && !json.contains("\"rightLeg\"") && !json.contains("\"leftLeg\""),
                "animations: " + clip + " keys no head and no leg");
        }
        String ride = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/soru_ride.json"));
        Check.that(ride.contains("\"isLoop\": true"), "animations: soru_ride loops as long as the ride lasts (cleared when it ends)");
        Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/item/soru_soru_no_mi.png")), "the fruit's icon");
    }
}
