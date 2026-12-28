// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.item.crafting;

/** 5.1.6 */
public interface Recipe<C extends net.minecraft.world.Container> {
    /** assemble(container, registryAccess) */ net.minecraft.world.item.ItemStack m_5874_(C container, net.minecraft.core.RegistryAccess access);
    /** getResultItem(registryAccess) (6.5.5) */ default net.minecraft.world.item.ItemStack m_8043_(net.minecraft.core.RegistryAccess access) { throw new UnsupportedOperationException(); }
    /** getIngredients (6.5.5) */ default net.minecraft.core.NonNullList<Ingredient> m_7527_() { throw new UnsupportedOperationException(); }
    /** isSpecial (2.2.9) */ default boolean m_5598_() { throw new UnsupportedOperationException(); }
    /** getId (2.2.9) */ default net.minecraft.resources.ResourceLocation m_6423_() { throw new UnsupportedOperationException(); }
}
