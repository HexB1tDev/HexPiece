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
package com.hexhaki.piece.jewel;

import com.hexhaki.piece.armor.ClothDrape;
import com.hexhaki.piece.cosy.DuoProps.Paint;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A jewel as it is worn (pure): its faces worked out once, in the frame of the part it is on, kept, and laid each frame on that part as the
 * animation has it ({@link #lay}): through the very fold bendy-lib gives the skin under it (armor/ClothDrape.Way), so a necklace bends with a bent
 * chest, a bracelet turns with the forearm and not with the shoulder, and a crown goes with a head the whole upper body carries. A necklace on a
 * woman is made for where her chest is now: as it rises, falls and sways, the chain and the pendant lie on it all the while.
 */
public final class JewelMesh {
    /** Takes a face as it lies this frame: four corners and the way it looks (model pixels), its colour. */
    public interface Sink {
        void face(float[] at, float nx, float ny, float nz, int rgb);
    }

    /** How many are kept, and how finely a chest's place and the way an earring hangs are told apart (steps to a model pixel, steps to a whole turn's sine). */
    private static final int KEPT = 192;
    static final double CHEST_STEP = 24.0;
    static final double DOWN_STEP = 40.0;

    /** In a face's colour: it glows softly, as a pearl does, its shadow filled as if it looked partly {@link #UP}. */
    public static final int SOFT = 0x1000000;
    /** How much of a soft face looks up (against 1 of where it does look). */
    public static final double UP = 0.85;
    /** In a face's colour: it shines by itself, in the dark and out of the light alike. */
    public static final int LIT = 0x2000000;

    private record Key(Jewel jewel, Wear place, int a, int b, int c, int d, int e) {
    }

    private static final Map<Key, JewelMesh> MADE = new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Key, JewelMesh> eldest) {
            return this.size() > KEPT;
        }
    };

    /** Twelve numbers a face; its colour; whether the way it looks is with its corners' own turn or against it. */
    private float[] at = new float[12 * 128];
    private int[] rgb = new int[128];
    private boolean[] against = new boolean[128];
    private int faces;

    private JewelMesh() {
    }

    public int faces() {
        return this.faces;
    }

    private static synchronized JewelMesh made(Key key, java.util.function.Consumer<Paint> art) {
        JewelMesh kept = MADE.get(key);
        if (kept == null) {
            kept = new JewelMesh();
            art.accept(kept::take);
            MADE.put(key, kept);
        }
        return kept;
    }

    private static int step(double v, double steps) {
        return (int) Math.round(v * steps);
    }

    /** {@code jewel} about the neck, on {@code chest}. */
    public static JewelMesh neck(Jewel jewel, WornArt.Chest chest) {
        Key key = new Key(jewel, Wear.NECK, step(chest.over(), CHEST_STEP), step(chest.bust(), CHEST_STEP), step(chest.rise(), CHEST_STEP),
            step(chest.aside(), CHEST_STEP), step(chest.belly(), CHEST_STEP));
        return made(key, to -> WornArt.neck(to, jewel, new WornArt.Chest(key.a / CHEST_STEP, key.b / CHEST_STEP, key.c / CHEST_STEP, key.d / CHEST_STEP,
            key.e / CHEST_STEP)));
    }

    /** ... on the head, {@code over} it. */
    public static JewelMesh head(Jewel jewel, double over) {
        Key key = new Key(jewel, Wear.HEAD, step(over, CHEST_STEP), 0, 0, 0, 0);
        return made(key, to -> CrownArt.head(to, jewel, key.a / CHEST_STEP));
    }

    /** ... on the ears, {@code down} the way down in the head's frame. */
    public static JewelMesh ears(Jewel jewel, double[] down, double over) {
        double[] d = Smith.unit(down[0], down[1], down[2]);
        Key key = new Key(jewel, Wear.EARS, step(over, CHEST_STEP), step(d[0], DOWN_STEP), step(d[1], DOWN_STEP), step(d[2], DOWN_STEP), 0);
        return made(key, to -> CrownArt.ears(to, jewel, new double[] {key.b / DOWN_STEP, key.c / DOWN_STEP, key.d / DOWN_STEP}, key.a / CHEST_STEP));
    }

    /** ... on an arm ({@code place}: the wrist, or a hand for a ring), {@code right} the right one, {@code slim} three pixels wide. */
    public static JewelMesh arm(Jewel jewel, Wear place, boolean right, boolean slim) {
        Key key = new Key(jewel, place, right ? 1 : 0, slim ? 1 : 0, 0, 0, 0);
        double mid = (right ? -1.0 : 1.0) * (slim ? 0.5 : 1.0);
        double half = slim ? 1.5 : 2.0;
        return made(key, to -> {
            if (place == Wear.WRIST) {
                CrownArt.wrist(to, jewel, mid, half, right);
            } else {
                CrownArt.ring(to, jewel, mid, half, right);
            }
        });
    }

    private void take(int colour, double[] corners, double nx, double ny, double nz) {
        if (this.faces == this.rgb.length) {
            this.rgb = Arrays.copyOf(this.rgb, this.faces * 2);
            this.against = Arrays.copyOf(this.against, this.faces * 2);
            this.at = Arrays.copyOf(this.at, this.faces * 24);
        }
        int from = this.faces * 12;
        for (int i = 0; i < 12; i++) {
            this.at[from + i] = (float) (corners[i] / Smith.PX);
        }
        float[] n = new float[3];
        if (!turned(this.at, from, n)) {
            return; // (a face of no size)
        }
        this.against[this.faces] = n[0] * nx + n[1] * ny + n[2] * nz < 0.0;
        this.rgb[this.faces++] = colour;
    }

    /** The way the face at {@code i} of {@code p} is turned, by its corners; false: it has no size. */
    private static boolean turned(float[] p, int i, float[] n) {
        float ax = p[i + 6] - p[i];
        float ay = p[i + 7] - p[i + 1];
        float az = p[i + 8] - p[i + 2];
        float bx = p[i + 9] - p[i + 3];
        float by = p[i + 10] - p[i + 4];
        float bz = p[i + 11] - p[i + 5];
        float x = ay * bz - az * by;
        float y = az * bx - ax * bz;
        float z = ax * by - ay * bx;
        float l = (float) Math.sqrt(x * x + y * y + z * z);
        if (!(l > 1.0E-7F)) {
            return false;
        }
        n[0] = x / l;
        n[1] = y / l;
        n[2] = z / l;
        return true;
    }

    private static void give(float[] p, float x, float y, float z, int colour, Sink to) {
        if ((colour & LIT) != 0) {
            to.face(p, 0.0F, -1.0F, 0.0F, colour);
            return;
        }
        if ((colour & SOFT) != 0) {
            y -= (float) UP;
            float l = (float) Math.sqrt(x * x + y * y + z * z);
            to.face(p, x / l, y / l, z / l, colour);
            return;
        }
        to.face(p, x, y, z, colour);
    }

    /** Every face of it where {@code way} has the part it is on, each looking where it lies now. */
    public void lay(ClothDrape.Way way, Sink to) {
        float[] p = new float[12];
        float[] n = new float[3];
        for (int f = 0; f < this.faces; f++) {
            System.arraycopy(this.at, f * 12, p, 0, 12);
            for (int i = 0; i < 12; i += 3) {
                way.put(p, i);
            }
            if (turned(p, 0, n)) {
                float s = this.against[f] ? -1.0F : 1.0F;
                give(p, n[0] * s, n[1] * s, n[2] * s, this.rgb[f], to);
            }
        }
    }

    /** Moves a corner of a mesh in its part's own frame before that part is posed (model pixels). */
    public interface Move {
        void put(float[] p, int i);
    }

    /** What {@code art} paints, kept nowhere: for whoever keeps it (jewel/TroveArt). */
    static JewelMesh of(java.util.function.Consumer<Paint> art) {
        JewelMesh out = new JewelMesh();
        art.accept(out::take);
        return out;
    }

    /**
     * {@link #lay} for something that moves: every corner {@code k} (0 to 1) of the way to where {@code next} has it, then moved by {@code move} (null:
     * not). {@code next} is the same thing a moment later; one with other faces is not looked at.
     */
    public void lay(ClothDrape.Way way, Sink to, JewelMesh next, float k, Move move) {
        boolean same = next != null && next != this && next.faces == this.faces && k > 0.0F;
        float[] p = new float[12];
        float[] n = new float[3];
        for (int f = 0; f < this.faces; f++) {
            for (int i = 0; i < 12; i++) {
                float v = this.at[f * 12 + i];
                p[i] = same ? v + (next.at[f * 12 + i] - v) * k : v;
            }
            for (int i = 0; i < 12; i += 3) {
                if (move != null) {
                    move.put(p, i);
                }
                way.put(p, i);
            }
            if (turned(p, 0, n)) {
                float s = this.against[f] ? -1.0F : 1.0F;
                give(p, n[0] * s, n[1] * s, n[2] * s, this.rgb[f], to);
            }
        }
    }

    /** Every face of it as it was made, in its part's own frame (model pixels): for whoever poses that part in a way of their own. */
    public void plain(Sink to) {
        this.plain(to, null, 0.0F, null);
    }

    /** ... of something that moves, as {@link #lay(ClothDrape.Way, Sink, JewelMesh, float, Move)} has it. */
    void plain(Sink to, JewelMesh next, float k, Move move) {
        boolean same = next != null && next != this && next.faces == this.faces && k > 0.0F;
        float[] p = new float[12];
        float[] n = new float[3];
        for (int f = 0; f < this.faces; f++) {
            for (int i = 0; i < 12; i++) {
                float v = this.at[f * 12 + i];
                p[i] = same ? v + (next.at[f * 12 + i] - v) * k : v;
            }
            for (int i = 0; move != null && i < 12; i += 3) {
                move.put(p, i);
            }
            if (turned(p, 0, n)) {
                float s = this.against[f] ? -1.0F : 1.0F;
                give(p, n[0] * s, n[1] * s, n[2] * s, this.rgb[f], to);
            }
        }
    }
}
