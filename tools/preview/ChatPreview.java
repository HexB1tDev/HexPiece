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
import com.hexhaki.piece.Faction;
import com.hexhaki.piece.chat.ChatName;
import com.hexhaki.piece.ancient.AncientGun;
import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.chat.Markup;
import com.hexhaki.piece.chat.RankTag;
import com.hexhaki.piece.server.Say;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * The chat as the game draws it, to judge: Minecraft's own letters (its ascii.png, given: it is not kept here), the mod's symbols, a line's
 * colours and shadows. Usage: ChatPreview out.png ascii.png [scale]
 */
public final class ChatPreview {
    private static BufferedImage ascii;
    private static BufferedImage symbols;
    private static BufferedImage tags;

    private ChatPreview() {
    }

    static int advance(char c) {
        if (c == ' ') {
            return 4;
        }
        if (RankTag.is(c)) {
            return right(tags, 0, plate(c) * 9, tags.getWidth(), 9) + 2;
        }
        if (Glyph.is(c)) {
            int i = c - Glyph.values()[0].character;
            return right(symbols, i % 16 * 9, i / 16 * 9, 9, 9) + 2;
        }
        int at = at(c);
        return right(ascii, at % 16 * 8, at / 16 * 8, 8, 8) + 2;
    }

    /** Which plate of the tags' sheet {@code c} is. */
    static int plate(char c) {
        return c < '\uE808' ? c - '\uE800' : c < '\uE810' ? 5 + c - '\uE808' : 6 + c - '\uE810';
    }

    static int at(char c) {
        return c == '\u00b7' ? '-' : c < 256 ? c : '?';
    }

    /** The last column with ink. */
    static int right(BufferedImage sheet, int x, int y, int w, int h) {
        for (int i = w - 1; i >= 0; i--) {
            for (int k = 0; k < h; k++) {
                if (sheet.getRGB(x + i, y + k) >>> 24 != 0) {
                    return i;
                }
            }
        }
        return 0;
    }

    static int draw(BufferedImage out, String text, int x, int y, boolean shadow) {
        for (Markup.Run run : Markup.parse(text)) {
            int rgb = run.colour() == Markup.NONE ? 0xFFFFFF : run.colour();
            for (char c : run.text().toCharArray()) {
                if (RankTag.is(c)) {
                    for (int k = 0; k < tags.getWidth() * 9; k++) {
                        int px = tags.getRGB(k % tags.getWidth(), plate(c) * 9 + k / tags.getWidth());
                        int tx = x + k % tags.getWidth() + (shadow ? 1 : 0);
                        int ty = y - 1 + k / tags.getWidth() + (shadow ? 1 : 0);
                        if (px >>> 24 != 0 && tx < out.getWidth() && ty >= 0 && ty < out.getHeight()) {
                            out.setRGB(tx, ty, shadow ? 0xFF000000 | px >> 2 & 0x3F3F3F : 0xFF000000 | px);
                        }
                    }
                    x += advance(c);
                    continue;
                }
                boolean own = Glyph.is(c);
                int i = own ? c - Glyph.values()[0].character : at(c);
                int cell = own ? 9 : 8;
                BufferedImage sheet = own ? symbols : ascii;
                for (int k = 0; k < cell * cell && c != ' '; k++) {
                    int px = sheet.getRGB(i % 16 * cell + k % cell, i / 16 * cell + k / cell);
                    int tx = x + k % cell + (shadow ? 1 : 0);
                    int ty = y + k / cell - (own ? 1 : 0) + (shadow ? 1 : 0);
                    if (px >>> 24 != 0 && tx >= 0 && ty >= 0 && tx < out.getWidth() && ty < out.getHeight()) {
                        int d = shadow ? 4 : 1;
                        int r = (px >> 16 & 255) * (rgb >> 16 & 255) / 255 / d;
                        int g = (px >> 8 & 255) * (rgb >> 8 & 255) / 255 / d;
                        int b = (px & 255) * (rgb & 255) / 255 / d;
                        out.setRGB(tx, ty, 0xFF000000 | r << 16 | g << 8 | b);
                    }
                }
                x += advance(c);
            }
        }
        return x;
    }

    /** An ancient cannon's name as its item shows it: the plate of its age before it, and no other. */
    private static String named(AncientGun gun) {
        return RankTag.ANCIENT + " " + Markup.colour(AncientGun.NAME) + gun.label;
    }

    static void load(String letters) throws java.io.IOException {
        ascii = ImageIO.read(new File(letters));
        symbols = ImageIO.read(new File("src/main/resources/assets/hexhaki/textures/font/glyphs.png"));
        tags = ImageIO.read(new File("src/main/resources/assets/hexhaki/textures/font/tags.png"));
    }

    public static void main(String[] args) throws Exception {
        load(args[1]);
        int scale = args.length > 2 ? Integer.parseInt(args[2]) : 3;
        String said = "\u00a77: \u00a7f";
        String[] lines = {
            Glyph.WHEEL + " " + ChatName.before(2, "Straw Hats", Faction.PIRATE, 4) + "\u00a7fHexB1tDev" + Markup.colour(0xB4B8C4) + " came aboard",
            ChatName.before(2, "Straw Hats", Faction.PIRATE, 4) + "\u00a7fHexB1tDev" + said + "who left the anchor up?",
            ChatName.before(1, "", Faction.PIRATE, 7) + "\u00a7fGoldRoger" + said + "that would be the pirate",
            ChatName.before(0, "Red Tide", Faction.PIRATE, 0) + "\u00a7fNewbie" + said + "ahoy",
            "\u00a7fDrifter" + said + "just passing through",
            ChatName.before(0, "", Faction.PIRATE, 1) + "\u00a7fTwo" + said + "aye", ChatName.before(0, "", Faction.PIRATE, 2) + "\u00a7fThree" + said + "aye",
            ChatName.before(0, "", Faction.PIRATE, 3) + "\u00a7fFour" + said + "aye", ChatName.before(0, "", Faction.PIRATE, 5) + "\u00a7fSix" + said + "aye",
            ChatName.before(0, "Beasts", Faction.PIRATE, 6) + "\u00a7fSeven" + said + "bring me the King",
            Say.speech(Faction.MARINE, "Lieutenant Bram", "Halt! Hand over the cargo!"),
            Say.speech("Baker Nell", 0xF2D9A0, "Fresh bread, before the sea dogs get it!"),
            Say.line(Say.EVENT, "Marine Blockade", "Marine ships close round the island \u00a77(12:00 left)"),
            Say.line(Say.BOSS, "The Kraken", "fallen, a mythical chest where it fell"),
            Say.line(Say.QUEST, "A Name on the Sea", "done \u00a77(150 XP, 3 emeralds)"),
            Say.line(Say.LEVEL, "Level 12", "1 skill point"),
            Say.line(Say.Look.BOUNTY, "Bounty 160,000,000", "now Super-Nova \u00a77(a seagull brings the poster)"),
            Say.line(Say.Look.HONOR, "Promoted", "Vice Admiral"),
            Say.line(Say.Look.LOVE, "Together", "Nell said yes"),
            Say.line(Say.Look.FAMILY, "Married", "Nell, for good"),
            Say.line(Say.Look.LOSS, "Nell", "gone, and dearly missed"),
            Say.line(Say.Look.CREW, "Straw Hats", "Nami joined"),
            Say.line(Say.Look.HAKI, "Conqueror's Haki", "awakened"),
            Say.line(Say.Look.FRUIT, "Pika Pika no Mi", "its power runs in this body \u00a77(Light)"),
            Say.line(Say.Look.TREASURE, "Magical Root", "it lay beside the fruit"),
            Say.line(Say.BLADE, "Enma 12", "Adept \u00a77(opens Dragon Twister)"),
            Say.line(Say.SEA, "Caravel", "moored 34 blocks north of the yard \u00a77(120, -48)\u00a7f, her bench and stove in the pack"),
            Say.line(Say.Look.TREASURE, "Ancient Cannon", "HexB1tDev found " + AncientGun.FROST.titled()),
            named(AncientGun.PLUTON), named(AncientGun.GAON), named(AncientGun.FROST),
            Glyph.CANDLE + " " + ChatName.before(0, "Red Tide", Faction.PIRATE, 0) + "\u00a7fNewbie was slain by a Kraken"};
        int wide = 330;
        BufferedImage out = new BufferedImage(wide, lines.length * 9 + 8, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setColor(new Color(0x6E8FA6));
        g.fillRect(0, 0, wide, out.getHeight());
        g.setColor(new Color(0, 0, 0, 128));
        g.fillRect(0, 4, 328, lines.length * 9);
        int longest = 0;
        for (int i = 0; i < lines.length; i++) {
            draw(out, lines[i], 4, 5 + i * 9, true);
            longest = Math.max(longest, draw(out, lines[i], 4, 5 + i * 9, false));
        }
        BufferedImage big = new BufferedImage(out.getWidth() * scale, out.getHeight() * scale, BufferedImage.TYPE_INT_RGB);
        big.createGraphics().drawImage(out, 0, 0, big.getWidth(), big.getHeight(), null);
        ImageIO.write(big, "png", new File(args[0]));
        System.out.println("the longest line is " + longest + " pixels");
    }
}
