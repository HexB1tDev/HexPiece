package com.hexhaki.piece.ship;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * 4.6.1 (the owner: "I wanna play minecraft normally on the boat, exactly as it is", and their choice, "Real blocks when anchored": "When
 * she drops anchor or lies still, her blocks become real world blocks: walking, running, flying, TNT, fruits, water all exactly vanilla.
 * When she sets sail she lifts back into a sailing ship"): a ship coming to anchor. A player's ship at anchor and still for
 * {@link #ANCHORED} ticks, or lying still with no one at her helm for {@link #LEFT} ticks, and a side's ship told to anchor (NpcShips),
 * swings to the nearest quarter of a turn (her blocks then stand on the world's grid as she lay: no jump round), a little each tick,
 * then is docked where she lies (ShipAssembly.dockAt): her blocks the world's, everyone aboard standing on them. Her helm, used, launches
 * her again (ShipHelmBlock).
 */
public final class Mooring {
    private Mooring() {
    }

    /** Still: under this speed (blocks a second) and turn (radians a second). */
    public static final double STILL = 0.3;
    public static final double STILL_TURN = 0.05;
    /** Ticks still at anchor, or still with no one at her helm, before her blocks become the world's. */
    public static final int ANCHORED = 40;
    public static final int LEFT = 400;
    /** How fast she swings to her quarter (radians a tick) and how near it is near enough. */
    public static final double SWING = 0.012;
    public static final double SQUARE = 0.008;
    /** Ticks before trying again where there was no room to dock (land or something solid in the way). */
    public static final int RETRY = 600;

    /** The nearest quarter of a turn to {@code yaw} (radians). */
    public static double quarter(double yaw) {
        return Math.round(yaw / (Math.PI / 2.0)) * (Math.PI / 2.0);
    }

    /** Her yaw a tick later, swinging toward its quarter at {@link #SWING} a tick at most. */
    public static double swing(double yaw) {
        double d = Math.IEEEremainder(quarter(yaw) - yaw, Math.PI * 2.0);
        return yaw + Math.max(-SWING, Math.min(SWING, d));
    }

    /** Whether {@code yaw} lies on its quarter (near enough to dock without a visible turn). */
    public static boolean square(double yaw) {
        return Math.abs(Math.IEEEremainder(quarter(yaw) - yaw, Math.PI * 2.0)) <= SQUARE;
    }

    /** Each tick of a ship (after her step): still at anchor (or left still), she swings to her quarter, then she is docked. */
    static void tick(ShipEntity ship, ServerLevel level) {
        ShipPhysics s = ship.physics;
        boolean npc = NpcShips.isNpc(ship);
        boolean still = Math.hypot(s.vx, s.vz) < STILL && Math.abs(s.yawRate) < STILL_TURN;
        if (ship.stillTicks < 0) {
            ship.stillTicks++; // no room last time: waiting to try again
            return;
        }
        boolean wants = npc ? ship.mooring : s.anchored || ship.pilot < 0;
        if (!wants || !still || NpcShips.sinking(ship)) {
            ship.stillTicks = 0;
            return;
        }
        ship.stillTicks++;
        int need = npc ? ANCHORED : s.anchored ? ANCHORED : LEFT;
        if (ship.stillTicks < need) {
            return;
        }
        if (!square(s.yaw)) {
            s.yaw = swing(s.yaw);
            s.yawRate = 0.0;
            ship.snapshot();
            return;
        }
        java.util.List<Player> aboard = new java.util.ArrayList<>();
        for (Entity e : ship.m_20197_()) {
            if (e instanceof Player p) {
                aboard.add(p);
            }
        }
        ShipAssembly.Docked docked = ShipAssembly.dockAt(ship, null);
        if (docked == null) {
            ship.stillTicks = -RETRY;
            return;
        }
        if (npc) {
            NpcShips.moored(ship, docked, level);
        }
        for (Player p : aboard) {
            p.m_5661_(Component.m_237113_(npc ? "She lies at anchor: her deck is solid ground now."
                : "She lies at anchor: her blocks are the world's now. Use her helm to sail her again."), true);
        }
    }
}
