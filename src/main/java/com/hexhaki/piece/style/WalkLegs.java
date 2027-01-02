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
package com.hexhaki.piece.style;

import java.util.Set;

/**
 * Which moves leave the legs to the walk (pure; ClipTests). A blow struck with the arms sets the feet for whoever stands still: a lunge, a wide
 * stance. On the move the legs are the walk's, whatever the arms do, and the body stands at its own height over them. A kick, a dodge, a flight, a
 * fall and a scene are the legs' own and keep them.
 */
public final class WalkLegs {
    /** The game's own measure of a walk (0 standing, about 0.9 walking, 1 at a run) where the legs begin to go, and where they are the walk's. */
    static final float FROM = 0.06F;
    static final float WHOLE = 0.26F;

    private static final Set<String> ARMS = Set.of(
        "style_brawler_blue_hole", "style_brawler_crusher", "style_brawler_divide", "style_brawler_infinitum", "style_brawler_m1_hammer",
        "style_brawler_meteor_hold", "style_brawler_meteor_throw", "style_six_powers_iron", "style_six_powers_king", "style_six_powers_spotted",
        "dominion_activate", "dominion_charge", "dominion_release", "observation_activate", "light_yasakani", "light_yasakani_end",
        "light_laser_charge", "light_rain", "pika_yasakani", "pika_yasakani_end", "yami_quake_jab", "yami_quake_charge", "yami_quake_blow",
        "yami_quake_wind", "yami_quake_rend", "yami_quake_haul", "yami_quake_land", "yami_quake_brace", "yami_quake_seize",
        "yami_quake_tear");

    /** The clips whose legs are the move itself, by how their names begin. */
    private static final String[] OWN = {"style_black_leg_", "style_six_powers_", "light_", "pika_", "lucci_", "ushi_", "phoenix_", "supa_", "ito_sky_",
        "visual_", "observation_", "haki_", "kiss_", "rage_", "thragg_", "warlord_", "gear5_", "nika_", "gomu_", "soru_", "bajrang_", "galaxy_", "yami_kick", "yami_choked", "yami_freed",
        "yami_robbed", "yami_quake_"};

    private WalkLegs() {
    }

    /** Whether {@code clip}'s legs are the walk's once its player is on the move. Napoleon is the Soul fruit's, and stays as it is. */
    public static boolean yields(String clip) {
        if (clip == null) {
            return false;
        }
        if (clip.startsWith("sword_")) {
            return !clip.contains("napoleon") && !clip.contains("aerial") && !clip.contains("plunge");
        }
        return ARMS.contains(clip);
    }

    /** Whether {@code clip} is one whose legs are the move itself: a kick, a dodge, a flight, a fall, a scene. */
    public static boolean keeps(String clip) {
        if (clip == null || yields(clip)) {
            return false;
        }
        for (String own : OWN) {
            if (clip.startsWith(own)) {
                return true;
            }
        }
        return false;
    }

    /** How much of the legs is the walk's at {@code pace}, 0 to 1, eased at both ends. */
    public static float share(float pace) {
        float u = Math.max(0.0F, Math.min(1.0F, (pace - FROM) / (WHOLE - FROM)));
        return u * u * (3.0F - 2.0F * u);
    }

    /** {@code own}, a clip's, with {@code share} of the walk's own {@code walk} in its place. */
    public static float mix(float own, float walk, float share) {
        return own + (walk - own) * share;
    }
}
