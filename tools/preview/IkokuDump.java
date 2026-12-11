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
import com.hexhaki.piece.soru.IkokuMesh;
import com.hexhaki.piece.soru.IkokuRules;

/** 5.3.5: Ikoku Sovereignty's shockwave (soru/IkokuMesh) for tools/ikoku_preview.py. Usage: IkokuDump fly|break age [eye x y z]. */
public final class IkokuDump {
    public static void main(String[] args) {
        String what = args[0];
        double age = Double.parseDouble(args[1]);
        double ex = args.length > 4 ? Double.parseDouble(args[2]) : 0.0;
        double ey = args.length > 4 ? Double.parseDouble(args[3]) : 0.0;
        double ez = args.length > 4 ? Double.parseDouble(args[4]) : 0.0;
        StringBuilder out = new StringBuilder();
        FireMesh.Sink sink = (xyz, argb) -> {
            for (int i = 0; i < 12; i++) {
                out.append(i % 3 == 0 ? xyz[i] + ex : i % 3 == 1 ? xyz[i] + ey : xyz[i] + ez).append(' ');
            }
            for (int i = 0; i < 4; i++) {
                out.append(Integer.toUnsignedString(argb[i])).append(i < 3 ? " " : "\n");
            }
        };
        // the scene: its middle at (0, 1.1, 6) in world, flying +z; the eye at (ex, ey, ez): coordinates relative to it
        boolean broke = what.equals("break");
        double spread = broke ? Math.min(1.0, age / IkokuMesh.BREAK) : 0.0;
        double fade = broke ? 1.0 - age / IkokuMesh.BREAK : 1.0;
        IkokuMesh.wave(sink, 0.0 - ex, IkokuRules.HEIGHT - ey, 6.0 - ez, 0, 1, IkokuRules.WIDTH, broke ? 8.0 + age : age, fade, spread, 7);
        System.out.print(out);
    }
}
