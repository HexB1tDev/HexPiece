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
import com.hexhaki.piece.FruitRanks.Rank;
import com.hexhaki.piece.ancient.AncientGun;
import com.hexhaki.piece.chat.Markup;
import com.hexhaki.piece.chat.RankTag;
import com.hexhaki.piece.fleet.MiniJson;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import javax.imageio.ImageIO;

/** Items with their names as their tooltips show them, each with its one tag, to judge. Usage: NamePreview out.png ascii.png ITEM... (names under textures/item) */
public final class NamePreview {
    private static final int SCALE = 4;
    private static final int ROW = 24;

    private NamePreview() {
    }

    /** {@code item}'s name with its colour and its tag, as its tooltip's first line reads (client/RankTooltip). */
    static String named(String item, Map<?, ?> lang) {
        String name = (String) lang.get("item.hexhaki." + item);
        AncientGun gun = AncientGun.of("hexhaki:" + item);
        if (gun != null) {
            return RankTag.ANCIENT + " " + Markup.colour(AncientGun.NAME) + name;
        }
        Rank rank = RankTag.rank("hexhaki:" + item);
        String plate = RankTag.behind(name, rank);
        return (rank == null ? "" : rank.code) + name + (plate == null ? "" : "  " + plate);
    }

    public static void main(String[] args) throws Exception {
        ChatPreview.load(args[1]);
        Map<?, ?> lang = (Map<?, ?>) MiniJson.parse(Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json")));
        int rows = args.length - 2;
        BufferedImage text = new BufferedImage(230, rows * ROW, BufferedImage.TYPE_INT_ARGB);
        int wide = 0;
        for (int i = 0; i < rows; i++) {
            String line = named(args[i + 2], lang);
            ChatPreview.draw(text, line, 28, i * ROW + 8, true);
            wide = Math.max(wide, ChatPreview.draw(text, line, 28, i * ROW + 8, false));
        }
        BufferedImage out = new BufferedImage((wide + 8) * SCALE, rows * ROW * SCALE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setColor(new Color(0x190F22));
        g.fillRect(0, 0, out.getWidth(), out.getHeight());
        g.drawImage(text, 0, 0, text.getWidth() * SCALE, text.getHeight() * SCALE, null);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        for (int i = 0; i < rows; i++) {
            String item = args[i + 2];
            File file = new File("src/main/resources/assets/hexhaki/textures/item/" + item + ".png");
            BufferedImage icon = ImageIO.read(file.exists() ? file : new File(file.getPath().replace(".png", "_00.png")));
            g.drawImage(icon, 3 * SCALE, (i * ROW + 1) * SCALE, 22 * SCALE, 22 * SCALE, null);
        }
        ImageIO.write(out, "png", new File(args[0]));
    }
}
