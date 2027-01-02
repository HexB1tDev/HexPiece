// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.entity.player;

public abstract class Player extends net.minecraft.world.entity.LivingEntity {
    /** inventoryMenu (5.3.2) */ public net.minecraft.world.inventory.InventoryMenu f_36095_;
    /** containerMenu (5.3.2) */ public net.minecraft.world.inventory.AbstractContainerMenu f_36096_;
    /** refreshDisplayName (Forge-added: Player.java.patch; 4.1.50) */ public void refreshDisplayName() { throw new UnsupportedOperationException(); }
    /** stopSleepInBed(resetSleepTimer, updateSleepingPlayers) */ public void m_6145_(boolean reset, boolean update) { throw new UnsupportedOperationException(); }
    /** setForcedPose (Forge-added: Player.java.patch; 6.9.7) */ public void setForcedPose(net.minecraft.world.entity.Pose pose) { throw new UnsupportedOperationException(); }
    /** addItem */ public boolean m_36356_(net.minecraft.world.item.ItemStack stack) { throw new UnsupportedOperationException(); }
    /** drop(stack, includeThrowerName) */ public net.minecraft.world.entity.item.ItemEntity m_36176_(net.minecraft.world.item.ItemStack stack, boolean thrower) { throw new UnsupportedOperationException(); }
    /** getFoodData */ public net.minecraft.world.food.FoodData m_36324_() { throw new UnsupportedOperationException(); }
    /** causeFoodExhaustion */ public void m_36399_(float exhaustion) { throw new UnsupportedOperationException(); }
    /** mayBuild */ public boolean m_36326_() { throw new UnsupportedOperationException(); }
    /** openMenu(provider) (4.4.0) */ public java.util.OptionalInt m_5893_(net.minecraft.world.MenuProvider provider) { throw new UnsupportedOperationException(); }
    /** getEnderChestInventory (4.4.0) */ public net.minecraft.world.inventory.PlayerEnderChestContainer m_36327_() { throw new UnsupportedOperationException(); }
    /** isCreative */ public boolean m_7500_() { throw new UnsupportedOperationException(); }
    /** getGameProfile */ public com.mojang.authlib.GameProfile m_36316_() { throw new UnsupportedOperationException(); }
    /** attack (7.0.0) */ public void m_5706_(net.minecraft.world.entity.Entity target) { throw new UnsupportedOperationException(); }
    /** disableShield(becauseOfAxe) (7.0.2: Owl's Execution breaks through a raised shield) */ public void m_36384_(boolean axe) { throw new UnsupportedOperationException(); }
    /** getInventory (3.0.6) */ public Inventory m_150109_() { throw new UnsupportedOperationException(); }
    /** getCooldowns */ public net.minecraft.world.item.ItemCooldowns m_36335_() { throw new UnsupportedOperationException(); }
    /** getAbilities (2.7.0: the dragon's flight) */ public Abilities m_150110_() { throw new UnsupportedOperationException(); }
    /** onUpdateAbilities (2.7.0) */ public void m_6885_() { throw new UnsupportedOperationException(); }
    /** playNotifySound (2.2.6: a sound for one player) */ public void m_6330_(net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource source, float volume, float pitch) { throw new UnsupportedOperationException(); }
    /** displayClientMessage */ public void m_5661_(net.minecraft.network.chat.Component message, boolean actionBar) { throw new UnsupportedOperationException(); }
    /** isModelPartShown (6.9.1; the original uses it) */ public boolean m_36170_(PlayerModelPart part) { throw new UnsupportedOperationException(); }
    /** closeContainer (6.9.2) */ public void m_6915_() { throw new UnsupportedOperationException(); }
    /** stopFallFlying (2.6.9: wings shut by Horizon Breaker) */ public void m_36321_() { throw new UnsupportedOperationException(); }
    /** canEat(alwaysEdible) (1.3.7: a slice of the ship's bread) */ public boolean m_36391_(boolean alwaysEdible) { throw new UnsupportedOperationException(); }
}
