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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.find.CuffArt;
import com.hexhaki.piece.find.DialArt;
import com.hexhaki.piece.find.FindRules;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * The sea's small finds at work, by tools/preview/MoveScene: {@code FindShots MOVE OUT/ WxH FROM-TO:STEP}: cuffs (clapped on a pirate, the whole while they
 * hold, till they fall), bound (the same from close by), dial (a blow swallowed and given back), own (the blast seen from behind the shoulder).
 */
final class FindShots extends MoveScene {
    private static final double PX = 1.0 / 16.0;
    /** When the cuffs shut, the pirate's blow lands, the dial is used again and the blast goes out. */
    private static final int SHUT = 2;
    private static final int LANDS = 12;
    private static final int USED = 40;
    private static final int OUT = USED + FindRules.THRUST;
    private static BufferedImage dial;
    private static BufferedImage full;
    private People.Body foe;

    public static void main(String[] args) throws Exception {
        String items = "src/main/resources/assets/hexhaki/textures/item/";
        dial = ImageIO.read(new File(items + "impact_dial.png"));
        full = ImageIO.read(new File(items + "impact_dial_full.png"));
        run(args, FindShots::new);
    }

    @Override
    void set(String move, int t) {
        if (move.equals("cuffs") || move.equals("bound")) {
            // the one who has them on goes after whoever put them there, who backs away
            double back = Math.max(0.0, Math.min(1.0, (t - 26) / 34.0)) * 3.0;
            this.me = new double[] {0.0, 0.0, -back};
            boolean walks = back > 0.0 && back < 3.0;
            this.swing = (float) (-back * 4.0);
            this.amount = walks ? 0.55F : 0.0F;
            this.clip = t >= 0 && t < 14 ? "find_cuffs_snap" : null;
            this.tick = t;
            double follows = Math.max(0.0, Math.min(1.0, (t - 34) / 36.0)) * 3.0;
            this.foe = this.somebody(0.15, 1.9 - follows, "pirate_1", 180.0);
            this.foe.swing = (float) (follows * 4.0);
            this.foe.amount = (float) (0.6 * Math.min(1.0, Math.min(follows, 3.0 - follows) * 5.0));
            if (move.equals("bound")) {
                this.eye = new double[] {1.9, 1.55, -0.9 - follows * 0.92};
                this.at = new double[] {0.12, 0.95, 1.9 - follows * 0.96};
                this.wide = 44.0;
            } else {
                this.eye = new double[] {4.4, 2.0, 0.4 - follows * 0.45};
                this.at = new double[] {0.0, 0.85, 0.75 - follows * 0.75};
                this.wide = 46.0;
            }
            return;
        }
        this.eye = move.equals("own") ? new double[] {-1.1, 2.2, -2.9} : new double[] {-3.4, 1.85, -0.7};
        this.at = move.equals("own") ? new double[] {0.3, 1.2, 3.0} : new double[] {0.0, 1.15, 1.5};
        this.wide = move.equals("own") ? 62.0 : 56.0;
        if (t >= USED) {
            this.clip = t - USED < 23 ? "find_dial_blast" : null;
            this.tick = t - USED;
        } else if (t >= LANDS) {
            this.clip = t - LANDS < 17 ? "find_dial_take" : null;
            this.tick = t - LANDS;
        } else {
            this.clip = t >= 0 ? "find_dial_raise" : null;
            this.tick = t;
        }
        this.foe = this.somebody(0.05, 1.75, "pirate_1", 180.0);
        int punch = LANDS - 4; // the blow's own beat (style_brawler_m1_straight)
        if (t >= punch && t < punch + 16) {
            try {
                this.foe.pose = this.pose("style_brawler_m1_straight", t - punch);
            } catch (java.io.IOException failure) {
                throw new RuntimeException(failure);
            }
        }
        thrown(this.foe, 0.0, 1.0, t - OUT, FindRules.shove(18.0, 1.75), 0.30);
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        FireMesh.quality = 1.0;
        double x = -this.eye[0];
        double y = -this.eye[1];
        double z = -this.eye[2];
        if (move.equals("cuffs") || move.equals("bound")) {
            double age = t - SHUT;
            double left = FindRules.BOUND - age;
            if (age >= 0.0 && left > -CuffArt.FALLS) {
                cuffs(to, this.foe, age, left);
                DialArt.snap(this.sink, this.foe.x + x, 0.8 + y, this.foe.z + z, age, this.seed);
            }
            return;
        }
        this.held(to, t >= LANDS && t < OUT ? full : dial);
        double[] at = {-0.26, 1.62 - 0.30, 0.85};
        DialArt.swallow(this.sink, at[0] + x, at[1] + y, at[2] + z, 0.0, 0.0, 1.0, 0.6, t - LANDS, t, this.seed);
        DialArt.blast(this.sink, at[0] + x, at[1] + y, at[2] + z, 0.0, 0.0, 1.0, 0.6, t - OUT, t, this.seed);
    }

    /** The cuffs as client/find/CuffLayer lays them on a body as drawn. */
    static void cuffs(People.Canvas to, People.Body body, double age, double left) {
        double open = CuffArt.open(age, left);
        double stays = CuffArt.stays(left);
        double[][] ends = new double[2][];
        for (int side = 0; side < 2; side++) {
            boolean right = side == 0;
            double mid = (right ? -0.5 : 0.5) * PX;
            People.Frame arm = body.parts[2 + side].copy().move(0, 4 * PX, 0).turnDeg(0, body.bent[side]).move(0, -4 * PX, 0);
            CuffArt.cuff(paint(to, arm), mid, 1.5 * PX, right, open, stays);
            double[] s = CuffArt.shackle(mid, 1.5 * PX, right);
            ends[side] = home(body.parts[1], arm.at(s[0], s[1], s[2]));
        }
        CuffArt.chain(paint(to, body.parts[1]), ends[0], ends[1], swung(body, 4), swung(body, 5), stays);
    }

    /** How far the body's part {@code k} is swung against its trunk (radians, less than 0 forward). */
    private static double swung(People.Body body, int k) {
        double[] o = body.parts[k].at(0, 0, 0);
        double[] trunk = body.parts[1].at(0, 0, 0);
        double[] down = home(body.parts[1], new double[] {trunk[0] + body.parts[k].at(0, 1, 0)[0] - o[0], trunk[1] + body.parts[k].at(0, 1, 0)[1] - o[1], trunk[2] + body.parts[k].at(0, 1, 0)[2] - o[2]});
        return Math.atan2(down[2], down[1]);
    }

    private static com.hexhaki.piece.cosy.DuoProps.Paint paint(People.Canvas to, People.Frame f) {
        return (rgb, at, nx, ny, nz) -> {
            double[][] p = new double[4][];
            for (int i = 0; i < 4; i++) {
                p[i] = f.at(at[i * 3], at[i * 3 + 1], at[i * 3 + 2]);
            }
            to.quad(p, null, null, rgb, true);
        };
    }

    /** The point ({@code p}, in the world) in the frame {@code f}. */
    private static double[] home(People.Frame f, double[] p) {
        double[] o = f.at(0, 0, 0);
        double[][] axes = {People.sub(f.at(1, 0, 0), o), People.sub(f.at(0, 1, 0), o), People.sub(f.at(0, 0, 1), o)};
        double[] d = People.sub(p, o);
        double[] out = new double[3];
        for (int i = 0; i < 3; i++) {
            out[i] = People.dot(d, axes[i]) / People.dot(axes[i], axes[i]);
        }
        return out;
    }

    /** The dial in the user's right hand as the game holds a flat item there. */
    private void held(People.Canvas to, BufferedImage picture) {
        People.Body u = this.user;
        People.Frame f = u.parts[2].copy().move(0, 4 * PX, 0).turnDeg(0, u.bent[0]).move(0, -4 * PX, 0);
        f.turnDeg(0, -90.0).turnDeg(1, 180.0).move(PX, 2 * PX, -10 * PX).move(0, 3 * PX, PX).size(0.55, 0.55, 0.55).move(-0.5, -0.5, -0.5);
        for (int k = 0; k < 5; k++) { // (its thickness)
            double z = 7.5 * PX + k * 0.25 * PX;
            to.quad(new double[][] {f.at(0, 1, z), f.at(1, 1, z), f.at(1, 0, z), f.at(0, 0, z)}, new double[][] {{0, 0}, {1, 0}, {1, 1}, {0, 1}}, picture, 0xFFFFFF, false);
        }
    }
}
