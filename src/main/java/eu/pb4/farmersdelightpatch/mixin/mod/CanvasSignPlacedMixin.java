package eu.pb4.farmersdelightpatch.mixin.mod;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.block.state.CanvasSign;

@Mixin(Block.class)
public abstract class CanvasSignPlacedMixin {
    /**
     * The canvas signs with a dark background are shown as a different placeholder block than their light variants.
     * After placing one, the block entity data is sent again so the text is not lost when the client swaps blocks.
     * (The canvas sign classes do not override {@code onPlaced}, so the hook sits in {@code Block} itself.)
     */
    @Inject(method = "onPlaced", at = @At("TAIL"))
    private void fdPatch$resyncCanvasSign(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack, CallbackInfo ci) {
        if ((Object) this instanceof CanvasSign sign && sign.isDarkBackground()
                && placer instanceof ServerPlayerEntity player
                && world.getBlockEntity(pos) != null) {
            var packet = world.getBlockEntity(pos).toUpdatePacket();
            if (packet != null) {
                player.networkHandler.sendPacket(packet);
            }
        }
    }
}
