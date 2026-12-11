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
package com.hexhaki.piece.phoenix;

/**
 * 3.6.7 (the owner: "Mythical Fruit: Tori Tori no Mi, Model: Phoenix ... I made the model and sent it in the zip"): how the owner's
 * phoenix is coloured, exactly as their file colours it (tools/phoenix_bake.py read it): every material is unlit, its colour its base
 * colour (or its fire texture: the model's atlas, assets/hexhaki/textures/piece/phoenix/marco.png) times a colour ramp of how much the
 * surface faces one fixed light ({@link #LIGHT}: dot(normal, light) * 0.5 + 0.5, eased between the ramp's stops). The file has two ramps:
 * the cool one (plumage, bill, eyes: the model's part kind 0) and the warm one (the tail, mane, wings and fire: kind 2). Pure: the game's
 * renderer, the previews and the tests share it.
 */
public final class PhoenixLook {
    private PhoenixLook() {
    }

    /** The file's light (the model's space: +Y up, the head toward -Z), unit. */
    public static final float[] LIGHT = {0.4294F, 0.7091F, -0.5593F};
    /** The model's parts' kinds: the cool ramp, the warm one (flame: it ripples). */
    public static final int COOL = 0;
    public static final int WARM = 2;
    /** The ramps' stops: position, then r, g, b (linear, as the file's; past 1 a touch brighter than the base). */
    static final float[][] COOL_RAMP = {{0.0F, 0.39F, 0.52F, 0.61F}, {0.26F, 0.48F, 0.62F, 0.69F}, {0.44F, 0.63F, 0.78F, 0.84F},
        {0.56F, 0.86F, 0.96F, 0.98F}, {0.76F, 0.99F, 1.03F, 1.025F}, {1.0F, 1.045F, 1.055F, 1.045F}};
    static final float[][] WARM_RAMP = {{0.0F, 0.48F, 0.66F, 0.74F}, {0.26F, 0.54F, 0.73F, 0.81F}, {0.45F, 0.74F, 0.9F, 0.95F},
        {0.57F, 0.93F, 0.99F, 1.0F}, {0.81F, 1.02F, 1.045F, 1.048F}, {1.0F, 1.045F, 1.065F, 1.065F}};

    /**
     * The tint of a vertex of a part of {@code kind} whose normal (world or model space, the same as {@code light}'s) is (nx, ny, nz):
     * into out (r, g, b, 0 to 1: the texture's colour is multiplied by it). The ramp's linear values are taken to the screen's sRGB
     * as the file's render does, so the base colours keep their brightness.
     */
    public static void tint(int kind, float nx, float ny, float nz, float[] light, float[] out) {
        float d = nx * light[0] + ny * light[1] + nz * light[2];
        float f = d * 0.5F + 0.5F;
        float[][] ramp = kind == WARM ? WARM_RAMP : COOL_RAMP;
        int i = 1;
        while (i < ramp.length - 1 && f > ramp[i][0]) {
            i++;
        }
        float[] a = ramp[i - 1];
        float[] b = ramp[i];
        float u = Math.max(0.0F, Math.min(1.0F, (f - a[0]) / Math.max(1.0E-6F, b[0] - a[0])));
        // the file's "ease" interpolation
        u = u * u * (3.0F - 2.0F * u);
        for (int k = 0; k < 3; k++) {
            float lin = a[k + 1] + (b[k + 1] - a[k + 1]) * u;
            out[k] = Math.min(1.0F, srgb(lin));
        }
    }

    /**
     * 4.9.2 (the owner: "Tori Tori No mi's wings in untransformed state still feel like paper sheets"): the arms' wings shaded as a solid
     * thing, no longer all one glow: lit by {@link #ARM_LIGHT} (fixed to the body: above, a little before and to one side), each
     * feather's face toward the eye taken ({@code n} flipped when its back is what is seen, so an underside seen from below is dark),
     * {@link #ARM_GLOW} of the fire's own glow kept everywhere (it is still blue fire). {@code n} the normal and {@code v} the way to
     * the eye, unit, in the light's frame. Returns the colour's multiplier.
     */
    public static final float ARM_GLOW = 0.42F;
    /** The body's light for the arms' wings, in the body's frame with y up and its front at -z (unit). */
    public static final float[] ARM_LIGHT = unit(0.25F, 0.85F, -0.45F);

    public static float armShade(float nx, float ny, float nz, float vx, float vy, float vz, float[] light) {
        if (nx * vx + ny * vy + nz * vz < 0.0F) {
            nx = -nx;
            ny = -ny;
            nz = -nz;
        }
        float d = Math.max(0.0F, nx * light[0] + ny * light[1] + nz * light[2]);
        return ARM_GLOW + (1.0F - ARM_GLOW) * (0.34F + 0.66F * d);
    }

    static float[] unit(float x, float y, float z) {
        float l = (float) Math.sqrt(x * x + y * y + z * z);
        return new float[] {x / l, y / l, z / l};
    }

    /** Linear to sRGB (a multiplier on an sRGB texture is applied to its linear light, near enough for a tint). */
    static float srgb(float c) {
        c = Math.max(0.0F, c);
        return c <= 0.0031308F ? c * 12.92F : (float) (1.055 * Math.pow(c, 1 / 2.4) - 0.055);
    }

    /**
     * Blocks per model unit: the owner's "Like the GIF" (the wingspan about 7 blocks: the file's is 17.6 units); 3.7.0 the owner: "make
     * the overall phoenix bigger": about 9.7 blocks.
     */
    public static final float SCALE = 0.55F;

    /**
     * 3.7.0 (the owner: "the wings should not get shadows"; "it should also glow"): the tint of a fire part (the wings, the mantle, the
     * tail, the crest: all of it fire), the ramp's lit end everywhere: no side of it in shade.
     */
    public static void glowing(int kind, float[] out) {
        float[][] ramp = kind == WARM ? WARM_RAMP : COOL_RAMP;
        float[] top = ramp[ramp.length - 1];
        for (int k = 0; k < 3; k++) {
            out[k] = Math.min(1.0F, srgb(top[k + 1]));
        }
    }

    /**
     * After 4.8.2 (the owner: "use these wings for the untransformed states, make the entire kit graceful and beautiful"): the arms'
     * wings drawn from a blue copy of the atlas (textures/piece/phoenix/marco_arms.png, tools/phoenix_arms_texture.py: the same numbers),
     * no longer the atlas times a blue (0.45, 0.78, 1: the owner, "The Phoenix wings are still white instead of blue"; its gold streaks
     * came out olive green): each colour by its brightness along a ramp from deep blue through the fire's blue to a pale blue (the knee
     * where the pale begins), its warmth (red over blue) toward a white-hot blue, the streaks the hottest of the wing. The painted
     * feathers' own colours are taken the same way here.
     */
    static final float[] ARM_DEEP = {0.03F, 0.25F, 0.55F};
    static final float[] ARM_MID = {0.19F, 0.69F, 0.84F};
    static final float[] ARM_PALE = {0.62F, 0.9F, 1.0F};
    static final float[] ARM_HOT = {0.8F, 0.95F, 1.0F};
    static final float ARM_KNEE = 0.85F;
    static final float ARM_WARM = 2.5F;
    static final float ARM_HEAT = 0.85F;

    /**
     * After 4.8.2 (the owner, with a still of Marco's phoenix: "the phoenix should have yellow flames as well"): the gold of the flames
     * rising through the painted feathers (PhoenixForm.gold): from amber where the feather's paint is dim to a pale yellow where it is
     * brightest; how much of it a point takes grows with its paint's brightness (the core gold, the cyan edge kept), up to
     * {@link #GOLD_MOST}.
     */
    static final float[] GOLD_DEEP = {0.98F, 0.6F, 0.1F};
    static final float[] GOLD_LIGHT = {1.0F, 0.94F, 0.52F};
    public static final float GOLD_MOST = 0.95F;

    /** Paint (r, g, b) at brightness {@code lum} (of the feather's own paint) with {@code amount} (0 to 1) of the gold flame: into out. */
    public static void goldFlame(float r, float g, float b, float lum, float amount, float[] out) {
        float t = Math.max(0.0F, Math.min(1.0F, (lum - 0.4F) / 0.5F));
        t = t * t * (3.0F - 2.0F * t);
        float core = Math.max(0.0F, Math.min(1.0F, (lum - 0.42F) / 0.3F));
        float a = amount * GOLD_MOST * core * core * (3.0F - 2.0F * core);
        // sharpened, and through white-hot between: a straight mix of the cyan and the gold is a sage green (judged in the renders)
        float s = Math.max(0.0F, Math.min(1.0F, (a - 0.3F) / 0.4F));
        s = s * s * (3.0F - 2.0F * s);
        float w = 4.0F * s * (1.0F - s) * GOLD_WHITE;
        float[] c = {r, g, b};
        for (int k = 0; k < 3; k++) {
            float gold = GOLD_DEEP[k] + (GOLD_LIGHT[k] - GOLD_DEEP[k]) * t;
            float mix = c[k] + (gold - c[k]) * s;
            out[k] = mix + (GOLD_HOT[k] - mix) * w;
        }
    }

    /** The white-hot the blue passes through on its way to the gold (and back), and how much of it at the halfway. */
    static final float[] GOLD_HOT = {1.0F, 0.97F, 0.86F};
    static final float GOLD_WHITE = 0.75F;

    /** A colour's brightness (sRGB, 0 to 1), as {@link #armBlue} and {@link #goldFlame} weigh it. */
    public static float lum(float r, float g, float b) {
        return 0.3F * r + 0.59F * g + 0.11F * b;
    }

    /** A colour (sRGB, 0 to 1) taken to the arms' wings' blue (as tools/phoenix_arms_texture.py takes the atlas): into out. */
    public static void armBlue(float r, float g, float b, float[] out) {
        float lum = 0.3F * r + 0.59F * g + 0.11F * b;
        float[] a = lum < ARM_KNEE ? ARM_DEEP : ARM_MID;
        float[] c = lum < ARM_KNEE ? ARM_MID : ARM_PALE;
        float t = lum < ARM_KNEE ? lum / ARM_KNEE : (lum - ARM_KNEE) / (1.0F - ARM_KNEE);
        t = Math.max(0.0F, Math.min(1.0F, t));
        t = t * t * (3.0F - 2.0F * t);
        float warm = Math.max(0.0F, Math.min(1.0F, (r - b) * ARM_WARM)) * ARM_HEAT;
        for (int k = 0; k < 3; k++) {
            float base = a[k] + (c[k] - a[k]) * t;
            out[k] = base + (ARM_HOT[k] - base) * warm;
        }
    }

    /** How far toward white the game's overlay can take a vertex (OverlayTexture: its white rows at u 15). */
    public static final float WHITEST = 0.75F;
    /** How far toward white the fire's heat (PhoenixForm.heat) takes the skin at its hottest. */
    public static final float HEAT = 0.65F;
}
