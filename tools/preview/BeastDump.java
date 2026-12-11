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
import com.hexhaki.piece.beast.BeastBody;
import com.hexhaki.piece.beast.BeastKind;
import com.hexhaki.piece.beast.BeastPose;
import com.hexhaki.piece.beast.BeastRig;

/**
 * 5.4.6: a sea beast's bones as the game lays them (beast/BeastPose over beast/BeastRig), its mouth and its body's boxes (beast/BeastBody),
 * for tools/beast_view.py. Args: kind seconds pace turn mode modeAge action actionAge hurtAge deathAge. Prints "B name rx ry rz px py pz sx
 * sy sz", "M x y z" (the mouth, model frame) and "P bone x y z width height" (a box's middle, model frame).
 */
public final class BeastDump {
    public static void main(String[] args) {
        BeastKind kind = BeastKind.of(args[0]);
        BeastPose pose = BeastPose.of(kind);
        BeastPose.State s = new BeastPose.State();
        s.seconds = Double.parseDouble(args[1]);
        s.pace = Double.parseDouble(args[2]);
        s.turn = Double.parseDouble(args[3]);
        s.mode = Integer.parseInt(args[4]);
        s.modeAge = Double.parseDouble(args[5]);
        s.action = Integer.parseInt(args[6]);
        s.actionAge = Double.parseDouble(args[7]);
        s.hurtAge = Double.parseDouble(args[8]);
        s.deathAge = Double.parseDouble(args[9]);
        double[][] bones = pose.compute(s);
        BeastRig rig = pose.rig();
        for (int i = 0; i < rig.size(); i++) {
            StringBuilder line = new StringBuilder("B ").append(rig.names[i]);
            for (double v : bones[i]) {
                line.append(' ').append(v);
            }
            System.out.println(line);
        }
        double[][] mats = new double[rig.size()][12];
        rig.solve(bones, mats);
        BeastBody body = new BeastBody(rig);
        double[] m = new double[3];
        body.mouth(mats, m);
        System.out.println("M " + m[0] + " " + m[1] + " " + m[2]);
        double[][] at = new double[body.bones.length][3];
        body.place(mats, at);
        for (int k = 0; k < body.bones.length; k++) {
            System.out.println("P " + rig.names[body.bones[k]] + " " + at[k][0] + " " + at[k][1] + " " + at[k][2] + " " + body.width[k] + " "
                + body.height[k]);
        }
    }
}
