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
import com.hexhaki.piece.ruin.*;
import com.hexhaki.piece.vault.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** A vault's round door by itself, near: LOOK "yaw,pitch,distance,fov" OUT [-Drelics=bits] [-Dpx=700]. */
public class DoorShot {
    public static void main(String[] a) throws Exception {
        int look = Integer.parseInt(a[0]), px = Integer.getInteger("px", 700); String[] v = a[1].split(","); int bits = Integer.getInteger("relics", 0);
        Small s = new Small(px, px, 0x4a4640).look(new double[] {0, 0, 0}, Double.parseDouble(v[2]), Double.parseDouble(v[0]), Double.parseDouble(v[1]), Double.parseDouble(v[3])); s.light = 0.95;
        int n = 0; for (int i = 0; i < 3; i++) { int f = Show.mesh("ring " + i + " " + look).faces; n += f; } for (int i = 0; i < 12; i++) n += Show.mesh("sign " + i + " " + look).faces; n += 3 * Show.mesh("sign " + (12 + look) + " " + look).faces; System.out.println("faces " + n);
        Show.draw(Show.Kind.SEAL, Show.asks(5L + look), look, 0, new Show.Now(bits, bits, 1.0E6, 100), java.util.List.of(), s.out(new double[] {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0}));
        s.glow(); ImageIO.write(s.image(), "png", new File(a[2]));
    }
}
