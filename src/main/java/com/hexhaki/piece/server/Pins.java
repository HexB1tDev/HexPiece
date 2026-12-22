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

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Bodies held in another's cutscene (Infinity Drive, Heaven's Demise): until their time is up they can use no fruit power and no
 * fighting style (server/CombatActions asks), and the move that holds them keeps them where its clip puts them. Each hold is set by
 * the move that makes it and cleared by it, or by its user's leaving, death or change of form.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Pins {
    private static final Map<Integer, Long> PINNED = WorldMemory.of(new HashMap<>());

    private Pins() {
    }

    /** {@code body} held until game tick {@code until}. */
    public static void pin(LivingEntity body, long until) {
        PINNED.put(body.m_19879_(), until);
    }

    public static void unpin(LivingEntity body) {
        if (body != null) {
            PINNED.remove(body.m_19879_());
        }
    }

    /** Whether {@code body} is held in a cutscene at game tick {@code now}. */
    public static boolean pinned(LivingEntity body, long now) {
        Long until = PINNED.get(body.m_19879_());
        if (until == null) {
            return false;
        }
        if (now >= until) {
            PINNED.remove(body.m_19879_());
            return false;
        }
        return true;
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        PINNED.clear();
    }
}
