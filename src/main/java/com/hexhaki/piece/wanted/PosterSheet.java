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
package com.hexhaki.piece.wanted;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 4.5.2 (the owner: "When holding this item, it should basically be like a Minecraft map, but like with the player's wanted poster"):
 * the wanted poster as it is drawn on the held sheet (pure, previewed by tools/preview/PosterShots, drawn by client/PosterHand where
 * Minecraft draws a held map's), in the map's own units (0 to 128 across the map's inside). 4.6.2 (the owner, with a classic wanted
 * poster for reference: "the wanted poster should look like this, where the red rectagle is it should be the rank"): a tall sheet of
 * old paper: WANTED tall and heavy across its top, a wide photograph of the head and shoulders, DEAD OR ALIVE, the name in big
 * capitals, the berry sign and the bounty with a dash after it, and along the bottom the rank where the fine print stands and MARINE
 * on the right. Its text is Minecraft's own font: {@link #width} is that font's widths, so every line is fitted here.
 */
public final class PosterSheet {
    private PosterSheet() {
    }

    /** The paper's edges: the map's height, narrower (a poster stands taller than wide). */
    public static final float LEFT = 10.0F;
    public static final float RIGHT = 118.0F;
    public static final float LOW = -7.0F;
    public static final float HIGH = 135.0F;

    /** A filled rectangle. */
    public record Rect(float x0, float y0, float x1, float y1, int argb) {
    }

    /**
     * A line of Minecraft's font: its anchor {@code x} ({@code align} -1 its left edge, 0 its middle, 1 its right edge), its top
     * {@code y}, scaled {@code sx} across and {@code sy} up, heavy ({@code bold}: drawn twice, half a font pixel apart).
     */
    public record Text(String text, float x, float y, float sx, float sy, int argb, int align, boolean bold) {
        /** Its left edge (map units). */
        public float left() {
            float w = width(this.text) * this.sx;
            return this.align < 0 ? this.x : this.align == 0 ? this.x - w / 2.0F : this.x - w;
        }
    }

    /** A piece of the skin drawn on the photograph: where (map units) and from where (skin pixels, 0 to 64). */
    public record Skin(float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1) {
    }

    public record Sheet(List<Rect> rects, List<Skin> bust, List<Rect> noSkin, List<Text> texts) {
    }

    static final int PAPER = 0xFFE6D3A6;
    static final int PAPER_DARK = 0xFFD3BC8A;
    static final int INK = 0xFF2E2117;
    static final int PHOTO = 0xFFC9B48A;
    static final int PHOTO_DARK = 0xFFB59E73;
    static final int SHADOW = 0xFF4A3A2A;

    /** The photograph's frame and how big a skin pixel is on it. */
    static final float PX0 = 16.0F;
    static final float PX1 = 112.0F;
    static final float PY0 = 24.0F;
    static final float PY1 = 74.0F;
    static final float K = 4.2F;

    /**
     * Minecraft's own font's advance for {@code c} (font pixels: the glyph and the pixel after it): most glyphs 5 wide; i, !, comma,
     * full stop, colon 1; l 2; t, I 3; f, k 4; a space 3.
     */
    public static int advance(char c) {
        switch (c) {
            case 'i': case '!': case ',': case '.': case ':': case ';': case '|': case '\'':
                return 2;
            case 'l': case '`':
                return 3;
            case 't': case 'I': case '[': case ']': case ' ': case '(': case ')': case '"': case '*':
                return 4;
            case 'f': case 'k': case '<': case '>':
                return 5;
            case '@': case '~':
                return 7;
            default:
                return 6;
        }
    }

    /** A line's width in font pixels (the last glyph's trailing pixel left off). */
    public static float width(String text) {
        int w = 0;
        for (int i = 0; i < text.length(); i++) {
            w += advance(text.charAt(i));
        }
        return Math.max(0, w - 1);
    }

    /** The poster of {@code name} at {@code bounty} berries, {@code rank} their rank (slim: the skin's arms 3 wide). */
    public static Sheet of(String name, long bounty, String rank, boolean slim) {
        List<Rect> r = new ArrayList<>();
        r.add(new Rect(LEFT, LOW, RIGHT, HIGH, PAPER));
        // the paper darker toward its edges, a few old stains
        r.add(new Rect(LEFT, LOW, RIGHT, LOW + 3, PAPER_DARK));
        r.add(new Rect(LEFT, HIGH - 3, RIGHT, HIGH, PAPER_DARK));
        r.add(new Rect(LEFT, LOW, LEFT + 3, HIGH, PAPER_DARK));
        r.add(new Rect(RIGHT - 3, LOW, RIGHT, HIGH, PAPER_DARK));
        // the photograph: a dark rule round it, its background darker at its foot
        r.add(new Rect(PX0 - 1, PY0 - 1, PX1 + 1, PY1 + 1, INK));
        r.add(new Rect(PX0, PY0, PX1, PY1, PHOTO));
        r.add(new Rect(PX0, PY0 + (PY1 - PY0) * 0.6F, PX1, PY1, PHOTO_DARK));
        // the bust: the head (and its hat), the top of the body and the arms (and their outer layers), as far down as the frame
        List<Skin> bust = new ArrayList<>();
        float headX = 64.0F - 4.0F * K;
        float headY = PY0 + 3.5F;
        float neck = headY + 8.0F * K;
        float rows = Math.min(12.0F, (PY1 - neck) / K);
        float arm = slim ? 3.0F : 4.0F;
        bust.add(new Skin(headX, headY, headX + 8 * K, neck, 8, 8, 16, 16));
        bust.add(new Skin(headX, neck, headX + 8 * K, PY1, 20, 20, 28, 20 + rows));
        bust.add(new Skin(headX - arm * K, neck, headX, PY1, 44, 20, 44 + arm, 20 + rows));
        bust.add(new Skin(headX + 8 * K, neck, headX + (8 + arm) * K, PY1, 36, 52, 36 + arm, 52 + rows));
        bust.add(new Skin(headX, headY, headX + 8 * K, neck, 40, 8, 48, 16));
        bust.add(new Skin(headX, neck, headX + 8 * K, PY1, 20, 36, 28, 36 + rows));
        bust.add(new Skin(headX - arm * K, neck, headX, PY1, 44, 36, 44 + arm, 36 + rows));
        bust.add(new Skin(headX + 8 * K, neck, headX + (8 + arm) * K, PY1, 52, 52, 52 + arm, 52 + rows));
        // no skin known: a dark figure, head and shoulders
        List<Rect> none = new ArrayList<>();
        none.add(new Rect(headX, headY, headX + 8 * K, neck, SHADOW));
        none.add(new Rect(headX - arm * K, neck, headX + (8 + arm) * K, PY1, SHADOW));
        List<Text> t = new ArrayList<>();
        float inner = RIGHT - LEFT - 10.0F;
        // WANTED: tall and heavy, the sheet's width
        t.add(new Text("WANTED", 64.0F, -3.0F, inner / width("WANTED"), 3.5F, INK, 0, true));
        // DEAD OR ALIVE
        t.add(new Text("DEAD OR ALIVE", 64.0F, 77.5F, (inner - 6.0F) / width("DEAD OR ALIVE"), 1.45F, INK, 0, true));
        // the name: big capitals, as wide as it may be
        String shown = name == null ? "" : name.toUpperCase(Locale.ROOT);
        float nsx = Math.min(2.3F, (inner - 4.0F) / Math.max(1.0F, width(shown)));
        t.add(new Text(shown, 64.0F, 89.5F, nsx, 2.0F, INK, 0, true));
        // the bounty: the berry sign (a B crossed by two strokes) and the figure with a dash after it
        String figure = com.hexhaki.piece.PieceRules.berries(bounty) + "-";
        float bsy = 1.45F;
        float fw = width(figure);
        float bsx = Math.min(1.35F, (inner - 12.0F) / Math.max(1.0F, fw + 7.0F));
        float total = (width("B") + 3.0F + fw) * bsx;
        float bx = 64.0F - total / 2.0F;
        float by = 106.5F;
        t.add(new Text("B", bx, by, bsx, bsy, INK, -1, true));
        r.add(new Rect(bx + 1.5F * bsx, by - 1.6F * bsy, bx + 2.0F * bsx, by + 8.6F * bsy, INK));
        r.add(new Rect(bx + 3.0F * bsx, by - 1.6F * bsy, bx + 3.5F * bsx, by + 8.6F * bsy, INK));
        t.add(new Text(figure, bx + (width("B") + 3.0F) * bsx, by, bsx, bsy, INK, -1, false));
        // along the bottom: the rank where the fine print stands (one line, or two), MARINE on the right
        float marineSx = 1.4F;
        float marineLeft = RIGHT - 6.0F - width("MARINE") * marineSx;
        String up = rank == null ? "" : rank.toUpperCase(Locale.ROOT);
        float room = marineLeft - (LEFT + 5.0F) - 3.0F;
        float ry = 121.0F;
        if (width(up) * 0.7F <= room) {
            t.add(new Text(up, LEFT + 5.0F, ry + 3.5F, Math.min(0.9F, room / Math.max(1.0F, width(up))), 0.9F, INK, -1, false));
        } else {
            int cut = up.lastIndexOf(' ', up.length() / 2 + 2);
            if (cut < 0) {
                cut = up.indexOf(' ');
            }
            String a = cut < 0 ? up : up.substring(0, cut);
            String b = cut < 0 ? "" : up.substring(cut + 1);
            float sx = Math.min(0.8F, room / Math.max(1.0F, Math.max(width(a), width(b))));
            t.add(new Text(a, LEFT + 5.0F, ry, sx, 0.8F, INK, -1, false));
            t.add(new Text(b, LEFT + 5.0F, ry + 6.5F, sx, 0.8F, INK, -1, false));
        }
        t.add(new Text("MARINE", RIGHT - 6.0F, 119.5F, marineSx, 1.65F, INK, 1, true));
        return new Sheet(r, bust, none, t);
    }
}
