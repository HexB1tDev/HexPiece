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
package com.hexhaki.piece.client;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What the client keeps of the world it is in, let go of as that world is left (server/WorldMemory's other half). Its bodies are numbered
 * anew in the next world, so what was kept under a number would be drawn on somebody else there; and a body or a level kept by any name
 * holds the whole world it was in, every chunk of it, in memory for as long as it is kept.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ClientMemory {
    private static final List<Runnable> KEPT = new CopyOnWriteArrayList<>();
    private static final List<Runnable> HELD = new CopyOnWriteArrayList<>();

    private ClientMemory() {
    }

    /** {@code map}, emptied whenever a world is left. */
    public static <M extends Map<?, ?>> M of(M map) {
        KEPT.add(map::clear);
        return map;
    }

    /** {@code things}, emptied whenever a world is left. */
    public static <C extends Collection<?>> C of(C things) {
        KEPT.add(things::clear);
        return things;
    }

    /** {@code letGo} lets go of a body or a level: run whenever a level is, on the way to another dimension too. */
    public static void holds(Runnable letGo) {
        HELD.add(letGo);
    }

    /** The world is left: everything let go of; how many tables were emptied. */
    static int forget() {
        for (Runnable table : KEPT) {
            table.run();
        }
        released();
        return KEPT.size();
    }

    /** The level is left: whatever holds it lets go. */
    static void released() {
        for (Runnable one : HELD) {
            one.run();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void worldLeft(ClientPlayerNetworkEvent.LoggingOut event) {
        forget();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void levelLeft(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ClientLevel) { // (a singleplayer world's own server lets go of its levels through this event too)
            released();
        }
    }
}
