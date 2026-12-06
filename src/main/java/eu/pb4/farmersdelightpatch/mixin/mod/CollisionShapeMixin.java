package eu.pb4.farmersdelightpatch.mixin.mod;

import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.block.CookingPotBlock;
import vectorwing.farmersdelight.common.block.SkilletBlock;

/**
 * Both blocks have a taller collision shape while they sit on a tray. The vanilla client only knows the
 * placeholder block it is shown, so a collision shape that differs from the outline would make the player
 * stutter. The outline shape is used for collisions instead.
 */
@Mixin({CookingPotBlock.class, SkilletBlock.class})
public abstract class CollisionShapeMixin {
    @Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true)
    private void fdPatch$useOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context, CallbackInfoReturnable<VoxelShape> cir) {
        cir.setReturnValue(state.getOutlineShape(world, pos, context));
    }
}
