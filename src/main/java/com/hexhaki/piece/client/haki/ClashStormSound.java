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

import com.hexhaki.piece.PieceSounds;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/**
 * 4.4.6 (the owner: "during the struggle (lighting + strong wind)"): the Conqueror's clash's struggle heard at the bubble's heart (a
 * place, not a body: client/LoopSound follows one), round and round (tools/clash_sounds.py: the raging wind, the arcs crackling under
 * it): it rises as the clash begins, swells as the winner's Haki swallows the bubble, and fades out the moment the bubble explodes.
 * 5.1.5: one Haki sound at a time (haki/LightningGate): it waits for the clash's opening to finish; while it plays no thunder or zap
 * starts; the bubble's explosion (the owner's Conqueror's) takes its place.
 */
final class ClashStormSound extends AbstractTickableSoundInstance {
    /** How long it fades in and out (ticks). */
    static final int FADE = 10;
    private final BooleanSupplier on;
    private final java.util.function.DoubleSupplier swell;
    private final float full;
    /** 5.1.8: played once through at its full loudness (the clash's opening and its first collision), not round, never faded. */
    private final boolean once;
    private float level;

    private ClashStormSound(SoundEvent event, double x, double y, double z, float volume, BooleanSupplier on,
                            java.util.function.DoubleSupplier swell, boolean once) {
        super(event, SoundSource.PLAYERS, SoundInstance.m_235150_());
        this.on = on;
        this.swell = swell;
        this.full = volume;
        this.once = once;
        this.level = once ? 1.0F : 0.1F;
        this.f_119573_ = volume * this.level;
        this.f_119574_ = 1.0F;
        this.f_119578_ = !once;
        this.f_119579_ = 0;
        this.f_119580_ = SoundInstance.Attenuation.LINEAR;
        this.f_119575_ = x;
        this.f_119576_ = y;
        this.f_119577_ = z;
    }

    /** Plays {@code name} (a loop) at (x, y, z) while {@code on} holds, louder by up to half again as {@code swell} (0..1) grows. */
    static void play(String name, double x, double y, double z, float volume, BooleanSupplier on, java.util.function.DoubleSupplier swell) {
        SoundEvent event = PieceSounds.event(name);
        if (event == null) {
            return;
        }
        // 5.1.5 (the owner: "if a sound is playing, none other will play until this one finishes"): it starts once the wills' first
        // collision (the clash's opening, the owner's own) has finished, never over it, if the clash still goes on then
        LightningSounds.whenFree(com.hexhaki.piece.haki.LightningGate.BED, on,
            () -> Minecraft.m_91087_().m_91106_().m_120367_(new ClashStormSound(event, x, y, z, volume, on, swell, false)));
    }

    /**
     * 5.1.8 (the owner: "The sound is to be played exactly at the same time as the clash between wheels happens ... as soon as the
     * fucking thing starts, is to play. And if it goes on for long enough, then the current one that is already in place is the one that
     * plays after. If not, then this is the final one"): {@code name} once through at (x, y, z), now (its rank above every Haki sound:
     * nothing is laid over it, and what plays is stopped for it).
     */
    static void once(String name, double x, double y, double z, float volume) {
        SoundEvent event = PieceSounds.event(name);
        if (event != null) {
            Minecraft.m_91087_().m_91106_().m_120367_(new ClashStormSound(event, x, y, z, volume, () -> true, () -> 0.0, true));
        }
    }

    /** 5.1.8: {@code name} once through at (x, y, z) once the Haki sound playing has finished, if {@code on} still holds then. */
    static void onceWhenFree(String name, int rank, double x, double y, double z, float volume, BooleanSupplier on) {
        SoundEvent event = PieceSounds.event(name);
        if (event == null) {
            return;
        }
        LightningSounds.whenFree(rank, on,
            () -> Minecraft.m_91087_().m_91106_().m_120367_(new ClashStormSound(event, x, y, z, volume, () -> true, () -> 0.0, true)));
    }

    @Override
    public void m_7788_() {
        if (this.once) {
            return; // played through as it is
        }
        if (!this.on.getAsBoolean()) {
            this.level -= 1.0F / FADE;
            if (this.level <= 0.0F) {
                this.f_119573_ = 0.0F;
                this.m_119609_();
                return;
            }
        } else if (this.level < 1.0F) {
            this.level = Math.min(1.0F, this.level + 1.0F / FADE);
        }
        double grow = Math.max(0.0, Math.min(1.0, this.swell.getAsDouble()));
        this.f_119573_ = this.full * this.level * (float) (1.0 + 0.5 * grow);
        this.f_119574_ = (float) (1.0 + 0.12 * grow);
    }
}
