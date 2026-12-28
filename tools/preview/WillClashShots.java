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
import com.hexhaki.piece.clash.ClashMight;
import com.hexhaki.piece.clash.WillStones;
import com.hexhaki.piece.fist.MeetArt;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.BoltMesh;
import com.hexhaki.piece.haki.ClashArt;
import com.hexhaki.piece.haki.ClashBurst;
import com.hexhaki.piece.haki.ClashFinale;
import com.hexhaki.piece.haki.ConquerorClashRules;
import com.hexhaki.piece.haki.HakiColour;
import com.hexhaki.piece.haki.WillArt;

/**
 * Two Conqueror's wills against each other, as the clients draw it (haki/WillArt, haki/ClashArt): {@code WillClashShots MOVE OUT/ WxH FROM-TO:STEP}.
 * MOVE: {@code clash_M} (M how mighty the two are in hundredths, 160: Legends; tick 0 they meet, the user falls behind, turns it and wins at
 * {@value #WON}) from behind the user, {@code beaten_M} the same from behind the other, {@code eyes_M} with the user's own eyes, {@code watch_M} seen by somebody standing by,
 * {@code far_M} and {@code near_M} as clash with the two far apart or close; {@code body_CLIP} one body in one of its clips from beside, {@code front_CLIP} from before it.
 */
public final class WillClashShots extends MoveScene {
    private static final int[] GROUND = {0x5A7544, 0x6E5139, 0x556F41, 0x664A34};
    private static final int[] EARTH = new int[QuakeArt.BLOW_SLABS * 2];
    private static final int RED = HakiColour.RED.rim;
    private static final int OTHER = HakiColour.STRENGTH.rim;
    static final int WON = 100;
    private static final double EYES = 1.62;

    static {
        for (int i = 0; i < EARTH.length; i++) {
            EARTH[i] = 0xFF000000 | GROUND[i % 2];
        }
    }

    private double age;
    private double over = -1.0;
    private double v;
    private double might;
    private double gap = 14.0;
    private final double[][] feet = {{0.0, 0.0, 0.0}, {0.0, 0.0, 0.0}};

    public static void main(String[] args) throws Exception {
        run(args, WillClashShots::new);
    }

    private static boolean scene(String move) {
        return !move.startsWith("body") && !move.startsWith("front");
    }

    /** The bar at {@code t}: against the user first, then turned and won. */
    private static double bar(double t) {
        double u = t - ConquerorClashRules.INTRO;
        return u <= 0.0 ? 0.0 : t >= WON ? 1.0 : u < 26.0 ? -0.5 * Math.sin(Math.PI * 0.5 * u / 26.0) : -0.5 + 1.5 * Math.pow((u - 26.0) / (WON - ConquerorClashRules.INTRO - 26.0), 1.3);
    }

    /** What each does at {@code t}: {clip, tick} (server/ConquerorClash.step). */
    private static Object[] act(int side, double t) {
        if (t >= WON) {
            return new Object[] {side > 0 ? ClashFinale.winClip(ClashFinale.DARK) : ClashFinale.LOSE_CLIP, t - WON};
        }
        return new Object[] {"conqueror_clash", t};
    }

    @Override
    void set(String move, int t) {
        String[] parts = move.split("_", 2);
        this.age = t;
        if (!scene(move)) {
            this.clip = parts[1];
            this.tick = t;
            this.eye = parts[0].equals("front") ? new double[] {-1.5, 1.6, 3.6} : new double[] {-3.6, 1.45, 0.5};
            this.at = new double[] {0.0, 1.0, 0.15};
            this.wide = 46.0;
            return;
        }
        this.dusk = 0.62;
        this.might = Integer.parseInt(parts[1]) / 100.0;
        if (parts[0].equals("far")) {
            this.gap = 34.0;
        }
        if (parts[0].equals("near")) {
            this.gap = 5.0;
        }
        this.v = bar(t);
        this.over = t >= WON ? t - WON : -1.0;
        double half = this.gap / 2.0;
        double fell = this.over - ClashFinale.EXPLODE;
        this.feet[0][2] = -half;
        this.feet[1][2] = half;
        this.me = this.feet[0].clone();
        Object[] mine = act(1, t);
        Object[] theirs = act(-1, t);
        this.clip = (String) mine[0];
        this.tick = (double) mine[1];
        People.Body foe = this.somebody(0.0, this.feet[1][2], "pirate_1", 180.0);
        foe.elbows = true;
        try {
            foe.pose = this.pose((String) theirs[0], (double) theirs[1]);
        } catch (java.io.IOException missing) {
            throw new java.io.UncheckedIOException(missing);
        }
        if (fell >= 0.0) {
            thrown(foe, 0.0, 1.0, fell, 3.0, 0.3);
        }
        this.wide = 70.0;
        if (parts[0].equals("watch")) {
            this.eye = new double[] {-15.0, 3.4, -3.0};
            this.at = new double[] {0.0, 2.2, 0.5};
        } else if (parts[0].equals("eyes")) {
            this.eye = new double[] {0.0, EYES, -half};
            this.at = new double[] {0.0, EYES, 0.0};
            this.me = new double[] {0.0, -50.0, 0.0};
        } else if (parts[0].equals("beaten")) {
            this.eye = new double[] {0.0, EYES + 0.35, half + 4.0};
            this.at = new double[] {0.0, EYES, 0.0};
        } else {
            this.eye = new double[] {0.0, EYES + 0.35, -half - 4.0};
            this.at = new double[] {0.0, EYES, 0.0};
        }
    }

    /** client/haki/ConquerorClashFx.draw and storm. */
    @Override
    void effects(String move, int t, People.Canvas to) {
        if (!scene(move)) {
            return;
        }
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        double radius = ConquerorClashRules.bubble(this.gap) * ClashMight.bubble(this.might);
        double[] middle = {-ex, EYES - ey, -ez};
        double burst = this.over - ClashFinale.EXPLODE;
        BoltMesh.Sink lit = (glow, xyz, argb) -> this.sink.quad(xyz, glow ? ReleaseShots.light(argb) : argb);
        double[][] rel = new double[2][];
        for (int i = 0; i < 2; i++) {
            rel[i] = new double[] {this.feet[i][0] - ex, this.feet[i][1] - ey, this.feet[i][2] - ez};
        }
        WillArt.Scene s = new WillArt.Scene(middle[0], middle[1], middle[2], 0.0, 0.0, 1.0, 0.0, 1.0, rel[0], rel[1], this.gap / 2.0, radius, t, this.v, this.over < 0.0 ? 0 : 1,
            this.over, burst >= 0.0 ? burst : -1.0, this.might, RED, HakiColour.bodyFor(RED), OTHER, HakiColour.bodyFor(OTHER), this.seed, move.startsWith("eyes") ? 1 : 0);
        double[] lies = new double[QuakeArt.BLOW_SLABS];
        for (int k = 0; k < lies.length; k++) {
            double[] slab = QuakeArt.blowSlab(this.seed, k, MeetArt.broken(WillArt.broken(this.might)));
            lies[k] = WillArt.open(Math.cos(slab[0]) * slab[1], Math.sin(slab[0]) * slab[1], 0.0, 1.0, this.gap / 2.0) ? 0.0 : Double.NaN;
        }
        WillStones.draw(this.sink, -ex, -ey, -ez, radius, this.might, t, burst >= 0.0 ? burst : -1.0, this.seed, null, EARTH, EYES);
        WillArt.draw(this.sink, s, new double[] {-ex, -ey, -ez}, lies, EARTH);
        double shine = 0.5;
        if (burst >= 0.0) {
            double broken = ClashMight.burst(this.might) * radius;
            if (broken > 0.0) {
                double[] stands = new double[QuakeArt.BLOW_SLABS];
                for (int k = 0; k < stands.length; k++) {
                    double[] slab = QuakeArt.blowSlab(29, k, broken);
                    stands[k] = WillArt.open(Math.cos(slab[0]) * slab[1], Math.sin(slab[0]) * slab[1], 0.0, 1.0, this.gap / 2.0) ? 0.0 : Double.NaN;
                }
                WillArt.crater(this.sink, -ex, -ey, -ez, broken, Math.min(1.0, 0.45 + 0.5 * this.might), burst, 29, stands, EARTH);
            }
            ClashArt.explosion(middle, radius, burst, RED, shine, lit);
            bolts((float) (3.0 * (1.0 + 0.4 * this.might)), RED, RED, burst, 29L, middle);
            return;
        }
        double won = Math.max(0.0, this.over);
        double swell = ClashFinale.swell(won);
        ClashArt.bubble(middle, radius * (1.0 + ClashFinale.SWELL * swell), t, shine, lit);
        if (won > 0.0) {
            ClashArt.swollen(middle, radius, t, swell, RED, shine, lit);
        }
        ClashArt.wave(middle[0], middle[1], middle[2], 0.0, 0.0, -1.0, EYES, radius * 1.6, t, RED, OTHER, shine, lit);
        for (int k = 0; k <= t; k++) {
            double power = ConquerorClashRules.bolts(k, this.over >= 0.0 && k >= WON);
            if (power > 0.0 && t - k < 12) {
                bolts((float) (power * (1.0 + 0.4 * this.might)), RED, k >= WON ? RED : OTHER, t - k, 77L + k, middle);
                double own = bar(k);
                strokes(WillArt.hands(true, 0.0, 1.0, WillArt.HIGH - EYES, this.gap / 2.0, own, this.might, RED, 77L + k, move.startsWith("eyes")), t - k, middle);
                if (k < WON) {
                    strokes(WillArt.hands(false, 0.0, 1.0, WillArt.HIGH - EYES, this.gap / 2.0, -own, this.might, OTHER, 77L + k, false), t - k, middle);
                }
            }
        }
    }

    private void bolts(float power, int a, int b, double since, long number, double[] at) {
        strokes(ClashBurst.bolts(power, a, b, 1.3, number), since, at);
    }

    private void strokes(java.util.List<Bolt> bolts, double since, double[] at) {
        for (Bolt bolt : bolts) {
            BoltMesh.build(bolt, BoltMesh.Frame.at(at[0], at[1], at[2]), since - bolt.delay, 2.0 * Math.tan(Math.toRadians(35.0)) / 1080.0, 0.5,
                (glow, xyz, argb) -> this.sink.quad(xyz, glow ? ReleaseShots.light(argb) : argb));
        }
    }
}
