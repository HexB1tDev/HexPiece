import com.hexhaki.piece.npc.ShanksRules;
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
 * 4.6.9: Shanks's speech bubble (ui/SpeechBubble) as the game draws it (client/npc/BubbleDraw: its rectangles, the text in Minecraft's
 * font: PosterShots' pixel glyphs), every line of his at the game's size seen up close, and the pop-in, to judge it.
 * Usage: java -cp build/preview:build/classes BubblePreview out.png
 */
public class BubblePreview {
    public static void main(String[] args) throws Exception {
        int scale = 3;
        List<String> all = new ArrayList<>();
        for (String[] set : ShanksRules.LINES) {
            for (String l : set) {
                all.add(l);
            }
        }
        int cols = 3;
        int cw = 420;
        int ch = 120;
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
            draw(g, ShanksRules.THREATENED[0], 70 + k * 175, y, 2, SpeechBubble.pop(k));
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
