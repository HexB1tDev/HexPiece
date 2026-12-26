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
package com.hexhaki.piece.client.suna;

import com.hexhaki.piece.PieceSounds;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * The sound of sand that lasts (a vortex, a pit, a flight): a loop that goes where the sand goes, rising from quiet as it begins and
 * dying away over {@link #FADE} ticks once it is over, however it ended.
 */
final class SandSound extends AbstractTickableSoundInstance {
    static final int FADE = 8;
    private final Supplier<Vec3> where;
    private final BooleanSupplier on;
    private final float full;
    private float level = 0.15F;
    private boolean over;

    private SandSound(SoundEvent event, Supplier<Vec3> where, float volume, BooleanSupplier on) {
        super(event, SoundSource.PLAYERS, SoundInstance.m_235150_());
        this.where = where;
        this.on = on;
        this.full = volume;
        this.f_119573_ = volume * this.level;
        this.f_119574_ = 1.0F;
        this.f_119578_ = true;
        this.f_119579_ = 0;
        this.f_119580_ = SoundInstance.Attenuation.LINEAR;
        this.place();
    }

    /** Plays {@code name} at {@code where}, asked every tick, while {@code on} holds. */
    static void play(String name, Supplier<Vec3> where, float volume, BooleanSupplier on) {
        SoundEvent event = PieceSounds.event(name);
        if (event != null) {
            Minecraft.m_91087_().m_91106_().m_120367_(new SandSound(event, where, volume, on));
        }
    }

    private void place() {
        Vec3 at = this.where.get();
        if (at != null) {
            this.f_119575_ = at.f_82479_;
            this.f_119576_ = at.f_82480_;
            this.f_119577_ = at.f_82481_;
        }
    }

    @Override
    public void m_7788_() {
        this.over = this.over || !this.on.getAsBoolean();
        this.level = Math.min(1.0F, this.level + (this.over ? -1.0F : 1.0F) / FADE);
        if (this.level <= 0.0F) {
            this.f_119573_ = 0.0F;
            this.m_119609_();
            return;
        }
        this.f_119573_ = this.full * this.level;
        if (!this.over) {
            this.place();
        }
    }
}
