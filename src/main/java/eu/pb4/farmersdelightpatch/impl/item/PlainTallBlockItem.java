package eu.pb4.farmersdelightpatch.impl.item;

import eu.pb4.farmersdelightpatch.impl.overlay.OverlayItem;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.TallBlockItem;

/**
 * Drop-in replacement for vanilla {@link TallBlockItem} (called {@code DoubleHighBlockItem} in Mojang mappings).
 */
public class PlainTallBlockItem extends TallBlockItem implements OverlayItem {
    public PlainTallBlockItem(Block block, Item.Settings settings) {
        super(block, settings);
    }
}
