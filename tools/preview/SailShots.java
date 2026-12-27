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
import com.hexhaki.piece.fleet.SailPaint;
import com.hexhaki.piece.fleet.ShipLook;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * A ship's coloured sails as the game makes them (fleet/SailPaint), for tools/fleet_view.py --sails. Usage: SailShots OUT SHIP RIG
 * skull|none heraldic|plain SAIL.. : a sail is "-" (as built), a colour (RRGGBB) or either with "!" after it (its banner hidden). Writes
 * OUT.png (the sheet), OUT.txt (its size in cells, then each coloured sail's bone, cell and tile) and OUT-atlas.png (her own texture).
 */
public final class SailShots {
    public static void main(String[] a) throws Exception {
        ShipType t = ShipTypes.get(a[1]);
        byte[] flag = a[3].equals("none") ? ShipLook.blankFlag() : UiPreview.sampleFlag();
        int cloth = a[4].equals("plain") ? ShipLook.PLAIN : ShipLook.HERALDIC;
        int[] sails = SailPaint.blank(t);
        for (int i = 0; i < sails.length && i + 5 < a.length; i++) {
            String v = a[i + 5].replace("!", "");
            sails[i] = SailPaint.bare(SailPaint.coloured(0, v.equals("-") ? -1 : Integer.parseInt(v, 16)), a[i + 5].endsWith("!"));
        }
        int[] atlas = UiPreview.atlas(t.id);
        int w = UiPreview.ATLAS_W;
        int h = UiPreview.ATLAS_H;
        List<Integer> cells = SailPaint.cells(t, a[2], sails);
        StringBuilder out = new StringBuilder(cells.size() + "\n");
        for (int c = 0; c < cells.size(); c++) {
            ShipType.Sail sail = t.sails.get(cells.get(c));
            int[] q = sail.tile();
            out.append(sail.bone()).append(' ').append(c).append(' ').append(q[0]).append(' ').append(q[1]).append(' ').append(q[2]).append(' ')
                .append(q[3]).append('\n');
        }
        Files.writeString(Path.of(a[0] + ".txt"), out.toString());
        if (!cells.isEmpty()) {
            save(SailPaint.sheet(atlas, w, h, t, cells, sails, flag, cloth), SailPaint.width(cells.size()), SailPaint.height(), a[0] + ".png");
        }
        save(ShipLook.compose(atlas, w, h, t, ShipLook.originalPaint(t), flag, cloth, ""), w, h, a[0] + "-atlas.png");
    }

    static void save(int[] argb, int w, int h, String to) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        img.setRGB(0, 0, w, h, argb, 0, w);
        ImageIO.write(img, "png", new File(to));
    }
}
