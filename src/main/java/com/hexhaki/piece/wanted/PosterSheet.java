package com.hexhaki.piece.wanted;

import java.util.ArrayList;
import java.util.List;

/**
 * 4.5.2 (the owner: "When holding this item, it should basically be like a Minecraft map, but like with the player's wanted poster"):
 * the wanted poster as it is drawn on the held sheet (pure, previewed by tools/preview/UiPreview "poster", drawn by client/PosterHand
 * where Minecraft draws a held map's), in the map's own units: a square from -7 to 135 (the map's paper), 0 to 128 inside. Old paper
 * with a dark frame, WANTED across the top, the face in a frame, DEAD OR ALIVE, the name, the bounty in berries, a Marine stamp.
 */
public final class PosterSheet {
    private PosterSheet() {
    }

    /** The paper's edges (the map's). */
    public static final float LOW = -7.0F;
    public static final float HIGH = 135.0F;

    /** A filled rectangle. */
    public record Rect(float x0, float y0, float x1, float y1, int argb) {
    }

    /** A line of text centred on {@code cx}, its top at {@code y}, {@code scale} times the font's size. */
    public record Text(String text, float cx, float y, float scale, int argb) {
    }

    /** Where the face goes (the head's front from the skin, its hat over it): its top left and side. */
    public record Face(float x, float y, float size) {
    }

    public record Sheet(List<Rect> rects, Face face, List<Text> texts) {
    }

    static final int PAPER = 0xFFE8D7AE;
    static final int PAPER_DARK = 0xFFD5BE8C;
    static final int EDGE = 0xFF8A6A3C;
    static final int INK = 0xFF35261A;
    static final int PHOTO = 0xFFBFA77A;
    static final int RED = 0xFFA32A22;

    /** The poster of {@code name} at {@code bounty} berries. */
    public static Sheet of(String name, long bounty) {
        List<Rect> r = new ArrayList<>();
        r.add(new Rect(LOW, LOW, HIGH, HIGH, PAPER));
        // the paper darker toward its edges
        r.add(new Rect(LOW, LOW, HIGH, LOW + 5, PAPER_DARK));
        r.add(new Rect(LOW, HIGH - 5, HIGH, HIGH, PAPER_DARK));
        r.add(new Rect(LOW, LOW, LOW + 5, HIGH, PAPER_DARK));
        r.add(new Rect(HIGH - 5, LOW, HIGH, HIGH, PAPER_DARK));
        // the printed frame
        r.add(new Rect(-1, -1, 129, 1, EDGE));
        r.add(new Rect(-1, 127, 129, 129, EDGE));
        r.add(new Rect(-1, -1, 1, 129, EDGE));
        r.add(new Rect(127, -1, 129, 129, EDGE));
        // the picture's frame
        r.add(new Rect(36, 25, 92, 79, EDGE));
        r.add(new Rect(38, 27, 90, 77, PHOTO));
        Face face = new Face(44, 29, 40);
        List<Text> t = new ArrayList<>();
        t.add(new Text("WANTED", 64, 4, 2.6F, INK));
        t.add(new Text("DEAD OR ALIVE", 64, 82, 1.0F, INK));
        t.add(new Text(name, 64, 93, name.length() > 12 ? 1.0F : 1.35F, INK));
        t.add(new Text(com.hexhaki.piece.PieceRules.berries(bounty), 64, 107, 1.35F, INK));
        t.add(new Text("BERRIES", 64, 120, 0.6F, INK));
        t.add(new Text("MARINE", 112, 121, 0.5F, RED));
        return new Sheet(r, face, t);
    }
}
