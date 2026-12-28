// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.item.crafting;

/** 5.1.6 */
public class RecipeManager {
    /** byKey(id) (6.5.5: the book's recipes as the world loaded them) */ public java.util.Optional<? extends Recipe<?>> m_44043_(net.minecraft.resources.ResourceLocation id) { throw new UnsupportedOperationException(); }
    /** getRecipeFor(type, container, level) */ public <C extends net.minecraft.world.Container, T extends Recipe<C>> java.util.Optional<T> m_44015_(RecipeType<T> type, C container, net.minecraft.world.level.Level level) { throw new UnsupportedOperationException(); }
    /** getAllRecipesFor(type) (2.2.9: what a family can make of its stores) */ public <C extends net.minecraft.world.Container, T extends Recipe<C>> java.util.List<T> m_44013_(RecipeType<T> type) { throw new UnsupportedOperationException(); }
}
