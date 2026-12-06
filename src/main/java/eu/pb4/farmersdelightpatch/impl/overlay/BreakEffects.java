package eu.pb4.farmersdelightpatch.impl.overlay;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.sound.BlockSoundGroup;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Polymer 0.9.19 (1.21.1) can only tell the client which vanilla block state to use for the block break event
 * (particles + sound). The original patch could send item-model particles, that is not possible here, so we pick
 * a vanilla block with a matching sound group instead.
 */
public final class BreakEffects {
    private static final Map<BlockSoundGroup, Block> BY_SOUND = new IdentityHashMap<>();

    static {
        BY_SOUND.put(BlockSoundGroup.WOOD, Blocks.OAK_PLANKS);
        BY_SOUND.put(BlockSoundGroup.BAMBOO_WOOD, Blocks.BAMBOO_PLANKS);
        BY_SOUND.put(BlockSoundGroup.BAMBOO, Blocks.BAMBOO_BLOCK);
        BY_SOUND.put(BlockSoundGroup.GRASS, Blocks.GRASS_BLOCK);
        BY_SOUND.put(BlockSoundGroup.CROP, Blocks.WHEAT);
        BY_SOUND.put(BlockSoundGroup.SWEET_BERRY_BUSH, Blocks.SWEET_BERRY_BUSH);
        BY_SOUND.put(BlockSoundGroup.STONE, Blocks.STONE);
        BY_SOUND.put(BlockSoundGroup.METAL, Blocks.IRON_BLOCK);
        BY_SOUND.put(BlockSoundGroup.LANTERN, Blocks.LANTERN);
        BY_SOUND.put(BlockSoundGroup.WOOL, Blocks.WHITE_WOOL);
        BY_SOUND.put(BlockSoundGroup.SAND, Blocks.SAND);
        BY_SOUND.put(BlockSoundGroup.GRAVEL, Blocks.GRAVEL);
        BY_SOUND.put(BlockSoundGroup.GLASS, Blocks.GLASS);
        BY_SOUND.put(BlockSoundGroup.ROOTED_DIRT, Blocks.ROOTED_DIRT);
        BY_SOUND.put(BlockSoundGroup.AZALEA_LEAVES, Blocks.AZALEA_LEAVES);
        BY_SOUND.put(BlockSoundGroup.NETHER_WART, Blocks.NETHER_WART_BLOCK);
        BY_SOUND.put(BlockSoundGroup.MOSS_BLOCK, Blocks.MOSS_BLOCK);
        BY_SOUND.put(BlockSoundGroup.HONEY, Blocks.HONEY_BLOCK);
        BY_SOUND.put(BlockSoundGroup.SLIME, Blocks.SLIME_BLOCK);
    }

    private BreakEffects() {
    }

    public static BlockState stateFor(BlockState state) {
        var block = BY_SOUND.get(state.getSoundGroup());
        return (block != null ? block : Blocks.OAK_PLANKS).getDefaultState();
    }
}
