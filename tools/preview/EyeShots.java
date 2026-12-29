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
import com.hexhaki.piece.client.sword.KatanaMesh;
import com.hexhaki.piece.sword.DrawView;
import com.hexhaki.piece.sword.HolsterView;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.SwingView;

/**
 * The first person as the game draws it: the world at its own field of view, then, its depth cleared, the hand's pass at 70 degrees over it: the
 * player's own arm in their own skin, and what it holds. {@code EyeShots string:GROUND|MOVING|AIR|FLURRY:KEY OUT/ WxH FROM-TO:STEP}.
 */
public class EyeShots extends BladeShots {
    static final String SKIN = "art/user_skin.png";
    double pitch;

    public static void main(String[] args) throws Exception {
        run(args, EyeShots::new);
    }

    @Override
    void set(String move, int t) {
        // (a scene's ticks in quarters: a cut crosses the view in two)
        super.set(move + ":three", t);
        this.now = t / 4.0;
        this.gone = true;
        this.eye = new double[] {0.0, 1.62, 0.0};
        this.at = new double[] {0.0, 1.62 - Math.tan(Math.toRadians(this.pitch)), 1.0};
        this.wide = 70.0;
        this.somebody(0.4, 3.2, "pirate_1", 180.0);
    }

    /** The hand's own view, over everything drawn so far. */
    People.Frame hand(People.Canvas to) {
        java.util.Arrays.fill(to.depth, 1e9);
        to.look(this.eye, 0.0, this.pitch, 0.0, 70.0);
        // (the game lights a held item by the same two lamps, turned with the view)
        return new People.Frame().move(this.eye[0], this.eye[1], this.eye[2]).turnDeg(1, 180.0).turnDeg(0, -this.pitch);
    }

    static People.Frame apply(People.Frame f, float[][] steps) {
        for (float[] s : steps) {
            switch ((int) s[0]) {
                case HolsterView.MOVE -> f.move(s[1], s[2], s[3]);
                case HolsterView.TURN_X -> f.turnDeg(0, s[1]);
                case HolsterView.TURN_Y -> f.turnDeg(1, s[1]);
                case HolsterView.TURN_Z -> f.turnDeg(2, s[1]);
                case DrawView.STRETCH -> {
                    for (int i = 0; i < 3; i++) {
                        for (int j = 0; j < 3; j++) {
                            f.m[i * 4 + j] *= s[1 + j];
                        }
                    }
                }
                default -> about(f, Math.toRadians(s[1]), s[2], s[3], s[4]);
            }
        }
        return f;
    }

    static void about(People.Frame f, double a, double x, double y, double z) {
        double l = Math.sqrt(x * x + y * y + z * z);
        double u = x / l;
        double v = y / l;
        double w = z / l;
        double c = Math.cos(a);
        double s = Math.sin(a);
        double k = 1.0 - c;
        double[][] r = {{k * u * u + c, k * u * v - s * w, k * u * w + s * v}, {k * u * v + s * w, k * v * v + c, k * v * w - s * u},
            {k * u * w - s * v, k * v * w + s * u, k * w * w + c}};
        double[] m = f.m.clone();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                f.m[i * 4 + j] = m[i * 4] * r[0][j] + m[i * 4 + 1] * r[1][j] + m[i * 4 + 2] * r[2][j];
            }
        }
    }

    /** An arm as PlayerRenderer.renderRightHand / renderLeftHand draws it: at its shoulder, swayed, its sleeve over it. */
    static void arm(People.Canvas to, People.Frame view, float[][] steps, boolean right) {
        if (steps == null) {
            return;
        }
        People.Frame f = apply(view.copy(), steps).move((right ? -5.0 : 5.0) / 16.0, 2.0 / 16.0, 0.0).turn(2, right ? 0.1 : -0.1);
        java.awt.image.BufferedImage skin = People.image(SKIN);
        double x = right ? -3.0 : -1.0;
        People.cube(to, f, skin, 0xFFFFFF, right ? 40 : 32, right ? 16 : 48, x, -2.0, -2.0, 4, 12, 4, 0.0);
        People.cube(to, f, skin, 0xFFFFFF, right ? 40 : 48, right ? 32 : 48, x, -2.0, -2.0, 4, 12, 4, 0.25);
    }

    /** What else the hands do, in place of a scene's cuts (the environment's HANDS: draw, sheathe, charge, chargedraw, backdraw, backsheathe). */
    static final String HANDS = System.getenv("HANDS");

    static DrawView.Pose hands(Katana k, float t) {
        return switch (HANDS) {
            case "draw" -> DrawView.draw(k, false, t, 28.0F, 20.0F, 0.0F, 0.0F);
            case "sheathe" -> DrawView.sheathe(k, false, t, 24.0F, 21.0F, 0.0F, 0.0F);
            case "charge" -> DrawView.charge(k, false, t, 0.0F, 0.0F);
            case "chargedraw" -> DrawView.chargeDraw(k, false, t, 0.0F, 0.0F);
            case "backdraw" -> DrawView.backDraw(k, false, t, 12.0F, 0.0F, 0.0F);
            default -> DrawView.backSheathe(k, false, t, 22.0F, 0.0F, 0.0F);
        };
    }

    private SwingView.Seen seen(double at) {
        this.now = at;
        int i = this.playing();
        Beat is = this.beats.get(i);
        double into = at - is.from();
        SwingView.Seen was = i > 0 && SwingView.shows(this.beats.get(i - 1).anim()) ? this.seen(is.from() - 0.01) : SwingView.held(this.katana);
        if (SwingView.shows(is.anim())) {
            return SwingView.at(this.katana, is.anim(), into, was, false);
        }
        return SwingView.held(this.katana);
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        People.Frame view = this.hand(to);
        DrawView.Pose p = HANDS == null ? this.seen(this.now).pose(this.katana, false, 0.0F, t) : hands(this.katana, (float) this.now);
        double px = px(this.katana);
        if (p.saya() != null) {
            this.blade(to, apply(view.copy(), p.saya()).size(px, px, px), this.katana, true, 0.0, 0.0, t);
        }
        arm(to, view, p.left(), false);
        if (p.blade() == null) {
            return;
        }
        this.blade(to, apply(view.copy(), p.blade()).size(px, px, px), this.katana, false, 1.0, 0.0, t);
        arm(to, view, p.right(), true);
    }
}
