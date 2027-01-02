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
import com.hexhaki.piece.pika.LightArt;
import com.hexhaki.piece.yami.DarkMoves;
import com.hexhaki.piece.yami.Mire;
import com.hexhaki.piece.yami.OwnView;
import com.hexhaki.piece.yami.YamiClock;

/**
 * The Yami Yami no Mi's moves whole ({@link MoveScene}): {@code VoidShots MOVE OUT/ WxH FROM-TO:STEP}, MOVE one of rip (and the punch), vortex,
 * slam, pit, spread, torrent, rain, sink, swallow, ball, awaken, worn, world; own_grip, own_kick, own_vortex, own_ball, own_liberate through
 * the eater's own eyes.
 */
public final class VoidShots extends MoveScene {
    private static final int SEED = 41;
    private static final double R = YamiClock.TORRENT_SPEED;

    public static void main(String[] args) throws Exception {
        run(args, VoidShots::new);
    }

    @Override
    float[][] pose(String clip, double tick) {
        synchronized (VoidShots.class) { // (the poses are kept in one shared map)
            return StylePoser.sample(clip, (float) tick);
        }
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

    private static double ease(double t, double from, double to) {
        double k = Math.max(0.0, Math.min(1.0, (t - from) / (to - from)));
        return k * k * (3.0 - 2.0 * k);
    }

    /** Ripped out of where they stood, 14 blocks off, to the palm: where they are {@code t} ticks after. */
    private static double ripped(double t) {
        return Math.max(YamiClock.ARM, 14.0 - Math.max(0.0, t - 2.0) * YamiClock.RIP);
    }

    /** Where somebody held is driven into the ground (nearer than in the game: it all fits the picture). */
    private static final double SLAMMED = 3.0;

    /** Somebody taken by the neck {@code at}, and kicked away from {@code lets} on. */
    private void neck(int t, int at, int lets) {
        int lands = lets + YamiClock.KICKS;
        People.Body b = this.somebody(t < at ? 0.0 : -YamiClock.SIDE, t < at ? ripped(t) : YamiClock.ARM, "marine_1", 180.0);
        double since = t - at;
        double neck = t < lets ? YamiClock.neck(since) : YamiClock.lowered(t - lets);
        b.y = t < at ? 0.25 : neck - YamiClock.NECK * 1.85;
        this.clip(t < lets ? "yami_grip" : "yami_kick", t < lets ? since : t - lets);
        if (t > 2 && t < lands) {
            b.pose = pose("yami_choked", Math.max(0.0, since));
            b.pose[1] = new float[] {0.0F, 0.0F, 0.0F, -16.0F, 0.0F, 6.0F, 0.0F, 1.0F}; // the chin up over the hand
            b.elbows = true;
            b.shut = true;
        } else if (t >= lands) {
            b.shut = true;
        }
        thrown(b, 0.0, 1.0, t - lands, 1.7, 0.42);
    }

    private static final double[][] CROWD = {{-4.5, 8.0}, {3.2, 10.5}, {-1.0, 12.5}, {5.5, 6.5}, {-7.0, 12.0}};

    @Override
    void set(String move, int t) {
        this.scene(move, t);
        String from = System.getenv("EYE"); // another place to look from: eye x,y,z, at x,y,z, degrees
        if (from != null) {
            double[] v = java.util.Arrays.stream(from.split(",")).mapToDouble(Double::parseDouble).toArray();
            this.look(v[0], v[1], v[2], v[3], v[4], v[5], v[6]);
        }
    }

    /** The one {@code own} eyes see held: where client/yami/YamiFx hangs them before its own player's view. */
    private void ownNeck(double since, double high) {
        People.Body b = this.somebody(-OwnView.SIDE, OwnView.ARM, "marine_1", 180.0);
        b.y = high - YamiClock.NECK * 1.85 - OwnView.LOWER;
        b.pose = pose("yami_choked", since);
        b.pose[1] = new float[] {0.0F, 0.0F, 0.0F, -16.0F, 0.0F, 6.0F, 0.0F, 1.0F};
        b.elbows = true;
        b.shut = true;
    }

    /** What is seen through the eater's own eyes ({@code own_} and the move). */
    private void own(String move, int t) {
        this.look(0.0, 1.62, 0.0, 0.0, 1.5, 6.0, 70.0);
        this.me = new double[] {0.0, -30.0, 0.0};
        this.clip = null;
        if (move.equals("own_grip")) {
            this.ownNeck(t, YamiClock.neck(t));
        } else if (move.equals("own_kick") && t < YamiClock.KICKS) {
            this.ownNeck(40 + t, YamiClock.lowered(t));
        } else {
            People.Body b = this.somebody(0.3, move.equals("own_kick") ? 1.6 : 11.0, "marine_1", 180.0);
            b.shut = move.equals("own_kick");
            thrown(b, 0.0, 1.0, move.equals("own_kick") ? t - YamiClock.KICKS : -1.0, 1.7, 0.42);
        }
    }

    /** The game's own right hand, moved as client/FirstPersonHand moves it, and the black on it. */
    private void ownHand(String clip, double tick, double up, People.Canvas to) {
        double[] m = new double[6];
        com.hexhaki.piece.style.HandMoves.at(clip, tick, m);
        double[] turn = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
        for (int i = 0; i < LightArt.FIRST_PERSON_GRIP.length - 2; i++) {
            turn = LightArt.step(turn, LightArt.FIRST_PERSON_GRIP[i]);
        }
        double[] fist = LightArt.firstPersonFingertip(0.0);
        double[] back = LightArt.firstPersonFingertip(-0.75);
        double[][] c = new double[8][];
        for (int i = 0; i < 8; i++) {
            double[] e = (i & 4) == 0 ? back : fist;
            double a = (i & 1) == 0 ? -0.125 : 0.125;
            double b = (i & 2) == 0 ? -0.125 : 0.125;
            c[i] = this.seenAs(m, new double[] {e[0] + turn[0] * a + turn[2] * b, e[1] + turn[4] * a + turn[6] * b, e[2] + turn[8] * a + turn[10] * b});
        }
        for (int[] s : new int[][] {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}}) {
            to.quad(new double[][] {c[s[0]], c[s[1]], c[s[2]], c[s[3]]}, null, null, 0xFFC89878, true);
        }
        Inked ink = new Inked(to, this.eye);
        com.hexhaki.piece.yami.Ink hand = (xyz, uv, alpha) -> {
            double[] q = new double[12];
            for (int k = 0; k < 4; k++) {
                double[] p = this.seenAs(m, new double[] {xyz[k * 3], xyz[k * 3 + 1], xyz[k * 3 + 2]});
                for (int j = 0; j < 3; j++) {
                    q[k * 3 + j] = p[j] - this.eye[j];
                }
            }
            ink.quad(q, uv, alpha);
        };
        double[] wrist = LightArt.firstPersonFingertip(-0.05);
        double[] elbow = LightArt.firstPersonFingertip(-0.4);
        com.hexhaki.piece.yami.DarkArt.glove(hand, elbow[0], elbow[1], elbow[2], wrist[0], wrist[1], wrist[2], turn[0], turn[4], turn[8], 0.142, up, false, tick, SEED + 77);
        ink.done();
    }

    /** A point of the hand's view space in the world of a scene in one's own eyes (looking along +z, which has the right on -x). */
    private double[] seenAs(double[] m, double[] p) {
        double[] q = new double[3];
        com.hexhaki.piece.style.HandMoves.apply(m, p, q);
        return new double[] {this.eye[0] - q[0], this.eye[1] + q[1], this.eye[2] - q[2]};
    }

    private void ownEffects(String move, int t, People.Canvas to) {
        Inked ink = new Inked(to, this.eye);
        double ey = -this.eye[1];
        String clip = "yami_" + move.substring(4);
        switch (move) {
            case "own_vortex" -> DarkMoves.vortex(ink, -OwnView.VORTEX[1], OwnView.VORTEX[2], OwnView.VORTEX[0], 0.0, 0.0, 1.0, OwnView.VORTEX_SIZE, Math.min(1.0, t / 9.0), 9.0, ey, t, SEED);
            case "own_ball" -> DarkMoves.pressed(ink, 0.0, OwnView.BALL[2], OwnView.BALL[0], t, YamiClock.CRUSH, ey, t, SEED);
            case "own_kick" -> {
                if (t >= YamiClock.KICKS) {
                    DarkMoves.through(ink, -0.2, -0.4, 1.3, 0.0, 0.05, 1.0, 1.9, t - YamiClock.KICKS + 1, ey, t, SEED);
                }
            }
            case "own_liberate" -> DarkMoves.torrent(ink, 0.0, -0.12, 1.2 + R * t, 0.0, 0.0, 1.0, YamiClock.torrent(0.8), OwnView.trails(Math.min(R * t, DarkMoves.TORRENT_BODY), 1.2 + R * t), ey, t,
                SEED);
            default -> {
            }
        }
        ink.done();
        this.ownHand(clip, t, 0.4, to);
    }

    private void scene(String move, int t) {
        if (move.startsWith("own_")) {
            this.own(move, t);
            return;
        }
        switch (move) {
            case "rip" -> {
                this.look(-6.6, 2.7, 0.2, 0.0, 1.5, 3.4, 58.0);
                this.neck(t, 7, 30);
                if (t < 7) {
                    this.clip("yami_rip", t);
                }
            }
            case "neck", "kick" -> { // close by
                this.look(-2.9, 2.0, -0.3, 0.1, 1.3, 0.7, 52.0);
                if (move.equals("kick")) {
                    this.look(-4.4, 2.0, 1.6, 0.0, 1.25, 1.7, 56.0);
                }
                this.neck(t, 0, move.equals("kick") ? 6 : 999);
            }
            case "slam" -> {
                this.look(-6.4, 3.0, 0.2, 0.0, 1.2, 3.0, 60.0);
                this.clip(t < 8 ? "yami_grip" : "yami_slam", t < 8 ? t + 10 : t - 8);
                People.Body b = this.somebody(0.0, t < 8 ? YamiClock.ARM : SLAMMED, "marine_1", 180.0);
                b.y = t < 8 ? YamiClock.NECK_HIGH - YamiClock.NECK * 1.85 : Math.max(-2.3, 0.6 - 0.45 * (t - 8));
                b.pose = pose("yami_choked", t + 10.0);
                b.elbows = true;
                b.shut = true;
            }
            case "vortex" -> {
                this.look(-8.6, 4.4, -3.4, 0.4, 1.5, 5.2, 62.0);
                this.clip(t < 6 ? "yami_reach" : "yami_vortex", t < 6 ? t : t - 6);
                for (int i = 0; i < CROWD.length; i++) {
                    double k = ease(t, 8 + i * 3, 34 + i * 3);
                    People.Body b = this.somebody(CROWD[i][0] * (1 - k) + (i - 2) * 0.5 * k, CROWD[i][1] * (1 - k) + 3.2 * k, "marine_" + (i % 3 + 1), 180.0);
                    b.y = 0.7 * Math.sin(Math.PI * Math.min(1.0, k * 1.2)) + 0.5 * k;
                }
            }
            case "pit" -> { // three in the quicksand: one goes under and is thrown out, one pulls free, one is on the way
                this.look(-6.6, 4.4, 4.6, 0.2, 0.4, 11.0, 50.0);
                this.clip("yami_hole", t);
                double going = (t - 8) / (double) Mire.GOES_UNDER;
                People.Body a = this.somebody(0.0, 11.0, "marine_1", 180.0);
                double out = t - 8 - Mire.GOES_UNDER - Mire.UNDER;
                a.y = out < 0 ? -Mire.down(going, 1.8) : Math.max(0.0, 0.5 * out - 0.08 * out * out);
                a.x += out < 0 ? 0.0 : Math.min(2.4, 0.3 * out);
                double free = t - 44;
                People.Body b = this.somebody(1.7, 12.0, "marine_2", 190.0);
                b.y = free < -18 ? -Mire.down(going, 1.8) : free < 0 ? -Mire.down(0.225 * -free / 18.0, 1.8) + 0.05 * Math.sin(t * 2.6) : Math.max(0.0, 0.42 * free - 0.04 * free * free);
                b.x += Math.max(0.0, Math.min(4.0, 0.42 * free));
                People.Body c = this.somebody(-1.6, 12.2, "marine_3", 170.0);
                c.y = -Mire.down(going * 0.7, 1.8);
            }
            case "spread" -> {
                this.look(-20.0, 11.0, -13.0, 0.0, 0.4, 2.0, 62.0);
                this.clip(t < 62 ? "yami_spread" : "yami_lay", t < 62 ? t : t - 62);
                for (int i = 0; i < CROWD.length; i++) {
                    People.Body b = this.somebody(CROWD[i][0] * 1.1, CROWD[i][1] * 0.9, "marine_" + (i % 3 + 1), 180.0);
                    double off = Math.hypot(b.x, b.z);
                    double in = 0.0;
                    for (int k = 0; k < t && k < 140; k++) {
                        in += YamiClock.spread(Math.min(k, 62), YamiClock.SPREAD_SIZE) > off ? Mire.down(1.0, 1.8) / Mire.GOES_UNDER : 0.0;
                    }
                    b.y = -Math.min(1.9, in);
                }
            }
            case "torrent" -> {
                this.look(-12.0, 5.0, -6.5, 0.6, 1.8, 11.0, 64.0);
                this.clip("yami_liberate", t);
                thrown(this.somebody(0.4, 12.0, "marine_1", 180.0), 0.1, 1.0, t - 6, 1.6, 0.6);
                thrown(this.somebody(-1.6, 18.0, "marine_2", 180.0), -0.2, 1.0, t - 9, 1.6, 0.5);
            }
            case "rain" -> {
                this.look(-15.0, 5.0, -11.0, 1.0, 7.0, 10.0, 72.0);
                this.clip(t < 30 ? "yami_call" : "yami_rain", t < 30 ? t : t - 30);
                thrown(this.somebody(0.4, 18.0, "marine_1", 180.0), 0.1, 1.0, t - 46, 1.0, 0.7);
                thrown(this.somebody(-3.6, 20.0, "marine_2", 180.0), -0.6, 1.0, t - 50, 1.0, 0.6);
                thrown(this.somebody(3.6, 21.0, "marine_3", 180.0), 0.6, 0.5, t - 54, 1.0, 0.6);
            }
            case "sink" -> {
                this.look(-7.0, 3.6, 2.0, 0.2, 1.0, 4.6, 62.0);
                boolean up = t >= 22;
                this.clip(up ? "yami_rise" : "yami_sink", up ? t - 22 : t);
                this.me = new double[] {0.0, up ? 0.0 : t < 5 ? -0.5 * t : -9.0, up ? 8.4 : 0.0};
                thrown(this.somebody(0.2, 10.0, "marine_1", 180.0), 0.1, 1.0, t - 23, 0.6, 0.85);
            }
            case "swallow" -> {
                this.look(-7.5, 3.0, -3.0, 0.3, 1.5, 3.0, 62.0);
                this.clip("yami_vortex", Math.min(t, 50));
            }
            case "ball" -> {
                double off = ease(t, 12, 30);
                this.look(-3.6 - 9.0 * off, 2.2 + 3.4 * off, 4.2 - 7.0 * off, 0.0, 1.5 + 0.9 * off, 0.8 + 11.0 * off, 54.0 + 8.0 * off);
                this.clip("yami_ball", t);
                int hang = 24;
                for (int i = 0; i < 4; i++) {
                    double k = ease(t, hang + 2 + i * 3, hang + 36);
                    double x = (i - 1.5) * 4.2;
                    double z = 17.0 + (i % 2) * 5.0 - 2.5 * (i / 2);
                    People.Body b = this.somebody(x * (1 - k) + (i - 1.5) * 0.5 * k, z * (1 - k) + 17.5 * k, "marine_" + (i % 3 + 1), 180.0);
                    b.y = 1.3 * k;
                    thrown(b, i - 1.5, i % 2 == 0 ? 1.0 : -0.6, t - hang - YamiClock.HANGS - YamiClock.SILENT, 1.6, 1.0);
                }
            }
            case "awaken" -> {
                this.look(-5.0, 1.9, 7.4, 0.0, 2.3, 0.0, 58.0);
                this.clip("yami_awaken", t);
            }
            case "worn" -> {
                this.look(-2.5, 2.1, 4.1, 0.0, 1.35, 0.0, 50.0);
                this.clip = null;
            }
            case "behind" -> { // the torrent as its master's own camera sees it
                this.look(-1.2, 2.9, -4.2, -0.2, 1.9, 6.0, 70.0);
                this.clip("yami_liberate", t);
                thrown(this.somebody(0.4, 12.0, "marine_1", 180.0), 0.1, 1.0, t - 6, 1.6, 0.6);
            }
            default -> { // the Black World
                if (move.equals("under")) {
                    this.look(-1.5, 2.2, -11.0, 0.0, 10.0, 0.0, 80.0);
                } else {
                    this.look(-27.0, 5.0, -20.0, 0.0, 8.6, 1.0, 66.0);
                }
                this.dusk = YamiClock.dark(t, YamiClock.WORLD_LIFT);
                boolean fist = t >= YamiClock.WORLD_LIFT;
                this.clip(fist ? "yami_fist" : "yami_world", fist ? t - YamiClock.WORLD_LIFT : t);
                for (int i = 0; i < 8; i++) {
                    double a = i * 0.785 + 0.4;
                    double out = 9.0 + 3.0 * (i % 3);
                    double k = ease(t, YamiClock.WORLD_DARK + i * 2, YamiClock.WORLD_DARK + 54 + i * 3);
                    double turn = a + t * 0.02 * k;
                    double in = out * (1 - k) + (fist ? 1.2 : 5.0) * k;
                    People.Body b = this.somebody(Math.cos(turn) * in, Math.sin(turn) * in, "marine_" + (i % 3 + 1), i * 47.0);
                    b.y = (YamiClock.SUN_HIGH - 2.0 + (i % 4) * 0.8) * k;
                    if (t >= YamiClock.WORLD_LIFT + YamiClock.WORLD_FIST) {
                        b.y = Math.max(0.0, b.y - 1.9 * (t - YamiClock.WORLD_LIFT - YamiClock.WORLD_FIST));
                    }
                }
            }
        }
    }

    /** The steps of the ground as the game's client reads them (client/yami/DarkGround). */
    private com.hexhaki.piece.yami.DarkArt.Lie land(int t) {
        if (System.getenv("HILLS") == null) {
            return LAND;
        }
        com.hexhaki.piece.yami.Underfoot under = new com.hexhaki.piece.yami.Underfoot(world(0), 0.5, 0.0, 0.5, YamiClock.SPREAD_SIZE * 1.1);
        for (int k = 1; k <= t; k++) {
            under.tick(world(k - 2)); // (a client hears of a block two ticks late)
        }
        return under;
    }

    /** With HILLS set: steps, a cliff, trunks and a ravine about the user, all of it swallowed down to their feet as the dark comes by. */
    static int hills(int t, int x, int z) {
        double off = Math.hypot(x, z);
        int h = 0;
        if (x > 5 + (z * 5 & 3) / 2) {
            h = 9 - (x < 8 ? 2 : 0);
        } else if (z > 6) {
            h = Math.min(3, (z - 4) / 3);
        } else if (z < -8 && x < 2) {
            h = -9;
        } else if (x < -6) {
            h = -((-x - 4) / 3);
        } else if (x == -3 && z == 4 || x == 2 && z == -5) {
            h = 6;
        }
        return h > 0 && off <= YamiClock.spread(Math.min(Math.max(0, t), 62), YamiClock.SPREAD_SIZE) + 0.9 ? 0 : h;
    }

    private static com.hexhaki.piece.yami.Underfoot.World world(int t) {
        return (x, y, z) -> y < hills(t, x, z) ? 1.0 : 0.0;
    }

    @Override
    int lies(String move, int t, int x, int z) {
        return System.getenv("HILLS") == null ? super.lies(move, t, x, z) : hills(t, x, z);
    }

    private static final com.hexhaki.piece.yami.DarkArt.Lie LAND = System.getenv("STEPS") == null ? null : (x, z) -> high((int) Math.floor(x), (int) Math.floor(z));

    @Override
    int ground(String move, int t, int x, int z) {
        double px = x + 0.5;
        double pz = z + 0.5;
        if (move.equals("pit") && Math.hypot(px, pz - 11.0) < DarkMoves.pitSize(YamiClock.PIT_SIZE, t - 3, 200) - 0.5
            || move.equals("slam") && Math.hypot(px, pz - SLAMMED) < DarkMoves.pitSize(YamiClock.PIT_SIZE, t - 9, 200) - 0.5) {
            return -1;
        }
        return super.ground(move, t, x, z);
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        if (move.startsWith("own_")) {
            this.ownEffects(move, t, to);
            return;
        }
        Inked ink = new Inked(to, this.eye);
        this.draw(move, t, ink);
        ink.done();
        if (System.getenv("COUNT") != null) {
            System.out.println(move + " " + t + ": " + ink.quads + " quads");
        }
    }

    private void draw(String move, int t, com.hexhaki.piece.yami.Ink ink) {
        double ex = -this.eye[0];
        double ey = -this.eye[1];
        double ez = -this.eye[2];
        double[] hand = this.user.rightFist();
        double[] left = this.user.parts[3].at(0.5 / 16, 9.0 / 16, 0.0);
        double[] elbow = this.user.rightElbow();
        double[] mid = this.user.parts[2].at(0.0, 0.0, 0.0);
        double[] over = this.user.parts[2].at(1.0, 0.0, 0.0);
        if (!move.equals("sink")) {
            com.hexhaki.piece.yami.DarkArt.glove(ink, ex + elbow[0], ey + elbow[1], ez + elbow[2], ex + hand[0], ey + hand[1], ez + hand[2], over[0] - mid[0], over[1] - mid[1],
                over[2] - mid[2], 0.142, 0.0, t, SEED + 77);
        }
        double hx = ex + hand[0];
        double hy = ey + hand[1];
        double hz = ez + hand[2];
        switch (move) {
            case "rip", "neck", "kick" -> {
                int at = move.equals("rip") ? 7 : 0;
                int lands = (move.equals("rip") ? 30 : move.equals("kick") ? 6 : 999) + YamiClock.KICKS;
                People.Body b = this.others.get(0);
                if (t < 2 && at > 0) {
                    DarkMoves.reach(ink, hx, hy, hz, ex, ey + 1.2, ez + ripped(t), t, t, SEED);
                } else if (t < at) {
                    DarkMoves.held(ink, hx, hy, hz, ex, ey + 0.25, ez + ripped(t), 1.9, 0.6, Math.min(1.0, (t - 1) / 8.0), t, SEED);
                } else if (t < lands) {
                    DarkMoves.necked(ink, ex + elbow[0], ey + elbow[1], ez + elbow[2], hx, hy, hz, Math.min(1.0, (t - at + 1) / 5.0), t, SEED);
                } else {
                    DarkMoves.through(ink, ex, ey + 1.2, ez + YamiClock.ARM + 0.15, 0.0, 0.05, 1.0, 1.9, t - lands + 1, ey, t, SEED);
                    double go = Math.max(0.1, 1.7 * Math.pow(0.95, t - lands));
                    DarkMoves.kicked(ink, ex + b.x, ey + b.y + 0.8, ez + b.z, 0.0, b.y > 0.1 ? 0.2 : 0.0, b.y > 0.1 ? go : 0.1, 0.6, t - lands, YamiClock.KICK_TRAIL, t, SEED + 9);
                }
            }
            case "slam" -> {
                People.Body b = this.others.get(0);
                if (t < 8) {
                    DarkMoves.necked(ink, ex + elbow[0], ey + elbow[1], ez + elbow[2], hx, hy, hz, 1.0, t, SEED);
                }
                if (t >= 9) {
                    DarkMoves.pit(ink, ex, ey, ez + SLAMMED, YamiClock.PIT_SIZE, t - 9, YamiClock.PIT_LIFE, t, SEED, LAND);
                }
            }
            case "vortex" -> {
                double open = Math.min(1.0, Math.max(0.0, t - 6) / 9.0) * (1.0 - ease(t, 56, 60));
                DarkMoves.vortex(ink, hx, hy, hz + 0.25, 0.0, 0.0, 1.0, YamiClock.MOUTH_SIZE, open, 9.0, ey, t, SEED);
            }
            case "pit" -> DarkMoves.pit(ink, ex, ey, ez + 11.0, YamiClock.PIT_SIZE, t - 3, YamiClock.PIT_LIFE, t, SEED, LAND);
            case "spread" -> {
                double shut = Math.max(0.0, Math.min(1.0, (t - 140) / (double) YamiClock.SPREAD_SHUTS));
                if (shut < 1.0) {
                    DarkMoves.spread(ink, ex, ey, ez, YamiClock.spread(Math.min(t, 62), YamiClock.SPREAD_SIZE), shut, t, SEED, this.land(t));
                }
            }
            case "torrent", "behind" -> {
                double power = 0.8;
                double r = YamiClock.torrent(power);
                double flight = 15.0;
                double gone = R * Math.min(t, flight);
                double end = Math.max(0.0, t - flight);
                double body = Math.min(gone, DarkMoves.TORRENT_BODY) * (1.0 - Math.min(1.0, end / 6.0));
                DarkMoves.torrent(ink, ex, ey + 1.5, ez + 1.2 + gone, 0.0, 0.0, 1.0, r, body, ey, t, SEED);
                if (t >= flight) {
                    DarkMoves.burst(ink, ex, ey + 1.5, ez + 1.2 + gone, 0.0, 0.0, 1.0, 3.0 + 3.5 * power, end, ey, t, SEED + 5);
                }
            }
            case "rain" -> {
                if (t < 30) {
                    DarkMoves.call(ink, hx, hy, hz, 80.0, t, ey, t, SEED);
                }
                for (int i = 0; i < 11; i++) {
                    double a = i * 2.39996;
                    double out = i == 0 ? 0.0 : 7.0 * Math.sqrt(i / 11.0);
                    double x = ex + Math.cos(a) * out;
                    double z = ez + 19.0 + Math.sin(a) * out;
                    double age = t - 33 - i * YamiClock.MASS_SPAN / 11;
                    if (age >= 0) {
                        DarkMoves.mass(ink, x, ey, z, (i % 3 - 1) * 2.5, YamiClock.MASS_HIGH, (i % 2) * 3.0 - 1.5, 3.3, age, YamiClock.MASS_FALL, t, SEED + i * 100);
                        if (age >= YamiClock.MASS_FALL) {
                            DarkMoves.burst(ink, x, ey + 0.5, z, 0.0, 1.0, 0.0, 3.3, age - YamiClock.MASS_FALL, ey, t, SEED + i * 100 + 50);
                        }
                    }
                }
            }
            case "sink" -> {
                if (t < 22) {
                    DarkMoves.under(ink, ex, ey, ez, t, t, SEED, LAND);
                } else {
                    DarkMoves.rise(ink, ex, ey, ez + 8.4, YamiClock.RISE_SIZE, t - 22, t, SEED, LAND);
                }
            }
            case "swallow" -> { // a dragon's breath and a great ball of it, met by the vortex
                DarkMoves.vortex(ink, hx, hy, hz + 0.25, 0.0, 0.0, 1.0, YamiClock.MOUTH_SIZE * (1.0 + 0.45 * Math.min(1.0, t / 14.0)), 1.0, 9.0, ey, t, SEED);
                for (int k = 0; k * YamiClock.SWALLOWS < t; k++) {
                    double age = t - k * YamiClock.SWALLOWS;
                    if (age < DarkMoves.GULP_LIFE) {
                        DarkMoves.gulp(ink, ex + 0.4, ey + 1.7, ez + 4.6, hx, hy, hz + 0.25, k % 2 == 0 ? 2.4 : 1.4, age, t, SEED + k * 91);
                    }
                }
            }
            case "ball" -> {
                int hang = 24;
                double by = ey + 1.5;
                double bz = ez + 1.5;
                if (t < YamiClock.CRUSH) {
                    DarkMoves.pressed(ink, ex + (hand[0] + left[0]) * 0.5, ey + (hand[1] + left[1]) * 0.5 + 0.1, ez + (hand[2] + left[2]) * 0.5 + 0.3, t, YamiClock.CRUSH, ey, t, SEED);
                } else if (t < hang) {
                    double gone = (t - YamiClock.CRUSH) * YamiClock.SPHERE_SPEED;
                    DarkMoves.ball(ink, ex, by, bz + gone, 0.0, 0.0, 1.0, YamiClock.SPHERE_SIZE, gone, ey, t, SEED);
                } else if (t < hang + YamiClock.HANGS + YamiClock.SILENT) {
                    DarkMoves.hang(ink, ex, by, bz + 16.0, t - hang, YamiClock.HANGS, YamiClock.HANG_PULLS, ey, t, SEED);
                } else {
                    DarkMoves.nova(ink, ex, by, bz + 16.0, YamiClock.NOVA_SIZE, t - hang - YamiClock.HANGS - YamiClock.SILENT, ey, t, SEED);
                }
            }
            case "awaken" -> {
                DarkMoves.awake(ink, ex, ey, ez, ease(t, 13, 24), t, SEED, LAND);
                if (t >= 14) {
                    DarkMoves.burst(ink, ex, ey + 1.3, ez - 0.9, 0.0, 0.3, -0.5, 2.4, t - 14, ey, t, SEED + 3);
                }
            }
            case "worn" -> { }
            default -> {
                double fist = YamiClock.WORLD_LIFT;
                DarkMoves.world(ink, ex, ey, ez, YamiClock.WORLD_SIZE, t, t >= fist ? fist : -1.0, t, SEED, null);
                if (t >= fist + YamiClock.WORLD_FIST) {
                    DarkMoves.nova(ink, ex, ey + YamiClock.SUN_HIGH, ez, 13.0, t - fist - YamiClock.WORLD_FIST, ey, t, SEED);
                }
            }
        }
    }
}
