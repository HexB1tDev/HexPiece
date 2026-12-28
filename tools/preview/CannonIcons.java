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

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * The ancient cannons' own models seen from ahead, large and on nothing, for their icons (tools/ancient_icons.py): {@code CannonIcons MESHES
 * OUT/ NAME...}. Drawn twice, on black and on white: what differs is not the cannon.
 */
public final class CannonIcons {
    private CannonIcons() {
    }

    public static void main(String[] args) throws Exception {
        int size = 768;
        new File(args[1]).mkdirs();
        for (int n = 2; n < args.length; n++) {
            BufferedImage atlas = ImageIO.read(new File(args[0], args[n] + ".png"));
            List<String> lines = Files.readAllLines(Path.of(args[0], args[n] + ".cannon"));
            for (int ground : new int[] {0x000000, 0xFFFFFF}) {
                People.Canvas to = new People.Canvas(size, size, 1);
                to.sky(ground, ground);
                to.aim(new double[] {4.4, 2.9, -5.2}, new double[] {0.0, 0.80, -0.32}, 25);
                CannonShots.draw(to, lines, atlas, new People.Frame(), Math.toRadians(14.0));
                ImageIO.write(to.image(), "png", new File(args[1], args[n] + (ground == 0 ? "_dark.png" : "_light.png")));
            }
        }
    }
}
