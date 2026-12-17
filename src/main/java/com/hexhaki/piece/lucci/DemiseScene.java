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

import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import java.io.IOException;
import java.io.InputStream;

/**
 * Heaven's Demise as HexB1tDev staged it: the scene's own groups (assets/hexhaki/lucci/demise.sry, baked by tools/lucci_bake.py from
 * input/neko_v4/Heavens-Demise-Scene.bbmodel) on the awakened form's rig and clock. hd_target is the foe's stand-in (its track is where
 * the server holds the one caught), hd_streak_0 to 17 the Sky Walk's strike streaks, hd_beam the beam fired
 * down and hd_shock_0 to 7 its shocks on the ground. Read on both sides: the server holds the foe on the track,
 * the client draws each group's effect where the clip puts it. Every place is model space at 1/16 of a block a pixel, drawn at
 * {@link LucciForm#SCALE}; the model's front is -z, its +x the user's right.
 */
public final class DemiseScene {
    public static final String FILE = "/assets/hexhaki/lucci/demise.sry";
    public static final String CLIP = "demise";
    public static final int STREAKS = 18;
    public static final int SHOCKS = 8;
    /** The stand-in's feet below its group's origin (pixels): its place at rest is the foe standing on the ground. */
    static final double FEET = 31.0 / 16.0;

    private static DragonModel model;
    private static boolean failed;
    /** {forward, up, side} of the foe's feet, a tick apart (blocks from the user's feet along its facing). */
    private static double[][] track;

    private DemiseScene() {
    }

    /** The scene's rig, read once from the mod's own jar (null if it could not be). */
    public static synchronized DragonModel model() {
        if (model == null && !failed) {
            try (InputStream in = DemiseScene.class.getResourceAsStream(FILE)) {
                if (in == null) {
                    throw new IOException(FILE + " is missing");
                }
                model = DragonModel.read(in);
            } catch (IOException | RuntimeException e) {
                failed = true;
            }
        }
        return model;
    }

    /** The scene posed {@code ticks} in (null if the scene could not be read). */
    public static DragonPose pose(DragonPose pose, double ticks) {
        DragonModel m = model();
        if (m == null || pose == null) {
            return null;
        }
        DragonModel.Clip clip = m.clips.get(CLIP);
        pose.rest();
        if (clip != null) {
            pose.clip(clip, (float) Math.max(0.0, ticks / 20.0), false, 1.0F);
        }
        pose.solve();
        return pose;
    }

    private static synchronized double[][] track() {
        if (track == null) {
            DragonModel m = model();
            int n = AwakenedRules.DEMISE_LENGTH + 1;
            double[][] out = new double[n][];
            if (m == null || m.bone("hd_target") < 0) {
                for (int t = 0; t < n; t++) {
                    out[t] = new double[] {AwakenedRules.STAND, 0.0, 0.0};
                }
            } else {
                DragonPose pose = new DragonPose(m);
                int b = m.bone("hd_target");
                float[] o = new float[3];
                for (int t = 0; t < n; t++) {
                    pose(pose, t);
                    pose.origin(b, o);
                    out[t] = new double[] {-o[2] * LucciForm.SCALE, Math.max(0.0, (o[1] - FEET) * LucciForm.SCALE), o[0] * LucciForm.SCALE};
                }
            }
            track = out;
        }
        return track;
    }

    /**
     * Where the one caught is held {@code tick} into Heaven's Demise: its feet {forward, up, to the right} (blocks) from the user's feet as
     * it stood when the dash ended, along the user's facing; the scene's hd_target, a tick at a time, joined in a straight line between.
     */
    public static double[] foe(double tick) {
        double[][] k = track();
        double t = Math.max(0.0, Math.min(k.length - 1, tick));
        int i = (int) Math.floor(t);
        int j = Math.min(k.length - 1, i + 1);
        double u = t - i;
        return new double[] {k[i][0] + (k[j][0] - k[i][0]) * u, k[i][1] + (k[j][1] - k[i][1]) * u, k[i][2] + (k[j][2] - k[i][2]) * u};
    }
}
