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

import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.server.YamiKit;
import com.hexhaki.piece.style.Gaze;
import com.hexhaki.piece.style.StyleRig;
import com.hexhaki.piece.style.WalkLegs;
import com.hexhaki.piece.yami.Glass;
import com.hexhaki.piece.yami.Ink;
import com.hexhaki.piece.yami.SkinEyes;
import com.hexhaki.piece.yami.TremorArt;
import com.hexhaki.piece.yami.TremorBend;
import com.hexhaki.piece.yami.TremorClock;
import com.hexhaki.piece.yami.TremorHaki;
import com.hexhaki.piece.yami.TremorHorizon;
import com.hexhaki.piece.yami.TremorScenes;
import com.hexhaki.piece.yami.TremorSea;
import com.hexhaki.piece.yami.YamiClock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** The stolen tremor (yami/Tremor...): the bubble closed round the fist, and the clips that carry it. */
public final class TremorTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    private static final Path CLIPS = Path.of("src/main/resources/assets/hexhaki/player_animation");
    /** Each clip that carries the bubble, and from which tick to which. */
    private static final Object[][] CARRIED = {
        {"quake_charge", TremorClock.CLENCHED, 150.0}, {"quake_jab", 0.0, TremorClock.HITS + 0.0}, {"quake_blow", 0.0, TremorClock.HITS + 0.0},
        {"quake_haul", 0.5, 63.0}, {"quake_wind", 0.5, 70.0}, {"quake_rend", 0.0, TremorClock.RENDS + 0.0}, {"quake_end", TremorScenes.END_TAKES + 1.0, TremorScenes.END_STRIKES + 0.0},
        {"quake_idle", 1.0, 180.0}, {"quake_shown", 4.0, 40.0}, {"quake_ruin", 0.0, TremorScenes.PUNCH + 0.0},
        {"theft", TremorScenes.OFF + 1.0, 188.0}, {"quake_brace", 0.0, 150.0}, {"quake_sky_charge", 0.0, 150.0}, {"quake_sky_jab", 0.0, TremorClock.HITS + 0.0},
        {"quake_sky_blow", 0.0, TremorClock.HITS + 0.0}, {"quake_sky_down", 0.0, TremorClock.HITS + 0.0}, {"quake_sky_wind", 0.5, 70.0},
        {"quake_sky_rend", 0.0, TremorClock.RENDS + 0.0}, {"quake_sky_ruin", 0.0, TremorScenes.PUNCH + 0.0},
        {"quake_seize", TremorClock.SEIZE_SHUTS + 0.5, 70.0}, {"quake_tear", 0.0, TremorClock.TEARS + 0.0}, {"quake_sky_seize", TremorClock.SEIZE_SHUTS + 0.5, 70.0},
        {"quake_sky_tear", 0.0, TremorClock.TEARS + 0.0},
    };

    private TremorTests() {
    }

    public static void main(String[] args) throws Exception {
        bubbled();
        clean();
        kit();
        clips();
        gaze();
        rigging();
        aloft();
        horizon();
        scenes();
        fallen();
        ground();
        eyes();
        drawn();
        Check.done("TremorTests");
    }

    /**
     * The bubble is on the fist and nowhere else: its middle is the fist's, it is never wider than what closes round a fist, and on every tick
     * of every clip that carries it its glass is clear of the head, the body, the legs, the other arm and the elbow of its own.
     */
    static void bubbled() {
        StringBuilder wrong = new StringBuilder();
        for (Object[] clip : CARRIED) {
            String name = (String) clip[0];
            double worst = 9.0;
            String where = "";
            for (double t = (double) clip[1]; t <= (double) clip[2]; t += 0.5) {
                double r = big(name, t);
                if (r < 0.05) {
                    continue;
                }
                float[][] pose = StylePoser.sample("yami_" + name, (float) t);
                double[] fist = StyleRig.limb(pose, StyleRig.LEFT_ARM, 0.0, TremorClock.FIST, 0.0);
                double[] gaps = {head(pose, fist), torso(pose, fist), limb(pose, StyleRig.RIGHT_ARM, fist, 1.0),
                    Math.min(limb(pose, StyleRig.RIGHT_LEG, fist, 1.0), limb(pose, StyleRig.LEFT_LEG, fist, 1.0)), elbow(pose, fist)};
                String[] parts = {"head", "body", "other arm", "legs", "elbow"};
                for (int i = 0; i < gaps.length; i++) {
                    if (gaps[i] - r < worst) {
                        worst = gaps[i] - r;
                        where = parts[i] + " at " + t;
                    }
                }
            }
            if (worst < 0.0) {
                wrong.append(String.format(java.util.Locale.ROOT, "%n  %s: the bubble is %.2f into the %s", name, -worst, where));
            }
            Check.that(worst < 9.0, name + " carries a bubble");
        }
        Check.that(wrong.length() == 0, "the bubble is on the fist alone:" + wrong);
        for (double k = 0.0; k <= 1.0; k += 0.1) {
            Check.that(TremorClock.bubble(k) <= TremorClock.ROUND && TremorClock.waits(k) <= TremorClock.ROUND && TremorClock.grips(k) < TremorClock.waits(k) && TremorScenes.taken(194.0 * k) <= TremorClock.ROUND
                && TremorScenes.pressed(42.0 * k) <= TremorClock.ROUND + 0.005, "the bubble never grows past the fist");
        }
        Check.that(TremorClock.OWNED <= TremorClock.ROUND && TremorClock.IDLE <= TremorClock.ROUND && TremorClock.ROUND <= 0.23, "nor anywhere else");
    }

    /** How big it is there (client/yami/TremorFx.held). */
    private static double big(String name, double t) {
        name = TremorClock.grounded(name);
        if (name.equals("quake_end")) {
            return TremorScenes.taken(t);
        }
        int lands = switch (name) {
            case "quake_jab", "quake_blow" -> TremorClock.HITS;
            case "quake_rend" -> TremorClock.RENDS;
            case "quake_tear" -> TremorClock.TEARS;
            default -> 1000;
        };
        double into = switch (name) {
            case "quake_charge" -> t - TremorClock.CLENCHED;
            case "quake_haul", "quake_wind" -> t;
            case "quake_seize" -> t - TremorClock.SEIZE_SHUTS;
            case "quake_idle" -> 3.0 * t / TremorClock.IDLE_UP;
            default -> 3.0;
        };
        double round = name.equals("quake_seize") || name.equals("quake_tear") ? TremorClock.grips(1.0) : TremorClock.ROUND;
        return round * Math.max(0.0, Math.min(1.0, into / 3.0)) * Math.max(0.0, Math.min(1.0, (lands - 0.6 - t) / 1.6));
    }

    private static double off(double[] a, double[] b) {
        return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }

    /** To the head's box as the clip turns it; where it looks where it likes, to the round it turns in. */
    private static double head(float[][] pose, double[] fist) {
        if (pose[StyleRig.HEAD][StylePoser.WEIGHT] < 0.5F) {
            return off(StyleRig.head(pose, 0.0, -4.0, 0.0), fist) - 0.27;
        }
        double least = 9.0;
        for (int x = -4; x <= 4; x++) {
            for (int y = -8; y <= 0; y++) {
                for (int z = -4; z <= 4; z++) {
                    least = Math.min(least, off(StyleRig.head(pose, x, y, z), fist));
                }
            }
        }
        return least;
    }

    private static double torso(float[][] pose, double[] fist) {
        double least = 9.0;
        for (int x = -4; x <= 4; x++) {
            for (int y = 0; y <= 12; y++) {
                for (int z = -2; z <= 2; z++) {
                    least = Math.min(least, off(StyleRig.torso(pose, x, y, z), fist));
                }
            }
        }
        return least;
    }

    private static double limb(float[][] pose, int part, double[] fist, double to) {
        double least = 9.0;
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int i = 0; i <= 12 * to; i++) {
                    least = Math.min(least, off(StyleRig.limb(pose, part, x, i / 12.0, z), fist));
                }
            }
        }
        return least;
    }

    /** To the middle of its own arm's elbow: the glass ends on the forearm. */
    private static double elbow(float[][] pose, double[] fist) {
        return off(StyleRig.limb(pose, StyleRig.LEFT_ARM, 0.0, 0.5, 0.0), fist);
    }

    /** No blow of the tremor is handed any darkness to draw with: only the arm that hauls somebody in and the plume in the idle hand are. */
    static void clean() throws Exception {
        for (java.lang.reflect.Method m : TremorArt.class.getDeclaredMethods()) {
            if (List.of("bubble", "shatter", "shock", "sweep", "burst", "rend", "end", "ruin", "web", "star").contains(m.getName())) {
                Check.that(!List.of(m.getParameterTypes()).contains(Ink.class), m.getName() + " draws no darkness");
            }
        }
        for (java.lang.reflect.Method m : TremorHorizon.class.getDeclaredMethods()) {
            Check.that(!List.of(m.getParameterTypes()).contains(Ink.class), "Horizon Breaker's " + m.getName() + " draws no darkness");
        }
        String fx = Files.readString(SRC.resolve("client/yami/YamiFx.java"));
        Check.that(fx.contains("Set.of(\"yami_quake_haul\", \"yami_quake_idle\", \"yami_quake_shown\")") && fx.contains("CLEAN.contains(clip) || quakes(clip)"),
            "no black on the hand through any other of its clips");
    }

    static void kit() throws Exception {
        String[][] want = {{"Black Quake", "[RMB]"}, {"Black Vortex", "[Z]"}, {"Black Hole", "[X]"}, {"Singularity", "[C]"}, {"Void Breaker", "[V]"},
            {"Earthrender", "[B]"}, {"Horizon Breaker", "[N]"}, {"World's End", "[M]"},
            {"The Hoard", "passive"}, {"Body of Darkness", "passive"}};
        Check.that(YamiKit.BOTH.size() == want.length, "both powers: eight moves and two passives");
        for (int i = 0; i < want.length; i++) {
            Check.that(YamiKit.BOTH.get(i).name().equals(want[i][0]) && YamiKit.BOTH.get(i).key().startsWith(want[i][1]), want[i][0] + " on " + want[i][1]);
        }
        // what each key presses is what it is listed as: the darkness's own moves with their own rests, then the quake's
        com.hexhaki.fruit.FruitMove[] does = {YamiKit.VORTEX, YamiKit.HOLE, YamiKit.SINGULARITY, YamiKit.VOID_BREAKER, YamiKit.EARTHRENDER, YamiKit.HORIZON, YamiKit.WORLDS_END};
        for (int i = 0; i < does.length; i++) {
            com.hexhaki.fruit.FruitMove listed = YamiKit.BOTH.get(i + 1);
            int key = i == 6 ? com.hexhaki.piece.server.SoruKit.M_SLOT : i == 5 ? com.hexhaki.piece.server.SoruKit.N_SLOT : listed.slot();
            Check.that(YamiKit.both(key) == does[i] && does[i].name().equals(listed.name()) && does[i].cooldown().equals(listed.cooldown()),
                listed.name() + " is what its key does");
        }
        Check.that(YamiKit.pressed(YamiKit.SINK.slot()) == YamiKit.SINK && YamiKit.pressed(com.hexhaki.piece.server.SoruKit.N_SLOT) == YamiKit.AWAKEN,
            "Sink and the awakening are the darkness's alone");
        Check.that(TremorClock.FULL == 140 && TremorClock.charge(140.0) == 1.0 && TremorClock.charge(70.0) == 0.5, "held seven seconds it is full");
        Check.that(TremorClock.FX == 1140 && TremorClock.LAST < 1170 && TremorClock.STAR < TremorClock.SEIZE && TremorClock.TEAR <= TremorClock.LAST, "its messages in thirty of their own");
        Check.that(YamiClock.LAST < TremorClock.FX, "none of them the darkness's");
        for (int i = 0; i < 10; i++) {
            double k = i / 10.0;
            Check.that(TremorClock.rend(k + 0.1) > TremorClock.rend(k) && TremorClock.tall(k + 0.1) > TremorClock.tall(k) && TremorClock.reach(k + 0.1) > TremorClock.reach(k), "held longer it goes farther");
        }
    }

    /** Who strikes stands on the ground with the whole body in the blow; in the sky and in the scenes the clip has the head as well. */
    static void clips() throws Exception {
        for (String name : new String[] {"jab", "charge", "brace", "blow", "haul", "wind", "rend", "land", "seize", "tear"}) {
            String clip = "yami_quake_" + name;
            Check.that(WalkLegs.yields(clip) && !WalkLegs.keeps(clip), clip + ": the legs are the walk's on the move");
            for (float t = 0.0F; t <= StylePoser.length(clip); t += 1.0F) {
                float[][] pose = StylePoser.sample(clip, t);
                double low = Math.min(low(pose, StyleRig.RIGHT_LEG), low(pose, StyleRig.LEFT_LEG));
                Check.that(low > -0.08 && low < 0.10, clip + " stands on the ground at " + t + ": " + low);
            }
            Check.that(!Files.readString(CLIPS.resolve(clip + ".json")).contains("\"head\""), clip + ": the head left to look where it looks");
        }
        for (String clip : new String[] {"yami_quake_end", "yami_quake_borne", "yami_quake_drift", "yami_quake_ruin", "yami_robbed"}) {
            Check.that(WalkLegs.keeps(clip) && !WalkLegs.yields(clip), clip + ": the legs are its own");
            Check.that(Files.readString(CLIPS.resolve(clip + ".json")).contains("\"head\""), clip + " has the head as well");
        }
        // the idle goes round by itself, and what is in the hands with it
        String idle = Files.readString(CLIPS.resolve("yami_quake_idle.json")).replace(" ", "");
        Check.that(idle.contains("\"endTick\":" + TremorClock.IDLES + ",") && idle.contains("\"isLoop\":true") && idle.contains("\"returnTick\":" + TremorClock.IDLE_UP + ","),
            "the idle's clip loops from where the hands are up");
        String keeps = Files.readString(SRC.resolve("client/yami/TremorIdle.java"));
        Check.that(keeps.split("lowered\\(", -1).length == 4 && keeps.contains("ALL.values().forEach(TremorIdle::lowered);") && !keeps.contains("ALL.remove("),
            "nobody is forgotten with their hands up");
        int at = 0;
        for (int t = 0; t < 600; t++) { // (the animation library: past the last tick, back to the one it returns to)
            Check.near(TremorClock.idle(t), at, 1.0E-9, "the idle's clock is its clip's at " + t);
            at = at + 1 > TremorClock.IDLES ? TremorClock.IDLE_UP : at + 1;
        }
        float[][] rent = StylePoser.sample("yami_quake_rend", TremorClock.RENDS);
        double[] fist = StyleRig.limb(rent, StyleRig.LEFT_ARM, 0.0, TremorClock.FIST, 0.0);
        Check.that(fist[1] < 1.2 && fist[2] > 0.3, "the fist is down and ahead as the ground goes up: " + fist[1] + ", " + fist[2]);
    }

    /** With nothing under them it is done another way: no stance, a slow sinking, and nothing thrown up out of a ground that is not there. */
    static void aloft() throws Exception {
        for (String name : new String[] {"charge", "jab", "blow", "down", "wind", "rend", "ruin", "seize", "tear"}) {
            String clip = "yami_quake_sky_" + name;
            Check.that(WalkLegs.keeps(clip) && !WalkLegs.yields(clip), clip + ": the legs are its own");
            Check.that(Files.readString(CLIPS.resolve(clip + ".json")).contains("\"head\"") == name.equals("ruin"), clip + ": the head left to look where it looks, but in the scene");
            String ground = TremorClock.grounded(clip);
            Check.that(ground.equals("yami_quake_" + (name.equals("down") ? "blow" : name)), clip + " is " + ground + " in the air");
            Check.that(Files.exists(CLIPS.resolve(ground + ".json")) && StylePoser.length(clip) == StylePoser.length(ground), clip + " lasts as long as " + ground);
        }
        for (float t = 12.0F; t <= 150.0F; t += 1.0F) {
            float[][] pose = StylePoser.sample("yami_quake_sky_charge", t);
            double right = low(pose, StyleRig.RIGHT_LEG);
            double left = low(pose, StyleRig.LEFT_LEG);
            Check.that(Math.min(right, left) > 0.03 && Math.abs(pose[StyleRig.BODY][4]) > 35.0F && pose[StyleRig.RIGHT_LEG][3] < -90.0F && pose[StyleRig.LEFT_LEG][3] > 5.0F,
                "nobody stands on the air at " + t + ": " + right + ", " + left);
        }
        double v = -1.2;
        for (int i = 0; i < 12; i++) {
            v = TremorClock.sinks(v);
        }
        Check.near(v, -TremorClock.SINKS, 1.0E-6, "a fall is caught, and goes on slowly");
        Check.that(TremorClock.sinks(0.4) == 0.4, "a jump is not cut short");
        for (int t = 0; t < 200; t++) { // (the server counts whoever does not go down by a thirty-second of a block in a tick as floating: eighty ticks of it)
            Check.that(TremorClock.bobs(t) <= 0.0 && TremorClock.bobs(t) >= -TremorClock.SINKS, "held in their place");
        }
        Check.that(TremorClock.bobs(20) - TremorClock.bobs(19) < -0.03125 && TremorClock.SINKS > 0.03125, "and never taken for somebody flying");
        String moves = Files.readString(SRC.resolve("server/TremorMoves.java"));
        int seen = moves.split("TremorClock\\.REND,", -1).length - 1;
        Check.that(moves.contains("Vec3 ground = footing(player);\n        if (ground != null) {\n            broken(player, ground, blow, back);"), "only the ground somebody stands on breaks");
        Check.that(moves.split("broken\\((this\\.)?player, ground, ", -1).length == 3
            && moves.contains("Vec3 ground = this.body.m_20069_() || Decks.onShip(this.body) ? null : ItoMoves.ground(this.level, at, 0.5, 1.5);\n                if (ground != null && this.hole) {"),
            "or the land somebody is slammed into: never water, never a deck");
        Check.that(seen == 1, "the ground breaks in one place alone: " + seen);
    }

    /**
     * Horizon Breaker: tapped it takes those in the air, held it reaches farther and wider and takes those on the ground as well; the hand is
     * high as it shuts and down behind them as it rips; what falls leaves no line along the land, and no plate of it comes down outside what it hits.
     */
    static void horizon() throws Exception {
        for (int i = 0; i < 10; i++) {
            double k = i / 10.0;
            Check.that(TremorClock.torn(k + 0.1) > TremorClock.torn(k) && TremorClock.spread(k + 0.1) > TremorClock.spread(k) && TremorClock.high(k + 0.1) > TremorClock.high(k), "held longer it goes farther");
        }
        Check.that(TremorClock.TEAR_FELLS > 0.0 && TremorClock.TEAR_FELLS < 1.0 && TremorClock.SEIZE_LEAST > TremorClock.SEIZE_SHUTS && TremorClock.spread(1.0) < Math.PI / 2.0, "a tap is not a hold, and nobody behind them is hit");
        Check.near(TremorClock.lands(0.0), 1.0, 1.0E-9, "off the ground by a little");
        Check.that(TremorClock.lands(40.0) == TremorClock.lands(400.0) && TremorClock.lands(40.0) < 1.7 && TremorClock.lands(12.0) > TremorClock.lands(4.0), "harder the higher, up to a point");
        Check.that(TremorClock.high(1.0) + TremorClock.TEAR_DEEP < TremorClock.HAULS * TremorClock.HAULED, "all the way down in the time there is");
        for (String sky : new String[] {"", "sky_"}) {
            double[] up = StyleRig.limb(StylePoser.sample("yami_quake_" + sky + "seize", 12.0F), StyleRig.LEFT_ARM, 0.0, TremorClock.FIST, 0.0);
            double[] down = StyleRig.limb(StylePoser.sample("yami_quake_" + sky + "tear", TremorClock.TEARS), StyleRig.LEFT_ARM, 0.0, TremorClock.FIST, 0.0);
            Check.that(up[1] > 1.55 && down[1] < up[1] - 0.45 && down[2] < 0.1, sky + "the hand high, and ripped down behind: " + up[1] + ", " + down[1] + ", " + down[2]);
        }
        for (double k : new double[] {0.0, 0.5, 1.0}) {
            double reach = TremorClock.torn(k);
            double spread = TremorClock.spread(k);
            double[] floors = new double[TremorHorizon.plates()];
            for (int i = 0; i < floors.length; i++) {
                double[] on = TremorHorizon.plate(i, 0.0, 1.0, reach, spread);
                Check.that(Math.hypot(on[0], on[1]) <= reach && Math.abs(Math.atan2(on[0], on[1])) <= spread, "every plate comes down where it hits: " + i);
            }
            double last = 0.0;
            for (double t = 0.0; t <= 12.0; t += 0.25) {
                Check.that(TremorHorizon.fallen(0.2, t) >= TremorHorizon.fallen(0.9, t) && TremorHorizon.fallen(0.9, t) >= last, "the near end first, and only down");
                last = TremorHorizon.fallen(0.9, t);
            }
            Check.near(last, 1.0, 1.0E-9, "all of it down");
            double[] eye = {-9.0, 3.0, -8.0};
            double[] feet = {-eye[0], -eye[1], -eye[2]};
            java.util.Arrays.fill(floors, feet[1]);
            for (double t = 0.0; t <= TremorHorizon.LIFE; t += 0.5) {
                double now = t;
                TremorHorizon.torn(new TremorHaki(), (xyz, uv, rgb, alpha) -> {
                    double top = -99.0;
                    double wide = 0.0;
                    for (int c = 0; c < 4; c++) {
                        top = Math.max(top, xyz[c * 3 + 1] - feet[1]);
                        wide = Math.max(wide, Math.hypot(xyz[c * 3] - xyz[0], xyz[c * 3 + 2] - xyz[2]));
                    }
                    Check.that(alpha < 0.02 || top > 0.3 || wide < 3.0, "nothing drawn along the floor at " + now + ": " + wide + " wide, " + top + " up");
                }, feet, 0.0, 1.0, reach, spread, TremorClock.sheet(k), floors, t, t, 5);
            }
        }
        String moves = Files.readString(SRC.resolve("server/TremorMoves.java"));
        String hauled = moves.substring(moves.indexOf("static final class Hauled"), moves.indexOf("M: World's End", moves.indexOf("static final class Hauled")));
        Check.that(hauled.contains("BossGuard.immovable(body) || !CrowdControl.allow(body, player, TremorClock.HAULED)") && hauled.contains("!held.m_7500_()"),
            "a boss keeps its place, nobody is held without end, and a creative player keeps their flight");
    }

    private static double low(float[][] pose, int leg) {
        double least = 9.0;
        for (int x = -2; x <= 2; x += 4) {
            for (int z = -2; z <= 2; z += 4) {
                least = Math.min(least, StyleRig.limb(pose, leg, x, 1.0, z)[1]);
            }
        }
        return least;
    }

    /** World's End: up, over, down and through, one way all along, never faster than a server lets somebody go, never hanging there as if they flew. */
    static void fallen() throws Exception {
        Check.that(TremorScenes.END_LEAPS < TremorScenes.END_TOP && TremorScenes.END_TOP < TremorScenes.END_TAKES && TremorScenes.END_TAKES < TremorScenes.END_CRACKS
            && TremorScenes.END_CRACKS < TremorScenes.END_DROPS && TremorScenes.END_DROPS < TremorScenes.END_STRIKES && TremorScenes.END_STRIKES < TremorScenes.END_BREAKS
            && TremorScenes.END_BREAKS + TremorScenes.END_FLIES < TremorScenes.END_LANDS && TremorScenes.END_LANDS < TremorScenes.END_STANDS
            && TremorScenes.END_STANDS < TremorScenes.END_OVER, "off, up, the quake, the cracks, down, in, still, all of it, the ground, on their feet, over");
        Check.near(StylePoser.length("yami_quake_end"), TremorScenes.END_OVER, 1.0, "the clip is as long as the scene");
        Check.that(TremorScenes.END_BREAKS - TremorScenes.END_STRIKES >= 36 && TremorScenes.PRESSES[TremorScenes.PRESSES.length - 1] + 3 <= TremorScenes.END_BREAKS - TremorScenes.END_STRIKES
            && TremorScenes.END_BREAKS < TremorScenes.END_FLOATS && TremorScenes.END_LANDS - TremorScenes.END_FLOATS >= 100, "the fist is pressed in for two seconds, and the way down takes its time");
        double most = TremorScenes.END_HIGH;
        Check.that(most >= 90.0 && TremorScenes.meets(most) >= 30.0, "high up, and the fist meets the air high over the land");
        double rim = TremorScenes.END_RIM;
        Check.that(rim > TremorClock.END_SIZE + 2.0, "clear of what the blow leaves");
        // {far, high, deep}, and where they come down; null: nobody knows, and they hang there
        double[][] ways = {{0.0, most, 0.0}, {TremorScenes.END_FAR, most, TremorScenes.END_DEEP}, {TremorScenes.END_FAR, most, -TremorScenes.END_DEEP}, {TremorScenes.END_CLEARS, most, -8.0}, {0.0, TremorScenes.END_LEAST, 0.0}};
        double[][] homes = {{0.0, 0.0, -rim}, {0.0, 0.0, 0.0}, {rim, -20.0, 10.0}, {30.0, 2.0, 60.0}, {0.0, 0.0, 0.0}, null};
        for (double[] w : ways) {
            for (double[] home : homes) {
                double[] at = new double[3];
                double[] was = new double[3];
                TremorScenes.fallen(0.0, w[0], w[1], w[2], home, was);
                Check.that(was[0] == 0.0 && was[1] == 0.0 && was[2] == 0.0, "from where they stand");
                for (int t = 1; t <= TremorScenes.END_OVER; t++) {
                    TremorScenes.fallen(t, w[0], w[1], w[2], home, at);
                    double step = Math.sqrt((at[0] - was[0]) * (at[0] - was[0]) + (at[1] - was[1]) * (at[1] - was[1]) + (at[2] - was[2]) * (at[2] - was[2]));
                    Check.that(step < 9.0, "no step a server takes back at " + t + ": " + step);
                    Check.that(t <= TremorScenes.END_BREAKS || step < 1.6, "never there at once: they drift at " + t + ": " + step);
                    Check.that(t <= TremorScenes.END_TOP ? at[1] >= was[1] - 0.06 : t > TremorScenes.END_BREAKS && t <= TremorScenes.END_FLOATS || at[1] <= was[1] + 0.06, "up, and then only down but for the recoil at " + t);
                    if (t == TremorScenes.END_STRIKES) {
                        Check.near(at[2], w[0], 1.0E-9, "over the place");
                        Check.near(at[1], w[2] + TremorScenes.meets(w[1] - w[2]), 1.0E-9, "up in the air over it");
                    }
                    System.arraycopy(at, 0, was, 0, 3);
                }
                if (home != null) {
                    Check.that(Math.abs(at[0] - home[0]) + Math.abs(at[1] - home[1]) + Math.abs(at[2] - home[2]) < 1.0E-6, "down where there is room for them, and nowhere else");
                }
            }
        }
        double cracked = 0.0;
        double[] rimmed = {0.0, 0.0, 14.0 - rim};
        for (double t = 0.0; t <= TremorScenes.END_OVER; t += 0.5) {
            Check.that(TremorScenes.cracked(t) >= cracked && TremorScenes.endShake(t) >= 0.0 && TremorScenes.endShake(t) < 4.0, "the sky only cracks further at " + t);
            cracked = TremorScenes.cracked(t);
            double[] at = new double[3];
            TremorScenes.fallen(t, 14.0, most, 0.0, rimmed, at);
            double[] shot = new double[7];
            TremorScenes.end(t, at, 14.0, most, 0.0, rimmed, shot);
            double off = Math.sqrt(Math.pow(shot[0] - at[0], 2) + Math.pow(shot[1] - at[1] - 0.9, 2) + Math.pow(shot[2] - at[2], 2));
            Check.that(off > 1.1 && off < 62.0 && shot[6] > 40.0 && shot[6] < 80.0 && shot[1] > (t < TremorScenes.END_TOP || t > TremorScenes.END_DROPS ? 0.2 : 20.0), "the camera is off them, near enough for them to be drawn, and over the ground at " + t + ": " + off);
        }
        // from the blow to the landing the picture is of what it has done, never of them on their way down, wherever that is
        for (double[] w : ways) {
            for (double[] home : homes) {
                if (w[1] < most || home != null && Math.hypot(home[0], home[2] - w[0]) < rim - 1.0) {
                    continue;
                }
                double[] at = new double[3];
                double[] shot = new double[7];
                for (double t = TremorScenes.END_BREAKS + TremorScenes.END_FLIES; t < TremorScenes.END_LANDS; t += 0.5) {
                    TremorScenes.fallen(t, w[0], w[1], w[2], home, at);
                    TremorScenes.end(t, at, w[0], w[1], w[2], home, shot);
                    double[] look = {shot[3] - shot[0], shot[4] - shot[1], shot[5] - shot[2]};
                    double[] them = {at[0] - shot[0], at[1] + 0.9 - shot[1], at[2] - shot[2]};
                    double away = Math.sqrt(them[0] * them[0] + them[1] * them[1] + them[2] * them[2]);
                    double cos = (look[0] * them[0] + look[1] * them[1] + look[2] * them[2]) / away / Math.sqrt(look[0] * look[0] + look[1] * look[1] + look[2] * look[2]);
                    Check.that(Math.hypot(shot[3], shot[5] - w[0]) < 1.0 && shot[4] > w[2] - 4.0 && shot[4] < w[2] + 8.0, "the look is on the place at " + t);
                    Check.that(away > 6.0 && Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, cos)))) > 25.0, "and they are not in the middle of it at " + t + ": " + away);
                    Check.that(shot[1] > w[2] + 3.5, "over the land at " + t);
                }
            }
        }
        Check.near(cracked, 1.0, 1.0E-9, "all of it");
        // over in the air, head first as they fall and for as long as the fist is pressed in; upright on the way down, and on their feet on the ground
        Check.that(Math.abs(StylePoser.sample("yami_quake_end", 52.0F)[StyleRig.BODY][3]) < 60.0F && StylePoser.sample("yami_quake_end", 94.0F)[StyleRig.BODY][3] < -140.0F, "slowly over, and head first");
        for (float t = TremorScenes.END_STRIKES; t <= TremorScenes.END_BREAKS; t++) {
            Check.that(StylePoser.sample("yami_quake_end", t)[StyleRig.BODY][3] < -140.0F, "the fist is on its way through the air at " + t);
        }
        for (float t = TremorScenes.END_FLOATS + 2; t <= TremorScenes.END_LANDS; t += 4.0F) {
            Check.that(Math.abs(StylePoser.sample("yami_quake_end", t)[StyleRig.BODY][3]) < 20.0F, "upright as they drift down at " + t);
        }
        for (float t = TremorScenes.END_LANDS + 2; t <= TremorScenes.END_OVER; t += 2.0F) {
            float[][] pose = StylePoser.sample("yami_quake_end", t);
            double low = Math.min(low(pose, StyleRig.RIGHT_LEG), low(pose, StyleRig.LEFT_LEG));
            Check.that(low > -0.10 && low < 0.12, "on the ground at " + t + ": " + low);
        }
        String film = Files.readString(SRC.resolve("client/yami/TremorFilm.java"));
        Check.that(film.contains("TremorScenes.fallen(t, run.far, run.high, run.deep, home(run), at);"), "the film has them where the scene does");
        // a ship: her own yards neither keep anybody on her deck nor hold them on the way down, on both sides; and it is her deck, as she lies by then
        String decks = Files.readString(SRC.resolve("fleet/Decks.java"));
        String moves = Files.readString(SRC.resolve("server/TremorMoves.java"));
        Check.that(decks.contains("st.passes >= 0 ? st.passes : st.shoveFrom") && decks.contains("state(e).passes >= 0"), "nothing of the ship they left holds them or pushes them");
        Check.that(film.contains("static int passes(LocalPlayer self)") && Files.readString(SRC.resolve("client/yami/TremorFx.java")).contains("Decks.state(self).passes = TremorFilm.passes(self);")
            && moves.contains("Decks.state(this.player).passes = through ?") && moves.contains("Decks.state(this.player).passes = -1;"), "both sides say so, and both take it back");
        Check.that(film.contains("ship.frame.toWorld(run.spot[0], run.spot[1], run.spot[2], w);") && moves.contains("Lines.sky(player, TremorScenes.END_HIGH)"), "down on her deck wherever she is, and a ceiling of hers is no open sky");
        Check.that(!moves.contains("private void settled()"), "nobody is put in the middle of it");
    }

    static void scenes() throws Exception {
        Check.that(TremorScenes.THROW < TremorScenes.COVERED && TremorScenes.COVERED < TremorScenes.BEATS[0] && TremorScenes.BEATS[TremorScenes.BEATS.length - 1] < TremorScenes.STILL
            && TremorScenes.STILL < TremorScenes.OFF && TremorScenes.OFF < TremorScenes.LAUGH && TremorScenes.LAUGH < TremorScenes.CLOSES && TremorScenes.CLOSES < TremorScenes.DIES
            && TremorScenes.DIES < TremorScenes.OVER, "thrown, settled, struck from beneath, still, off, the laugh, the hands closed, the robbed one dead");
        Check.that(!TremorScenes.covered(TremorScenes.THROW - 1) && TremorScenes.covered(TremorScenes.STILL) && !TremorScenes.covered(TremorScenes.OFF + 12), "both are under the cloth in the middle of it alone");
        Check.that(TremorScenes.shown(TremorScenes.STILL) < 0.01 && TremorScenes.shown(TremorScenes.LAUGH) > 0.9, "the hands are empty until it is off");
        Check.that(TremorScenes.FACE < TremorScenes.WIND && TremorScenes.WIND < TremorScenes.PUNCH && TremorScenes.PUNCH < TremorScenes.BREAK && TremorScenes.BREAK < TremorScenes.RUIN_HOME
            && TremorScenes.RUIN_HOME < TremorScenes.RUIN_OVER, "the fist, the face, the blow, the break, and home");
        Check.near(StylePoser.length("yami_theft"), TremorScenes.OVER, 4.0, "the thief's clip is as long as the scene");
        String film = Files.readString(SRC.resolve("client/yami/TremorFilm.java"));
        String theft = Files.readString(SRC.resolve("server/TremorTheft.java"));
        Check.that(film.contains("public static float[][] robbed(") && film.contains("Run run = of(body.m_19879_(), partial);")
            && Files.readString(SRC.resolve("client/fx/Tumbles.java")).contains("TremorFilm.robbed(body, partial)"), "one of the townsfolk stands there as a player would");
        Check.that(theft.contains("PieceEntities.CIVILIAN.get()") && theft.contains("if (run.source != null) {"), "on an operator's word somebody comes for it, and nobody is wanted for their death");
        // the power is the thief's, the fruit is the world's: gone from the robbed one, and in a chest again some day
        com.hexhaki.piece.treasure.FruitLedger ledger = new com.hexhaki.piece.treasure.FruitLedger();
        String gura = com.hexhaki.fruit.Fruit.GURA.name();
        java.util.UUID robbed = new java.util.UUID(1, 2);
        int rank = com.hexhaki.piece.treasure.FruitLedger.rank(gura);
        ledger.eaten(gura, robbed);
        Check.that(!ledger.free(rank).contains(gura) && ledger.mayEat(gura, robbed) == com.hexhaki.piece.treasure.FruitLedger.REFUSE, "one of it in a world while somebody has it");
        Check.that(ledger.lost(gura, robbed) && ledger.free(rank).contains(gura) && ledger.mayEat(gura, null) == com.hexhaki.piece.treasure.FruitLedger.CLAIM, "stolen, it is free to be found");
        Check.that(ledger.map(gura, robbed, 100, 100) && ledger.unplaced().contains(gura), "in a chest under somebody's X");
        Check.that(theft.contains("FruitServer.removeFruit(robbed);") && theft.contains(".lost(Tremor.FRUIT, robbed.m_20148_())") && !theft.contains(".claim(") && !theft.contains(".eaten(")
            && !Files.readString(SRC.resolve("server/TreasureServer.java")).contains("Tremor."), "and the thief never stands in the world's ledger for it");
        Check.that(theft.contains("!run.taken && (run.robbed.m_213877_()"), "the scene goes on to its end when the dead are gone before it is");
    }

    /**
     * World's End from the deck of every ship there is: her yards, tops and roofs over the spots one can stand on, which the leap goes through with
     * her left out of it ({@link com.hexhaki.piece.fleet.DeckState#passes}); and her planks hold whoever comes down the last of the way onto them.
     */
    static void rigging() {
        int held = 0;
        int spots = 0;
        for (String id : com.hexhaki.piece.fleet.ShipTypes.IDS) {
            com.hexhaki.piece.fleet.ShipType type = com.hexhaki.piece.fleet.ShipTypes.get(id);
            com.hexhaki.piece.fleet.DeckMover.Hull[] hull = {new com.hexhaki.piece.fleet.DeckMover.Hull(type, new com.hexhaki.piece.fleet.Frame(0.0, 0.0, 0.0, 0.0), 1)};
            com.hexhaki.piece.fleet.DeckMover mover = new com.hexhaki.piece.fleet.DeckMover();
            com.hexhaki.piece.fleet.DeckSolver solver = new com.hexhaki.piece.fleet.DeckSolver();
            int here = 0;
            double[] at = new double[3];
            for (double x = type.minX + 1.0; x < type.maxX; x += 1.3) {
                for (double z = type.minZ + 1.0; z < type.maxZ; z += 1.3) {
                    double floor = solver.floorUnder(type, x, type.deckY + 0.4, z, 0.3, 0.8);
                    if (Double.isNaN(floor) || !type.inside(x, floor + 0.1, z, -0.4) || solver.penetration(type, x, floor + 0.02, z, 0.3, 1.8) > 0.001) {
                        continue;
                    }
                    here++;
                    hull[0].frame().toWorld(x, floor, z, at);
                    mover.collide(hull, 1, at[0], at[1], at[2], 0.3, 1.8, 0.0, TremorScenes.END_HIGH, 0.0, true, 0.6);
                    held += mover.my < TremorScenes.END_HIGH - 1.0E-6 ? 1 : 0;
                    mover.collide(hull, 1, at[0], at[1] + 0.9 * TremorClock.ALIGHTS, at[2], 0.3, 1.8, 0.0, -2.0, 0.0, false, 0.6);
                    Check.that(mover.landed && mover.my > -0.9 * TremorClock.ALIGHTS - 0.02, id + ": her planks hold them at " + x + " " + z + ": " + mover.my);
                }
            }
            Check.that(here > 0, id + ": there is a deck to stand on");
            spots += here;
        }
        System.out.println("World's End: " + held + " of " + spots + " spots on the ships' decks have something of hers overhead");
        Check.that(held > 0, "the rigging is there to be passed");
    }

    /** Whoever winds up a blow turns under their own eyes: the face looks ahead in every clip that leaves the head alone. */
    static void gaze() throws Exception {
        try (java.util.stream.Stream<Path> all = Files.list(CLIPS)) {
            for (Path file : all.filter(f -> f.getFileName().toString().startsWith("yami_quake_")).sorted().toList()) {
                String clip = file.getFileName().toString().replace(".json", "");
                Check.that(Gaze.ahead(clip) != Files.readString(file).contains("\"head\""), clip + ": the eyes stay ahead, or the clip has the head");
            }
        }
        Check.that(!Gaze.ahead("yami_vortex") && !Gaze.ahead("gura_ultimate") && !Gaze.ahead(null), "no other clip's");
        float[][] wound = StylePoser.sample("yami_quake_charge", 60.0F);
        Check.that(wound[StyleRig.BODY][4] > 30.0F, "the body is wound up");
        // the game turns the body one way and the model the other (it is drawn upside down): the head's turn has the body's own sign to undo it
        Check.near(Gaze.over(0.0F, wound[StyleRig.BODY][4]), wound[StyleRig.BODY][4], 1.0E-6, "and the head undoes all of it");
        float[][] scene = StylePoser.sample("yami_quake_ruin", TremorScenes.FACE + 8.0F);
        Check.that(scene[StyleRig.HEAD][4] * scene[StyleRig.BODY][4] >= 0.0F, "as the scene's own clip does");
        String pull = Files.readString(SRC.resolve("client/sword/WifiPull.java"));
        Check.that(pull.contains("GazeAhead.move(id, name);"), "every clip that begins is told to it");
    }

    /** The ground breaks: before the blow, as far as it goes and no farther, in pieces thrown up and set down where they were, and no spike of it anywhere. */
    static void ground() throws Exception {
        TremorBend.Blow[] blows = {TremorClock.jabbed(0.0, 1.0, 7), TremorClock.struck(0.0, 1.0, 0.0, 8), TremorClock.struck(0.6, 0.8, 1.0, 9), TremorClock.rent(1.0, 0.0, 0.5, 10),
            TremorClock.ruined(0.0, 1.0, 11), TremorClock.ended(1.0, 12)};
        for (double k : new double[] {0.0, 1.0}) { // (Horizon Breaker's are smaller than any of them: a hop ahead of them, and a dent where somebody lands)
            Check.that(TremorClock.jolted(0.0, 1.0, k, 3).deep() < TremorClock.jabbed(0.0, 1.0, 3).deep() && TremorClock.landed(k, 3).reach() < 5.0 && TremorClock.landed(k, 3).spread() > 3.0, "small: " + k);
        }
        double before = 0.0;
        for (TremorBend.Blow b : blows) {
            String what = "reach " + b.reach();
            double ox = 1000.3;
            double oz = -2000.8;
            int moved = 0;
            int deepest = 0;
            int highest = 0;
            int spikes = 0;
            boolean round = b.spread() > 3.0;
            int far = (int) b.reach() + 8;
            for (int x = -far; x <= far; x++) {
                for (int z = -far; z <= far; z++) {
                    int at = TremorBend.at(b, ox, oz, 1000 + x, -2001 + z);
                    Check.that(at == TremorBend.at(b, ox, oz, 1000 + x, -2001 + z) && at >= -TremorBend.SINKS && at <= TremorBend.LIFTS, "the same for everyone, and within bounds");
                    if (at == 0) {
                        continue;
                    }
                    moved++;
                    deepest = Math.min(deepest, at);
                    highest = Math.max(highest, at);
                    double px = 1000 + x + 0.5 - ox;
                    double pz = -2001 + z + 0.5 - oz;
                    double d = Math.hypot(px, pz);
                    Check.that(d < b.reach() + 6.0 && (round || d >= TremorBend.NEAR && px * b.dx() + pz * b.dz() > -1.0), what + ": ahead, within reach, not under the feet: " + d);
                    int around = 0;
                    for (int[] o : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                        around = Math.max(around, TremorBend.at(b, ox, oz, 1000 + x + o[0], -2001 + z + o[1]));
                    }
                    spikes += at - around >= 3 ? 1 : 0;
                }
            }
            Check.that(moved > before * 0.3 && moved > 40 && moved < 3400, what + ": so much of it moves: " + moved);
            Check.that(spikes <= moved / 250, what + ": nothing stands up out of it alone: " + spikes);
            Check.that(deepest <= -Math.round(b.deep() * 0.7) && (b.deep() < 2.0 || highest >= 1), what + ": it sinks and is heaved up: " + deepest + ", " + highest);
            before = round ? before : moved;
            List<TremorBend.Piece> pieces = TremorBend.pieces(b, ox, oz);
            double life = TremorBend.life(pieces);
            int whole = 0;
            int most = 0;
            for (TremorBend.Piece p : pieces) {
                whole += p.single() ? 0 : 1;
                Check.that(p.columns().length == 2 || p.columns().length >= 8, "pieces of ground, and single blocks");
                Check.that(p.single() || p.columns().length <= 130, "none as wide as a house");
                double end = p.delay() + p.flight() + 0.4 * p.flight();
                Check.that(!p.there(p.delay()) && !p.there(end) && Math.abs(p.lift(end)) < 1.0E-9, "up, and down again");
                Check.that(p.single() || Math.abs(p.lift(p.delay() + p.flight())) < 1.0E-6 && Math.abs(p.tip(p.delay() + p.flight())) < 1.0E-6, "it comes down flat where it was");
                Check.that(p.lift(p.delay() + 0.5 * p.flight()) <= 1.7 + 1.6 * b.deep() && Math.hypot(p.x() - ox, p.z() - oz) < b.reach() + 1.0, "no higher and no farther than the blow is hard");
            }
            for (double t = 0.0; t < life; t += 1.0) {
                int drawn = 0;
                for (TremorBend.Piece p : pieces) {
                    drawn += p.there(t) ? p.columns().length / (p.single() ? 2 : 1) : 0;
                }
                most = Math.max(most, drawn);
            }
            Check.that(whole >= 2 && most <= 900, what + ": " + whole + " pieces, " + most + " blocks at once");
            Check.that(life < 90.0, what + " is over in time: " + life);
        }
        TremorBend.Blow jumps = TremorClock.shaken(1.0, 5);
        Check.that(TremorBend.at(jumps, 0.5, 0.5, 0, 0) == 0 && TremorBend.pieces(jumps, 0.5, 0.5).stream().allMatch(p -> p.lift(p.delay() + 0.5 * p.flight()) < 2.8), "before it goes off the ground only jumps");
        for (double[] one : TremorSea.spouts(TremorClock.ruined(0.0, 1.0, 3))) {
            Check.that(one[TremorSea.Z] > 0.0 && Math.hypot(one[TremorSea.X], one[TremorSea.Z]) <= 46.0, "the sea goes up ahead");
        }
        // one place alone moves the real ground, and only where the world lets it; what is bent is not bent again until it has grown back
        String bend = Files.readString(SRC.resolve("server/GroundBend.java"));
        Check.that(bend.contains("if (YamiHole.terrain(level)) {") && bend.contains("if (Scars.holds(level, pos)) {") && bend.contains("scars.room()"), "the real ground: asked for, once, a few blocks a tick");
        Check.that(Files.readString(SRC.resolve("server/GuraUltimate.java")).contains("GroundBend.column(scars,"), "the Gura's ultimate moves its own with the same hands");
    }

    /** The light sits on a skin's own eyes, wherever they are painted. */
    static void eyes() {
        int skin = 0xC89878;
        for (int row = 3; row <= 5; row++) {
            int[] face = new int[64];
            java.util.Arrays.fill(face, skin);
            for (int side = 0; side < 2; side++) {
                face[row * 8 + (side == 0 ? 1 : 6)] = 0xFFFFFF;
                face[row * 8 + (side == 0 ? 2 : 5)] = 0x30507A;
            }
            double[] eyes = SkinEyes.of(face);
            Check.that(eyes[SkinEyes.TOP] == row && eyes[SkinEyes.LOW] == row + 1 && eyes[SkinEyes.OUTER] == 1.0 && eyes[SkinEyes.IRIS] == 2.0, "the eyes found in row " + row);
        }
        int[] blank = new int[64];
        java.util.Arrays.fill(blank, skin);
        Check.that(java.util.Arrays.equals(SkinEyes.of(blank), SkinEyes.usual()), "where there are none, where most have them");
        boolean[] over = new boolean[64];
        double bare = SkinEyes.before(SkinEyes.usual(), over);
        over[4 * 8 + 1] = true;
        Check.that(SkinEyes.before(SkinEyes.usual(), over) > bare, "before a fringe that hangs over them");
    }

    private interface Draw {
        void at(TremorHaki haki, Glass glass, double t);
    }

    /** Each effect over its life: every corner finite, and no more pieces than a full server can draw. */
    static void drawn() {
        int[][] most = {
            most("the bubble", 30, (h, g, t) -> TremorArt.bubble(h, g, 1, 1, 4, TremorClock.ROUND, 1.0, t, 3)),
            most("a blow", 60, (h, g, t) -> TremorArt.shatter(h, g, 0, 1, 6, 0, 0, 1, TremorClock.size(1.0), TremorClock.HOLDS, t, 0, t, 3)),
            most("the ground torn", TremorArt.RENT, (h, g, t) -> TremorArt.rend(h, g, 0, 1, 6, 0, 0, 1, 5.0, t, 0, t, 3)),
            most("the end", TremorArt.ENDS, (h, g, t) -> TremorArt.end(h, g, 0, 21, 0, 0, 0, 12, TremorClock.END_SIZE, t, t, 3)),
            most("the full charge", TremorArt.RUINS, (h, g, t) -> TremorArt.ruin(h, g, 0, 1, 6, 0, 0, 1, TremorScenes.CRACKED, TremorScenes.RUIN_REACH, TremorScenes.RUIN_SPEED,
                TremorScenes.BREAK - TremorScenes.PUNCH, t, 0, t, 3)),
            most("the sky held", TremorClock.SEIZE_MOST, (h, g, t) -> TremorHorizon.seized(h, g, new double[] {1, 1, 6}, new double[] {1, -1, 6}, 0, 1, Math.min(1.0, t / TremorClock.SEIZE_FULL), t, t, 3)),
            most("the sky ripped down", TremorHorizon.LIFE, (h, g, t) -> TremorHorizon.torn(h, g, new double[] {1, -1, 6}, 0, 1, TremorClock.torn(1.0), TremorClock.spread(1.0), TremorClock.sheet(1.0),
                new double[] {-1, -1, -1, 2, -5, Double.NaN}, t, t, 3)),
        };
        int[][] may = {{20, 40}, {700, 60}, {700, 60}, {1400, 90}, {1400, 120}, {700, 60}, {1400, 90}};
        for (int i = 0; i < most.length; i++) {
            Check.that(most[i][0] <= may[i][0] && most[i][1] <= may[i][1], "light to draw: " + most[i][0] + " panes and " + most[i][1] + " bolts, of " + may[i][0] + " and " + may[i][1] + " (" + i + ")");
        }
    }

    private static int[] most(String what, double until, Draw draw) {
        int[] count = {0};
        boolean[] fine = {true};
        Glass glass = (xyz, uv, rgb, alpha) -> {
            count[0]++;
            for (double v : xyz) {
                fine[0] &= Double.isFinite(v) && Math.abs(v) < 400.0;
            }
            for (float v : uv) {
                fine[0] &= v >= -0.0001F && v <= 1.0001F;
            }
            fine[0] &= Double.isFinite(alpha) && alpha >= 0.0;
        };
        int panes = 0;
        int bolts = 0;
        TremorHaki haki = new TremorHaki();
        for (double t = 0.0; t <= until; t += 0.5) {
            count[0] = 0;
            haki.clear();
            draw.at(haki, glass, t);
            panes = Math.max(panes, count[0]);
            bolts = Math.max(bolts, haki.bolts.size());
        }
        Check.that(fine[0] && panes > 0, what + " is drawn, every corner of it finite and on the picture");
        return new int[] {panes, bolts};
    }
}
