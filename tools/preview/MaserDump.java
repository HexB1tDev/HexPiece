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
import com.hexhaki.piece.dragon.UoFire;
import com.hexhaki.piece.soru.MaserMesh;
import com.hexhaki.piece.soru.MaserRules;

/**
 * 5.3.6: Maser Cannon (soru/MaserMesh) for tools/maser_preview.py: the thrower's eye at (0, 1.62, 0) facing +z, the beam striking a wall
 * 30 blocks ahead. Usage: MaserDump age [eye x y z] (age: ticks into the move: the charge before MaserRules.CHARGE, the beam after).
 */
public final class MaserDump {
    public static void main(String[] args) {
        double age = Double.parseDouble(args[0]);
        double ex = args.length > 3 ? Double.parseDouble(args[1]) : 0.0;
        double ey = args.length > 3 ? Double.parseDouble(args[2]) : 0.0;
        double ez = args.length > 3 ? Double.parseDouble(args[3]) : 0.0;
        StringBuilder out = new StringBuilder();
        FireMesh.Sink sink = (xyz, argb) -> {
            for (int i = 0; i < 12; i++) {
                out.append(i % 3 == 0 ? xyz[i] + ex : i % 3 == 1 ? xyz[i] + ey : xyz[i] + ez).append(' ');
            }
            for (int i = 0; i < 4; i++) {
                out.append(Integer.toUnsignedString(argb[i])).append(i < 3 ? " " : "\n");
            }
        };
        double[] hilt = new double[3];
        double[] tip = new double[3];
        MaserRules.blade(0.0, 1.62, 0.0, 0.0, 0.0, hilt);
        MaserRules.blade(0.0, 1.62, 0.0, 0.0, 1.0, tip);
        if (age < MaserRules.CHARGE + 4) {
            double fade = 1.0 - MaserMesh.clamp((age - MaserRules.CHARGE) / 4.0);
            MaserMesh.charge(sink, hilt[0] - ex, hilt[1] - ey, hilt[2] - ez, tip[0] - ex, tip[1] - ey, tip[2] - ez, MaserRules.charge(age), age,
                fade, 7);
        }
        double fired = age - MaserRules.CHARGE;
        double reach = 30.0;
        if (fired >= 0.0) {
            double front = MaserRules.front(fired, reach);
            MaserMesh.beam(sink, tip[0] - ex, tip[1] - ey, tip[2] - ez, 0, 0, 1, front, reach, MaserRules.strength(age), fired, 7);
            double struck = fired - reach / MaserRules.RUN;
            if (struck >= 0.0) {
                UoFire.explosion(sink, tip[0] - ex, tip[1] - ey, tip[2] + reach - ez, MaserRules.IMPACT, struck, 7);
            }
        }
        System.out.print(out);
    }
}
