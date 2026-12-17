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
import com.hexhaki.piece.phoenix.PhoenixRig;
import com.hexhaki.piece.phoenix.PhoenixRules;
import java.util.Map;

/**
 * The phoenix's bones as the client lays them (phoenix/PhoenixRig.pose: its loops by speed and height, a move's clip over them; or the
 * half form's wings and tails, PhoenixRig.semi), and the points the server strikes from at that moment (PhoenixRig.point), for
 * tools/phoenix_view.py. Args: seconds speed climb air [clip time weight] [semi]. Prints "B name rx ry rz px py pz 1 1 1", "M label x y z"
 * (model frame, blocks) and "S scale" (the form's size).
 */
public final class PhoenixDump {
    public static void main(String[] args) {
        PhoenixRig rig = PhoenixRig.get();
        PhoenixRig.State s = new PhoenixRig.State();
        s.seconds = Double.parseDouble(args[0]);
        s.speed = Double.parseDouble(args[1]);
        s.climb = Double.parseDouble(args[2]);
        s.air = Double.parseDouble(args[3]);
        boolean semi = args[args.length - 1].equals("semi");
        if (args.length > 4 && !args[4].equals("-") && !args[4].equals("semi")) {
            s.action = args[4];
            s.actionTime = Double.parseDouble(args[5]);
            s.actionWeight = args.length > 6 && !args[6].equals("semi") ? Double.parseDouble(args[6]) : 1.0;
        }
        Map<String, double[]> pose = semi ? rig.semi(s) : rig.pose(s);
        if (semi) {
            PhoenixRules.semiTails(pose);
        }
        for (Map.Entry<String, double[]> e : pose.entrySet()) {
            double[] p = e.getValue();
            System.out.println("B " + e.getKey() + " " + p[0] + " " + p[1] + " " + p[2] + " " + p[3] + " " + p[4] + " " + p[5] + " 1 1 1");
        }
        double[][] m = rig.matrices(pose);
        mark(rig, m, "talon", "R_toe_1", PhoenixRig.TALON_R);
        mark(rig, m, "beak", "head", PhoenixRig.BEAK_TIP);
        mark(rig, m, "mouth", "head", PhoenixRig.MOUTH);
        mark(rig, m, "chest", "torso", PhoenixRig.CHEST);
        mark(rig, m, "root", "torso", PhoenixRig.WING_ROOT);
        System.out.println("S " + (semi ? PhoenixRules.SEMI_SCALE : PhoenixRules.FULL_SCALE));
        if (semi) {
            for (String b : rig.drawn(PhoenixRig.SEMI_ROOTS)) {
                System.out.println("D " + b);
            }
        }
    }

    static void mark(PhoenixRig rig, double[][] m, String label, String bone, double[] px) {
        double[] p = rig.point(m, bone, px);
        System.out.println("M " + label + " " + p[0] + " " + p[1] + " " + p[2]);
    }
}
