package com.hexhaki.piece.ship;

import com.hexhaki.piece.npc.SeaFighter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 4.9.0 (the owner: "If the ship structure is cut in half, takes major structural damage or whatever, the ship will either A) Explode
 * (if shot by like a dragon, itsumade, Gura gura no mi (Really destructive things). B) Sink to the bottom of the sea floor (turns into
 * debris at the bottom of the sea) if cut or has substancial damage. point is, this all will serve for quests"): how a side's ship lying
 * as the world's blocks ends (NpcShips.mooredIntegrity decides when: WreckRules).
 * <ul>
 *   <li>{@link #explode}: the last blow a dragon's, an Itsumade's or a Gura fruit user's blast within {@link #RUIN_WINDOW} ticks: she
 *   blows apart along her length, {@link #BURSTS} bursts {@link #BURST_GAP} ticks apart (the game's explosions for their fire, smoke,
 *   sound and blow to whoever stands near; her blocks by each burst torn out, some of them flung away as falling blocks that come down
 *   on the sea floor as debris); after the last one nothing of her is left afloat.</li>
 *   <li>{@link #sink}: cut or broken enough: each big piece of her (WreckRules.pieces: a ship cut in two goes down in two) lifted into a
 *   ship again and sunk ({@link #sinkTick}: lower, listing, down by the head) to the sea floor under her, where it is laid back into
 *   the world's blocks as it lies ({@link #settle}): a broken wreck, its sails mostly torn away, planks strewn about it. The wreck stays
 *   there for good (the world's blocks).</li>
 * </ul>
 * Fruit blasts that strike her chew her blocks ({@link #breakAt}), so the fruits that do not break the land still wreck her.
 */
final class ShipWreck {
    /** A ruinous fruit's blast this recent (ticks) when she is done for: she blows apart. */
    static final long RUIN_WINDOW = 100L;
    /**
     * 4.9.1 (the owner: "the ships should blow up in different spots, and the final one should be massive in the middle (takes about 10
     * seconds for the ship to fully explode to give time to leave. Obviously the explosion should deal damage"): her bursts at spots
     * all over her (WreckRules.burstTicks: quicker and quicker, a chain going off), then after a breath the great one in her middle at
     * {@link #FINAL_TICK}, the rest of her blown away with it. Every one the game's explosion (its blow hurts whoever is near).
     */
    static final int FINAL_TICK = 200;
    /** The small bursts go off within this many ticks (the pause after them is the breath before the great one). */
    static final int BURSTS_SPAN = 172;
    static final int BURSTS_LEAST = 10;
    static final int BURSTS_MOST = 24;
    /** One more burst for every this many of her blocks (a bigger ship goes up in more places). */
    static final int BLOCKS_A_BURST = 120;
    static final float BURST_POWER = 3.5F;
    static final float BURST_POWER_MORE = 1.5F;
    /** Bursts are this far apart at least (blocks), where she has the room. */
    static final double BURST_APART = 4.0;
    static final double BURST_REACH = 4.5;
    /** The great one: its power (the game's TNT is 4), more for a longer ship, at most FINAL_MOST; four lesser ones round it. */
    static final float FINAL_POWER = 10.0F;
    static final float FINAL_MORE = 0.1F;
    static final float FINAL_MOST = 16.0F;
    static final float FINAL_RING = 5.0F;
    /** How many of a burst's torn blocks fly off as falling blocks (the rest are gone in its fire). */
    static final int THROWN = 5;
    /** At the great one, how many of what is left is flung off as debris (the rest burned away). */
    static final int DROPPED = 36;
    /**
     * A sinking piece's fall (blocks a tick: least, gathering, most), its list to a side (ShipPhysics' pitch: about her length) and
     * its trim down by the head (ShipPhysics' roll, negative: her bow, +x, down), radians a tick and at most.
     */
    static final double SINK_LEAST = 0.03;
    static final double SINK_GATHER = 0.0006;
    static final double SINK_MOST = 0.3;
    static final double LIST = 0.0026;
    static final double LIST_MOST = 0.5;
    static final double TRIM = 0.0009;
    static final double TRIM_MOST = 0.15;
    /** At most this many ticks going down (then laid wherever she is). */
    static final int SETTLE_MOST = 420;
    /** A wreck's blocks lost: sails, the rest; of the rest lost this share strewn about her on the floor (at most STREWN). */
    static final double TORN_SAILS = 0.45;
    static final double BROKEN = 0.15;
    static final double STREW = 0.4;
    static final int STREWN = 40;
    static final int STREW_REACH = 6;

    private ShipWreck() {
    }

    /** Whether {@code player}'s fruit wrecks everything: the dragon's (Uo), the Itsumade's, the Gura fruit's. */
    static boolean ruinous(net.minecraft.server.level.ServerPlayer player) {
        try {
            com.hexhaki.fruit.Fruit f = com.hexhaki.fruit.FruitData.fruit(player);
            return f == com.hexhaki.fruit.Fruit.UO || f == com.hexhaki.fruit.Fruit.ITSU || f == com.hexhaki.fruit.Fruit.GURA;
        } catch (RuntimeException failure) {
            return false;
        }
    }

    /** She is done for: her crew let go of their orders, free of her deck (it is no longer there to keep them on). */
    static void done(NpcShips.Npc n) {
        n.wrecked = true;
        n.moored = null;
        n.gunner = null;
        n.gunAt = null;
        n.gunTarget = null;
        for (SeaFighter f : n.crew) {
            f.keepWithin = null;
            if (f.orders instanceof ShipCrew.Gunner) {
                f.orders = null;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ A: explode

    static final class Blast {
        final NpcShips.Npc n;
        final Set<BlockPos> left;
        final List<double[]> points = new ArrayList<>();
        final List<Float> powers = new ArrayList<>();
        int[] ticks;
        double[] middle;
        float great;
        final long start;
        int done;

        Blast(NpcShips.Npc n, Set<BlockPos> left, long start) {
            this.n = n;
            this.left = left;
            this.start = start;
        }
    }

    static final List<Blast> BLASTS = new ArrayList<>();

    /** She blows apart: her bursts at spots all over her (chosen among her blocks, spread apart), then the great one in her middle. */
    static void explode(ServerLevel level, NpcShips.Npc n, List<BlockPos> left, long now) {
        Blast b = new Blast(n, new HashSet<>(left), now);
        Random rnd = new Random(now * 31L + left.size());
        int count = Math.max(BURSTS_LEAST, Math.min(BURSTS_MOST, BURSTS_LEAST + left.size() / BLOCKS_A_BURST));
        List<BlockPos> pool = new ArrayList<>(left);
        java.util.Collections.shuffle(pool, rnd);
        // her deck and over it first (where a burst is seen), then anywhere; spread apart where she has the room
        int deck = n.dock.by() + n.plan.deck();
        pool.sort((a, c) -> Boolean.compare(a.m_123342_() < deck - 1, c.m_123342_() < deck - 1));
        for (double apart = BURST_APART; b.points.size() < count && apart >= 0.0; apart -= 1.5) {
            for (BlockPos p : pool) {
                if (b.points.size() >= count) {
                    break;
                }
                double[] at = {p.m_123341_() + 0.5, p.m_123342_() + 1.0, p.m_123343_() + 0.5};
                boolean far = true;
                for (double[] q : b.points) {
                    double dx = q[0] - at[0];
                    double dy = q[1] - at[1];
                    double dz = q[2] - at[2];
                    far &= dx * dx + dy * dy + dz * dz >= apart * apart;
                }
                if (far) {
                    b.points.add(at);
                    b.powers.add(BURST_POWER + rnd.nextFloat() * BURST_POWER_MORE);
                }
            }
        }
        b.ticks = WreckRules.burstTicks(b.points.size(), BURSTS_SPAN);
        b.middle = n.dock.world(n.plan.length() / 2.0, n.plan.deck() + 1.0, n.plan.sz() / 2.0);
        b.great = Math.min(FINAL_MOST, FINAL_POWER + FINAL_MORE * n.plan.length());
        done(n);
        BLASTS.add(b);
    }

    /** The player nearest (x, y, z) within 256 blocks (whose world a sound is played in), or null. */
    static net.minecraft.server.level.ServerPlayer nearest(ServerLevel level, double[] at) {
        net.minecraft.server.level.ServerPlayer best = null;
        double near = 256.0 * 256.0;
        for (net.minecraft.server.level.ServerPlayer p : level.m_6907_()) {
            double dx = p.m_20185_() - at[0];
            double dy = p.m_20186_() - at[1];
            double dz = p.m_20189_() - at[2];
            double d = dx * dx + dy * dy + dz * dz;
            if (d < near) {
                near = d;
                best = p;
            }
        }
        return best;
    }

    static net.minecraft.server.level.ServerPlayer striker(ServerLevel level, NpcShips.Npc n) {
        if (n.striker == null) {
            return null;
        }
        for (net.minecraft.server.level.ServerPlayer p : level.m_6907_()) {
            if (p.m_20148_().equals(n.striker)) {
                return p;
            }
        }
        return null;
    }

    /** Each tick: the bursts due, then the great one. */
    static void tick(ServerLevel level, long now) {
        if (!GOING.isEmpty() && now % 100 == 0) {
            GOING.keySet().removeIf(ship -> ship.m_213877_()); // a piece gone some other way (unloaded, removed with her)
        }
        if (BLASTS.isEmpty()) {
            return;
        }
        for (Iterator<Blast> it = BLASTS.iterator(); it.hasNext(); ) {
            Blast b = it.next();
            long t = now - b.start;
            while (b.done < b.points.size() && t >= b.ticks[b.done]) {
                burst(level, b, b.done);
                b.done++;
            }
            if (t >= FINAL_TICK) {
                great(level, b);
                it.remove();
            }
        }
    }

    /** One of her bursts: the game's explosion there, her blocks round it torn out, a few of them flung off. */
    static void burst(ServerLevel level, Blast b, int k) {
        double[] at = b.points.get(k);
        float power = b.powers.get(k);
        level.m_254849_(null, at[0], at[1], at[2], power, Level.ExplosionInteraction.NONE);
        tear(level, b, at, BURST_REACH + power * 0.3, THROWN, false, new Random(level.m_46467_() * 31L + k));
        net.minecraft.world.entity.LivingEntity near = nearest(level, at);
        if (near != null && k % 3 == 0) {
            com.hexhaki.piece.PieceSounds.playAt(near, at[0], at[1], at[2], "piece.uo.explode", 2.5F, 0.85F + 0.05F * (k % 4));
        }
    }

    /**
     * The great one in her middle: the game's explosion at its full power (its blow hurts and throws everyone near it, the farther the
     * less), four lesser ones round it, everything left of her blown away (some of it flung far off as debris), the sea shaking.
     */
    static void great(ServerLevel level, Blast b) {
        double[] at = b.middle;
        Random rnd = new Random(level.m_46467_() * 7L + 3L);
        level.m_254849_(null, at[0], at[1], at[2], b.great, Level.ExplosionInteraction.NONE);
        double ring = b.n.plan.length() * 0.3;
        for (int k = 0; k < 4; k++) {
            double a = k * Math.PI / 2.0 + rnd.nextDouble() * 0.6;
            level.m_254849_(null, at[0] + Math.cos(a) * ring, at[1], at[2] + Math.sin(a) * ring * 0.5, FINAL_RING,
                Level.ExplosionInteraction.NONE);
        }
        tear(level, b, at, Double.MAX_VALUE, DROPPED, true, rnd);
        com.hexhaki.fx.Impact.quake(level, new Vec3(at[0], at[1], at[2]), 40.0 + b.n.plan.length() * 0.5, 2.0F, 30);
        net.minecraft.world.entity.LivingEntity near = nearest(level, at);
        if (near != null) {
            com.hexhaki.piece.PieceSounds.playAt(near, at[0], at[1], at[2], "piece.uo.explode", 8.0F, 0.6F);
            com.hexhaki.piece.PieceSounds.playAt(near, at[0], at[1], at[2], "piece.mochi.boom", 8.0F, 0.7F);
        }
        // POINT ONE: the Conqueror's lightning out of the great one (its striker's, with their Ryou and the Conqueror's Haki)
        net.minecraft.server.level.ServerPlayer striker = striker(level, b.n);
        if (striker != null) {
            com.hexhaki.piece.server.ConquerorAura.exploded(striker, level, new Vec3(at[0], at[1], at[2]), Math.min(9.0, b.great * 0.7));
        }
    }

    /** Her blocks within {@code reach} of {@code at} torn out: {@code fly} of them flung off as falling blocks, the rest gone. */
    static void tear(ServerLevel level, Blast b, double[] at, double reach, int fly, boolean far, Random rnd) {
        List<BlockPos> torn = new ArrayList<>();
        for (BlockPos p : b.left) {
            double dx = p.m_123341_() + 0.5 - at[0];
            double dy = p.m_123342_() + 0.5 - at[1];
            double dz = p.m_123343_() + 0.5 - at[2];
            if (dx * dx + dy * dy + dz * dz < reach * reach) {
                torn.add(p);
            }
        }
        b.left.removeAll(torn);
        java.util.Collections.shuffle(torn, rnd);
        List<BlockPos> gone = new ArrayList<>();
        int thrown = 0;
        for (BlockPos p : torn) {
            BlockState st = level.m_8055_(p);
            if (st.m_60795_() || st.m_60734_() == Blocks.f_49990_) {
                continue;
            }
            if (thrown < fly && !(st.m_60734_() instanceof ShipCannonBlock) && !(st.m_60734_() instanceof ShipHelmBlock)) {
                thrown++;
                FallingBlockEntity piece = FallingBlockEntity.m_201971_(level, p, st);
                piece.f_31943_ = false; // where it cannot settle it is gone, never dropped as an item
                double ox = p.m_123341_() + 0.5 - at[0];
                double oz = p.m_123343_() + 0.5 - at[2];
                double ol = Math.max(0.5, Math.hypot(ox, oz));
                double out = far ? 0.6 + rnd.nextDouble() * 0.9 : 0.35 + rnd.nextDouble() * 0.55;
                double up = far ? 0.7 + rnd.nextDouble() * 0.8 : 0.45 + rnd.nextDouble() * 0.6;
                piece.m_20256_(new Vec3(ox / ol * out, up, oz / ol * out));
                piece.f_19864_ = true;
                continue;
            }
            gone.add(p);
        }
        ShipAssembly.clear(level, gone);
    }

    // ------------------------------------------------------------------------------------------------------------------ B: sink

    /** 4.9.1: a piece of her this big (blocks) still goes down whole (a flagship's half is far past a player's ship's MOST). */
    static final int PIECE_MOST = 40000;

    /** Where a sinking piece began and the sea floor under it (its top's height). */
    record Going(long start, int floor, double listWay) {
    }

    static final Map<ShipEntity, Going> GOING = new HashMap<>();

    /**
     * She goes down: each piece of at least WreckRules.SPLINTER blocks (at most three, the biggest first) lifted from the world into a
     * ship again (ShipAssembly.launched: whoever stands on it aboard, to go down with it), the splinters gone.
     */
    static void sink(ServerLevel level, NpcShips.Npc n, List<BlockPos> left, List<int[]> pieces, long now) {
        done(n);
        List<BlockPos> splinters = new ArrayList<>();
        int launched = 0;
        for (int[] piece : pieces) {
            if (piece.length < WreckRules.SPLINTER || launched >= 3) {
                for (int i : piece) {
                    splinters.add(left.get(i));
                }
                continue;
            }
            BlockPos from = left.get(piece[0]);
            if (n.helmAt != null) {
                for (int i : piece) {
                    if (left.get(i).equals(n.helmAt)) {
                        from = n.helmAt;
                    }
                }
            }
            ShipEntity ship = ShipAssembly.launched(level, from, null, 1.0F, 0.0F, PIECE_MOST);
            if (ship == null) {
                for (int i : piece) {
                    splinters.add(left.get(i));
                }
                continue;
            }
            ship.getPersistentData().m_128405_(NpcShips.SHIP_TAG, n.side.ordinal());
            n.pieces.add(ship);
            GOING.put(ship, new Going(now, floor(level, ship.m_20185_(), ship.m_20189_()), level.m_213780_().m_188499_() ? 1.0 : -1.0));
            launched++;
        }
        ShipAssembly.clear(level, splinters);
    }

    /** The sea floor's top under (x, z): the first block down from the sea that is neither air nor water nor a water plant. */
    static int floor(ServerLevel level, double x, double z) {
        int sea = level.m_5736_();
        int bottom = level.m_141937_();
        for (int y = sea - 1; y > bottom; y--) {
            BlockState st = level.m_8055_(BlockPos.m_274561_(x, y, z));
            if (!st.m_60795_() && st.m_60819_().m_76178_()) {
                return y + 1;
            }
        }
        return bottom + 1;
    }

    /** A piece's tick going down: lower and faster, listing to a side and down by the head; on the floor (or at last) laid there. */
    static void sinkTick(ServerLevel level, NpcShips.Npc n, ShipEntity ship) {
        Going g = GOING.get(ship);
        if (g == null || ship.physics == null || ship.grid == null) {
            n.pieces.remove(ship);
            ship.m_146870_();
            return;
        }
        long t = level.m_46467_() - g.start();
        ShipPhysics s = ship.physics;
        s.y -= Math.min(SINK_MOST, SINK_LEAST + SINK_GATHER * t);
        s.pitch = Math.max(-LIST_MOST, Math.min(LIST_MOST, s.pitch + LIST * g.listWay()));
        s.roll = Math.max(-TRIM_MOST, s.roll - TRIM);
        s.vx = 0.0;
        s.vy = 0.0;
        s.vz = 0.0;
        ship.m_6034_(s.x, s.y, s.z);
        ship.snapshot();
        if (lowest(ship) <= g.floor() + 0.25 || t >= SETTLE_MOST) {
            settle(level, n, ship, g);
        }
    }

    /** The lowest world height of her grid's box's corners as she lies now. */
    static double lowest(ShipEntity ship) {
        ShipGrid g = ship.grid;
        double[] w = new double[3];
        double low = Double.MAX_VALUE;
        for (int c = 0; c < 8; c++) {
            ship.physics.toWorld((c & 1) * g.sx, ((c >> 1) & 1) * g.sy * 0.25, ((c >> 2) & 1) * g.sz, w);
            low = Math.min(low, w[1]);
        }
        return low;
    }

    /**
     * A piece on the sea floor: laid into the world's blocks as it lies (listing, down by the head), resting on the floor, broken
     * (TORN_SAILS of her sails and BROKEN of the rest lost, some of it strewn about her on the floor); whoever of her crew went down
     * with her drowned, anyone else let go where they are.
     */
    static void settle(ServerLevel level, NpcShips.Npc n, ShipEntity ship, Going going) {
        GOING.remove(ship);
        n.pieces.remove(ship);
        ShipGrid g = ship.grid;
        ShipPhysics s = ship.physics;
        for (Object o : ship.m_20197_().toArray()) {
            net.minecraft.world.entity.Entity e = (net.minecraft.world.entity.Entity) o;
            ship.letGo(e);
            if (e instanceof SeaFighter) {
                e.m_146870_(); // drowned with her
            }
        }
        int quarter = Math.floorMod((int) Math.round(s.yaw / (Math.PI / 2.0)), 4);
        Rotation rotation = quarter == 0 ? Rotation.NONE : quarter == 1 ? Rotation.COUNTERCLOCKWISE_90 : quarter == 2 ? Rotation.CLOCKWISE_180
            : Rotation.CLOCKWISE_90;
        double[] w = new double[3];
        double low = Double.MAX_VALUE;
        for (int cell = 0; cell < g.cells.length; cell++) {
            if (g.cells[cell] != 0) {
                s.toWorld(cell % g.sx + 0.5, cell / (g.sx * g.sz) + 0.5, (cell / g.sx) % g.sz + 0.5, w);
                low = Math.min(low, w[1]);
            }
        }
        // resting on the floor: her lowest block on its top
        int lift = going.floor() - (int) Math.floor(low);
        Random rnd = new Random(ship.m_19879_() * 31L + level.m_46467_());
        List<BlockState> strew = new ArrayList<>();
        for (int cell = 0; cell < g.cells.length; cell++) {
            if (g.cells[cell] == 0) {
                continue;
            }
            BlockState state = ship.state(cell).m_60717_(rotation);
            boolean sail = sail(state);
            // her sails torn away but for tatters hanging by her masts (a loose square of sail left alone would float in the sea)
            if (sail && !byMast(ship, g, cell) || rnd.nextDouble() < (sail ? TORN_SAILS : BROKEN)) {
                if (!sail && rnd.nextDouble() < STREW && strew.size() < STREWN) {
                    strew.add(state);
                }
                continue;
            }
            s.toWorld(cell % g.sx + 0.5, cell / (g.sx * g.sz) + 0.5, (cell / g.sx) % g.sz + 0.5, w);
            BlockPos p = BlockPos.m_274561_(w[0], w[1] + lift, w[2]);
            if (open(level, p)) {
                level.m_7731_(p, wet(state, level, p), 2 | 16);
            }
        }
        // planks and spars strewn about her on the floor
        double cx = ship.m_20185_();
        double cz = ship.m_20189_();
        for (BlockState state : strew) {
            double a = rnd.nextDouble() * Math.PI * 2.0;
            double r = 2.0 + rnd.nextDouble() * STREW_REACH + n.plan.sz() * 0.5;
            int x = (int) Math.floor(cx + Math.cos(a) * r);
            int z = (int) Math.floor(cz + Math.sin(a) * r);
            BlockPos p = new BlockPos(x, floor(level, x + 0.5, z + 0.5), z);
            if (p.m_123342_() < level.m_5736_() - 1 && open(level, p)) {
                level.m_7731_(p, wet(state, level, p), 2 | 16);
            }
        }
        ship.m_146870_();
    }

    /** Whether a block of hers may be laid at {@code p}: only into the sea (water, a water plant, air), never into the land. */
    static boolean open(ServerLevel level, BlockPos p) {
        BlockState there = level.m_8055_(p);
        if (there.m_60795_() || there.m_60734_() == Blocks.f_49990_) {
            return true;
        }
        net.minecraft.resources.ResourceLocation id = ForgeRegistries.BLOCKS.getKey(there.m_60734_());
        return id != null && PLANTS.contains(id.m_135815_());
    }

    /** The sea's plants a wreck may come down on (they grow in the water). */
    static final Set<String> PLANTS = Set.of("kelp", "kelp_plant", "seagrass", "tall_seagrass");

    /** A block laid under the sea waterlogged where it can be (a fence, a stair), so the sea stands in it as it would. */
    static BlockState wet(BlockState state, ServerLevel level, BlockPos p) {
        if (p.m_123342_() < level.m_5736_() && state.m_61138_(net.minecraft.world.level.block.state.properties.BlockStateProperties.f_61362_)) {
            return state.m_61124_(net.minecraft.world.level.block.state.properties.BlockStateProperties.f_61362_, Boolean.TRUE);
        }
        return state;
    }

    /** Whether {@code cell} of her grid has a block of mast (a log) beside it, across or on the slant, on its level. */
    static boolean byMast(ShipEntity ship, ShipGrid g, int cell) {
        int x = cell % g.sx;
        int z = (cell / g.sx) % g.sz;
        int y = cell / (g.sx * g.sz);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int nx = x + dx;
                int nz = z + dz;
                if ((dx != 0 || dz != 0) && nx >= 0 && nz >= 0 && nx < g.sx && nz < g.sz) {
                    int c = g.index(nx, y, nz);
                    if (g.cells[c] != 0 && log(ship.state(c))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    static boolean log(BlockState state) {
        net.minecraft.resources.ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.m_60734_());
        return id != null && id.m_135815_().endsWith("_log");
    }

    static boolean sail(BlockState state) {
        net.minecraft.resources.ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.m_60734_());
        return id != null && id.m_135815_().endsWith("_wool");
    }

    // ------------------------------------------------------------------------------------------------------------------ blasts on her

    /**
     * A blast of {@code power} at {@code at} on her (a Devil Fruit's, the Conqueror's release): her blocks within its reach torn out,
     * surely near its heart and less so toward its edge (at most 60 a blast), the sea let back where it was.
     */
    static void breakAt(ServerLevel level, NpcShips.Npc n, Vec3 at, float power) {
        if (n.moored == null) {
            return;
        }
        double reach = Math.max(1.5, Math.min(5.0, power * 0.55));
        Random rnd = new Random(level.m_46467_() * 17L + (long) (at.f_82479_ * 31.0));
        List<BlockPos> torn = new ArrayList<>();
        for (BlockPos p : n.moored) {
            double dx = p.m_123341_() + 0.5 - at.f_82479_;
            double dy = p.m_123342_() + 0.5 - at.f_82480_;
            double dz = p.m_123343_() + 0.5 - at.f_82481_;
            double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (d < reach && rnd.nextDouble() < 1.2 * (1.0 - d / reach) + 0.15 && torn.size() < 60) {
                BlockState st = level.m_8055_(p);
                if (!st.m_60795_() && st.m_60734_() != Blocks.f_49990_) {
                    torn.add(p);
                }
            }
        }
        ShipAssembly.clear(level, torn);
    }
}
