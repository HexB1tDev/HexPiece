// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.item;

public class BlockItem extends Item {
    /** getBlock (4.4.0) */ public net.minecraft.world.level.block.Block m_40614_() { throw new UnsupportedOperationException(); }
    /** 4.3.8: the Ship's Helm as an item */
    public BlockItem(net.minecraft.world.level.block.Block block, Item.Properties properties) {
        super(properties);
    }
    /** registerBlocks(map, item) (5.4.3: a ship's chest never takes the chest block's item) */ public void m_6192_(java.util.Map<net.minecraft.world.level.block.Block, Item> map, Item item) { }
    /** Forge's removeFromBlockToItemMap (its own name, BlockItem.java.patch) */ public void removeFromBlockToItemMap(java.util.Map<net.minecraft.world.level.block.Block, Item> map, Item item) { }
}
