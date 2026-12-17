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
package com.hexhaki.piece.client.phoenix;

import com.hexhaki.HexHaki;
import com.hexhaki.piece.phoenix.PhoenixRules;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The half form flies as it moves, on a layer of its own under the moves' clips (its clips tools/phoenix_anims.py): hanging in the air it
 * hovers (phoenix_semi_hover), flying on it cruises leaning into the flight (phoenix_semi_fly), sprinting it streaks all but flat
 * (phoenix_semi_fast), coming down it glides (phoenix_semi_glide); never the walk's swinging legs, since the half form does not walk. A
 * new way of flying is taken only once it has held {@link #SETTLE} ticks (no flicker between two), faded in over {@link #FADE}; the form
 * gone, the layer fades out. Every client picks the same from the same movement.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class PhoenixFlight {
    static final ResourceLocation LAYER = HexHaki.id("piece_phoenix_flight");
    /** Under the moves' own clips (900: Majestic Kick's kick shows over the flight), over the fighting stance (850). */
    static final int PRIORITY = 870;
    static final int FADE = 6;
    static final int SETTLE = 4;
    /** Blocks a tick: under this the flier hangs (hovers); a sprint over {@link #FAST} streaks; falling faster than {@link #FALL} glides. */
    static final double STILL = 0.1;
    static final double FAST = 0.55;
    static final double FALL = -0.2;

    private static final Map<Integer, String> PLAYING = new HashMap<>();
    private static final Map<Integer, String> WANTED = new HashMap<>();
    private static final Map<Integer, Integer> HELD = new HashMap<>();

    private PhoenixFlight() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            PLAYING.clear();
            WANTED.clear();
            HELD.clear();
            return;
        }
        if (PhoenixFx.ENTRIES.isEmpty() && PLAYING.isEmpty()) {
            return;
        }
        Set<Integer> flying = new HashSet<>();
        for (Map.Entry<Integer, PhoenixFx.Entry> e : PhoenixFx.ENTRIES.entrySet()) {
            int phase = e.getValue().phase;
            if (phase != PhoenixRules.SEMI_IN && phase != PhoenixRules.SEMI || !(level.m_6815_(e.getKey()) instanceof AbstractClientPlayer player)) {
                continue;
            }
            int id = e.getKey();
            flying.add(id);
            String want = choose(player);
            if (!want.equals(WANTED.get(id))) {
                WANTED.put(id, want);
                HELD.put(id, 0);
            } else {
                HELD.merge(id, 1, Integer::sum);
            }
            String now = PLAYING.get(id);
            if (now == null || !now.equals(want) && HELD.getOrDefault(id, 0) >= SETTLE) {
                play(player, want);
                PLAYING.put(id, want);
            }
        }
        for (Iterator<Map.Entry<Integer, String>> it = PLAYING.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Integer, String> e = it.next();
            if (!flying.contains(e.getKey())) {
                if (level.m_6815_(e.getKey()) instanceof AbstractClientPlayer player) {
                    layer(player).replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(FADE, Ease.INOUTQUAD), null);
                }
                WANTED.remove(e.getKey());
                HELD.remove(e.getKey());
                it.remove();
            }
        }
    }

    /** How {@code player} flies now, by its last tick's movement and whether it sprints. */
    static String choose(AbstractClientPlayer player) {
        double dx = player.m_20185_() - player.f_19790_;
        double dy = player.m_20186_() - player.f_19791_;
        double dz = player.m_20189_() - player.f_19792_;
        double h = Math.sqrt(dx * dx + dz * dz);
        if (player.m_20142_() && h > FAST) {
            return "phoenix_semi_fast";
        }
        if (h < STILL) {
            return "phoenix_semi_hover";
        }
        if (dy < FALL) {
            return "phoenix_semi_glide";
        }
        return "phoenix_semi_fly";
    }

    static void play(AbstractClientPlayer player, String name) {
        KeyframeAnimation data = PlayerAnimationRegistry.getAnimation(HexHaki.id(name));
        if (data == null) {
            return;
        }
        layer(player).replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(FADE, Ease.INOUTQUAD),
            new LookAhead(new KeyframeAnimationPlayer(data).setFirstPersonMode(FirstPersonMode.NONE)));
    }

    /**
     * A flight clip leans the whole body over (phoenix_semi_fly 38 degrees, phoenix_semi_fast 64), and the head, never keyed (the player's
     * own look), would go over with it and look at the floor: this plays the clip as it is and tips the head back up by the body's own
     * pitch at that moment (added to the look, never replacing it), so a level look looks ahead.
     */
    static final class LookAhead implements IAnimation {
        private final IAnimation clip;

        LookAhead(IAnimation clip) {
            this.clip = clip;
        }

        @Override
        public void tick() {
            this.clip.tick();
        }

        @Override
        public boolean isActive() {
            return this.clip.isActive();
        }

        @Override
        public Vec3f get3DTransform(String modelName, TransformType type, float tickDelta, Vec3f value0) {
            Vec3f value = this.clip.get3DTransform(modelName, type, tickDelta, value0);
            if (type != TransformType.ROTATION || !"head".equals(modelName)) {
                return value;
            }
            Vec3f body = this.clip.get3DTransform("body", TransformType.ROTATION, tickDelta, Vec3f.ZERO);
            return new Vec3f(value.getX() + body.getX(), value.getY(), value.getZ());
        }

        @Override
        public void setupAnim(float tickDelta) {
            this.clip.setupAnim(tickDelta);
        }
    }

    /** The player's flight layer, made once per player. */
    @SuppressWarnings("unchecked")
    static ModifierLayer<IAnimation> layer(AbstractClientPlayer player) {
        PlayerAnimationAccess.PlayerAssociatedAnimationData data = PlayerAnimationAccess.getPlayerAssociatedData(player);
        IAnimation existing = data.get(LAYER);
        if (existing instanceof ModifierLayer<?> layer) {
            return (ModifierLayer<IAnimation>) layer;
        }
        ModifierLayer<IAnimation> layer = new ModifierLayer<>();
        PlayerAnimationAccess.getPlayerAnimLayer(player).addAnimLayer(PRIORITY, layer);
        data.set(LAYER, layer);
        return layer;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        PLAYING.clear();
        WANTED.clear();
        HELD.clear();
    }
}
