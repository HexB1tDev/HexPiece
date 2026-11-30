package com.hexhaki.piece.ship;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 4.3.8 (the owner: "buildable ships like theirs, but smoother, and only boats, no flying things"): a ship built of blocks, sailing.
 * One entity carries its blocks ({@link ShipGrid}: what they are in {@link #palette}, their boxes, their weight), its motion
 * ({@link ShipPhysics}: stepped here on the server, every tick, the level asked for the sea and the land) and everyone aboard
 * (passengers, each at its place in the ship's own frame: {@link #riders}; the ship puts them there every tick on both sides, so no one
 * slides on its deck however it moves). Clients get its blocks once (network/S2CShipGrid, when they start to see it) and its state
 * every tick (network/S2CShipState), drawn between the last two (client/ship/ShipRenderer); its position is its centre of mass.
 */
public class ShipEntity extends Entity {
    public ShipGrid grid;
    public BlockState[] palette;
    public ShipPhysics physics;
    /** The helm's cell (the grid's index) or -1, the bow (ship-local, unit x and z), each block entity's saved data by its cell. */
    public int helmCell = -1;
    public float bowX;
    public float bowZ = -1.0F;
    public final Map<Integer, CompoundTag> blockEntities = new HashMap<>();
    /** Everyone aboard by their entity id: where they are on the ship (its frame). */
    public final Map<Integer, ShipRider> riders = new HashMap<>();
    /** Who is at the helm (an entity id, -1 none), and whether the ship lets a rider go now (its own dismount, never a sneak). */
    public int pilot = -1;
    public boolean lettingGo;
    /** The client's two last states (x, y, z, yaw, pitch, roll), drawn between. */
    public final double[] was = new double[6];
    public final double[] now = new double[6];
    public boolean stateKnown;
    /** The client's light at each cell (packed, refreshed each tick; 0 unknown); whether each palette entry hides what is behind it. */
    public int[] light = new int[0];
    public boolean[] occludes = new boolean[0];
    /** The client: whether a state came this tick (if none, it stands where the last one put it). */
    public boolean toldThisTick;
    /**
     * The client: the states come in as the network brings them, between ticks; each is taken at a tick (client/ship/ShipClient, one a
     * tick, a backlog caught up to one), so the ship's last two states change only when its riders' places do (4.3.8: a state taken
     * mid-frame moved the deck a tick ahead of whoever stood on it until the next tick).
     */
    public final java.util.ArrayDeque<com.hexhaki.piece.network.S2CShipState> pending = new java.util.ArrayDeque<>();
    /** The client: told she is docking (network/S2CShipEvent): her blocks are the world's now, her hold no longer kept dry here. */
    public boolean docking;
    /** 4.4.4: her grid's version (each change of her blocks: one more; told to clients with the grid): moves from older ones are dropped. */
    public int gridVersion;
    /**
     * 4.6.1 (ship/Mooring): server ticks she has lain still as one coming to anchor (negative: no room to dock last time, waiting), and
     * whether a side's ship is told to come to anchor (NpcShips).
     */
    public int stillTicks;
    public boolean mooring;
    /** 4.4.2: how much sail she carries (ShipBlocks.sail over her blocks), counted when her blocks are set. */
    public double sailArea;

    /** Her sail counted (each palette entry's once, by its registry path). */
    public void countSails() {
        double[] per = new double[this.palette.length];
        for (int i = 1; i < per.length; i++) {
            net.minecraft.resources.ResourceLocation key = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(this.palette[i].m_60734_());
            per[i] = key == null ? 0.0 : ShipBlocks.sail(key.m_135815_());
        }
        double area = 0.0;
        for (int c : this.grid.cells) {
            area += per[c];
        }
        this.sailArea = area;
    }

    /** Her sail against what she needs for her full speed (0 to 1). */
    public double sailCover() {
        return Math.min(1.0, this.sailArea / Math.max(1.0E-6, Wind.SAIL_PER_MASS * this.grid.totalMass));
    }

    /** The client: her blocks being broken now, by cell: the cracks' stage (0 to 9). */
    public final Map<Integer, Integer> cracks = new HashMap<>();
    /** Server: her chests and barrels opened at sea, by cell (their items saved into her block entities' tags as they change). */
    public final Map<Integer, net.minecraft.world.SimpleContainer> containers = new HashMap<>();
    /** Server: ticks since the last full grid was sent (re-sent now and then for anyone who missed it). */
    int age;

    public ShipEntity(EntityType<? extends ShipEntity> type, Level level) {
        super(type, level);
        this.f_19811_ = true; // noCulling: it is far bigger than its box
    }

    /** A ship of these blocks, its centre of mass at (x, y, z) settled on the sea there. */
    public void build(ShipGrid grid, BlockState[] palette, float bowX, float bowZ, int helm, double x, double y, double z) {
        this.grid = grid;
        this.palette = palette;
        this.bowX = bowX;
        this.bowZ = bowZ;
        this.helmCell = helm;
        this.physics = new ShipPhysics(grid, bowX, bowZ);
        this.physics.settle(new ShipWorld(this.m_9236_()), x, y, z);
        countSails();
        this.m_6034_(this.physics.x, this.physics.y, this.physics.z);
        snapshot();
        System.arraycopy(this.now, 0, this.was, 0, 6);
        this.stateKnown = true;
    }

    // ------------------------------------------------------------------------------------------------------------------ ticking

    @Override
    public void m_8119_() {
        Level level = this.m_9236_();
        if (this.physics == null) {
            if (!level.f_46443_ && this.grid == null) {
                this.m_146870_(); // a ship with no blocks (a broken save): gone
            }
            return;
        }
        if (!level.f_46443_) {
            ShipServer.tick(this, (ServerLevel) level);
        } else {
            // drawn between the last two states (client/ship/ShipClient takes the next at the tick's start: now to was, the new one
            // into now); none this tick: it stands at now
            if (!this.toldThisTick) {
                System.arraycopy(this.now, 0, this.was, 0, 6);
            }
            this.toldThisTick = false;
            this.f_19790_ = this.was[0];
            this.f_19791_ = this.was[1];
            this.f_19792_ = this.was[2];
            this.f_19854_ = this.was[0];
            this.f_19855_ = this.was[1];
            this.f_19856_ = this.was[2];
        }
    }

    /** The state now into {@link #now} (server: the physics'; client: what was told). */
    public void snapshot() {
        this.now[0] = this.physics.x;
        this.now[1] = this.physics.y;
        this.now[2] = this.physics.z;
        this.now[3] = this.physics.yaw;
        this.now[4] = this.physics.pitch;
        this.now[5] = this.physics.roll;
    }

    /** Told its state (the client): the physics set to it, the entity moved there. */
    public void told(double x, double y, double z, double yaw, double pitch, double roll, double vx, double vy, double vz, double yawRate) {
        if (this.physics == null) {
            return;
        }
        this.physics.x = x;
        this.physics.y = y;
        this.physics.z = z;
        this.physics.yaw = yaw;
        this.physics.pitch = pitch;
        this.physics.roll = roll;
        this.physics.vx = vx;
        this.physics.vy = vy;
        this.physics.vz = vz;
        this.physics.yawRate = yawRate;
        System.arraycopy(this.now, 0, this.was, 0, 6);
        snapshot();
        if (!this.stateKnown) {
            System.arraycopy(this.now, 0, this.was, 0, 6);
            this.stateKnown = true;
        }
        this.toldThisTick = true;
        this.m_6034_(x, y, z);
    }

    /**
     * 4.5.7 (the owner: "very laggy to be on top" of a sailing ship): the client's tick with no state from the server (the network
     * brought it late): she goes on as she was going for that tick (her way and her turn), where 4.3.8 stood her still for a tick and
     * then let her jump two ticks' way at once, everyone aboard with her. The next state puts her where the server has her.
     */
    public void drift() {
        if (this.physics == null || !this.stateKnown) {
            return;
        }
        ShipPhysics p = this.physics;
        told(p.x + p.vx * 0.05, p.y, p.z + p.vz * 0.05, p.yaw + p.yawRate * 0.05, p.pitch, p.roll, p.vx, 0.0, p.vz, p.yawRate);
    }

    /** The ship's state between the last two (the client, {@code partial} of a tick on): x, y, z, yaw, pitch, roll into {@code out}. */
    public void between(float partial, double[] out) {
        for (int k = 0; k < 6; k++) {
            double a = this.was[k];
            double b = this.now[k];
            if (k == 3) {
                double d = b - a;
                d -= Math.floor((d + Math.PI) / (2.0 * Math.PI)) * 2.0 * Math.PI;
                out[k] = a + d * partial;
            } else {
                out[k] = a + (b - a) * partial;
            }
        }
    }

    /**
     * 4.4.0: her blocks changed at sea (a block set or taken): the new grid and palette, her old cells moved (ox, oy, oz) in it when it
     * grew; she stays where she is in the world (ShipPhysics.regrid), and so do everyone aboard (their places moved with her cells), her
     * helm, her block entities, her open containers and her cracks; the client's last two states move with her centre of mass.
     */
    public void regrid(ShipGrid ng, BlockState[] palette, int ox, int oy, int oz) {
        ShipGrid old = this.grid;
        this.gridVersion++;
        // the client's states waiting were sent for her old grid (her centre of mass, her riders' places in its frame): dropped, the
        // next comes for the new one (one would have moved her and her riders by the change for a tick)
        this.pending.clear();
        ShipPhysics p = this.physics.regrid(ng, ox, oy, oz);
        double dx = p.x - this.physics.x;
        double dy = p.y - this.physics.y;
        double dz = p.z - this.physics.z;
        this.physics = p;
        this.grid = ng;
        this.palette = palette;
        this.helmCell = old.moved(this.helmCell, ng.sx, ng.sz, ox, oy, oz);
        for (ShipRider r : this.riders.values()) {
            r.x += ox;
            r.y += oy;
            r.z += oz;
        }
        if (ox != 0 || oy != 0 || oz != 0 || old.sx != ng.sx || old.sy != ng.sy || old.sz != ng.sz) {
            this.blockEntities.putAll(moved(this.blockEntities, old, ng, ox, oy, oz));
            this.containers.putAll(moved(this.containers, old, ng, ox, oy, oz));
            this.cracks.putAll(moved(this.cracks, old, ng, ox, oy, oz));
        }
        for (int k = 0; k < 3; k++) {
            double d = k == 0 ? dx : k == 1 ? dy : dz;
            this.was[k] += d;
            this.now[k] += d;
        }
        countSails();
        if (this.light.length != ng.cells.length) {
            this.light = new int[ng.cells.length];
        }
        this.m_6034_(p.x, p.y, p.z);
    }

    /** A map by cell moved into a grown grid (the map emptied; what it held returned at the new cells). */
    static <T> Map<Integer, T> moved(Map<Integer, T> byCell, ShipGrid old, ShipGrid ng, int ox, int oy, int oz) {
        Map<Integer, T> out = new HashMap<>();
        for (Map.Entry<Integer, T> e : byCell.entrySet()) {
            out.put(old.moved(e.getKey(), ng.sx, ng.sz, ox, oy, oz), e.getValue());
        }
        byCell.clear();
        return out;
    }

    /** The world block a cell of hers is in now (its middle's). */
    public BlockPos cellBlock(int cell) {
        int x = cell % this.grid.sx;
        int z = (cell / this.grid.sx) % this.grid.sz;
        int y = cell / (this.grid.sx * this.grid.sz);
        return worldBlock(x + 0.5, y + 0.5, z + 0.5);
    }

    // ------------------------------------------------------------------------------------------------------------------ riders

    /** A rider's place on the ship (its frame), made from where it stands now if it has none. */
    public ShipRider rider(Entity passenger) {
        ShipRider r = this.riders.get(passenger.m_19879_());
        if (r == null && this.physics != null) {
            double[] local = new double[3];
            this.physics.toLocal(passenger.m_20185_(), passenger.m_20186_(), passenger.m_20189_(), local);
            r = new ShipRider(local[0], local[1], local[2]);
            r.width = passenger.m_20205_();
            r.height = passenger.m_20206_();
            this.riders.put(passenger.m_19879_(), r);
        }
        return r;
    }

    @Override
    protected void m_19956_(Entity passenger, Entity.MoveFunction move) {
        if (this.physics == null) {
            return;
        }
        ShipRider r = rider(passenger);
        double[] w = new double[3];
        this.physics.toWorld(r.x, r.y, r.z, w);
        move.m_20372_(passenger, w[0], w[1], w[2]);
        // 4.6.0 (the owner: "walking in boats is still ridiculously buggy"): on her deck is on the ground (Minecraft looked under her,
        // into the sea, and thought everyone aboard was in the air): what stands on her tops is on the ground, on both sides
        passenger.m_6853_(r.onGround || this.grid != null && r.grounded(this.grid));
    }

    @Override
    protected boolean m_7310_(Entity passenger) {
        return true;
    }

    /** Lets a rider go on purpose (overboard, docking, at the helm's end): the sneak-dismount guard stands aside. */
    public void letGo(Entity passenger) {
        this.lettingGo = true;
        try {
            passenger.m_8127_();
        } finally {
            this.lettingGo = false;
        }
        this.riders.remove(passenger.m_19879_());
        if (this.pilot == passenger.m_19879_()) {
            this.pilot = -1;
            this.physics.throttle = 0.0;
            this.physics.rudder = 0.0;
        }
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    /** Let go, a rider stays where it stood on the ship (vanilla would set it on top of the ship's middle). */
    @Override
    public net.minecraft.world.phys.Vec3 m_7688_(net.minecraft.world.entity.LivingEntity passenger) {
        return passenger.m_20182_();
    }

    // ------------------------------------------------------------------------------------------------------------------ the entity

    @Override
    protected void m_8097_() {
    }

    @Override
    public Packet<ClientGamePacketListener> m_5654_() {
        return new ClientboundAddEntityPacket(this);
    }

    @Override
    public boolean m_6783_(double distanceSq) {
        return distanceSq < 384.0 * 384.0;
    }

    /** Vanilla's own interpolation is not used: the ship is drawn from its own states (S2CShipState). */
    @Override
    public void m_6453_(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
        if (this.grid == null) {
            return;
        }
        tag.m_128405_("sx", this.grid.sx);
        tag.m_128405_("sy", this.grid.sy);
        tag.m_128405_("sz", this.grid.sz);
        tag.m_128385_("cells", this.grid.cells);
        ListTag states = new ListTag();
        for (int i = 1; i < this.palette.length; i++) {
            states.add(NbtUtils.m_129202_(this.palette[i]));
        }
        tag.m_128365_("palette", states);
        ListTag entities = new ListTag();
        for (Map.Entry<Integer, CompoundTag> e : this.blockEntities.entrySet()) {
            CompoundTag c = e.getValue().m_6426_();
            c.m_128405_("hexpiece_cell", e.getKey());
            entities.add(c);
        }
        tag.m_128365_("block_entities", entities);
        tag.m_128405_("helm", this.helmCell);
        tag.m_128350_("bow_x", this.bowX);
        tag.m_128350_("bow_z", this.bowZ);
        tag.m_128347_("yaw", this.physics.yaw);
        tag.m_128379_("anchored", this.physics.anchored);
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
        if (!tag.m_128441_("cells")) {
            return;
        }
        int sx = tag.m_128451_("sx");
        int sy = tag.m_128451_("sy");
        int sz = tag.m_128451_("sz");
        int[] cells = tag.m_128465_("cells");
        ListTag states = tag.m_128437_("palette", Tag.f_178203_);
        BlockState[] palette = new BlockState[states.size() + 1];
        palette[0] = Blocks.f_50016_.m_49966_();
        for (int i = 0; i < states.size(); i++) {
            palette[i + 1] = NbtUtils.m_247651_(this.m_9236_().m_246945_(net.minecraft.core.registries.Registries.f_256747_),
                states.m_128728_(i));
        }
        if (cells.length != sx * sy * sz) {
            return;
        }
        this.blockEntities.clear();
        ListTag entities = tag.m_128437_("block_entities", Tag.f_178203_);
        for (int i = 0; i < entities.size(); i++) {
            CompoundTag c = entities.m_128728_(i);
            this.blockEntities.put(c.m_128451_("hexpiece_cell"), c);
        }
        ShipGrid g = ShipAssembly.grid(this.m_9236_(), sx, sy, sz, cells, palette);
        build(g, palette, tag.m_128457_("bow_x"), tag.m_128457_("bow_z"), tag.m_128451_("helm"), this.m_20185_(), this.m_20186_(),
            this.m_20189_());
        // where it was: its height re-settled on the sea it lies on now, its heading kept
        this.physics.yaw = tag.m_128459_("yaw");
        this.physics.anchored = tag.m_128471_("anchored");
        snapshot();
        System.arraycopy(this.now, 0, this.was, 0, 6);
    }

    /** The block at a cell (air if none), its place in the world now (the cell's middle). */
    public BlockState state(int cell) {
        int p = this.grid.cells[cell];
        return this.palette[p];
    }

    /** The world block under a ship-local point. */
    public BlockPos worldBlock(double lx, double ly, double lz) {
        double[] w = new double[3];
        this.physics.toWorld(lx, ly, lz, w);
        return BlockPos.m_274561_(w[0], w[1], w[2]);
    }

    /** The server's player at the helm, or null. */
    public ServerPlayer pilotPlayer() {
        if (this.pilot < 0 || this.m_9236_().f_46443_) {
            return null;
        }
        return this.m_9236_().m_6815_(this.pilot) instanceof ServerPlayer p && p.m_20202_() == this ? p : null;
    }

    /** The ship's sea and land: the level asked. */
    public static final class ShipWorld implements ShipPhysics.World {
        final Level level;
        final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

        public ShipWorld(Level level) {
            this.level = level;
        }

        @Override
        public double water(double x, double y, double z) {
            int bx = (int) Math.floor(x);
            int bz = (int) Math.floor(z);
            int top = (int) Math.floor(y) + 4;
            this.at.m_122178_(bx, top, bz);
            if (wet(this.at)) {
                // already under the surface there (a deep hull, a sinking ship): up to where the water ends
                for (int by = top + 1; by <= top + 24; by++) {
                    this.at.m_122178_(bx, by, bz);
                    if (!wet(this.at)) {
                        this.at.m_122178_(bx, by - 1, bz);
                        return by - 1 + this.level.m_6425_(this.at).m_76182_();
                    }
                }
                return top + 24;
            }
            // down from a little over it: the first water with something not water over it is the surface
            boolean above = false;
            for (int by = top; by > top - 14; by--) {
                this.at.m_122178_(bx, by, bz);
                boolean water = this.level.m_6425_(this.at).m_205070_(net.minecraft.tags.FluidTags.f_13131_);
                if (water && !above) {
                    return by + this.level.m_6425_(this.at).m_76182_();
                }
                above = water;
            }
            return Double.NaN;
        }

        boolean wet(BlockPos p) {
            return this.level.m_6425_(p).m_205070_(net.minecraft.tags.FluidTags.f_13131_);
        }

        @Override
        public boolean solid(int x, int y, int z) {
            this.at.m_122178_(x, y, z);
            BlockState s = this.level.m_8055_(this.at);
            return !s.m_60795_() && !s.m_60812_(this.level, this.at).m_83281_();
        }
    }
}
