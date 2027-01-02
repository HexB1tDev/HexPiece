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
import com.hexhaki.piece.soru.HomieRig;
import com.hexhaki.piece.soru.SoruArt;
import java.io.FileInputStream;
import java.util.Locale;

/**
 * Napoleon's two forms as soru/SoruArt draws them (the bicorne, the longsword), in their own units, for tools/napoleon_preview.py to pose
 * through the game's own head and hand chains. One line per quad: x y z four times, u v four times, the normal, then the four colours
 * (ARGB, hex).
 * <p>
 * Usage (from the repository's root): {@code java -cp <classes>:build/preview NapoleonDump <hat|sword> <blade> <coat> <dye or -1> <pop>
 * <age> <grip> <snapped> <grim> <plume>}
 */
public final class NapoleonDump {
    private NapoleonDump() {
    }

    public static void main(String[] args) throws Exception {
        HomieRig rig;
        try (FileInputStream in = new FileInputStream("src/main/resources/assets/hexhaki/soru/homies.rig")) {
            rig = HomieRig.read(in);
        }
        String form = "sword".equals(args[0]) ? HomieRig.NAPOLEON_SWORD : HomieRig.NAPOLEON_HAT;
        SoruArt.Pose pose = new SoruArt.Pose();
        pose.scale = 1.0;
        pose.blade = Double.parseDouble(args[1]);
        pose.coat = Double.parseDouble(args[2]);
        pose.dye = Integer.parseInt(args[3]);
        pose.pop = Double.parseDouble(args[4]);
        pose.age = Double.parseDouble(args[5]);
        pose.grip = Double.parseDouble(args[6]);
        pose.snapped = Double.parseDouble(args[7]);
        pose.glare = Double.parseDouble(args[8]);
        pose.plume = Double.parseDouble(args[9]);
        pose.seed = 5;
        StringBuilder out = new StringBuilder();
        SoruArt.homie((xyz, uv, nx, ny, nz, argb, bright) -> {
            for (double v : xyz) {
                out.append(String.format(Locale.ROOT, "%.5f ", v));
            }
            for (float v : uv) {
                out.append(String.format(Locale.ROOT, "%.6f ", v));
            }
            out.append(String.format(Locale.ROOT, "%.4f %.4f %.4f ", nx, ny, nz));
            for (int c : argb) {
                out.append(Integer.toHexString(c)).append(' ');
            }
            out.append('\n');
        }, rig.form(form), pose);
        System.out.print(out);
    }
}
