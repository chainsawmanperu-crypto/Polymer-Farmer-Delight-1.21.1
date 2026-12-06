package eu.pb4.farmersdelightpatch.mixin.mod;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vectorwing.farmersdelight.common.registry.ModBlockEntityTypes;

/**
 * The canvas sign block entities are sent to the client as the vanilla (hanging) sign block entities, so the sign
 * text renders. Chunk data is built by {@code ChunkData.BlockEntityData.of(BlockEntity)}.
 */
@Mixin(targets = "net.minecraft.network.packet.s2c.play.ChunkData$BlockEntityData")
public abstract class BlockEntityDataMixin {
    @ModifyExpressionValue(method = "of", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/entity/BlockEntity;getType()Lnet/minecraft/block/entity/BlockEntityType;"))
    private static BlockEntityType<?> fdPatch$swapSignType(BlockEntityType<?> type) {
        if (type == ModBlockEntityTypes.CANVAS_SIGN.get()) {
            return BlockEntityType.SIGN;
        } else if (type == ModBlockEntityTypes.HANGING_CANVAS_SIGN.get()) {
            return BlockEntityType.HANGING_SIGN;
        }
        return type;
    }
}
