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
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.WhirlRules;
import com.hexhaki.piece.fleet.Whirlpool;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CBossShake;
import com.hexhaki.piece.npc.SeaBeast;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The whirlpools of the sea (fleet/Whirlpool, its rules fleet/WhirlRules), on the server.
 * <ul>
 *   <li>Where they form ({@link #form}): now and then ahead of a ship a player is actively sailing (server/Activity.sailing), on the
 *       open sea {@link WhirlRules#AHEAD} blocks off along her way, so her helmsman sees it gather and can steer clear; more often in rain,
 *       most often in a thunderstorm; never over shallows or near land, never within {@link WhirlRules#APART} of another.</li>
 *   <li>What they do to a ship ({@link #carry}, FleetShip's tick): carried round, drawn in, spun about, her hull wrung once a second and
 *       whoever is aboard shaken with it. A ship whose owner is away from the game takes no harm (FleetShip.immortal).</li>
 *   <li>What they do to whatever swims or floats in them ({@link #drown}): drawn round and in, and down at the eye.</li>
 *   <li>The sea's own ships steer round one they see ahead ({@link #across}, FleetShip.clearAhead).</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Whirlpools {
    /** The last try for each ship (her UUID: game time), so a ship with many aboard is no likelier to meet one. */
    private static final Map<UUID, Long> TRIED = WorldMemory.of(new HashMap<>());
    /** The server thread's scratch for WhirlRules.push. */
    private static final double[] PUSH = new double[3];

    private Whirlpools() {
    }

    /** The whirlpools whose middles lie within {@code range} (a square) of (x, y, z). */
    public static List<Whirlpool> near(Level level, double x, double y, double z, double range) {
        return level.m_6443_(Whirlpool.class, new AABB(x - range, y - 24.0, z - range, x + range, y + 24.0, z + range), Entity::m_6084_);
    }

    /**
     * {@code ship}, moving from her frame to {@code next} this tick, carried by any whirlpool she is in (into {@code next}); once a second
     * her hull wrung by the deepest and those aboard shaken. True if she is in one.
     */
    public static boolean carry(ServerLevel level, FleetShip ship, Frame next) {
        List<Whirlpool> pools = near(level, ship.frame.x, ship.frame.y, ship.frame.z, WhirlRules.RADIUS + 2.0);
        if (pools.isEmpty()) {
            return false;
        }
        double deepest = 0.0;
        double strength = 0.0;
        for (Whirlpool w : pools) {
            double s = w.strength();
            double f = w.depth(ship.frame.x, ship.frame.z);
            if (f <= 0.0) {
                continue;
            }
            WhirlRules.push(w.m_20185_(), w.m_20189_(), w.turn(), s, ship.frame.x, ship.frame.z, PUSH);
            next.x += PUSH[0];
            next.z += PUSH[1];
            next.yaw += PUSH[2];
            if (f * s > deepest * strength) {
                deepest = f;
                strength = s;
            }
        }
        if (deepest <= 0.0) {
            return false;
        }
        long now = level.m_46467_();
        if ((now + ship.m_19879_()) % 20 == 0) {
            float wrung = (float) (ship.maxHealth * WhirlRules.wrench(deepest) * strength);
            ship.damage(wrung, null, (now / 20 + ship.m_19879_()) % 3 == 0);
            float jolt = (float) ((0.35 + 1.4 * deepest) * strength);
            for (ServerPlayer p : level.m_6907_()) {
                if (Activity.ship(p) == ship) {
                    PieceNetwork.sendTo(p, new S2CBossShake(jolt, 24));
                }
            }
        }
        return true;
    }

    /**
     * Whether a ship of the sea's going from (fx, fz) to (tx, tz) runs into a whirlpool: (tx, tz) within its reach and {@code margin},
     * and no farther from its middle than she is now (a ship already in one may always head out of it).
     */
    public static boolean across(Level level, double fx, double fz, double tx, double tz, double y, double margin) {
        for (Whirlpool w : near(level, tx, y, tz, WhirlRules.RADIUS + margin)) {
            double to = Math.hypot(tx - w.m_20185_(), tz - w.m_20189_());
            double from = Math.hypot(fx - w.m_20185_(), fz - w.m_20189_());
            if (to < w.reach() + margin && to < from + 0.5) {
                return true;
            }
        }
        return false;
    }

    /** Whatever swims or floats in {@code w} drawn round it and in, and down at its eye (every other tick). */
    public static void drown(ServerLevel level, Whirlpool w) {
        if ((w.age & 1) != 0) {
            return;
        }
        double s = w.strength();
        if (s < 0.05) {
            return;
        }
        double r = w.reach();
        double cx = w.m_20185_();
        double cy = w.m_20186_();
        double cz = w.m_20189_();
        AABB box = new AABB(cx - r, cy - 6.0, cz - r, cx + r, cy + 3.0, cz + r);
        for (Entity e : level.m_6443_(Entity.class, box, Whirlpools::adrift)) {
            double f = w.depth(e.m_20185_(), e.m_20189_());
            if (f <= 0.0) {
                continue;
            }
            WhirlRules.push(cx, cz, w.turn(), s, e.m_20185_(), e.m_20189_(), PUSH);
            Vec3 v = e.m_20184_();
            double down = (0.015 + 0.09 * f * f) * s;
            e.m_20334_(v.f_82479_ + PUSH[0] * 0.4, v.f_82480_ - down, v.f_82481_ + PUSH[1] * 0.4);
            e.f_19864_ = true;
        }
    }

    /** Whether {@code e} is adrift in the sea: in its water, not a ship, a whirlpool, a sea beast, a rider or a spectator. */
    static boolean adrift(Entity e) {
        return e.m_6084_() && e.m_20069_() && !e.m_20159_() && !e.m_5833_() && !(e instanceof FleetShip) && !(e instanceof Whirlpool)
            && !(e instanceof SeaBeast);
    }

    @SubscribeEvent
    public static void form(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
            || !(player.m_9236_() instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_ || player.m_5833_()) {
            return;
        }
        long now = level.m_46467_();
        if ((now + player.m_19879_() * 131L) % WhirlRules.TRY_EVERY != 0 || !Activity.sailing(player)) {
            return;
        }
        FleetShip ship = Activity.ship(player);
        if (ship == null || ship.natural) {
            return;
        }
        Long last = TRIED.get(ship.m_20148_());
        if (last != null && now - last < WhirlRules.TRY_EVERY - 20) {
            return;
        }
        TRIED.put(ship.m_20148_(), now);
        RandomSource random = level.m_213780_();
        if (random.m_188500_() >= WhirlRules.chance(level.m_46471_(), level.m_46470_())) {
            return;
        }
        double heading = ship.frame.yaw + (ship.motion.speed < 0.0 ? Math.PI : 0.0);
        double[] at = WhirlRules.ahead(ship.frame.x, ship.frame.z, heading, random.m_188500_(), random.m_188500_());
        double surface = SeaShipsServer.surface(level, at[0], at[1]);
        if (Double.isNaN(surface) || !open(level, at[0], at[1])
            || !near(level, at[0], surface, at[1], WhirlRules.APART).isEmpty()) {
            return;
        }
        Whirlpool.form(level, at[0], surface, at[1], random.m_188499_() ? 1 : -1, random.m_188503_(1 << 30));
    }

    /** Whether the sea round (x, z) is open and deep across a whirlpool's whole reach (its world loaded there, no land, no shallows). */
    static boolean open(ServerLevel level, double x, double z) {
        int sea = level.m_5736_();
        for (int ring = 0; ring <= 2; ring++) {
            double r = WhirlRules.RADIUS * ring / 2.0;
            int points = ring == 0 ? 1 : 8 * ring;
            for (int k = 0; k < points; k++) {
                double a = k * Math.PI * 2.0 / points;
                int bx = (int) Math.floor(x + Math.cos(a) * r);
                int bz = (int) Math.floor(z + Math.sin(a) * r);
                BlockPos column = new BlockPos(bx, sea - 1, bz);
                if (!Loaded.at(level, column)) {
                    return false;
                }
                int top = Loaded.height(level, Heightmap.Types.WORLD_SURFACE, bx, bz);
                int floor = Loaded.height(level, Heightmap.Types.OCEAN_FLOOR, bx, bz);
                if (top != sea || top - floor < WhirlRules.DEPTH || level.m_6425_(column).m_76178_()) {
                    return false;
                }
            }
        }
        return true;
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (TRIED.size() > 256) {
            TRIED.clear();
        }
    }
}
