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
package com.hexhaki.piece.client.boss;

import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.boss.BossSounds;
import com.hexhaki.piece.npc.Kraken;
import com.hexhaki.piece.npc.KrakenTentacle;
import com.hexhaki.piece.npc.LegendBoss;
import com.hexhaki.piece.npc.RedDragon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.8.7: each boss's own theme looped while it lives: Pyrrhax's theme while Pyrrhax lives near, the Kraken's while the Kraken (or one of
 * its tentacles) does (boss/BossSounds' themes, the owner's own music: tools/boss_sounds.py made each a seamless loop).
 * Music, heard the same everywhere (stereo, unattenuated, under the game's Music volume): it rises over {@link #FADE_IN} ticks as the boss
 * comes (spawned, or come within {@link #RANGE}), goes round for as long as it lives, and dies away over {@link #FADE_OUT} ticks once it
 * is dead, gone or left behind. One theme at a time, the nearest boss's: another boss nearer takes over (the one fading out as the other
 * rises). Each client its own: everyone near a boss hears its theme. Minecraft's own music is held off while it plays (MusicManager's
 * stop each tick: its next song waits its longest gap, as after any song), so the two never play over one another.
 *
 * <p>5.8.9: it starts silent (its fade in begins at nothing), which the sound engine refuses for any sound that does not say it may
 * ({@link #m_7784_}: without it no theme ever played); a theme the engine still drops (no free channel, the engine reloading) is asked
 * for again after {@link #RETRY} ticks.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class BossTheme extends AbstractTickableSoundInstance {
    /** How near a boss is heard (blocks): about as far as the client sees it. */
    static final double RANGE = 128.0;
    /** Ticks to rise as the boss comes and to die away after. */
    static final int FADE_IN = 40;
    static final int FADE_OUT = 70;
    /** How loud it is played (the clip is levelled: tools/boss_sounds.THEME). */
    static final float VOLUME = 1.0F;
    /** Ticks after asking for it by which a theme is playing, or is asked for again. */
    static final int RETRY = 20;

    private static BossTheme playing;
    private static int asked;

    final String event;
    private float level;
    private boolean ending;

    private BossTheme(SoundEvent sound, String event) {
        super(sound, SoundSource.MUSIC, SoundInstance.m_235150_());
        this.event = event;
        this.f_119573_ = 0.0F;
        this.f_119574_ = 1.0F;
        this.f_119578_ = true;
        this.f_119579_ = 0;
        this.f_119580_ = SoundInstance.Attenuation.NONE;
        this.follow();
    }

    /** The theme a boss plays: Pyrrhax's, the Kraken's (its tentacles', nearer than its body, are its own), or none. */
    static String theme(LegendBoss boss) {
        if (boss instanceof RedDragon) {
            return BossSounds.THEME_PYRRHAX;
        }
        return boss instanceof Kraken || boss instanceof KrakenTentacle ? BossSounds.THEME_KRAKEN : null;
    }

    /** It may start silent: it rises from nothing (the sound engine never starts a silent sound that does not say so). */
    @Override
    public boolean m_7784_() {
        return true;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        String wanted = null;
        if (player != null && minecraft.f_91073_ != null && !BossWatch.none()) {
            LegendBoss boss = BossWatch.nearest(player, RANGE);
            wanted = boss == null ? null : theme(boss);
        }
        if (playing != null && !playing.ending && ++asked > RETRY && !minecraft.m_91106_().m_120403_(playing)) {
            playing = null; // the engine dropped it: asked for again below
        }
        if (playing != null && (playing.ending || !playing.event.equals(wanted))) {
            playing.ending = true;
            if (playing.m_7801_()) {
                playing = null;
            }
        }
        if (wanted != null && (playing == null || playing.ending)) {
            SoundEvent sound = PieceSounds.event(wanted);
            if (sound != null) {
                // the one fading out goes on fading by itself
                playing = new BossTheme(sound, wanted);
                asked = 0;
                minecraft.m_91106_().m_120367_(playing);
            }
        }
        if (playing != null && !playing.ending) {
            minecraft.m_91397_().m_120186_();
        }
    }

    void follow() {
        LocalPlayer player = Minecraft.m_91087_().f_91074_;
        if (player != null) {
            this.f_119575_ = player.m_20185_();
            this.f_119576_ = player.m_20186_();
            this.f_119577_ = player.m_20189_();
        }
    }

    @Override
    public void m_7788_() {
        if (this.ending) {
            this.level -= 1.0F / FADE_OUT;
            if (this.level <= 0.0F) {
                this.f_119573_ = 0.0F;
                this.m_119609_();
                return;
            }
        } else if (this.level < 1.0F) {
            this.level = Math.min(1.0F, this.level + 1.0F / FADE_IN);
        }
        this.f_119573_ = VOLUME * ease(this.level);
        this.follow();
    }

    /** A smooth rise and fall (the ear hears a straight one jump in and drag out). */
    static float ease(float t) {
        float k = Math.max(0.0F, Math.min(1.0F, t));
        return k * k * (3.0F - 2.0F * k);
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        if (playing != null) {
            playing.ending = true;
            playing = null;
        }
    }
}
