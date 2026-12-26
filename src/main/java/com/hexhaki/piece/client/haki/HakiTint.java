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

import com.hexhaki.client.render.HakiImpactScreen;
import com.hexhaki.client.vfx.HakiVfx;
import com.hexhaki.network.msg.S2CHakiVisual;
import com.hexhaki.piece.haki.HueTint;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/**
 * The original's Conqueror effects in the player's own Ryou colour. Through {@code patch/PiecePatch.java}: {@code HakiVfx.accept0} names
 * whose effect it is building ({@link #visual}), {@code HakiVfx.conquerorParticle} passes its colour through {@link #conqueror}, and the
 * Conqueror's and the last stand's own {@code particleTex} calls come here ({@link #particleTex}). A player with no Ryou colour known
 * keeps the original's colours. The screen shakes that go with those effects come through here too ({@link #impact}, {@link #supreme}).
 */
public final class HakiTint {
    /** A hit's effect takes the colour of a player whose Haki effect was built this recently (nanoseconds). */
    static final long RECENT_NANOS = 3_000_000_000L;
    private static int owner = -1;
    private static boolean hit;
    /** Whether it is a held release's: the view moves as client/haki/ReleaseFx and ReleaseCamera move it, and in no other way. */
    private static boolean release;
    private static int lastPlayer = -1;
    private static long lastAt;

    private HakiTint() {
    }

    /**
     * The visual the original is building now ({@code HakiVfx.accept0}): whose it is. A Conqueror hit ({@code CONQUEROR_HIT}) plays on
     * the body it struck, a mob with no Ryou colour: it takes the colour of the player whose Haki effect was built last (the release that
     * struck it goes out the same tick), within {@link #RECENT_NANOS}.
     */
    public static void visual(S2CHakiVisual message) {
        owner = message.entityId();
        hit = message.visual() == S2CHakiVisual.Visual.CONQUEROR_HIT;
        release = message.visual() == S2CHakiVisual.Visual.CONQUEROR_RELEASE;
        if (RyouColors.of(owner) != 0) {
            lastPlayer = owner;
            lastAt = System.nanoTime();
        }
    }

    /** {@code HakiImpactScreen.impact}: the screen shaken for the visual being built, but for a held release's. */
    public static void impact(Entity entity, float strength) {
        if (!release) {
            HakiImpactScreen.impact(entity, strength);
        }
    }

    /** {@code HakiImpactScreen.supreme}: the full release's long shake, left out as well. */
    public static void supreme(Entity entity) {
        if (!release) {
            HakiImpactScreen.supreme(entity);
        }
    }

    /** The Ryou colour (RGB) the visual being built is drawn in, or 0 (the original's colours). */
    static int colour() {
        int ryou = owner < 0 ? 0 : RyouColors.of(owner);
        if (ryou == 0 && hit) {
            ryou = hitColour();
        }
        return ryou;
    }

    /** While a hit is being built, the colour of the player whose release struck it (0: none known). */
    static int hitColour() {
        if (!hit || lastPlayer < 0 || System.nanoTime() - lastAt > RECENT_NANOS) {
            return 0;
        }
        return RyouColors.of(lastPlayer);
    }

    /** A Conqueror particle's colour (ARGB) in the owner's Ryou hue. */
    public static int conqueror(int argb) {
        int ryou = colour();
        return ryou == 0 ? argb : HueTint.tint(argb, ryou);
    }

    /** The tap's ring ({@code HakiFx.airRing}) with its colour tinted. */
    public static ParticleEmitter airRing(int duration, int life, float startSize, float grow, int color) {
        return com.hexhaki.client.vfx.HakiFx.airRing(duration, life, startSize, grow, conqueror(color));
    }

    /** The tap's flash ({@code HakiFx.flash}) with its colour tinted. */
    public static ParticleEmitter flash(int duration, int life, float speed, float size, int color) {
        return com.hexhaki.client.vfx.HakiFx.flash(duration, life, speed, size, conqueror(color));
    }

    /** The tap's smoke ({@code HakiFx.smoke}) with its colour tinted. */
    public static ParticleEmitter smoke(int duration, int life, float speed, float size, int color, float swell, java.util.Random random) {
        return com.hexhaki.client.vfx.HakiFx.smoke(duration, life, speed, size, conqueror(color), swell, random);
    }

    /** {@code HakiVfx.particleTex} with its colour tinted. */
    public static ParticleEmitter particleTex(int duration, int lifetime, float speed, float size, int color, boolean bloom,
                                              ResourceLocation texture) {
        return HakiVfx.particleTex(duration, lifetime, speed, size, conqueror(color), bloom, texture);
    }
}
