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
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A chest of provisions loose in the world: thrown out of a sunk ship (fleet/CrateLoot, the bigger she was the better), dropped by a
 * fallen boss or a sea event. Afloat, it rides the sea a third under, drifts slowly with the wind and the current and rocks on the swell;
 * on the ground it lies still. It bumps against hulls and shores, and whoever has not claimed it within {@link #LIFE} ticks has lost it:
 * it is gone, and what it held with it. The time it has left floats over it as a countdown (ChestArt.countdown, sent a second at a time).
 * <p>A crate spear (fleet/CrateSpearItem) hooks it from afar and reels it in, or spears it within reach. A click with anything else
 * within reach pulls it in the same way, as the spear's line does. Either way it comes into its taker's hand when that hand is empty,
 * otherwise into the inventory, as a chest that opens only from the hand (fleet/ShipCrateItem), never where it lies. Drawn by
 * client/fleet/CrateRenderer (fleet/ChestArt in its rank's colours, the countdown over it as Minecraft's name tags are drawn).
 */
public class FloatingCrate extends Entity {
    /** How long it lies unclaimed before it is gone (ticks: five minutes). */
    public static final int LIFE = 6000;
    /** How deep it rides (blocks under the surface, of its 0.875) and how hard the sea lifts it, how fast it drifts (blocks a tick). */
    static final double FLOAT_DEPTH = 0.32;
    static final double BUOY = 0.07;
    static final double DRIFT = 0.012;
    /** Reeled in: how fast it comes (blocks a tick), how near its taker it is caught, and the longest a reel takes (ticks). */
    public static final double REEL_SPEED = 0.7;
    public static final double CATCH = 1.6;
    public static final int REEL_MOST = 80;

    /** The one reeling it in (an entity id), or -1. */
    static final EntityDataAccessor<Integer> REEL = SynchedEntityData.m_135353_(FloatingCrate.class, EntityDataSerializers.f_135028_);
    /** Its rank (fleet/ChestArt's: what it holds, how it looks). */
    static final EntityDataAccessor<Integer> RANK = SynchedEntityData.m_135353_(FloatingCrate.class, EntityDataSerializers.f_135028_);
    /** The ticks it has left unclaimed, as the server counts them (sent each whole second). */
    static final EntityDataAccessor<Integer> LEFT = SynchedEntityData.m_135353_(FloatingCrate.class, EntityDataSerializers.f_135028_);
    /** The name of the one player it is for ("": whoever takes it). */
    static final EntityDataAccessor<String> FOR = SynchedEntityData.m_135353_(FloatingCrate.class, EntityDataSerializers.f_135030_);
    /** How long a chest that is one player's lies there (ticks: a quarter of an hour). */
    public static final int KEPT = 18_000;
    /** Whose it is: nobody else can take it (null: anyone's). */
    private java.util.UUID whose;

    /** Its provisions (the chest's BlockEntityTag: "Items", each with its "Slot"). */
    private CompoundTag loot = new CompoundTag();
    private int life;
    private int reeled;
    private double driftX;
    private double driftZ;
    /** How afloat it is (0 on the ground or in the air, 1 riding the sea; both sides, eased) and the tick before's: its rocking's share. */
    public float sway;
    private boolean fetched;
    public float swayO;
    private boolean swaySet;

    public FloatingCrate(EntityType<? extends FloatingCrate> type, Level level) {
        super(type, level);
    }

    /** A crate of {@code stacks} of {@code rank} (fleet/ChestArt's) thrown up at a point (the server): out of a sinking ship, with a velocity. */
    public static FloatingCrate throwUp(ServerLevel level, double x, double y, double z, double vx, double vy, double vz,
                                        List<ItemStack> stacks, int rank) {
        FloatingCrate crate = com.hexhaki.piece.PieceEntities.FLEET_CRATE.get().m_20615_(level);
        if (crate == null) {
            return null;
        }
        crate.m_6034_(x, y, z);
        crate.m_20334_(vx, vy, vz);
        crate.m_146922_(level.m_213780_().m_188501_() * 360.0F);
        double a = level.m_213780_().m_188500_() * Math.PI * 2.0;
        crate.driftX = Math.cos(a) * DRIFT;
        crate.driftZ = Math.sin(a) * DRIFT;
        crate.loot = ShipCrateItem.contents(stacks);
        crate.f_19804_.m_135381_(RANK, ShipCrateItem.clampRank(rank));
        crate.m_20225_(true); // its splash is quiet: the ship going down is the moment's sound (THE SOUND RULE)
        level.m_7967_(crate);
        return crate;
    }

    /** A share in a great foe's fall: a chest only {@code whose} can take, thrown out to the side the {@code k}th of {@code of} falls on. */
    public static FloatingCrate share(ServerLevel level, double x, double y, double z, int k, int of, List<ItemStack> stacks, int rank, java.util.UUID whose, String name) {
        double a = Math.PI * 2.0 * k / Math.max(1, of);
        double out = of > 1 ? 0.16 : 0.0;
        FloatingCrate crate = throwUp(level, x, y, z, Math.cos(a) * out, 0.35, Math.sin(a) * out, stacks, rank);
        if (crate != null) {
            crate.whose = whose;
            crate.f_19804_.m_135381_(FOR, name);
            crate.f_19804_.m_135381_(LEFT, KEPT);
        }
        return crate;
    }

    /** Whether {@code who} may take it (the server). */
    public boolean lets(Entity who) {
        return this.whose == null || who != null && this.whose.equals(who.m_20148_());
    }

    /** The name of the one it is for, "" for anyone's (both sides). */
    public String keeper() {
        return this.f_19804_.m_135370_(FOR);
    }

    private int most() {
        return this.whose == null ? LIFE : KEPT;
    }

    /** CrateLoot's draws ({@code {item id, count}}) as stacks; an item not in the game is left out. */
    public static List<ItemStack> stacks(List<String[]> drawn) {
        List<ItemStack> out = new ArrayList<>();
        for (String[] one : drawn) {
            net.minecraft.world.item.Item item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(
                new net.minecraft.resources.ResourceLocation(one[0]));
            int count = Integer.parseInt(one[1]);
            if (item != null && count > 0) {
                out.add(com.hexhaki.piece.hexes.HexItem.stack(item, count));
            }
        }
        return out;
    }

    @Override
    protected void m_8097_() {
        this.f_19804_.m_135372_(REEL, -1);
        this.f_19804_.m_135372_(RANK, ChestArt.COMMON);
        this.f_19804_.m_135372_(LEFT, LIFE);
        this.f_19804_.m_135372_(FOR, "");
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        Level level = this.m_9236_();
        int reeler = this.f_19804_.m_135370_(REEL);
        if (reeler >= 0) {
            this.reel(level, level.m_6815_(reeler));
            return;
        }
        if (!level.f_46443_ && ++this.life > this.most()) {
            // unclaimed: gone, and what it held with it (a treasure map with it frees its fruit)
            if (level instanceof ServerLevel server) {
                for (ItemStack stack : this.provisions()) {
                    com.hexhaki.piece.server.TreasureServer.lost(server, stack);
                }
                server.m_8767_(net.minecraft.core.particles.ParticleTypes.f_123759_, this.m_20185_(), this.m_20186_() + 0.45,
                    this.m_20189_(), 12, 0.3, 0.25, 0.3, 0.02);
            }
            this.m_146870_();
            return;
        }
        if (!level.f_46443_ && (this.most() - this.life) % 20 == 0) {
            this.f_19804_.m_135381_(LEFT, this.most() - this.life); // the countdown over it, a second at a time
        }
        Vec3 v = this.m_20184_();
        double vx = v.f_82479_;
        double vy = v.f_82480_;
        double vz = v.f_82481_;
        double wet = this.m_204036_(net.minecraft.tags.FluidTags.f_13131_);
        this.sway(wet > 0.0);
        if (wet > 0.0) {
            // afloat: the sea lifts it till it rides a third under, and it drifts
            vy = (vy + (Math.min(wet, 0.875) - FLOAT_DEPTH) * BUOY) * 0.78;
            vx = vx * 0.9 + this.driftX * 0.1;
            vz = vz * 0.9 + this.driftZ * 0.1;
        } else {
            vy -= 0.04;
            double drag = this.m_20096_() ? 0.6 : 0.98;
            vx *= drag;
            vy *= 0.98;
            vz *= drag;
        }
        this.m_20334_(vx, vy, vz);
        this.m_6478_(MoverType.SELF, this.m_20184_());
    }

    /**
     * Its rocking's share eased toward {@code afloat}'s (ChestArt.sway; both sides). Its first tick takes it at once, so a chest first seen
     * afloat or ashore is never seen easing into it.
     */
    void sway(boolean afloat) {
        if (!this.swaySet) {
            this.swaySet = true;
            this.sway = afloat ? 1.0F : 0.0F;
        }
        this.swayO = this.sway;
        this.sway = ChestArt.sway(this.sway, afloat);
    }

    /** Reeled toward {@code by} (both sides: the client follows it the same way): caught at {@link #CATCH} (the server). */
    private void reel(Level level, Entity by) {
        if (!(by instanceof Player taker) || !taker.m_6084_()) {
            if (!level.f_46443_) {
                this.f_19804_.m_135381_(REEL, -1); // its taker is gone: back to the sea
            }
            return;
        }
        double tx = taker.m_20185_() - this.m_20185_();
        double ty = taker.m_20186_() + 0.6 - this.m_20186_();
        double tz = taker.m_20189_() - this.m_20189_();
        double d = Math.sqrt(tx * tx + ty * ty + tz * tz);
        this.reeled++;
        if (!level.f_46443_ && (d < CATCH || this.reeled > REEL_MOST)) {
            this.caught(taker, false);
            return;
        }
        double step = Math.min(REEL_SPEED, d) / Math.max(1e-6, d);
        // a little lift while it is far, so it comes up out of the sea and over a rail rather than through it
        double lift = d > 3.0 ? 0.08 : 0.0;
        this.m_20334_(tx * step, ty * step + lift, tz * step);
        this.m_6034_(this.m_20185_() + tx * step, this.m_20186_() + ty * step + lift, this.m_20189_() + tz * step);
    }

    /**
     * Into {@code taker}'s hand if it is empty, otherwise the inventory (or at their feet if it is full), as a chest of its provisions to
     * be opened from the hand; {@code quiet}: no sound of its own (the spear broke on it: Minecraft's breaking is the moment's one sound).
     */
    void caught(Player taker, boolean quiet) {
        if (taker instanceof net.minecraft.server.level.ServerPlayer player) {
            com.hexhaki.piece.server.Quests.post(player, com.hexhaki.piece.quest.Deed.CRATE, "", 1); // the crate deed's quests
        }
        ItemStack chest = ShipCrateItem.stack(this.loot, this.rank());
        if (!chest.m_41619_()) {
            if (!this.fetched && taker.m_21205_().m_41619_()) {
                taker.m_21008_(InteractionHand.MAIN_HAND, chest);
            } else if (!taker.m_150109_().m_36054_(chest)) {
                taker.m_36176_(chest, false);
            }
        }
        if (!quiet) {
            FleetSounds.at(this.m_9236_(), taker.m_20185_(), taker.m_20186_(), taker.m_20189_(), FleetSounds.CRATE_CATCH, 0.8F,
                0.9F + this.m_9236_().m_213780_().m_188501_() * 0.2F);
        }
        this.m_146870_();
    }

    /** The server: reeled in by {@code taker} from now on. */
    public void reelTo(Player taker) {
        if (!this.lets(taker)) {
            return;
        }
        this.reeled = 0;
        this.f_19804_.m_135381_(REEL, taker.m_19879_());
    }

    /** The server: brought to {@code taker} by what they wear and not by their own hand, so into the pack and never into that hand. */
    public void fetched(Player taker) {
        this.fetched = true;
        this.reelTo(taker);
    }

    /** Whether it is being reeled in. */
    public boolean reeling() {
        return this.f_19804_.m_135370_(REEL) >= 0;
    }

    /** The ticks it has left unclaimed (both sides: the server's count, a whole second at a time). */
    public int left() {
        return this.f_19804_.m_135370_(LEFT);
    }

    /** Its rank (fleet/ChestArt's). */
    public int rank() {
        return this.f_19804_.m_135370_(RANK);
    }

    /** Its provisions as stacks (a copy). */
    public List<ItemStack> provisions() {
        List<ItemStack> out = new ArrayList<>();
        ListTag items = this.loot.m_128437_("Items", 10);
        for (int i = 0; i < items.size(); i++) {
            out.add(ItemStack.m_41712_(items.m_128728_(i)));
        }
        return out;
    }

    /**
     * A click on it: with a crate spear in hand, within reach, it is speared and caught at once (the spear wears a little); with anything
     * else it is pulled in as the spear's line pulls it, into the hand when that hand is empty. It never opens where it lies.
     */
    @Override
    public InteractionResult m_6096_(Player player, InteractionHand hand) {
        ItemStack held = player.m_21120_(hand);
        if (this.m_9236_().f_46443_) {
            return InteractionResult.m_19078_(true);
        }
        if (this.m_213877_() || this.reeling()) {
            return InteractionResult.PASS;
        }
        if (!this.lets(player)) {
            if (player instanceof net.minecraft.server.level.ServerPlayer p) {
                com.hexhaki.piece.server.Say.hint(p, com.hexhaki.piece.server.Say.Look.TREASURE, "This chest is " + this.keeper() + "'s.");
            }
            return InteractionResult.m_19078_(false);
        }
        this.fetched = false;
        if (held.m_41720_() instanceof CrateSpearItem) {
            this.caught(player, CrateSpearItem.wear(held, player, hand));
            return InteractionResult.m_19078_(false);
        }
        this.reelTo(player);
        return InteractionResult.m_19078_(false);
    }

    @Override
    public boolean m_6087_() {
        return !this.m_213877_();
    }

    @Override
    public boolean m_6097_() {
        return false;
    }

    @Override
    public boolean m_6094_() {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> m_5654_() {
        return new ClientboundAddEntityPacket(this);
    }

    @Override
    public boolean m_6783_(double distanceSq) {
        return distanceSq < 128.0 * 128.0;
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
        tag.m_128365_("fleet_loot", this.loot.m_6426_());
        tag.m_128405_("fleet_life", this.life);
        tag.m_128405_("fleet_rank", this.rank());
        tag.m_128347_("fleet_drift_x", this.driftX);
        tag.m_128347_("fleet_drift_z", this.driftZ);
        if (this.whose != null) {
            tag.m_128359_("fleet_whose", this.whose.toString());
            tag.m_128359_("fleet_for", this.keeper());
        }
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
        this.loot = tag.m_128469_("fleet_loot");
        this.life = tag.m_128451_("fleet_life");
        this.whose = com.hexhaki.piece.server.WorldEvents.uuid(tag.m_128461_("fleet_whose"));
        this.f_19804_.m_135381_(FOR, tag.m_128461_("fleet_for"));
        this.f_19804_.m_135381_(LEFT, Math.max(0, this.most() - this.life));
        this.f_19804_.m_135381_(RANK, ShipCrateItem.clampRank(tag.m_128451_("fleet_rank")));
        this.driftX = tag.m_128459_("fleet_drift_x");
        this.driftZ = tag.m_128459_("fleet_drift_z");
    }
}
