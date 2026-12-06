package eu.pb4.farmersdelightpatch.mixin.mod;

import eu.pb4.factorytools.api.block.BlockEntityExtraListener;
import eu.pb4.farmersdelightpatch.impl.model.ModelSyncable;
import eu.pb4.farmersdelightpatch.impl.model.StoveModel;
import eu.pb4.polymer.virtualentity.api.attachment.BlockAwareAttachment;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.block.entity.AbstractStoveBlockEntity;
import vectorwing.farmersdelight.common.block.entity.StoveBlockEntity;
import vectorwing.farmersdelight.refabricated.inventory.ItemStackHandler;

@Mixin(AbstractStoveBlockEntity.class)
public abstract class StoveBlockEntityMixin extends BlockEntity implements BlockEntityExtraListener, ModelSyncable {
    @Shadow
    @Final
    private ItemStackHandler items;

    @Unique
    @Nullable
    private StoveModel fdPatch$model = null;

    public StoveBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void fdPatch$syncModel() {
        if (this.fdPatch$model != null) {
            for (int i = 0; i < this.items.getSlotCount(); i++) {
                this.fdPatch$model.setItem(i, this.items.getStackInSlot(i));
            }
        }
    }

    @Override
    public void onListenerUpdate(WorldChunk chunk) {
        var attachment = BlockAwareAttachment.get(chunk, this.pos);
        if (attachment != null && attachment.holder() instanceof StoveModel model) {
            this.fdPatch$model = model;
            this.fdPatch$syncModel();
        }
    }

    /**
     * The stove has no "inventory changed" hook in this version, so the model is synchronised every server tick
     * (cheap: unchanged stacks are skipped by the model). The client only particle ticker is also run here.
     */
    @Inject(method = "serverTick", at = @At("HEAD"))
    private static void fdPatch$tick(World level, BlockPos pos, BlockState state, AbstractStoveBlockEntity stove, CallbackInfo ci) {
        ((ModelSyncable) stove).fdPatch$syncModel();
        if (stove instanceof StoveBlockEntity stoveEntity && state.get(Properties.LIT)) {
            StoveBlockEntity.particleTick(level, pos, state, stoveEntity);
        }
    }
}
