package eu.pb4.farmersdelightpatch.mixin.mod;

import eu.pb4.farmersdelightpatch.impl.util.BounceHelper;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.block.SafetyNetBlock;

@Mixin(SafetyNetBlock.class)
public abstract class SafetyNetBlockMixin {
    /**
     * Players move on their own (client side), the server can not make them bounce. Farmer's Delight bounces entities
     * on the server only, which works for mobs; players are told to bounce with a velocity packet.
     */
    @Inject(method = "onLandedUpon", at = @At("HEAD"))
    private void fdPatch$bouncePlayer(World world, BlockState state, BlockPos pos, Entity entity, float fallDistance, CallbackInfo ci) {
        if (entity instanceof ServerPlayerEntity player && !player.isSneaking() && fallDistance > 0) {
            BounceHelper.bouncePlayer(player, fallDistance);
        }
    }
}
