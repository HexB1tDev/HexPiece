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
package com.hexhaki.piece.client.npc;

import java.util.HashMap;
import java.util.Map;

/**
 * 2.1.1: samples a fighting-style animation for an NPC (PlayerAnimator animates players only) from {@link StylePoses}, the same
 * keyframes players play, interpolated as PlayerAnimator does (each keyframe's easing applies on the way into it). Returns, for a
 * moment of a move, every channel's value: {@code [part][channel]} (parts: body, head, rightArm, leftArm, rightLeg, leftLeg; channels:
 * x, y, z, pitch, yaw, roll, bend).
 */
public final class StylePoser {
    private static final Map<String, float[]> CACHE = new HashMap<>();

    /** The clips an effect is drawn on the hand of (client/FirstPersonLight.fist): each has its keyframes here, or its light hangs beside the hip. */
    private static final String[] POSED = {"gura_", "magu_", "hie_", "ito_", "mochi_", "style_brawler_", "mera_", "kuku_", "fist_", "yami_"};

    private StylePoser() {
    }

    public static boolean posed(String clip) {
        for (String of : POSED) {
            if (clip.startsWith(of)) {
                return true;
            }
        }
        return false;
    }

    static float[] data(String name) {
        return CACHE.computeIfAbsent(name, n -> {
            float[] patrol = PatrolPoses.of(n);
            if (patrol != null) {
                return patrol; // a crew's saber or mace
            }
            float[] data = n.startsWith("sword_") || n.equals("style_swordsman_stance") ? SwordPoses.of(n)
                : n.startsWith("pika_") ? PikaPoses.of(n) : n.startsWith("gura_") ? GuraPoses.of(n) : n.startsWith("magu_") ? MaguPoses.of(n)
                : n.startsWith("hie_") ? HiePoses.of(n) : n.startsWith("ito_") ? ItoPoses.of(n)
                : n.startsWith("supa_") ? SupaPoses.of(n) : n.startsWith("mochi_") ? MochiPoses.of(n) : n.startsWith("mera_") ? MeraPoses.of(n) : n.startsWith("yami_") ? YamiPoses.of(n)
                : n.startsWith("kuku_") ? KukuPoses.of(n) : n.startsWith("fist_") ? KingPoses.of(n)
                : StylePoses.of(n);
            return data == null ? new float[0] : data;
        });
    }


    /** Index of a part's weight in a sampled pose: 0 for a part the animation leaves alone, rising to 1 by its first keyframe. */
    public static final int WEIGHT = 7;
    /** body, head, rightArm, leftArm, rightLeg, leftLeg, rightItem, leftItem. */
    public static final int PARTS = 8;

    /**
     * The animation's channels at {@code tick}: {@code [part][x, y, z, pitch, yaw, roll, bend, weight]} (2.1.4: parts 6 and 7 are the
     * right and left items, the sword's wrist and its saya). 2.1.3: a part the animation does
     * not move (the legs of a punch) has weight 0, so the fighter's own walk stays; an animation with no keyframe on tick 0 eases each
     * part in from the fighter's own pose by its first keyframe, as PlayerAnimator eases a player's in.
     */
    public static float[][] sample(String name, float tick) {
        return sample(data(name), tick);
    }

    /** The tick the clip {@code name}'s last keyframe is on (0: no such clip). */
    public static float length(String name) {
        float[] data = data(name);
        float last = 0.0F;
        for (int i = 0; i + 2 < data.length; ) {
            int count = (int) data[i + 2];
            if (count > 0) {
                last = Math.max(last, data[i + 3 + (count - 1) * 3]);
            }
            i += 3 + count * 3;
        }
        return last;
    }

    /** A warlord's clip (WarlordPoses: made for straight arms) at {@code tick}, which runs on: held at its end, or round its loop. */
    public static float[][] warlord(String name, double tick) {
        if (name == null) {
            return new float[PARTS][WEIGHT + 1];
        }
        int[] timing = WarlordPoses.timing(name);
        double t = Math.max(0.0, tick);
        if (timing != null && t > timing[0]) {
            t = timing[1] < 0 || timing[1] >= timing[0] ? timing[0] : timing[1] + (t - timing[1]) % (timing[0] - timing[1]);
        }
        return sample(CACHE.computeIfAbsent("warlord/" + name, n -> {
            float[] data = WarlordPoses.of(name);
            return data == null ? new float[0] : data;
        }), (float) t);
    }

    private static float[][] sample(float[] data, float tick) {
        float[][] pose = new float[PARTS][WEIGHT + 1];
        float[] first = new float[PARTS];
        java.util.Arrays.fill(first, Float.MAX_VALUE);
        int i = 0;
        while (i + 2 < data.length) {
            int part = (int) data[i];
            int channel = (int) data[i + 1];
            int count = (int) data[i + 2];
            int base = i + 3;
            pose[part][channel] = value(data, base, count, tick);
            if (count > 0) {
                first[part] = Math.min(first[part], data[base]);
            }
            i = base + count * 3;
        }
        for (int part = 0; part < PARTS; part++) {
            float t = first[part] == Float.MAX_VALUE ? 0.0F : first[part] <= 0.0F ? 1.0F : Math.min(1.0F, Math.max(0.0F, tick / first[part]));
            pose[part][WEIGHT] = t * t * (3.0F - 2.0F * t);
        }
        return pose;
    }

    static float value(float[] data, int base, int count, float tick) {
        if (count == 0) {
            return 0.0F;
        }
        if (tick <= data[base]) {
            return data[base + 1];
        }
        for (int k = 0; k + 1 < count; k++) {
            float t0 = data[base + k * 3];
            float t1 = data[base + (k + 1) * 3];
            if (tick >= t0 && tick <= t1) {
                float v0 = data[base + k * 3 + 1];
                float v1 = data[base + (k + 1) * 3 + 1];
                float t = t1 > t0 ? (tick - t0) / (t1 - t0) : 1.0F;
                return v0 + (v1 - v0) * ease((int) data[base + (k + 1) * 3 + 2], t);
            }
        }
        return data[base + (count - 1) * 3 + 1];
    }

    /** linear, constant, in/out/inout sine, quad, cubic, expo, back (StylePoses' codes). */
    static float ease(int code, float t) {
        double x = t;
        return (float) switch (code) {
            case 1 -> x < 1 ? 0 : 1;
            case 2 -> 1 - Math.cos(x * Math.PI / 2);
            case 3 -> Math.sin(x * Math.PI / 2);
            case 4 -> -(Math.cos(Math.PI * x) - 1) / 2;
            case 5 -> x * x;
            case 6 -> 1 - (1 - x) * (1 - x);
            case 7 -> x < 0.5 ? 2 * x * x : 1 - Math.pow(-2 * x + 2, 2) / 2;
            case 8 -> x * x * x;
            case 9 -> 1 - Math.pow(1 - x, 3);
            case 10 -> x < 0.5 ? 4 * x * x * x : 1 - Math.pow(-2 * x + 2, 3) / 2;
            case 11 -> x == 0 ? 0 : Math.pow(2, 10 * x - 10);
            case 12 -> x == 1 ? 1 : 1 - Math.pow(2, -10 * x);
            case 13 -> x == 0 ? 0 : x == 1 ? 1 : x < 0.5 ? Math.pow(2, 20 * x - 10) / 2 : (2 - Math.pow(2, -20 * x + 10)) / 2;
            case 14 -> 2.70158 * x * x * x - 1.70158 * x * x;
            case 15 -> 1 + 2.70158 * Math.pow(x - 1, 3) + 1.70158 * Math.pow(x - 1, 2);
            case 16 -> x < 0.5 ? Math.pow(2 * x, 2) * ((2.5949095 + 1) * 2 * x - 2.5949095) / 2
                : (Math.pow(2 * x - 2, 2) * ((2.5949095 + 1) * (x * 2 - 2) + 2.5949095) + 2) / 2;
            default -> x;
        };
    }
}
