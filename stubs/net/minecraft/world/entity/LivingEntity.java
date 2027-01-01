// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.entity;

public abstract class LivingEntity extends Entity {
    /** getVoicePitch (1.4.2) */ public float m_6100_() { throw new UnsupportedOperationException(); }
    /** getSoundVolume (1.4.2) */ protected float m_6121_() { throw new UnsupportedOperationException(); }
    /** hurtTime (4.6.3) */ public int f_20916_;
    /** deathTime (4.6.3) */ public int f_20919_;
    /** getMainArm (3.7.3) */ public net.minecraft.world.entity.HumanoidArm m_5737_() { throw new UnsupportedOperationException(); }
    /** dropCustomDeathLoot(source, looting, recentlyHit) (7.0.2) */ protected void m_7472_(net.minecraft.world.damagesource.DamageSource source, int looting, boolean recentlyHit) { throw new UnsupportedOperationException(); }
    /** getAttribute (7.0.2) */ public net.minecraft.world.entity.ai.attributes.AttributeInstance m_21051_(net.minecraft.world.entity.ai.attributes.Attribute attribute) { throw new UnsupportedOperationException(); }
    /** getRandom (declared here, not on Entity) */ public net.minecraft.util.RandomSource m_217043_() { throw new UnsupportedOperationException(); }
    /** swinging (1.0.42) */ public boolean f_20911_;
    /** swingTime (1.0.42) */ public int f_20913_;
    /** yBodyRot */ public float f_20883_;
    /** yBodyRotO */ public float f_20884_;
    /** yHeadRot */ public float f_20885_;
    /** getArmorValue */ public int m_21230_() { throw new UnsupportedOperationException(); }
    /** yHeadRotO */ public float f_20886_;
    /** walkAnimation */ public final WalkAnimationState f_267362_ = null;
    /** isFallFlying */ public boolean m_21255_() { throw new UnsupportedOperationException(); }
    /** getFallFlyingTicks (5.8.5) */ public int m_21256_() { throw new UnsupportedOperationException(); }
    /** getSwimAmount(partial) (5.8.5: the same for a swimming body) */ public float m_20998_(float partial) { throw new UnsupportedOperationException(); }
    /** hasLineOfSight */ public boolean m_142582_(Entity entity) { throw new UnsupportedOperationException(); }
    /** onClimbable */ public boolean m_6147_() { throw new UnsupportedOperationException(); }
    /** isSleeping */ public boolean m_5803_() { throw new UnsupportedOperationException(); }
    /** startSleeping(bedPos) (1.3.21: companions and children lie down in their beds at home) */ public void m_5802_(net.minecraft.core.BlockPos pos) { throw new UnsupportedOperationException(); }
    /** stopSleeping (yarn wakeUp) (1.3.21) */ public void m_5796_() { throw new UnsupportedOperationException(); }
    /** isImmobile (1.3.21: overridden, asleep in bed) */ protected boolean m_6107_() { throw new UnsupportedOperationException(); }
    /** isBlocking (7.0.2) */ public boolean m_21254_() { throw new UnsupportedOperationException(); }
    /** isUsingItem */ public boolean m_6117_() { throw new UnsupportedOperationException(); }
    /** heal */ public void m_5634_(float amount) { throw new UnsupportedOperationException(); }
    /** getHealth */ public float m_21223_() { throw new UnsupportedOperationException(); }
    /** getMaxHealth */ public float m_21233_() { throw new UnsupportedOperationException(); }
    /** getAbsorptionAmount (5.2.8: the soul bar over the absorption hearts' rows too) */ public float m_6103_() { throw new UnsupportedOperationException(); }
    /** pushEntities (yarn tickCramming; 1.3.15) */ protected void m_6138_() { throw new UnsupportedOperationException(); }
    /** tickDeath (yarn updatePostDeath; 5.4.6: a sea beast plays its death clip out and sinks) */ protected void m_6153_() { throw new UnsupportedOperationException(); }
    /** setHealth */ public void m_21153_(float health) { throw new UnsupportedOperationException(); }
    /** die (5.2.8: Soul Pocus's last resort, when something cancelled the blow) */ public void m_6667_(net.minecraft.world.damagesource.DamageSource source) { throw new UnsupportedOperationException(); }
    /** getHurtSound(source) (5.3.7) */ protected net.minecraft.sounds.SoundEvent m_7975_(net.minecraft.world.damagesource.DamageSource source) { throw new UnsupportedOperationException(); }
    /** getDeathSound (5.3.7) */ protected net.minecraft.sounds.SoundEvent m_5592_() { throw new UnsupportedOperationException(); }
    /** hasEffect */ public boolean m_21023_(net.minecraft.world.effect.MobEffect effect) { throw new UnsupportedOperationException(); }
    /** removeEffect */ public boolean m_21195_(net.minecraft.world.effect.MobEffect effect) { throw new UnsupportedOperationException(); }
    /** removeAllEffects (4.1.74: the White Reaper's end) */ public boolean m_21219_() { throw new UnsupportedOperationException(); }
    /** clearFire (Entity's; allowlisted on LivingEntity: 4.1.74 the White Reaper's end) */ public void m_20095_() { throw new UnsupportedOperationException(); }
    /** getEffect */ public net.minecraft.world.effect.MobEffectInstance m_21124_(net.minecraft.world.effect.MobEffect effect) { throw new UnsupportedOperationException(); }
    /** addEffect */ public boolean m_7292_(net.minecraft.world.effect.MobEffectInstance effect) { throw new UnsupportedOperationException(); }
    /** addEffect(effect, source) */ public boolean m_147207_(net.minecraft.world.effect.MobEffectInstance effect, Entity source) { throw new UnsupportedOperationException(); }
    /** getAttackAnim(partialTick) (2.5.3): how far into its swing the arm is, 0..1 */ public float m_21324_(float partialTick) { throw new UnsupportedOperationException(); }
    /** getMainHandItem */ public net.minecraft.world.item.ItemStack m_21205_() { throw new UnsupportedOperationException(); }
    /** getItemBySlot */ public net.minecraft.world.item.ItemStack m_6844_(EquipmentSlot slot) { throw new UnsupportedOperationException(); }
    /** setItemSlot (4.0.0: an NPC's outfit and mask) */ public void m_8061_(EquipmentSlot slot, net.minecraft.world.item.ItemStack stack) { throw new UnsupportedOperationException(); }
    /** getOffhandItem */ public net.minecraft.world.item.ItemStack m_21206_() { throw new UnsupportedOperationException(); }
    /** knockback */ public void m_147240_(double strength, double x, double z) { throw new UnsupportedOperationException(); }
    /** canBeAffected(effect) (6.1.2: a boss refuses the effects that slow or stun, boss/BossGuard) */ public boolean m_7301_(net.minecraft.world.effect.MobEffectInstance effect) { throw new UnsupportedOperationException(); }
    /** getAttributeValue */ public double m_21133_(net.minecraft.world.entity.ai.attributes.Attribute attribute) { throw new UnsupportedOperationException(); }
    /** getBrain (6.2.0) */ public net.minecraft.world.entity.ai.Brain<?> m_6274_() { throw new UnsupportedOperationException(); }
    /** getLastHurtByMob (6.2.0) */ public LivingEntity m_21188_() { throw new UnsupportedOperationException(); }
    /** swing(hand) (4.4.0: LocalPlayer's tells the server) */ public void m_6674_(net.minecraft.world.InteractionHand hand) { throw new UnsupportedOperationException(); }
    /** swing(hand, sendToSwingingEntity) (7.0.0) */ public void m_21011_(net.minecraft.world.InteractionHand hand, boolean send) { throw new UnsupportedOperationException(); }
    /** setLastHurtByMob (6.2.0) */ public void m_6703_(LivingEntity entity) { throw new UnsupportedOperationException(); }
    /** startUsingItem (2.2.0) */ public void m_6672_(net.minecraft.world.InteractionHand hand) { throw new UnsupportedOperationException(); }
    /** isBaby (1.3.2) */ public boolean m_6162_() { throw new UnsupportedOperationException(); }
    /** getItemInHand (4.9.5) */ public net.minecraft.world.item.ItemStack m_21120_(net.minecraft.world.InteractionHand hand) { throw new UnsupportedOperationException(); }
    /** setItemInHand (1.3.2) */ public void m_21008_(net.minecraft.world.InteractionHand hand, net.minecraft.world.item.ItemStack stack) { throw new UnsupportedOperationException(); }
    /** xxa (4.9.5: a helmsman's side keys) */ public float f_20900_;
    /** zza (4.9.5: a helmsman's ahead and astern keys) */ public float f_20902_;
    /** getBedOrientation (5.0.1: Forge's says UP where no bed block is) */ public net.minecraft.core.Direction m_21259_() { throw new UnsupportedOperationException(); }
    /** broadcastBreakEvent(hand) (5.4.3: the crate spear breaks) */ public void m_21190_(net.minecraft.world.InteractionHand hand) { throw new UnsupportedOperationException(); }
    /** setJumping */ public void m_6862_(boolean jumping) { throw new UnsupportedOperationException(); }
    /** stopUsingItem (6.9.2) */ public void m_5810_() { throw new UnsupportedOperationException(); }
    /** take(item, count) (7.0.7: a pouch flies to who takes it) */ public void m_7938_(Entity item, int count) { throw new UnsupportedOperationException(); }
    /** getActiveEffects (1.3.7: a clean towel) */ public java.util.Collection<net.minecraft.world.effect.MobEffectInstance> m_21220_() { throw new UnsupportedOperationException(); }
    /** getLastHurtByMobTimestamp (1.3.7: nobody is hauled out of a fight) */ public int m_21213_() { throw new UnsupportedOperationException(); }
    /** getTicksUsingItem */ public int m_21252_() { throw new UnsupportedOperationException(); }
    /** getUseItem */ public net.minecraft.world.item.ItemStack m_21211_() { throw new UnsupportedOperationException(); }
}
