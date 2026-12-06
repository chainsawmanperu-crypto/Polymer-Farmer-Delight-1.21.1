package eu.pb4.farmersdelightpatch.impl.item;

import eu.pb4.farmersdelightpatch.impl.overlay.OverlayItem;
import net.minecraft.block.Block;
import net.minecraft.item.AliasedBlockItem;
import net.minecraft.item.Item;

/**
 * Drop-in replacement for vanilla {@link AliasedBlockItem} (called {@code ItemNameBlockItem} in Mojang mappings).
 */
public class PlainAliasedBlockItem extends AliasedBlockItem implements OverlayItem {
    public PlainAliasedBlockItem(Block block, Item.Settings settings) {
        super(block, settings);
    }
}
