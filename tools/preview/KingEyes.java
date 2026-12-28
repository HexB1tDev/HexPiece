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
import com.hexhaki.piece.fist.KingArt;
import com.hexhaki.piece.fist.KingRules;
import com.hexhaki.piece.pika.LightArt;
import com.hexhaki.piece.style.HandMoves;

/**
 * Kingbreaker in the first person: held 40 ticks and let go, then, from tick 80, tapped, the game's own hand moved by style/HandMoves and
 * the force on it as client/HandPass draws it. {@code KingEyes string:RYOU|ARMAMENT|BARE OUT/ WxH FROM-TO:STEP}.
 */
public final class KingEyes extends EyeShots {
    static final int HELD = 40;
    static final int TAPPED = 80;
    private static final int SEED = 77;

    public static void main(String[] args) throws Exception {
        run(args, KingEyes::new);
    }

    @Override
    void set(String move, int t) {
        super.set("string:GROUND:gryphon", t);
        this.now = t;
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        KingRules.Coat coat = KingRules.Coat.valueOf(move.substring(move.indexOf(':') + 1));
        int rgb = KingArt.rgb(coat, com.hexhaki.piece.haki.HakiColour.RED.rim);
        int core = KingArt.core(coat, 0x0A0306);
        double tap = t - TAPPED;
        double go = t - HELD;
        String clip = tap >= 0 ? "fist_tap" : go >= 0 ? "fist_throw" : "fist_hold";
        double at = tap >= 0 ? tap : go >= 0 ? go : t;
        double born = tap >= 0 ? tap - KingRules.TAP_AT : go - KingRules.HELD_AT;
        if (born >= 0) {
            KingArt.punch(this.sink, 0.0, 1.35 - this.eye[1], 0.8, 0.0, 0.0, 1.0, KingRules.range(tap >= 0, 1.0, coat), KingRules.half(tap >= 0, 1.0, coat), born,
                tap >= 0 ? 0.4 : 1.0, rgb, core, SEED);
        }
        People.Frame view = this.hand(to);
        double[] m = new double[6];
        HandMoves.at(clip, at, m);
        double[] p = HandMoves.PIVOT;
        view.move(p[0] + m[0], p[1] + m[1], p[2] + m[2]).turnDeg(1, m[4]).turnDeg(0, m[3]).turnDeg(2, m[5]).move(-p[0], -p[1], -p[2]);
        People.Frame arm = view.copy();
        double[][] steps = LightArt.FIRST_PERSON_GRIP;
        for (int i = 0; i < 7; i++) {
            double[] s = steps[i];
            if ((int) s[0] == 0) {
                arm.move(s[1], s[2], s[3]);
            } else {
                arm.turnDeg((int) s[0] - 1, s[1]);
            }
        }
        arm(to, arm, new float[0][], true);
        if (tap < 0 && born < 0) {
            FireMesh.Sink on = (xyz, argb) -> {
                double[] out = new double[12];
                for (int k = 0; k < 4; k++) {
                    double[] v = view.at(xyz[k * 3], xyz[k * 3 + 1], xyz[k * 3 + 2]);
                    for (int i = 0; i < 3; i++) {
                        out[k * 3 + i] = v[i] - this.eye[i];
                    }
                }
                this.sink.quad(out, argb);
            };
            KingArt.inHand(on, KingRules.charge(Math.min(t, HELD)), t, coat, rgb, core, SEED);
        }
    }
}
