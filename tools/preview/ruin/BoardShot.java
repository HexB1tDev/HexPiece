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
import com.hexhaki.piece.town.BoardArt;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** A town's quest board (town/BoardArt) as the game draws it: BoardShot OUT.png WIDTH HEIGHT "yaw,pitch,distance[,x,y,z]" ... side by side. */
public class BoardShot {
    public static void main(String[] a) throws Exception {
        int w = Integer.parseInt(a[1]);
        int h = Integer.parseInt(a[2]);
        BufferedImage all = new BufferedImage(w * (a.length - 3), h, BufferedImage.TYPE_INT_RGB);
        for (int i = 3; i < a.length; i++) {
            String[] v = a[i].split(",");
            double[] to = v.length > 3 ? new double[] {Double.parseDouble(v[3]), Double.parseDouble(v[4]), Double.parseDouble(v[5])} : new double[] {0, 1.75, 0};
            Small s = new Small(w * 2, h * 2, 0x7f9ab8).look(to, Double.parseDouble(v[2]), Double.parseDouble(v[0]), Double.parseDouble(v[1]), 40);
            BoardArt.draw(0, 0.0, s.out(new double[] {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0}));
            s.glow();
            java.awt.Graphics2D g = all.createGraphics();
            g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(s.image(), w * (i - 3), 0, w, h, null);
            g.dispose();
        }
        ImageIO.write(all, "png", new File(a[0]));
    }
}
