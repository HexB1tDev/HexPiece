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
import com.hexhaki.piece.yami.Glass;
import com.hexhaki.piece.yami.Ink;
import com.hexhaki.piece.yami.TremorArms;
import com.hexhaki.piece.yami.TremorClock;
import com.hexhaki.piece.yami.TremorHaki;
import com.hexhaki.piece.yami.TremorHorizon;

/**
 * The stolen tremor through one's own eyes (yami/TremorArms), with what the hands carry, as client/yami/YamiFx.handPass draws it, ticks in
 * halves: {@code QuakeEyes CLIP[@LENGTH]+CLIP… OUT/ WxH FROM-TO:STEP}.
 */
public final class QuakeEyes extends ArmsEyes {
    public static void main(String[] args) throws Exception {
        run(args, QuakeEyes::new);
    }

    @Override
    void set(String move, int t) {
        super.set(move + ":0", t);
    }

    private People.Canvas to;

    /** The air in the fist, and ripped down, in the world round one's own eyes (client/yami/TremorFx). */
    @Override
    void world() {
        super.world();
        boolean held = this.playing.endsWith("seize");
        if (!held && !this.playing.endsWith("tear")) {
            return;
        }
        double[] feet = {-this.eye[0], -this.eye[1], -this.eye[2]};
        double[] grip = new double[3];
        for (int i = 0; i < 3; i++) {
            grip[i] = this.to.right[i] * TremorArms.GRIP[0] + this.to.up[i] * TremorArms.GRIP[1] + this.to.ahead[i] * TremorArms.GRIP[2];
        }
        double l = Math.hypot(this.to.ahead[0], this.to.ahead[2]);
        double wx = this.to.ahead[0] / l;
        double wz = this.to.ahead[2] / l;
        Glazed glass = new Glazed(this.to, this.eye);
        TremorHaki haki = new TremorHaki();
        if (held || this.into < TremorClock.TEARS) {
            double in = held ? this.into : TremorClock.SEIZE_FULL;
            TremorHorizon.seized(haki, glass, grip, feet, wx, wz, Math.max(0.0, Math.min(1.0, (in - TremorClock.SEIZE_LEAST) / (TremorClock.SEIZE_FULL - TremorClock.SEIZE_LEAST))),
                in - TremorClock.SEIZE_SHUTS, this.now, 53);
        }
        double[] floors = new double[TremorHorizon.plates()];
        java.util.Arrays.fill(floors, feet[1]);
        if (!held) {
            TremorHorizon.torn(haki, glass, feet, wx, wz, TremorClock.torn(1.0), TremorClock.spread(1.0), TremorClock.sheet(1.0), floors, this.into - TremorClock.TEARS, this.now, 53);
        }
        glass.done();
        for (int i = 0; i < haki.bolts.size(); i++) {
            com.hexhaki.piece.haki.BoltMesh.build(haki.bolts.get(i), com.hexhaki.piece.haki.BoltMesh.Frame.at(0, 0, 0), haki.ages()[i], 2.0 * Math.tan(Math.toRadians(35.0)) / 1080.0, 0.5,
                (glow, xyz, argb) -> ReleaseShots.soft(this.to, xyz, glow ? com.hexhaki.piece.haki.BoltMesh.glowed(argb).clone() : argb, this.eye));
        }
        this.to.alpha = 1.0;
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        this.to = to;
        super.effects(move + ":0", t, to);
        People.Frame view = this.hand(to);
        // (the arms were drawn before the view was cleared: once more, so that they hide what is behind them)
        arm(to, view, com.hexhaki.piece.sword.DrawView.rightArm(this.seen.right(), false), true);
        arm(to, view, com.hexhaki.piece.sword.DrawView.leftArm(this.seen.left(), false), false);
        Inked ink = new Inked(to, new double[3]);
        Glazed glass = new Glazed(to, new double[3]);
        TremorHaki haki = new TremorHaki();
        Ink inks = new Ink() {
            @Override
            public void quad(double[] xyz, float[] uv, double alpha) {
                ink.quad(moved(view, xyz), uv, alpha);
            }

            @Override
            public void soft(double[] xyz, float[] uv, double alpha) {
                ink.soft(moved(view, xyz), uv, alpha);
            }
        };
        Glass panes = (xyz, uv, rgb, alpha) -> glass.quad(moved(view, xyz), uv, rgb, alpha);
        String clip = this.playing.replace("yami_quake_", "");
        double k = Math.min(1.0, this.into / switch (clip) {
            case "charge" -> 140.0;
            case "haul" -> 26.0;
            case "wind" -> TremorClock.WIND_FULL;
            case "seize" -> TremorClock.SEIZE_FULL;
            default -> 0.01;
        });
        double big = switch (clip) { // (client/yami/TremorFx.held)
            case "charge" -> TremorClock.bubble(k) * Math.max(0.0, Math.min(1.0, (this.into - TremorClock.CLENCHED) / 3.0));
            case "haul", "wind" -> TremorClock.waits(k) * Math.min(1.0, this.into / 3.0);
            case "seize" -> TremorClock.grips(k) * Math.max(0.0, Math.min(1.0, (this.into - TremorClock.SEIZE_SHUTS) / 3.0));
            case "tear" -> TremorClock.grips(1.0) * Math.max(0.0, Math.min(1.0, (TremorClock.TEARS - 0.6 - this.into) / 1.6));
            case "jab" -> TremorClock.bubble(0.05) * Math.max(0.0, Math.min(1.0, (TremorClock.HITS - 0.6 - this.into) / 1.6));
            case "blow" -> TremorClock.bubble(1.0) * Math.max(0.0, Math.min(1.0, (TremorClock.HITS - 0.6 - this.into) / 1.6));
            case "rend" -> TremorClock.waits(1.0) * Math.max(0.0, Math.min(1.0, (TremorClock.RENDS - 0.6 - this.into) / 1.6));
            default -> 0.0;
        };
        double[] quake = big > 0.01 ? new double[] {big, clip.equals("jab") ? 0.05 : k} : null;
        TremorArms.carried(inks, haki, panes, this.seen, clip.equals("haul") ? 0.142 : 0.0, 0.0, quake, this.now, 53);
        ink.done();
        java.util.List<Object[]> light = new java.util.ArrayList<>();
        for (int i = 0; i < haki.bolts.size(); i++) {
            com.hexhaki.piece.haki.BoltMesh.build(haki.bolts.get(i), com.hexhaki.piece.haki.BoltMesh.Frame.at(0, 0, 0), haki.ages()[i], 2.0 * Math.tan(Math.toRadians(35.0)) / 1080.0, 0.5,
                (glow, xyz, argb) -> {
                    if (glow) {
                        light.add(new Object[] {moved(view, xyz), com.hexhaki.piece.haki.BoltMesh.glowed(argb).clone()});
                    } else {
                        ReleaseShots.soft(to, moved(view, xyz), argb, new double[3]);
                    }
                });
        }
        glass.done();
        for (Object[] one : light) {
            ReleaseShots.soft(to, (double[]) one[0], (int[]) one[1], new double[3]);
        }
        to.alpha = 1.0;
    }

    /** From the hand's view into the picture's world. */
    private static double[] moved(People.Frame view, double[] xyz) {
        double[] out = new double[12];
        for (int k = 0; k < 4; k++) {
            double[] p = view.at(xyz[k * 3], xyz[k * 3 + 1], xyz[k * 3 + 2]);
            System.arraycopy(p, 0, out, k * 3, 3);
        }
        return out;
    }
}
