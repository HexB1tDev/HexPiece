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
import com.hexhaki.piece.ushi.KakuRig;
import com.hexhaki.piece.ushi.UshiRules;
import java.util.Map;

/**
 * The Kaku hybrid's bones as the client lays them (ushi/KakuRig.pose: its idle, walk and run by speed, a move's clip over them), and the
 * points the server strikes from at that moment (KakuRig.point), for tools/kaku_view.py. Args: seconds speed [clip time weight]. Prints
 * "B name rx ry rz px py pz 1 1 1" and "M label x y z" (model frame, blocks).
 */
public final class KakuDump {
    public static void main(String[] args) {
        KakuRig rig = KakuRig.get();
        KakuRig.State s = new KakuRig.State();
        s.seconds = Double.parseDouble(args[0]);
        s.speed = Double.parseDouble(args[1]);
        if (args.length > 2 && !args[2].equals("-")) {
            s.action = args[2];
            s.actionTime = Double.parseDouble(args[3]);
            s.actionWeight = args.length > 4 ? Double.parseDouble(args[4]) : 1.0;
        }
        Map<String, double[]> pose = rig.pose(s);
        for (Map.Entry<String, double[]> e : pose.entrySet()) {
            double[] p = e.getValue();
            System.out.println("B " + e.getKey() + " " + p[0] + " " + p[1] + " " + p[2] + " " + p[3] + " " + p[4] + " " + p[5] + " 1 1 1");
        }
        double[][] m = rig.matrices(pose);
        mark(rig, m, "fist_l", "hand_l", KakuRig.FIST_L);
        mark(rig, m, "fist_r", "hand_r", KakuRig.FIST_R);
        mark(rig, m, "nose", "head", KakuRig.NOSE);
        mark(rig, m, "hoof_r", "foot_r", KakuRig.HOOF_R);
        mark(rig, m, "heel_l", "foot_l", KakuRig.HEEL_L);
        System.out.println("H " + UshiRules.HEIGHT + " " + UshiRules.WIDTH + " " + UshiRules.EYE);
    }

    static void mark(KakuRig rig, double[][] m, String label, String bone, double[] px) {
        double[] p = rig.point(m, bone, px);
        System.out.println("M " + label + " " + p[0] + " " + p[1] + " " + p[2]);
    }
}
