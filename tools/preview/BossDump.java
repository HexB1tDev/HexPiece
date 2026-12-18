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
import com.hexhaki.piece.beast.BeastRig;
import com.hexhaki.piece.boss.BossPose;

/**
 * 5.6.2: a legendary boss's bones as the game lays them (boss/BossPose over beast/BeastRig) for tools/boss_view.py. Args: model clip
 * seconds [mark-bone]. Prints "B name rx ry rz px py pz sx sy sz", "M x y z" (the mark bone's middle, model frame) and, while Pyrrhax
 * gathers its charged fireball, "S x y z r" (the fireball's middle and radius where the game lays it: boss/BossRules.chargeCentre).
 */
public final class BossDump {
    public static void main(String[] args) {
        BossPose pose = new BossPose(args[0]);
        // 5.6.7: its life (boss/BossMotion) from BOSS_LIFE="age,markX,markY,markZ,reach,hurt,moving[,look]" (its frame, blocks; 5.8.8 its
        // look, 0 to 1: how far its neck and head turn toward its mark)
        String life = System.getenv("BOSS_LIFE");
        if (life != null && !life.isEmpty()) {
            String[] v = life.split(",");
            pose.life.age = Double.parseDouble(v[0]);
            pose.life.markX = Double.parseDouble(v[1]);
            pose.life.markY = Double.parseDouble(v[2]);
            pose.life.markZ = Double.parseDouble(v[3]);
            pose.life.reach = Double.parseDouble(v[4]);
            pose.life.hurt = v.length > 5 ? Double.parseDouble(v[5]) : 0.0;
            pose.life.moving = v.length > 6 ? Double.parseDouble(v[6]) : 0.0;
            pose.life.look = v.length > 7 ? Double.parseDouble(v[7]) : 0.0;
        }
        double seconds = Double.parseDouble(args[2]);
        double[][] bones = pose.compute(args[1], seconds, null, 0.0);
        BeastRig rig = pose.rig();
        for (int i = 0; i < rig.size(); i++) {
            StringBuilder line = new StringBuilder("B ").append(rig.names[i]);
            for (double v : bones[i]) {
                line.append(' ').append(v);
            }
            System.out.println(line);
        }
        if (args.length > 3 && rig.index(args[3]) >= 0) {
            double[][] mats = new double[rig.size()][12];
            rig.solve(bones, mats);
            int i = rig.index(args[3]);
            double[] c = rig.centre(i);
            double[] m = new double[3];
            BeastRig.apply(mats[i], c[0], c[1], c[2], m);
            System.out.println("M " + m[0] + " " + m[1] + " " + m[2]);
        }
        double open = com.hexhaki.piece.boss.BossMotion.CHARGE_OPEN;
        double release = com.hexhaki.piece.boss.BossMotion.real(args[0], args[1], com.hexhaki.piece.boss.BossMotion.CHARGE_RELEASE);
        if ("charged_fireball".equals(args[1]) && seconds >= open && seconds < release) {
            double[][] mats = new double[rig.size()][12];
            rig.solve(bones, mats);
            double[] socket = middle(rig, mats, "fire_socket");
            double[] head = middle(rig, mats, "head");
            double r = com.hexhaki.piece.boss.BossRules.chargeRadius(seconds - open);
            double[] c = new double[3];
            com.hexhaki.piece.boss.BossRules.chargeCentre(socket, head, r, c);
            System.out.println("S " + c[0] + " " + c[1] + " " + c[2] + " " + r);
        }
    }

    static double[] middle(BeastRig rig, double[][] mats, String bone) {
        int i = rig.index(bone);
        double[] c = rig.centre(i);
        double[] m = new double[3];
        BeastRig.apply(mats[i], c[0], c[1], c[2], m);
        return m;
    }
}
