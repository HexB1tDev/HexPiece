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
import com.hexhaki.piece.wayside.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import java.util.stream.*;
import javax.imageio.ImageIO;

/** The tiny things by the way, a sheet of them on sand and on grass: WaySheet OUT SEED YAW PITCH [KEY,KEY ...]; -Dpx=440 -Dcols=6 */
public class WaySheet {
    /** What the towns and the ruins have no use for. */
    static void colours() {
        Vox.c("stone_button", 125, 125, 125); Vox.c("water_cauldron cauldron", 70, 70, 74); Vox.c("stripped_birch_wood stripped_birch_log birch_trapdoor birch_button birch_planks birch_fence birch_slab birch_stairs", 200, 183, 125);
        Vox.c("birch_log", 216, 215, 210); Vox.c("spruce_button", 114, 84, 48); Vox.c("oak_button", 162, 130, 78); Vox.c("dark_oak_button", 66, 43, 20); Vox.c("brown_candle brown_wool", 112, 72, 41); Vox.c("beehive", 180, 146, 90); Vox.c("bee_nest", 202, 160, 74);
        Vox.c("red_candle", 160, 39, 34); Vox.c("potted_dead_bush", 124, 80, 45); Vox.c("potted_brown_mushroom", 150, 112, 82); Vox.c("pink_carpet", 246, 180, 214); Vox.c("potted_azure_bluet potted_lily_of_the_valley", 230, 234, 226); Vox.c("potted_poppy", 200, 44, 34); Vox.c("orange_wool orange_carpet orange_wall_banner orange_banner orange_candle", 240, 118, 19);
        Vox.c("light_blue_wool light_blue_carpet light_blue_wall_banner light_blue_banner", 58, 175, 217); Vox.c("green_candle", 84, 109, 27); Vox.c("lightning_rod copper_block", 192, 107, 79); Vox.c("cut_copper_slab", 191, 106, 80); Vox.c("polished_blackstone_button", 53, 48, 56);
        Vox.c("yellow_wool yellow_carpet yellow_wall_banner yellow_banner", 249, 198, 39); Vox.c("red_wool red_carpet red_wall_banner red_banner", 160, 39, 34); Vox.c("blue_wool blue_carpet blue_wall_banner blue_banner", 53, 57, 157); Vox.c("lever", 110, 90, 60); Vox.c("dead_tube_coral_fan", 130, 124, 120);
    }

    private static String name(Wayside w) {
        return Character.toUpperCase(w.label.charAt(4)) + w.label.substring(5);
    }

    public static void main(String[] a) throws Exception {
        colours();
        long seed = Long.parseLong(a[1]);
        double yaw = Double.parseDouble(a[2]), pitch = Double.parseDouble(a[3]);
        List<Wayside> all = a.length > 4 ? Arrays.stream(a[4].split(",")).map(Wayside::valueOf).toList() : List.of(Wayside.values());
        int px = Integer.getInteger("px", 440), cols = Math.min(all.size(), Integer.getInteger("cols", 6));
        BufferedImage out = new BufferedImage(cols * px, (all.size() + cols - 1) / cols * px, BufferedImage.TYPE_INT_RGB);
        BufferedImage[] one = new BufferedImage[all.size()];
        IntStream.range(0, all.size()).parallel().forEach(i -> {
            Wayside w = all.get(i);
            Carving c = w.carve(seed + i * 31L);
            Vox v = new Vox(-14, -4, -14, 14, 14, 14);
            for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) for (int y = -4; y < 0; y++) v.set(x, y, z, w.beach ? "minecraft:sand" : y == -1 ? "minecraft:grass_block[snowy=false]" : "minecraft:dirt");
            int high = 1, wide = 2;
            for (int x = c.x0; x < c.x0 + c.nx; x++) for (int y = c.y0; y < c.y0 + c.ny; y++) for (int z = c.z0; z < c.z0 + c.nz; z++) { String s = c.block(x, y, z); if (!s.isEmpty() && !s.startsWith("#")) { v.set(x, y, z, s.startsWith("minecraft:pink_petals") ? "minecraft:pink_carpet" : s); high = Math.max(high, y + 1); wide = Math.max(wide, Math.max(Math.abs(x), Math.abs(z))); } }
            one[i] = v.draw(px, px, yaw, pitch, Math.max(high * 1.6, wide * 2.4) * 1.55 + 2, new double[] {0.5, high * 0.42, 0.5}, 50);
        });
        Graphics2D g = out.createGraphics();
        for (int i = 0; i < one.length; i++) { g.drawImage(one[i], i % cols * px, i / cols * px, null); g.setColor(Color.BLACK); g.setFont(g.getFont().deriveFont(18f)); g.drawString(name(all.get(i)), i % cols * px + 9, i / cols * px + 23); g.setColor(Color.WHITE); g.drawString(name(all.get(i)), i % cols * px + 8, i / cols * px + 22); }
        ImageIO.write(out, "png", new File(a[0]));
    }
}
