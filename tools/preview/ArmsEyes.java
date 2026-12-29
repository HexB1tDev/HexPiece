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
import com.hexhaki.piece.style.OwnArms;
import com.hexhaki.piece.supa.SupaArt;
import com.hexhaki.piece.supa.SupaSteel;
import com.hexhaki.piece.sword.DrawView;

/**
 * A move whose arms are the weapon through one's own eyes (style/OwnArms), as client/ArmsPass draws it, ticks in halves:
 * {@code ArmsEyes CLIP[@LENGTH]+CLIP…:MASK OUT/ WxH FROM-TO:STEP}; clips one after another, each {@code LENGTH} ticks (its own when left out) or
 * to the end; MASK the steel an arm carries (supa/SupaSteel: 1 the blade, 2 the claws, 4 the drill, 16 the skin).
 */
public class ArmsEyes extends EyeShots {
    public static void main(String[] args) throws Exception {
        run(args, ArmsEyes::new);
    }

    /** The clip playing now and how far into it. */
    String playing;
    double into;
    OwnArms.Seen seen;

    @Override
    void set(String move, int t) {
        super.set("string:GROUND:gryphon", t);
        this.now = t / 2.0;
        double at = this.now;
        OwnArms.Seen was = null;
        String[] clips = move.split(":")[0].split("\\+");
        for (int i = 0; i < clips.length; i++) {
            String[] c = clips[i].split("@");
            double length = c.length > 1 ? Double.parseDouble(c[1]) : 1.0E9;
            this.playing = c[0];
            this.into = at;
            if (at < length) {
                break;
            }
            was = OwnArms.at(c[0], length, was);
            at -= length;
        }
        this.seen = OwnArms.at(this.playing, this.into, was);
    }

    /** A fist's frame in the world of the picture, its unit a model pixel, the middle of the fist (-1, 8.5, 0) as the arm part has it. */
    static People.Frame limb(People.Frame view, DrawView.Frame fist, boolean right) {
        People.Frame f = apply(view.copy(), right ? DrawView.rightArm(fist, false) : DrawView.leftArm(fist, false));
        return f.move((right ? -5.0 : 5.0) / 16.0, 2.0 / 16.0, 0.0).turn(2, right ? 0.1 : -0.1).size(1 / 16.0, 1 / 16.0, 1 / 16.0);
    }

    /** What of the move is in the world round one's own eyes, as client/supa/SupaFx draws it there. */
    void world() {
        double y = -this.eye[1];
        if (this.playing.equals("supa_drill")) {
            double show = SupaArt.smooth(3, 5.5, this.into) * 0.8;
            SupaArt.bore(this.sink, 0, y + 1.05 - 0.15, SupaArt.POINT + 0.9, 0, 0, 1, this.into, show, 0.0, 3);
        } else if (this.playing.equals("supa_break")) {
            SupaArt.whirl(this.sink, 0, y + 1.15, 0, com.hexhaki.piece.server.SupaMoves.BREAK_REACH, this.into * SupaArt.WHIRLS, SupaArt.whirling(this.into), this.into, 0.0, 3, 0.5);
        }
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        this.world();
        People.Frame view = this.hand(to);
        int mask = Integer.parseInt(move.split(":")[1]);
        for (int side = 0; side < 2; side++) {
            boolean right = side == 0;
            DrawView.Frame fist = right ? this.seen.right() : this.seen.left();
            arm(to, view, right ? DrawView.rightArm(fist, false) : DrawView.leftArm(fist, false), right);
            SupaSteel.Frame f = new SupaSteel.Frame();
            for (int k = 0; k < 3; k++) {
                f.view[k] = to.right[k];
                f.view[3 + k] = to.up[k];
                f.view[6 + k] = -to.ahead[k];
            }
            System.arraycopy(limb(view, fist, right).m, 0, f.m, 0, 12);
            if (!right) {
                for (int r = 0; r < 3; r++) {
                    f.m[r * 4] = -f.m[r * 4];
                }
            }
            double g = SupaArt.spring(Math.min(1.0, this.now * 0.27));
            if ((mask & 7) != 0) {
                SupaSteel.arm(plates(to), f, mask, g, g, g, this.now * SupaSteel.DRILL_SPIN * (right ? 1 : -1), false);
            }
            if ((mask & 16) != 0) {
                for (int part = right ? 3 : 5; part < (right ? 5 : 7); part++) {
                    SupaSteel.skin(plates(to), f, SupaSteel.BOXES[part], SupaSteel.climbed(part, Math.min(1.0, this.now * 0.115)), 0.0);
                }
            }
        }
    }

    static SupaSteel.Plates plates(People.Canvas to) {
        return (xyz, nrm, argb) -> {
            double[][] q = new double[4][3];
            int[] rgb = new int[3];
            for (int k = 0; k < 4; k++) {
                for (int c = 0; c < 3; c++) {
                    q[k][c] = xyz[k * 3 + c];
                    rgb[c] += argb[k] >> 16 - 8 * c & 255;
                }
            }
            to.quad(q, null, null, rgb[0] / 4 << 16 | rgb[1] / 4 << 8 | rgb[2] / 4, false);
        };
    }
}
