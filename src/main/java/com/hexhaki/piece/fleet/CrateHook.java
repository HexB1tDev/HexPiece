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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 5.4.3 (item 8): the crate spear thrown on its line (fleet/CrateSpearItem), like a fishing rod's float. It flies, falling as it goes; it
 * bites into a floating chest it strikes (fleet/FloatingCrate) and rides it; landing in the sea it floats there and bites into any chest
 * within {@link #SNAG} of it (cast beside one, as at a fish); landing on land it sticks there. Its line parts (it is gone) when its thrower
 * lets go of the spear, goes beyond {@link #LINE} of it, or after {@link #LIFE} ticks. Never saved. Drawn by client/fleet/CrateHookRenderer
 * (the spear, and its line to its thrower's hand).
 */
public class CrateHook extends Entity {
    /** Thrown this fast (blocks a tick), falling this much a tick a tick, with the air's drag. */
    static final double SPEED = 1.45;
    static final double GRAVITY = 0.045;
    static final double DRAG = 0.99;
    /** Its line's length (blocks): beyond it, it parts. */
    public static final double LINE = 36.0;
    /** Afloat, it bites into a chest within this (blocks, either way across). */
    public static final double SNAG = 1.8;
    /** How long it is out before the line parts by itself (ticks). */
    public static final int LIFE = 1200;
    /** Its states: flying, afloat, stuck in the ground, biting into a chest. */
    public static final int FLYING = 0;
    public static final int AFLOAT = 1;
    public static final int STUCK = 2;
    public static final int HOOKED = 3;

    static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.m_135353_(CrateHook.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> CRATE = SynchedEntityData.m_135353_(CrateHook.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> STATE = SynchedEntityData.m_135353_(CrateHook.class, EntityDataSerializers.f_135028_);

    /** The server: each thrower's spear out (one at a time). */
    static final Map<UUID, CrateHook> OUT = com.hexhaki.piece.server.WorldMemory.of(new HashMap<>());

    private int age;

    public CrateHook(EntityType<? extends CrateHook> type, Level level) {
        super(type, level);
    }

    /** The server: {@code player}'s spear out, or null. */
    static CrateHook of(Player player) {
        CrateHook hook = OUT.get(player.m_20148_());
        if (hook != null && (hook.m_213877_() || hook.m_9236_() != player.m_9236_())) {
            // gone (its line parted, its waters unloaded) or left in another world
            OUT.remove(player.m_20148_());
            return null;
        }
        return hook;
    }

    /** The server: {@code player} throws the spear on its line where they look. */
    static void cast(ServerLevel level, Player player) {
        CrateHook hook = com.hexhaki.piece.PieceEntities.FLEET_CRATE_HOOK.get().m_20615_(level);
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
        hook.m_20334_(look.f_82479_ * SPEED, look.f_82480_ * SPEED + 0.08, look.f_82481_ * SPEED);
        hook.orient();
        hook.f_19804_.m_135381_(OWNER, player.m_19879_());
        level.m_7967_(hook);
        OUT.put(player.m_20148_(), hook);
        FleetSounds.at(level, player.m_20185_(), player.m_20186_(), player.m_20189_(), FleetSounds.SPEAR_THROW, 0.6F,
            0.7F + level.m_213780_().m_188501_() * 0.15F);
    }

    /**
     * The server: its thrower's right-click with it out: a chest it bites into is reeled in (the spear wears by one); with none, the
     * spear is drawn back.
     */
    void pull(Player player, ItemStack spear, InteractionHand hand) {
        Entity crate = this.crate();
        Level level = this.m_9236_();
        boolean broke = false;
        if (crate instanceof FloatingCrate chest && !chest.m_213877_() && chest.lets(player)) {
            if (chest.reeling()) {
                return; // already coming in
            }
            chest.reelTo(player);
            broke = CrateSpearItem.wear(spear, player, hand);
        } else {
            this.m_146870_();
        }
        if (!broke) {
            // one sound a moment (THE SOUND RULE): a spear that breaks on its last chest has Minecraft's breaking for its sound
            FleetSounds.at(level, player.m_20185_(), player.m_20186_(), player.m_20189_(), FleetSounds.SPEAR_REEL, 0.8F,
                0.9F + level.m_213780_().m_188501_() * 0.2F);
        }
    }

    /** Its state (both sides). */
    public int state() {
        return this.f_19804_.m_135370_(STATE);
    }

    /** Its thrower's entity id. */
    public int owner() {
        return this.f_19804_.m_135370_(OWNER);
    }

    /** The chest it bites into, or null. */
    public Entity crate() {
        int id = this.f_19804_.m_135370_(CRATE);
        return id < 0 ? null : this.m_9236_().m_6815_(id);
    }

    @Override
    protected void m_8097_() {
        this.f_19804_.m_135372_(OWNER, -1);
        this.f_19804_.m_135372_(CRATE, -1);
        this.f_19804_.m_135372_(STATE, FLYING);
    }

    @Override
    public void m_8119_() {
        this.age++;
        Level level = this.m_9236_();
        Entity owner = level.m_6815_(this.owner());
        if (!level.f_46443_) {
            if (!(owner instanceof Player p) || !p.m_6084_() || !holds(p) || this.age > LIFE
                || this.m_20280_(p) > LINE * LINE) {
                this.m_146870_();
                return;
            }
        }
        int state = this.state();
        if (state == HOOKED) {
            Entity crate = this.crate();
            if (crate == null || crate.m_213877_()) {
                if (!level.f_46443_) {
                    this.m_146870_();
                }
                return;
            }
            this.m_6034_(crate.m_20185_(), crate.m_20186_() + 0.72, crate.m_20189_());
            return;
        }
        if (state == AFLOAT) {
            if (!level.f_46443_ && this.age % 4 == 0) {
                FloatingCrate near = this.nearest((ServerLevel) level, this.m_20182_(), SNAG);
                if (near != null) {
                    this.bite(near);
                }
            }
            return;
        }
        if (state == STUCK) {
            return;
        }
        Vec3 v = this.m_20184_();
        Vec3 from = this.m_20182_();
        Vec3 to = from.m_82520_(v.f_82479_, v.f_82480_, v.f_82481_);
        if (!level.f_46443_) {
            FloatingCrate struck = this.along((ServerLevel) level, from, to);
            if (struck != null) {
                this.bite(struck);
                return;
            }
            BlockHitResult hit = level.m_45547_(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
            if (hit.m_6662_() != HitResult.Type.MISS) {
                Vec3 at = hit.m_82450_();
                this.m_6034_(at.f_82479_, at.f_82480_, at.f_82481_);
                this.m_20334_(0.0, 0.0, 0.0);
                if (level.m_6425_(hit.m_82425_()).m_205070_(net.minecraft.tags.FluidTags.f_13131_)) {
                    this.m_146926_(-8.0F);
                    this.f_19804_.m_135381_(STATE, AFLOAT);
                    ((ServerLevel) level).m_8767_(net.minecraft.core.particles.ParticleTypes.f_123769_, at.f_82479_, at.f_82480_ + 0.1,
                        at.f_82481_, 12, 0.2, 0.1, 0.2, 0.05);
                    FloatingCrate near = this.nearest((ServerLevel) level, at, SNAG);
                    if (near != null) {
                        this.bite(near); // its bite is the moment's one sound (THE SOUND RULE): no splash under it
                    } else {
                        FleetSounds.at(level, at.f_82479_, at.f_82480_, at.f_82481_, FleetSounds.SPEAR_SPLASH, 0.7F,
                            0.9F + level.m_213780_().m_188501_() * 0.2F);
                    }
                } else {
                    this.f_19804_.m_135381_(STATE, STUCK);
                }
                return;
            }
        }
        this.m_6034_(to.f_82479_, to.f_82480_, to.f_82481_);
        this.m_20334_(v.f_82479_ * DRAG, v.f_82480_ * DRAG - GRAVITY, v.f_82481_ * DRAG);
        this.orient();
    }

    /** Pointed along its flight (Minecraft's arrows' way: yaw from the flight across, pitch from its rise). */
    private void orient() {
        Vec3 v = this.m_20184_();
        double across = Math.sqrt(v.f_82479_ * v.f_82479_ + v.f_82481_ * v.f_82481_);
        if (across + Math.abs(v.f_82480_) < 1e-6) {
            return;
        }
        this.m_146922_((float) Math.toDegrees(Math.atan2(v.f_82479_, v.f_82481_)));
        this.m_146926_((float) Math.toDegrees(Math.atan2(v.f_82480_, across)));
    }

    /** It bites into {@code crate} (the server). */
    private void bite(FloatingCrate crate) {
        this.f_19804_.m_135381_(CRATE, crate.m_19879_());
        this.f_19804_.m_135381_(STATE, HOOKED);
        this.m_20334_(0.0, 0.0, 0.0);
        this.m_146926_(-55.0F);
        this.m_6034_(crate.m_20185_(), crate.m_20186_() + 0.72, crate.m_20189_());
        FleetSounds.at(this.m_9236_(), crate.m_20185_(), crate.m_20186_(), crate.m_20189_(), FleetSounds.SPEAR_BITE, 0.9F,
            0.9F + this.m_9236_().m_213780_().m_188501_() * 0.2F);
    }

    /** The first floating chest its flight from {@code from} to {@code to} strikes, or null. */
    private FloatingCrate along(ServerLevel level, Vec3 from, Vec3 to) {
        AABB sweep = new AABB(Math.min(from.f_82479_, to.f_82479_), Math.min(from.f_82480_, to.f_82480_), Math.min(from.f_82481_, to.f_82481_),
            Math.max(from.f_82479_, to.f_82479_), Math.max(from.f_82480_, to.f_82480_), Math.max(from.f_82481_, to.f_82481_)).m_82400_(0.5);
        FloatingCrate best = null;
        double bestD = Double.MAX_VALUE;
        for (Entity e : level.m_45933_(this, sweep)) {
            if (!(e instanceof FloatingCrate crate) || crate.m_213877_() || crate.reeling() || !crate.lets(level.m_6815_(this.owner()))) {
                continue;
            }
            java.util.Optional<Vec3> at = crate.m_20191_().m_82400_(0.35).m_82371_(from, to);
            if (at.isPresent() && at.get().m_82557_(from) < bestD) {
                bestD = at.get().m_82557_(from);
                best = crate;
            }
        }
        return best;
    }

    /** The nearest floating chest within {@code reach} of {@code at}, or null. */
    private FloatingCrate nearest(ServerLevel level, Vec3 at, double reach) {
        FloatingCrate best = null;
        double bestD = reach * reach;
        for (Entity e : level.m_45933_(this, new AABB(at.f_82479_ - reach, at.f_82480_ - reach, at.f_82481_ - reach, at.f_82479_ + reach, at.f_82480_ + reach,
            at.f_82481_ + reach))) {
            if (!(e instanceof FloatingCrate crate) || crate.m_213877_() || crate.reeling() || !crate.lets(level.m_6815_(this.owner()))) {
                continue;
            }
            double d = crate.m_20182_().m_82557_(at);
            if (d <= bestD) {
                bestD = d;
                best = crate;
            }
        }
        return best;
    }

    /** Whether {@code player} still holds a crate spear (in either hand). */
    static boolean holds(Player player) {
        return player.m_21120_(InteractionHand.MAIN_HAND).m_41720_() instanceof CrateSpearItem
            || player.m_21120_(InteractionHand.OFF_HAND).m_41720_() instanceof CrateSpearItem;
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
        return false; // never written with its chunk: a spear on its line is not saved for later
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
        this.m_146870_(); // a spear on its line is never saved for later
    }
}
