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

import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.yami.DarkArt;
import com.hexhaki.piece.yami.TremorArt;
import com.hexhaki.piece.yami.TremorBend;
import com.hexhaki.piece.yami.TremorClock;
import com.hexhaki.piece.yami.TremorHaki;
import com.hexhaki.piece.yami.TremorHorizon;
import com.hexhaki.piece.yami.TremorScenes;
import com.hexhaki.piece.yami.TremorSea;
import com.hexhaki.piece.yami.TremorSky;

/** The stolen tremor of the Yami Yami no Mi, whole, frame by frame: fist, jab, blow, engulf. */
public final class TremorShots extends MoveScene {
    private static final int SEED = 53;

    public static void main(String[] args) throws Exception {
        run(args, TremorShots::new);
    }

    @Override
    float[][] pose(String clip, double tick) {
        synchronized (TremorShots.class) { // (the poses are kept in one shared map)
            float[][] pose = StylePoser.sample(clip, (float) tick);
            if (pose != null && com.hexhaki.piece.style.Gaze.ahead(clip)) { // (client/GazeAhead)
                pose[1][4] = com.hexhaki.piece.style.Gaze.over(0.0F, pose[0][4]);
                pose[1][StylePoser.WEIGHT] = 1.0F;
            }
            return pose;
        }
    }

    /** How far ahead the end of everything falls. */
    private static final double END_FAR = 14.0;
    /** How high up the blows in the air are shown. */
    private static final double SKY = 11.0;

    /** Who flies ahead of Horizon Breaker: where, and how high. */
    private static final double[][] FLYERS = {{-2.5, 9.0, 13.0}, {5.5, 12.0, 17.0}, {1.5, 7.0, 9.0}};

    /** On which tick the sky is let go of and ripped down, and on which somebody of them starts to fall. */
    private static int rips(String move) {
        return move.equals("tug") ? 9 : 36;
    }

    private static double reached(String move) {
        return TremorClock.torn(move.equals("tug") ? 0.0 : 1.0);
    }

    private static double downs(String move, int i) {
        return rips(move) + TremorClock.TEARS + TremorClock.TEAR_OVER * Math.min(1.0, Math.hypot(FLYERS[i][0], FLYERS[i][2]) / reached(move));
    }

    private void look(double ex, double ey, double ez, double ax, double ay, double az, double wide) {
        this.eye = new double[] {ex, ey, ez};
        this.at = new double[] {ax, ay, az};
        this.wide = wide;
    }

    private void clip(String name, double tick) {
        this.clip = name;
        this.tick = tick;
    }

    @Override
    void set(String move, int t) {
        if (move.startsWith("pose_")) { // a clip alone, near by
            this.look(-3.0, 1.9, 2.9, 0.0, 1.05, 0.0, 46.0);
            this.clip("yami_quake_" + move.substring(5), t);
            this.seen();
            return;
        }
        switch (move) {
            case "fist" -> {
                this.look(2.6, 2.0, 1.4, 0.2, 1.3, -0.1, 46.0);
                this.clip("yami_quake_charge", t);
            }
            case "jab", "blow" -> {
                this.look(-7.4, 3.0, -2.6, 0.2, 1.5, 3.4, 60.0);
                this.clip(move.equals("jab") ? "yami_quake_jab" : "yami_quake_blow", t);
                thrown(this.somebody(0.2, move.equals("jab") ? 4.5 : 6.0, "marine_1", 180.0), 0.05, 1.0, t - 4, 1.9, 0.5);
                thrown(this.somebody(-1.9, 9.0, "marine_2", 180.0), -0.3, 1.0, t - 6, 1.7, 0.5);
            }
            case "punch" -> { // the fist drawn back, the quake growing on it, and the blow
                this.look(-6.6, 2.6, 4.6, 0.1, 1.5, 2.2, 62.0);
                this.clip(t < 40 ? "yami_quake_charge" : "yami_quake_blow", t < 40 ? t : t - 40);
                thrown(this.somebody(0.2, 5.6, "marine_1", 180.0), 0.05, 1.0, t - 47, 2.0, 0.55);
                thrown(this.somebody(-1.7, 8.4, "marine_2", 180.0), -0.3, 1.0, t - 48, 1.8, 0.5);
            }
            case "theft" -> this.theft(t);
            case "ruin" -> {
                TremorScenes.ruin(t, this.film);
                this.filmed(TremorScenes.ruinShake(t), t);
                this.clip("yami_quake_ruin", t);
                thrown(this.somebody(0.3, 7.0, "marine_1", 180.0), 0.05, 1.0, t - TremorScenes.BREAK - 1, 3.0, 0.8);
                thrown(this.somebody(-2.4, 11.0, "marine_2", 180.0), -0.2, 1.0, t - TremorScenes.BREAK - 2, 2.6, 0.8);
                thrown(this.somebody(3.0, 15.0, "marine_3", 180.0), 0.2, 1.0, t - TremorScenes.BREAK - 3, 2.4, 0.8);
            }
            case "sky", "skydown" -> { // the same with nothing under him: he hangs there, and sinks a little
                boolean down = move.equals("skydown");
                double up = SKY - TremorClock.SINKS * Math.min(t, 50);
                this.me = new double[] {0.0, up, 0.0};
                this.look(down ? 6.6 : 5.2, up + (down ? 1.5 : 1.7), down ? -1.6 : -1.0, 0.1, up + (down ? -0.6 : 1.1), down ? 1.2 : 1.7, 60.0);
                this.clip(t < 40 ? "yami_quake_sky_charge" : down ? "yami_quake_sky_down" : "yami_quake_sky_blow", t < 40 ? t : t - 40);
            }
            case "skyruin" -> {
                TremorScenes.ruin(t, this.film);
                this.film[1] += SKY;
                this.film[4] += SKY;
                this.filmed(TremorScenes.ruinShake(t), t);
                this.me = new double[] {0.0, SKY, 0.0};
                this.clip("yami_quake_sky_ruin", t);
            }
            case "idle" -> {
                this.look(0.6, 1.5, 3.7, 0.0, 1.5, 0.0, 46.0);
                this.clip("yami_quake_idle", t);
            }
            case "haul" -> {
                this.look(-4.6, 2.2, -0.6, 0.2, 1.35, 1.9, 54.0);
                this.clip(t < 30 ? "yami_quake_haul" : "yami_quake_blow", t < 30 ? t : t - 30);
                double in = Math.max(0.87, 12.0 - Math.max(0, t - 2) * TremorClock.DRAG); // (server/YamiMoves.hangs)
                boolean there = in <= 0.87;
                People.Body held = this.somebody(there ? -0.2 : 0.0, in, "marine_1", 180.0);
                held.y = (there ? com.hexhaki.piece.yami.YamiClock.neck(t - 7) : com.hexhaki.piece.yami.YamiClock.NECK_LOW) - com.hexhaki.piece.yami.YamiClock.NECK * 1.8;
                if (there) {
                    held.pose = StylePoser.sample("yami_choked", Math.max(0, t - 7));
                }
                thrown(held, 0.0, 1.0, t - 33, TremorClock.THROWN, 0.6);
            }
            case "shown" -> {
                this.look(0.5, 1.5, 3.9, 0.0, 1.55, 0.0, 50.0);
                this.clip("yami_quake_shown", t);
            }
            case "rend" -> { // from over the shoulder and to the left: the fist behind the head, and the ground ahead
                this.look(-7.0, 3.2, -4.2, 0.4, 2.0, 4.6, 66.0);
                this.clip(t < 24 ? "yami_quake_wind" : "yami_quake_rend", t < 24 ? t : t - 24);
                for (int i = 0; i < 5; i++) {
                    People.Body b = this.somebody((i - 2) * 2.3, 7.0 + i % 2 * 4.0, "marine_" + (i % 3 + 1), 180.0);
                    thrown(b, (i - 2) * 0.3, 1.0, t - 29 - i % 2, 1.1, 1.35);
                }
            }
            case "horizon", "tug", "skyhorizon" -> { // from behind his left: what flies ahead of him, and who stands there (tug: a tap)
                boolean high = move.equals("skyhorizon");
                double up = high ? SKY - TremorClock.SINKS * Math.min(t, 50) : 0.0;
                this.me = new double[] {0.0, up, 0.0};
                int rip = rips(move);
                if (high) {
                    this.look(-7.5, up + 1.2, -7.0, 1.6, up + 1.4, 9.0, 70.0);
                } else {
                    this.look(-7.6, 2.3, -6.6, 1.2, 5.2, 8.0, 72.0);
                }
                this.clip("yami_quake_" + (high ? "sky_" : "") + (t < rip ? "seize" : "tear"), t < rip ? t : t - rip);
                for (int i = 0; i < FLYERS.length; i++) {
                    double[] f = FLYERS[i];
                    double since = t - downs(move, i);
                    double from = f[1] + 0.25 * Math.sin(t * 0.2 + i * 2.0);
                    double y = Math.max(0.0, from - TremorClock.HAULS * Math.max(0.0, since));
                    People.Body b = this.somebody(f[0], f[2], "marine_" + (i + 1), 180.0 + 30.0 * (i - 1));
                    b.y = y;
                    if (since > 0.0) { // over onto their back on the way down, and they bounce once
                        double landed = since - from / TremorClock.HAULS;
                        b.y = landed > 0.0 ? Math.max(0.0, 0.42 * landed - 0.05 * landed * landed) : y;
                        b.base = new People.Frame().move(b.x, b.y, b.z).turnDeg(1, -b.yaw).turnDeg(0, -Math.min(90.0, since * 30.0)).turnDeg(1, b.yaw);
                    }
                }
                if (!high && !move.equals("tug")) {
                    for (int i = 0; i < 3; i++) {
                        double z = 8.0 + 4.5 * i;
                        thrown(this.somebody(-2.5 + 3.0 * i, z, "marine_" + (i + 1), 180.0), 0.1 * (i - 1), -1.0, t - rip - TremorClock.TEARS - 2 - TremorClock.TEAR_OVER * z / 36.0, 0.35, 0.42);
                    }
                }
            }
            default -> { // the end of everything, as it is filmed
                double deep = 0.0;
                double[] at = new double[3];
                double[] home = {0.0, 0.0, END_FAR - TremorScenes.END_RIM};
                TremorScenes.fallen(t, END_FAR, TremorScenes.END_HIGH, deep, home, at);
                this.me = at;
                TremorScenes.end(t, at, END_FAR, TremorScenes.END_HIGH, deep, home, this.film);
                this.filmed(TremorScenes.endShake(t), t);
                this.clip("yami_quake_end", t);
                for (int i = 0; i < 7; i++) {
                    People.Body b = this.somebody(Math.cos(i * 0.9) * (6.0 + i), END_FAR + Math.sin(i * 0.9) * (6.0 + i), "marine_" + (i % 3 + 1), i * 60.0);
                    thrown(b, Math.cos(i * 0.9), Math.sin(i * 0.9), t - TremorScenes.END_BREAKS - TremorScenes.END_FLIES, 2.2, 1.3);
                }
            }
        }
        this.seen();
    }

    private void seen() {
        String from = System.getenv("EYE"); // another place to look from: eye x,y,z, at x,y,z, degrees
        if (from != null) {
            double[] v = java.util.Arrays.stream(from.split(",")).mapToDouble(Double::parseDouble).toArray();
            this.look(v[0], v[1], v[2], v[3], v[4], v[5], v[6]);
        }
    }

    private final double[] film = new double[7];

    /** The scene's own camera, shaken as the game shakes it. */
    private void filmed(double shake, int t) {
        double[] f = this.film;
        double far = Math.sqrt(Math.pow(f[3] - f[0], 2) + Math.pow(f[4] - f[1], 2) + Math.pow(f[5] - f[2], 2));
        double a = Math.toRadians(shake) * far;
        this.look(f[0], f[1], f[2], f[3] + a * Math.sin(t * 2.3), f[4] + a * Math.cos(t * 2.9), f[5] + a * Math.sin(t * 1.9 + 1.0), f[6]);
    }

    private void theft(int t) {
        TremorScenes.theft(t, this.film);
        this.filmed(TremorScenes.shake(t), t);
        this.dusk = TremorScenes.dusk(t);
        this.clip("yami_theft", t);
        this.me = new double[] {0.0, 0.0, TremorScenes.thief(t)};
        this.myYaw = TremorScenes.facing(t);
        this.gone = TremorScenes.covered(t);
        if (!TremorScenes.covered(t)) {
            People.Body robbed = this.somebody(0.0, 0.0, "marine_2", 0.0);
            synchronized (TremorShots.class) {
                robbed.pose = StylePoser.sample("yami_robbed", t);
            }
            if (t >= TremorScenes.DIES) { // the game tips the dead over onto their side
                double k = Math.min(1.0, Math.sqrt((t - TremorScenes.DIES) / 20.0 * 1.6));
                robbed.base = new People.Frame().turnDeg(2, 90.0 * k);
            }
        }
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        if (move.equals("theft")) {
            com.hexhaki.piece.yami.Blanket cloth = new com.hexhaki.piece.yami.Blanket((x, z) -> 0.0);
            cloth.to(t);
            if (cloth.there(t)) {
                java.awt.image.BufferedImage weave = People.image("src/main/resources/assets/hexhaki/" + com.hexhaki.piece.yami.Blanket.PICTURE);
                cloth.draw((xyz, uv, rgb, lit, alpha) -> cloth(to, weave, xyz, uv, rgb, lit, this.dusk), 1.0, TremorScenes.light(t), 1.0);
            }
        }
        this.thrown(move, t, to);
        Inked ink = new Inked(to, this.eye);
        Glazed glass = new Glazed(to, this.eye);
        TremorHaki haki = new TremorHaki();
        this.draw(move, t, ink, haki, glass);
        double lit = this.gone ? 0.0 : switch (move) { // (client/yami/TremorFx.eyes)
            case "theft" -> t < 24 ? 0.7 * Math.min(1.0, t / 8.0) : t < TremorScenes.OFF ? 0.0 : Math.min(1.0, (t - TremorScenes.OFF) / 5.0);
            case "ruin", "skyruin" -> t < TremorScenes.FACE ? 0.35 : Math.min(1.0, 0.35 + (t - TremorScenes.FACE) * 0.22);
            default -> 1.0;
        };
        if (lit > 0.0) {
            java.awt.image.BufferedImage skin = People.image("art/user_skin.png");
            int[] face = new int[64];
            for (int i = 0; i < 64; i++) {
                face[i] = skin.getRGB(8 + i % 8, 8 + i / 8) & 0xFFFFFF;
            }
            boolean[] brim = new boolean[64];
            for (int i = 0; i < 64; i++) {
                brim[i] = (skin.getRGB(40 + i % 8, 8 + i / 8) >>> 24) > 25;
            }
            double[] eyes = com.hexhaki.piece.yami.SkinEyes.of(face);
            double before = -com.hexhaki.piece.yami.SkinEyes.before(eyes, brim) / 16.0;
            double[] corner = this.user.parts[0].at(-4.0 / 16.0, -8.0 / 16.0, before);
            double[] across = this.user.parts[0].at(-3.0 / 16.0, -8.0 / 16.0, before);
            double[] down = this.user.parts[0].at(-4.0 / 16.0, -7.0 / 16.0, before);
            double[] at = new double[9];
            for (int i = 0; i < 3; i++) {
                at[i] = corner[i] - this.eye[i];
                at[3 + i] = across[i] - corner[i];
                at[6 + i] = down[i] - corner[i];
            }
            TremorArt.eyes(glass, at, eyes, lit, t);
        }
        ink.done();
        java.util.List<Object[]> light = new java.util.ArrayList<>();
        int bolts = bolted(to, this.eye, haki, this.dusk, light);
        glass.done();
        for (Object[] one : light) { // (client/fx/Glow draws every light last)
            ReleaseShots.soft(to, (double[]) one[0], (int[]) one[1], this.eye);
        }
        to.alpha = 1.0;
        if (System.getenv("COUNT") != null) {
            System.out.println(move + " " + t + ": " + ink.quads + " + " + bolts + " + " + glass.quads + " quads");
        }
    }

    /** The Conqueror's lightning as the game draws it (client/haki/HakiBolts): the tubes now, their light into {@code light}. */
    private static int bolted(People.Canvas to, double[] eye, TremorHaki haki, double dusk, java.util.List<Object[]> light) {
        int[] quads = {0};
        for (int i = 0; i < haki.bolts.size(); i++) {
            com.hexhaki.piece.haki.BoltMesh.build(haki.bolts.get(i), com.hexhaki.piece.haki.BoltMesh.Frame.at(0, 0, 0), haki.ages()[i], 2.0 * Math.tan(Math.toRadians(35.0)) / 1080.0,
                0.5 + 0.5 * dusk, (glow, xyz, argb) -> {
                    quads[0]++;
                    if (glow) {
                        light.add(new Object[] {xyz.clone(), com.hexhaki.piece.haki.BoltMesh.glowed(argb).clone()});
                    } else {
                        ReleaseShots.soft(to, xyz, argb, eye);
                    }
                });
        }
        return quads[0];
    }

    /** A piece of cloth, its colours running from corner to corner over the weave. */
    private static void cloth(People.Canvas to, java.awt.image.BufferedImage weave, double[] xyz, float[] uv, int[] rgb, double[] lit, double dusk) {
        int n = 4;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double[][] p = new double[4][3];
                double[][] w = new double[4][2];
                for (int k = 0; k < 4; k++) {
                    double a = (j + (k == 1 || k == 2 ? 1 : 0)) / (double) n;
                    double b = (i + (k >= 2 ? 1 : 0)) / (double) n;
                    for (int c = 0; c < 3; c++) {
                        p[k][c] = run(xyz[c], xyz[3 + c], xyz[6 + c], xyz[9 + c], a, b);
                    }
                    w[k][0] = run(uv[0], uv[2], uv[4], uv[6], a, b);
                    w[k][1] = run(uv[1], uv[3], uv[5], uv[7], a, b);
                }
                double a = (j + 0.5) / n;
                double b = (i + 0.5) / n;
                double night = 1.0 - 0.35 * dusk * (1.0 - run(lit[0], lit[1], lit[2], lit[3], a, b));
                int tint = 0;
                for (int s = 0; s < 24; s += 8) {
                    tint |= (int) Math.max(0, Math.min(255, night * run(rgb[0] >> s & 255, rgb[1] >> s & 255, rgb[2] >> s & 255, rgb[3] >> s & 255, a, b))) << s;
                }
                to.quad(p, w, weave, tint, false);
            }
        }
    }

    private static double run(double a, double b, double c, double d, double u, double v) {
        return (a + (b - a) * u) * (1.0 - v) + (d + (c - d) * u) * v;
    }

    /** The fist shuts on the quake (client/yami/TremorFx.held). */
    private static double opens(int t) {
        return Math.max(0.01, Math.min(1.0, (t - TremorClock.CLENCHED) / 3.0));
    }

    /** What {@code move} does to the ground (yami/TremorClock), and where and on which tick it is struck; null: nothing. */
    private static TremorBend.Blow bends(String move, int t) {
        return switch (move) {
            case "jab" -> TremorClock.jabbed(0.0, 1.0, SEED);
            case "blow", "punch" -> TremorClock.struck(0.0, 1.0, 1.0, SEED);
            case "ruin" -> TremorClock.ruined(0.0, 1.0, SEED);
            case "rend" -> TremorClock.rent(0.0, 1.0, 0.7, SEED);
            case "end" -> t < TremorScenes.END_BREAKS ? TremorClock.leapt(SEED) : System.getenv("SEA") == null ? TremorClock.ended(1.0, SEED) : null;
            default -> null;
        };
    }

    /** A blow on the ground: where, on which tick, and whether the ground stays as it leaves it. */
    private record Hit(TremorBend.Blow blow, double ox, double oz, double when, boolean stays) {
    }

    private static java.util.List<Hit> hits(String move, int t) {
        java.util.List<Hit> out = new java.util.ArrayList<>();
        if (move.equals("horizon") || move.equals("tug")) {
            double k = move.equals("tug") ? 0.0 : 1.0;
            if (k > 0.0) {
                out.add(new Hit(TremorClock.jolted(0.0, 1.0, k, SEED), 0.0, 0.0, rips(move) + TremorClock.TEARS, false));
            }
            for (int i = 0; i < FLYERS.length; i++) {
                out.add(new Hit(TremorClock.landed(k, SEED + i), FLYERS[i][0], FLYERS[i][2], downs(move, i) + FLYERS[i][1] / TremorClock.HAULS + 1.0, true));
            }
        } else if (bends(move, t) != null) {
            out.add(new Hit(bends(move, t), 0.0, move.equals("end") && t >= TremorScenes.END_BREAKS ? END_FAR : 0.0, when(move, t), true));
        }
        return out;
    }

    private static double when(String move, int t) {
        return switch (move) {
            case "jab" -> TremorClock.HITS;
            case "blow" -> TremorClock.HITS + TremorClock.HOLDS;
            case "punch" -> 40 + TremorClock.HITS + TremorClock.HOLDS;
            case "ruin" -> TremorScenes.BREAK;
            case "rend" -> 28;
            default -> t < TremorScenes.END_BREAKS ? TremorScenes.END_LEAPS : TremorScenes.END_BREAKS + TremorScenes.END_FLIES;
        };
    }

    @Override
    int lies(String move, int t, int x, int z) {
        int deep = 0;
        for (Hit h : hits(move, t)) {
            if (h.stays && t - h.when >= 1.0 + Math.hypot(x + 0.5 - h.ox, z + 0.5 - h.oz) / h.blow.speed()) {
                int lies = TremorBend.at(h.blow, h.ox, h.oz, x, z);
                deep = lies == 0 ? deep : lies;
            }
        }
        return deep;
    }

    @Override
    int ground(String move, int t, int x, int z) {
        return (x * 7 + z * 13 & 3) == 0 ? 0x7C9C57 : (x + z & 1) == 0 ? 0x769652 : 0x70904E;
    }

    /** The pieces in the air (client/yami/TremorGround), out of grass at noon. */
    private void thrown(String move, int t, People.Canvas to) {
        for (Hit h : hits(move, t)) {
            this.thrown(move, t, h, to);
        }
    }

    private void thrown(String move, int t, Hit h, People.Canvas to) {
        TremorBend.Blow b = h.blow;
        double age = t - h.when;
        if (age < 0.0) {
            return;
        }
        double ox = h.ox;
        double oz = h.oz;
        int drawn = 0;
        java.util.List<TremorBend.Piece> pieces = TremorBend.pieces(b, ox, oz);
        int puff = 0;
        for (double[] d : TremorBend.dusts(b, pieces)) {
            com.hexhaki.piece.gura.QuakeArt.dust(this.sink, d[0] - this.eye[0], -0.2 - this.eye[1], d[1] - this.eye[2], d[3], d[4], 0.62, age - d[2], 30.0, SEED + 7 * puff++);
        }
        for (TremorBend.Piece p : pieces) {
            if (!p.there(age)) {
                continue;
            }
            int[] c = p.columns();
            double rest = 0.0;
            for (int i = 0; i < c.length; i += 2) {
                rest += h.stays ? TremorBend.at(b, ox, oz, c[i], c[i + 1]) * 2.0 / c.length : 0.0;
            }
            double tip = p.tip(age);
            double out = Math.max(0.0, age - p.delay());
            People.Frame f = new People.Frame().move(p.x() + p.outX() * out, p.lift(age) + rest * p.flown(age), p.z() + p.outZ() * out);
            double yaw = Math.atan2(-p.az(), p.ax());
            f.turn(1, yaw).turn(0, tip).turn(1, -yaw);
            double size = p.single() ? Math.min(1.0, (p.delay() + p.flight() - age) / 3.0) : 1.0;
            for (int i = 0; i < c.length; i += 2) {
                double x = c[i] - p.x();
                double z = c[i + 1] - p.z();
                drawn += p.single() ? 1 : 2;
                double low = p.single() ? 0.0 : -1.0;
                to.box(f, x * size, -0.15 * size, z * size, (x + 1.0) * size, 0.0, (z + 1.0) * size, null, this.ground(move, t, c[i], c[i + 1]));
                to.box(f, x * size, (low - 1.0) * size, z * size, (x + 1.0) * size, -0.15 * size, (z + 1.0) * size, null, (c[i] + c[i + 1] & 1) == 0 ? 0x7A5638 : 0x6E4D32);
            }
        }
        if (System.getenv("COUNT") != null) {
            System.out.println(move + " " + t + ": " + drawn + " blocks in the air");
        }
    }

    private void draw(String move, int t, com.hexhaki.piece.yami.Ink ink, TremorHaki haki, com.hexhaki.piece.yami.Glass glass) {
        double ex = -this.eye[0];
        double ey = -this.eye[1];
        double ez = -this.eye[2];
        if (move.equals("theft")) {
            TremorArt.beneath(ink, haki, glass, ex, ey, ez + 0.5, 0.0, 1.0, t, t, SEED);
            if (t < 24) {
                com.hexhaki.piece.yami.DarkMoves.rise(ink, ex, ey, ez + TremorScenes.THIEF, 2.4, t, t, SEED, null);
            }
            if (this.gone) {
                return;
            }
        }
        double[] hand = this.user.rightFist();
        double[] left = this.user.leftFist(TremorClock.FIST);
        double[] elbow = this.user.rightElbow();
        double[] mid = this.user.parts[2].at(0.0, 0.0, 0.0);
        double[] over = this.user.parts[2].at(1.0, 0.0, 0.0);
        boolean black = move.equals("theft") || move.equals("idle") || move.equals("shown") || move.equals("haul") && t < 30; // (client/yami/YamiFx.quakes)
        if (black) {
            DarkArt.glove(ink, ex + elbow[0], ey + elbow[1], ez + elbow[2], ex + hand[0], ey + hand[1], ez + hand[2], over[0] - mid[0], over[1] - mid[1],
                over[2] - mid[2], 0.142, 0.0, t, SEED + 77);
        }
        double lx = ex + left[0];
        double ly = ey + left[1];
        double lz = ez + left[2];
        switch (move) {
            case "theft" -> {
                if (t >= TremorScenes.OFF) {
                    double k = TremorScenes.shown(t);
                    TremorArt.plume(ink, ex + elbow[0], ey + elbow[1], ez + elbow[2], ex + hand[0], ey + hand[1], ez + hand[2], 0.95 * k, t, SEED);
                    TremorArt.bubble(haki, glass, lx, ly, lz, TremorClock.OWNED * k, 0.55, t, SEED);
                    TremorArt.sweep(glass, ex, ey + 1.1, ez + TremorScenes.STANDS, 0.6 + (t - TremorScenes.OFF) * 0.55, 6.0, SEED);
                }
            }
            case "ruin" -> {
                if (t < TremorScenes.PUNCH) {
                    TremorArt.bubble(haki, glass, lx, ly, lz, TremorScenes.pressed(t), 1.0, t, SEED);
                }
                TremorArt.ruin(haki, glass, ex, ey + 2.2, ez + 2.0, 0.0, 0.0, 1.0, TremorScenes.CRACKED, TremorScenes.RUIN_REACH, TremorScenes.RUIN_SPEED, TremorScenes.BREAK - TremorScenes.PUNCH,
                    t - TremorScenes.PUNCH, ey, t, SEED);
            }
            case "sky", "skydown" -> {
                if (t < 43) {
                    double k = Math.min(1.0, t / 38.0);
                    TremorArt.bubble(haki, glass, lx, ly, lz, TremorClock.bubble(k) * opens(t), k, t, SEED);
                }
                double dy = move.equals("sky") ? 0.0 : -0.819;
                double dz = Math.sqrt(1.0 - dy * dy);
                double up = ey + this.me[1] + 1.47;
                TremorArt.shatter(haki, glass, ex, up + dy * 1.9, ez + dz * 1.9, 0.0, dy, dz, 3.6, 4.0, t - 43, ey, t, SEED);
                TremorArt.shock(glass, ex, up + dy * 2.3, ez + dz * 2.3, 0.0, dy, dz, 24.0, 3.0, 6.0, t - 47, SEED);
            }
            case "skyruin" -> {
                if (t < TremorScenes.PUNCH) {
                    TremorArt.bubble(haki, glass, lx, ly, lz, TremorScenes.pressed(t), 1.0, t, SEED);
                }
                TremorArt.ruin(haki, glass, ex, ey + SKY + 2.2, ez + 2.0, 0.0, 0.0, 1.0, TremorScenes.CRACKED, TremorScenes.RUIN_REACH, TremorScenes.RUIN_SPEED, TremorScenes.BREAK - TremorScenes.PUNCH,
                    t - TremorScenes.PUNCH, ey, t, SEED);
            }
            case "haul" -> {
                double in = Math.max(0.87, 12.0 - Math.max(0, t - 2) * TremorClock.DRAG);
                if (t < 33) {
                    double k = Math.min(1.0, t / 26.0);
                    TremorArt.bubble(haki, glass, lx, ly, lz, TremorClock.waits(k) * Math.min(1.0, t / 3.0) * Math.max(0.0, Math.min(1.0, (32.4 - t) / 1.6)), k, t, SEED);
                }
                TremorArt.shatter(haki, glass, ex, ey + 1.3, ez + 1.5, 0.0, 0.0, 1.0, 3.6, 2.0, t - 33, ey, t, SEED);
                TremorArt.shock(glass, ex, ey + 1.3, ez + 1.7, 0.0, 0.0, 1.0, 18.0, 3.0, 4.0, t - 35, SEED);
                if (t < 6) {
                    com.hexhaki.piece.yami.DarkMoves.reach(ink, ex + hand[0], ey + hand[1], ez + hand[2], ex, ey + 1.2, ez + in, t, t, SEED);
                }
            }
            case "idle" -> {
                double k = Math.min(1.0, t / 12.0);
                TremorArt.plume(ink, ex + elbow[0], ey + elbow[1], ez + elbow[2], ex + hand[0], ey + hand[1], ez + hand[2], 0.80 * k, t, SEED);
                TremorArt.bubble(haki, glass, lx, ly, lz, TremorClock.IDLE * k, 0.0, t, SEED);
            }
            case "fist" -> TremorArt.bubble(haki, glass, lx, ly, lz, TremorClock.bubble(Math.min(1.0, t / 140.0)) * opens(t), Math.min(1.0, t / 140.0), t, SEED);
            case "jab" -> {
                if (t < 3) {
                    TremorArt.bubble(haki, glass, lx, ly, lz, TremorClock.bubble(0.0), 0.1, t, SEED);
                }
                TremorArt.shatter(haki, glass, ex, ey + 1.45, ez + 1.7, 0.0, 0.0, 1.0, 1.9, 2.0, t - 3, ey, t, SEED);
                TremorArt.shock(glass, ex, ey + 1.45, ez + 1.9, 0.0, 0.0, 1.0, 9.0, 2.2, 2.6, t - 4, SEED);
            }
            case "punch" -> {
                if (t < 43) {
                    double k = Math.min(1.0, t / 38.0);
                    TremorArt.bubble(haki, glass, lx, ly, lz, TremorClock.bubble(k) * opens(t), k, t, SEED);
                }
                TremorArt.shatter(haki, glass, ex, ey + 1.6, ez + 2.0, 0.0, 0.0, 1.0, 3.6, 4.0, t - 43, ey, t, SEED);
                TremorArt.shock(glass, ex, ey + 1.6, ez + 2.4, 0.0, 0.0, 1.0, 24.0, 3.0, 6.0, t - 47, SEED);
            }
            case "blow" -> {
                if (t < 3) {
                    TremorArt.bubble(haki, glass, lx, ly, lz, TremorClock.bubble(1.0) * Math.min(1.0, (2.4 - t) / 1.6), 1.0, t, SEED);
                }
                TremorArt.shatter(haki, glass, ex, ey + 1.6, ez + 2.0, 0.0, 0.0, 1.0, 3.6, 4.0, t - 3, ey, t, SEED);
                TremorArt.shock(glass, ex, ey + 1.6, ez + 2.4, 0.0, 0.0, 1.0, 24.0, 3.0, 6.0, t - 7, SEED);
            }
            case "shown" -> {
                double k = Math.min(1.0, t / 10.0);
                TremorArt.plume(ink, ex + elbow[0], ey + elbow[1], ez + elbow[2], ex + hand[0], ey + hand[1], ez + hand[2], 0.80 * k, t, SEED);
                TremorArt.bubble(haki, glass, lx, ly, lz, TremorClock.IDLE * k, 0.0, t, SEED);
            }
            case "rend" -> {
                if (t < 28) {
                    double k = Math.min(1.0, t / 24.0);
                    TremorArt.bubble(haki, glass, lx, ly, lz, TremorClock.waits(k) * Math.min(1.0, t / 3.0) * Math.max(0.0, Math.min(1.0, (27.4 - t) / 1.6)), k, t, SEED);
                }
                double hx = ex + TremorClock.REND_LEFT;
                double hy = ey + TremorClock.REND_UP;
                double hz = ez + TremorClock.REND_AHEAD;
                TremorArt.rend(haki, glass, hx, hy, hz, 0.0, -0.1, 0.995, 4.6, t - 28, ey, t, SEED);
            }
            case "horizon", "tug", "skyhorizon" -> { // (client/yami/TremorFx)
                int rip = rips(move);
                double k = Math.max(0.0, Math.min(1.0, (Math.min(t, rip) - TremorClock.SEIZE_LEAST) / (double) (TremorClock.SEIZE_FULL - TremorClock.SEIZE_LEAST)));
                double foot = ey + this.me[1];
                if (t < rip + TremorClock.TEARS) {
                    TremorArt.bubble(haki, glass, lx, ly, lz, TremorClock.grips(k) * Math.max(0.0, Math.min(1.0, (t - TremorClock.SEIZE_SHUTS) / 3.0)) * Math.max(0.0, Math.min(1.0, (rip + 3.4 - t) / 1.6)), k, t, SEED);
                    TremorHorizon.seized(haki, glass, new double[] {lx, ly, lz}, new double[] {ex, foot, ez}, 0.0, 1.0, k, t - TremorClock.SEIZE_SHUTS, t, SEED);
                }
                double[] floors = new double[TremorHorizon.plates()];
                java.util.Arrays.fill(floors, ey);
                double age = t - rip - TremorClock.TEARS;
                TremorHorizon.torn(haki, glass, new double[] {ex, foot, ez}, 0.0, 1.0, TremorClock.torn(k), TremorClock.spread(k), TremorClock.sheet(k), floors, age, t, SEED);
                for (int i = 0; i < FLYERS.length; i++) {
                    double[] f = FLYERS[i];
                    double since = t - downs(move, i);
                    TremorArt.shock(glass, ex + f[0], ey + f[1] + 2.1, ez + f[2], 0.0, -1.0, 0.0, f[1], TremorClock.HAULS, 1.9, since, SEED + 90 + i);
                    TremorArt.shatter(haki, glass, ex + f[0], ey + 0.3, ez + f[2], 0.0, 1.0, 0.0, 1.7 + 0.9 * k, 1.0, since - f[1] / TremorClock.HAULS - 1.0, ey, t, SEED + 40 + i);
                }
            }
            case "end" -> {
                if (TremorScenes.taken(t) > 0.01) {
                    TremorArt.bubble(haki, glass, lx, ly, lz, TremorScenes.taken(t), TremorScenes.cracked(t), t, SEED);
                }
                TremorSky.draw(haki, glass, new double[] {ex, ey, ez}, new double[] {ex, ey, ez + END_FAR}, new double[] {lx, ly, lz}, TremorScenes.END_HIGH, true, t, t, SEED);
                TremorArt.end(haki, glass, ex, ey + TremorScenes.END_MEETS - TremorScenes.depth(TremorScenes.END_MEETS), ez + END_FAR, ex, ey, ez + END_FAR, TremorClock.END_SIZE, t - TremorScenes.END_BREAKS - TremorScenes.END_FLIES, t, SEED);
                if (System.getenv("SEA") != null) {
                    TremorSea.parted(glass, ex, ey, ez + END_FAR, TremorClock.END_SIZE, t - TremorScenes.END_BREAKS - TremorScenes.END_FLIES, 1.0, SEED);
                }
            }
            default -> {
            }
        }
    }
}
