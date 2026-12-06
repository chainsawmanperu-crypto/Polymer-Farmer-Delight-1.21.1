package eu.pb4.farmersdelightpatch.impl.block;

import eu.pb4.farmersdelightpatch.impl.overlay.OverlayBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.SlabBlock;

/**
 * Replacement for vanilla {@link SlabBlock}, see {@link PlainBlock}.
 */
public class PlainSlabBlock extends SlabBlock implements OverlayBlock {
    public PlainSlabBlock(AbstractBlock.Settings settings) {
        super(settings);
    }
}
