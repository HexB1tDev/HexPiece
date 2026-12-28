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
package com.hexhaki.piece.client.haki;

import com.hexhaki.piece.client.fx.Dusk;
import com.hexhaki.piece.client.fx.Shaders;
import com.hexhaki.piece.haki.ReleaseRules;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The day going dark round a held Conqueror's Haki (haki/ReleaseRules.gloom, dusk): the sky toward a deep blue as the charge fills, darkest as
 * it goes off, then day again; the world a little darker with it, and the release's own light (drawn after it: client/fx/Glow) as bright
 * as ever. Seen by whoever is within the release's reach, less and less out to twice that. A sky that is dark already is left as it is.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ReleaseSky {
    /** What the sky goes toward overhead, and at the horizon with the fog; and all of it where a shader pack draws the sky. */
    static final int OVERHEAD = 0x2C3350;
    static final int HORIZON = 0x8C93A8;
    static final int ALL = 0x141A30;
    /** How much darker the world gets than the sky does. */
    static final double WORLD = 0.35;
    static final double SHADED = 0.8;
    /** How much of a day's light there is in the sky (0: night, or a world with no day), by the brightest of the fog's colours. */
    private static double day;

    private ReleaseSky() {
    }

    /** The darker of a release's (client/haki/ReleaseFx) and a clash of wills' (client/haki/ConquerorClashFx). */
    static double dark(net.minecraft.world.phys.Vec3 eye, double partial) {
        return Math.max(ReleaseFx.dark(eye, partial), ConquerorClashFx.dark(eye, partial));
    }

    static double day(double red, double green, double blue) {
        return Math.max(0.0, Math.min(1.0, (Math.max(red, Math.max(green, blue)) - 0.35) / 0.35));
    }

    /** A fog colour {@code dark} of the way to the horizon's: never brighter than it is. */
    static float toward(float now, int shift, double dark) {
        return (float) Math.min(now, now + ((HORIZON >> shift & 255) / 255.0 - now) * dark);
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.ComputeFogColor event) {
        double dark = dark(event.getCamera().m_90583_(), event.getPartialTick());
        if (dark <= 0.0) {
            return;
        }
        day = day(event.getRed(), event.getGreen(), event.getBlue());
        event.setRed(toward(event.getRed(), 16, dark * day));
        event.setGreen(toward(event.getGreen(), 8, dark * day));
        event.setBlue(toward(event.getBlue(), 0, dark * day));
    }

    /** The sky before the ground is there, and the world before the frame's glows are laid over it. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void stage(RenderLevelStageEvent event) {
        boolean sky = event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY;
        if (!sky && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        double dark = dark(event.getCamera().m_90583_(), event.getPartialTick());
        if (dark <= 0.0) {
            return;
        }
        org.joml.Matrix4f matrix = event.getPoseStack().m_85850_().m_252922_();
        if (sky) {
            Dusk.sky(matrix, OVERHEAD, dark * day);
        } else if (Shaders.inUse()) {
            Dusk.world(matrix, ALL, dark * SHADED);
        } else {
            Dusk.world(matrix, 0, dark * WORLD);
        }
    }
}
