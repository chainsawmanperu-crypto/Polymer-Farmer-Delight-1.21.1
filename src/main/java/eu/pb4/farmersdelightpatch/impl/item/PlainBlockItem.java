package eu.pb4.farmersdelightpatch.impl.item;

import eu.pb4.farmersdelightpatch.impl.overlay.OverlayItem;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;

/**
 * Drop-in replacement for vanilla {@link BlockItem}.
 */
public class PlainBlockItem extends BlockItem implements OverlayItem {
    public PlainBlockItem(Block block, Item.Settings settings) {
        super(block, settings);
    }
}
