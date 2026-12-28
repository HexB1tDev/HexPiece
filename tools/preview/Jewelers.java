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
import java.util.*;
import com.hexhaki.piece.jewel.*;
public class Jewelers {
    public static void main(String[] a) throws Exception {
        java.lang.reflect.Method shop = Class.forName("com.hexhaki.piece.server.JewelGifts").getDeclaredMethod("shop", int.class, boolean.class);
        shop.setAccessible(true);
        int w = 460, h = 640;
        java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(w * 4, h, 1);
        int[] seeds = {17, 90210, 5, 77001};
        for (int i = 0; i < 4; i++) {
            People.Body body = PeopleShots.body("civilian_" + (197 + i));
            People.Canvas to = new People.Canvas(w, h, 2);
            to.sky(0x7FB8E6, 0xD6ECF5);
            double view = Math.toRadians(i % 2 == 0 ? -28 : 24);
            to.aim(new double[] {Math.sin(view) * 3.0, 1.5, Math.cos(view) * 3.0}, new double[] {0, 1.12, 0}, 38);
            PeopleShots.ground(to, 0x7FA05A, 0x789954);
            body.outfit = 0;
            body.stance = new com.hexhaki.piece.npc.Stance.Now(com.hexhaki.piece.npc.Stance.HIP, false, 1.0F);
            body.draw(to);
            int packed = (Integer) shop.invoke(null, seeds[i], i > 1);
            Jewel[] worn = new Jewel[Wear.PLACES];
            for (Wear p : Wear.values()) worn[p.ordinal()] = Wear.at(packed, p);
            System.out.println(Arrays.toString(worn));
            GiftShots.jewels(to, body, worn);
            out.getGraphics().drawImage(to.image(), i * w, 0, null);
        }
        javax.imageio.ImageIO.write(out, "png", new java.io.File(a[0]));
    }
}
