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
import com.hexhaki.piece.server.PhoenixMoves;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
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
 * After 4.8.2 (the owner: "we need better flying animations for the SEMI-Transformed state"): a human flying on the phoenix's wings
 * (server/PhoenixMoves.fly; known here by its wings held in the flight's pose, PhoenixMoveFx.WINGS) flies as it moves, on a layer of
 * its own over the fruits' (1100): hanging in the air it hovers (phoenix_fly_hover), flying on it cruises (phoenix_fly_cruise),
 * sprinting it streaks all but flat (phoenix_fly_fast), coming down it glides (phoenix_fly_glide); tools/phoenix_anims.py flight. A
 * new way of flying is taken only once it has held {@link #SETTLE} ticks (no flicker between two), faded in over {@link #FADE}; the
 * flight over, the layer fades out. Every client picks the same from the same movement.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class PhoenixFlightClient {
    static final ResourceLocation LAYER = HexHaki.id("piece_phoenix_flight");
    static final int PRIORITY = 1150;
    static final int FADE = 6;
    static final int SETTLE = 4;
    /** Blocks a tick: under this the flier hangs (hovers); a sprint over {@link #FAST} streaks; falling faster than {@link #FALL} glides. */
    static final double STILL = 0.12;
    static final double FAST = 0.6;
    static final double FALL = -0.2;

    private static final Map<Integer, String> PLAYING = new HashMap<>();
    private static final Map<Integer, String> WANTED = new HashMap<>();
    private static final Map<Integer, Integer> HELD = new HashMap<>();

    private PhoenixFlightClient() {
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
        if (PhoenixMoveFx.WINGS.isEmpty() && PLAYING.isEmpty()) {
            return;
        }
        Set<Integer> flying = new HashSet<>();
        for (Map.Entry<Integer, PhoenixMoveFx.Wings> e : PhoenixMoveFx.WINGS.entrySet()) {
            PhoenixMoveFx.Wings w = e.getValue();
            if (w.pose != PhoenixMoves.WINGS_FLIGHT || PhoenixFx.clock - w.start >= w.ticks) {
                continue;
            }
            if (!(level.m_6815_(e.getKey()) instanceof AbstractClientPlayer player)) {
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
    /**
     * 4.9.2: how far over (degrees, forward) the body leans in the flight clip {@code id} plays now (tools/phoenix_anims.py flight: hover
     * 4, cruise 40, fast 66, glide 36; 0 none): the arms' wings fold toward its tail by it (client/phoenix/PhoenixFx.armWings).
     */
    public static float lean(int id) {
        String name = PLAYING.get(id);
        if (name == null) {
            return 0.0F;
        }
        return switch (name) {
            case "phoenix_fly_hover" -> 4.0F;
            case "phoenix_fly_cruise" -> 40.0F;
            case "phoenix_fly_fast" -> 66.0F;
            case "phoenix_fly_glide" -> 36.0F;
            default -> 0.0F;
        };
    }

    static String choose(AbstractClientPlayer player) {
        double dx = player.m_20185_() - player.f_19790_;
        double dy = player.m_20186_() - player.f_19791_;
        double dz = player.m_20189_() - player.f_19792_;
        double h = Math.sqrt(dx * dx + dz * dz);
        if (player.m_20142_() && h > FAST) {
            return "phoenix_fly_fast";
        }
        if (h < STILL) {
            return "phoenix_fly_hover";
        }
        if (dy < FALL) {
            return "phoenix_fly_glide";
        }
        return "phoenix_fly_cruise";
    }

    static void play(AbstractClientPlayer player, String name) {
        KeyframeAnimation data = PlayerAnimationRegistry.getAnimation(HexHaki.id(name));
        if (data == null) {
            return;
        }
        // 4.8.4: the head tipped back up by the clip's lean (client/phoenix/HeadAhead): it looks ahead, not at the floor
        layer(player).replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(FADE, Ease.INOUTQUAD),
            new HeadAhead(new KeyframeAnimationPlayer(data).setFirstPersonMode(FirstPersonMode.NONE)));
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
