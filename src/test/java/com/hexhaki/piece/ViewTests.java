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
package com.hexhaki.piece;

import com.hexhaki.piece.dragon.DragonForm;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.dragon.DragonSight;
import com.hexhaki.piece.soru.MaserRules;
import com.hexhaki.piece.soru.SoruRules;
import com.hexhaki.piece.style.SoulView;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The views made to aim by: the dragon's (dragon/DragonSight: nothing of its own body near the crosshair in any pose, the same line for the
 * camera, the reticle, the fire and the bite) and the Soru fruit's (style/SoulView: every move in the third person, the homies and the
 * player clear of the reticle in every frame, one's own eyes given back after).
 */
public final class ViewTests {
    private ViewTests() {
    }

    public static void main(String[] args) throws Exception {
        clear();
        through();
        steady();
        souls();
        frames();
        wired();
        Check.done("ViewTests");
    }

    private static double[] look(double yaw, double pitch) {
        double y = Math.toRadians(yaw);
        double p = Math.toRadians(pitch);
        return new double[] {-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p)};
    }

    /** The angle (degrees) at ({@code x, y, z}) between {@code way} (a unit) and the point {@code p}. */
    private static double off(double x, double y, double z, double[] way, double px, double py, double pz) {
        double dx = px - x;
        double dy = py - y;
        double dz = pz - z;
        double on = dx * way[0] + dy * way[1] + dz * way[2];
        double all = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, on / Math.max(1.0E-9, all)))));
    }

    /** The dragon hovering, half and fully flying, banked, turning, its mouth shut and open, looking every way: the crosshair clear of it. */
    static void clear() throws Exception {
        DragonModel model;
        try (InputStream in = ViewTests.class.getResourceAsStream("/assets/hexhaki/dragon/seiryu.sry")) {
            model = DragonModel.read(in);
        }
        DragonForm.Shape shape = new DragonForm.Shape(model);
        double worst = 180.0;
        String where = "";
        for (int f = 0; f < 3; f++) {
            float flight = f * 0.5F;
            for (double pitch : new double[] {-60, -10, 0, 15, 30, 45, 60, 80}) {
                double[] look = look(0.0, pitch);
                double[] at = new double[6];
                DragonSight.place(look[0], look[1], look[2], 0.0, at);
                double cx = at[0] + at[3];
                double cy = at[1] + at[4];
                double cz = at[2] + at[5];
                for (int k = 0; k < 6; k++) {
                    DragonPose pose = new DragonPose(model);
                    float[] anchor = new float[3];
                    float seconds = 1.0F + k * 0.7F;
                    DragonForm.pose(model, shape, pose, DragonForm.DRAGON, seconds, seconds, flight, seconds, k % 2, -1.0F, anchor);
                    float[] m = new float[12];
                    float bank = k % 3 == 1 ? 25.0F * flight : k % 3 == 2 ? -25.0F * flight : 0.0F;
                    DragonForm.placement(anchor, new float[3], 1.0F, k % 3 * 12.0F - 12.0F, (float) pitch * 0.85F * flight, bank, m);
                    if (f == 0) {
                        m[7] += DragonForm.lift(pose, m, 1.0F, (x, z) -> 0.0F);
                    }
                    for (DragonModel.Part part : model.parts) {
                        float[] pos = new float[part.vertices() * 3];
                        pose.skin(part, pos, new float[pos.length]);
                        for (int q = 0; q + 3 < part.quads.length; q += 4) {
                            double[] p = new double[3];
                            for (int c = 0; c < 4; c++) {
                                for (int a = 0; a < 3; a++) {
                                    p[a] += pos[part.quads[q + c] * 3 + a] * 0.25;
                                }
                            }
                            for (int c = -1; c < 4; c++) { // each face's middle and its corners
                                double x = c < 0 ? p[0] : pos[part.quads[q + c] * 3];
                                double y = c < 0 ? p[1] : pos[part.quads[q + c] * 3 + 1];
                                double z = c < 0 ? p[2] : pos[part.quads[q + c] * 3 + 2];
                                double away = off(cx, cy, cz, look, m[0] * x + m[1] * y + m[2] * z + m[3], m[4] * x + m[5] * y + m[6] * z + m[7],
                                    m[8] * x + m[9] * y + m[10] * z + m[11]);
                                if (away < worst) {
                                    worst = away;
                                    where = "flight " + flight + ", looking down " + pitch;
                                }
                            }
                        }
                    }
                }
            }
        }
        Check.that(worst > 6.0, "the dragon: no part of it within 6 degrees of its own crosshair (" + Math.round(worst * 10) / 10.0 + " at " + where + ")");
    }

    /** What still crosses the crosshair is drawn see-through, what does not is whole. */
    static void through() {
        float[] none = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0};
        int[] face = {0, 1, 2, 3};
        float[] mid = {-1, -1, -20, 1, -1, -20, 1, 1, -20, -1, 1, -20};
        float[] aside = {11, -1, -20, 13, -1, -20, 13, 1, -20, 11, 1, -20};
        float[] close = {2, -1, -2, 3, -1, -2, 3, 1, -2, 2, 1, -2};
        float[] behind = {-1, -1, 20, 1, -1, 20, 1, 1, 20, -1, 1, 20};
        Check.that(DragonSight.shown(mid, face, none) < 0.2F, "the dragon: a part over the crosshair is see-through");
        Check.that(DragonSight.shown(aside, face, none) == 1.0F, "the dragon: a part well aside of it is whole");
        Check.that(DragonSight.shown(close, face, none) < 0.2F, "the dragon: a part right before the eye is see-through");
        Check.that(DragonSight.shown(behind, face, none) == 1.0F, "the dragon: a part behind the eye is left alone");
        float last = 0.0F;
        for (int k = 0; k <= 60; k++) {
            float[] p = mid.clone();
            for (int c = 0; c < 12; c += 3) {
                p[c] += k * 0.1F;
            }
            float now = DragonSight.shown(p, face, none);
            Check.that(now >= last - 1.0E-4F && now - last < 0.2F, "the dragon: it fades in with the distance, no step (" + k + ")");
            last = now;
        }
    }

    /** The dragon's sight never jumps as the look goes round, and its line runs along the look at every pitch and yaw. */
    static void steady() {
        for (int yaw = 0; yaw < 360; yaw += 45) {
            double[] last = null;
            for (double pitch = -90.0; pitch <= 90.0; pitch += 0.5) {
                double[] look = look(yaw, pitch);
                double[] at = new double[6];
                DragonSight.place(look[0], look[1], look[2], yaw, at);
                double[] cam = {at[0] + at[3], at[1] + at[4], at[2] + at[5]};
                if (last != null) {
                    double step = Math.sqrt(Math.pow(cam[0] - last[0], 2) + Math.pow(cam[1] - last[1], 2) + Math.pow(cam[2] - last[2], 2));
                    Check.that(step < 0.5, "the dragon: its camera never jumps (" + step + " at " + pitch + ")");
                }
                last = cam;
                if (pitch >= 0.0) {
                    Check.that(off(0, 0, 0, look, -at[3], -at[4], -at[5]) < 0.01, "the dragon: the camera is straight behind the sight, along the look");
                }
            }
        }
    }

    /** Maser Cannon is seen from behind for as long as it lasts, as Napoleon's blade always is ({@link #wired}); every other move of the homies, and the ride, through one's own eyes. */
    static void souls() throws Exception {
        for (int t = 0; t < com.hexhaki.piece.soru.MaserRules.BACK; t++) {
            Check.that(SoulView.behind("soru_maser", t), "Maser Cannon is seen in the third person " + t + " ticks in");
        }
        Check.that(!SoulView.behind("soru_maser", com.hexhaki.piece.soru.MaserRules.END), "Maser Cannon gives the view back once it is over");
        for (String clip : new String[] {"soru_beam", "soru_point", "soru_grab", "soru_pull", "soru_heaven", "soru_blitz", "soru_ikoku", "soru_napoleon", "soru_napoleon_back", "gura_tap", null}) {
            for (int t = 0; t < 400; t += 3) {
                Check.that(!SoulView.behind(clip, t), clip + " is seen through one's own eyes");
            }
        }
        Check.that(SoulView.of("soru_maser", 10, 0, true).back() >= SoulView.RIDE.back(), "a move made on Zeus's back is seen from as far as he needs");
    }

    /** In every frame, whatever is aimed at and however near: neither homie, nor the player, over the reticle. */
    static void frames() {
        String[] clips = {null, "soru_beam", "soru_heaven", "soru_ikoku", "soru_maser", "soru_pull", "ride"};
        for (String clip : clips) {
            boolean ride = "ride".equals(clip);
            double worst = 180.0;
            String where = "";
            for (double pitch = -50.0; pitch <= 70.0; pitch += 5.0) {
                double[] look = look(0.0, pitch);
                double[] cam = new double[5];
                SoulView.place(look[0], look[1], look[2], 0.0, SoulView.of(clip, 5, pitch, ride), cam);
                double[][] solid = new double[3][4]; // Prometheus, Zeus, the player's head: where, how big
                double[] at = new double[3];
                for (int k = 0; k < 2; k++) {
                    boolean sun = k == 0;
                    double size = (sun ? 1.9 * SoruRules.PROMETHEUS_SCALE : 2.4 * SoruRules.ZEUS_SCALE);
                    SoruRules.anchor(0, -1.62, 0, 0, sun, 0.0, at);
                    if (sun && "soru_beam".equals(clip)) {
                        SoruRules.beamHome(0, 0, 0, 0, pitch, at);
                        size *= SoruRules.ENRAGED_GROWTH;
                    } else if (sun && "soru_heaven".equals(clip)) {
                        SoruRules.heavenHome(0, 0, 0, 0, at);
                        size *= SoruRules.HEAVEN_GROWTH;
                    } else if ("soru_maser".equals(clip)) {
                        MaserRules.homie(0, 0, 0, 0, sun, 40, at);
                        size *= SoruRules.ENRAGED_GROWTH * MaserRules.DRAWN;
                    } else if (ride && !sun) {
                        at = new double[] {0, -1.62 - SoruRules.rideDrop(1), 0};
                        size *= SoruRules.RIDE_GROWTH;
                    }
                    solid[k] = new double[] {at[0], at[1], at[2], size};
                }
                solid[2] = new double[] {0, 0, 0, 0.32};
                for (double far : new double[] {3, 5, 8, 12, 20, 40, 64}) {
                    double[] to = {look[0] * far - cam[0], look[1] * far - cam[1], look[2] * far - cam[2]};
                    double l = Math.sqrt(to[0] * to[0] + to[1] * to[1] + to[2] * to[2]);
                    double[] way = {to[0] / l, to[1] / l, to[2] / l};
                    for (int k = 0; k < 3; k++) {
                        double d = Math.sqrt(Math.pow(solid[k][0] - cam[0], 2) + Math.pow(solid[k][1] - cam[1], 2) + Math.pow(solid[k][2] - cam[2], 2));
                        if (d > l + solid[k][3] || ride && k == 1 && far < 8 && pitch > 40.0) {
                            continue; // behind what is aimed at; or Zeus himself, right under the feet
                        }
                        if ("soru_maser".equals(clip) && far < 12) {
                            continue; // both by the blade: a foe that near is seen between them
                        }
                        double clear = off(cam[0], cam[1], cam[2], way, solid[k][0], solid[k][1], solid[k][2]) - Math.toDegrees(Math.asin(Math.min(1.0, solid[k][3] / d)));
                        if (clear < worst) {
                            worst = clear;
                            where = (k == 0 ? "Prometheus" : k == 1 ? "Zeus" : "the player") + ", looking down " + pitch + " at " + far;
                        }
                    }
                    // and what is aimed at is in the view, near its middle
                    double[] view = look(cam[3], pitch + cam[4]);
                    double shown = Math.toDegrees(Math.acos(Math.min(1.0, view[0] * way[0] + view[1] * way[1] + view[2] * way[2])));
                    Check.that(shown < (far < 8 ? 22.0 : 9.0), clip + ": what is aimed at " + far + " off lies near the middle of the view (" + shown + ")");
                }
            }
            Check.that(worst > 1.5, "the Soru fruit, " + clip + ": the reticle is clear of both homies and of the player (" + Math.round(worst * 10) / 10.0
                + " degrees, " + where + ")");
        }
    }

    /** The camera, the reticle, the fire and the server all ask the same line; the Soru fruit's view is the camera's and the reticle's. */
    static void wired() throws Exception {
        String main = "src/main/java/com/hexhaki/piece/";
        for (String user : new String[] {"client/dragon/DragonCamera.java", "client/FormAim.java", "client/dragon/UoFx.java", "server/UoMoves.java"}) {
            Check.that(Files.readString(Path.of(main + user)).contains("DragonSight.line("), user + " aims along the dragon's one line");
        }
        String camera = Files.readString(Path.of(main + "client/sword/SwordCamera.java"));
        Check.that(camera.contains("SoulCamera.wanted(player)") && camera.contains("SoulCamera.frame(player)"), "the Soru fruit's view is the camera's");
        // Napoleon: from behind for as long as he is a sword in the hand, on his way into it and out of it, and through Ikoku Sovereignty
        String souls = Files.readString(Path.of(main + "client/SoulCamera.java"));
        Check.that(souls.contains("NapoleonItem.form(held) != NapoleonRules.HAT || IkokuFx.ghost(") && souls.contains("return blade(player) ? SoulView.BLADE : null;")
            && souls.substring(souls.indexOf("static boolean wanted(")).indexOf("if (blade(player))") < souls.substring(souls.indexOf("static boolean wanted(")).indexOf("homies(player)"),
            "Napoleon's blade turns the view to the one from behind, homies or none");
        Check.that(camera.contains("BodyLock.fallen() || mine && com.hexhaki.piece.client.BodyLock.elsewhere()"),
            "knocked down or in a scene, the view is left to them until they give it back");
        Check.that(Files.readString(Path.of(main + "client/FormAim.java")).contains("SwordCamera.soul()"), "its reticle is the forms'");
    }
}
