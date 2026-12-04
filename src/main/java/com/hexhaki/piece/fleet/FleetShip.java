package com.hexhaki.piece.fleet;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 4.9.5 (the owner's fleet, section 30): one ship of the fleet, one entity for her whole life (the Vermilion Wyrm or the G-8 Breakwater,
 * the pack's GeckoLib models, drawn by client/fleet/FleetRenderer). Her solids are her type's (fleet/ShipType), in her own frame
 * ({@link #frame}: her origin amidships at the waterline and her heading); people walk on them with Minecraft's own movement
 * (fleet/Decks, through the mixins), never riding her. The server sails her ({@link ShipMotion}, from whoever is at her helm) and
 * carries everyone aboard (their place in her frame kept, turned with her); players say where they stand on her (network/C2SFleetMove)
 * and are put there. Her stations (the helm, then her guns) are the only places one rides her: standing at the wheel or a gun.
 * Clients play her from what the server tells every tick (network/S2CFleet, fleet/FleetPlayback).
 */
public class FleetShip extends Entity implements GeoAnimatable {
    /** How far her people are told and drawn (blocks). */
    static final double SEEN = 320.0;
    /** A gun's reload after a shot (ticks: its fire clip and its reload clip, 0.45 + 1.8 seconds). */
    public static final int RELOAD = 45;
    /** How fast a gun slews to where its gunner looks (degrees a tick). */
    static final float SLEW = 6.0F;
    /** The shot's speed out of the muzzle (blocks a tick). */
    public static final double SHOT_SPEED = 2.6;
    /** A mob chasing someone across her decks, at its own walking speed. */
    static final double CHASE_SPEED = 1.0;
    /** Her hull's strength (a shot's burst on her takes FleetShot.HULL_DAMAGE): the Wyrm 12 shots, the Breakwater 18. */
    static final float WYRM_HULL = 480.0F;
    static final float BREAKWATER_HULL = 720.0F;
    /**
     * Her sinking: the pack's sink clip (12 seconds: her drawing heels and goes 165 pixels down), then she keeps going down (blocks a
     * tick) until her mast tops are under, and is gone.
     */
    public static final int SINK_TICKS = 240;
    static final double SINK_DIVE = 0.2;
    static final double SINK_CLIP_DROP = 165.0 / 16.0;

    public final String typeId;
    public final ShipType type;
    /** Where she is now (server: after this tick's way; client: as played) and a tick ago. */
    public final Frame frame = new Frame();
    public final Frame before = new Frame();
    public final ShipMotion motion = new ShipMotion();
    private DeckMover.Hull hull;
    private AnimatableInstanceCache cache;
    /** Her stations: 0 the helm, then each gun in her type's order; who stands at each (entity id), -1 none. */
    public final int[] stationRider;
    /** Each gun's traverse and elevation (degrees) and ticks until it may fire again. */
    public final float[] gunYaw;
    public final float[] gunPitch;
    public final int[] gunReload;
    /** The server: guns fired this tick (told with her state). */
    public final List<Integer> shots = new ArrayList<>();
    /** The server: everyone she carries (not players: they say so themselves), kept from her tick for her state. */
    public final List<Entity> aboard = new ArrayList<>();
    /** The server: the helm's keys a tick ago (sails are set a step a press). */
    private boolean wasAhead;
    private boolean wasAstern;
    /** Ticks she has been in the world (her rocking's and her flags' clock). */
    public int age;
    /** Her hull's strength left and its whole. */
    public float health;
    public final float maxHealth;
    /** Ticks she has been sinking (0 afloat). From the first, no one stands on her or is dry in her: she floods. */
    public int sinkTicks;
    /** Where her waterline was when she began to go down (her dive's start). */
    public double sinkFromY;
    /** The server: hits her hull took this tick (told with her state, her damage pulse). */
    public int hits;
    /** The client: her age when her hull was last hit (the damage clip's start). */
    public double hurtAt = -1000.0;

    // the client
    /** Her states as told, played behind (client). */
    public final FleetPlayback playback = new FleetPlayback();
    /** The client's view of her: how far her sails are set and her anchor down (0..1, eased), her rudder, each gun's last shot. */
    public float sailShown;
    public float sailShownO;
    public float anchorShown = 1.0F;
    public float anchorShownO = 1.0F;
    public float rudderShown;
    public float rudderShownO;
    public final double[] gunFiredAt;
    public final float[] gunYawO;
    public final float[] gunPitchO;
    /** The renderer's partial tick for this frame (client/fleet/FleetRenderer sets it before drawing). */
    public float renderPartial;
    /** Her speed as last told (blocks a tick), for her rocking. */
    public float speedShown;

    public FleetShip(EntityType<? extends FleetShip> entityType, Level level, String typeId) {
        super(entityType, level);
        this.typeId = typeId;
        this.type = ShipTypes.get(typeId);
        int guns = this.type.guns.size();
        this.stationRider = new int[1 + guns];
        java.util.Arrays.fill(this.stationRider, -1);
        this.gunYaw = new float[guns];
        this.gunPitch = new float[guns];
        this.gunReload = new int[guns];
        this.gunFiredAt = new double[guns];
        java.util.Arrays.fill(this.gunFiredAt, -1000.0);
        this.gunYawO = new float[guns];
        this.gunPitchO = new float[guns];
        this.f_19811_ = true; // noCulling: she is far bigger than her box
        this.maxHealth = typeId.equals("g8_breakwater") ? BREAKWATER_HULL : WYRM_HULL;
        this.health = this.maxHealth;
    }

    // ------------------------------------------------------------------------------------------------------------ her frame

    /** In her level with her frame set (her solids count from then on). */
    public boolean ready() {
        return this.hull != null;
    }

    /** Her solids count (her decks held, her hold dry, her hull hit): afloat; sinking, she hands everyone over to the sea. */
    public boolean solid() {
        return this.hull != null && this.sinkTicks == 0;
    }

    /**
     * The server: her hull takes a hit ({@code by} the one who fired, for the record): her damage pulse, and at nothing left she begins
     * to sink (everyone at her stations let go, her way lost, her decks and hold no longer hers to stand on or keep dry).
     */
    public void damage(float amount, Entity by) {
        if (this.m_9236_().f_46443_ || this.sinkTicks > 0 || amount <= 0.0F) {
            return;
        }
        this.health = Math.max(0.0F, this.health - amount);
        this.hits++;
        FleetSounds.hit(this);
        if (this.health <= 0.0F) {
            this.sinkTicks = 1;
            this.sinkFromY = this.frame.y;
            this.m_20153_();
            this.motion.sails = 0;
            this.motion.anchored = false;
            java.util.Arrays.fill(this.stationRider, -1);
            FleetSounds.sinking(this);
        }
    }

    public DeckMover.Hull hull() {
        return this.hull;
    }

    /** Her reach from her origin across (blocks): her widest corner. */
    double radius() {
        double x = Math.max(Math.abs(this.type.minX), Math.abs(this.type.maxX));
        double z = Math.max(Math.abs(this.type.minZ), Math.abs(this.type.maxZ));
        return Math.sqrt(x * x + z * z);
    }

    /** Whether a box comes within {@code reach} of her (by her bounding circle and height). */
    public boolean near(AABB box, double reach) {
        double r = radius() + reach;
        double cx = Math.max(box.f_82288_, Math.min(this.frame.x, box.f_82291_)) - this.frame.x;
        double cz = Math.max(box.f_82290_, Math.min(this.frame.z, box.f_82293_)) - this.frame.z;
        return cx * cx + cz * cz <= r * r && box.f_82292_ >= this.frame.y + this.type.minY - reach
            && box.f_82289_ <= this.frame.y + this.type.maxY + 3.0 + reach;
    }

    /** The world box about her at a frame (her circle's square, keel to mast tops), widened by {@code more}. */
    public AABB box(Frame f, double more) {
        double r = radius() + more;
        return new AABB(f.x - r, f.y + this.type.minY - more, f.z - r, f.x + r, f.y + this.type.maxY + 3.0 + more, f.z + r);
    }

    /** Her heading in Minecraft's degrees. */
    public float yawDegrees() {
        return (float) Math.toDegrees(this.frame.yaw);
    }

    /** Puts her at a frame (spawned, loaded): her entity there too, a tick ago the same. */
    public void place(double x, double y, double z, double yaw) {
        this.frame.set(x, y, z, yaw);
        this.before.set(this.frame);
        this.m_6034_(x, y, z);
        this.m_146922_((float) Math.toDegrees(yaw));
        this.f_19854_ = x;
        this.f_19855_ = y;
        this.f_19856_ = z;
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (this.hull == null) {
            if (this.frame.x == 0.0 && this.frame.y == 0.0 && this.frame.z == 0.0) {
                place(this.m_20185_(), this.m_20186_(), this.m_20189_(), Math.toRadians(this.m_146908_()));
            }
            this.hull = new DeckMover.Hull(this.type, this.frame, this.m_19879_());
        }
        Decks.add(this);
    }

    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        Decks.remove(this);
    }

    // ------------------------------------------------------------------------------------------------------------ stations

    /** How many stations she has (the helm and her guns). */
    public int stations() {
        return this.stationRider.length;
    }

    /** A station's point in her frame (where its rider's feet are): the helm's, or a gun's operator's. */
    public ShipType.Point stationPoint(int station) {
        return station == 0 ? this.type.points.get("helm_control") : this.type.points.get(this.type.guns.get(station - 1).operator());
    }

    /** The station an entity stands at, -1 none. */
    public int stationOf(Entity e) {
        int id = e.m_19879_();
        for (int i = 0; i < this.stationRider.length; i++) {
            if (this.stationRider[i] == id) {
                return i;
            }
        }
        return -1;
    }

    /** The server: a player takes a station (she rides her there); false if it is taken or she cannot. */
    public boolean takeStation(ServerPlayer player, int station) {
        if (station < 0 || station >= this.stationRider.length || this.stationRider[station] >= 0 || player.m_20159_() || this.sinkTicks > 0) {
            return false;
        }
        this.stationRider[station] = player.m_19879_();
        DeckState st = Decks.state(player);
        st.saidShip = -1;
        if (!player.m_7998_(this, true)) {
            this.stationRider[station] = -1;
            return false;
        }
        return true;
    }

    @Override
    protected boolean m_7310_(Entity passenger) {
        return this.stationOf(passenger) >= 0;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    protected void m_19956_(Entity passenger, Entity.MoveFunction move) {
        int station = this.stationOf(passenger);
        if (station < 0) {
            return;
        }
        ShipType.Point p = this.stationPoint(station);
        double[] w = new double[3];
        this.frame.toWorld(p.x(), p.y(), p.z(), w);
        move.m_20372_(passenger, w[0], w[1], w[2]);
    }

    @Override
    protected void m_20351_(Entity passenger) {
        super.m_20351_(passenger);
        int station = this.stationOf(passenger);
        if (station >= 0) {
            this.stationRider[station] = -1;
            if (passenger instanceof ServerPlayer p) {
                FleetServer.leftStation(this, p, station);
            }
        }
    }

    /**
     * Never "one player's vehicle": Minecraft would take her out of the world with a lone helmsman who logs out, and save her into his
     * own data (a boat's way), with everyone else aboard left in the sea.
     */
    @Override
    public boolean m_146898_() {
        return false;
    }

    /** Let go of a station, one stays on her deck where it was (the station's point), facing as before. */
    @Override
    public Vec3 m_7688_(LivingEntity passenger) {
        int station = this.stationOf(passenger);
        ShipType.Point p = station >= 0 ? this.stationPoint(station) : this.type.points.get("helm_control");
        double[] w = new double[3];
        this.frame.toWorld(p.x(), p.y() + 0.01, p.z(), w);
        return new Vec3(w[0], w[1], w[2]);
    }

    // ------------------------------------------------------------------------------------------------------------ ticking

    @Override
    public void m_8119_() {
        this.age++;
        if (!this.ready()) {
            return;
        }
        if (this.m_9236_().f_46443_) {
            // played by client/fleet/FleetClient at the tick's start; her entity stands at her frame, drawn from her last one
            this.f_19854_ = this.before.x;
            this.f_19855_ = this.before.y;
            this.f_19856_ = this.before.z;
            this.f_19790_ = this.before.x;
            this.f_19791_ = this.before.y;
            this.f_19792_ = this.before.z;
            this.f_19859_ = (float) Math.toDegrees(this.before.yaw);
            return;
        }
        ServerLevel level = (ServerLevel) this.m_9236_();
        if (this.sinkTicks > 0) {
            this.sink(level);
            return;
        }
        for (int i = 0; i < this.stationRider.length; i++) {
            Entity rider = this.stationRider[i] < 0 ? null : level.m_6815_(this.stationRider[i]);
            if (rider == null || !rider.m_6084_() || rider.m_20202_() != this) {
                this.stationRider[i] = -1;
            }
        }
        this.helm(level);
        this.motion.step(this.steer(level));
        Frame next = new Frame();
        this.motion.advance(this.frame, next);
        boolean moving = next.x != this.frame.x || next.z != this.frame.z || next.yaw != this.frame.yaw;
        if (moving && this.blocked(level, next) > 0 && this.blocked(level, next) >= this.blocked(level, this.frame)) {
            // aground, or into a dock or another ship: she stops where she is
            this.motion.speed = 0.0;
            this.motion.yawRate = 0.0;
            next.set(this.frame);
            moving = false;
        }
        this.before.set(this.frame);
        this.carry(level, next, moving);
        this.frame.set(next);
        this.m_6034_(next.x, next.y, next.z);
        this.m_146922_(this.yawDegrees());
        // the players aboard by their word, at her new place
        for (Entity e : this.aboard) {
            if (e instanceof ServerPlayer p) {
                this.putSaid(p);
            }
        }
        this.guns(level);
    }

    /** Sinking (the server): her way lost, her frame where she went down (the clip sinks her drawing), gone after it. */
    private void sink(ServerLevel level) {
        this.sinkTicks++;
        this.aboard.clear();
        this.motion.speed *= 0.85;
        this.motion.yawRate *= 0.85;
        if (Math.abs(this.motion.speed) < 1e-3) {
            this.motion.speed = 0.0;
            this.motion.yawRate = 0.0;
        }
        Frame next = new Frame();
        this.motion.advance(this.frame, next);
        if (this.sinkTicks > SINK_TICKS) {
            next.y -= SINK_DIVE; // the clip is done: down she goes, masts and all
        }
        this.before.set(this.frame);
        this.frame.set(next);
        this.m_6034_(next.x, next.y, next.z);
        this.m_146922_(this.yawDegrees());
        if (this.sinkTicks % 20 == 0 && this.sinkTicks < SINK_TICKS) {
            FleetSounds.sinking(this);
        }
        if (this.frame.y < this.sinkFromY - (this.type.maxY + 4.0 - SINK_CLIP_DROP)) {
            this.m_146870_(); // her mast tops under
        }
    }

    /** The helm: sails a step a press of ahead or astern (W, S), the anchor is the client's (network/C2SFleet), the rudder below. */
    private void helm(ServerLevel level) {
        Entity e = this.stationRider[0] < 0 ? null : level.m_6815_(this.stationRider[0]);
        boolean ahead = false;
        boolean astern = false;
        if (e instanceof ServerPlayer p) {
            ahead = p.f_20902_ > 0.3F;
            astern = p.f_20902_ < -0.3F;
            if (ahead && !this.wasAhead && this.motion.setSails(1) || astern && !this.wasAstern && this.motion.setSails(-1)) {
                this.motion.anchored &= this.motion.sails == 0;
                FleetSounds.sails(this);
            }
            if (this.age % 10 == 0 || ahead != this.wasAhead || astern != this.wasAstern) {
                p.m_5661_(status(), true);
            }
        }
        this.wasAhead = ahead;
        this.wasAstern = astern;
    }

    /** Her helm's word to its helmsman: sails, anchor, speed. */
    public Component status() {
        String sail = this.motion.sails < 0 ? "backed" : this.motion.sails == 0 ? "furled" : "▮".repeat(this.motion.sails)
            + "▯".repeat(ShipMotion.SAILS_MAX - this.motion.sails);
        double knots = Math.abs(this.motion.speed) * 20.0 * 1.944;
        return Component.m_237113_("Sails " + sail + "   " + (this.motion.anchored ? "Anchored" : "Anchor up") + "   "
            + String.format(java.util.Locale.ROOT, "%.1f knots", knots) + (this.motion.speed < -1e-4 ? " astern" : "")
            + String.format(java.util.Locale.ROOT, "   Hull %d%%", Math.round(100.0F * this.health / this.maxHealth))
            + "   [W/S sails, A/D steer, Space anchor, Shift leave]");
    }

    /** The rudder from the helmsman's side keys (A to port, D to starboard). */
    private int steer(ServerLevel level) {
        Entity e = this.stationRider[0] < 0 ? null : level.m_6815_(this.stationRider[0]);
        if (e instanceof ServerPlayer p) {
            return p.f_20900_ > 0.3F ? -1 : p.f_20900_ < -0.3F ? 1 : 0;
        }
        return 0;
    }

    /** The anchor let go or weighed (the helmsman's jump key, network/C2SFleet). */
    public void toggleAnchor() {
        this.motion.anchored = !this.motion.anchored;
        if (this.motion.anchored) {
            this.motion.sails = Math.min(this.motion.sails, 0);
        }
        FleetSounds.anchor(this);
    }

    /** How many of her hull's probes are in the world's solid blocks (or unloaded ground) at a frame. */
    int blocked(Level level, Frame f) {
        double[] probes = this.type.probes();
        double[] w = new double[3];
        int hits = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < probes.length; i += 3) {
            f.toWorld(probes[i], probes[i + 1], probes[i + 2], w);
            pos.m_122169_(w[0], w[1], w[2]);
            if (!level.m_46749_(pos)) {
                hits++;
                continue;
            }
            BlockState state = level.m_8055_(pos);
            if (!state.m_60795_() && !state.m_60812_(level, pos).m_83281_()) {
                hits++;
            }
        }
        for (FleetShip other : Decks.ships(level)) {
            if (other != this && other.solid() && this.overlaps(other, f)) {
                hits += 1000;
            }
        }
        return hits;
    }

    /** Whether her hull at a frame meets another ship's (her probes inside the other's outline). */
    boolean overlaps(FleetShip other, Frame f) {
        double dx = f.x - other.frame.x;
        double dz = f.z - other.frame.z;
        double reach = this.radius() + other.radius();
        if (dx * dx + dz * dz > reach * reach) {
            return false;
        }
        double[] probes = this.type.probes();
        double[] w = new double[3];
        double[] l = new double[3];
        for (int i = 0; i < probes.length; i += 3) {
            f.toWorld(probes[i], probes[i + 1], probes[i + 2], w);
            other.frame.toLocal(w[0], w[1], w[2], l);
            if (other.type.inside(l[0], l[1], l[2], 0.0)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Everyone aboard her carried from her frame to {@code next} (their place in her frame kept, turned with her, their way turned too);
     * who came aboard has her deck's way taken off theirs, who left gets it back; a body her hull runs into (not aboard: a swimmer at her
     * bow) is pushed along by her. Players are left to their word (put after her move, {@link #putSaid}).
     */
    private void carry(ServerLevel level, Frame next, boolean moving) {
        this.aboard.clear();
        double turn = Math.toDegrees(next.yaw - this.frame.yaw);
        double[] s = new double[3];
        double[] w = new double[3];
        for (Entity e : level.m_45933_(this, this.box(this.frame, 3.0))) {
            if (Decks.skip(e)) {
                continue;
            }
            DeckState st = Decks.state(e);
            if (e instanceof Player) {
                if (st.saidShip == this.m_19879_()) {
                    this.aboard.add(e);
                }
                continue;
            }
            FleetShip on = Decks.aboard(e);
            if (on == this) {
                if (st.aboard != this.m_19879_()) {
                    this.deckWay(e, next, s, w);
                    Vec3 v = e.m_20184_();
                    e.m_20334_(v.f_82479_ - w[0], v.f_82480_, v.f_82481_ - w[2]);
                }
                st.aboard = this.m_19879_();
                this.aboard.add(e);
                if (moving) {
                    this.carryOne(e, next, turn, s, w);
                }
                if (e instanceof Mob mob) {
                    this.chase(mob);
                }
            } else {
                if (st.aboard == this.m_19879_()) {
                    this.deckWay(e, next, s, w);
                    Vec3 v = e.m_20184_();
                    e.m_20334_(v.f_82479_ + w[0], v.f_82480_, v.f_82481_ + w[2]);
                    st.aboard = -1;
                }
                if (moving && on == null && this.inHull(e, next)) {
                    this.carryOne(e, next, turn, s, w);
                }
            }
        }
    }

    /**
     * A mob aboard after someone aboard her too: Minecraft's pathfinder sees only the sea under her decks and finds no way, so while it
     * has none the mob walks straight at its target over her decks (her solids hold it, her stairs step it up); within reach its own
     * attack goal strikes as on land.
     */
    private void chase(Mob mob) {
        LivingEntity target = mob.m_5448_();
        if (target == null || !target.m_6084_() || !mob.m_21573_().m_26571_()) {
            return;
        }
        boolean aboardToo = target instanceof Player
            ? Decks.state(target).saidShip == this.m_19879_() || Decks.aboard(target) == this
            : Decks.aboard(target) == this;
        if (!aboardToo) {
            return;
        }
        double reach = mob.m_20205_() * 2.0 + target.m_20205_() * 0.5 + 0.25;
        if (mob.m_20280_(target) <= reach * reach) {
            return;
        }
        mob.m_21566_().m_6849_(target.m_20185_(), target.m_20186_(), target.m_20189_(), CHASE_SPEED);
        mob.m_21563_().m_24960_(target, 30.0F, 30.0F);
    }

    /** Her deck's way at an entity over this tick (into w). */
    private void deckWay(Entity e, Frame next, double[] s, double[] w) {
        Aboard.deckVelocity(this.frame, next, e.m_20185_(), e.m_20186_(), e.m_20189_(), s, w);
    }

    /** Whether an entity's middle would be inside her hull at a frame (she runs into it). */
    private boolean inHull(Entity e, Frame f) {
        double[] l = new double[3];
        AABB b = e.m_20191_();
        f.toLocal((b.f_82288_ + b.f_82291_) * 0.5, (b.f_82289_ + b.f_82292_) * 0.5, (b.f_82290_ + b.f_82293_) * 0.5, l);
        return this.type.inside(l[0], l[1], l[2], 0.0);
    }

    /** One entity carried from her frame to {@code next}. */
    private void carryOne(Entity e, Frame next, double turn, double[] s, double[] w) {
        Frame.carry(this.frame, next, e.m_20185_(), e.m_20186_(), e.m_20189_(), s, w);
        e.m_6034_(w[0], w[1], w[2]);
        float t = (float) turn;
        if (t != 0.0F) {
            e.m_146922_(e.m_146908_() + t);
            e.f_19859_ += t;
            if (e instanceof LivingEntity l) {
                l.f_20883_ += t;
                l.f_20884_ += t;
                l.f_20885_ += t;
                l.f_20886_ += t;
            }
            Vec3 v = e.m_20184_();
            this.frame.vecToLocal(v.f_82479_, v.f_82480_, v.f_82481_, s);
            next.vecToWorld(s[0], s[1], s[2], w);
            e.m_20334_(w[0], w[1], w[2]);
        }
    }

    /** A player put where her word says she stands on her (her frame now). */
    void putSaid(ServerPlayer p) {
        DeckState st = Decks.state(p);
        if (st.saidShip != this.m_19879_() || p.m_20159_()) {
            return;
        }
        double[] w = new double[3];
        this.frame.toWorld(st.saidX, st.saidY, st.saidZ, w);
        p.m_6034_(w[0], w[1], w[2]);
        p.m_146922_(st.saidYaw + this.yawDegrees());
    }

    /** The guns: each manned one slews to where its gunner looks; reloads count down. */
    private void guns(ServerLevel level) {
        double[] l = new double[3];
        double[] aim = new double[2];
        for (int g = 0; g < this.gunYaw.length; g++) {
            if (this.gunReload[g] > 0) {
                this.gunReload[g]--;
            }
            Entity e = this.stationRider[g + 1] < 0 ? null : level.m_6815_(this.stationRider[g + 1]);
            if (e == null) {
                continue;
            }
            if (e instanceof ServerPlayer gunner && (this.age % 10 == 0 || this.gunReload[g] == RELOAD - 1 || this.gunReload[g] == 0)) {
                gunner.m_5661_(Component.m_237113_((this.gunReload[g] > 0 ? "Reloading..." : "Ready to fire")
                    + String.format(java.util.Locale.ROOT, "   Hull %d%%", Math.round(100.0F * this.health / this.maxHealth))
                    + "   [look to aim, attack to fire, Shift leave]"), true);
            }
            Vec3 look = e.m_20154_();
            this.frame.vecToLocal(look.f_82479_, look.f_82480_, look.f_82481_, l);
            GunAim.aim(this.type.guns.get(g), l[0], l[1], l[2], aim);
            this.gunYaw[g] += Math.max(-SLEW, Math.min(SLEW, (float) aim[0] - this.gunYaw[g]));
            this.gunPitch[g] += Math.max(-SLEW, Math.min(SLEW, (float) aim[1] - this.gunPitch[g]));
        }
    }

    /**
     * The server: gun {@code g} fires if loaded: a shot out of each of its muzzles (fleet/FleetShot) along its bore as it is laid now,
     * with her deck's way, the boom heard far, smoke at the muzzles; with Ryou and the Conqueror's Haki, the Conqueror's lightning out of
     * the muzzle (POINT ONE).
     */
    public void fire(ServerPlayer gunner, int g) {
        if (g < 0 || g >= this.gunYaw.length || this.gunReload[g] > 0) {
            return;
        }
        ServerLevel level = (ServerLevel) this.m_9236_();
        ShipType.Gun gun = this.type.guns.get(g);
        double alpha = Math.toRadians(this.gunYaw[g]);
        double beta = Math.toRadians(this.gunPitch[g]);
        double[] pos = new double[3];
        double[] dir = new double[3];
        double[] w = new double[3];
        double[] d = new double[3];
        double[] s = new double[3];
        Frame ahead = new Frame();
        this.motion.advance(this.frame, ahead);
        for (String muzzle : gun.muzzles()) {
            GunAim.muzzle(this.type, gun, muzzle, alpha, beta, 0.0, pos, dir);
            this.frame.toWorld(pos[0], pos[1], pos[2], w);
            this.frame.vecToWorld(dir[0], dir[1], dir[2], d);
            Aboard.deckVelocity(this.frame, ahead, w[0], w[1], w[2], s, pos);
            FleetShot shot = new FleetShot(com.hexhaki.piece.PieceEntities.FLEET_SHOT.get(), level);
            shot.launch(gunner, this, w[0], w[1], w[2], d[0] * SHOT_SPEED + pos[0], d[1] * SHOT_SPEED, d[2] * SHOT_SPEED + pos[2]);
            level.m_7967_(shot);
            FleetSounds.cannon(level, w[0], w[1], w[2]);
            FleetSounds.smoke(level, w[0], w[1], w[2], d[0], d[1], d[2]);
            com.hexhaki.piece.server.ConquerorAura.mixed(gunner, new Vec3(w[0], w[1], w[2]), 1.4, 5, -0.5);
        }
        this.gunReload[g] = RELOAD;
        this.shots.add(g);
    }

    // ------------------------------------------------------------------------------------------------------------ the client

    /**
     * The client's tick (client/fleet/FleetClient, at the tick's start): her clock runs on and she is put where it says; her helm, guns
     * and sails eased toward what was told.
     */
    public void clientTick() {
        if (!this.ready() || !this.playback.advance()) {
            return;
        }
        this.before.set(this.frame);
        double t = this.playback.clock;
        this.playback.frame(t, this.frame);
        this.m_6034_(this.frame.x, this.frame.y, this.frame.z);
        this.m_146922_(this.yawDegrees());
        FleetPlayback.State st = this.playback.at(t);
        if (st == null) {
            return;
        }
        System.arraycopy(st.stations(), 0, this.stationRider, 0, Math.min(st.stations().length, this.stationRider.length));
        this.motion.sails = st.sails();
        this.motion.anchored = st.anchored();
        this.speedShown = st.speed();
        this.sailShownO = this.sailShown;
        this.anchorShownO = this.anchorShown;
        this.rudderShownO = this.rudderShown;
        float sailTo = st.sails() > 0 ? 1.0F : 0.0F;
        this.sailShown += Math.max(-1.0F / 54.0F, Math.min(1.0F / 54.0F, sailTo - this.sailShown));
        float anchorTo = st.anchored() ? 1.0F : 0.0F;
        this.anchorShown += Math.max(-1.0F / 60.0F, Math.min(1.0F / 60.0F, anchorTo - this.anchorShown));
        this.rudderShown = st.rudder();
        for (int g = 0; g < this.gunYaw.length; g++) {
            this.gunYawO[g] = this.gunYaw[g];
            this.gunPitchO[g] = this.gunPitch[g];
            if (g < st.gunYaw().length) {
                this.gunYaw[g] = st.gunYaw()[g];
                this.gunPitch[g] = st.gunPitch()[g];
            }
        }
        this.health = st.hull() * this.maxHealth;
        this.sinkTicks = st.sinking() > 0 ? st.sinking() + (int) Math.max(0.0, Math.floor(t) - st.tick()) : 0;
        if (this.playback.hits(t - 1.0, t) > 0) {
            this.hurtAt = this.age;
        }
        for (int g : this.playback.shots(t - 1.0, t)) {
            if (g >= 0 && g < this.gunFiredAt.length) {
                this.gunFiredAt[g] = this.age;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Minecraft's

    @Override
    protected void m_8097_() {
    }

    @Override
    public Packet<ClientGamePacketListener> m_5654_() {
        return new ClientboundAddEntityPacket(this);
    }

    @Override
    public boolean m_6783_(double distanceSq) {
        return distanceSq < SEEN * SEEN;
    }

    /** Minecraft's own position updates are not used: she is played from her own states (network/S2CFleet). */
    @Override
    public void m_6453_(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
    }

    @Override
    public boolean m_6087_() {
        return false;
    }

    @Override
    public boolean m_5829_() {
        return false;
    }

    @Override
    public boolean m_6094_() {
        return false;
    }

    @Override
    public boolean m_6469_(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }

    @Override
    public AABB m_6921_() {
        return this.box(this.frame, 1.0);
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
        tag.m_128347_("fleet_yaw", this.frame.yaw);
        tag.m_128405_("fleet_sails", this.motion.sails);
        tag.m_128379_("fleet_anchored", this.motion.anchored);
        tag.m_128347_("fleet_speed", this.motion.speed);
        tag.m_128350_("fleet_health", this.health);
        tag.m_128405_("fleet_sinking", this.sinkTicks);
        tag.m_128347_("fleet_sink_from", this.sinkFromY);
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
        this.motion.sails = Math.max(ShipMotion.SAILS_MIN, Math.min(ShipMotion.SAILS_MAX, tag.m_128451_("fleet_sails")));
        this.motion.anchored = !tag.m_128441_("fleet_anchored") || tag.m_128471_("fleet_anchored");
        this.motion.speed = Math.max(-0.4, Math.min(0.4, tag.m_128459_("fleet_speed")));
        this.health = tag.m_128441_("fleet_health") ? Math.max(0.0F, Math.min(this.maxHealth, tag.m_128457_("fleet_health"))) : this.maxHealth;
        this.sinkTicks = Math.max(0, tag.m_128451_("fleet_sinking"));
        this.sinkFromY = tag.m_128441_("fleet_sink_from") ? tag.m_128459_("fleet_sink_from") : this.m_20186_();
        double yaw = tag.m_128441_("fleet_yaw") ? tag.m_128459_("fleet_yaw") : Math.toRadians(this.m_146908_());
        place(this.m_20185_(), this.m_20186_(), this.m_20189_(), yaw);
    }

    // ------------------------------------------------------------------------------------------------------------ GeckoLib

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // none: her clips are laid on her bones by hand from her state (client/fleet/FleetModel, fleet/ShipClips)
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        if (this.cache == null) {
            this.cache = GeckoLibUtil.createInstanceCache(this);
        }
        return this.cache;
    }

    @Override
    public double getTick(Object object) {
        // with the frame's share of a tick: GeckoLib lays her bones again only when this changes (her guns and helm move every frame)
        return this.f_19797_ + this.renderPartial;
    }
}
