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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 5.4.9 (a grappling hook on a rope, for ships alone): the boarding hook thrown on its rope
 * (fleet/BoardingHookItem), as the crate spear is (fleet/CrateHook). It flies crown first, tumbling and falling as it goes; it bites only
 * into a ship ({@link Boarding#hit}: her side, or her deck within her rails' band; not the ship its thrower stands on), and once it bites
 * it holds where it bit in her own frame, riding her as she sails and turns, while its thrower's client draws them up over her rail onto
 * her deck (client/fleet/BoardingClient, the way {@link Boarding#pull} makes). Anything else it strikes (the world's blocks, the sea)
 * does not hold it: it clatters off and its rope is drawn back. Its rope parts (it is gone) when its thrower lets go of it, goes beyond
 * {@link Boarding#LINE}, has been carried aboard her, or after {@link Boarding#LIFE} (a pull, {@link Boarding#PULL_TICKS} and a moment
 * more). Never saved. Drawn by client/fleet/BoardingHookRenderer (the hook, fleet/HookArt, and its rope to its thrower's hand).
 */
public class BoardingHook extends Entity {
    /** Its states: flying, biting into a ship. */
    public static final int FLYING = 0;
    public static final int HOOKED = 1;
    /** Ticks it stays once its thrower is aboard her (the rope seen to slacken), and past a pull's longest before it lets go. */
    static final int AFTER = 6;
    static final int SLACK = 20;

    static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.m_135353_(BoardingHook.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> SHIP = SynchedEntityData.m_135353_(BoardingHook.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> STATE = SynchedEntityData.m_135353_(BoardingHook.class, EntityDataSerializers.f_135028_);
    /** Where it bit and where its thrower lands (her frame), each as a float's bits. */
    static final EntityDataAccessor<Integer> BX = SynchedEntityData.m_135353_(BoardingHook.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> BY = SynchedEntityData.m_135353_(BoardingHook.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> BZ = SynchedEntityData.m_135353_(BoardingHook.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> LX = SynchedEntityData.m_135353_(BoardingHook.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> LY = SynchedEntityData.m_135353_(BoardingHook.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> LZ = SynchedEntityData.m_135353_(BoardingHook.class, EntityDataSerializers.f_135028_);

    /** The server's own collision, to find where a boarding lands (fleet/Boarding.landing; the server thread's alone). */
    static final DeckSolver SOLVER = new DeckSolver();

    /** The server: each thrower's hook out (one at a time). */
    static final Map<UUID, BoardingHook> OUT = com.hexhaki.piece.server.WorldMemory.of(new HashMap<>());

    private int age;
    private int hookedAt = -1;
    private int aboardAt = -1;

    public BoardingHook(EntityType<? extends BoardingHook> type, Level level) {
        super(type, level);
    }

    /** The server: {@code player}'s hook out, or null. */
    static BoardingHook of(Player player) {
        BoardingHook hook = OUT.get(player.m_20148_());
        if (hook != null && (hook.m_213877_() || hook.m_9236_() != player.m_9236_())) {
            OUT.remove(player.m_20148_());
            return null;
        }
        return hook;
    }

    /** The server: {@code player} throws the hook on its rope where they look. */
    static void cast(ServerLevel level, Player player) {
        BoardingHook hook = com.hexhaki.piece.PieceEntities.FLEET_BOARDING_HOOK.get().m_20615_(level);
        if (hook == null) {
            return;
        }
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        double x = eye.f_82479_ + look.f_82479_ * 0.6;
        double y = eye.f_82480_ - 0.12 + look.f_82480_ * 0.6;
        double z = eye.f_82481_ + look.f_82481_ * 0.6;
        hook.m_6034_(x, y, z);
        hook.f_19854_ = x;
        hook.f_19855_ = y;
        hook.f_19856_ = z;
        hook.m_20334_(look.f_82479_ * Boarding.SPEED, look.f_82480_ * Boarding.SPEED + 0.1, look.f_82481_ * Boarding.SPEED);
        hook.orient();
        hook.f_19804_.m_135381_(OWNER, player.m_19879_());
        level.m_7967_(hook);
        OUT.put(player.m_20148_(), hook);
        FleetSounds.at(level, player.m_20185_(), player.m_20186_(), player.m_20189_(), FleetSounds.SPEAR_THROW, 0.6F,
            0.85F + level.m_213780_().m_188501_() * 0.15F);
    }

    /** The server: its thrower's right-click with it out: it is drawn back. */
    void drawBack(Player player) {
        this.m_146870_();
        FleetSounds.at(this.m_9236_(), player.m_20185_(), player.m_20186_(), player.m_20189_(), FleetSounds.SPEAR_REEL, 0.6F,
            1.1F + this.m_9236_().m_213780_().m_188501_() * 0.2F);
    }

    /** Its state (both sides). */
    public int state() {
        return this.f_19804_.m_135370_(STATE);
    }

    /** Its thrower's entity id. */
    public int owner() {
        return this.f_19804_.m_135370_(OWNER);
    }

    /** The ship it bites into, or null (both sides). */
    public FleetShip ship() {
        int id = this.f_19804_.m_135370_(SHIP);
        return id < 0 ? null : Decks.ship(this.m_9236_(), id);
    }

    /** Where it bit (her frame). */
    public double[] bit() {
        return new double[] {f(BX), f(BY), f(BZ)};
    }

    /** Where its thrower lands on her (her frame). */
    public double[] land() {
        return new double[] {f(LX), f(LY), f(LZ)};
    }

    double f(EntityDataAccessor<Integer> key) {
        return Float.intBitsToFloat(this.f_19804_.m_135370_(key));
    }

    void f(EntityDataAccessor<Integer> key, double value) {
        this.f_19804_.m_135381_(key, Float.floatToIntBits((float) value));
    }

    /** How many ticks it has been out (both sides). */
    public int age() {
        return this.age;
    }

    @Override
    protected void m_8097_() {
        this.f_19804_.m_135372_(OWNER, -1);
        this.f_19804_.m_135372_(SHIP, -1);
        this.f_19804_.m_135372_(STATE, FLYING);
        this.f_19804_.m_135372_(BX, 0);
        this.f_19804_.m_135372_(BY, 0);
        this.f_19804_.m_135372_(BZ, 0);
        this.f_19804_.m_135372_(LX, 0);
        this.f_19804_.m_135372_(LY, 0);
        this.f_19804_.m_135372_(LZ, 0);
    }

    @Override
    public void m_8119_() {
        this.age++;
        Level level = this.m_9236_();
        Entity owner = level.m_6815_(this.owner());
        if (!level.f_46443_ && (!(owner instanceof Player p) || !p.m_6084_() || !holds(p) || this.age > Boarding.LIFE
            || this.m_20280_(p) > Boarding.LINE * Boarding.LINE)) {
            this.m_146870_();
            return;
        }
        if (this.state() == HOOKED) {
            this.hookedTick(level, owner);
            return;
        }
        Vec3 v = this.m_20184_();
        Vec3 from = this.m_20182_();
        Vec3 to = from.m_82520_(v.f_82479_, v.f_82480_, v.f_82481_);
        if (!level.f_46443_) {
            if (this.bites((ServerLevel) level, owner, from, to)) {
                return;
            }
            BlockHitResult hit = level.m_45547_(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
            if (hit.m_6662_() != HitResult.Type.MISS) {
                // only a ship holds it: off anything else it clatters and its rope is drawn back
                Vec3 at = hit.m_82450_();
                boolean water = level.m_6425_(hit.m_82425_()).m_205070_(net.minecraft.tags.FluidTags.f_13131_);
                FleetSounds.at(level, at.f_82479_, at.f_82480_, at.f_82481_, water ? FleetSounds.SPEAR_SPLASH : FleetSounds.SPEAR_BITE,
                    water ? 0.5F : 0.35F, water ? 1.1F : 1.6F);
                this.m_146870_();
                return;
            }
        }
        this.m_6034_(to.f_82479_, to.f_82480_, to.f_82481_);
        this.m_20334_(v.f_82479_ * Boarding.DRAG, v.f_82480_ * Boarding.DRAG - Boarding.GRAVITY, v.f_82481_ * Boarding.DRAG);
        this.orient();
    }

    /** The server: whether its flight from {@code from} to {@code to} meets a ship (not the one its thrower is aboard): it bites. */
    private boolean bites(ServerLevel level, Entity owner, Vec3 from, Vec3 to) {
        FleetShip standing = owner == null ? null : Decks.aboard(owner);
        double[] a = new double[3];
        double[] b = new double[3];
        FleetShip best = null;
        double[] bestAt = null;
        double bestD = Double.MAX_VALUE;
        for (FleetShip ship : Decks.ships(level)) {
            if (ship == standing || !ship.solid()) {
                continue;
            }
            ship.frame.toLocal(from.f_82479_, from.f_82480_, from.f_82481_, a);
            ship.frame.toLocal(to.f_82479_, to.f_82480_, to.f_82481_, b);
            double[] at = Boarding.hit(ship.type, a, b, 0.2);
            if (at != null) {
                double d = Boarding.dist(a, at);
                if (d < bestD) {
                    bestD = d;
                    best = ship;
                    bestAt = at;
                }
            }
        }
        if (best == null) {
            return false;
        }
        double[] land = Boarding.landing(best.type, DeckNav.of(best.type), SOLVER, bestAt);
        this.f(BX, bestAt[0]);
        this.f(BY, bestAt[1]);
        this.f(BZ, bestAt[2]);
        this.f(LX, land[0]);
        this.f(LY, land[1]);
        this.f(LZ, land[2]);
        this.f_19804_.m_135381_(SHIP, best.m_19879_());
        this.f_19804_.m_135381_(STATE, HOOKED);
        this.hookedAt = this.age;
        this.m_20334_(0.0, 0.0, 0.0);
        this.follow(best);
        if (owner != null && owner.m_20159_()) {
            owner.m_8127_(); // out of a boat (or off anything) to be drawn up
        }
        if (owner instanceof Player p) {
            BoardingHookItem.wear(p);
        }
        // its bite is the moment's one sound (THE SOUND RULE)
        FleetSounds.at(level, this.m_20185_(), this.m_20186_(), this.m_20189_(), FleetSounds.SPEAR_BITE, 0.9F,
            0.75F + level.m_213780_().m_188501_() * 0.15F);
        return true;
    }

    /** Biting into her: held where it bit as she moves; let go once its thrower is aboard her, or the pull is long over. */
    private void hookedTick(Level level, Entity owner) {
        FleetShip ship = this.ship();
        if (ship == null || !ship.solid()) {
            if (!level.f_46443_) {
                this.m_146870_();
            }
            return;
        }
        this.follow(ship);
        if (level.f_46443_) {
            return;
        }
        if (this.hookedAt < 0) {
            this.hookedAt = this.age;
        }
        if (owner != null) {
            owner.f_19789_ = 0.0F; // drawn on a rope is no fall
            // 5.8.0: aboard her is standing on her by her word; hanging on this rope near her, they are on her word already
            // (client/fleet/BoardingClient.hanging), and the rope stays till they stand
            if (this.aboardAt < 0 && Decks.state(owner).saidShip == ship.m_19879_() && owner.m_20096_()) {
                this.aboardAt = this.age;
            }
        }
        if (this.aboardAt >= 0 && this.age - this.aboardAt > AFTER || this.age - this.hookedAt > Boarding.PULL_TICKS + SLACK) {
            this.m_146870_();
        }
    }

    /** Caught, it is held at her rail's height (blocks over her deck) whatever height of her side it bit at. */
    static final double RAIL_SIT = 0.55;

    /** Set where it holds on {@code ship} as she is now: where it bit, raised to her rail's height (never drawn in her planking). */
    private void follow(FleetShip ship) {
        double[] w = new double[3];
        double[] bit = this.bit();
        ship.frame.toWorld(bit[0], Math.max(bit[1], ship.type.deckY + RAIL_SIT), bit[2], w);
        this.m_6034_(w[0], w[1], w[2]);
    }

    /** Pointed along its flight (Minecraft's arrows' way). */
    private void orient() {
        Vec3 v = this.m_20184_();
        double across = Math.sqrt(v.f_82479_ * v.f_82479_ + v.f_82481_ * v.f_82481_);
        if (across + Math.abs(v.f_82480_) < 1e-6) {
            return;
        }
        this.m_146922_((float) Math.toDegrees(Math.atan2(v.f_82479_, v.f_82481_)));
        this.m_146926_((float) Math.toDegrees(Math.atan2(v.f_82480_, across)));
    }

    /** Whether {@code player} still holds a boarding hook (in either hand). */
    static boolean holds(Player player) {
        return player.m_21120_(InteractionHand.MAIN_HAND).m_41720_() instanceof BoardingHookItem
            || player.m_21120_(InteractionHand.OFF_HAND).m_41720_() instanceof BoardingHookItem;
    }

    /** The hand {@code player} holds a boarding hook in (the main hand first), or null. */
    static InteractionHand hand(Player player) {
        if (player.m_21120_(InteractionHand.MAIN_HAND).m_41720_() instanceof BoardingHookItem) {
            return InteractionHand.MAIN_HAND;
        }
        return player.m_21120_(InteractionHand.OFF_HAND).m_41720_() instanceof BoardingHookItem ? InteractionHand.OFF_HAND : null;
    }

    @Override
    public Packet<ClientGamePacketListener> m_5654_() {
        return new ClientboundAddEntityPacket(this);
    }

    @Override
    public boolean m_6783_(double distanceSq) {
        return distanceSq < 96.0 * 96.0;
    }

    @Override
    public boolean m_142391_() {
        return false; // never written with its chunk: a hook on its rope is not saved for later
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
        this.m_146870_();
    }
}
