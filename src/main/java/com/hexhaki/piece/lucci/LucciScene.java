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
package com.hexhaki.piece.lucci;

import com.hexhaki.piece.Shelf;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import java.util.HashMap;
import java.util.Map;

/**
 * Where the leopard's hands and feet are in its forms' own clips, read off the baked models on both sides: what it seizes is held in its
 * paws, what it runs through hangs on its fingers and what its foot throws leaves from the foot, wherever the clip has them. Every place is
 * {forward, up, right} in blocks from the feet, along the body's facing (model space is 1/16 of a block a pixel with its front at -z and
 * its +x the body's right).
 */
public final class LucciScene {
    public static final String HYBRID = "/assets/hexhaki/lucci/hybrid.sry";
    public static final String AWAKENED = "/assets/hexhaki/lucci/awakened.sry";
    public static final String HAND_L = "hand_l";
    public static final String HAND_R = "hand_r";
    public static final String FOOT_L = "foot_l";
    public static final String FOOT_R = "foot_r";

    private static final Map<Boolean, Shelf<DragonModel>> MODELS = Map.of(false, new Shelf<>(HYBRID, DragonModel::read), true,
        new Shelf<>(AWAKENED, DragonModel::read));
    /** {forward, up, right} a tick at a time, by form, clip and bone. */
    private static final Map<String, double[][]> TRACKS = new HashMap<>();
    /** The clips whose hands or feet the moves ask for: laid ahead of the first form. */
    private static final int[] HYBRID_CLIPS = {LucciForm.POUNCE_GRAB_SLAM, LucciForm.KICK_BARRAGE, LucciForm.RANKYAKU_KICK, LucciForm.ROKUOGAN,
        LucciForm.FINGER_R};
    private static final int[] AWAKENED_CLIPS = {LucciForm.M1_1, LucciForm.M1_1 + 1, LucciForm.M1_1 + 2, LucciForm.M1_1 + 3, LucciForm.M1_5,
        LucciForm.X_HOLD, LucciForm.X_RELEASE, LucciForm.RANKYAKU_KICK, LucciForm.INFINITY};
    private static volatile boolean asked;

    private LucciScene() {
    }

    /** A form's model on its shelf: the one the clients draw too. */
    public static Shelf<DragonModel> shelf(boolean awakened) {
        return MODELS.get(awakened);
    }

    /** A form's model (null if it could not be read). */
    public static DragonModel model(boolean awakened) {
        return shelf(awakened).get();
    }

    /** Both models read and the moves' tracks laid ahead of the first form ({@link Shelf}): asked for as long as somebody has the fruit. */
    public static void ahead() {
        if (asked) {
            return;
        }
        asked = true;
        Shelf.later(() -> lay(false, HYBRID_CLIPS));
        Shelf.later(() -> lay(true, AWAKENED_CLIPS));
    }

    private static void lay(boolean awakened, int[] clips) {
        for (int clip : clips) {
            for (String bone : new String[] {HAND_L, HAND_R, FOOT_L, FOOT_R}) {
                track(awakened, clip, bone);
            }
        }
    }

    /** {@code bone} {@code ticks} into {@code clip} ({@link LucciForm#CLIPS}; looped if {@code loop}). */
    public static double[] bone(boolean awakened, int clip, String bone, double ticks, boolean loop) {
        double[][] k = track(awakened, clip, bone);
        double t = loop && k.length > 1 ? ticks % (k.length - 1) : ticks;
        t = Math.max(0.0, Math.min(k.length - 1, t));
        int i = (int) Math.floor(t);
        int j = Math.min(k.length - 1, i + 1);
        double u = t - i;
        return new double[] {k[i][0] + (k[j][0] - k[i][0]) * u, k[i][1] + (k[j][1] - k[i][1]) * u, k[i][2] + (k[j][2] - k[i][2]) * u};
    }

    /** Between both hands: where one seized in them is. */
    public static double[] grip(boolean awakened, int clip, double ticks) {
        double[] l = bone(awakened, clip, HAND_L, ticks, false);
        double[] r = bone(awakened, clip, HAND_R, ticks, false);
        return new double[] {(l[0] + r[0]) * 0.5, (l[1] + r[1]) * 0.5, (l[2] + r[2]) * 0.5};
    }

    /** The striking hand: the one further out ahead of the two. */
    public static double[] fist(boolean awakened, int clip, double ticks, boolean loop) {
        double[] l = bone(awakened, clip, HAND_L, ticks, loop);
        double[] r = bone(awakened, clip, HAND_R, ticks, loop);
        return l[0] >= r[0] ? l : r;
    }

    /** The kicking foot: the higher one of the two. */
    public static double[] foot(boolean awakened, int clip, double ticks) {
        double[] l = bone(awakened, clip, FOOT_L, ticks, false);
        double[] r = bone(awakened, clip, FOOT_R, ticks, false);
        return l[1] >= r[1] ? l : r;
    }

    private static double[] rest(boolean awakened, String bone) {
        double side = bone.endsWith("r") ? 0.6 : -0.6;
        return bone.startsWith("foot") ? new double[] {0.6, 0.8, side * 0.5} : new double[] {1.3, awakened ? 2.4 : 1.6, side};
    }

    private static synchronized double[][] track(boolean awakened, int clip, String bone) {
        String key = (awakened ? "a" : "h") + clip + bone;
        double[][] k = TRACKS.get(key);
        if (k != null) {
            return k;
        }
        DragonModel m = model(awakened);
        String name = clip >= 0 && clip < LucciForm.CLIPS.length ? LucciForm.CLIPS[clip] : null;
        DragonModel.Clip c = m == null || name == null ? null : m.clips.get(name);
        int b = m == null ? -1 : m.bone(bone);
        if (c == null || b < 0) {
            k = new double[][] {rest(awakened, bone)};
        } else {
            int n = (int) Math.ceil(c.seconds() * 20.0) + 1;
            k = new double[n][];
            DragonPose pose = new DragonPose(m);
            float[] o = new float[3];
            for (int t = 0; t < n; t++) {
                pose.rest();
                pose.clip(c, Math.min(c.seconds(), t / 20.0F), false, 1.0F);
                pose.solve();
                pose.origin(b, o);
                k[t] = new double[] {-o[2] * LucciForm.SCALE, o[1] * LucciForm.SCALE, o[0] * LucciForm.SCALE};
            }
        }
        TRACKS.put(key, k);
        return k;
    }
}
