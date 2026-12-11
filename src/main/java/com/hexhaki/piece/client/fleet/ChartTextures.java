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

import com.hexhaki.piece.fleet.Chart;
import com.hexhaki.piece.fleet.FleetShip;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

/**
 * 5.2.1 (the owner's list: "the chart table's self-updating journey map"): each ship's chart (fleet/Chart, drawn by the server and sent
 * with her) as a texture of its own, made again when a new one comes and let go with her (as client/fleet/ShipTextures does her paint).
 */
public final class ChartTextures {
    private record Made(ResourceLocation location, CompoundTag from) {
    }

    private static final Map<Integer, Made> MADE = new HashMap<>();
    private static int serial;

    private ChartTextures() {
    }

    /** Her chart's texture (null: none sent yet). */
    public static ResourceLocation of(FleetShip ship) {
        CompoundTag tag = ship.chartShown();
        Made made = MADE.get(ship.m_19879_());
        if (made != null && made.from == tag) {
            return made.location;
        }
        if (tag == null || !tag.m_128441_("inks")) {
            return made != null ? made.location : null;
        }
        int[] argb = Chart.argb(Chart.inks(tag.m_128465_("inks")));
        NativeImage image = new NativeImage(Chart.W, Chart.H, false);
        for (int y = 0; y < Chart.H; y++) {
            for (int x = 0; x < Chart.W; x++) {
                image.m_84988_(x, y, ShipTextures.swap(argb[y * Chart.W + x]));
            }
        }
        ResourceLocation location = ResourceLocation.m_214293_("hexpiece", "ship_chart/" + ship.m_19879_() + "_" + (serial++));
        Minecraft.m_91087_().m_91097_().m_118495_(location, new DynamicTexture(image));
        if (made != null) {
            Minecraft.m_91087_().m_91097_().m_118513_(made.location);
        }
        MADE.put(ship.m_19879_(), new Made(location, tag));
        return location;
    }

    /** Every chart let go whose ship is no longer in the level (called with ShipTextures.sweep by FleetClient). */
    public static void sweep(java.util.function.IntPredicate alive) {
        for (Integer id : new java.util.ArrayList<>(MADE.keySet())) {
            if (!alive.test(id)) {
                Made made = MADE.remove(id);
                Minecraft.m_91087_().m_91097_().m_118513_(made.location);
            }
        }
    }
}
