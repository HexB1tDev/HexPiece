// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.item;

public final class ItemStack {
    /** hasFoil (4.1.20): joined.tsrg cfz.B ()Z m_41790_, intermediary method_7958 (yarn hasGlint) */ public boolean m_41790_() { throw new UnsupportedOperationException(); }
    /** shrink(count) (7.0.2) */ public void m_41774_(int count) { throw new UnsupportedOperationException(); }
    ItemStack() {
    }

    public ItemStack(net.minecraft.world.level.ItemLike item, int count) {
    }

    /** ItemStack(item) (5.3.7: a Block Homie's block dropped as its item) */
    public ItemStack(net.minecraft.world.level.ItemLike item) {
    }

    /** is(TagKey) */ public boolean m_204117_(net.minecraft.tags.TagKey<Item> tag) { throw new UnsupportedOperationException(); }
    /** getItem */ public Item m_41720_() { throw new UnsupportedOperationException(); }
    /** getOrCreateTagElement(key) */ public net.minecraft.nbt.CompoundTag m_41698_(String key) { throw new UnsupportedOperationException(); }
    /** hasTag (1.8.0) */ public boolean m_41782_() { throw new UnsupportedOperationException(); }
    /** getTag (1.3.25) */ public net.minecraft.nbt.CompoundTag m_41783_() { throw new UnsupportedOperationException(); }
    /** setTag (1.3.25) */ public void m_41751_(net.minecraft.nbt.CompoundTag tag) { throw new UnsupportedOperationException(); }
    /** isEmpty */ public boolean m_41619_() { throw new UnsupportedOperationException(); }
    /** getUseDuration */ public int m_41779_() { throw new UnsupportedOperationException(); }
    /** isEdible */ public boolean m_41614_() { throw new UnsupportedOperationException(); }
    /** Forge IForgeItemStack bouncer */ public net.minecraft.world.food.FoodProperties getFoodProperties(net.minecraft.world.entity.LivingEntity entity) { throw new UnsupportedOperationException(); }
    /** EMPTY (1.3.29) */ public static final ItemStack f_41583_ = null;
    /** getCount (1.3.29) */ public int m_41613_() { throw new UnsupportedOperationException(); }
    /** setCount (1.3.29) */ public void m_41764_(int count) { throw new UnsupportedOperationException(); }
    /** copy (1.3.29) */ public ItemStack m_41777_() { throw new UnsupportedOperationException(); }
    /** getMaxStackSize (1.3.29) */ public int m_41741_() { throw new UnsupportedOperationException(); }
    /** isSameItemSameTags(a, b) (1.3.29) */ public static boolean m_150942_(ItemStack a, ItemStack b) { throw new UnsupportedOperationException(); }
    /** isSameItem(a, b) (5.1.6) */ public static boolean m_41656_(ItemStack a, ItemStack b) { throw new UnsupportedOperationException(); }
    /** grow(count) (5.1.6) */ public void m_41769_(int count) { throw new UnsupportedOperationException(); }
    /** is(item) (5.1.6) */ public boolean m_150930_(Item item) { throw new UnsupportedOperationException(); }
    /** Forge IForgeItemStack: whether this stack, worn on the chest, lets {@code entity} glide (an elytra) */ public boolean canElytraFly(net.minecraft.world.entity.LivingEntity entity) { throw new UnsupportedOperationException(); }
    /** Forge IForgeItemStack (5.1.6): its crafting-remaining item (a lava bucket's empty bucket) */ public boolean hasCraftingRemainingItem() { throw new UnsupportedOperationException(); }
    public ItemStack getCraftingRemainingItem() { throw new UnsupportedOperationException(); }
    /** of(tag) (5.4.3: a chest's stacks read back) */ public static ItemStack m_41712_(net.minecraft.nbt.CompoundTag tag) { throw new UnsupportedOperationException(); }
    /** save(tag) (5.4.3) */ public net.minecraft.nbt.CompoundTag m_41739_(net.minecraft.nbt.CompoundTag tag) { throw new UnsupportedOperationException(); }
    /** getHoverName (5.4.3) */ public net.minecraft.network.chat.Component m_41786_() { throw new UnsupportedOperationException(); }
    /** hurtAndBreak(amount, entity, onBroken) (5.4.3: the crate spear wears) */ public <T extends net.minecraft.world.entity.LivingEntity> void m_41622_(int amount, T entity, java.util.function.Consumer<T> onBroken) { throw new UnsupportedOperationException(); }
    /** getMaxDamage (1.3.7: mending) */ public int m_41776_() { throw new UnsupportedOperationException(); }
    /** getDamageValue */ public int m_41773_() { throw new UnsupportedOperationException(); }
    /** setDamageValue */ public void m_41721_(int damage) { throw new UnsupportedOperationException(); }
    /** isDamageableItem */ public boolean m_41763_() { throw new UnsupportedOperationException(); }
    /** isDamaged (2.2.9) */ public boolean m_41768_() { throw new UnsupportedOperationException(); }
    /** getUseAnimation */ public UseAnim m_41780_() { throw new UnsupportedOperationException(); }
}
