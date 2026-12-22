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
package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.HexPiece;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.BitSet;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/**
 * Where a texture of the mod's own has holes (a pixel too thin to be drawn): read once from the jar, a bit a pixel. A cube with a hole in
 * any side shows its far sides through it, so client/fleet/LitGeo draws those whole. A ship's paint, flag and livery change her atlas's
 * colours, never its holes (fleet/ShipLook), so the pack's atlas answers for all of them.
 */
final class SolidPixels {
    /** The least alpha that is drawn (the cutout shaders throw away under a tenth). */
    static final int DRAWN = 26;
    private static final Map<ResourceLocation, SolidPixels> READ = new HashMap<>();

    private final int width;
    private final int height;
    private final BitSet holes;

    SolidPixels(int width, int height, BitSet holes) {
        this.width = width;
        this.height = height;
        this.holes = holes;
    }

    /** {@code texture}'s, or null if it cannot be read. */
    static SolidPixels of(ResourceLocation texture) {
        SolidPixels known = READ.get(texture);
        if (known == null && !READ.containsKey(texture)) {
            known = read(texture);
            READ.put(texture, known);
        }
        return known;
    }

    private static SolidPixels read(ResourceLocation texture) {
        try (InputStream in = SolidPixels.class.getResourceAsStream("/assets/" + texture.m_135827_() + "/" + texture.m_135815_())) {
            if (in == null) {
                return null;
            }
            try (NativeImage image = NativeImage.m_85058_(in)) {
                int w = image.m_84982_();
                int h = image.m_85084_();
                BitSet holes = new BitSet(w * h);
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        if ((image.m_84985_(x, y) >>> 24) < DRAWN) {
                            holes.set(y * w + x);
                        }
                    }
                }
                return new SolidPixels(w, h, holes);
            }
        } catch (Exception | LinkageError failure) {
            HexPiece.LOGGER.error("HexPiece: the holes of {} could not be read: {}", texture, failure);
            return null;
        }
    }

    /** Whether the face with these texture corners (u, v, each 0 to 1) has no hole, the pixels its edges touch among them. */
    boolean whole(float[] uv) {
        float u0 = Float.MAX_VALUE;
        float v0 = Float.MAX_VALUE;
        float u1 = -Float.MAX_VALUE;
        float v1 = -Float.MAX_VALUE;
        for (int c = 0; c < uv.length; c += 2) {
            u0 = Math.min(u0, uv[c]);
            u1 = Math.max(u1, uv[c]);
            v0 = Math.min(v0, uv[c + 1]);
            v1 = Math.max(v1, uv[c + 1]);
        }
        if (!(u0 >= -1.0E-4F && v0 >= -1.0E-4F && u1 <= 1.0001F && v1 <= 1.0001F)) {
            return false; // (wrapped round the texture: not looked into)
        }
        int x0 = Math.max(0, (int) Math.floor(u0 * this.width + 1.0E-3));
        int y0 = Math.max(0, (int) Math.floor(v0 * this.height + 1.0E-3));
        int x1 = Math.min(this.width - 1, Math.max(x0, (int) Math.ceil(u1 * this.width - 1.0E-3) - 1));
        int y1 = Math.min(this.height - 1, Math.max(y0, (int) Math.ceil(v1 * this.height - 1.0E-3) - 1));
        for (int y = y0; y <= y1; y++) {
            int hole = this.holes.nextSetBit(y * this.width + x0);
            if (hole >= 0 && hole <= y * this.width + x1) {
                return false;
            }
        }
        return true;
    }
}
