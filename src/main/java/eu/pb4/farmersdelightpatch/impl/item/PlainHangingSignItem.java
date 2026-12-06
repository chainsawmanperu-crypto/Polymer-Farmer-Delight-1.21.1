package eu.pb4.farmersdelightpatch.impl.item;

import eu.pb4.farmersdelightpatch.impl.overlay.OverlayItem;
import net.minecraft.block.Block;
import net.minecraft.item.HangingSignItem;
import net.minecraft.item.Item;

/**
 * Drop-in replacement for vanilla {@link HangingSignItem}.
 */
public class PlainHangingSignItem extends HangingSignItem implements OverlayItem {
    public PlainHangingSignItem(Block hangingSign, Block wallHangingSign, Item.Settings settings) {
        super(hangingSign, wallHangingSign, settings);
    }
}
