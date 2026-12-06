package eu.pb4.farmersdelightpatch.impl.block;

import eu.pb4.farmersdelightpatch.impl.overlay.OverlayBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;

/**
 * Drop-in replacement for vanilla {@link Block} instances that Farmer's Delight creates directly
 * (for example the crates). The bytecode of {@code ModBlocks} is rewritten by {@code PatchMixinPlugin}
 * so {@code new Block(...)} creates this class instead.
 */
public class PlainBlock extends Block implements OverlayBlock {
    public PlainBlock(AbstractBlock.Settings settings) {
        super(settings);
    }
}
