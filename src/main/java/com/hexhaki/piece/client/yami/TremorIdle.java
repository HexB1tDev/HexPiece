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
package com.hexhaki.piece.client.yami;

import com.hexhaki.HexHaki;
import com.hexhaki.piece.client.FirstPersonLight;
import com.hexhaki.piece.client.StanceLayer;
import com.hexhaki.piece.client.fx.Tumbles;
import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.style.StyleRig;
import com.hexhaki.piece.yami.DarkArt;
import com.hexhaki.piece.yami.Ink;
import com.hexhaki.piece.yami.TremorArt;
import com.hexhaki.piece.yami.TremorClock;
import com.hexhaki.piece.yami.YamiSounds;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Whoever has the darkness and the tremor and nothing to do: after a moment of standing still both hands come up, the one black, the quake
 * turning in the other; they look at the one, at the other, and laugh ({@link #CLIP}, tools/tremor_anims.py), over and over until they
 * take a step, look round, take something in their hand or do anything at all. Every client sees to it for every eater near it, on a layer of
 * its own under everything the fruit plays. Nothing is told to the server.
 */
public final class TremorIdle {
    private static final ResourceLocation LAYER = HexHaki.id("piece_tremor_idle");
    /** Over the styles' stances (850), under the original's Haki (900). */
    private static final int PRIORITY = 860;
    public static final String CLIP = "yami_quake_idle";
    private static final int FADE = 6;
    /** Ticks they stand still before it, and how far they may turn their head meanwhile, and during it (degrees). */
    private static final int WAITS = 50;
    private static final float TURNS = 4.0F;
    private static final float LOOKS = 24.0F;

    private static final class Still {
        int ticks;
        float yaw;
        float pitch;
        /** Since when both hands are up (-1: they are not), and until when what was in them goes out. */
        long since = -1;
        long over = -1;
        ModifierLayer<IAnimation> layer;
    }

    private static final Map<Integer, Still> ALL = new HashMap<>();

    private TremorIdle() {
    }

    static boolean any() {
        return !ALL.isEmpty();
    }

    static void clear() {
        ALL.values().forEach(TremorIdle::lowered);
        ALL.clear();
    }

    /** Their hands go down. The clip goes round and never ends by itself: whoever is let go of here is let go of by it as well. */
    private static void lowered(Still still) {
        if (still.layer != null) {
            still.layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(FADE, Ease.INOUTQUAD), null);
            still.layer = null;
        }
    }

    @SuppressWarnings("unchecked")
    private static ModifierLayer<IAnimation> layer(AbstractClientPlayer player) {
        PlayerAnimationAccess.PlayerAssociatedAnimationData data = PlayerAnimationAccess.getPlayerAssociatedData(player);
        if (data.get(LAYER) instanceof ModifierLayer<?> layer) {
            return (ModifierLayer<IAnimation>) layer;
        }
        ModifierLayer<IAnimation> layer = new ModifierLayer<>();
        PlayerAnimationAccess.getPlayerAnimLayer(player).addAnimLayer(PRIORITY, layer);
        data.set(LAYER, layer);
        return layer;
    }

    /** Whether {@code player} has nothing in their hands and nothing to do, and has not moved since the last tick. */
    private static boolean rests(AbstractClientPlayer player) {
        double dx = player.m_20185_() - player.f_19854_;
        double dy = player.m_20186_() - player.f_19855_;
        double dz = player.m_20189_() - player.f_19856_;
        return player.m_6084_() && !player.m_5833_() && !player.m_20159_() && !player.m_20145_() && player.m_20096_() && dx * dx + dy * dy + dz * dz < 1.0E-5
            && player.m_21205_().m_41619_() && !player.m_6117_() && !player.m_6147_() && !player.f_20911_ && player.f_20916_ <= 0 && player.m_20089_() == Pose.STANDING
            && !StanceLayer.combat(player.m_19879_()) && com.hexhaki.fruit.client.FruitAnimations.clip(player) == null && !Tumbles.out(player.m_19879_(), 0.0F)
            && !TremorFilm.flying(player.m_19879_()) && !com.hexhaki.piece.client.BodyLock.elsewhere();
    }

    private static float turned(AbstractClientPlayer player, Still still) {
        return (float) Math.max(Math.abs(Math.IEEEremainder(player.m_146908_() - still.yaw, 360.0)), Math.abs(player.m_146909_() - still.pitch));
    }

    static void tick() {
        ClientLevel level = YamiFx.level();
        ALL.entrySet().removeIf(e -> {
            YamiFx.Eater eater = YamiFx.EATERS.get(e.getKey());
            if (eater != null && eater.tremor && level.m_6815_(e.getKey()) instanceof AbstractClientPlayer) {
                return false;
            }
            lowered(e.getValue()); // (the tremor taken from them, or gone out of sight, with their hands up)
            return true;
        });
        for (Map.Entry<Integer, YamiFx.Eater> e : YamiFx.EATERS.entrySet()) {
            Entity entity = e.getValue().tremor ? level.m_6815_(e.getKey()) : null;
            if (!(entity instanceof AbstractClientPlayer player)) {
                continue;
            }
            Still still = ALL.computeIfAbsent(e.getKey(), k -> new Still());
            boolean rests = rests(player);
            if (still.since >= 0) {
                if (!rests || layer(player) != still.layer || turned(player, still) > LOOKS) {
                    lowered(still);
                    still.since = -1;
                    still.over = YamiFx.clock();
                    still.ticks = 0;
                } else {
                    laughs(level, player, still);
                }
                continue;
            }
            if (!rests || turned(player, still) > TURNS) {
                still.ticks = 0;
                still.yaw = player.m_146908_();
                still.pitch = player.m_146909_();
                continue;
            }
            if (++still.ticks >= WAITS) {
                KeyframeAnimation clip = PlayerAnimationRegistry.getAnimation(HexHaki.id(CLIP));
                if (clip != null) {
                    still.layer = layer(player);
                    still.layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(FADE, Ease.INOUTQUAD), new KeyframeAnimationPlayer(clip));
                    still.since = YamiFx.clock();
                    still.over = -1;
                }
            }
        }
    }

    private static void laughs(ClientLevel level, AbstractClientPlayer player, Still still) {
        long t = YamiFx.clock() - still.since;
        if (TremorClock.idle(t) == TremorClock.IDLE_LAUGHS && !YamiFx.firstPerson(player.m_19879_())) {
            SoundEvent laugh = ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.m_214293_("hexhaki",
                YamiSounds.chuckle(com.hexhaki.piece.client.PieceClient.gender(player.m_19879_()).female())));
            if (laugh != null) {
                level.m_7785_(player.m_20185_(), player.m_20188_(), player.m_20189_(), laugh, SoundSource.PLAYERS, 0.9F, 1.0F, false);
            }
        }
    }

    /** How much of what is in {@code id}'s idle hands is there (0 to 1). */
    static double shown(int id, float partial) {
        Still still = ALL.isEmpty() ? null : ALL.get(id);
        if (still == null) {
            return 0.0;
        }
        double now = YamiFx.clock() + partial;
        if (still.since >= 0) {
            double k = Math.min(1.0, (now - still.since) / TremorClock.IDLE_UP);
            return k * k;
        }
        return still.over < 0 ? 0.0 : Math.max(0.0, 1.0 - (now - still.over) / FADE);
    }

    /** How far into {@link #CLIP} {@code id}'s idle hands are; below 0: they are down. */
    static double into(int id, float partial) {
        Still still = ALL.isEmpty() ? null : ALL.get(id);
        return still == null || still.since < 0 ? -1.0 : TremorClock.idle(YamiFx.clock() - still.since + partial);
    }

    static void draw(ClientLevel level, Ink ink, TremorPass glass, Vec3 cam, float partial, double time) {
        for (int id : ALL.keySet()) {
            double k = shown(id, partial);
            double into = into(id, partial);
            if (k <= 0.02 || into < 0.0 || !(level.m_6815_(id) instanceof AbstractClientPlayer player) || YamiFx.firstPerson(id) || player.m_20182_().m_82557_(cam) > 64.0 * 64.0) {
                continue;
            }
            float[][] pose = StylePoser.sample(CLIP, (float) into);
            double[] elbow = FirstPersonLight.point(player, pose, StyleRig.RIGHT_ARM, 0.0, 0.5, cam, partial);
            double[] right = FirstPersonLight.point(player, pose, StyleRig.RIGHT_ARM, 0.0, 0.96, cam, partial);
            double[] over = FirstPersonLight.point(player, pose, StyleRig.RIGHT_ARM, 4.0, 0.96, cam, partial);
            double[] left = FirstPersonLight.point(player, pose, StyleRig.LEFT_ARM, 0.0, TremorClock.FIST, cam, partial);
            int seed = id * 17 + 3;
            DarkArt.glove(ink, elbow[0], elbow[1], elbow[2], right[0], right[1], right[2], over[0] - right[0], over[1] - right[1], over[2] - right[2], 0.142 * Math.min(1.0, 0.8 + 0.2 * k), 0.0,
                time, seed + 1);
            TremorArt.plume(ink, elbow[0], elbow[1], elbow[2], right[0], right[1], right[2], 0.80 * k, time, seed);
            TremorArt.bubble(TremorFx.HAKI.whose(TremorFx.rim(id)), glass, left[0], left[1], left[2], TremorClock.IDLE * k, 0.0, time, seed);
        }
    }
}
