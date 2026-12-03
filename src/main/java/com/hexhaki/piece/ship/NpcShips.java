package com.hexhaki.piece.ship;

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.style.FightingStyle;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 4.5.4 (the owner: "Pirates and Marines now spawn in their own big boats in the sea ... Each ship should carry between 2-8 NPCS ...
 * this has to be very careful in order to minimize lag and possible bugs"): the sides' ships at sea (ship/ShipPlans' brig and frigate,
 * built as any ship is: ShipAssembly.grid, ShipEntity.build), each crewed by 2 to 8 fighters of its side (their ranks by rarity, one of
 * the top tier its captain) standing on her deck as riders (as a player who launches a ship). Kept few and far: in deep open sea only,
 * {@link #LEAST} to {@link #MOST_AWAY} blocks from a player who has none within {@link #NEAR}, {@link #APART} from any other ship, at
 * most {@link #MOST} in the world; looked at every {@link #CHECK} ticks. Never kept: a ship no player has been within {@link #FAR} of for
 * {@link #GONE_AFTER} ticks is removed with her crew, and one found after a restart (her tag, not known) is removed at once.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class NpcShips {
    /** A side's ship's persistent tag (her side's ordinal) and her crew's (the ship's uuid). */
    static final String SHIP_TAG = "HexPieceNpcShip";
    static final String CREW_TAG = "HexPieceShipCrew";
    static final int MOST = 4;
    static final int CHECK = 400;
    static final double NEAR = 256.0;
    static final double LEAST = 90.0;
    static final double MOST_AWAY = 128.0;
    static final double APART = 200.0;
    static final double FAR = 320.0;
    static final long GONE_AFTER = 2400L;
    /** How deep the sea must be under her (blocks). */
    static final int DEEP = 8;

    static final class Npc {
        /** Her ship while she sails; 4.6.1: null while she lies at anchor as the world's blocks ({@link #moored}). */
        ShipEntity ship;
        final Faction side;
        final List<SeaFighter> crew = new ArrayList<>();
        long seen;
        /** 4.5.5: her blocks at launch; when she began to sink (-1 afloat); who last struck her and when. */
        int hull;
        /** 4.5.6: the way she holds (her bow toward (cos, -sin) of it; 4.6.1: a way, not her yaw: see heading()). */
        double course;
        long sinking = -1L;
        java.util.UUID striker;
        long struck;
        int captainRank;
        /** 4.5.8: the ship she fights (null: none), her captain, when her next shot and her next leap come, her cannons by grid. */
        ShipEntity foe;
        SeaFighter captain;
        long nextShot;
        long nextLeap;
        int[] cannons = new int[0];
        int cannonsFor = Integer.MIN_VALUE;
        /**
         * 4.6.1 (the owner: "npc ships shouldnt be moving 24/7 they should be stopped and anchored a lot of the time but also move"): at
         * anchor her blocks are the world's: where they are (null while she sails), her helm's place, her middle, her cannons' places;
         * when she next weighs anchor (at anchor) or comes to anchor (sailing); her level.
         */
        List<BlockPos> moored;
        BlockPos helmAt;
        double mx;
        double my;
        double mz;
        List<BlockPos> guns = new ArrayList<>();
        long phaseUntil;
        ServerLevel level;
        /**
         * 4.9.0 (the owner: "Ships will no longer spawn as entities, they will spawn as a structures"): how her grid lies in the world
         * (she is laid as the world's blocks where she spawns and never sails).
         */
        ShipAssembly.Docked dock;
        /** 4.9.1: her plan (her size: ShipPlans.Size) and her size. */
        ShipPlans.Plan plan = ShipPlans.pirate();
        ShipPlans.Size size = ShipPlans.Size.BRIG;
        /** 4.9.0: when a fruit that wrecks everything (the dragon's, the Itsumade's, the Gura fruit's) last struck her. */
        long ruinedAt = -100000L;
        /** 4.9.0: she is done for: what was left of her going down as pieces (ShipWreck), or blown apart; her crew ashore kept. */
        boolean wrecked;
        final List<ShipEntity> pieces = new ArrayList<>();
        /** 4.9.0: her gunner (ShipCrew), the cannon he mans and what he fires on, since when; her crew sent ashore; their boats. */
        SeaFighter gunner;
        BlockPos gunAt;
        ShipCrew.Target gunTarget;
        long gunSince;
        boolean ashore;
        final java.util.Map<net.minecraft.world.entity.vehicle.Boat, Long> boats = new java.util.HashMap<>();

        Npc(ShipEntity ship, Faction side, long seen) {
            this.ship = ship;
            this.side = side;
            this.seen = seen;
        }

        /** Where she is: her ship's middle, or her middle at anchor. */
        net.minecraft.world.phys.Vec3 at() {
            return this.ship != null ? this.ship.m_20182_() : new net.minecraft.world.phys.Vec3(this.mx, this.my, this.mz);
        }

        double distanceSq(net.minecraft.world.entity.Entity e) {
            return e.m_20182_().m_82557_(at());
        }
    }

    /** 4.6.1: how long a side's ship lies at anchor and how long she sails (ticks, at random between). */
    static final int ANCHOR_LEAST = 2400;
    static final int ANCHOR_MOST = 6000;
    static final int SAIL_LEAST = 1200;
    static final int SAIL_MOST = 3600;

    /** Whether {@code ship} is one of the sides' ships. */
    static boolean isNpc(ShipEntity ship) {
        return npc(ship) != null;
    }

    /**
     * 4.6.1: she has come to anchor (ship/Mooring docked her): her blocks the world's, her crew standing on them (their own walking and
     * fighting, as anywhere), her cannons' places kept to fire from; she weighs anchor again after ANCHOR_LEAST to ANCHOR_MOST ticks.
     */
    static void moored(ShipEntity ship, ShipAssembly.Docked docked, ServerLevel level) {
        Npc n = npc(ship);
        if (n == null) {
            return;
        }
        net.minecraft.world.phys.Vec3 c = ship.m_20182_();
        n.mx = c.f_82479_;
        n.my = c.f_82480_;
        n.mz = c.f_82481_;
        n.moored = new ArrayList<>(docked.places());
        n.helmAt = docked.helm();
        n.guns.clear();
        for (BlockPos p : n.moored) {
            if (level.m_8055_(p).m_60734_() instanceof ShipCannonBlock) {
                n.guns.add(p);
            }
        }
        n.ship = null;
        n.foe = null;
        n.phaseUntil = level.m_46467_() + ANCHOR_LEAST + level.m_213780_().m_188503_(ANCHOR_MOST - ANCHOR_LEAST + 1);
    }

    /**
     * 4.6.1: she weighs anchor: launched again from her helm (ShipAssembly.launched: her crew and anyone standing on her aboard), a side's
     * ship again, sailing SAIL_LEAST to SAIL_MOST ticks. False if she cannot (her helm gone, or no longer joined to her): she stays.
     */
    static boolean weigh(ServerLevel level, Npc n) {
        if (n.moored == null || n.helmAt == null || !(level.m_8055_(n.helmAt).m_60734_() instanceof ShipHelmBlock)) {
            return false;
        }
        ShipEntity ship = ShipAssembly.launched(level, n.helmAt, null, 1.0F, 0.0F);
        if (ship == null) {
            return false;
        }
        ship.getPersistentData().m_128405_(SHIP_TAG, n.side.ordinal());
        for (SeaFighter f : n.crew) {
            if (f.m_6084_() && f.m_20202_() == ship) {
                f.getPersistentData().m_128359_(CREW_TAG, ship.m_20148_().toString());
            }
        }
        n.ship = ship;
        n.moored = null;
        n.helmAt = null;
        n.guns.clear();
        n.course = heading(ship);
        n.phaseUntil = level.m_46467_() + SAIL_LEAST + level.m_213780_().m_188503_(SAIL_MOST - SAIL_LEAST + 1);
        return true;
    }

    /**
     * 4.6.1: {@code /hexpiece ship anchor} and {@code /hexpiece ship sail}: the nearest side's ship within 128 blocks of {@code player}
     * comes to anchor now (her blocks the world's once she lies still and square) or weighs anchor now. The line to tell them.
     */
    public static String command(net.minecraft.server.level.ServerPlayer player, boolean anchor) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return "Not here.";
        }
        Npc nearest = null;
        double best = 128.0 * 128.0;
        for (Npc n : SHIPS) {
            double d = n.distanceSq(player);
            if (d < best && n.sinking < 0) {
                best = d;
                nearest = n;
            }
        }
        if (nearest == null) {
            return "No pirate or Marine ship within 128 blocks (/hexpiece ship pirate|marine makes one).";
        }
        // 4.9.0: the sides' ships lie as the world's blocks where they spawn, for good
        return "The pirate and Marine ships lie moored as the world's blocks for good: they never sail.";
    }

    /** The side's ship whose helm is at {@code pos} lying at anchor, or null. */
    static Npc mooredAt(BlockPos pos) {
        for (Npc n : SHIPS) {
            if (n.moored != null && pos.equals(n.helmAt)) {
                return n;
            }
        }
        return null;
    }

    /** 4.6.1: a player used the helm at {@code pos}: a side's ship at anchor there weighs anchor (true), any other is the player's. */
    public static boolean helmUsed(ServerLevel level, BlockPos pos) {
        // 4.9.0 (the owner: "Ships will no longer spawn as entities, they will spawn as a structures"): a side's ship lies as the
        // world's blocks for good: her helm turns nothing
        return mooredAt(pos) != null;
    }
    /**
     * 4.6.1: every 20 ticks with a player near: a ship sailing past her time comes to anchor (in open sea, not fighting); one at anchor
     * past hers weighs anchor, or at once when an enemy ship comes within ShipDuel.RANGE (to fight her).
     */
    static void phases(ServerLevel level, Npc n, long now) {
        if (n.sinking >= 0 || n.ship == null) {
            return; // 4.9.0: a side's ship lies as the world's blocks for good: she never weighs anchor
        }
        if (n.ship != null) {
            if (n.ship.mooring && n.ship.stillTicks < 0) {
                // no room to anchor here (land, something solid): she sails on and tries again later
                n.ship.mooring = false;
                n.ship.stillTicks = 0;
                n.phaseUntil = now + 600;
            }
            if (!n.ship.mooring && n.foe == null && now >= n.phaseUntil && open(level, n.ship.m_20185_(), n.ship.m_20189_())) {
                n.ship.mooring = true;
            }
            if (n.foe != null) {
                n.ship.mooring = false;
            }
            return;
        }
        if (n.moored == null) {
            return;
        }
        boolean enemyNear = false;
        double r = ShipDuel.RANGE;
        for (ShipEntity other : level.m_45976_(ShipEntity.class, new AABB(n.mx - r, n.my - 32.0, n.mz - r, n.mx + r, n.my + 32.0, n.mz + r))) {
            enemyNear |= other.physics != null && !other.m_213877_() && !sinking(other) && enemy(n, other);
        }
        if (enemyNear || now >= n.phaseUntil) {
            if (!weigh(level, n)) {
                n.phaseUntil = now + 1200; // no helm to sail by: she lies on
            }
        }
    }

    /**
     * 4.6.1 (the owner: "npcs should also fire the cannons when needed!"): every 20 ticks with a player near, when her next shot is due
     * and she has no ship to duel: one shot at the nearest of her enemies within ShipDuel.FIRE_RANGE (a player of the other side or
     * whoever struck her lately, not aboard her and not too near; or an enemy ship), from a cannon of hers whose swing bears on them,
     * sailing or at anchor.
     */
    static void fireAtWill(ServerLevel level, Npc n, long now) {
        if (n.sinking >= 0 || now < n.nextShot || n.ship != null && n.foe != null) {
            return;
        }
        net.minecraft.world.phys.Vec3 from = n.at();
        net.minecraft.world.entity.Entity target = null;
        double best = ShipDuel.FIRE_RANGE * ShipDuel.FIRE_RANGE;
        for (net.minecraft.server.level.ServerPlayer p : level.m_6907_()) {
            double d = p.m_20182_().m_82557_(from);
            if (d >= best || d < NEAR_SHOT * NEAR_SHOT || p.m_7500_() || p.m_5833_() || !p.m_6084_() || aboard(n, p)) {
                continue;
            }
            boolean struckUs = p.m_20148_().equals(n.striker) && now - n.struck < 2400L;
            if (struckUs || enemyPlayer(n, p)) {
                best = d;
                target = p;
            }
        }
        double r = ShipDuel.FIRE_RANGE;
        for (ShipEntity other : level.m_45976_(ShipEntity.class, new AABB(from.f_82479_ - r, from.f_82480_ - 32.0, from.f_82481_ - r,
            from.f_82479_ + r, from.f_82480_ + 32.0, from.f_82481_ + r))) {
            double d = other.m_20182_().m_82557_(from);
            if (other != n.ship && other.physics != null && !other.m_213877_() && !sinking(other) && enemy(n, other) && d < best
                && d >= NEAR_SHOT * NEAR_SHOT) {
                best = d;
                target = other;
            }
        }
        if (target == null) {
            return;
        }
        double tx = target.m_20185_();
        double ty = target instanceof ShipEntity ? target.m_20186_() : target.m_20186_() + target.m_20206_() * 0.5;
        double tz = target.m_20189_();
        double tvx = target instanceof ShipEntity ship ? ship.physics.vx * 0.05 : target.m_20184_().f_82479_;
        double tvz = target instanceof ShipEntity ship ? ship.physics.vz * 0.05 : target.m_20184_().f_82481_;
        boolean fired = n.ship != null ? fireShip(level, n, tx, ty, tz, tvx, tvz) : fireMoored(level, n, tx, ty, tz, tvx, tvz);
        n.nextShot = now + (fired ? ShipDuel.SHOT_LEAST + level.m_213780_().m_188503_(ShipDuel.SHOT_MOST - ShipDuel.SHOT_LEAST + 1) : 20);
    }

    /** Nearer than this (blocks) she does not fire (her own shot would burst on herself). */
    static final double NEAR_SHOT = 8.0;

    /** Whether {@code e} is on her: riding her ship, or standing within her blocks' box at anchor. */
    static boolean aboard(Npc n, net.minecraft.world.entity.Entity e) {
        if (n.ship != null) {
            return e.m_20202_() == n.ship;
        }
        double r = n.plan.sx() / 2.0 + 2.0;
        return e.m_20182_().m_82557_(n.at()) < r * r;
    }

    /**
     * One laid shot from her ship's cannons at a point moving at (tvx, tvz) blocks a tick (the shot carries her own way: their
     * difference is led): the cannon whose barrel bears best within CannonAim.TURN, laid by ShipDuel.elevation, scattered. False if
     * none bears or she is out of reach.
     */
    static boolean fireShip(ServerLevel level, Npc n, double tx0, double ty, double tz0, double tvx, double tvz) {
        ShipPhysics s = n.ship.physics;
        ShipGrid g = n.ship.grid;
        int best = -1;
        double bestDot = Math.cos(CannonAim.TURN);
        double[] bx = new double[2];
        double[] o = new double[3];
        double[] w = new double[3];
        for (int cell : cannons(n)) {
            net.minecraft.core.Direction facing = n.ship.state(cell).m_61143_(net.minecraft.world.level.block.HorizontalDirectionalBlock.f_54117_);
            s.turn(facing.m_122429_(), 0.0, facing.m_122431_(), w);
            s.toWorld(cell % g.sx + 0.5, cell / (g.sx * g.sz) + Cannons.BORE, (cell / g.sx) % g.sz + 0.5, o);
            double dot = bears(w[0], w[2], tx0 - o[0], tz0 - o[2]);
            if (dot > bestDot) {
                bestDot = dot;
                best = cell;
                bx[0] = w[0];
                bx[1] = w[2];
            }
        }
        if (best < 0) {
            return false;
        }
        s.toWorld(best % g.sx + 0.5, best / (g.sx * g.sz) + Cannons.BORE, (best / g.sx) % g.sz + 0.5, o);
        double[] way = lay(level, n, o, bx, tx0, ty, tz0, tvx - s.vx * 0.05, tvz - s.vz * 0.05);
        if (way == null) {
            return false;
        }
        int shooter = n.captain != null && n.captain.m_6084_() ? n.captain.m_19879_() : -1;
        return Cannons.fromNpc(level, n.ship, best, way, shooter);
    }

    /** As fireShip, from her cannons at anchor (the world's blocks, each facing its own way). */
    static boolean fireMoored(ServerLevel level, Npc n, double tx0, double ty, double tz0, double tvx, double tvz) {
        BlockPos best = null;
        double bestDot = Math.cos(CannonAim.TURN);
        double[] bx = new double[2];
        for (BlockPos p : n.guns) {
            if (!level.m_46805_(p)) {
                continue;
            }
            net.minecraft.world.level.block.state.BlockState state = level.m_8055_(p);
            if (!(state.m_60734_() instanceof ShipCannonBlock)) {
                continue; // broken off
            }
            net.minecraft.core.Direction facing = state.m_61143_(net.minecraft.world.level.block.HorizontalDirectionalBlock.f_54117_);
            double dot = bears(facing.m_122429_(), facing.m_122431_(), tx0 - (p.m_123341_() + 0.5), tz0 - (p.m_123343_() + 0.5));
            if (dot > bestDot) {
                bestDot = dot;
                best = p;
                bx[0] = facing.m_122429_();
                bx[1] = facing.m_122431_();
            }
        }
        if (best == null) {
            return false;
        }
        double[] o = {best.m_123341_() + 0.5, best.m_123342_() + Cannons.BORE, best.m_123343_() + 0.5};
        double[] way = lay(level, n, o, bx, tx0, ty, tz0, tvx, tvz);
        if (way == null) {
            return false;
        }
        int shooter = n.captain != null && n.captain.m_6084_() ? n.captain.m_19879_() : -1;
        return Cannons.fromWorld(level, best, way, shooter);
    }

    /**
     * 4.9.0: one laid shot from her cannon at {@code gun} (the world's block, manned: ShipCrew.Gunner) at a point moving (tvx, tvz) blocks
     * a tick, {@code shooter} the gunner's id. False if it no longer bears or the shot cannot reach.
     */
    static boolean fireGun(ServerLevel level, Npc n, BlockPos gun, double tx0, double ty, double tz0, double tvx, double tvz, int shooter) {
        if (!level.m_46805_(gun)) {
            return false;
        }
        BlockState state = level.m_8055_(gun);
        if (!(state.m_60734_() instanceof ShipCannonBlock)) {
            return false;
        }
        net.minecraft.core.Direction facing = state.m_61143_(net.minecraft.world.level.block.HorizontalDirectionalBlock.f_54117_);
        double[] bx = {facing.m_122429_(), facing.m_122431_()};
        if (bears(bx[0], bx[1], tx0 - (gun.m_123341_() + 0.5), tz0 - (gun.m_123343_() + 0.5)) < Math.cos(CannonAim.TURN)) {
            return false;
        }
        double[] o = {gun.m_123341_() + 0.5, gun.m_123342_() + Cannons.BORE, gun.m_123343_() + 0.5};
        double[] way = lay(level, n, o, bx, tx0, ty, tz0, tvx, tvz);
        return way != null && Cannons.fromWorld(level, gun, way, shooter);
    }

    /** How well a barrel along (bx, bz) bears on a target (tx, tz) off: the cosine between them (-1 when either is nothing). */
    static double bears(double bx, double bz, double tx, double tz) {
        double l = Math.hypot(tx, tz);
        double lb = Math.hypot(bx, bz);
        return l < 1.0E-6 || lb < 1.0E-6 ? -1.0 : (tx * bx + tz * bz) / (l * lb);
    }

    /**
     * The shot's way from muzzle {@code o} along barrel {@code bx} at a target (tx, ty, tz) moving (rvx, rvz) blocks a tick against
     * her: laid by the shot's flight on where it will be (ShipDuel.elevation, ShipDuel.flight), scattered (ShipDuel.SCATTER), within
     * the barrel's swing (CannonAim.aim). Null out of reach.
     */
    static double[] lay(ServerLevel level, Npc n, double[] o, double[] bx, double tx0, double ty, double tz0, double rvx, double rvz) {
        double tx = tx0 - o[0];
        double tz = tz0 - o[2];
        double d = Math.hypot(tx, tz);
        double e = ShipDuel.elevation(d, ty - o[1]);
        if (Double.isNaN(e) || d > ShipDuel.FIRE_RANGE) {
            return null;
        }
        int ticks = ShipDuel.flight(e, d);
        tx += rvx * ticks;
        tz += rvz * ticks;
        d = Math.hypot(tx, tz);
        e = ShipDuel.elevation(d, ty - o[1]);
        if (Double.isNaN(e) || d < 1.0E-6) {
            return null;
        }
        java.util.Random rnd = new java.util.Random(level.m_46467_() * 31L + n.hashCode());
        double across = rnd.nextGaussian() * ShipDuel.SCATTER;
        e += rnd.nextGaussian() * ShipDuel.SCATTER_UP;
        double c = Math.cos(across);
        double sn = Math.sin(across);
        double lx = (tx * c - tz * sn) / d;
        double lz = (tx * sn + tz * c) / d;
        return CannonAim.aim(bx[0], bx[1], lx * Math.cos(e), Math.sin(e), lz * Math.cos(e));
    }

    /**
     * 4.5.5 (the owner: "damaging these boats enough, will cause them to sink (haki, devil fruit powers, canon fire etc.) upon sinking
     * they are permanently destroyed"): a side's ship sinks when under {@link #INTEGRITY} of her blocks are left (cannon fire and every
     * explosion break them: ShipDamage; Haki and the fruits' blasts strike her too: {@link #struck}) or when she has settled with her deck
     * under the sea; she goes down over {@link #SINK} ticks, listing, her crew with her, then is gone for good.
     */
    static final double INTEGRITY = 0.6;
    static final int SINK = 160;

    static Npc npc(ShipEntity ship) {
        for (Npc n : SHIPS) {
            if (n.ship == ship) {
                return n;
            }
        }
        return null;
    }

    static int blocks(ShipEntity ship) {
        int n = 0;
        for (int c : ship.grid.cells) {
            if (c != 0) {
                n++;
            }
        }
        return n;
    }

    /** 4.9.0: the side's ship whose wreck {@code piece} is going down (ShipWreck), or null. */
    static Npc pieceOf(ShipEntity piece) {
        for (Npc n : SHIPS) {
            if (n.pieces.contains(piece)) {
                return n;
            }
        }
        return null;
    }

    /** Whether {@code ship} is going down (ShipServer.tick: her own sinking instead of the sea's lift). */
    static boolean sinking(ShipEntity ship) {
        Npc n = npc(ship);
        return n != null && n.sinking >= 0 || pieceOf(ship) != null;
    }

    /** A sinking ship's tick: lower, listing and down by the head, until she is gone with her crew. */
    static void sink(ShipEntity ship, ServerLevel level) {
        Npc piece = pieceOf(ship);
        if (piece != null) {
            ShipWreck.sinkTick(level, piece, ship); // 4.9.0: down to the sea floor, laid there as her wreck
            return;
        }
        Npc n = npc(ship);
        if (n == null) {
            return;
        }
        long t = level.m_46467_() - n.sinking;
        ShipPhysics s = ship.physics;
        s.y -= 0.035 + 0.0006 * t;
        s.roll += 0.0022;
        s.pitch += 0.0012;
        s.vx = 0.0;
        s.vy = 0.0;
        s.vz = 0.0;
        ship.m_6034_(s.x, s.y, s.z);
        ship.snapshot();
        if (t >= SINK) {
            n.crew.forEach(c -> c.m_146870_());
            ship.m_146870_();
        }
    }

    /**
     * 4.5.6: how she sails: slowly ({@link #THROTTLE} of her helm), on her course; land or shallows {@link #AHEAD} blocks ahead on it: her
     * course turned to the first open way (a quarter turn either side, half, then about); steered only while a player is within
     * {@link #STEER_NEAR} (else she lies still, her sails idle) and no player holds her helm.
     */
    static final double THROTTLE = 0.45;
    static final double AHEAD = 28.0;
    static final double STEER_NEAR = 160.0;

    static void sail(ServerLevel level, Npc n) {
        if (n.ship == null || n.sinking >= 0 || n.ship.m_213877_() || n.ship.physics == null || n.ship.pilot >= 0) {
            return;
        }
        ShipPhysics s = n.ship.physics;
        if (n.ship.mooring) {
            // 4.6.1: coming to anchor: sails furled, the anchor down (ship/Mooring docks her once she lies still and square)
            s.throttle = 0.0;
            s.rudder = 0.0;
            s.anchored = true;
            return;
        }
        s.anchored = false;
        boolean near = false;
        for (Player p : level.m_6907_()) {
            near |= p.m_20280_(n.ship) < STEER_NEAR * STEER_NEAR;
        }
        if (!near) {
            s.throttle = 0.0;
            s.rudder = 0.0;
            return;
        }
        if (!open(level, s.x + Math.cos(n.course) * AHEAD, s.z - Math.sin(n.course) * AHEAD)) {
            for (double turn : new double[] {0.8, -0.8, 1.6, -1.6, Math.PI}) {
                double c = n.course + turn;
                if (open(level, s.x + Math.cos(c) * AHEAD, s.z - Math.sin(c) * AHEAD)) {
                    n.course = c;
                    break;
                }
            }
        }
        s.rudder = rudder(n.course, heading(n.ship));
        s.throttle = THROTTLE;
    }

    /**
     * 4.6.1: the way her bow points (as a course: (cos, -sin) of it): her yaw and her bow's own way in her frame (a side's ship is built
     * with her bow along +X, but weighed from anchor her bow is her helm's, any quarter of her grid). Steered by her yaw alone, a ship
     * whose bow lies along another axis of her grid sails sideways to her course.
     */
    static double heading(ShipEntity ship) {
        return heading(ship.physics);
    }

    public static double heading(ShipPhysics p) {
        return p.yaw + Math.atan2(-p.bowZ, p.bowX);
    }

    /**
     * 4.6.1: a free place of a ship's main deck (ship-local x, y, z of the feet: a block of hers at the deck's height, nothing of hers in
     * the two cells over it), the {@code pick}-th of those nearest her middle half (null: none).
     */
    public static double[] deckSpot(ShipGrid g, int pick) {
        List<double[]> free = new ArrayList<>();
        int y = ShipPlans.DECK;
        for (int z = 1; z < g.sz - 1; z++) {
            for (int x = 1; x < g.sx - 1; x++) {
                if (g.solid(x, y, z) && !g.solid(x, y + 1, z) && !g.solid(x, y + 2, z)
                    && Math.abs(x + 0.5 - g.comX) < g.sx * 0.3 + 1 && Math.abs(z + 0.5 - g.comZ) < g.sz * 0.3 + 1) {
                    free.add(new double[] {x + 0.5, y + 1.0, z + 0.5});
                }
            }
        }
        return free.isEmpty() ? null : free.get(Math.floorMod(pick, free.size()));
    }

    /** The rudder that brings a ship of {@code yaw} round to {@code course} (+ rudder turns her yaw down: ShipPhysics). */
    public static double rudder(double course, double yaw) {
        double err = Math.IEEEremainder(course - yaw, Math.PI * 2.0);
        return -Math.max(-1.0, Math.min(1.0, err * 2.0));
    }

    /** Every 20 ticks: each afloat ship's integrity; under it, or her deck under the sea, she begins to sink. */
    static void integrity(ServerLevel level, long now) {
        for (Npc n : SHIPS) {
            if (n.ship == null && n.moored != null && n.sinking < 0) {
                mooredIntegrity(level, n, now);
                continue;
            }
            if (n.ship == null || n.sinking >= 0 || n.ship.m_213877_() || n.ship.grid == null) {
                continue;
            }
            double left = blocks(n.ship) / (double) Math.max(1, n.hull);
            double[] deck = new double[3];
            n.ship.physics.toWorld(n.ship.grid.comX, ShipPlans.DECK + 1, n.ship.grid.comZ, deck);
            if (left < INTEGRITY || deck[1] < level.m_5736_() - 0.5) {
                n.sinking = now;
                rewarded(level, n, now);
            }
        }
    }

    /**
     * 4.6.1: at anchor her blocks are the world's, broken as the world's are (explosions, TNT, the fruits that break the land): every 20
     * ticks (her place loaded) her blocks left are counted; under INTEGRITY of her plan's she goes down: what is left of her lifted into a
     * ship again (from her helm, or any block of hers left) and sunk as a sailing ship sinks, the rest of her taken out of the world.
     */
    static void mooredIntegrity(ServerLevel level, Npc n, long now) {
        if (n.moored.isEmpty() || !level.m_46805_(n.moored.get(0)) || !level.m_46805_(n.moored.get(n.moored.size() - 1))) {
            return;
        }
        // 4.9.0 (the owner: "If the ship structure is cut in half, takes major structural damage or whatever"): her blocks left, and
        // the pieces they make (cut in two: WreckRules)
        List<BlockPos> left = new ArrayList<>();
        for (BlockPos p : n.moored) {
            BlockState st = level.m_8055_(p);
            if (!st.m_60795_() && st.m_60734_() != Blocks.f_49990_) {
                left.add(p);
            }
        }
        if (left.size() == n.moored.size()) {
            return;
        }
        int[][] xyz = new int[left.size()][];
        for (int i = 0; i < xyz.length; i++) {
            BlockPos p = left.get(i);
            xyz[i] = new int[] {p.m_123341_(), p.m_123342_(), p.m_123343_()};
        }
        List<int[]> pieces = WreckRules.pieces(xyz);
        int second = pieces.size() > 1 ? pieces.get(1).length : 0;
        if (!WreckRules.done(left.size(), n.hull, second)) {
            return;
        }
        rewarded(level, n, now);
        // 4.9.0: "A) Explode (if shot by like a dragon, itsumade, Gura gura no mi (Really destructive things). B) Sink to the bottom of
        // the sea floor (turns into debris at the bottom of the sea) if cut or has substancial damage"
        if (now - n.ruinedAt <= ShipWreck.RUIN_WINDOW && n.dock != null) {
            ShipWreck.explode(level, n, left, now);
        } else {
            ShipWreck.sink(level, n, left, pieces, now);
        }
    }

    /**
     * 4.5.5 (the owner, of the marines: "take down pirate boats"): whoever of the other side struck her last (within two minutes) earns
     * three times her captain's worth (PieceRules.renownForRank), a pirate in bounty, a marine in honor.
     */
    static void rewarded(ServerLevel level, Npc n, long now) {
        if (n.striker == null || now - n.struck > 2400L) {
            return;
        }
        net.minecraft.server.level.ServerPlayer player = null;
        for (net.minecraft.server.level.ServerPlayer p : level.m_6907_()) {
            if (p.m_20148_().equals(n.striker)) {
                player = p;
            }
        }
        if (player != null) {
            Faction side = com.hexhaki.piece.server.ProfileServer.of(player).faction();
            if (side == n.side.enemy()) {
                com.hexhaki.piece.server.ProfileServer.addRenown(player, 3L * com.hexhaki.piece.PieceRules.renownForRank(n.captainRank));
                player.m_5661_(net.minecraft.network.chat.Component.m_237113_(n.side == Faction.PIRATE ? "The pirate ship goes down!"
                    : "The Marine ship goes down!"), false);
            }
        }
    }

    /**
     * 4.5.5 (the owner: "haki"): a radial Conqueror's release of {@code radius} and {@code power} (0 to 1) strikes the sides' ships in it:
     * a blast on her side toward the releaser, as strong as a cannonball's to twice it by the charge.
     */
    public static void released(net.minecraft.server.level.ServerPlayer player, double radius, float power) {
        if (!(player.m_9236_() instanceof ServerLevel level) || SHIPS.isEmpty()) {
            return;
        }
        net.minecraft.world.phys.Vec3 from = player.m_20182_();
        for (Npc n : new ArrayList<>(SHIPS)) {
            net.minecraft.world.phys.Vec3 centre = n.at();
            double d = centre.m_82554_(from);
            if (n.sinking >= 0 || d > radius + n.plan.length() * 0.5) {
                continue;
            }
            double toward = Math.min(d, n.plan.sz() * 0.5);
            net.minecraft.world.phys.Vec3 at = d < 1.0E-3 ? centre : centre.m_82549_(from.m_82546_(centre).m_82490_(toward / d));
            struck(level, at, (float) (Cannonball.POWER * (1.0 + Math.max(0.0F, Math.min(1.0F, power)))), player, true);
        }
    }

    /**
     * A power strikes the sea's ships at {@code at} ({@code power} as an explosion's): the sides' ships there have their blocks broken as an
     * explosion would (ShipDamage.blast), and {@code by} is remembered as who struck them. The fruits' blasts (ConquerorAura.exploded),
     * the Conqueror's release (ConquerorRelease.apply) and cannon fire (Cannonball.hit) call it.
     */
    public static void struck(ServerLevel level, net.minecraft.world.phys.Vec3 at, float power, net.minecraft.world.entity.Entity by,
                              boolean breaks) {
        struck(level, at, power, by, breaks, false);
    }

    /**
     * As above; {@code fruit}: a Devil Fruit's blast (ConquerorAura.exploded). 4.9.0: a side's ship lying as the world's blocks has her
     * own blocks broken by it where it bursts (ShipWreck.breakAt; whatever it breaks of the land besides is its own), and the dragon's,
     * the Itsumade's and the Gura fruit's blasts are remembered ({@link Npc#ruinedAt}): if she is done for now, she blows apart.
     */
    public static void struck(ServerLevel level, net.minecraft.world.phys.Vec3 at, float power, net.minecraft.world.entity.Entity by,
                              boolean breaks, boolean fruit) {
        for (Npc n : new ArrayList<>(SHIPS)) {
            if (n.ship != null && (n.ship.m_213877_() || n.ship.grid == null) || n.sinking >= 0 || n.wrecked) {
                continue;
            }
            double reach = power + Math.max(n.plan.length(), n.plan.sz()) * 0.6;
            if (n.at().m_82557_(at) > reach * reach) {
                continue;
            }
            if (by instanceof net.minecraft.server.level.ServerPlayer player) {
                n.striker = player.m_20148_();
                n.struck = level.m_46467_();
                if (fruit && ShipWreck.ruinous(player)) {
                    n.ruinedAt = level.m_46467_();
                }
            }
            if (breaks && n.ship != null) {
                ShipDamage.hurt(level, n.ship, at, power);
            } else if (breaks && n.moored != null) {
                ShipWreck.breakAt(level, n, at, power);
            }
        }
    }

    /**
     * 4.9.0: a blow of {@code player}'s landing at {@code at} ({@code radius} its lightning's: ConquerorAura.mixed): if their fruit wrecks
     * everything (the dragon's, the Itsumade's, the Gura fruit's: ShipWreck.ruinous), a side's ship there is struck by it as by a blast
     * one and a half times as wide (her blocks broken; if she is done for now, she blows apart).
     */
    public static void ruinousBlow(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.phys.Vec3 at, double radius) {
        try {
            if (SHIPS.isEmpty() || player == null || at == null || !(player.m_9236_() instanceof ServerLevel level) || !ShipWreck.ruinous(player)) {
                return;
            }
            struck(level, at, (float) Math.max(2.0, Math.min(9.0, radius * 1.5)), player, true, true);
        } catch (RuntimeException failure) {
            // a ship never stops a move
        }
    }

    static final List<Npc> SHIPS = new ArrayList<>();

    private NpcShips() {
    }

    /** Whether {@code ship} is one of the sides' (her tag) that this server no longer knows (after a restart): to be removed. */
    static boolean orphan(ShipEntity ship) {
        if (!ship.getPersistentData().m_128441_(SHIP_TAG)) {
            return false;
        }
        for (Npc n : SHIPS) {
            if (n.ship == ship || n.pieces.contains(ship)) {
                return false;
            }
        }
        return true;
    }

    /** The side of a ship of the sides', or UNSET for a player's. */
    public static Faction side(ShipEntity ship) {
        for (Npc n : SHIPS) {
            if (n.ship == ship) {
                return n.side;
            }
        }
        return Faction.UNSET;
    }

    // ------------------------------------------------------------------------------------------------------------------ 4.5.8: duels

    /**
     * 4.5.8 (the owner: "Pirates and Marines will fight eachother if 2 ships cross paths (this has to be very careful in order to
     * minimize lag and possible bugs)"): every 20 ticks, each side's ship near a player (only there: nothing fights where no one sees)
     * keeps or finds her foe within ShipDuel.RANGE (a ship of the other side, or a player's ship with someone of the other side aboard;
     * one duel to an area), turns her broadside to it (ShipDuel.course: her course, sail() steers it and still turns her off the land),
     * fires one cannon of the side that bears every 3 to 5 seconds, and within ShipDuel.BOARD sends one of her crew leaping across.
     */
    static void duels(ServerLevel level, long now) {
        for (Npc n : SHIPS) {
            if (n.ship == null || n.sinking >= 0 || n.ship.m_213877_() || n.ship.physics == null) {
                n.foe = null; // at anchor: she weighs anchor first (phases)
                continue;
            }
            if (n.foe != null && (n.foe.m_213877_() || n.foe.physics == null || sinking(n.foe) || !enemy(n, n.foe)
                || n.foe.m_20280_(n.ship) > ShipDuel.BREAK * ShipDuel.BREAK)) {
                n.foe = null;
            }
            if (!playerNear(level, n.ship, STEER_NEAR)) {
                continue;
            }
            if (n.foe == null) {
                n.foe = findFoe(level, n);
                if (n.foe == null) {
                    continue;
                }
                n.nextShot = now + 40 + level.m_213780_().m_188503_(40);
                n.nextLeap = now + ShipDuel.LEAP_EVERY;
                Npc other = npc(n.foe);
                if (other != null && other.foe == null) {
                    other.foe = n.ship;
                    other.nextShot = now + 40 + level.m_213780_().m_188503_(40);
                    other.nextLeap = now + ShipDuel.LEAP_EVERY;
                }
            }
            ShipPhysics s = n.ship.physics;
            ShipPhysics f = n.foe.physics;
            double d = Math.hypot(f.x - s.x, f.z - s.z);
            n.course = ShipDuel.course(ShipDuel.bearing(f.x - s.x, f.z - s.z), heading(n.ship), d, ShipDuel.way(f.vx, f.vz));
            if (now >= n.nextShot) {
                n.nextShot = now + (fireShip(level, n, f.x, f.y, f.z, f.vx * 0.05, f.vz * 0.05) ? ShipDuel.SHOT_LEAST + level.m_213780_().m_188503_(ShipDuel.SHOT_MOST - ShipDuel.SHOT_LEAST + 1)
                    : 20);
            }
            if (d <= ShipDuel.BOARD && now >= n.nextLeap) {
                n.nextLeap = now + ShipDuel.LEAP_EVERY;
                leap(level, n, now);
            }
        }
    }

    static boolean playerNear(ServerLevel level, ShipEntity ship, double reach) {
        for (Player p : level.m_6907_()) {
            if (p.m_20280_(ship) < reach * reach) {
                return true;
            }
        }
        return false;
    }

    static boolean playerNear(ServerLevel level, Npc n, double reach) {
        for (Player p : level.m_6907_()) {
            if (n.distanceSq(p) < reach * reach) {
                return true;
            }
        }
        return false;
    }

    /** 4.6.1: a side's ship gone for good: her crew, and her ship or (at anchor) her blocks taken out of the world, the sea let back. */
    static void remove(ServerLevel level, Npc n) {
        n.crew.forEach(c -> c.m_146870_());
        n.boats.keySet().forEach(b -> b.m_146870_());
        n.boats.clear();
        n.pieces.forEach(p -> p.m_146870_()); // 4.9.0: her wreck's blocks on the sea floor stay; a piece still going down is gone
        n.pieces.clear();
        if (n.ship != null) {
            n.ship.m_146870_();
        }
        if (n.moored != null) {
            ShipAssembly.clear(level, n.moored);
            n.moored = null;
        }
    }

    /**
     * 4.6.1: the server stopping: every side's ship at anchor taken out of the world with her crew (they are never kept: a ship left in
     * the world's blocks would lie there, unknown, after the restart).
     */
    @SubscribeEvent
    public static void stopping(net.minecraftforge.event.server.ServerStoppingEvent event) {
        for (Npc n : SHIPS) {
            if (n.level != null) {
                remove(n.level, n);
            }
        }
        SHIPS.clear();
        LEAPS.clear();
    }

    /** Whether {@code ship} is {@code n}'s enemy: a ship of the other side, or a player's ship with someone of the other side aboard. */
    static boolean enemy(Npc n, ShipEntity ship) {
        Faction side = side(ship);
        if (side != Faction.UNSET) {
            return side == n.side.enemy();
        }
        for (net.minecraft.world.entity.Entity e : ship.m_20197_()) {
            if (e instanceof net.minecraft.server.level.ServerPlayer p && !p.m_7500_() && !p.m_5833_()
                && com.hexhaki.piece.server.ProfileServer.of(p).faction() == n.side.enemy()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Her nearest enemy within ShipDuel.RANGE that is not sinking and not fighting another (a side's ship), unless another duel is going
     * on within twice that of her (one duel to an area).
     */
    static ShipEntity findFoe(ServerLevel level, Npc n) {
        for (Npc m : SHIPS) {
            if (m != n && m.foe != null && m.foe != n.ship && m.at().m_82557_(n.at()) < 4.0 * ShipDuel.RANGE * ShipDuel.RANGE) {
                return null;
            }
        }
        ShipEntity best = null;
        double nearest = ShipDuel.RANGE * ShipDuel.RANGE;
        double r = ShipDuel.RANGE;
        double cx = n.ship.m_20185_();
        double cy = n.ship.m_20186_();
        double cz = n.ship.m_20189_();
        for (ShipEntity other : level.m_45976_(ShipEntity.class, new AABB(cx - r, cy - 32.0, cz - r, cx + r, cy + 32.0, cz + r))) {
            if (other == n.ship || other.physics == null || other.m_213877_() || sinking(other) || !enemy(n, other)) {
                continue;
            }
            Npc o = npc(other);
            if (o != null && o.foe != null && o.foe != n.ship) {
                continue;
            }
            double d = other.m_20280_(n.ship);
            if (d < nearest) {
                nearest = d;
                best = other;
            }
        }
        return best;
    }

    /** Her cannons' cells (ShipCannonBlock), found again when her blocks change. */
    static int[] cannons(Npc n) {
        if (n.cannonsFor != n.ship.gridVersion) {
            java.util.List<Integer> found = new ArrayList<>();
            int[] cells = n.ship.grid.cells;
            for (int i = 0; i < cells.length; i++) {
                if (cells[i] != 0 && n.ship.palette[cells[i]].m_60734_() instanceof ShipCannonBlock) {
                    found.add(i);
                }
            }
            n.cannons = found.stream().mapToInt(Integer::intValue).toArray();
            n.cannonsFor = n.ship.gridVersion;
        }
        return n.cannons;
    }

    /** 4.5.8: a fighter leaping across to her foe: where from, where to (her foe's frame, or beside one of the other side aboard). */
    static final class Leap {
        final SeaFighter who;
        final Npc from;
        final ShipEntity to;
        final double lx;
        final double ly;
        final double lz;
        final net.minecraft.world.entity.Entity beside;
        final double[] start;
        int tick;

        Leap(SeaFighter who, Npc from, ShipEntity to, double lx, double ly, double lz, net.minecraft.world.entity.Entity beside, double[] start) {
            this.who = who;
            this.from = from;
            this.to = to;
            this.lx = lx;
            this.ly = ly;
            this.lz = lz;
            this.beside = beside;
            this.start = start;
        }
    }

    static final List<Leap> LEAPS = new ArrayList<>();

    /**
     * One of her crew (not her captain while others are left) leaps across to her foe: onto a free place of a side's ship's deck
     * (ShipPlans.crewSpots), or beside one of the other side aboard a player's ship. Off her deck at once, carried over in a hop
     * (ShipDuel.leap, ShipDuel.LEAP_TICKS) to where that place is then (her foe moves), and aboard there.
     */
    static void leap(ServerLevel level, Npc n, long now) {
        List<SeaFighter> ready = new ArrayList<>();
        for (SeaFighter f : n.crew) {
            boolean leaping = false;
            for (Leap l : LEAPS) {
                leaping |= l.who == f;
            }
            // her own side's only (boarders of the other side who came over are on her list too)
            if (f.m_6084_() && f.m_20202_() == n.ship && !leaping && f.faction() == n.side) {
                ready.add(f);
            }
        }
        if (ready.size() > 1) {
            ready.remove(n.captain);
        }
        if (ready.isEmpty()) {
            return;
        }
        SeaFighter who = ready.get(level.m_213780_().m_188503_(ready.size()));
        Npc other = npc(n.foe);
        double lx = Double.NaN;
        double ly = Double.NaN;
        double lz = Double.NaN;
        net.minecraft.world.entity.Entity beside = null;
        if (other != null) {
            // 4.6.1: a free place of her deck as her blocks are now (a ship weighed from anchor lies turned in her own grid)
            double[] spot = deckSpot(n.foe.grid, level.m_213780_().m_188503_(1 << 20));
            if (spot == null) {
                return;
            }
            lx = spot[0];
            ly = spot[1];
            lz = spot[2];
        } else {
            for (net.minecraft.world.entity.Entity e : n.foe.m_20197_()) {
                if (e instanceof net.minecraft.server.level.ServerPlayer p && enemyPlayer(n, p)) {
                    beside = p;
                }
            }
            if (beside == null) {
                return;
            }
        }
        double[] start = {who.m_20185_(), who.m_20186_(), who.m_20189_()};
        n.ship.letGo(who);
        // off her deck at once, going up: else her own ShipCrowd.tick finds it standing on her and takes it aboard again
        double[] end = new double[3];
        if (beside != null) {
            end[0] = beside.m_20185_();
            end[1] = beside.m_20186_();
            end[2] = beside.m_20189_();
        } else {
            n.foe.physics.toWorld(lx, ly, lz, end);
        }
        double[] first = ShipDuel.leap(start, end, 1.0 / ShipDuel.LEAP_TICKS);
        who.m_6034_(first[0], first[1], first[2]);
        who.m_20334_(0.0, 0.4, 0.0);
        LEAPS.add(new Leap(who, n, n.foe, lx, ly, lz, beside, start));
    }

    static boolean enemyPlayer(Npc n, net.minecraft.server.level.ServerPlayer p) {
        return !p.m_7500_() && !p.m_5833_() && com.hexhaki.piece.server.ProfileServer.of(p).faction() == n.side.enemy();
    }

    /** Each tick: every leaper carried along its hop; landed, aboard her foe (a side's ship's crew now, or loose on a player's ship). */
    static void leaps(ServerLevel level) {
        for (Iterator<Leap> it = LEAPS.iterator(); it.hasNext(); ) {
            Leap l = it.next();
            SeaFighter who = l.who;
            boolean gone = l.to.m_213877_() || l.to.physics == null || sinking(l.to);
            if (!who.m_6084_() || gone || who.m_20159_()) {
                if (who.m_6084_() && who.m_20202_() == l.to) {
                    landed(l); // her foe's ShipCrowd took it aboard as it came down onto her deck
                } else if (who.m_6084_() && !who.m_20159_()) {
                    loose(l); // her foe went down under it: it falls where it is
                }
                it.remove();
                continue;
            }
            double[] end = new double[3];
            if (l.beside != null) {
                end[0] = l.beside.m_20185_();
                end[1] = l.beside.m_20186_();
                end[2] = l.beside.m_20189_();
            } else {
                l.to.physics.toWorld(l.lx, l.ly, l.lz, end);
            }
            l.tick++;
            double[] at = ShipDuel.leap(l.start, end, l.tick / (double) ShipDuel.LEAP_TICKS);
            who.m_6034_(at[0], at[1], at[2]);
            who.m_20334_(0.0, 0.0, 0.0);
            who.f_19789_ = 0.0F;
            float yaw = (float) Math.toDegrees(Math.atan2(-(end[0] - l.start[0]), end[2] - l.start[2]));
            who.m_146922_(yaw);
            who.f_20883_ = yaw;
            who.f_20885_ = yaw;
            if (l.tick < ShipDuel.LEAP_TICKS) {
                continue;
            }
            it.remove();
            if (l.beside != null) {
                // beside the one it leapt at, on their ship (no room: it lands where it is); no side's crew any more either way
                if (l.beside.m_20202_() == l.to) {
                    ShipCrowd.boardBeside(l.beside, who);
                }
                loose(l);
                continue;
            }
            ShipCrowd.board(l.to, who, l.lx, l.ly, l.lz);
            landed(l);
        }
    }

    /** A leaper aboard her foe: on her foe's list now (gone with her, never left behind as a stranger), tagged hers. */
    static void landed(Leap l) {
        l.from.crew.remove(l.who);
        Npc other = npc(l.to);
        if (other != null) {
            other.crew.add(l.who);
            l.who.getPersistentData().m_128359_(CREW_TAG, l.to.m_20148_().toString());
        } else {
            l.who.getPersistentData().m_128473_(CREW_TAG);
        }
    }

    /** A leaper no longer of any ship's crew: off her list, her tag taken off (an ordinary fighter where it is). */
    static void loose(Leap l) {
        l.from.crew.remove(l.who);
        l.who.getPersistentData().m_128473_(CREW_TAG);
    }

    @SubscribeEvent
    public static void levelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return;
        }
        long now = level.m_46467_();
        if (!LEAPS.isEmpty()) {
            leaps(level);
        }
        ShipWreck.tick(level, now); // 4.9.0: a ship blowing apart, burst by burst
        if (now % 20 == 0 && !SHIPS.isEmpty()) {
            integrity(level, now);
            for (Npc n : new ArrayList<>(SHIPS)) {
                if (n.moored != null && n.sinking < 0 && !n.wrecked && playerNear(level, n, STEER_NEAR)) {
                    ShipCrew.watch(level, n, now); // 4.9.0: her crew to her cannons, or ashore in boats
                }
                ShipCrew.boats(level, n, now);
            }
        }
        if (now % CHECK != 0) {
            return;
        }
        List<? extends Player> players = level.m_6907_();
        // the gone forgotten; the far kept until no one has been near for a while, then removed with their crews
        for (Iterator<Npc> it = SHIPS.iterator(); it.hasNext(); ) {
            Npc n = it.next();
            if (n.moored == null && (n.ship == null || n.ship.m_213877_()) && !n.wrecked) {
                n.crew.forEach(c -> c.m_146870_());
                it.remove();
                continue;
            }
            for (Player p : players) {
                if (n.distanceSq(p) < FAR * FAR) {
                    n.seen = now;
                }
            }
            if (now - n.seen > GONE_AFTER) {
                remove(level, n);
                it.remove();
            }
        }
        // crew left from before a restart, near the players: gone
        for (Player p : players) {
            for (SeaFighter f : level.m_6443_(SeaFighter.class, p.m_20191_().m_82400_(MOST_AWAY), f -> f.getPersistentData().m_128441_(CREW_TAG))) {
                boolean known = false;
                for (Npc n : SHIPS) {
                    known |= n.crew.contains(f);
                }
                if (!known) {
                    f.m_146870_();
                }
            }
        }
        if (SHIPS.size() >= MOST || players.isEmpty()) {
            return;
        }
        // one new ship by a player who has none near
        Player who = players.get(level.m_213780_().m_188503_(players.size()));
        for (Npc n : SHIPS) {
            if (n.distanceSq(who) < NEAR * NEAR) {
                return;
            }
        }
        double angle = level.m_213780_().m_188500_() * Math.PI * 2.0;
        double away = LEAST + (MOST_AWAY - LEAST) * level.m_213780_().m_188500_();
        double x = who.m_20185_() + Math.cos(angle) * away;
        double z = who.m_20189_() + Math.sin(angle) * away;
        Faction side = level.m_213780_().m_188499_() ? Faction.PIRATE : Faction.MARINE;
        ShipPlans.Size size = pick(level.m_213780_().m_188500_(), flagshipAtSea(side));
        if (!open(level, x, z, size)) {
            return;
        }
        for (ShipEntity other : level.m_45976_(ShipEntity.class, new AABB(x - APART, level.m_141937_(), z - APART, x + APART, level.m_151558_(),
            z + APART))) {
            if (other != null) {
                return;
            }
        }
        for (Npc other : SHIPS) {
            double ox = other.at().f_82479_ - x;
            double oz = other.at().f_82481_ - z;
            if (ox * ox + oz * oz < APART * APART) {
                return; // 4.9.0: the sides' ships are the world's blocks now, no longer found as ships
            }
        }
        spawn(level, side, x, z, now, -1, size);
    }

    /** Deep open sea under and round (x, z): water at the sea's level and {@link #DEEP} under it, air over it, the chunks loaded. */
    static boolean open(ServerLevel level, double x, double z) {
        return open(level, x, z, ShipPlans.Size.BRIG);
    }

    /** 4.9.1: how far round her middle the sea must be open for a ship of {@code size} (any way she lies), and how deep. */
    public static int reach(ShipPlans.Size size) {
        return switch (size) {
            case SLOOP -> 14;
            case BRIG -> 18;
            case FRIGATE -> 24;
            case FLAGSHIP -> 56;
        };
    }

    static boolean open(ServerLevel level, double x, double z, ShipPlans.Size size) {
        int sea = level.m_5736_();
        int r = reach(size);
        int depth = size == ShipPlans.Size.FLAGSHIP ? DEEP + 4 : DEEP;
        for (int dx = -r; dx <= r; dx += 8) {
            for (int dz = -r; dz <= r; dz += 8) {
                BlockPos top = BlockPos.m_274561_(x + dx, sea - 1, z + dz);
                if (!level.m_46805_(top)) {
                    return false;
                }
                BlockState surface = level.m_8055_(top);
                BlockState deep = level.m_8055_(BlockPos.m_274561_(x + dx, sea - 1 - depth, z + dz));
                BlockState over = level.m_8055_(BlockPos.m_274561_(x + dx, sea + 1, z + dz));
                if (surface.m_60819_().m_76178_() || deep.m_60819_().m_76178_() || !over.m_60795_()) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * 4.5.7 (the next prompt: "a test command (as /hexpiece poster) that spawns a side's ship near the player, so the owner can test the
     * ships at once"): {@code /hexpiece ship pirate|marine}: a ship of {@code side} on the deep sea {@link #TEST_NEAR} to {@link #TEST_FAR}
     * blocks from {@code player} (first where they look, then round them), lying broadside to them, her crew aboard; past the world's
     * cap and the distances kept between ships (it is a test). Null if no deep open sea is near enough.
     */
    public static final double TEST_NEAR = 36.0;
    public static final double TEST_FAR = 72.0;

    public static boolean spawnNear(net.minecraft.server.level.ServerPlayer player, Faction side) {
        return spawnNear(player, side, ShipPlans.Size.BRIG);
    }

    /** 4.9.1: as above, a ship of {@code size} ({@code /hexpiece ship pirate flagship}): far enough off that she clears the player. */
    public static boolean spawnNear(net.minecraft.server.level.ServerPlayer player, Faction side, ShipPlans.Size size) {
        if (!(player.m_9236_() instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return false;
        }
        double look = Math.toRadians(player.m_146908_());
        // Minecraft's yaw: 0 looks toward +Z, 90 toward -X
        double lx = -Math.sin(look);
        double lz = Math.cos(look);
        double least = Math.max(TEST_NEAR, reach(size) + 12.0);
        for (double away = least; away <= least + TEST_FAR - TEST_NEAR; away += 12.0) {
            for (double turn : new double[] {0.0, 0.5, -0.5, 1.0, -1.0, 1.6, -1.6, 2.2, -2.2, Math.PI}) {
                double dx = lx * Math.cos(turn) - lz * Math.sin(turn);
                double dz = lx * Math.sin(turn) + lz * Math.cos(turn);
                double x = player.m_20185_() + dx * away;
                double z = player.m_20189_() + dz * away;
                if (!open(level, x, z, size)) {
                    continue;
                }
                // broadside to the player (4.9.0: her cannons, out over her sides, bear on them): her length (her grid's x: along the
                // world's x for an even quarter, z for an odd one) across the way to her
                return spawn(level, side, x, z, level.m_46467_(), broadside(dx, dz), size) != null;
            }
        }
        return false;
    }

    /** 4.9.0: the quarter that lays her length across the way (dx, dz) to her: her broadside toward whoever is that way. */
    public static int broadside(double dx, double dz) {
        return Math.abs(dx) > Math.abs(dz) ? 1 : 0;
    }

    /**
     * A ship of {@code side} at (x, z) on the sea, her crew aboard. 4.9.0 (the owner: "Ships will no longer spawn as entities, they will
     * spawn as a structures ... it will spawn with the same NPCS"): laid at once as the world's blocks (built as a ship to find where she
     * floats, then docked there without ever being in the world: ShipAssembly.dockAt), her bow along {@code quarter} quarters (-1: at
     * random), her crew standing on her deck. Null if there is no room for her there.
     */
    static Npc spawn(ServerLevel level, Faction side, double x, double z, long now, int quarter, ShipPlans.Size size) {
        ShipPlans.Plan plan = ShipPlans.of(side == Faction.PIRATE, size);
        BlockState[] states = new BlockState[plan.palette().length];
        states[0] = Blocks.f_50016_.m_49966_();
        for (int i = 1; i < states.length; i++) {
            // 4.5.8: "[facing=south]" turns a cannon's barrel to +Z (ShipPlans.CANNON_SOUTH); 4.6.0: "[facing=west]" her helm's wheel aft
            String name = plan.palette()[i];
            net.minecraft.core.Direction facing = name.endsWith("[facing=south]") ? net.minecraft.core.Direction.SOUTH
                : name.endsWith("[facing=west]") ? net.minecraft.core.Direction.WEST : null;
            String[] id = (name.indexOf('[') >= 0 ? name.substring(0, name.indexOf('[')) : name).split(":", 2);
            Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id[0], id[1]));
            states[i] = block == null ? Blocks.f_50016_.m_49966_() : block.m_49966_();
            if (facing != null && (block instanceof ShipCannonBlock || block instanceof ShipHelmBlock)) {
                states[i] = states[i].m_61124_(net.minecraft.world.level.block.HorizontalDirectionalBlock.f_54117_, facing);
            }
        }
        ShipGrid grid = ShipAssembly.grid(level, plan.sx(), plan.sy(), plan.sz(), plan.cells().clone(), states);
        ShipEntity ship = PieceEntities.SHIP.get().m_20615_(level);
        if (ship == null) {
            return null;
        }
        double y = level.m_5736_();
        ship.m_6034_(x, y, z);
        ship.build(grid, states, 1.0F, 0.0F, plan.helm(), x, y, z);
        int q = quarter >= 0 ? quarter & 3 : level.m_213780_().m_188503_(4);
        ship.physics.yaw = q * Math.PI / 2.0;
        ship.physics.roll = 0.0;
        ship.physics.pitch = 0.0;
        ship.snapshot();
        ShipAssembly.Docked docked = ShipAssembly.dockAt(ship, null); // never added to the world: only laid
        if (docked == null) {
            return null;
        }
        Npc npc = new Npc(null, side, now);
        npc.plan = plan;
        npc.size = size;
        npc.hull = plan.blocks();
        npc.level = level;
        npc.dock = docked;
        npc.moored = new ArrayList<>(docked.places());
        npc.helmAt = docked.helm();
        for (BlockPos p : npc.moored) {
            if (level.m_8055_(p).m_60734_() instanceof ShipCannonBlock) {
                npc.guns.add(p);
            }
        }
        double[] mid = docked.world(plan.length() / 2.0, plan.deck() + 1, plan.sz() / 2.0);
        npc.mx = mid[0];
        npc.my = mid[1];
        npc.mz = mid[2];
        SHIPS.add(npc);
        crew(level, npc, plan);
        return npc;
    }

    /** 4.9.1: how many of her side's fighters crew a ship of {@code size} (least, most). */
    public static int[] crewCount(ShipPlans.Size size) {
        return switch (size) {
            case SLOOP -> new int[] {2, 4};
            case BRIG -> new int[] {2, 8};
            case FRIGATE -> new int[] {5, 10};
            case FLAGSHIP -> new int[] {12, 20};
        };
    }

    /**
     * 4.9.1: the size of a new ship of {@code side} (a roll 0..1): sloops, brigs and frigates (SLOOP_ODDS, BRIG_ODDS, the rest), now and
     * then (FLAGSHIP_ODDS) her side's flagship, never while one of hers is at sea already.
     */
    static final double FLAGSHIP_ODDS = 0.1;
    static final double SLOOP_ODDS = 0.3;
    static final double BRIG_ODDS = 0.35;

    public static ShipPlans.Size pick(double roll, boolean flagshipAtSea) {
        if (roll < FLAGSHIP_ODDS) {
            return flagshipAtSea ? ShipPlans.Size.FRIGATE : ShipPlans.Size.FLAGSHIP;
        }
        roll = (roll - FLAGSHIP_ODDS) / (1.0 - FLAGSHIP_ODDS);
        return roll < SLOOP_ODDS ? ShipPlans.Size.SLOOP : roll < SLOOP_ODDS + BRIG_ODDS ? ShipPlans.Size.BRIG : ShipPlans.Size.FRIGATE;
    }

    static boolean flagshipAtSea(Faction side) {
        for (Npc n : SHIPS) {
            if (n.side == side && n.size == ShipPlans.Size.FLAGSHIP && !n.wrecked) {
                return true;
            }
        }
        return false;
    }

    /** 4.9.0: the box her blocks fill (her crew's wandering kept within it). */
    static AABB box(Npc n) {
        int x0 = Integer.MAX_VALUE;
        int y0 = Integer.MAX_VALUE;
        int z0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int y1 = Integer.MIN_VALUE;
        int z1 = Integer.MIN_VALUE;
        for (BlockPos p : n.moored) {
            x0 = Math.min(x0, p.m_123341_());
            y0 = Math.min(y0, p.m_123342_());
            z0 = Math.min(z0, p.m_123343_());
            x1 = Math.max(x1, p.m_123341_());
            y1 = Math.max(y1, p.m_123342_());
            z1 = Math.max(z1, p.m_123343_());
        }
        return new AABB(x0, y0, z0, x1 + 1, y1 + 1, z1 + 1);
    }

    /**
     * 2 to 8 of her side's fighters on her deck: a captain of the top tier, now and then an officer, the rest grunts. 4.9.0: standing on
     * her blocks (no longer riding her), their wandering kept on her.
     */
    static void crew(ServerLevel level, Npc npc, ShipPlans.Plan plan) {
        int[] span = crewCount(npc.size);
        int count = span[0] + level.m_213780_().m_188503_(span[1] - span[0] + 1);
        FightingStyle[] styles = SeaRules.styles(npc.side);
        // 4.5.7: each on a free place of her deck (4.5.4 put two of eight inside her aft mast)
        double[][] spots = ShipPlans.crewSpots(plan, count);
        AABB keep = box(npc);
        for (int i = 0; i < spots.length; i++) {
            int tier = i == 0 ? 2 : i == 1 && level.m_213780_().m_188500_() < 0.5 ? 1 : 0;
            SeaFighter fighter = (npc.side == Faction.MARINE ? PieceEntities.MARINE : PieceEntities.PIRATE).get().m_20615_(level);
            if (fighter == null) {
                continue;
            }
            double[] w = npc.dock.world(spots[i][0], plan.deck() + 1, spots[i][1]);
            fighter.m_7678_(w[0], w[1], w[2], (float) (level.m_213780_().m_188500_() * 360.0), 0.0F);
            fighter.setup(SeaRules.look(tier, level.m_213780_().m_188503_(16)), styles[level.m_213780_().m_188503_(styles.length)]);
            if (i == 0) {
                npc.captainRank = fighter.seaRank();
                npc.captain = fighter;
            }
            fighter.getPersistentData().m_128359_(CREW_TAG, "moored");
            fighter.keepWithin = keep;
            level.m_7967_(fighter);
            npc.crew.add(fighter);
        }
    }
}
