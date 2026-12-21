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
import com.hexhaki.piece.phoenix.SemiFlight;
import java.util.Map;

/**
 * The half form as client/phoenix/PhoenixFx draws it, for tools/phoenix_wings_view.py: the wings' and tails' bones (PhoenixRig.semi, the
 * wings held at rest, the arms carrying them) and, for each moment asked, the right arm's turn from phoenix/SemiFlight.wing (the left's
 * is its mirror). Args: seconds, then lean:beat:pace for each moment. Prints "B name rx ry rz px py pz 1 1 1", "D part bone" for the bones
 * each part draws (right, left, tails) and "A lean beat pace x y z" (radians).
 */
public final class PhoenixWingDump {
    public static void main(String[] args) {
        PhoenixRig rig = PhoenixRig.get();
        PhoenixRig.State s = new PhoenixRig.State();
        s.seconds = Double.parseDouble(args[0]);
        s.air = 1.0;
        Map<String, double[]> pose = rig.semi(s);
        PhoenixRules.semiTails(pose);
        rig.still(pose, PhoenixRig.RIGHT_WING);
        rig.still(pose, PhoenixRig.LEFT_WING);
        for (Map.Entry<String, double[]> e : pose.entrySet()) {
            double[] p = e.getValue();
            System.out.println("B " + e.getKey() + " " + p[0] + " " + p[1] + " " + p[2] + " " + p[3] + " " + p[4] + " " + p[5] + " 1 1 1");
        }
        String[] parts = {"right", "left", "tails"};
        java.util.List<java.util.List<String>> roots = java.util.List.of(PhoenixRig.RIGHT_WING, PhoenixRig.LEFT_WING, PhoenixRig.TAILS);
        for (int k = 0; k < 3; k++) {
            for (String b : rig.drawn(roots.get(k))) {
                System.out.println("D " + parts[k] + " " + b);
            }
        }
        double[] out = new double[3];
        for (int i = 1; i < args.length; i++) {
            String[] m = args[i].split(":");
            double lean = Double.parseDouble(m[0]);
            double beat = Double.parseDouble(m[1]);
            double pace = Double.parseDouble(m[2]);
            SemiFlight.wing(lean, beat, pace, out);
            System.out.println("A " + lean + " " + beat + " " + pace + " " + out[0] + " " + out[1] + " " + out[2]);
        }
        System.out.println("K " + PhoenixRules.SEMI_SCALE + " " + PhoenixRules.ARM_WING_OUT + " " + PhoenixRules.ARM_WING_DOWN + " "
            + PhoenixRules.TAIL_DOWN + " " + PhoenixRules.TAIL_BACK + " " + PhoenixRig.armWingTurn() + " " + PhoenixRules.semiTailRoot()[0] + " "
            + PhoenixRules.semiTailRoot()[1] + " " + PhoenixRules.semiTailRoot()[2]);
    }
}
