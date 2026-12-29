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
import com.hexhaki.piece.sword.HolsterView;

/**
 * 2.5.4: prints HolsterView's steps (the first-person sheathed katana and the left hand on it) as JSON for tools/holster_preview.py.
 * java -cp build/preview:build/classes HolsterDump [age]
 */
public final class HolsterDump {
    public static void main(String[] args) {
        float age = args.length > 0 ? Float.parseFloat(args[0]) : 0.0F;
        StringBuilder out = new StringBuilder("{");
        out.append("\"katana\": ").append(json(HolsterView.katana(0.0F, age)));
        out.append(", \"wide\": ").append(json(HolsterView.arm(null, false, 0.0F, age)));
        out.append(", \"slim\": ").append(json(HolsterView.arm(null, true, 0.0F, age)));
        out.append("}");
        System.out.println(out);
    }

    static String json(float[][] steps) {
        StringBuilder b = new StringBuilder("[");
        for (int i = 0; i < steps.length; i++) {
            b.append(i == 0 ? "" : ", ").append("[");
            for (int k = 0; k < steps[i].length; k++) {
                b.append(k == 0 ? "" : ", ").append(steps[i][k]);
            }
            b.append("]");
        }
        return b.append("]").toString();
    }
}
