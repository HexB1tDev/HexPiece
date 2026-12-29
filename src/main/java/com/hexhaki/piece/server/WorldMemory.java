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

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What the server keeps in memory about the world it runs (moves under way, cooldowns, who was told what), all let go of as the world
 * closes. A game that opens one world after another is one program: what was kept of the first would hold its whole level in memory, and
 * its times, counted on the first world's clock, would stop things happening in the next. What must outlive the world is saved with it
 * instead (SavedData, a player's own data).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class WorldMemory {
    private static final List<Runnable> KEPT = new CopyOnWriteArrayList<>();
    private static final List<Map<?, Long>> TIMED = new CopyOnWriteArrayList<>();
    /** How far behind a time is of long ago (three days of the world), and how often they are looked for (ticks). */
    static final long OLD = 72_000L;
    static final long AGES = 6_000L;

    private WorldMemory() {
    }

    /** {@code map}, emptied whenever a world closes. */
    public static <M extends Map<?, ?>> M of(M map) {
        KEPT.add(map::clear);
        return map;
    }

    /** {@code things}, emptied whenever a world closes. */
    public static <C extends Collection<?>> C of(C things) {
        KEPT.add(things::clear);
        return things;
    }

    /**
     * {@code map}, of when something last was or next may be for one body or street, emptied whenever a world closes and rid of its old times
     * while it runs: a server up for weeks sees hundreds of thousands come and go. A time {@link #OLD} behind answers as none at all does.
     */
    public static <M extends Map<?, Long>> M times(M map) {
        TIMED.add(map);
        return of(map);
    }

    /** The times of long ago gone from every table of times; how many. */
    static int aged(long now) {
        int gone = 0;
        for (Map<?, Long> table : TIMED) {
            int had = table.size();
            table.values().removeIf(at -> at < now - OLD);
            gone += had - table.size();
        }
        return gone;
    }

    @SubscribeEvent
    public static void ages(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.level.f_46443_ && event.level.m_46472_() == Level.f_46428_ && event.level.m_46467_() % AGES == 0L) {
            aged(event.level.m_46467_());
        }
    }

    /** Everything let go of; how many tables were emptied. */
    static int forget() {
        for (Runnable table : KEPT) {
            table.run();
        }
        return KEPT.size();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void worldClosed(ServerStoppedEvent event) {
        forget();
    }
}
