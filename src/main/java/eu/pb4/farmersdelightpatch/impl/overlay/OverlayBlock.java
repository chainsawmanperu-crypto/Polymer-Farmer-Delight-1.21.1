package eu.pb4.farmersdelightpatch.impl.overlay;

import eu.pb4.factorytools.api.block.FactoryBlock;
import eu.pb4.polymer.blocks.api.PolymerTexturedBlock;
import eu.pb4.polymer.virtualentity.api.ElementHolder;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

/**
 * Interface that is added to every Farmer's Delight block class (by Mixin, see {@code BlockOverlayMixin}) and to our own
 * {@code Plain*} block subclasses. Everything is delegated to the {@link FactoryBlock} registered for the block in
 * {@link Overlays}; those objects are never registered as real blocks, they are only strategy objects.
 */
public interface OverlayBlock extends FactoryBlock, PolymerTexturedBlock {
    private FactoryBlock fdPatch$overlay() {
        return Overlays.block((Block) this);
    }

    @Override
    default BlockState getPolymerBlockState(BlockState state) {
        if (Overlays.rawShapes()) {
            return state;
        }
        return this.fdPatch$overlay().getPolymerBlockState(state);
    }

    @Override
    default BlockState getPolymerBlockState(BlockState state, @Nullable ServerPlayerEntity player) {
        if (Overlays.rawShapes()) {
            return state;
        }
        return this.fdPatch$overlay().getPolymerBlockState(state, player);
    }

    @Override
    default BlockState getPolymerBreakEventBlockState(BlockState state, ServerPlayerEntity player) {
        return BreakEffects.stateFor(state);
    }

    @Override
    default boolean forceLightUpdates(BlockState blockState) {
        return this.fdPatch$overlay().forceLightUpdates(blockState);
    }

    @Override
    default boolean handleMiningOnServer(ItemStack tool, BlockState state, BlockPos pos, ServerPlayerEntity player) {
        return this.fdPatch$overlay().handleMiningOnServer(tool, state, pos, player);
    }

    @Override
    default @Nullable ElementHolder createElementHolder(ServerWorld world, BlockPos pos, BlockState initialBlockState) {
        return this.fdPatch$overlay().createElementHolder(world, pos, initialBlockState);
    }

    @Override
    default Vec3d getElementHolderOffset(ServerWorld world, BlockPos pos, BlockState initialBlockState) {
        return this.fdPatch$overlay().getElementHolderOffset(world, pos, initialBlockState);
    }

    @Override
    default boolean tickElementHolder(ServerWorld world, BlockPos pos, BlockState initialBlockState) {
        return this.fdPatch$overlay().tickElementHolder(world, pos, initialBlockState);
    }
}
