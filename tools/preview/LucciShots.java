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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.lucci.AwakenedArt;
import com.hexhaki.piece.lucci.AwakenedRules;
import com.hexhaki.piece.lucci.DemiseArt;
import com.hexhaki.piece.lucci.DemiseScene;
import com.hexhaki.piece.lucci.FangArt;
import com.hexhaki.piece.lucci.LucciForm;
import com.hexhaki.piece.lucci.LucciRules;

/**
 * The Neko Neko no Mi's art in LucciPreview's shots (lucci/FangArt, the very quads client/lucci/LucciFx draws), the form at the origin
 * facing +z: {@code |fang:age:width[:tilt][:d][:h]} a blade of air in flight (d the awakened form's black flame, h Armament), {@code
 * |cone:age[:d]} Rokuogan's shockwave from the fists, {@code |burst:age} Black Mane Breaker's, {@code |after:age} a slip's afterimage,
 * {@code |halo} the black flame ribbon round the awakened head (sized as the game sizes it), {@code |stomp:age} Tekkai Breaker's dust, {@code |ring:age} a
 * blow's ring of shock.
 */
public final class LucciShots {
    private LucciShots() {
    }

    /** The striking hand of Six Styles' {@code step} as its blow lands (placed, blocks). */
    static double[] hand(int step) {
        String[] clips = {"m1_1_rising_r", "m1_2_cross_l", "m1_3_sweep_r", "m1_4_falling_l", "m1_5_launcher"};
        double[] h = at(clips[step], AwakenedRules.SIX_AT[step] / 20.0F, step % 2 == 0 ? "hand_r" : "hand_l");
        return h;
    }

    /** A bone of the awakened form at {@code seconds} into {@code clip} (placed, blocks); the preview's pose is left at it. */
    static double[] at(String clip, float seconds, String bone) {
        LucciPreview.lastPose = LucciPreview.posed("awakened", clip, Math.max(0.0F, seconds));
        LucciPreview.lastModel = LucciPreview.MODELS.get("awakened");
        return LucciPreview.bone(bone);
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move, float seconds) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        double age = move.length > 1 ? Double.parseDouble(move[1]) : 2;
        boolean dark = java.util.Arrays.asList(move).contains("d");
        boolean haki = java.util.Arrays.asList(move).contains("h");
        switch (move[0]) {
            case "fang" -> {
                double width = move.length > 2 ? Double.parseDouble(move[2]) : LucciRules.RANKYAKU_WIDTH;
                double tilt = move.length > 3 && !move[3].equals("d") && !move[3].equals("h") ? Math.toRadians(Double.parseDouble(move[3])) : 0.0;
                double z = 1.2 + LucciRules.BLADE_SPEED * age;
                FangArt.fang(sink, -ex, 1.5 - ey, z - ez, 0, 0, 1, -Math.cos(tilt), Math.sin(tilt), 0, width, age, 0.0, haki, dark,
                    width >= LucciRules.RAKE_WIDTH, 5);
            }
            case "cone" -> FangArt.king(sink, -ex, 1.9 - ey, 1.0 - ez, 0, 0, 1, LucciRules.ROKU_REACH, LucciRules.ROKU_HALF, age, dark, 6);
            case "after" -> FangArt.slip(sink, -1.6 - ex, -ey, -ez, dark ? LucciRules.AWAKENED_HEIGHT : 2.6, 1, 0, age,
                dark ? FangArt.VIOLET : FangArt.STEEL, 8);
            case "pierce" -> FangArt.pierce(sink, -ex, 1.4 - ey, 2.2 - ez, 0, 0, 1, move.length > 2 ? Double.parseDouble(move[2]) : 1.0, age,
                dark ? FangArt.VIOLET : FangArt.AMBER, 11);
            case "rend" -> FangArt.rend(sink, -ex, 1.4 - ey, 2.2 - ez, 0, 0, 1, move.length > 2 ? Double.parseDouble(move[2]) : 0.9, 1.15, age,
                dark ? FangArt.VIOLET : FangArt.AMBER, 12);
            case "flurry" -> FangArt.flurry(sink, 0.1 - ex, 1.8 - ey, 0.6 - ez, 0, 0, 1, LucciRules.BARRAGE_REACH + 0.6,
                move.length > 2 && move[2].equals("1"), age, FangArt.STEEL, 13);
            case "sweep" -> {
                int k = move.length > 2 ? Integer.parseInt(move[2]) : 0;
                FangArt.sweep(sink, -ex, 1.3 - ey, -ez, 0, 1, LucciRules.WHEEL_REACH, FangArt.fan(k), k % 2 == 0 ? 1 : -1, k == 5, age, FangArt.AMBER,
                    14 + k);
            }
            case "ward" -> FangArt.ward(sink, -ex, 1.7 - ey, 0.9 - ez, 0, 0, 1, age, FangArt.AMBER, 15);
            case "ring" -> FangArt.ring(sink, -ex, 1.4 - ey, 1.5 - ez, 0, 0, 1, 1.3, age, FangArt.STEEL, 11);
            case "burst" -> FangArt.burst(sink, -ex, -ey, -ez, 0, 1, age, dark ? FangArt.VIOLET : FangArt.STEEL, 16);
            case "leave" -> FangArt.launch(sink, -ex, 1.5 - ey, 1.2 - ez, 0, 0, 1, move.length > 2 ? Double.parseDouble(move[2]) : 4.5, age, FangArt.STEEL, 17);
            case "cut" -> FangArt.cut(sink, -ex, 1.3 - ey, 2.2 - ez, 0, 0, 1, 1, 0, 0, age, FangArt.STEEL, 18);
            case "stomp" -> FangArt.quake(sink, -ex, -ey, -ez, move.length > 2 ? Double.parseDouble(move[2]) : LucciRules.TEKKAI_RADIUS, 0x7FB238, age,
                FangArt.STEEL, 10);
            // 6.3.0: the awakened leopard's own moves, the one caught as the figure (LucciPreview's third part)
            case "six" -> {
                int step = move.length > 2 ? Integer.parseInt(move[2]) : 0;
                double[] h = hand(step);
                FangArt.six(sink, h[0] - ex, h[1] - ey, h[2] + 0.4 - ez, 0, 0, 1, step, age, 20 + step);
            }
            case "jab" -> FangArt.jab(sink, 0.2 - ex, 1.6 - ey, 1.9 - ez, 0, 0, 1, age, 21);
            case "jabs" -> {
                // the hold: a jab every two ticks, five alive at once
                for (int k = 0; k < 5; k++) {
                    FangArt.jab(sink, 0.2 - ex, 1.6 - ey, 1.9 - ez, 0, 0, 1, age + 2.0 * k, 21 + k * 7);
                }
            }
            case "thrust" -> FangArt.lance(sink, -ex, 1.5 - ey, 2.0 - ez, 0, 0, 1, age, 22);
            case "wall" -> FangArt.crash(sink, -ex, 1.0 - ey, 3.0 - ez, age, 23);
            case "kick" -> FangArt.kick(sink, -ex, 1.4 - ey, 1.2 - ez, 0, 0, 1, age, 24);
            case "bolt" -> {
                // Sonic Kick's bolt {@code age} ticks into its flight
                double run = AwakenedRules.SONIC_SPEED * age;
                FangArt.sonic(sink, -ex, 1.4 - ey, 1.5 + run - ez, 0, 0, 1, 1, 0, 0, AwakenedRules.SONIC_WIDTH, run, age, 0.0, 25);
            }
            case "blast" -> FangArt.blast(sink, -ex, 1.4 - ey, 3.0 - ez, AwakenedRules.SONIC_RADIUS, age, 26);
            case "dash" -> FangArt.dash(sink, -ex, 1.6 - ey, -9.0 - ez, -ex, 1.6 - ey, -0.5 - ez, age, 27);
            case "flash" -> AwakenedArt.flash(sink, -ex, 1.5 - ey, 1.7 - ez, 0, 0, 1, 1.4, age, 28);
            case "star" -> FangArt.doom(sink, -ex, 1.2 - ey, 2.0 - ez, 0, 1, age, 29);
            case "claw" -> FangArt.cross(sink, -ex, 1.4 - ey, 2.0 - ez, 0, 0, 1, move.length > 2 ? Double.parseDouble(move[2]) : 1.0, age, 31);
            case "launch" -> DemiseArt.launch(sink, -ex, 1.4 - ey, 2.0 - ez, age, 30);
            case "hit" -> DemiseArt.hit(sink, -ex, 1.2 - ey, -ez, 0.7, 0, 0.7, age, 31 + (int) (move.length > 2 ? Double.parseDouble(move[2]) : 0));
            case "step" -> {
                double[] f = LucciPreview.bone("foot_r");
                DemiseArt.step(sink, f[0] - ex, f[1] - 0.1 - ey, f[2] - ez, age, 32);
            }
            case "impact" -> DemiseArt.impact(sink, -ex, -ey, 2.0 - ez, age, 34);
            case "finale" -> DemiseArt.finale(sink, -ex, -ey, 2.0 - ez, age, 35);
            case "scene" -> scene(sink, ex, ey, ez, seconds * 20.0);
            case "smoke" -> com.hexhaki.piece.lucci.LeopardInk.smoke(sink, -ex, -ey, -ez, move.length > 2 ? Double.parseDouble(move[2]) : 3.1,
                age, 7);
            case "ribbonfire" -> {
                // the black fire along the ribbon, at the points client/lucci/LucciFx.front burns it at (LucciForm.ribbonFire)
                com.hexhaki.piece.dragon.DragonModel m = LucciPreview.lastModel;
                int[] at = com.hexhaki.piece.lucci.LucciForm.ribbonFire(m);
                double[] pts = new double[at.length / 2 * 3];
                int n = 0;
                for (int s = 0; s + 1 < at.length; s += 2) {
                    com.hexhaki.piece.dragon.DragonModel.Part part = m.parts[at[s]];
                    float[] pos = new float[part.vertices() * 3];
                    float[] nrm = new float[part.vertices() * 3];
                    LucciPreview.lastPose.skin(part, pos, nrm);
                    float x = 0;
                    float y = 0;
                    float z = 0;
                    for (int c = 0; c < 4; c++) {
                        int k = part.quads[at[s + 1] * 4 + c];
                        x += pos[k * 3] * 0.25F;
                        y += pos[k * 3 + 1] * 0.25F;
                        z += pos[k * 3 + 2] * 0.25F;
                    }
                    double[] w = LucciPreview.place(x, y, z);
                    pts[n * 3] = w[0] - ex;
                    pts[n * 3 + 1] = w[1] - ey;
                    pts[n * 3 + 2] = w[2] - ez;
                    n++;
                }
                com.hexhaki.piece.blackleg.LegFire.flames(sink, pts, n, 0.1, age, seconds * 20.0, com.hexhaki.piece.blackleg.LegFire.BLACK, 0.35,
                    0xA27CF2, 12);
            }
            case "flametest" -> {
                // the fire on a ring of anchors: {@code age} the heat, the third part 0 red (Diable Jambe), 1 black, 2 blue
                int kind = move.length > 2 ? Integer.parseInt(move[2]) : 0;
                double[] pts = new double[8 * 3];
                for (int i = 0; i < 8; i++) {
                    pts[i * 3] = Math.cos(i * 0.785) * 0.6 - ex;
                    pts[i * 3 + 1] = 1.0 + (i % 3) * 0.3 - ey;
                    pts[i * 3 + 2] = 2.0 + Math.sin(i * 0.785) * 0.6 - ez;
                }
                int[] pal = kind == 1 ? com.hexhaki.piece.blackleg.LegFire.BLACK : kind == 2 ? com.hexhaki.piece.blackleg.LegFire.IFRIT
                    : com.hexhaki.piece.dragon.FireMesh.BAND;
                com.hexhaki.piece.blackleg.LegFire.flames(sink, pts, 8, 0.28, 1.0, seconds * 20.0, pal, age, 0xA27CF2, 3);
            }
            case "legfire" -> {
                com.hexhaki.piece.blackleg.LegFire.leg(sink, -ex, 1.2 - ey, 2.0 - ez, -ex, 0.2 - ey, 2.3 - ez, 0, 0, 0, 1.0, seconds * 20.0,
                    false, 3);
            }
            case "human_phx" -> {
                // a phoenix change's fire at its power {@code age}: on the human's shape (0) or the arms and wings (1)
                boolean wings = move.length > 2 && Double.parseDouble(move[2]) > 0.5;
                double[] pts = wings ? com.hexhaki.piece.phoenix.PhoenixArt.wingShape(-ex, -ey, -ez, 0.0F)
                    : com.hexhaki.piece.phoenix.PhoenixArt.humanShape(-ex, -ey, -ez, 0.0F, 1.8);
                com.hexhaki.piece.blackleg.LegFire.flames(sink, pts, pts.length / 3, wings ? 0.2 : 0.22, age, seconds * 20.0,
                    com.hexhaki.piece.phoenix.PhoenixArt.BANDS, 0.8, com.hexhaki.piece.phoenix.PhoenixArt.GOLD, 11);
            }
            case "mane" -> {
                // the black fire on the mane at {@code age} power (the transformation's bones carry "aw_")
                String[] mane = {"swept_mane", "crown_center_flare", "crown_left_flare", "crown_right_flare", "nape_flame", "nape_left",
                    "nape_right", "spine_flame", "mid_tongue", "shoulder_tongue", "rising_tongue"};
                String prefix = LucciPreview.lastModel.bone("aw_head") >= 0 ? "aw_" : "";
                double[] pts = new double[mane.length * 3];
                int n = 0;
                for (String b : mane) {
                    if (LucciPreview.lastModel.bone(prefix + b) < 0) {
                        continue;
                    }
                    double[] o = LucciPreview.bone(prefix + b);
                    pts[n * 3] = o[0] - ex;
                    pts[n * 3 + 1] = o[1] - ey;
                    pts[n * 3 + 2] = o[2] - ez;
                    n++;
                }
                com.hexhaki.piece.blackleg.LegFire.flames(sink, pts, n, 0.28, age, seconds * 20.0, com.hexhaki.piece.blackleg.LegFire.BLACK, 0.45,
                    0xA27CF2, 5);
            }
            case "trail" -> {
                // the limbs' last ticks, as client/lucci/LucciFx keeps them
                String clip = move.length > 2 ? move[2] : "b_heavens_demise";
                String[] limbs = {"hand_r", "hand_l", "foot_r", "foot_l"};
                int n = 9;
                for (int l = 0; l < limbs.length; l++) {
                    double[] pts = new double[n * 3];
                    for (int i = 0; i < n; i++) {
                        double[] q = LucciShots.at(clip, seconds - i * 0.05F, limbs[l]);
                        pts[i * 3] = q[0] - ex;
                        pts[i * 3 + 1] = q[1] - ey;
                        pts[i * 3 + 2] = q[2] - ez;
                    }
                    AwakenedArt.trail(sink, pts, n, 0.22, l % 2 == 0 ? AwakenedArt.GOLD : 0xEAF4FF, 0.95);
                }
                LucciShots.at(clip, seconds, "hips");
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    /**
     * Heaven's Demise {@code t} ticks in as the game draws it: HexB1tDev's scene (lucci/DemiseArt.scene) round the form's feet, and the
     * server's effects still alive then, each where the game puts it (client/lucci/AwakenedFx).
     */
    static void scene(FireMesh.Sink sink, double ex, double ey, double ez, double t) {
        com.hexhaki.piece.dragon.DragonModel sm = DemiseScene.model();
        com.hexhaki.piece.dragon.DragonPose st = new com.hexhaki.piece.dragon.DragonPose(sm);
        DemiseScene.pose(st, t);
        float s = LucciForm.SCALE;
        float[] place = {-s, 0, 0, (float) -ex, 0, s, 0, (float) -ey, 0, 0, -s, (float) -ez};
        double[] hr = LucciShots.at("b_heavens_demise", (float) (t / 20.0), "hand_r");
        double[] hl = LucciShots.at("b_heavens_demise", (float) (t / 20.0), "hand_l");
        DemiseArt.scene(sink, sm, st, place, t, 40, new double[] {(hr[0] + hl[0]) * 0.5 - ex, (hr[1] + hl[1]) * 0.5 - ey, (hr[2] + hl[2]) * 0.5 - ez});
        for (int k = 0; k < AwakenedRules.DEMISE_STRIKES.length; k++) {
            int at = AwakenedRules.DEMISE_STRIKES[k];
            double age = t - at;
            if (age >= 0.0 && age <= DemiseArt.HIT_LIFE) {
                double[] f = foe(at);
                DemiseArt.hit(sink, f[0] - ex, f[1] + 0.9 - ey, f[2] - ez, 0.7, 0, 0.7, age, 50 + k);
            }
            if (age >= 0.0 && age <= DemiseArt.STEP_LIFE) {
                double[] foot = LucciShots.at("b_heavens_demise", at / 20.0F, "foot_r");
                DemiseArt.step(sink, foot[0] - ex, foot[1] - 0.1 - ey, foot[2] - ez, age, 70 + k);
            }
        }
        double[] up = foe(AwakenedRules.DEMISE_LAUNCH);
        DemiseArt.launch(sink, up[0] - ex, up[1] + 0.9 - ey, up[2] - ez, t - AwakenedRules.DEMISE_LAUNCH, 30);
        double[] ground = foe(AwakenedRules.DEMISE_IMPACT);
        DemiseArt.impact(sink, ground[0] - ex, -ey, ground[2] - ez, t - AwakenedRules.DEMISE_IMPACT, 34);
        DemiseArt.finale(sink, ground[0] - ex, -ey, ground[2] - ez, t - AwakenedRules.DEMISE_FLARE, 35);
        for (int at : AwakenedRules.DEMISE_SHOCKS) {
            double[] f = foe(at);
            AwakenedArt.flash(sink, f[0] - ex, f[1] + 0.9 - ey, f[2] - ez, 0, 0, 1, 1.2, t - at, 36 + at);
        }
        LucciShots.at("b_heavens_demise", (float) (t / 20.0), "hips");
    }

    /** The one caught's feet {@code tick} into Heaven's Demise, placed as the preview places the form (facing +z; its right is -x). */
    static double[] foe(double tick) {
        double[] h = AwakenedRules.demiseHold(tick);
        return new double[] {-h[2], h[1], h[0]};
    }
}
