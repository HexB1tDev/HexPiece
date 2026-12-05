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
    private float level;

    private ClashStormSound(SoundEvent event, double x, double y, double z, float volume, BooleanSupplier on,
                            java.util.function.DoubleSupplier swell) {
        super(event, SoundSource.PLAYERS, SoundInstance.m_235150_());
        this.on = on;
        this.swell = swell;
        this.full = volume;
        this.level = 0.1F;
        this.f_119573_ = volume * this.level;
        this.f_119574_ = 1.0F;
        this.f_119578_ = true;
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
            () -> Minecraft.m_91087_().m_91106_().m_120367_(new ClashStormSound(event, x, y, z, volume, on, swell)));
    }

    @Override
    public void m_7788_() {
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
