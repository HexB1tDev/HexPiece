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
package com.hexhaki.piece.server;

import com.hexhaki.gameplay.HakiServerController;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A clip held only as long as its move lasts. Several moves borrow a longer clip for its pose (an arm raised, a crouch under a weight, a
 * ride, a lunge): played on its own it would carry on well after the move had ended. A clip played through {@link #play} is faded out
 * when its move's time is up, unless another clip has been played on the player since (that one then runs its own course).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ClipHold {
    /** How long a held clip fades out over when its move ends (ticks). */
    static final int FADE = 4;

    private record Held(String clip, long until) {
    }

    private static final Map<UUID, Held> HELD = WorldMemory.of(new HashMap<>());

    private ClipHold() {
    }

    /** {@code clip} played on {@code player} for {@code ticks}, then faded out. */
    public static void play(ServerPlayer player, String clip, int ticks) {
        HELD.put(player.m_20148_(), new Held(clip, player.m_9236_().m_46467_() + Math.max(1, ticks)));
        HakiServerController.animate(player, clip, 1);
    }

    /** Whether {@code player} has a clip held now, and which. */
    public static String held(ServerPlayer player) {
        Held h = HELD.isEmpty() ? null : HELD.get(player.m_20148_());
        return h == null ? null : h.clip();
    }

    /** Every clip the server plays on a player (ConquerorAura.moved): another clip ends the hold and runs its own course. */
    public static void played(ServerPlayer player, String clip) {
        if (HELD.isEmpty()) {
            return;
        }
        Held h = HELD.get(player.m_20148_());
        if (h != null && !h.clip().equals(clip)) {
            HELD.remove(player.m_20148_());
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || HELD.isEmpty() || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Held h = HELD.get(player.m_20148_());
        if (h == null || player.m_9236_().m_46467_() < h.until()) {
            return;
        }
        HELD.remove(player.m_20148_());
        HakiServerController.animate(player, "__clear__", FADE);
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        HELD.remove(event.getEntity().m_20148_());
    }
}
