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
import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.haki.HakiColour;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * The README gallery's Haki pictures: one full Conqueror's Haki release (ConquerorStorm.release, tinted as the game tints it, drawn by
 * BoltMesh through SparkPreview.render) in each colour of will, with no ground and no figure, rendered over black and over white and
 * written as one transparent image per colour (haki_<colour>.png), for tools/readme_gallery.py to set on its backdrop.
 * Usage: GalleryShots out-dir [age] [seed] [eyeX eyeY eyeZ targetX targetY targetZ] [colour ...]
 */
public final class GalleryShots {
    public static void main(String[] args) throws Exception {
        File dir = new File(args[0]);
        dir.mkdirs();
        double age = args.length > 1 ? Double.parseDouble(args[1]) : 10.0;
        long seed = args.length > 2 ? Long.parseLong(args[2]) : 17L;
        double[] eye = {0.0, 3.0, -10.0};
        double[] target = {0.0, 1.6, 6.0};
        int next = 3;
        if (args.length > 8) {
            for (int k = 0; k < 3; k++) {
                eye[k] = Double.parseDouble(args[3 + k]);
                target[k] = Double.parseDouble(args[6 + k]);
            }
            next = 9;
        }
        List<HakiColour> sets = new ArrayList<>();
        for (int k = next; k < args.length; k++) {
            sets.add(HakiColour.valueOf(args[k]));
        }
        if (sets.isEmpty()) {
            sets = List.of(HakiColour.RED, HakiColour.STRENGTH, HakiColour.KING);
        }
        DragonPreview.texture = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        DragonPreview.bare = true;
        SparkPreview.eyeAt = eye;
        SparkPreview.targetAt = target;
        int w = 1200;
        int h = 1200;
        for (HakiColour set : sets) {
            List<Bolt> bolts = new ArrayList<>();
            for (ConquerorStorm.Strand strand : ConquerorStorm.release(500, seed, false)) {
                for (Bolt bolt : ConquerorStorm.bolts(strand)) {
                    bolts.add(bolt.tinted(set.rim));
                }
            }
            DragonPreview.matte = 0x000000;
            BufferedImage dark = SparkPreview.render(bolts, age, w, h);
            DragonPreview.matte = 0xFFFFFF;
            BufferedImage light = SparkPreview.render(bolts, age, w, h);
            DragonPreview.matte = -1;
            BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int b = dark.getRGB(x, y);
                    int l = light.getRGB(x, y);
                    int[] argb = new int[4];
                    double a = 0.0;
                    for (int c = 0; c < 3; c++) {
                        int shift = 16 - 8 * c;
                        a += 1.0 - (((l >> shift) & 255) - ((b >> shift) & 255)) / 255.0;
                    }
                    a = Math.max(0.0, Math.min(1.0, a / 3.0));
                    for (int c = 0; c < 3; c++) {
                        int shift = 16 - 8 * c;
                        argb[c + 1] = a > 0.004 ? (int) Math.min(255.0, ((b >> shift) & 255) / a) : 0;
                    }
                    out.setRGB(x, y, (int) Math.round(a * 255.0) << 24 | argb[1] << 16 | argb[2] << 8 | argb[3]);
                }
            }
            ImageIO.write(out, "png", new File(dir, "haki_" + set.name().toLowerCase() + ".png"));
        }
    }
}
