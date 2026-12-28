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
 * The ancient cannons' own models (tools/preview/cannon_mesh.py's meshes) from all round: {@code CannonShots MESHES OUT.png NAME...}: each in
 * a row, from ahead, from the side, from behind and into the muzzle, the barrel laid up a little.
 */
public final class CannonShots {
    private CannonShots() {
    }

    public static void main(String[] args) throws Exception {
        int w = 460;
        int h = 380;
        double[][] eyes = {{-1.9, 2.2, -2.9}, {3.6, 1.5, -0.5}, {1.9, 2.3, 2.6}, {-0.55, 1.75, -2.75}};
        double[][] looks = {{0.0, 0.85, -0.3}, {0.0, 0.85, -0.5}, {0.0, 0.85, -0.2}, {0.0, 1.05, -1.0}};
        BufferedImage sheet = new BufferedImage(w * eyes.length, h * (args.length - 2), BufferedImage.TYPE_INT_RGB);
        for (int n = 2; n < args.length; n++) {
            BufferedImage atlas = ImageIO.read(new File(args[0], args[n] + ".png"));
            List<String> lines = Files.readAllLines(Path.of(args[0], args[n] + ".cannon"));
            for (int v = 0; v < eyes.length; v++) {
                People.Canvas to = new People.Canvas(w, h, 2);
                to.sky(0x5E6B78, 0xB9C4CC);
                to.aim(eyes[v], looks[v], v == 3 ? 44 : 40);
                draw(to, lines, atlas, new People.Frame(), 0.0);
                sheet.getGraphics().drawImage(to.image(), v * w, (n - 2) * h, null);
            }
        }
        ImageIO.write(sheet, "png", new File(args[1]));
    }

    /** The model as {@code at} has it, its barrel laid {@code up} (radians) about its trunnions. */
    static void draw(People.Canvas to, List<String> lines, BufferedImage atlas, People.Frame at, double up) {
        double c = Math.cos(up);
        double s = Math.sin(up);
        for (String line : lines) {
            String[] part = line.split(" ");
            double[][] p = new double[4][];
            double[][] uv = new double[4][];
            for (int i = 0; i < 4; i++) {
                double x = Double.parseDouble(part[1 + i * 5]);
                double y = Double.parseDouble(part[2 + i * 5]);
                double z = Double.parseDouble(part[3 + i * 5]);
                if (part[0].equals("1")) {
                    double dy = y - 1.03;
                    y = 1.03 + dy * c - z * s;
                    z = dy * s + z * c;
                }
                p[i] = at.at(x, y, z);
                uv[i] = new double[] {Double.parseDouble(part[4 + i * 5]), Double.parseDouble(part[5 + i * 5])};
            }
            to.quad(p, uv, atlas, 0xFFFFFF, true);
        }
    }
}
