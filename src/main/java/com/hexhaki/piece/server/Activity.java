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

import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 6.0.7: whether a player is at the game or away from it, and whether they are sailing. The sea's ships and sea beasts come up only
 * round a player who is sailing ({@link #sailing}: aboard a ship under sail and making way, the player at the controls within the last
 * {@link #IDLE_AFTER} ticks), so a ship left at anchor or a player away from the keyboard draws nothing out of the sea; and the sea's
 * warships take no idle player's ship for their foe.
 *
 * <p>A player is at the game while they turn their view (the turn the ship gives them as she comes about taken off), walk about her deck
 * or anywhere, or work what they ride (a helm held ahead, astern or over: fleet/FleetShip reads the same keys).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Activity {
    /** A player is idle once this long (ticks) without any input. */
    public static final long IDLE_AFTER = 1200L;
    /** A ship makes way at this speed or more (blocks a tick, either way; a third of her full sail's since 6.0.8). */
    public static final double UNDER_WAY = 0.04;
    /** How often the view and the place are looked at (ticks), and how much of a change counts (degrees, blocks). */
    static final int LOOK_EVERY = 10;
    static final double TURNED = 0.75;
    static final double WALKED = 0.6;

    /** What was last seen of a player. */
    static final class Seen {
        double yaw;
        double pitch;
        double x;
        double z;
        boolean onShip;
        long active;
    }

    private static final Map<UUID, Seen> SEEN = WorldMemory.of(new HashMap<>());

    private Activity() {
    }

    @SubscribeEvent
    public static void look(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.m_9236_() == null) {
            return;
        }
        long now = player.m_9236_().m_46467_();
        if ((now + player.m_19879_()) % LOOK_EVERY != 0) {
            return;
        }
        FleetShip ship = ship(player);
        // the view and the place as the player holds them: on a ship, against her heading and her deck, so her turning and her way
        // move nothing
        double yaw = player.m_146908_() - (ship == null ? 0.0 : Math.toDegrees(ship.frame.yaw));
        double x = player.m_20185_();
        double z = player.m_20189_();
        if (ship != null) {
            // her deck's own: across her (to starboard) and along her (aft), fleet/Frame's basis
            double dx = x - ship.frame.x;
            double dz = z - ship.frame.z;
            double h = ship.frame.yaw;
            x = -Math.cos(h) * dx - Math.sin(h) * dz;
            z = Math.sin(h) * dx - Math.cos(h) * dz;
        }
        Seen seen = SEEN.get(player.m_20148_());
        if (seen == null) {
            seen = new Seen();
            seen.active = now;
            SEEN.put(player.m_20148_(), seen);
        } else if (turned(seen.yaw, yaw) > TURNED || Math.abs(player.m_146909_() - seen.pitch) > TURNED
            || (ship != null || !player.m_20159_()) && Math.hypot(x - seen.x, z - seen.z) > WALKED && seen.onShip == (ship != null)
            || player.m_20159_() && (Math.abs(player.f_20902_) > 0.3F || Math.abs(player.f_20900_) > 0.3F)) {
            seen.active = now;
        }
        seen.yaw = yaw;
        seen.pitch = player.m_146909_();
        seen.x = x;
        seen.z = z;
        seen.onShip = ship != null;
    }

    /** How far apart two headings are (degrees, 0 to 180). */
    static double turned(double a, double b) {
        double d = ((a - b) % 360.0 + 540.0) % 360.0 - 180.0;
        return Math.abs(d);
    }

    /** Whether {@code player} has done anything within the last {@link #IDLE_AFTER} ticks. */
    public static boolean active(ServerPlayer player) {
        Seen seen = SEEN.get(player.m_20148_());
        if (seen == null || player.m_9236_() == null) {
            return true; // not looked at yet: just come in
        }
        return player.m_9236_().m_46467_() - seen.active < IDLE_AFTER;
    }

    /** The ship {@code player} is aboard or riding, or null. */
    public static FleetShip ship(ServerPlayer player) {
        if (player.m_20202_() instanceof FleetShip riding) {
            return riding;
        }
        return Decks.aboard(player);
    }

    /** Whether {@code player} is sailing: aboard a ship under sail, off her anchor and making way, and at the game. */
    public static boolean sailing(ServerPlayer player) {
        FleetShip ship = ship(player);
        return ship != null && under(ship) && active(player);
    }

    /** Whether {@code ship} is under way: sails set, her anchor up, making way. */
    public static boolean under(FleetShip ship) {
        return ship.motion.sails > 0 && !ship.motion.anchored && Math.abs(ship.motion.speed) >= UNDER_WAY;
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        SEEN.remove(event.getEntity().m_20148_());
    }
}
