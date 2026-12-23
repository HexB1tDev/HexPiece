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
import com.hexhaki.piece.npc.Build;
import com.hexhaki.piece.npc.Walk;
import java.util.UUID;

/** Every walk through one stride and a crowd's builds as text, for tools/walk_preview.py: "walk NAME swing amount channels..." and "build ...". */
public final class WalkDump {
    public static void main(String[] args) {
        float[] out = new float[Walk.CHANNELS];
        for (Walk walk : Walk.values()) {
            for (int i = 0; i < 8; i++) {
                float swing = (float) (i * Math.PI / 4.0 / 0.6662);
                walk.pose(swing, 0.45F, out);
                StringBuilder line = new StringBuilder("walk " + walk + " " + swing + " 0.45");
                for (float v : out) {
                    line.append(' ').append(v);
                }
                System.out.println(line);
            }
        }
        java.util.Random random = new java.util.Random(11);
        for (int i = 0; i < 16; i++) {
            Build b = Build.of(new UUID(random.nextLong(), random.nextLong()), i % 2 == 1);
            System.out.println("build " + b.woman() + " " + b.height() + " " + b.width() + " " + b.shoulders() + " " + b.hips() + " " + b.chest());
        }
    }
}
