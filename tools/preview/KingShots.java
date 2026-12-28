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
import com.hexhaki.piece.clash.Attack;
import com.hexhaki.piece.clash.ClashMesh;
import com.hexhaki.piece.clash.ClashMight;
import com.hexhaki.piece.clash.ClashOutcome;
import com.hexhaki.piece.clash.WillStones;
import com.hexhaki.piece.fist.KingArt;
import com.hexhaki.piece.fist.KingRules;
import com.hexhaki.piece.fist.KingRules.Coat;
import com.hexhaki.piece.fist.MeetArt;
import com.hexhaki.piece.fist.MeetCamera;
import com.hexhaki.piece.fist.MeetRules;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.BoltMesh;
import com.hexhaki.piece.haki.ClashBurst;
import com.hexhaki.piece.haki.HakiColour;

/**
 * Kingbreaker and two fists meeting, as the clients draw them (fist/KingArt, fist/MeetArt): {@code KingShots MOVE OUT/ WxH FROM-TO:STEP}. MOVE:
 * {@code tap_C}, {@code hold_C} (C the coat: 0 bare, 1 Armament, 2 Ryou; tick 0 the key; held to full); {@code meet_A_B} (A and B each side's
 * strength, fist/MeetRules: tick 0 the meeting, A's win at {@value #WON} ticks after the fists touch), through the scene's own camera;
 * {@code watch_A_B} the same seen by somebody standing by; {@code beside_A_B} its bodies alone, from close beside A; any of these with a warlord's key behind it: against that warlord; {@code front_C}, {@code side_C}, {@code back_C}, {@code left_C} the hold from close up.
 */
public final class KingShots extends MoveScene {
    private static final int[] GROUND = {0x7FA05A, 0x976D4D, 0x789954, 0x8A6245};
    private static final int[] EARTH = new int[QuakeArt.BLOW_SLABS * 2];
    private static final int RED = HakiColour.RED.rim;
    private static final int OTHER = HakiColour.STRENGTH.rim;
    static final int WON = 60;
    static final double GAP = 7.0;
    static final int SEED = 11;

    static {
        for (int i = 0; i < EARTH.length; i++) {
            EARTH[i] = 0xFF000000 | GROUND[i % 2];
        }
    }

    public static void main(String[] args) throws Exception {
        run(args, KingShots::new);
    }

    private static int code(String move, int k) {
        return Integer.parseInt(move.split("_")[k]);
    }

    private static boolean tap(String move) {
        return move.startsWith("tap") || move.startsWith("owntap");
    }

    /** {@code own_C}, {@code owntap_C}: the hold and the tap through the user's own eyes (their hand, which the game draws itself, left out). */
    private static boolean own(String move) {
        return move.startsWith("own");
    }

    private static boolean scene(String move) {
        return move.startsWith("meet") || move.startsWith("watch") || move.startsWith("beside");
    }

    /** The tick the punch's force goes. */
    private static int goes(String move) {
        return tap(move) ? 2 + KingRules.TAP_AT : 40 + KingRules.HELD_AT;
    }

    @Override
    void set(String move, int t) {
        if (scene(move)) {
            meeting(move, t);
            return;
        }
        this.eye = new double[] {-6.2, 2.7, -3.2};
        this.at = new double[] {0.9, 1.35, 4.6};
        this.wide = 66.0;
        if (own(move)) {
            this.eye = new double[] {0.0, 1.62, 0.0};
            this.at = new double[] {0.0, 1.45, 8.0};
            this.wide = 70.0;
            this.gone = true;
        }
        double[][] near = {{0.35, 1.75, 3.9}, {-3.9, 1.7, 0.4}, {-1.3, 2.2, -3.4}, {3.6, 1.7, 1.6}};
        int from = java.util.Arrays.asList("front", "side", "back", "left").indexOf(move.split("_")[0]);
        if (from >= 0) {
            this.eye = near[from];
            this.at = new double[] {0.0, 1.05, 0.0};
            this.wide = 46.0;
        }
        Coat coat = Coat.byCode(code(move, 1));
        int at = goes(move);
        boolean tap = tap(move);
        if (tap) {
            this.clip = t < 2 ? null : "fist_tap";
            this.tick = t - 2;
        } else {
            this.clip = t < 40 ? "fist_hold" : "fist_throw";
            this.tick = t < 40 ? t : t - 40;
        }
        double range = KingRules.range(tap, 1.0, coat);
        double[][] stand = {{0.3, 4.0}, {-1.6, 7.5}, {1.9, 9.5}};
        String[] who = {"pirate_1", "marine_1", "pirate_2"};
        for (int i = 0; i < (from >= 0 ? 0 : stand.length); i++) {
            People.Body b = this.somebody(stand[i][0], stand[i][1], who[i], 180.0);
            double far = Math.hypot(stand[i][0], stand[i][1]);
            if (far < range + 0.4) {
                double l = Math.max(1.0E-6, far);
                double hit = at + KingRules.BLOWN * (1.0 - Math.pow(1.0 - Math.min(0.98, far / range), 1.0 / 1.8));
                thrown(b, stand[i][0] / l, stand[i][1] / l, t - hit, KingRules.push(tap, 1.0, coat) * 0.55, KingRules.lift(tap, 1.0));
            }
        }
    }

    /** The clips key no leg: the game's own walk shows through. */
    @Override
    float[][] pose(String clip, double tick) throws java.io.IOException {
        float[][] p = super.pose(clip, tick);
        p[4][7] = 0.0F;
        p[5][7] = 0.0F;
        if (this.age >= 0) { // (where the game has them look: client/fist/MeetFx.turned)
            double[] eyes = new double[2];
            MeetRules.eyes(p[0][3], p[0][4], p[0][6], this.age, this.over, eyes);
            p[1][3] = (float) eyes[0];
            p[1][4] = (float) eyes[1];
        }
        return p;
    }

    @Override
    int ground(String move, int t, int x, int z) {
        int rgb = super.ground(move, t, x, z);
        return hole(move, t, x, z) > 0 ? -1 : rgb;
    }

    /** How many blocks the punch has torn out of the ground at ({@code x}, {@code z}) by now (server/Kingbreaker.ground). */
    private static int hole(String move, int t, int x, int z) {
        if (scene(move)) {
            // the crater the end leaves (server/FistClash.burst, server/Craters.open), torn out over a few ticks
            double m = MeetRules.might(code(move, 1), code(move, 2));
            double since = t - MeetRules.meets(MeetRules.APART) - WON - MeetRules.BREAKS;
            int deep = 0;
            double rr = Math.min(MeetRules.crater(m), since * 1.4);
            double mid = z + 0.5 - MeetRules.given(1.0) - MeetRules.beyond(m);
            for (int y = 1; y < 6 && since > 0; y++) {
                double rough = rr * (0.8 + 0.3 * com.hexhaki.piece.dragon.FireMesh.rand(x * 31 + z * 57, y));
                deep = x * x + y * y + mid * mid <= rough * rough ? y : deep;
            }
            return deep;
        }
        Coat coat = Coat.byCode(code(move, 1));
        boolean tap = tap(move);
        double range = KingRules.range(tap, 1.0, coat);
        double deep = KingRules.breaks(z + 0.5, x + 0.5, range, KingRules.half(tap, 1.0, coat), tap ? KingRules.TAP_DEEP : KingRules.HELD_DEEP,
            com.hexhaki.piece.dragon.FireMesh.rand(x * 31 + z * 57, 3));
        return deep > 0.0 && t > goes(move) + (int) KingRules.arrives(z + 0.5, range) ? Math.max(1, (int) Math.round(deep)) : 0;
    }

    /** The holes' floors and walls: earth, stone under it. */
    private static void holes(String move, int t, People.Canvas to) {
        for (int x = -16; x < 16; x++) {
            for (int z = -8; z < 24; z++) {
                int deep = hole(move, t, x, z);
                if (deep == 0) {
                    continue;
                }
                to.quad(new double[][] {{x, -deep, z}, {x + 1, -deep, z}, {x + 1, -deep, z + 1}, {x, -deep, z + 1}}, null, null, earth(deep, x + z), false);
                int[][] beside = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
                for (int[] b : beside) {
                    for (int y = hole(move, t, x + b[0], z + b[1]); y < deep; y++) {
                        double wx = x + (b[0] > 0 ? 1 : 0);
                        double wz = z + (b[1] > 0 ? 1 : 0);
                        double[][] side = b[0] != 0 ? new double[][] {{wx, -y, z}, {wx, -y, z + 1}, {wx, -y - 1, z + 1}, {wx, -y - 1, z}}
                            : new double[][] {{x, -y, wz}, {x + 1, -y, wz}, {x + 1, -y - 1, wz}, {x, -y - 1, wz}};
                        to.quad(side, null, null, com.hexhaki.piece.dragon.FireMesh.mix(earth(y, x + z), 0x000000, b[0] != 0 ? 0.3 : 0.18), false);
                    }
                }
            }
        }
    }

    private static int earth(int y, int chequer) {
        return y >= 3 ? 0x7D7D7D : (chequer & 1) == 0 ? 0x8A6245 : 0x7F5A3F;
    }

    private double might;
    private double age = -1.0;
    private double over;
    private double[] ends = new double[2];
    private double v;
    private int touch;

    /** The warlord a move's name ends in ({@code meet_A_B_halvard}), or null: B is a player. */
    private static com.hexhaki.piece.npc.WarlordRules.Who boss(String move) {
        String[] parts = move.split("_");
        for (com.hexhaki.piece.npc.WarlordRules.Who who : com.hexhaki.piece.npc.WarlordRules.Who.values()) {
            if (parts.length > 3 && who.key.equals(parts[3])) {
                return who;
            }
        }
        return null;
    }

    /** What a warlord's body does {@code t} ticks into the meeting (server/FistClash.clip, client/npc/WarlordRenderer.posed, client/fist/MeetFx.eyes). */
    private float[][] warlord(com.hexhaki.piece.npc.WarlordRules.Who who, int t, double since) {
        int[] acts = {com.hexhaki.piece.npc.Warlord.FISTED, com.hexhaki.piece.npc.Warlord.RUSHING, com.hexhaki.piece.npc.Warlord.SWINGING, com.hexhaki.piece.npc.Warlord.PRESSING};
        double[] began = {0.0, MeetRules.GATHER, this.touch - MeetRules.SWING, this.touch};
        int now = since >= 0 ? 3 : since >= -MeetRules.SWING ? 2 : t >= MeetRules.GATHER ? 1 : 0;
        float[][] p = com.hexhaki.piece.client.npc.StylePoser.warlord(com.hexhaki.piece.npc.WarlordWill.clip(who, acts[now]), t - began[now]);
        double[] eyes = new double[2];
        MeetRules.eyes(p[0][3], p[0][4], p[0][6] * 0.5, this.age, this.over, eyes);
        double u = Math.min(1.0, (t - began[now]) / com.hexhaki.piece.npc.WarlordShow.BLENDS);
        if (now > 0 && u < 1.0) {
            p = com.hexhaki.piece.npc.WarlordShow.mix(com.hexhaki.piece.client.npc.StylePoser.warlord(com.hexhaki.piece.npc.WarlordWill.clip(who, acts[now - 1]), t - began[now - 1]), p,
                (float) (u * u * (3.0 - 2.0 * u)));
        }
        p[1][3] = (float) eyes[0];
        p[1][4] = (float) eyes[1];
        p[1][7] = 1.0F;
        return p;
    }

    /** The two of them, {@code t} ticks into the meeting. */
    private void meeting(String move, int t) {
        int a = code(move, 1);
        int b = code(move, 2);
        this.might = MeetRules.might(a, b);
        double back = MeetRules.APART / 2.0;
        int run = MeetRules.run(MeetRules.APART);
        this.touch = MeetRules.GATHER + run;
        double since = t - this.touch;
        this.v = since < 0 ? 0.0 : Math.min(1.0, since < 25 ? -0.28 * Math.sin(Math.PI * since / 25.0) : (since - 25.0) / (WON - 25.0));
        double given = since < 0 ? 0.0 : MeetRules.given(this.v);
        double out = MeetRules.out(t, GAP / 2.0, back, run);
        double up = MeetRules.leap(t, back - GAP / 2.0);
        this.ends[0] = -out + given;
        this.ends[1] = out + given;
        this.me = new double[] {0.0, up, this.ends[0]};
        double over = since - WON;
        String mine = MeetRules.beat(t, this.touch, over, true).clip();
        String theirs = MeetRules.beat(t, this.touch, over, false).clip();
        double at = MeetRules.beat(t, this.touch, over, true).tick();
        this.age = t;
        this.over = over;
        this.clip = mine;
        this.tick = at;
        People.Body foe = this.somebody(0.0, this.ends[1], "pirate_1", 180.0);
        foe.y = up;
        foe.elbows = true;
        // client/fist/MeetFx.legs, from a walk that stood at its beginning
        double falls = MeetRules.falls(0.0);
        this.swing = foe.swing = (float) MeetRules.walked(t, this.touch, falls);
        this.amount = (float) Math.min(1.0, over < MeetRules.BREAKS ? MeetRules.stride(t, this.touch, falls) : MeetRules.stands(over));
        foe.amount = over < MeetRules.BREAKS ? this.amount : 0.0F;
        com.hexhaki.piece.npc.WarlordRules.Who boss = boss(move);
        try {
            foe.pose = boss == null ? this.pose(theirs, at) : this.warlord(boss, t, since);
        } catch (java.io.IOException missing) {
            throw new java.io.UncheckedIOException(missing);
        }
        if (boss != null) {
            foe.file = People.SKINS + "warlord_" + boss.key + ".png";
            foe.elbows = false;
            foe.base = new People.Frame().move(foe.x, foe.y, foe.z).size(boss.size, boss.size, boss.size);
        }
        if (over >= MeetRules.BREAKS) {
            double fell = over - MeetRules.BREAKS;
            this.me[1] = -Math.min(hole(move, t, 0, (int) Math.floor(this.ends[0])), 0.04 * fell * fell);
            thrown(foe, 0.0, 1.0, over - MeetRules.BREAKS, MeetRules.THROWN * 0.6, 0.35);
        }
        if (move.startsWith("beside") && boss != null) {
            this.eye = new double[] {3.4 * boss.size, 1.35 * boss.size, this.ends[1] - 0.3};
            this.at = new double[] {0.0, 1.0 * boss.size, this.ends[1] - 0.3};
            this.wide = 50.0;
            return;
        }
        if (move.startsWith("beside")) { // the body alone, the camera going along with it
            this.eye = new double[] {-3.4, 1.35, this.ends[0] + 0.3};
            this.at = new double[] {0.0, 1.0, this.ends[0] + 0.3};
            this.wide = 46.0;
            return;
        }
        if (move.startsWith("watch")) {
            this.eye = new double[] {-11.0, 2.6, -1.0};
            this.at = new double[] {0.0, 1.5, 0.3};
            this.wide = 66.0;
            return;
        }
        double[] eye = new double[3];
        double[] look = new double[3];
        this.wide = MeetCamera.at(t, this.touch, over >= 0 ? this.touch + WON : Double.NaN, new double[] {0.0, 1.3, 0.0}, new double[] {0.0, 0.0, 1.0}, MeetRules.APART, 1.0, eye, look);
        this.eye = eye;
        this.at = look;
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        if (scene(move)) {
            if (!move.startsWith("beside")) {
                meets(move, t, to, ex, ey, ez);
            }
            return;
        }
        Coat coat = Coat.byCode(code(move, 1));
        int rgb = KingArt.rgb(coat, RED);
        int core = KingArt.core(coat, 0x0A0306);
        int at = goes(move);
        boolean tap = tap(move);
        double[] fist = own(move) ? new double[] {-0.38, 1.3, 0.62} : this.user.rightFist();
        if (!tap && t < at) {
            held(fist, own(move) ? new double[] {-0.38, 1.3, 0.0} : this.user.rightElbow(), ex, ey, ez, KingRules.charge(t), t, coat, rgb, core, SEED);
        }
        double age = t - at;
        if (age >= 0) {
            KingArt.punch(this.sink, -ex, 1.35 - ey, 0.8 - ez, 0.0, 0.0, 1.0, KingRules.range(tap, 1.0, coat), KingRules.half(tap, 1.0, coat), age,
                KingRules.strength(tap, 1.0, coat), rgb, core, SEED);
            double range = KingRules.range(tap, 1.0, coat);
            double strength = KingRules.strength(tap, 1.0, coat);
            holes(move, t, to);
            for (int k = 0; k < KingRules.bursts(tap); k++) {
                double along = KingRules.burst(k, tap, range);
                debris(age - (int) KingRules.arrives(along, range), SEED + k * 40, KingRules.aside(k, along, KingRules.half(tap, 1.0, coat)), along, 2.5 + along * 0.55, 0.45 + 0.6 * strength, KingRules.chunks(tap, strength), ex, ey, ez);
            }
            if (coat == Coat.RYOU) {
                // server/ConquerorAura.lightning, as client/haki/ConquerorSparksClient draws it
                double out = 0.8 + Math.min(range * 0.6, tap ? 4.5 : 9.0);
                double radius = tap ? 4.0 : 8.0;
                for (Bolt bolt : com.hexhaki.piece.haki.ConquerorStorm.blast(Math.max(1.8, Math.min(9.0, radius * 0.8)), (int) Math.max(3, Math.min(14, 3 + radius * 0.9)), -1.35, 31, 1.0)) {
                    BoltMesh.build(bolt.tinted(RED), BoltMesh.Frame.at(-ex, 1.35 - ey, out - ez), age - bolt.delay, 2.0 * Math.tan(Math.toRadians(35.0)) / 1080.0, 0.5,
                        (glow, xyz, argb) -> this.sink.quad(xyz, glow ? ReleaseShots.light(argb) : argb));
                }
            }
            for (People.Body b : this.others) {
                double far = Math.hypot(b.x, b.z);
                if (far < 30 && age < 14) {
                    double hit = age - KingRules.BLOWN * 0.45;
                    if (hit >= 0 && hit < 10 && b.y > 0.0) {
                        KingArt.struck(this.sink, b.x - ex, b.y + 1.0 - ey, b.z - ez, 0.0, 0.0, 1.0, 1.8, hit, rgb, core, SEED + 5);
                    }
                }
            }
        }
    }

    /** client/fist/KingFx.hold. */
    private void held(double[] fist, double[] elbow, double ex, double ey, double ez, double charge, double time, Coat coat, int rgb, int core, int seed) {
        double[] w = {fist[0] - elbow[0], fist[1] - elbow[1], fist[2] - elbow[2]};
        double l = Math.max(1.0E-6, Math.sqrt(w[0] * w[0] + w[1] * w[1] + w[2] * w[2]));
        double k = KingArt.KNUCKLES / l;
        KingArt.hold(this.sink, fist[0] - w[0] * k - ex, fist[1] - w[1] * k - ey, fist[2] - w[2] * k - ez, w[0] / l, w[1] / l, w[2] / l, charge, time, coat, rgb, core, seed);
    }

    /** server/IronFist.debris as client/ironfist/IronFx draws it. */
    private void debris(double age, int seed, double x, double z, double reach, double lift, int count, double ex, double ey, double ez) {
        double[] p = new double[4];
        for (int k = 0; k < count && age >= 0.0 && age < 50.0; k++) {
            com.hexhaki.piece.ironfist.IronArt.thrown(k, seed, reach, lift, age, p);
            if (p[1] >= -3.0) {
                double near = Math.sqrt(Math.pow(x + p[0] - ex, 2) + Math.pow(p[1] - ey, 2) + Math.pow(z + p[2] - ez, 2));
                double clear = Math.min(1.0, (near - 1.4) / 2.2);
                if (clear <= 0.0) {
                    continue;
                }
                com.hexhaki.piece.ironfist.IronArt.chunk(this.sink, x + p[0] - ex, p[1] - ey, z + p[2] - ez, 0.3 + 0.55 * com.hexhaki.piece.dragon.FireMesh.rand(seed, k + 240), p[3], seed + k,
                    clear * Math.min(1.0, (50.0 - age) / 8.0));
            }
        }
    }

    private void meets(String move, int t, People.Canvas to, double ex, double ey, double ez) {
        int a = code(move, 1);
        int b = code(move, 2);
        int rgbA = colour(a, RED);
        int rgbB = colour(b, OTHER);
        int coreA = a >= 900 ? HakiColour.bodyFor(RED) : a > 0 ? 0x0C0716 : 0x7E98B0;
        int coreB = b >= 900 ? HakiColour.bodyFor(OTHER) : b > 0 ? 0x0C0716 : 0x7E98B0;
        double since = t - this.touch;
        for (int side = 0; side < 2 && since < MeetArt.KICKS; side++) { // client/fist/MeetFx.charge
            double way = side == 0 ? 1.0 : -1.0;
            int rgb = side == 0 ? rgbA : rgbB;
            int core = side == 0 ? coreA : coreB;
            double from = -way * MeetRules.APART / 2.0;
            MeetArt.kick(this.sink, -ex, -ey, from - ez, 0.0, way, t - MeetRules.BACK, 0.35, this.might, rgb, core, SEED + side + 40);
            MeetArt.kick(this.sink, -ex, -ey, from - ez, 0.0, way, t - MeetRules.GATHER, 1.0, this.might, rgb, core, SEED + side + 50);
            if (t > MeetRules.GATHER && since < 0) {
                MeetArt.wave(this.sink, -ex, -ey, this.ends[side] - ez, 0.0, way, (t - MeetRules.GATHER) / (double) (this.touch - MeetRules.GATHER), t, this.might, rgb, core, SEED + side);
            }
        }
        if (since < 0) {
            double[] mine = this.user.rightFist();
            double[] theirs = this.others.get(0).rightFist();
            double charge = Math.min(1.0, t / (double) MeetRules.GATHER);
            held(mine, this.user.rightElbow(), ex, ey, ez, charge, t, coat(a), rgbA, coreA, SEED);
            held(theirs, this.others.get(0).rightElbow(), ex, ey, ez, charge, t + 3, coat(b), rgbB, coreB, SEED + 1);
            WillStones.draw(this.sink, -ex, -ey, -ez, MeetArt.round(MeetRules.APART), this.might, t * 1.6, -1.0, SEED, null, EARTH, 1.27);
            return;
        }
        double over = since - WON;
        double mz = MeetRules.given(this.v);
        double y = 1.27;
        double burst = over - MeetRules.BREAKS;
        double[] lies = new double[QuakeArt.BLOW_SLABS];
        for (int k = 0; k < lies.length; k++) {
            double[] slab = QuakeArt.blowSlab(SEED, k, MeetArt.broken(this.might));
            lies[k] = Math.cos(slab[0]) * ex + Math.sin(slab[0]) * ez > 0.8 ? Double.NaN : 0.0; // none between the camera and them
        }
        MeetArt.floor(this.sink, -ex, -ey, -ez, this.might, since, burst, SEED, lies, EARTH);
        WillStones.draw(this.sink, -ex, -ey, -ez, MeetArt.round(MeetRules.APART), this.might, (this.touch + since) * 1.6, burst < 0 ? -1.0 : burst, SEED, null, EARTH, 1.27);
        if (burst < 0) {
            MeetArt.held(this.sink, -ex, y - ey, mz - ez, 0.0, 0.0, 1.0, since, this.v, over < 0 ? 0.0 : over / MeetRules.BREAKS, this.might, rgbA, coreA, rgbB, coreB, SEED);
            for (int k = 0; k * 13 <= since; k++) {
                if (since - k * 13 < 20 && Math.max(a, b) >= 1200) {
                    bolts((float) (0.3 + 0.35 * this.might), over < 0 ? rgbA : rgbA, over < 0 ? rgbB : rgbA, since - k * 13, 71L + k, -ex, y - ey, mz - ez, 1.27);
                }
            }
        } else {
            holes(move, t, to);
            KingArt.punch(this.sink, -ex, y - ey, mz - ez, 0.0, 0.0, 1.0, 18.0, 32.0, burst, 1.0, rgbA, coreA, SEED + 9);
            if (Math.max(a, b) >= 1200) {
                bolts((float) (2.4 * (1.0 + 0.3 * this.might)), rgbA, rgbA, burst, 99L, -ex, y - ey, mz + 1.0 - ez, 1.27);
            }
            for (int k = 0; k < 4; k++) {
                double r = Math.PI * 2.0 * (k + 0.5) / 4;
                debris(burst, SEED + k * 40, Math.cos(r) * 1.5, mz + MeetRules.beyond(this.might) + Math.sin(r) * 1.5, 6.0 + 4.0 * this.might, 0.8 + 0.4 * this.might, 4 + (int) (3 * this.might), ex, ey, ez);
            }
            ClashMesh.draw(this.sink, new ClashMesh.Clash(-ex, y - ey, mz - ez, 0.0, 0.0, 1.0, 2.4F, ClashOutcome.Kind.OVERWHELMING, 0, a >= 900, a >= 900, false, 0xFF000000 | rgbA,
                0xFF000000 | rgbA, Attack.Look.PLAIN, Attack.Look.PLAIN, 1.27, SEED + 4, ClashMight.MOST, EARTH), burst);
        }
    }

    private static Coat coat(int strength) {
        return strength >= 900 ? Coat.RYOU : strength > 0 ? Coat.ARMAMENT : Coat.BARE;
    }

    private static int colour(int strength, int will) {
        return KingArt.rgb(coat(strength), will);
    }

    private void bolts(float power, int a, int b, double age, long number, double x, double y, double z, double floor) {
        for (Bolt bolt : ClashBurst.bolts(power, a, b, floor, number)) {
            BoltMesh.build(bolt, BoltMesh.Frame.at(x, y, z), age - bolt.delay, 2.0 * Math.tan(Math.toRadians(35.0)) / 1080.0, 0.5,
                (glow, xyz, argb) -> this.sink.quad(xyz, glow ? ReleaseShots.light(argb) : argb));
        }
    }
}
