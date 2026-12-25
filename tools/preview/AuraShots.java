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
import com.hexhaki.piece.legend.Aura;
import com.hexhaki.piece.legend.AuraArt;

/**
 * The auras (legend/AuraArt, the very quads client/legend/AuraFx draws) in FxPreview, about a plain figure that faces +z:
 * {@code |aura:KEY:seconds}; and what burns round a great foe of the Dread: {@code |dread:DEPTH:seconds:height:width}.
 */
public final class AuraShots {
    private AuraShots() {
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        double x = -eye[0];
        double y = -eye[1];
        double z = -eye[2];
        if (move[0].equals("aura") && move.length >= 3) {
            figure(sink, x, y, z, 1.8);
            AuraArt.draw(sink, Aura.of(move[1]), x, y, z, 1.8, 0.0, Double.parseDouble(move[2]), 5, move.length > 3 ? Double.parseDouble(move[3]) : 1.0, 1.0, 1.0);
            return true;
        }
        if (move[0].equals("dread") && move.length >= 5) {
            double height = Double.parseDouble(move[3]);
            figure(sink, x, y, z, height);
            AuraArt.dread(sink, x, y, z, height, Double.parseDouble(move[4]), Integer.parseInt(move[1]), Double.parseDouble(move[2]), 5, 1.0);
            return true;
        }
        return false;
    }

    /** A plain figure of boxes, as tall as asked. */
    static void figure(FireMesh.Sink sink, double x, double y, double z, double height) {
        double p = height / 32.0;
        double[][] boxes = {{-4, 24, -4, 4, 32, 4, 0xC79A78}, {-4, 12, -2, 4, 24, 2, 0x4A6D8C}, {-8, 12, -2, -4, 24, 2, 0x44647F}, {4, 12, -2, 8, 24, 2, 0x44647F},
            {-4, 0, -2, 0, 12, 2, 0x2F3440}, {0, 0, -2, 4, 12, 2, 0x343A47}};
        for (double[] b : boxes) {
            box(sink, x + b[0] * p, y + b[1] * p, z + b[2] * p, x + b[3] * p, y + b[4] * p, z + b[5] * p, (int) b[6]);
        }
    }

    private static void box(FireMesh.Sink sink, double x0, double y0, double z0, double x1, double y1, double z1, int rgb) {
        int side = FireMesh.argb(1.0, FireMesh.mix(rgb, 0, 0.25));
        int face = FireMesh.argb(1.0, rgb);
        int top = FireMesh.argb(1.0, FireMesh.mix(rgb, 0xFFFFFF, 0.15));
        FireMesh.quad(sink, x0, y0, z0, face, x1, y0, z0, face, x1, y1, z0, face, x0, y1, z0, face);
        FireMesh.quad(sink, x0, y0, z1, face, x1, y0, z1, face, x1, y1, z1, face, x0, y1, z1, face);
        FireMesh.quad(sink, x0, y0, z0, side, x0, y0, z1, side, x0, y1, z1, side, x0, y1, z0, side);
        FireMesh.quad(sink, x1, y0, z0, side, x1, y0, z1, side, x1, y1, z1, side, x1, y1, z0, side);
        FireMesh.quad(sink, x0, y1, z0, top, x1, y1, z0, top, x1, y1, z1, top, x0, y1, z1, top);
    }
}
