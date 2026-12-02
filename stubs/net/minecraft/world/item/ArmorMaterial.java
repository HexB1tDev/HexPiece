// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.item;

public interface ArmorMaterial {
    /** getDurabilityForType */ int m_266425_(ArmorItem.Type type);
    /** getDefenseForType */ int m_7366_(ArmorItem.Type type);
    /** getEnchantmentValue */ int m_6646_();
    /** getEquipSound */ net.minecraft.sounds.SoundEvent m_7344_();
    /** getRepairIngredient */ net.minecraft.world.item.crafting.Ingredient m_6230_();
    /** getName */ String m_6082_();
    /** getToughness */ float m_6651_();
    /** getKnockbackResistance */ float m_6649_();
}
