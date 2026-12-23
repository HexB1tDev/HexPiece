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
import com.hexhaki.piece.npc.WarlordRules;
import com.hexhaki.piece.npc.WarlordWill;
import com.hexhaki.piece.ui.SpeechBubble;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * A warlord's speech bubble (ui/SpeechBubble) as the game draws it (client/npc/BubbleDraw: its rectangles, the text in Minecraft's
 * font: PosterShots' pixel glyphs), every line of theirs at the game's size seen up close, and the pop-in.
 * Usage: java -cp build/preview:build/classes BubblePreview out.png
 */
public class BubblePreview {
    public static void main(String[] args) throws Exception {
        int scale = 3;
        List<String> all = new ArrayList<>();
        if (args.length > 1 && args[1].equals("long")) {
            // 4.7.2: what the sea's people say out loud (talk lines and reactions: long ones wrap wider, at most 7 lines)
            all.add("Ha! A fresh one! No bounty yet? Don't worry, kid, the Marines will get round to you.");
            all.add("The King of the Pirates... I'm looking at the King of the Pirates!");
            all.add("ADMIRAL ON DECK! SALUTE!");
            all.add("Your poster's up on the board in the last port. Terrible drawing. Good number.");
            all.add("An Emperor of the Sea... is our town under their flag now?");
            all.add("Cut 'em down!");
            all.add("Welcome to the sea, rookie. Everyone starts with nothing. Even the Emperors did. Stick close to your crew and you'll live"
                + " long enough to earn a bounty, and maybe one day they'll print your face on every wall from here to the Grand Line.");
            all.add("THE FLEET ADMIRAL! Grandma! GRANDMA, COME LOOK!");
            all.add("Ow! Please, stop!");
        } else {
            for (WarlordRules.Who who : WarlordRules.Who.values()) {
                all.addAll(List.of(WarlordRules.hello(who)));
                all.addAll(List.of(WarlordRules.won(who)));
                all.addAll(List.of(WarlordWill.answers(who)));
                all.add(WarlordRules.fell(who));
                all.add(WarlordWill.broken(who));
            }
        }
        int cols = 3;
        int cw = 600;
        int ch = args.length > 1 && args[1].equals("long") ? 210 : 120;
        int rows = (all.size() + cols - 1) / cols + 1;
        BufferedImage img = new BufferedImage(cols * cw, rows * ch, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setPaint(new GradientPaint(0, 0, new Color(0x7FA6D8), 0, rows * ch, new Color(0x5E8A4E)));
        g.fillRect(0, 0, cols * cw, rows * ch);
        PosterShots.g2 = g;
        for (int i = 0; i < all.size(); i++) {
            draw(g, all.get(i), (i % cols) * cw + cw / 2, (i / cols) * ch + ch - 14, scale, 1.0F);
        }
        // the pop-in: ages 0..6 ticks
        int y = (rows - 1) * ch + ch - 14;
        for (int k = 0; k <= 6; k++) {
            draw(g, WarlordRules.hello(WarlordRules.Who.SOJIN)[0], 70 + k * 175, y, 2, SpeechBubble.pop(k));
        }
        ImageIO.write(img, "png", new File(args[0]));
        System.out.println(args[0]);
    }

    static void draw(Graphics2D g, String text, int cx, int tipY, int scale, float pop) {
        List<SpeechBubble.Rect> rects = new ArrayList<>();
        List<SpeechBubble.Line> lines = new ArrayList<>();
        SpeechBubble.shape(SpeechBubble.wrap(text), rects, lines);
        java.awt.geom.AffineTransform was = g.getTransform();
        g.translate(cx, tipY);
        g.scale(scale * pop, scale * pop);
        for (SpeechBubble.Rect r : rects) {
            PosterShots.fill(r.x0(), r.y0(), r.x1(), r.y1(), r.argb());
        }
        // the text: a real font fitted to each line's width in Minecraft's (the preview's pixel glyphs have no small letters)
        g.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.setColor(new Color(SpeechBubble.TEXT, true));
        for (SpeechBubble.Line l : lines) {
            java.awt.Font f = new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.BOLD, 9);
            float want = com.hexhaki.piece.wanted.PosterSheet.width(l.text());
            float got = (float) g.getFontMetrics(f).getStringBounds(l.text(), g).getWidth();
            g.setFont(f.deriveFont(java.awt.geom.AffineTransform.getScaleInstance(want / Math.max(1.0F, got), 0.92)));
            g.drawString(l.text(), l.x(), l.y() + 7.5F);
        }
        g.setTransform(was);
    }
}
