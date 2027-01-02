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
package com.hexhaki.piece.fleet;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.9.5: the ships' decks in the game, for every entity on both sides (the mixins in com.hexhaki.piece.mixin call in here; nothing here
 * names a client class). Each entity's own move meets the ships' solids first (fleet/DeckMover, in each ship's frame), then Minecraft's
 * blocks; a wall of hers that holds the move lets it slide along (Minecraft would stop a slanted wall dead); her hold is dry (no water
 * in it, none over the eyes, though the sea's blocks are there); a sneaking player keeps to her edges; a player standing on her is not
 * "flying". Who is aboard her is found here too (fleet/Aboard), and carried by her (FleetShip on the server, client/fleet/FleetClient).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Decks {
    /** Each side's ships by level (each side's levels are only ever touched by that side's thread). */
    private static final Map<Level, List<FleetShip>> SERVER = new IdentityHashMap<>();
    private static final Map<Level, List<FleetShip>> CLIENT = new IdentityHashMap<>();
    /** Each side's scratch (the move hook runs on both sides' threads at once in single player). */
    private static final Side SERVER_SIDE = new Side();
    private static final Side CLIENT_SIDE = new Side();
    /** How far past her own bounds an entity is still looked at (blocks). */
    static final double REACH = 4.0;
    /** A step's sound each this far walked on her decks (Minecraft's own measure, 0.6 a block walked). */
    static final double STEP = 1.0;

    static final class Side {
        final DeckMover mover = new DeckMover();
        DeckMover.Hull[] hulls = new DeckMover.Hull[8];
        final double[] a = new double[3];
        final double[] b = new double[3];
        final DeckSolver solver = new DeckSolver();
        /** Her solids near a point (deckTop's query). */
        final int[] cand = new int[1024];
        boolean[] seen = new boolean[4096];
    }

    private Decks() {
    }

    // --------------------------------------------------------------------------------------------------------------- the ships

    static Map<Level, List<FleetShip>> registry(Level level) {
        return level.f_46443_ ? CLIENT : SERVER;
    }

    static Side side(Level level) {
        return level.f_46443_ ? CLIENT_SIDE : SERVER_SIDE;
    }

    /** A ship came into her level (both sides; FleetShip.onAddedToWorld). */
    public static void add(FleetShip ship) {
        List<FleetShip> list = registry(ship.m_9236_()).computeIfAbsent(ship.m_9236_(), k -> new ArrayList<>());
        if (!list.contains(ship)) {
            list.add(ship);
            list.sort((x, y) -> Integer.compare(x.m_19879_(), y.m_19879_()));
        }
    }

    /** A ship left her level. */
    public static void remove(FleetShip ship) {
        Map<Level, List<FleetShip>> map = registry(ship.m_9236_());
        List<FleetShip> list = map.get(ship.m_9236_());
        if (list != null) {
            list.remove(ship);
            if (list.isEmpty()) {
                map.remove(ship.m_9236_());
            }
        }
    }

    /**
     * The full review (5.7.2): a level unloaded (a world left; on the client, every dimension change and every world left) takes its
     * ships' list with it. A client level's ships need not be told they left it, so the list, and through it the whole old level, could
     * be held for good.
     */
    @SubscribeEvent
    public static void unloaded(LevelEvent.Unload event) {
        if (event.getLevel() instanceof Level level) {
            registry(level).remove(level);
        }
    }

    /** The ships in a level, by entity id (never null; do not change it). */
    public static List<FleetShip> ships(Level level) {
        List<FleetShip> list = registry(level).get(level);
        return list == null ? List.of() : list;
    }

    /** A ship of this level by entity id, or null. */
    public static FleetShip ship(Level level, int id) {
        for (FleetShip s : ships(level)) {
            if (s.m_19879_() == id) {
                return s;
            }
        }
        return null;
    }

    /** A ship of this level by UUID, or null. */
    public static FleetShip ship(Level level, java.util.UUID id) {
        for (FleetShip s : ships(level)) {
            if (s.m_20148_().equals(id)) {
                return s;
            }
        }
        return null;
    }

    /** The entity's own state for the ships. */
    public static DeckState state(Entity e) {
        return ((DeckBody) e).hexpiece$deck();
    }

    /**
     * The ships near a box (her bounds widened by {@code reach}) as hulls at their frames now, into the side's scratch; how many.
     */
    /** {@code mob}, who lives aboard {@code ship}, called to whoever stands at ({@code x}, {@code y}, {@code z}): whether it comes. */
    public static boolean called(FleetShip ship, net.minecraft.world.entity.Mob mob, double x, double y, double z, net.minecraft.server.level.ServerLevel level) {
        return DeckHome.called(ship, mob, x, y, z, level);
    }

    /** {@code mob} of {@code ship}'s people goes and calls out {@code shore}: whether it does. */
    public static boolean hails(FleetShip ship, net.minecraft.world.entity.Mob mob, com.hexhaki.piece.world.Shores.Shore shore, net.minecraft.server.level.ServerLevel level) {
        return DeckHome.hails(ship, mob, shore, level);
    }

    public static boolean hailing(net.minecraft.world.entity.Mob mob) {
        return DeckHome.hailing(mob);
    }

    static int gather(Side side, List<FleetShip> ships, AABB box, double reach) {
        return gather(side, ships, box, reach, -1);
    }

    /** As {@link #gather(Side, List, AABB, double)}, leaving out the ship whose id is {@code except} (5.8.3: a push out of her side). */
    static int gather(Side side, List<FleetShip> ships, AABB box, double reach, int except) {
        return gather(side, ships, box, reach, except, false);
    }

    /** As above; {@code walked}: as feet meet them, a gangway that is down with its ship (FleetShip.walked). */
    static int gather(Side side, List<FleetShip> ships, AABB box, double reach, int except, boolean walked) {
        int n = 0;
        for (FleetShip s : ships) {
            if (!s.solid() || !s.near(box, walked ? reach + s.gangwayReach() : reach) || s.m_19879_() == except) {
                continue;
            }
            if (n == side.hulls.length) {
                side.hulls = java.util.Arrays.copyOf(side.hulls, n * 2);
            }
            side.hulls[n++] = walked ? s.walked() : s.hull();
        }
        return n;
    }

    /** Whether an entity takes part (ships, the fleet's shot and anyone riding are left to themselves). */
    static boolean skip(Entity e) {
        return e instanceof FleetShip || e.m_20159_();
    }

    // ----------------------------------------------------------------------------------------------------------------- moving

    /**
     * Entity.collide's movement (mixin/EntityMixin, before Minecraft's blocks): the move after the ships' solids. The entity's state
     * keeps what they did for {@link #afterMove}.
     */
    public static Vec3 collide(Entity e, Vec3 move) {
        Level level = e.m_9236_();
        List<FleetShip> ships = ships(level);
        if (ships.isEmpty() || skip(e)) {
            return move;
        }
        Side side = side(level);
        AABB box = e.m_20191_();
        DeckState st = state(e);
        int n = gather(side, ships, box, REACH + Math.abs(move.f_82479_) + Math.abs(move.f_82481_) + Math.abs(move.f_82480_), st.passes >= 0 ? st.passes : st.shoveFrom, true);
        if (n == 0) {
            return move;
        }
        double w = (box.f_82291_ - box.f_82288_) * 0.5;
        double h = box.f_82292_ - box.f_82289_;
        double x = (box.f_82288_ + box.f_82291_) * 0.5;
        double z = (box.f_82290_ + box.f_82293_) * 0.5;
        DeckMover m = side.mover;
        m.collide(side.hulls, n, x, box.f_82289_, z, w, h, move.f_82479_, move.f_82480_, move.f_82481_, e.m_20096_(), e.m_274421_());
        Vec3 v = e.m_20184_();
        st.touched = true;
        st.hits = m.hits;
        System.arraycopy(m.hx, 0, st.hx, 0, m.hits);
        System.arraycopy(m.hz, 0, st.hz, 0, m.hits);
        st.preVx = v.f_82479_;
        st.preVz = v.f_82481_;
        st.preVy = v.f_82480_;
        st.deckMx = m.mx;
        st.deckMz = m.mz;
        st.standingOn = m.landed ? m.landedOn : -1;
        if (m.mx == move.f_82479_ && m.my == move.f_82480_ && m.mz == move.f_82481_) {
            return move;
        }
        return new Vec3(m.mx, m.my, m.mz);
    }

    /**
     * 5.8.3: a body not aboard a ship that her own move has run her solids into (a swimmer at her side as she turns, a mob on a dock as
     * she comes alongside, one at another ship's rail or pressed against her tall side as she sweeps into it) pushed out of them, as a
     * shulker box pushes: the least way out that keeps it out of her and out of the other ships (DeckMover.pushOut: squeezed between two
     * hulls, up or down along them to where it has room), by Entity.move (MoverType.SHULKER_BOX: the
     * world's blocks and the other ships' solids still hold it; never held back at an edge as a sneak's own step is), on the ground and
     * standing on what it stood on as before (its own next move says). Before 5.8.3 nothing did: her planks were left in it, and a
     * body deeper in a solid than a touch leaves it freely (DeckSolver.timeOfImpact), so it could walk on into her through her side.
     * Called by her server tick for mobs (FleetShip.carry) and by the client for its own player (client/fleet/FleetClient.shoveLocal).
     */
    public static boolean shove(Entity e, FleetShip ship) {
        if (skip(e) || !ship.solid() || state(e).passes >= 0) {
            return false;
        }
        Level level = e.m_9236_();
        Side side = side(level);
        AABB box = e.m_20191_();
        int n = gather(side, ships(level), box, 1.0);
        int index = -1;
        for (int i = 0; i < n; i++) {
            if (side.hulls[i].id() == ship.m_19879_()) {
                index = i;
            }
        }
        double w = (box.f_82291_ - box.f_82288_) * 0.5;
        double h = box.f_82292_ - box.f_82289_;
        if (index < 0 || !side.mover.pushOut(side.hulls, n, index, (box.f_82288_ + box.f_82291_) * 0.5, box.f_82289_,
            (box.f_82290_ + box.f_82293_) * 0.5, w, h, side.b)) {
            return false;
        }
        Vec3 push = new Vec3(side.b[0], side.b[1], side.b[2]);
        DeckState st = state(e);
        boolean ground = e.m_20096_();
        int standing = st.standingOn;
        st.shoveFrom = ship.m_19879_();
        try {
            e.m_6478_(net.minecraft.world.entity.MoverType.SHULKER_BOX, push);
        } finally {
            st.shoveFrom = -1;
        }
        e.m_6853_(ground);
        st.standingOn = standing;
        return true;
    }

    /**
     * After Entity.move (mixin/EntityMixin): a wall of hers that held the move takes only the part of the velocity into it (the world's
     * blocks, if they held it too, still stop their axis), and a walker on her decks is heard (her planks: Minecraft's wood step, which
     * the sea under her would not give).
     */
    public static void afterMove(Entity e, Vec3 done) {
        DeckState st = state(e);
        if (!st.touched) {
            return;
        }
        st.touched = false;
        if (st.hits > 0) {
            Side side = side(e.m_9236_());
            side.mover.hits = st.hits;
            System.arraycopy(st.hx, 0, side.mover.hx, 0, st.hits);
            System.arraycopy(st.hz, 0, side.mover.hz, 0, st.hits);
            side.mover.slideVelocity(st.preVx, st.preVz, side.a);
            Vec3 v = e.m_20184_();
            double vx = Math.abs(done.f_82479_ - st.deckMx) > 1e-7 ? 0.0 : side.a[0];
            double vz = Math.abs(done.f_82481_ - st.deckMz) > 1e-7 ? 0.0 : side.a[1];
            e.m_20334_(vx, v.f_82480_, vz);
        }
        if (st.standingOn >= 0 && e.m_20096_() && !e.m_20162_()) {
            double up = Beds.bounce(st.preVy, e instanceof net.minecraft.world.entity.LivingEntity);
            if (up > 0.0 && onBed(e)) {
                Vec3 v = e.m_20184_();
                e.m_20334_(v.f_82479_, up, v.f_82481_); // (as Minecraft's own beds throw one up)
            }
        }
        if (st.standingOn >= 0 && e.m_20096_() && !e.m_20067_() && e instanceof net.minecraft.world.entity.LivingEntity) {
            st.stepDist += Math.sqrt(done.f_82479_ * done.f_82479_ + done.f_82481_ * done.f_82481_) * 0.6;
            if (st.stepDist > STEP) {
                st.stepDist = 0.0;
                FleetSounds.step(e);
            }
        }
    }

    /** The height (her own frame's) of {@code ship}'s floor under ({@code x}, {@code y}, {@code z}) of it, no more than {@code below} down; NaN: none. */
    public static double floor(Level level, FleetShip ship, double x, double y, double z, double below) {
        return side(level).solver.floorUnder(ship.type, x, y + 0.1, z, 0.3, below);
    }

    /** Whether {@code e} is on one of the beds of the ship it stands on. */
    public static boolean onBed(Entity e) {
        int on = state(e).standingOn;
        for (FleetShip ship : ships(e.m_9236_())) {
            if (!ship.solid() || on >= 0 && ship.m_19879_() != on || !ship.near(e.m_20191_(), 1.0)) {
                continue;
            }
            double[] l = new double[3];
            ship.frame.toLocal(e.m_20185_(), e.m_20186_(), e.m_20189_(), l);
            if (Beds.under(ship.type.beds(), l[0], l[1], l[2]) >= 0) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------------------- her hold

    /** Whether a point (world) is in one of the ships' hulls below her bulwarks' foot: dry, though the sea's blocks are there. */
    public static boolean inHold(Level level, double x, double y, double z) {
        List<FleetShip> ships = ships(level);
        if (ships.isEmpty()) {
            return false;
        }
        double[] a = side(level).b;
        for (FleetShip s : ships) {
            if (!s.solid()) {
                continue;
            }
            s.frame.toLocal(x, y, z, a);
            ShipType t = s.type;
            if (a[1] < t.deckY - ShipType.BAND_BELOW && t.inside(a[0], a[1], a[2], 0.0)) {
                return true;
            }
        }
        return false;
    }

    /** Whether a point (world) is in one of the ships' hulls, her hold or the space over her deck up to her bulwarks' top. */
    public static boolean inHull(Level level, double x, double y, double z) {
        List<FleetShip> ships = ships(level);
        if (ships.isEmpty()) {
            return false;
        }
        double[] a = side(level).b;
        for (FleetShip s : ships) {
            if (!s.solid()) {
                continue;
            }
            s.frame.toLocal(x, y, z, a);
            ShipType t = s.type;
            if (a[1] <= t.deckY + ShipType.BAND_ABOVE && t.inside(a[0], a[1], a[2], 0.0)) {
                return true;
            }
        }
        return false;
    }

    /**
     * The top of the highest of the ships' solids over a column (world, rounded up to a block: her deck, a cabin's roof, a gun), or
     * Integer.MIN_VALUE where none covers it: rain and snow stop there (mixin/client/WeatherDeckMixin).
     */
    public static int deckTop(Level level, double x, double z) {
        List<FleetShip> ships = ships(level);
        int top = Integer.MIN_VALUE;
        if (ships.isEmpty()) {
            return top;
        }
        Side side = side(level);
        double[] a = side.b;
        for (FleetShip s : ships) {
            if (!s.solid()) {
                continue;
            }
            ShipType t = s.type;
            s.frame.toLocal(x, s.frame.y, z, a);
            if (a[0] < t.minX - 1.0 || a[0] > t.maxX + 1.0 || a[2] < t.minZ - 1.0 || a[2] > t.maxZ + 1.0) {
                continue;
            }
            if (side.seen.length < t.solids.length) {
                side.seen = new boolean[t.solids.length];
            }
            int n = t.near(a[0] - 0.5, a[2] - 0.5, a[0] + 0.5, a[2] + 0.5, side.cand, side.seen);
            double high = Double.NEGATIVE_INFINITY;
            for (int k = 0; k < n; k++) {
                side.seen[side.cand[k]] = false;
                Prism p = t.solids[side.cand[k]];
                if (p.maxY > high && p.overlap(a[0], a[2], 0.45) > 1e-7) {
                    high = p.maxY;
                }
            }
            if (high > Double.NEGATIVE_INFINITY) {
                top = Math.max(top, (int) Math.ceil(s.frame.y + high));
            }
        }
        return top;
    }

    /**
     * The height (her own frame's) of {@code ship}'s open deck under every one of {@code at} (x, z of her own frame), about {@code y}: level,
     * nothing of hers standing on it or over it; NaN where it is not.
     */
    public static double open(Level level, FleetShip ship, double[][] at, double y) {
        DeckSolver solver = side(level).solver;
        double floor = Double.NaN;
        double[] w = new double[3];
        for (double[] p : at) {
            double here = solver.floorUnder(ship.type, p[0], y + 0.3, p[1], 0.1, 0.7);
            if (Double.isNaN(here) || !Double.isNaN(floor) && Math.abs(here - floor) > 0.02) {
                return Double.NaN;
            }
            floor = here;
            ship.frame.toWorld(p[0], here, p[1], w);
            if (solver.penetration(ship.type, p[0], here + 0.02, p[1], 0.2, 1.2) > 0.001 || deckTop(level, w[0], w[2]) > w[1] + 1.0) {
                return Double.NaN;
            }
        }
        return floor;
    }

    /** Whether an entity's body (its feet's middle, a little up) is in a ship's dry hold. */
    public static boolean dry(Entity e) {
        if (e instanceof FleetShip) {
            return false;
        }
        AABB box = e.m_20191_();
        double x = (box.f_82288_ + box.f_82291_) * 0.5;
        double z = (box.f_82290_ + box.f_82293_) * 0.5;
        // 5.1.4: dry if her feet, her middle or her eyes are in a hold (one point at her feet flickered out of the hull's narrow
        // bottom on a moving ship, and every flicker was a splash, so the lowest deck sprayed water non-stop)
        return inHold(e.m_9236_(), x, box.f_82289_ + 0.1, z) || inHold(e.m_9236_(), x, (box.f_82289_ + box.f_82292_) * 0.5, z)
            || inHold(e.m_9236_(), x, e.m_20188_() - 0.11111111, z);
    }

    /**
     * 5.1.8: whether an entity stands on a ship's floor now (its last move came down on her solids, she afloat): its steps are her planks'
     * (Decks.afterMove), never the world's block under her, and it is not in the sea.
     */
    public static boolean standing(Entity e) {
        if (e instanceof FleetShip) {
            return false;
        }
        int on = state(e).standingOn;
        if (on < 0 || !e.m_20096_()) {
            return false;
        }
        FleetShip ship = ship(e.m_9236_(), on);
        return ship != null && ship.solid();
    }

    /** Whether an entity's eyes are in a ship's dry hold. */
    public static boolean dryEyes(Entity e) {
        if (e instanceof FleetShip) {
            return false;
        }
        return inHold(e.m_9236_(), e.m_20185_(), e.m_20188_() - 0.11111111, e.m_20189_());
    }

    // ----------------------------------------------------------------------------------------------------------- sneaking

    /**
     * Player.maybeBackOffFromEdge for a sneaking player standing on a ship (mixin/PlayerMixin): Minecraft's own back-off (0.05 steps,
     * x, then z, then both), with "something under the feet" her floors as well as the world's blocks. Null when she is not on a ship
     * (Minecraft's own then).
     */
    public static Vec3 backOff(Player p, Vec3 move) {
        DeckState st = state(p);
        if (st.standingOn < 0 || !p.m_20096_() || move.f_82480_ > 0.0 || p.m_150110_().f_35935_ || !p.m_6144_()) {
            return null;
        }
        double dx = move.f_82479_;
        double dz = move.f_82481_;
        double step = p.m_274421_();
        double unit = 0.05;
        while (dx != 0.0 && !supported(p, dx, 0.0, step)) {
            dx = dx < unit && dx >= -unit ? 0.0 : dx > 0.0 ? dx - unit : dx + unit;
        }
        while (dz != 0.0 && !supported(p, 0.0, dz, step)) {
            dz = dz < unit && dz >= -unit ? 0.0 : dz > 0.0 ? dz - unit : dz + unit;
        }
        while (dx != 0.0 && dz != 0.0 && !supported(p, dx, dz, step)) {
            dx = dx < unit && dx >= -unit ? 0.0 : dx > 0.0 ? dx - unit : dx + unit;
            dz = dz < unit && dz >= -unit ? 0.0 : dz > 0.0 ? dz - unit : dz + unit;
        }
        return dx == move.f_82479_ && dz == move.f_82481_ ? move : new Vec3(dx, move.f_82480_, dz);
    }

    /** Something under the box moved by (dx, dz) within a step down: one of her floors, or the world's blocks. */
    static boolean supported(Player p, double dx, double dz, double step) {
        AABB box = p.m_20191_();
        double w = (box.f_82291_ - box.f_82288_) * 0.5;
        double x = (box.f_82288_ + box.f_82291_) * 0.5 + dx;
        double z = (box.f_82290_ + box.f_82293_) * 0.5 + dz;
        Side side = side(p.m_9236_());
        for (FleetShip s : ships(p.m_9236_())) {
            if (!s.solid()) {
                continue;
            }
            s.frame.toLocal(x, box.f_82289_, z, side.a);
            if (!Double.isNaN(side.solver.floorUnder(s.walked().type(), side.a[0], side.a[1], side.a[2], w, step))) {
                return true;
            }
        }
        return !p.m_9236_().m_45756_(p, box.m_82386_(dx, -step, dz));
    }

    // ------------------------------------------------------------------------------------------------------------- aboard

    /**
     * The ship (of this level, by her frame now) an entity is aboard, or null: fleet/Aboard's rule (the one it stands on, else the one
     * whose space it is in).
     */
    public static FleetShip aboard(Entity e) {
        Level level = e.m_9236_();
        List<FleetShip> ships = ships(level);
        if (ships.isEmpty() || skip(e)) {
            return null;
        }
        Side side = side(level);
        AABB box = e.m_20191_();
        int n = gather(side, ships, box, 1.0);
        if (n == 0) {
            return null;
        }
        int i = Aboard.find(side.hulls, n, (box.f_82288_ + box.f_82291_) * 0.5, box.f_82289_, (box.f_82290_ + box.f_82293_) * 0.5,
            (box.f_82291_ - box.f_82288_) * 0.5, state(e).standingOn, side.a);
        return i < 0 ? null : ship(level, side.hulls[i].id());
    }

    /**
     * Whether a ship places this entity on the client (client/fleet/FleetClient) and Minecraft's own position update of it is to be
     * left (mixin/EntityMixin, LivingEntityMixin: lerpTo, lerpHeadTo); the ship's own placing gets through once.
     */
    public static boolean placed(Entity e) {
        DeckState st = state(e);
        return st.placedBy >= 0 && !st.letLerp && e.m_9236_().f_46443_;
    }

    /** Whether a creature sleeps in a ship's bed (aboard her, asleep): drawn lying along it (mixin/client/SleepAboardMixin). */
    public static boolean sleepsAboard(Entity e) {
        return e instanceof net.minecraft.world.entity.LivingEntity living && living.m_5803_() && !ships(e.m_9236_()).isEmpty()
            && aboard(e) != null;
    }

    /** Whether a mob walks a ship's decks by her own graph (the server, aboard her): Minecraft's pathfinder is kept off it. */
    public static boolean walksDeck(Entity mob) {
        // (5.4.2: one at a station of hers too: her helmsman and her gunners stand there, no path of their own)
        return mob != null && !mob.m_9236_().f_46443_ && !ships(mob.m_9236_()).isEmpty() && (mob.m_20202_() instanceof FleetShip
            || aboard(mob) != null);
    }

    /** Whether a player stands on or is aboard a ship (the server's "floating" check leaves her be). */
    public static boolean onShip(Entity e) {
        if (ships(e.m_9236_()).isEmpty()) {
            return false;
        }
        DeckState st = state(e);
        return st.standingOn >= 0 || st.saidShip >= 0 || aboard(e) != null;
    }
}
