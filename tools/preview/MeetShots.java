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
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.BoltMesh;
import com.hexhaki.piece.haki.ClashArt;
import com.hexhaki.piece.haki.ClashBurst;
import com.hexhaki.piece.haki.ClashFinale;
import com.hexhaki.piece.haki.ConquerorClashRules;

/**
 * Two who meet head on, as the clients draw it (clash/ClashMesh, clash/WillStones): {@code MeetShots MOVE OUT/ WxH FROM-TO:STEP}, tick 0 the
 * moment they meet. MOVE: {@code fists_M} (two bare fists), {@code ryou_M} (two Ryou users' fists, their lightning with it), {@code blades_M}, M how
 * mighty the two are in hundredths (0: beginners, 100: masters, 160: Legends); {@code wills_M} (two Conqueror's wills: tick 0 they meet, the
 * bubble bursts at {@value #BURST}).
 */
public final class MeetShots extends MoveScene {
    private static final int[] GROUND = {0x7FA05A, 0x976D4D, 0x789954, 0x8A6245};
    private static final int[] EARTH = new int[QuakeArt.BLOW_SLABS * 2];
    private static final int RED = 0xE0242C;
    private static final int BLUE = 0x2A7BFF;
    /** How far apart two fists' owners stand when they meet, and two wills'. */
    private static final double APART = 2.6;
    private static final double WILLS = 14.0;
    static final int BURST = 130;
    /** A punch lands this far into its clip; how far the two are sent back in a tick (Clashes.apply), slowing as they slide. */
    private static final double LANDS = 4.0;
    private static final double SLIDE = 0.35;

    static {
        for (int i = 0; i < EARTH.length; i++) {
            EARTH[i] = 0xFF000000 | GROUND[i % 2];
        }
    }

    public static void main(String[] args) throws Exception {
        run(args, MeetShots::new);
    }

    private static double might(String move) {
        return Integer.parseInt(move.substring(move.indexOf('_') + 1)) / 100.0;
    }

    private static boolean wills(String move) {
        return move.startsWith("wills");
    }

    @Override
    void set(String move, int t) {
        double might = might(move);
        if (wills(move)) {
            this.eye = new double[] {-27.0, 8.5, -7.0};
            this.at = new double[] {0.0, 3.4, 0.0};
            this.wide = 70.0;
            this.me = new double[] {0.0, 0.0, -WILLS / 2.0};
            this.clip = "conqueror_clash";
            this.tick = Math.min(t, 20);
            People.Body b = this.somebody(0.0, WILLS / 2.0, "pirate_1", 180.0);
            try {
                b.pose = this.pose(this.clip, this.tick);
            } catch (java.io.IOException missing) {
                throw new java.io.UncheckedIOException(missing);
            }
            b.elbows = true;
            return;
        }
        this.eye = new double[] {-9.0, 1.9, -0.8}; // (somebody standing by, on a low step)
        this.at = new double[] {0.0, 1.35, 0.0};
        this.wide = 70.0;
        double back = 0.0;
        for (int k = 0; k < t; k++) {
            back += SLIDE * ClashMight.further(might) * Math.pow(0.6, k);
        }
        boolean blades = move.startsWith("blades");
        this.clip = t <= 0 ? "style_brawler_m1_straight" : "style_black_leg_clash";
        this.tick = t <= 0 ? Math.max(0.0, LANDS + t) : Math.min(15.0, t);
        double step = t < 0 ? -0.18 * t : 0.0;
        this.me = new double[] {0.0, 0.0, -APART / 2.0 - back - step};
        People.Body b = this.somebody(0.0, APART / 2.0 + back + step, blades ? "marine_1" : "pirate_1", 180.0);
        b.elbows = true;
        try {
            b.pose = this.pose(this.clip, this.tick);
        } catch (java.io.IOException missing) {
            throw new java.io.UncheckedIOException(missing);
        }
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        double might = might(move);
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        if (t < 0) {
            return;
        }
        if (wills(move)) {
            wills(might, t, ex, ey, ez);
            return;
        }
        boolean ryou = move.startsWith("ryou");
        boolean steel = move.startsWith("blades");
        float power = might > 0.5 ? 1.8F : 1.2F;
        double heaved = ClashMight.heaved(might);
        if (heaved > 0.0) {
            QuakeArt.blow(this.sink, -ex, -ey, -ez, heaved, Math.min(1.0, might), t, this.seed, null, EARTH);
        }
        Attack.Look look = steel ? Attack.Look.STEEL : Attack.Look.PLAIN;
        ClashMesh.draw(this.sink, new ClashMesh.Clash(-ex, 1.3 - ey, -ez, 0.0, 0.0, 1.0, power, ClashOutcome.Kind.EQUAL, 0, ryou, ryou, steel,
            ryou ? 0xFF000000 | RED : 0, ryou ? 0xFF000000 | BLUE : 0, look, look, 1.3, this.seed, might, EARTH), t);
        if (ryou) {
            bolts((float) (power * (1.0 + 0.25 * might)), RED, BLUE, t, 23L, -ex, 1.3 - ey, -ez);
        }
    }

    private void bolts(float power, int a, int b, double age, long number, double x, double y, double z) {
        for (Bolt bolt : ClashBurst.bolts(power, a, b, 1.3, number)) {
            BoltMesh.build(bolt, BoltMesh.Frame.at(x, y, z), age - bolt.delay, 2.0 * Math.tan(Math.toRadians(35.0)) / 1080.0, 0.5,
                (glow, xyz, argb) -> this.sink.quad(xyz, glow ? ReleaseShots.light(argb) : argb));
        }
    }

    private void wills(double might, int t, double ex, double ey, double ez) {
        double radius = ConquerorClashRules.bubble(WILLS) * ClashMight.bubble(might);
        double y = 1.62 - ey;
        double[] middle = {-ex, y, -ez};
        BoltMesh.Sink lit = (glow, xyz, argb) -> this.sink.quad(xyz, glow ? ReleaseShots.light(argb) : argb);
        double since = t - BURST;
        WillStones.draw(this.sink, -ex, -ey, -ez, radius, might, t, since, this.seed, null, EARTH);
        double heaved = ClashMight.heaved(might);
        if (heaved > 0.0 && t < QuakeArt.BLOW_LIFE) {
            QuakeArt.blow(this.sink, -ex, -ey, -ez, heaved, Math.min(1.0, might), t, this.seed, null, EARTH);
        }
        if (since >= 0.0) {
            double broken = ClashMight.burst(might) * radius;
            if (broken > 0.0) {
                QuakeArt.blow(this.sink, -ex, -ey, -ez, broken, Math.min(1.0, 0.45 + 0.5 * might), since, 29, null, EARTH);
            }
            ClashArt.explosion(middle, radius, since, RED, 0.5, lit);
            bolts((float) (3.0 * (1.0 + 0.4 * might)), RED, RED, since, 29L, middle[0], middle[1], middle[2]);
            return;
        }
        ClashMesh.draw(this.sink, new ClashMesh.Clash(middle[0], y, middle[2], 0.0, 0.0, 1.0, 3.0F, ClashOutcome.Kind.EQUAL, 0, false, false, false,
            0xFF000000 | RED, 0xFF000000 | BLUE, Attack.Look.PLAIN, Attack.Look.PLAIN, 1.62, this.seed, might, EARTH), t);
        double won = Math.max(0.0, t - (BURST - ClashFinale.EXPLODE));
        ClashArt.impact(middle[0], middle[1], middle[2], 0.0, 0.0, -1.0, t, RED, won > 10 ? RED : BLUE, 0.5, lit);
        ClashArt.stream(new double[] {-ex, y, -WILLS / 2.0 - ez}, middle, t, RED, 0.5, lit);
        if (won < 10.0) {
            ClashArt.stream(new double[] {-ex, y, WILLS / 2.0 - ez}, middle, t, BLUE, 0.5 * (1.0 - won / 10.0), lit);
        }
        double swell = ClashFinale.swell(won);
        ClashArt.bubble(middle, radius * (1.0 + ClashFinale.SWELL * swell), t, 0.5, lit);
        if (won > 0.0) {
            ClashArt.swollen(middle, radius, t, swell, RED, 0.5, lit);
        }
        ClashArt.wave(middle[0], middle[1], middle[2], 0.0, 0.0, -1.0, 1.62, radius * 1.6, t, RED, BLUE, 0.5, lit);
        double last = t < 9 ? t : t % 9;
        bolts((float) ((t < 9 ? 3.0 : 2.0) * (1.0 + 0.4 * might)), RED, won > 0.0 ? RED : BLUE, last, 77L + t / 9, middle[0], middle[1], middle[2]);
    }
}
