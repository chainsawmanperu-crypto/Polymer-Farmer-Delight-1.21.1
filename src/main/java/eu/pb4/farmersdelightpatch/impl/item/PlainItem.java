package eu.pb4.farmersdelightpatch.impl.item;

import eu.pb4.farmersdelightpatch.impl.overlay.OverlayItem;
import net.minecraft.item.Item;

/**
 * Drop-in replacement for vanilla {@link Item}; {@code ModItems} bytecode is rewritten to create it.
 */
public class PlainItem extends Item implements OverlayItem {
    public PlainItem(Item.Settings settings) {
        super(settings);
    }
}
