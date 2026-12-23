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
package com.hexhaki.piece.client.gear;

import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.gear.GearSounds;
import com.hexhaki.piece.gear.NikaWake;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Gear 5's song, HexB1tDev's own (tools/nika_song.py): it starts {@link NikaWake#SONG} ticks into the awakening, so that its last great
 * hit falls on Gear 5 bursting out of the body ({@link NikaWake#TURN}), and rings on over the first steps in it. Everyone within
 * {@link NikaWake#SONG_REACH} blocks hears it, in both ears alike, softer with distance from the one who awakens; it follows them. It is
 * under the Players volume, holds Minecraft's own music off, and dies away at once if the awakening is cut short.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class NikaSong extends AbstractTickableSoundInstance {
    /** Ticks to die away when the awakening is cut short. */
    static final int FADE = 12;
    private static final Map<Integer, NikaSong> SONGS = new HashMap<>();

    private final int user;
    private final ClientLevel level;
    private double x;
    private double z;
    private int age;
    private int fading;
    private int asked;
    private float loud;

    private NikaSong(SoundEvent sound, int user, ClientLevel level, double x, double z) {
        super(sound, SoundSource.PLAYERS, SoundInstance.m_235150_());
        this.user = user;
        this.level = level;
        this.x = x;
        this.z = z;
        this.f_119574_ = 1.0F;
        this.f_119578_ = false;
        this.f_119579_ = 0;
        this.f_119580_ = SoundInstance.Attenuation.NONE;
        this.f_119582_ = true; // at the ear, not in the world
        this.place();
    }

    /** One starts, or is cut short (bx). */
    static void accept(S2CUoFx m) {
        NikaSong song = SONGS.remove(m.user());
        if (song != null) {
            song.fading = Math.max(1, song.fading);
        }
        Minecraft minecraft = Minecraft.m_91087_();
        SoundEvent sound = m.bx() > 0.0F || minecraft.f_91073_ == null ? null : PieceSounds.event(GearSounds.SONG);
        if (sound == null) {
            return;
        }
        song = new NikaSong(sound, m.user(), minecraft.f_91073_, m.x(), m.z());
        SONGS.put(m.user(), song);
        minecraft.m_91106_().m_120367_(song);
    }

    /** How loud the loudest song playing is here (0 to 1): the bosses' themes make room for it. */
    public static float heard() {
        float most = 0.0F;
        for (NikaSong song : SONGS.values()) {
            most = Math.max(most, song.loud);
        }
        return most;
    }

    /** Where the one who awakens is now, and how loud that is here. */
    private void place() {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer self = minecraft.f_91074_;
        Entity body = this.level.m_6815_(this.user);
        if (body != null) {
            this.x = body.m_20185_();
            this.z = body.m_20189_();
        }
        float fade = this.fading == 0 ? 1.0F : Math.max(0.0F, 1.0F - (float) this.fading / FADE);
        this.loud = self == null ? 0.0F : fade * NikaWake.songLoud(Math.hypot(self.m_20185_() - this.x, self.m_20189_() - this.z));
        this.f_119573_ = this.loud;
    }

    @Override
    public void m_7788_() {
        this.age++;
        if (this.fading > 0 && ++this.fading > FADE || this.age > NikaWake.SONG_LENGTH || Minecraft.m_91087_().f_91073_ != this.level) {
            this.loud = 0.0F;
            this.f_119573_ = 0.0F;
            this.m_119609_();
            return;
        }
        this.place();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SONGS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        // over, or never taken by the engine (the Players volume at nothing)
        SONGS.values().removeIf(song -> song.m_7801_() || ++song.asked > 5 && !minecraft.m_91106_().m_120403_(song));
        if (heard() > 0.0F) {
            minecraft.m_91397_().m_120186_();
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        SONGS.clear();
    }
}
