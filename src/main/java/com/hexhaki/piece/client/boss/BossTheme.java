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
import com.hexhaki.piece.boss.ThemeRules;
import com.hexhaki.piece.client.gear.NikaSong;
import com.hexhaki.piece.client.haki.RageFx;
import com.hexhaki.piece.network.S2CBossTheme;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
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
 * The legendary bosses' themes on this client: Pyrrhax's while Pyrrhax lives within reach, the Kraken's while the Kraken does
 * (boss/BossSounds' themes, HexB1tDev's own music: tools/boss_sounds.py made each a seamless loop). Where the bosses are is the server's
 * word (server/BossMusic, every second), never whether this client has them loaded: a theme carries much farther than its boss is seen.
 *
 * <p>Heard in both ears alike, as the game plays its own music (no place in the world), louder the nearer the boss
 * ({@link ThemeRules#loud}): it rises over {@link #FADE_IN} ticks, goes round for as long as the boss lives, and dies away over
 * {@link #FADE_OUT} ticks once it is dead, gone or left behind. One theme at a time, the nearest boss's. It is under the Hostile Creatures
 * volume with the boss's other sounds, not under Music, which many players keep silent. Minecraft's own music is held off meanwhile
 * (MusicManager's stop each tick), and Gear 5's song (NikaSong) is let through over it.
 *
 * <p>It starts silent, which the sound engine refuses for any sound that does not say it may ({@link #m_7784_}). One the engine drops (its
 * sounds reloaded) is asked for again after {@link #RETRY} ticks; one it never took is asked for as a whole recording instead of a stream:
 * the engine keeps only a few channels for streams, and other ambience and music may hold them all.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class BossTheme extends AbstractTickableSoundInstance {
    /** Ticks to rise as the boss comes and to die away after. */
    static final int FADE_IN = 40;
    static final int FADE_OUT = 70;
    /** How much of the way to where its boss's distance puts it the loudness goes each tick. */
    static final float FOLLOW = 0.08F;
    /** What is left of it under Gear 5's song. */
    static final float UNDER = 0.15F;
    /** Ticks after asking for it by which a theme is playing, or is asked for again. */
    static final int RETRY = 10;

    /** The bosses the server last told of: whose theme, where, when (this client's ticks). */
    private record Heard(int theme, double x, double z, int at) {
    }

    private static final Map<Integer, Heard> BOSSES = new HashMap<>();
    private static ClientLevel where;

    static {
        com.hexhaki.piece.client.ClientMemory.holds(() -> where = null);
    }

    private static int clock;
    /** The boss whose theme plays (its id), or none. */
    private static Integer whose;
    private static BossTheme playing;
    private static int asked;
    /** The engine had no stream to spare: the themes are played whole until this world is left. */
    private static boolean whole;

    final int theme;
    private float level;
    private float loud;
    private float wanted;
    private boolean ending;

    private BossTheme(SoundEvent sound, int theme, float loud) {
        super(sound, SoundSource.HOSTILE, SoundInstance.m_235150_());
        this.theme = theme;
        this.loud = loud;
        this.wanted = loud;
        this.f_119573_ = 0.0F;
        this.f_119574_ = 1.0F;
        this.f_119578_ = true;
        this.f_119579_ = 0;
        this.f_119580_ = SoundInstance.Attenuation.NONE;
        this.f_119582_ = true; // at the ear, not in the world
    }

    /** It may start silent: it rises from nothing (the sound engine never starts a silent sound that does not say so). */
    @Override
    public boolean m_7784_() {
        return true;
    }

    /** Where a boss is now, or that it is no more (server/BossMusic). */
    public static void accept(S2CBossTheme m) {
        if (ThemeRules.event(m.theme()) == null) {
            BOSSES.remove(m.boss());
        } else {
            BOSSES.put(m.boss(), new Heard(m.theme(), m.x(), m.z(), clock));
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || BOSSES.isEmpty() && playing == null) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        if (minecraft.f_91073_ != where || player == null) {
            where = minecraft.f_91073_;
            BOSSES.clear();
        }
        if (!minecraft.m_91104_()) {
            clock++;
        }
        BOSSES.values().removeIf(boss -> clock - boss.at > ThemeRules.STALE);
        double away = nearest(player);
        int theme = whose == null ? ThemeRules.NONE : BOSSES.get(whose).theme;
        if (RageFx.holds()) {
            return; // nothing is heard while the world falls silent round its own player; it is asked for again after
        }
        if (playing != null && !playing.ending && ++asked > RETRY && !minecraft.m_91106_().m_120403_(playing)) {
            // never taken: no channel left for a stream; dropped later: the engine's sounds were loaded anew
            whole |= asked == RETRY + 1 && minecraft.f_91066_.m_92147_(SoundSource.HOSTILE) > 0.0F
                && minecraft.f_91066_.m_92147_(SoundSource.MASTER) > 0.0F; // turned down to nothing, the engine takes none either way
            playing = null;
        }
        if (playing != null && (playing.ending || playing.theme != theme)) {
            playing.ending = true;
            if (playing.m_7801_()) {
                playing = null;
            }
        }
        if (theme != ThemeRules.NONE && (playing == null || playing.ending)) {
            String name = ThemeRules.event(theme);
            SoundEvent sound = PieceSounds.event(whole ? name + BossSounds.WHOLE : name);
            if (sound != null) {
                // the one fading out goes on fading by itself
                playing = new BossTheme(sound, theme, ThemeRules.loud(away));
                asked = 0;
                minecraft.m_91106_().m_120367_(playing);
            }
        }
        if (playing != null && !playing.ending) {
            playing.wanted = ThemeRules.loud(away) * (1.0F - (1.0F - UNDER) * NikaSong.heard());
            minecraft.m_91397_().m_120186_();
        }
    }

    /** Whose theme it is now ({@link #whose}): how far that boss is across the ground, or past every reach with none. */
    private static double nearest(LocalPlayer player) {
        double now = whose == null || !BOSSES.containsKey(whose) ? Double.POSITIVE_INFINITY : away(player, BOSSES.get(whose));
        if (now > ThemeRules.REACH) {
            whose = null;
        }
        for (Map.Entry<Integer, Heard> boss : BOSSES.entrySet()) {
            double d = away(player, boss.getValue());
            if (ThemeRules.takes(d, now)) {
                now = d;
                whose = boss.getKey();
            }
        }
        return now;
    }

    private static double away(LocalPlayer player, Heard boss) {
        return Math.hypot(player.m_20185_() - boss.x, player.m_20189_() - boss.z);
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
        this.loud += (this.wanted - this.loud) * FOLLOW;
        this.f_119573_ = this.loud * ease(this.level);
    }

    /** A smooth rise and fall (the ear hears a straight one jump in and drag out). */
    static float ease(float t) {
        float k = Math.max(0.0F, Math.min(1.0F, t));
        return k * k * (3.0F - 2.0F * k);
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        BOSSES.clear();
        whose = null;
        whole = false;
        if (playing != null) {
            playing.ending = true;
            playing = null;
        }
    }
}
