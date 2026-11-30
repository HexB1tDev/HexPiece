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
        final ShipEntity ship;
        final Faction side;
        final List<SeaFighter> crew = new ArrayList<>();
        long seen;
        /** 4.5.5: her blocks at launch; when she began to sink (-1 afloat); who last struck her and when. */
        int hull;
        /** 4.5.6: the yaw she holds (ShipPhysics.yaw: her bow toward (cos, -sin) of it). */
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

        Npc(ShipEntity ship, Faction side, long seen) {
            this.ship = ship;
            this.side = side;
            this.seen = seen;
        }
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

    /** Whether {@code ship} is going down (ShipServer.tick: her own sinking instead of the sea's lift). */
    static boolean sinking(ShipEntity ship) {
        Npc n = npc(ship);
        return n != null && n.sinking >= 0;
    }

    /** A sinking ship's tick: lower, listing and down by the head, until she is gone with her crew. */
    static void sink(ShipEntity ship, ServerLevel level) {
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
        if (n.sinking >= 0 || n.ship.m_213877_() || n.ship.physics == null || n.ship.pilot >= 0) {
            return;
        }
        ShipPhysics s = n.ship.physics;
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
        s.rudder = rudder(n.course, s.yaw);
        s.throttle = THROTTLE;
    }

    /** The rudder that brings a ship of {@code yaw} round to {@code course} (+ rudder turns her yaw down: ShipPhysics). */
    public static double rudder(double course, double yaw) {
        double err = Math.IEEEremainder(course - yaw, Math.PI * 2.0);
        return -Math.max(-1.0, Math.min(1.0, err * 2.0));
    }

    /** Every 20 ticks: each afloat ship's integrity; under it, or her deck under the sea, she begins to sink. */
    static void integrity(ServerLevel level, long now) {
        for (Npc n : SHIPS) {
            if (n.sinking >= 0 || n.ship.m_213877_() || n.ship.grid == null) {
                continue;
            }
            double left = blocks(n.ship) / (double) Math.max(1, n.hull);
            double[] deck = new double[3];
            n.ship.physics.toWorld(ShipPlans.LENGTH / 2.0, ShipPlans.DECK + 1, ShipPlans.BEAM / 2.0, deck);
            if (left < INTEGRITY || deck[1] < level.m_5736_() - 0.5) {
                n.sinking = now;
                rewarded(level, n, now);
            }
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
            net.minecraft.world.phys.Vec3 centre = n.ship.m_20182_();
            double d = centre.m_82554_(from);
            if (n.sinking >= 0 || d > radius + ShipPlans.LENGTH * 0.5) {
                continue;
            }
            double toward = Math.min(d, ShipPlans.BEAM * 0.5);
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
        for (Npc n : SHIPS) {
            if (n.ship.m_213877_() || n.ship.grid == null || n.sinking >= 0) {
                continue;
            }
            double reach = power + Math.max(ShipPlans.LENGTH, ShipPlans.BEAM) * 0.6;
            if (n.ship.m_20182_().m_82557_(at) > reach * reach) {
                continue;
            }
            if (by instanceof net.minecraft.server.level.ServerPlayer player) {
                n.striker = player.m_20148_();
                n.struck = level.m_46467_();
            }
            if (breaks) {
                ShipDamage.hurt(level, n.ship, at, power);
            }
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
            if (n.ship == ship) {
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
            if (n.sinking >= 0 || n.ship.m_213877_() || n.ship.physics == null) {
                n.foe = null;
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
            n.course = ShipDuel.course(ShipDuel.bearing(f.x - s.x, f.z - s.z), s.yaw, d, ShipDuel.way(f.vx, f.vz));
            if (now >= n.nextShot) {
                n.nextShot = now + (fire(level, n) ? ShipDuel.SHOT_LEAST + level.m_213780_().m_188503_(ShipDuel.SHOT_MOST - ShipDuel.SHOT_LEAST + 1)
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
            if (m != n && m.foe != null && m.foe != n.ship && m.ship.m_20280_(n.ship) < 4.0 * ShipDuel.RANGE * ShipDuel.RANGE) {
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

    /**
     * One shot at her foe: of her cannons whose barrel's swing bears on it (CannonAim.TURN), the one that bears best; laid by the shot's
     * own flight (ShipDuel.elevation) on where her foe will be when it arrives (their ways' difference), scattered a little
     * (ShipDuel.SCATTER: not every shot strikes). False if none bears or she is out of reach.
     */
    static boolean fire(ServerLevel level, Npc n) {
        ShipPhysics s = n.ship.physics;
        ShipPhysics f = n.foe.physics;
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
            double tx = f.x - o[0];
            double tz = f.z - o[2];
            double l = Math.hypot(tx, tz);
            double lw = Math.hypot(w[0], w[2]);
            double dot = l < 1.0E-6 || lw < 1.0E-6 ? -1.0 : (tx * w[0] + tz * w[2]) / (l * lw);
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
        double tx = f.x - o[0];
        double tz = f.z - o[2];
        double d = Math.hypot(tx, tz);
        double e = ShipDuel.elevation(d, f.y - o[1]);
        if (Double.isNaN(e) || d > ShipDuel.FIRE_RANGE) {
            return false;
        }
        // where she will be when the shot gets there (the shot carries her own way: their difference), laid again for that
        int ticks = ShipDuel.flight(e, d);
        tx += (f.vx - s.vx) * 0.05 * ticks;
        tz += (f.vz - s.vz) * 0.05 * ticks;
        d = Math.hypot(tx, tz);
        e = ShipDuel.elevation(d, f.y - o[1]);
        if (Double.isNaN(e)) {
            return false;
        }
        java.util.Random rnd = new java.util.Random(level.m_46467_() * 31L + n.ship.m_19879_());
        double across = rnd.nextGaussian() * ShipDuel.SCATTER;
        e += rnd.nextGaussian() * ShipDuel.SCATTER_UP;
        double c = Math.cos(across);
        double sn = Math.sin(across);
        double lx = (tx * c - tz * sn) / d;
        double lz = (tx * sn + tz * c) / d;
        double[] way = CannonAim.aim(bx[0], bx[1], lx * Math.cos(e), Math.sin(e), lz * Math.cos(e));
        int shooter = n.captain != null && n.captain.m_6084_() ? n.captain.m_19879_() : -1;
        return Cannons.fromNpc(level, n.ship, best, way, shooter);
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
            ShipPlans.Plan plan = other.side == Faction.PIRATE ? ShipPlans.pirate() : ShipPlans.marine();
            double[][] spots = ShipPlans.crewSpots(plan, 8);
            double[] spot = spots[level.m_213780_().m_188503_(spots.length)];
            lx = spot[0];
            ly = ShipPlans.DECK + 1;
            lz = spot[1];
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
        if (now % 20 == 0 && !SHIPS.isEmpty()) {
            integrity(level, now);
            duels(level, now);
            for (Npc n : SHIPS) {
                sail(level, n);
            }
        }
        if (now % CHECK != 0) {
            return;
        }
        List<? extends Player> players = level.m_6907_();
        // the gone forgotten; the far kept until no one has been near for a while, then removed with their crews
        for (Iterator<Npc> it = SHIPS.iterator(); it.hasNext(); ) {
            Npc n = it.next();
            if (n.ship.m_213877_()) {
                n.crew.forEach(c -> c.m_146870_());
                it.remove();
                continue;
            }
            for (Player p : players) {
                if (p.m_20280_(n.ship) < FAR * FAR) {
                    n.seen = now;
                }
            }
            if (now - n.seen > GONE_AFTER) {
                n.crew.forEach(c -> c.m_146870_());
                n.ship.m_146870_();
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
            if (n.ship.m_20280_(who) < NEAR * NEAR) {
                return;
            }
        }
        double angle = level.m_213780_().m_188500_() * Math.PI * 2.0;
        double away = LEAST + (MOST_AWAY - LEAST) * level.m_213780_().m_188500_();
        double x = who.m_20185_() + Math.cos(angle) * away;
        double z = who.m_20189_() + Math.sin(angle) * away;
        if (!open(level, x, z)) {
            return;
        }
        for (ShipEntity other : level.m_45976_(ShipEntity.class, new AABB(x - APART, level.m_141937_(), z - APART, x + APART, level.m_151558_(),
            z + APART))) {
            if (other != null) {
                return;
            }
        }
        spawn(level, level.m_213780_().m_188499_() ? Faction.PIRATE : Faction.MARINE, x, z, now);
    }

    /** Deep open sea under and round (x, z): water at the sea's level and {@link #DEEP} under it, air over it, the chunks loaded. */
    static boolean open(ServerLevel level, double x, double z) {
        int sea = level.m_5736_();
        for (int dx = -16; dx <= 16; dx += 8) {
            for (int dz = -8; dz <= 8; dz += 8) {
                BlockPos top = BlockPos.m_274561_(x + dx, sea - 1, z + dz);
                if (!level.m_46805_(top)) {
                    return false;
                }
                BlockState surface = level.m_8055_(top);
                BlockState deep = level.m_8055_(BlockPos.m_274561_(x + dx, sea - 1 - DEEP, z + dz));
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

    public static ShipEntity spawnNear(net.minecraft.server.level.ServerPlayer player, Faction side) {
        if (!(player.m_9236_() instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return null;
        }
        double look = Math.toRadians(player.m_146908_());
        // Minecraft's yaw: 0 looks toward +Z, 90 toward -X
        double lx = -Math.sin(look);
        double lz = Math.cos(look);
        for (double away = TEST_NEAR; away <= TEST_FAR; away += 12.0) {
            for (double turn : new double[] {0.0, 0.5, -0.5, 1.0, -1.0, 1.6, -1.6, 2.2, -2.2, Math.PI}) {
                double dx = lx * Math.cos(turn) - lz * Math.sin(turn);
                double dz = lx * Math.sin(turn) + lz * Math.cos(turn);
                double x = player.m_20185_() + dx * away;
                double z = player.m_20189_() + dz * away;
                if (!open(level, x, z)) {
                    continue;
                }
                ShipEntity ship = spawn(level, side, x, z, level.m_46467_());
                if (ship != null) {
                    // broadside to the player: her bow, (cos, -sin) of her yaw, (dz, -dx): across the way (dx, dz) to her
                    double yaw = Math.atan2(dx, dz);
                    ship.physics.yaw = yaw;
                    ship.snapshot();
                    System.arraycopy(ship.now, 0, ship.was, 0, 6);
                    Npc npc = npc(ship);
                    if (npc != null) {
                        npc.course = yaw;
                        double[] w = new double[3];
                        for (SeaFighter f : npc.crew) {
                            ShipRider r = ship.riders.get(f.m_19879_());
                            if (r != null) {
                                ship.physics.toWorld(r.x, r.y, r.z, w);
                                f.m_6034_(w[0], w[1], w[2]);
                            }
                        }
                    }
                }
                return ship;
            }
        }
        return null;
    }

    /** A ship of {@code side} at (x, z) on the sea, her heading at random, her crew aboard. */
    static ShipEntity spawn(ServerLevel level, Faction side, double x, double z, long now) {
        ShipPlans.Plan plan = side == Faction.PIRATE ? ShipPlans.pirate() : ShipPlans.marine();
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
        ship.physics.yaw = level.m_213780_().m_188500_() * Math.PI * 2.0;
        ship.snapshot();
        ship.getPersistentData().m_128405_(SHIP_TAG, side.ordinal());
        level.m_7967_(ship);
        Npc npc = new Npc(ship, side, now);
        npc.hull = plan.blocks();
        npc.course = ship.physics.yaw;
        SHIPS.add(npc);
        crew(level, npc, plan);
        return ship;
    }

    /** 2 to 8 of her side's fighters on her deck: a captain of the top tier, now and then an officer, the rest grunts. */
    static void crew(ServerLevel level, Npc npc, ShipPlans.Plan plan) {
        int count = 2 + level.m_213780_().m_188503_(7);
        FightingStyle[] styles = SeaRules.styles(npc.side);
        // 4.5.7: each on a free place of her deck (4.5.4 put two of eight inside her aft mast)
        double[][] spots = ShipPlans.crewSpots(plan, count);
        for (int i = 0; i < spots.length; i++) {
            int tier = i == 0 ? 2 : i == 1 && level.m_213780_().m_188500_() < 0.5 ? 1 : 0;
            SeaFighter fighter = (npc.side == Faction.MARINE ? PieceEntities.MARINE : PieceEntities.PIRATE).get().m_20615_(level);
            if (fighter == null) {
                continue;
            }
            double lx = spots[i][0];
            double lz = spots[i][1];
            double ly = ShipPlans.DECK + 1;
            double[] w = new double[3];
            npc.ship.physics.toWorld(lx, ly, lz, w);
            fighter.m_7678_(w[0], w[1], w[2], (float) (level.m_213780_().m_188500_() * 360.0), 0.0F);
            fighter.setup(SeaRules.look(tier, level.m_213780_().m_188503_(16)), styles[level.m_213780_().m_188503_(styles.length)]);
            if (i == 0) {
                npc.captainRank = fighter.seaRank();
                npc.captain = fighter;
            }
            fighter.getPersistentData().m_128359_(CREW_TAG, npc.ship.m_20148_().toString());
            level.m_7967_(fighter);
            ShipRider r = new ShipRider(lx, ly, lz);
            r.width = fighter.m_20205_();
            r.height = fighter.m_20206_();
            r.onGround = true;
            npc.ship.riders.put(fighter.m_19879_(), r);
            fighter.m_7998_(npc.ship, true);
            npc.crew.add(fighter);
        }
    }
}
