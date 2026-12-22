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
package com.hexhaki.piece.soru;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 5.3.7: a Block Homie (the owner's spec: "The targeted Minecraft block temporarily transforms into a living Block Homie ... Follow their
 * owner. Attack nearby hostile entities ... Remain alive for exactly 60 seconds. Upon expiration or death, return to their original block
 * form, or drop the original block if placement is obstructed. Prevent block duplication"). The block it was is its body: every client
 * knows it ({@link #state}, synced by its id) and draws it (client/soru/BlockHomieRenderer); it walks the world by the game's own
 * pathfinding, its mind is server/BlockHomieServer.tick. It holds its block from the moment the block leaves the world until it gives it
 * back once ({@link #finish}): put back where it stands or dropped as its item, never both, never twice. Saved with the world (a chunk
 * unloaded with it in), it keeps its block, its owner and its age; found again without its owner (a logout, a reload, another dimension),
 * it turns back at once.
 */
public class BlockHomie extends PathfinderMob {
    /** When it looks for its way again. */
    private final com.hexhaki.piece.npc.PathPace pace = new com.hexhaki.piece.npc.PathPace();

    public com.hexhaki.piece.npc.PathPace pace() {
        return this.pace;
    }

    /** Its block (Block.getId), when it was born (the server's game time, mod 2^30), and its last punch's start and fist (0 right, 1 left). */
    static final EntityDataAccessor<Integer> BLOCK = SynchedEntityData.m_135353_(BlockHomie.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> BORN = SynchedEntityData.m_135353_(BlockHomie.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> PUNCH = SynchedEntityData.m_135353_(BlockHomie.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> FIST = SynchedEntityData.m_135353_(BlockHomie.class, EntityDataSerializers.f_135028_);
    /** The game time's wrap for the synced ticks. */
    public static final int WRAP = 0x3FFFFFFF;

    private UUID owner;
    private long born = Long.MIN_VALUE;
    private boolean given;
    private LivingEntity foe;
    private long nextPunch;
    private long punchAt = Long.MIN_VALUE;
    private long nextWander;
    private int punches;
    private BlockPos cell;
    private float squareYaw;

    public BlockHomie(EntityType<? extends BlockHomie> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, 20.0)
            .m_22268_(Attributes.f_22279_, BlockHomieRules.SPEED)
            .m_22268_(Attributes.f_22277_, 24.0);
    }

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(BLOCK, 0);
        this.f_19804_.m_135372_(BORN, 0);
        this.f_19804_.m_135372_(PUNCH, -1);
        this.f_19804_.m_135372_(FIST, 0);
    }

    @Override
    protected void m_8099_() {
        this.f_21345_.m_25352_(0, new FloatGoal(this));
    }

    /** Brought to life (server side): {@code state} its block, {@code owner} whose it is, born at {@code now}, its health its block's. */
    public void awaken(BlockState state, UUID owner, long now, float health) {
        this.f_19804_.m_135381_(BLOCK, Block.m_49956_(state));
        this.owner = owner;
        this.born(now);
        net.minecraft.world.entity.ai.attributes.AttributeInstance max = this.m_21051_(Attributes.f_22276_);
        if (max != null) {
            max.m_22100_(health);
        }
        this.m_21153_(health);
    }

    void born(long now) {
        this.born = now;
        this.f_19804_.m_135381_(BORN, (int) (now & WRAP));
    }

    /** Its block (air: none yet). */
    public BlockState state() {
        return Block.m_49803_(this.f_19804_.m_135370_(BLOCK));
    }

    /** Whose it is (the server's; null once loaded without one). */
    public UUID owner() {
        return this.owner;
    }

    /** When it was born (the server's game time). */
    public long born() {
        return this.born;
    }

    /** Its age at game time {@code now}, as every client works it out from the synced birth (never negative). */
    public double age(long now, float partial) {
        long d = ((now & WRAP) - this.f_19804_.m_135370_(BORN)) & WRAP;
        return d + partial;
    }

    /** Ticks into its last punch at game time {@code now} (negative: none lately), and whether it was its left fist. */
    public double punch(long now, float partial) {
        int at = this.f_19804_.m_135370_(PUNCH);
        if (at < 0) {
            return -1.0;
        }
        long d = ((now & WRAP) - at) & WRAP;
        return d > 200 ? -1.0 : d + partial;
    }

    public boolean leftFist() {
        return this.f_19804_.m_135370_(FIST) != 0;
    }

    /** A punch begins now (every client poses it, the fists by turns); its fist lands {@link BlockHomieRules#PUNCH_HIT} ticks on. */
    public void punchNow(long now) {
        this.f_19804_.m_135381_(FIST, this.punches++ % 2);
        this.f_19804_.m_135381_(PUNCH, (int) (now & WRAP));
        this.punchAt = now;
        this.nextPunch = now + BlockHomieRules.PUNCH_EVERY;
    }

    public long punchAt() {
        return this.punchAt;
    }

    public long nextPunch() {
        return this.nextPunch;
    }

    public LivingEntity foe() {
        return this.foe;
    }

    public void foe(LivingEntity foe) {
        this.foe = foe;
    }

    public long nextWander() {
        return this.nextWander;
    }

    public void nextWander(long at) {
        this.nextWander = at;
    }

    /** The cell it settles into at its end (null: not chosen yet, or nowhere: it will drop as its item), and the yaw it squares to. */
    public BlockPos cell() {
        return this.cell;
    }

    public void cell(BlockPos cell, float yaw) {
        this.cell = cell;
        this.squareYaw = yaw;
    }

    public float squareYaw() {
        return this.squareYaw;
    }

    /** Whether it has given its block back (true once; then it is gone). */
    public boolean given() {
        return this.given;
    }

    /** Marks its block given back; false if it already was (it is given once, never twice). */
    public boolean give() {
        if (this.given) {
            return false;
        }
        this.given = true;
        return true;
    }

    @Override
    protected void m_8024_() {
        if (this.m_9236_() instanceof ServerLevel level) {
            com.hexhaki.piece.server.BlockHomieServer.tick(this, level);
        }
    }

    /** Its owner's blows (and their moves) pass through it; whoever else strikes it is fought. */
    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        if (this.m_9236_() instanceof ServerLevel && this.owner != null
            && (source.m_7639_() instanceof net.minecraft.world.entity.player.Player p && this.owner.equals(p.m_20148_())
            || source.m_7640_() instanceof net.minecraft.world.entity.player.Player d && this.owner.equals(d.m_20148_()))) {
            return false;
        }
        boolean hurt = super.m_6469_(source, amount);
        if (hurt && this.m_9236_() instanceof ServerLevel && source.m_7639_() instanceof LivingEntity attacker && attacker != this
            && !(attacker instanceof BlockHomie)) {
            this.foe = attacker;
        }
        return hurt;
    }

    /** Dead: it turns back into its block (or drops it) at once, no fall, no loot. */
    @Override
    public void m_6667_(DamageSource source) {
        super.m_6667_(source);
        if (this.m_9236_() instanceof ServerLevel level) {
            com.hexhaki.piece.server.BlockHomieServer.finish(this, level);
        }
    }

    /** It never goes for being far from players: it ends with its time or its owner. */
    @Override
    public boolean m_6785_(double distanceSqr) {
        return false;
    }

    // ------------------------------------------------------------------------------------------------------ its block's own sounds

    SoundType sounds() {
        BlockState state = this.state();
        return state.m_60795_() ? SoundType.f_56736_ : state.m_60827_();
    }

    @Override
    protected SoundEvent m_7975_(DamageSource source) {
        return this.sounds().m_56778_();
    }

    @Override
    protected SoundEvent m_5592_() {
        return this.sounds().m_56775_();
    }

    @Override
    protected void m_7355_(BlockPos pos, BlockState under) {
        SoundType own = this.sounds();
        this.m_5496_(own.m_56776_(), own.m_56773_() * 0.18F, own.m_56774_() * 1.15F);
    }

    // ------------------------------------------------------------------------------------------------------ saved with the world

    @Override
    public void m_7380_(CompoundTag tag) {
        super.m_7380_(tag);
        tag.m_128365_("HomieBlock", NbtUtils.m_129202_(this.state()));
        if (this.owner != null) {
            tag.m_128362_("HomieOwner", this.owner);
        }
        long now = this.m_9236_().m_46467_();
        tag.m_128356_("HomieAge", this.born == Long.MIN_VALUE ? 0L : Math.max(0L, now - this.born));
        tag.m_128379_("HomieGiven", this.given);
    }

    @Override
    public void m_7378_(CompoundTag tag) {
        super.m_7378_(tag);
        if (tag.m_128441_("HomieBlock")) {
            BlockState state = NbtUtils.m_247651_(this.m_9236_().m_246945_(Registries.f_256747_), tag.m_128469_("HomieBlock"));
            this.f_19804_.m_135381_(BLOCK, Block.m_49956_(state));
        }
        this.owner = tag.m_128403_("HomieOwner") ? tag.m_128342_("HomieOwner") : null;
        this.born(this.m_9236_().m_46467_() - Math.max(0L, tag.m_128454_("HomieAge")));
        this.given = tag.m_128471_("HomieGiven");
    }
}
