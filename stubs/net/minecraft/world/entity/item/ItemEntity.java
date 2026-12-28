// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.entity.item;

public class ItemEntity extends net.minecraft.world.entity.Entity {
    /** new ItemEntity(level, x, y, z, stack) (1.8.0) */ public ItemEntity(net.minecraft.world.level.Level level, double x, double y, double z, net.minecraft.world.item.ItemStack stack) { super(null, level); }
    /** getItem (1.3.29) */ public net.minecraft.world.item.ItemStack m_32055_() { throw new UnsupportedOperationException(); }
    /** setPickUpDelay(ticks) (5.9.4: a spent ship's chest's leftovers lie as a thrown item does) */ public void m_32010_(int ticks) { throw new UnsupportedOperationException(); }
    /** setItem (6.9.2) */ public void m_32045_(net.minecraft.world.item.ItemStack stack) { throw new UnsupportedOperationException(); }
    /** hasPickUpDelay (2.2.9) */ public boolean m_32063_() { throw new UnsupportedOperationException(); }
    /** getOwner: whoever threw it (2.2.9) */ public net.minecraft.world.entity.Entity m_19749_() { throw new UnsupportedOperationException(); }
}
