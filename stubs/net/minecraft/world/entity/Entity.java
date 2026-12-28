// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.entity;

public abstract class Entity {
    /** entityData (1.3.27) */ protected final net.minecraft.network.syncher.SynchedEntityData f_19804_ = null;
    /** getEntityData (6.8.1) */ public net.minecraft.network.syncher.SynchedEntityData m_20088_() { throw new UnsupportedOperationException(); }
    /** defineSynchedData (1.3.27) */ protected void m_8097_() { throw new UnsupportedOperationException(); }
    /** xo, zo (the position a tick ago; 1.2.2) */ public double f_19854_;
    public double f_19856_;
    /** yo (2.1.3) */ public double f_19855_;
    /** spawnAtLocation(stack) (7.0.2) */ public net.minecraft.world.entity.item.ItemEntity m_19983_(net.minecraft.world.item.ItemStack stack) { throw new UnsupportedOperationException(); }
    /** setCustomName (7.0.2) */ public void m_6593_(net.minecraft.network.chat.Component name) { throw new UnsupportedOperationException(); }
    /** setCustomNameVisible */ public void m_20340_(boolean visible) { throw new UnsupportedOperationException(); }
    /** moveTo(x, y, z, yaw, pitch) (7.0.2) */ public void m_7678_(double x, double y, double z, float yaw, float pitch) { throw new UnsupportedOperationException(); }
    /** getPersistentData (Forge's IForgeEntity, 7.0.2) */ public net.minecraft.nbt.CompoundTag getPersistentData() { throw new UnsupportedOperationException(); }
    /** getType */ public EntityType<?> m_6095_() { throw new UnsupportedOperationException(); }
    /** invulnerableTime */ public int f_19802_;
    /** setSecondsOnFire */ public void m_20254_(int seconds) { throw new UnsupportedOperationException(); }
    /** hurtMarked */ public boolean f_19864_;
    /** hasImpulse */ public boolean f_19812_;
    /** noCulling (4.2.4) */ public boolean f_19811_;
    /** hasPermissions(level) (4.2.5: only an operator feeds the Love Kibble) */ public boolean m_20310_(int level) { throw new UnsupportedOperationException(); }
    /** moveDist */ public float f_19788_;
    /** fallDistance */ public float f_19789_;
    /** 1.3.39: noPhysics */ public boolean f_19794_;
    /** 2.9.6: horizontalCollision, verticalCollision (the original's GiantGrab reads both, through LivingEntity) */ public boolean f_19862_;
    public boolean f_19863_;
    /** teleportTo(x, y, z) (a ServerPlayer sends it to its client) */ public void m_6021_(double x, double y, double z) { throw new UnsupportedOperationException(); }
    /** setDeltaMovement(x, y, z) */ public void m_20334_(double x, double y, double z) { throw new UnsupportedOperationException(); }
    /** xo */ public double f_19790_;
    /** yo */ public double f_19791_;
    /** zo */ public double f_19792_;
    /** remove (7.1.0) */ public void m_142687_(RemovalReason reason) { throw new UnsupportedOperationException(); }
    /** setUUID (7.1.0) */ public void m_20084_(java.util.UUID id) { throw new UnsupportedOperationException(); }
    /** getRemovalReason (5.4.4: a fruit's item gone for good frees it) */ public RemovalReason m_146911_() { throw new UnsupportedOperationException(); }
    /** 5.4.4: why an entity left its level (the names are Mojang's: an enum's constants keep them) */
    public enum RemovalReason { KILLED, DISCARDED, UNLOADED_TO_CHUNK, UNLOADED_WITH_PLAYER, CHANGED_DIMENSION }
    /** getUUID */ public java.util.UUID m_20148_() { throw new UnsupportedOperationException(); }
    /** shouldBeSaved (EntityAccess; 5.3.8: the sea's own ships and their crews, never saved with no player near) */ public boolean m_142391_() { throw new UnsupportedOperationException(); }
    /** refreshDimensions */ public void m_6210_() { throw new UnsupportedOperationException(); }
    /** setId (4.9.2) */ public void m_20234_(int id) { throw new UnsupportedOperationException(); }
    /** isPickable (4.9.2) */ public boolean m_6087_() { throw new UnsupportedOperationException(); }
    /** is(entity) (4.9.2) */ public boolean m_7306_(Entity other) { throw new UnsupportedOperationException(); }
    /** getDimensions(pose) (4.9.2) */ public EntityDimensions m_6972_(Pose pose) { throw new UnsupportedOperationException(); }
    /** getId */ public int m_19879_() { throw new UnsupportedOperationException(); }
    /** level */ public net.minecraft.world.level.Level m_9236_() { throw new UnsupportedOperationException(); }
    /** position */ public net.minecraft.world.phys.Vec3 m_20182_() { throw new UnsupportedOperationException(); }
    /** setPos(x, y, z) (3.2.8: a body held in the Giant's fist, client/gear/NikaHoldClient) */ public void m_6034_(double x, double y, double z) { throw new UnsupportedOperationException(); }
    /** getX */ public double m_20185_() { throw new UnsupportedOperationException(); }
    /** getY */ public double m_20186_() { throw new UnsupportedOperationException(); }
    /** getZ */ public double m_20189_() { throw new UnsupportedOperationException(); }
    /** getEyePosition */ public net.minecraft.world.phys.Vec3 m_146892_() { throw new UnsupportedOperationException(); }
    /** getEyePosition(partialTick) */ public net.minecraft.world.phys.Vec3 m_20299_(float partialTick) { throw new UnsupportedOperationException(); }
    /** getLookAngle */ public net.minecraft.world.phys.Vec3 m_20154_() { throw new UnsupportedOperationException(); }
    /** getViewVector */ public net.minecraft.world.phys.Vec3 m_20252_(float partialTick) { throw new UnsupportedOperationException(); }
    /** distanceToSqr */ public double m_20280_(Entity other) { throw new UnsupportedOperationException(); }
    /** distanceToSqr(point) */ public double m_20238_(net.minecraft.world.phys.Vec3 point) { throw new UnsupportedOperationException(); }
    /** getBoundingBox */ public net.minecraft.world.phys.AABB m_20191_() { throw new UnsupportedOperationException(); }
    /** getBbWidth */ public float m_20205_() { throw new UnsupportedOperationException(); }
    /** isRemoved */ public boolean m_213877_() { throw new UnsupportedOperationException(); }
    /** getBbHeight */ public float m_20206_() { throw new UnsupportedOperationException(); }
    /** tickCount */ public int f_19797_;
    /** isOnFire */ public boolean m_6060_() { throw new UnsupportedOperationException(); }
    /** isAlive */ public boolean m_6084_() { throw new UnsupportedOperationException(); }
    /** isSpectator */ public boolean m_5833_() { throw new UnsupportedOperationException(); }
    /** isInvisible */ public boolean m_20145_() { throw new UnsupportedOperationException(); }
    /** getDeltaMovement */ public net.minecraft.world.phys.Vec3 m_20184_() { throw new UnsupportedOperationException(); }
    /** setDeltaMovement */ public void m_20256_(net.minecraft.world.phys.Vec3 motion) { throw new UnsupportedOperationException(); }
    /** setPos(Vec3) */ public final void m_146884_(net.minecraft.world.phys.Vec3 position) { throw new UnsupportedOperationException(); }
    /** onGround */ public boolean m_20096_() { throw new UnsupportedOperationException(); }
    /** getVehicle (2.4.9; the original's FruitServer uses it) */ public Entity m_20202_() { throw new UnsupportedOperationException(); }
    /** setOnGround (3.7.1) */ public void m_6853_(boolean onGround) { throw new UnsupportedOperationException(); }
    /** isInWater */ public boolean m_20072_() { throw new UnsupportedOperationException(); }
    /** discard */ public void m_146870_() { throw new UnsupportedOperationException(); }
    /** isInWater (the touching-water check vanilla's sprint particles use) */ public boolean m_20069_() { throw new UnsupportedOperationException(); }
    /** isSwimming */ public boolean m_6069_() { throw new UnsupportedOperationException(); }
    /** isVisuallySwimming (5.8.5: the player's renderer lets a swimming body's model down and back by it) */ public boolean m_6067_() { throw new UnsupportedOperationException(); }
    /** isSprinting */ public boolean m_20142_() { throw new UnsupportedOperationException(); }
    /** isInvisibleTo (1.0.5) */ public boolean m_20177_(net.minecraft.world.entity.player.Player player) { throw new UnsupportedOperationException(); }
    /** getNameTagOffsetY (1.0.5) */ public float m_278726_() { throw new UnsupportedOperationException(); }
    /** isCrouching */ public boolean m_6047_() { throw new UnsupportedOperationException(); }
    /** saveWithoutId(tag) */ public net.minecraft.nbt.CompoundTag m_20240_(net.minecraft.nbt.CompoundTag tag) { throw new UnsupportedOperationException(); }
    /** save(tag) */ public boolean m_20223_(net.minecraft.nbt.CompoundTag tag) { throw new UnsupportedOperationException(); }
    /** isPassenger */ public boolean m_20159_() { throw new UnsupportedOperationException(); }
    /** getEyeHeight(pose) */ public float m_20236_(Pose pose) { throw new UnsupportedOperationException(); }
    /** getPose (2.1.2) */ public net.minecraft.world.entity.Pose m_20089_() { throw new UnsupportedOperationException(); }
    /** isShiftKeyDown */ public boolean m_6144_() { throw new UnsupportedOperationException(); }
    /** isAlliedTo */ public boolean m_7307_(Entity other) { throw new UnsupportedOperationException(); }
    /** getName (6.9.9) */ public net.minecraft.network.chat.Component m_7755_() { throw new UnsupportedOperationException(); }
    /** hasCustomName */ public boolean m_8077_() { throw new UnsupportedOperationException(); }
    /** isPushable (1.3.15) */ public boolean m_6094_() { throw new UnsupportedOperationException(); }
    /** setNoGravity (1.3.15) */ public void m_20242_(boolean noGravity) { throw new UnsupportedOperationException(); }
    /** getDisplayName (1.3.8) */ public net.minecraft.network.chat.Component m_5446_() { throw new UnsupportedOperationException(); }
    /** getCustomName */ public net.minecraft.network.chat.Component m_7770_() { throw new UnsupportedOperationException(); }
    /** hurt */ public boolean m_6469_(net.minecraft.world.damagesource.DamageSource source, float amount) { throw new UnsupportedOperationException(); }
    /** blockPosition (5.3.7) */ public net.minecraft.core.BlockPos m_20183_() { throw new UnsupportedOperationException(); }
    /** playSound(sound, volume, pitch) (5.3.7) */ public void m_5496_(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) { throw new UnsupportedOperationException(); }
    /** playStepSound(pos, state) (5.3.7: a Block Homie's own block's steps) */ protected void m_7355_(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) { throw new UnsupportedOperationException(); }
    /** damageSources */ public net.minecraft.world.damagesource.DamageSources m_269291_() { throw new UnsupportedOperationException(); }
    /** getYRot */ public float m_146908_() { throw new UnsupportedOperationException(); }
    /** getPosition(partialTick): the position between last tick and this one (2.1.5; the original calls it) */ public net.minecraft.world.phys.Vec3 m_20318_(float partialTick) { throw new UnsupportedOperationException(); }
    /** yRotO */ public float f_19859_;
    /** getXRot */ public float m_146909_() { throw new UnsupportedOperationException(); }
    /** setXRot */ public void m_146926_(float pitch) { throw new UnsupportedOperationException(); }
    /** setYRot (1.0.41: a ghoul turned to face its prey as it flips) */ public void m_146922_(float yaw) { throw new UnsupportedOperationException(); }
    /** xRotO */ public float f_19860_;
    /** turn(yaw, pitch) in mouse units (x0.15 degrees) */ public void m_19884_(double yaw, double pitch) { throw new UnsupportedOperationException(); }
    /** setInvulnerable (6.2.0) */ public void m_20331_(boolean invulnerable) { throw new UnsupportedOperationException(); }
    /** isInvulnerable (6.2.0) */ public boolean m_20147_() { throw new UnsupportedOperationException(); }
    /** getRemainingFireTicks (2.2.6) */ public int m_20094_() { throw new UnsupportedOperationException(); }
    /** setRemainingFireTicks (2.2.6) */ public void m_7311_(int ticks) { throw new UnsupportedOperationException(); }
    /** setAirSupply (4.3.8: riders breathe in a ship's dry hull) */ public void m_20301_(int air) { throw new UnsupportedOperationException(); }
    /** getAirSupply (7.0.7: the bubbles' row is up) */ public int m_20146_() { throw new UnsupportedOperationException(); }
    /** getMaxAirSupply (4.3.8) */ public int m_6062_() { throw new UnsupportedOperationException(); }
    /** isEyeInFluid(tag) (4.4.0) */ public boolean m_204029_(net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> tag) { throw new UnsupportedOperationException(); }
    /** isControlledByLocalInstance (4.4.1) */ public boolean m_6109_() { throw new UnsupportedOperationException(); }
    /** isVehicle (4.4.1) */ public boolean m_20160_() { throw new UnsupportedOperationException(); }
    /** getEyeHeight (2.7.8, the Light fruit) */ public float m_20192_() { throw new UnsupportedOperationException(); }
    /** setYHeadRot (2.7.8) */ public void m_5616_(float yaw) { throw new UnsupportedOperationException(); }

    /** 4.3.8: the ships (ship/ShipEntity) */
    protected Entity() {
    }
    public Entity(EntityType<?> type, net.minecraft.world.level.Level level) {
    }
    /** tick */ public void m_8119_() { throw new UnsupportedOperationException(); }
    /** positionRider(passenger, move) */ protected void m_19956_(Entity passenger, MoveFunction move) { throw new UnsupportedOperationException(); }
    /** canAddPassenger */ protected boolean m_7310_(Entity passenger) { throw new UnsupportedOperationException(); }
    /** shouldRiderSit (Forge's IForgeEntity) */ public boolean shouldRiderSit() { throw new UnsupportedOperationException(); }
    /** onPassengerTurned (5.1.9: a sitter's look kept within its seat's, as Boat.clampRotation) */ public void m_7340_(Entity passenger) { throw new UnsupportedOperationException(); }
    /** getDismountLocationForPassenger */ public net.minecraft.world.phys.Vec3 m_7688_(LivingEntity passenger) { throw new UnsupportedOperationException(); }
    /** getAddEntityPacket */ public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> m_5654_() { throw new UnsupportedOperationException(); }
    /** shouldRenderAtSqrDistance */ public boolean m_6783_(double distanceSq) { throw new UnsupportedOperationException(); }
    /** lerpTo */ public void m_6453_(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) { throw new UnsupportedOperationException(); }
    /** readAdditionalSaveData */ protected void m_7378_(net.minecraft.nbt.CompoundTag tag) { throw new UnsupportedOperationException(); }
    /** addAdditionalSaveData */ protected void m_7380_(net.minecraft.nbt.CompoundTag tag) { throw new UnsupportedOperationException(); }
    /** getPassengers */ public java.util.List<Entity> m_20197_() { throw new UnsupportedOperationException(); }
    /** startRiding(vehicle, force) */ public boolean m_7998_(Entity vehicle, boolean force) { throw new UnsupportedOperationException(); }
    /** stopRiding */ public void m_8127_() { throw new UnsupportedOperationException(); }

    /** Entity.MoveFunction (accept: m_20372_) */
    @FunctionalInterface
    public interface MoveFunction {
        void m_20372_(Entity entity, double x, double y, double z);
    }
    // 4.9.5: the fleet (fleet/FleetShip, fleet/Decks, the mixins)
    /** isSilent */ public boolean m_20067_() { throw new UnsupportedOperationException(); }
    /** getEyeY */ public final double m_20188_() { throw new UnsupportedOperationException(); }
    /** maxUpStep */ public float m_274421_() { throw new UnsupportedOperationException(); }
    /** getYHeadRot */ public float m_6080_() { throw new UnsupportedOperationException(); }
    /** isNoGravity */ public boolean m_20068_() { throw new UnsupportedOperationException(); }
    /** removePassenger */ protected void m_20351_(Entity passenger) { throw new UnsupportedOperationException(); }
    /** hasExactlyOnePlayerPassenger */ public boolean m_146898_() { throw new UnsupportedOperationException(); }
    /** makeBoundingBox */ protected net.minecraft.world.phys.AABB m_142242_() { throw new UnsupportedOperationException(); }
    /** canBeCollidedWith */ public boolean m_5829_() { throw new UnsupportedOperationException(); }
    /** getBoundingBoxForCulling */ public net.minecraft.world.phys.AABB m_6921_() { throw new UnsupportedOperationException(); }
    /** lerpHeadTo */ public void m_6541_(float yaw, int steps) { throw new UnsupportedOperationException(); }
    /** Forge's IForgeEntity: added to its level */ public void onAddedToWorld() { throw new UnsupportedOperationException(); }
    /** Forge's IForgeEntity: removed from its level */ public void onRemovedFromWorld() { throw new UnsupportedOperationException(); }
    /** ejectPassengers (4.9.7: a sinking ship lets go of everyone at her stations) */ public void m_20153_() { throw new UnsupportedOperationException(); }
    /** getFluidHeight(tag) (5.4.3: a floating chest rides the sea; Forge maps WATER to the water type's height) */ public double m_204036_(net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> tag) { throw new UnsupportedOperationException(); }
    /** move(type, motion) (5.4.3: a floating chest drifts, stopped by shores and hulls) */ public void m_6478_(MoverType type, net.minecraft.world.phys.Vec3 motion) { throw new UnsupportedOperationException(); }
    /** interact(player, hand) (5.4.3: a floating chest speared) */ public net.minecraft.world.InteractionResult m_6096_(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) { throw new UnsupportedOperationException(); }
    /** isAttackable (5.4.3) */ public boolean m_6097_() { throw new UnsupportedOperationException(); }
    /** setSilent (5.4.3: a floating chest's splash is quiet: THE SOUND RULE) */ public void m_20225_(boolean silent) { throw new UnsupportedOperationException(); }
    /** setShiftKeyDown (6.9.2) */ public void m_20260_(boolean down) { throw new UnsupportedOperationException(); }
    /** setSprinting (6.9.2; the original uses it) */ public void m_6858_(boolean sprinting) { throw new UnsupportedOperationException(); }
    /** thunderHit(level, bolt) */ public void m_8038_(net.minecraft.server.level.ServerLevel level, LightningBolt bolt) { throw new UnsupportedOperationException(); }
    /** isSuppressingBounce */ public boolean m_20162_() { throw new UnsupportedOperationException(); }
    /** distanceToSqr(x, y, z) (1.3.7) */ public double m_20275_(double x, double y, double z) { throw new UnsupportedOperationException(); }
    /** isInWall (2.0.6) */ public boolean m_5830_() { throw new UnsupportedOperationException(); }
}
