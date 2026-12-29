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

import com.hexhaki.piece.Loaded;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What a player waits for on land that may not be there yet: a far stronghold, a find, a town. The land is asked for and made beside the
 * running world, and only once it is there does what was waiting for it happen. Looking at one of its blocks at once would hold every
 * player's world up until it is made, seconds on land nobody has seen.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
final class Crossing {
    private static final TicketType<Integer> HELD = TicketType.m_9465_("hexpiece_crossing", Integer::compare, 100);
    /** Chunks asked for round the one that is waited for; how often they are asked for again, and how long they are waited for (ticks). */
    private static final int ROUND = 2;
    static final int AGAIN = 40;
    static final int LONGEST = 1_200;
    private static final List<Way> WAYS = WorldMemory.of(new ArrayList<>());

    /** One player's wait for the chunk (cx, cz); a journey takes the place of the one before it. */
    private static final class Way {
        final UUID who;
        final ServerLevel level;
        final int cx;
        final int cz;
        final boolean journey;
        final Consumer<ServerPlayer> then;
        int age;

        Way(UUID who, ServerLevel level, int cx, int cz, boolean journey, Consumer<ServerPlayer> then) {
            this.who = who;
            this.level = level;
            this.cx = cx;
            this.cz = cz;
            this.journey = journey;
            this.then = then;
        }
    }

    private Crossing() {
    }

    /** {@code player} on the way to (x, z): {@code then} sets them down as soon as the land there is ready. */
    static void to(ServerPlayer player, ServerLevel level, double x, double z, Consumer<ServerPlayer> then) {
        WAYS.removeIf(w -> w.journey && w.who.equals(player.m_20148_()));
        wait(player, level, x, z, true, then);
    }

    /** {@code then} done for {@code player} as soon as the land at (x, z) is ready, wherever they are by then. */
    static void once(ServerPlayer player, ServerLevel level, double x, double z, Consumer<ServerPlayer> then) {
        wait(player, level, x, z, false, then);
    }

    private static void wait(ServerPlayer player, ServerLevel level, double x, double z, boolean journey, Consumer<ServerPlayer> then) {
        WAYS.add(new Way(player.m_20148_(), level, (int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4, journey, then));
        hold(level, x, z);
    }

    /** The land round (x, z) asked for, and kept for five seconds. */
    static void hold(ServerLevel level, double x, double z) {
        hold(level, (int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4);
    }

    private static void hold(ServerLevel level, int cx, int cz) {
        level.m_7726_().m_8387_(HELD, new ChunkPos(cx, cz), ROUND, 1);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || WAYS.isEmpty()) {
            return;
        }
        for (Way w : new ArrayList<>(WAYS)) { // what is waiting may ask for the next place as it is done
            ServerPlayer player = w.level.m_7654_().m_6846_().m_11259_(w.who);
            if (player == null) {
                WAYS.remove(w);
            } else if (Loaded.chunk(w.level, w.cx, w.cz)) {
                WAYS.remove(w);
                w.then.accept(player);
            } else if (++w.age >= LONGEST) {
                WAYS.remove(w);
                if (w.journey) {
                    Say.to(player, Say.Look.NOTE, "", "The land there is not ready yet. Try again in a while.");
                }
            } else if (w.age % AGAIN == 0) {
                hold(w.level, w.cx, w.cz);
            }
        }
    }
}
