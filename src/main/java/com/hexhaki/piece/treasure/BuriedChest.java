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
package com.hexhaki.piece.treasure;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The chest under a treasure map's X, {@link #DEPTH} blocks under the ground's top (server/TreasureServer puts it there once a player
 * comes near). It holds its fruit (treasure/FruitLedger's key and the token that makes it the world's one), at times a blade of its rank
 * and a Magical Root beside it, and is drawn as fleet/ChestArt in its fruit's rank (oak, copper, sapphire steel, gold, diamond).
 * Dug down to and clicked, its lid swings open (one sound, Minecraft's chest's) and the fruit is its finder's; open a while, it is gone in a
 * puff. It never moves (no gravity, no physics: the ground about it may be dug away), and is no block: nothing but a finder's click takes
 * it. Killed or discarded unopened (a command), its fruit is free again (TreasureServer.gone).
 */
public final class BuriedChest extends Entity {
    /** How deep its foot lies under the ground's top (blocks): three blocks' digging, its lid two under the grass. */
    public static final int DEPTH = 3;
    /** How long its lid takes to swing open, and how long it stays open before it is gone (ticks). */
    public static final int OPENING = 12;
    public static final int STAYS = 100;

    /** Its rank (fleet/ChestArt's: its fruit's), and the tick its lid was opened (its own count; -1 shut). */
    static final EntityDataAccessor<Integer> RANK = SynchedEntityData.m_135353_(BuriedChest.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> OPENED = SynchedEntityData.m_135353_(BuriedChest.class, EntityDataSerializers.f_135028_);

    private String key = "";
    private UUID token;

    public BuriedChest(EntityType<? extends BuriedChest> type, Level level) {
        super(type, level);
        this.f_19794_ = true;
        this.m_20242_(true);
    }

    /** A chest of the fruit {@code key} (its {@code token}) and {@code rank} buried with its foot at (x, y, z) (the server). */
    public static BuriedChest bury(ServerLevel level, String key, UUID token, int rank, double x, double y, double z) {
        BuriedChest chest = com.hexhaki.piece.PieceEntities.BURIED_CHEST.get().m_20615_(level);
        if (chest == null) {
            return null;
        }
        chest.m_6034_(x, y, z);
        chest.m_146922_(level.m_213780_().m_188503_(4) * 90.0F);
        chest.key = key;
        chest.token = token;
        chest.f_19804_.m_135381_(RANK, Math.max(0, Math.min(4, rank)));
        level.m_7967_(chest);
        return chest;
    }

    @Override
    protected void m_8097_() {
        this.f_19804_.m_135372_(RANK, 0);
        this.f_19804_.m_135372_(OPENED, -1);
    }

    public int rank() {
        return this.f_19804_.m_135370_(RANK);
    }

    public String key() {
        return this.key;
    }

    public UUID token() {
        return this.token;
    }

    /** Whether its lid has been opened (its fruit taken). */
    public boolean opened() {
        return this.f_19804_.m_135370_(OPENED) >= 0;
    }

    /** How far its lid is open, 0 shut to 1, at {@code t} of its own ticks. */
    public double open(double t) {
        int at = this.f_19804_.m_135370_(OPENED);
        return at < 0 ? 0.0 : com.hexhaki.piece.fleet.ChestArt.swing((t - at) / OPENING);
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        this.m_20334_(0.0, 0.0, 0.0);
        if (this.m_9236_() instanceof ServerLevel level) {
            int at = this.f_19804_.m_135370_(OPENED);
            if (at >= 0 && this.f_19797_ - at > STAYS) {
                level.m_8767_(net.minecraft.core.particles.ParticleTypes.f_123759_, this.m_20185_(), this.m_20186_() + 0.5, this.m_20189_(), 14,
                    0.3, 0.25, 0.3, 0.02);
                this.m_146870_();
            }
        }
    }

    /** A click: its lid opens and its fruit is its finder's (the world's one), into their pack or at their feet. */
    @Override
    public InteractionResult m_6096_(Player player, InteractionHand hand) {
        if (this.m_9236_().f_46443_) {
            return InteractionResult.m_19078_(true);
        }
        if (this.m_213877_() || this.opened() || !(player instanceof ServerPlayer finder) || !(this.m_9236_() instanceof ServerLevel level)) {
            return InteractionResult.PASS;
        }
        this.f_19804_.m_135381_(OPENED, this.f_19797_);
        // Minecraft's own chest opening, by its name (the moment's one sound: the fruit goes straight into its finder's pack, unheard)
        level.m_6263_(null, this.m_20185_(), this.m_20186_() + 0.5, this.m_20189_(),
            net.minecraft.sounds.SoundEvent.m_262824_(new net.minecraft.resources.ResourceLocation("minecraft", "block.chest.open")),
            SoundSource.BLOCKS, 1.0F, 0.9F + level.m_213780_().m_188501_() * 0.1F);
        com.hexhaki.piece.server.HexServer.hand(finder, com.hexhaki.piece.hexes.HexRules.buried(this.rank(), level.m_213780_()::m_188503_));
        FruitLedger ledger = com.hexhaki.piece.server.TreasureServer.ledger(level);
        ItemStack fruit = this.token != null && ledger.dug(this.key, this.token)
            ? com.hexhaki.piece.server.TreasureServer.fruit(this.key, this.token) : ItemStack.f_41583_;
        if (fruit.m_41619_()) {
            return InteractionResult.m_19078_(false);
        }
        Component name = fruit.m_41786_();
        if (!finder.m_150109_().m_36054_(fruit)) {
            finder.m_36176_(fruit, false);
        }
        // now and then a blade of the chest's rank lies beside the fruit, and seldom a Magical Root
        com.hexhaki.piece.sword.Katana blade = TreasureBlades.draw(TreasureBlades.BURIED, this.rank(), level.m_213780_()::m_188503_);
        if (blade != null) {
            beside(finder, new ItemStack(com.hexhaki.piece.PieceItems.KATANAS.get(blade).get(), 1));
        }
        if (TreasureRules.root(TreasureRules.rootBuried(this.rank()), level.m_213780_()::m_188503_)) {
            beside(finder, new ItemStack(com.hexhaki.piece.PieceItems.MAGICAL_ROOT.get(), 1));
        }
        for (com.hexhaki.piece.jewel.Jewel jewel : com.hexhaki.piece.jewel.JewelLoot.of(this.rank(), level.m_213780_()::m_188503_)) {
            beside(finder, new ItemStack(com.hexhaki.piece.PieceItems.JEWELS.get(jewel).get(), 1));
        }
        com.hexhaki.piece.gun.Gun gun = com.hexhaki.piece.gun.GunLoot.found(this.rank(), level.m_213780_()::m_188503_);
        if (gun != null) {
            beside(finder, new ItemStack(com.hexhaki.piece.PieceItems.GUNS.get(gun).get(), 1));
            beside(finder, new ItemStack(com.hexhaki.piece.PieceItems.BULLET.get(), com.hexhaki.piece.gun.GunLoot.bullets(level.m_213780_()::m_188503_)));
        }
        String rank = com.hexhaki.piece.FruitRanks.Rank.values()[this.rank()].line();
        com.hexhaki.piece.server.Say.to(finder, com.hexhaki.piece.server.Say.Look.TREASURE, name.getString(), rank + "\u00a77, the only one in the world. Kept uneaten for "
            + FruitLedger.KEPT / 72_000 + " hours of play, it may be found by somebody else");
        com.hexhaki.piece.server.ProgressServer.treasure(finder); // XP for a treasure found
        com.hexhaki.piece.server.WorldEvents.dug(finder, this.token); // the expedition's fruit
        return InteractionResult.m_19078_(false);
    }

    /** {@code stack} found beside the fruit: into {@code finder}'s pack or at their feet, and told to them alone. */
    private static void beside(ServerPlayer finder, ItemStack stack) {
        Component found = stack.m_41786_();
        if (!finder.m_150109_().m_36054_(stack)) {
            finder.m_36176_(stack, false);
        }
        com.hexhaki.piece.server.Say.to(finder, com.hexhaki.piece.server.Say.Look.TREASURE, found.getString(), "it lay beside the fruit");
    }

    @Override
    public boolean m_6087_() {
        return !this.m_213877_() && !this.opened();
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
        return distanceSq < 64.0 * 64.0;
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
        tag.m_128359_("treasure_fruit", this.key);
        if (this.token != null) {
            tag.m_128362_("treasure_token", this.token);
        }
        tag.m_128405_("treasure_rank", this.rank());
        tag.m_128379_("treasure_opened", this.opened());
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
        this.key = tag.m_128461_("treasure_fruit");
        this.token = tag.m_128403_("treasure_token") ? tag.m_128342_("treasure_token") : null;
        this.f_19804_.m_135381_(RANK, Math.max(0, Math.min(4, tag.m_128451_("treasure_rank"))));
        if (tag.m_128471_("treasure_opened")) {
            this.f_19804_.m_135381_(OPENED, 0); // saved open: gone at once (its fruit was taken)
            this.f_19797_ = STAYS + 1;
        }
    }
}
