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
import com.hexhaki.piece.soru.BlockHomieMesh;
import com.hexhaki.piece.soru.BlockHomieRules;

/**
 * 5.3.7: a Block Homie's quads (soru/BlockHomieMesh, its body's six sides included) for tools/block_homie_preview.py, in its own frame
 * (x its left, y up, z forward). Usage: BlockHomieDump age walk speed punch left(0/1) hurt seed pale(0/1). Each line: part, the four
 * corners (12 numbers), their uv (8), the normal (3).
 */
public final class BlockHomieDump {
    public static void main(String[] args) {
        double age = Double.parseDouble(args[0]);
        double walk = Double.parseDouble(args[1]);
        double speed = Double.parseDouble(args[2]);
        double punch = Double.parseDouble(args[3]);
        boolean left = !"0".equals(args[4]);
        double hurt = Double.parseDouble(args[5]);
        int seed = Integer.parseInt(args[6]);
        boolean pale = !"0".equals(args[7]);
        BlockHomieRules.Pose pose = BlockHomieRules.pose(age, walk, speed, punch, left, hurt, seed, null);
        if (pale && pose.face >= 0) {
            pose.face += BlockHomieRules.PALE;
        }
        StringBuilder out = new StringBuilder();
        BlockHomieMesh.build(pose, true, (xyz, uv, nx, ny, nz, part) -> {
            out.append(part);
            for (double v : xyz) {
                out.append(' ').append(v);
            }
            for (double v : uv) {
                out.append(' ').append(v);
            }
            out.append(' ').append(nx).append(' ').append(ny).append(' ').append(nz).append('\n');
        });
        System.out.print(out);
    }
}
