package eu.pb4.farmersdelightpatch.impl.item;

import eu.pb4.farmersdelightpatch.impl.overlay.OverlayItem;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.SignItem;

/**
 * Drop-in replacement for vanilla {@link SignItem}.
 */
public class PlainSignItem extends SignItem implements OverlayItem {
    public PlainSignItem(Item.Settings settings, Block standingBlock, Block wallBlock) {
        super(settings, standingBlock, wallBlock);
    }
}
