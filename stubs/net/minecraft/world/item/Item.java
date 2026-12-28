// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.item;

public class Item implements net.minecraft.world.level.ItemLike {
    Item() {
    }

    public Item(Properties properties) {
    }

    /** getId(item) (1.8.0: a dish named in a message) */ public static int m_41393_(Item item) { throw new UnsupportedOperationException(); }
    /** byId(id) (1.8.0) */ public static Item m_41445_(int id) { throw new UnsupportedOperationException(); }

    /** 4.1.20: Forge's (Item.java.patch: called from the constructor on a client only), its own name. */
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) { }
    /** 2.3.1: getArmorTexture (Forge's IForgeItem, its own name): an armor item's texture, or null for the material's */
    public String getArmorTexture(ItemStack stack, net.minecraft.world.entity.Entity entity, net.minecraft.world.entity.EquipmentSlot slot, String type) {
        return null;
    }
    /** 5.3.2: Forge's IForgeItem.getEquipmentSlot (its own name; LivingEntity.getEquipmentSlotForItem asks it first): Napoleon's hat is worn */
    public net.minecraft.world.entity.EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return null;
    }
    /** 5.3.2: Forge's IForgeItem.onDroppedByPlayer (its own name; ServerPlayer.drop asks it before Q throws the selected stack) */
    public boolean onDroppedByPlayer(ItemStack item, net.minecraft.world.entity.player.Player player) {
        return true;
    }
    /** 5.3.2: Forge's IForgeItem.shouldCauseReequipAnimation (its own name; the first-person hand's dip when the held stack changes) */
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return true;
    }
    /** canFitInsideContainerItems (5.3.2: a shulker box's slots and a bundle ask it) */ public boolean m_142095_() { return true; }
    /** getUseAnimation (1.3.40) */ public UseAnim m_6164_(ItemStack stack) { throw new UnsupportedOperationException(); }
    /** getUseDuration (1.3.40) */ public int m_8105_(ItemStack stack) { throw new UnsupportedOperationException(); }
    /** appendHoverText (2.1.4; the original's FruitItem overrides it) */
    public void m_7373_(ItemStack stack, net.minecraft.world.level.Level level, java.util.List<net.minecraft.network.chat.Component> lines,
                        TooltipFlag flag) { }
    /** finishUsingItem(stack, level, eater) (5.4.7: a bowl food's bowl back) */ public ItemStack m_5922_(ItemStack stack,
        net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity eater) { throw new UnsupportedOperationException(); }
    /** use(level, player, hand) (4.9.5) */ public net.minecraft.world.InteractionResultHolder<ItemStack> m_7203_(net.minecraft.world.level.Level level,
        net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) { throw new UnsupportedOperationException(); }
    public static class Properties {
        /** fireResistant (2.2.6) */ public Properties m_41486_() { throw new UnsupportedOperationException(); }
        public Properties() {
        }

        /** food */ public Properties m_41489_(net.minecraft.world.food.FoodProperties food) { throw new UnsupportedOperationException(); }
        /** stacksTo (1.3.2) */ public Properties m_41487_(int count) { throw new UnsupportedOperationException(); }
        /** rarity (2.1.4; the original's ModItems) */ public Properties m_41497_(Rarity rarity) { throw new UnsupportedOperationException(); }
        /** durability (5.4.3: the crate spear) */ public Properties m_41503_(int durability) { throw new UnsupportedOperationException(); }
        /** craftRemainder (1.3.40) */ public Properties m_41495_(Item remainder) { throw new UnsupportedOperationException(); }
    }
    /** getName(stack) (5.3.7: Napoleon's name in his gold) */ public net.minecraft.network.chat.Component m_7626_(ItemStack stack) { throw new UnsupportedOperationException(); }
    /** getDescriptionId(stack) (5.3.7) */ public String m_5671_(ItemStack stack) { throw new UnsupportedOperationException(); }
    /** canBeHurtBy(source) (2.2.6) */ public boolean m_41386_(net.minecraft.world.damagesource.DamageSource source) { throw new UnsupportedOperationException(); }
    /** IForgeItem.getEntityLifespan (2.2.6) */ public int getEntityLifespan(ItemStack stack, net.minecraft.world.level.Level level) { throw new UnsupportedOperationException(); }
    /** inventoryTick(stack, level, holder, slot, selected) (5.1.6: an old berth/chest kit turns into its furniture) */ public void m_6883_(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.Entity holder, int slot, boolean selected) { throw new UnsupportedOperationException(); }
    /** getDescriptionId (5.4.3: a ship's chest is not the chest block's name) */ public String m_5524_() { throw new UnsupportedOperationException(); }
}
