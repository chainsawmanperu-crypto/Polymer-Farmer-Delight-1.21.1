package eu.pb4.farmersdelightpatch.mixin.mod;

import eu.pb4.factorytools.api.block.BlockEntityExtraListener;
import eu.pb4.farmersdelightpatch.impl.model.CuttingBoardModel;
import eu.pb4.farmersdelightpatch.impl.model.ModelSyncable;
import eu.pb4.polymer.virtualentity.api.attachment.BlockAwareAttachment;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.block.entity.SyncedBlockEntity;
import vectorwing.farmersdelight.refabricated.inventory.ItemStackHandler;

@Mixin(CuttingBoardBlockEntity.class)
public abstract class CuttingBoardBlockEntityMixin extends SyncedBlockEntity implements BlockEntityExtraListener, ModelSyncable {
    @Shadow
    @Final
    private ItemStackHandler inventory;

    @Shadow
    public abstract boolean isItemCarvingBoard();

    @Unique
    @Nullable
    private CuttingBoardModel fdPatch$model = null;

    public CuttingBoardBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void inventoryChanged() {
        super.inventoryChanged();
        this.fdPatch$syncModel();
    }

    @Override
    public void fdPatch$syncModel() {
        if (this.fdPatch$model != null) {
            this.fdPatch$model.setItem(this.inventory.getStackInSlot(0), this.isItemCarvingBoard());
        }
    }

    /**
     * The "carved" flag is set after the tool was inserted (and the model was updated), so it has to be applied here.
     */
    @Inject(method = "carveToolOnBoard", at = @At(value = "FIELD", target = "Lvectorwing/farmersdelight/common/block/entity/CuttingBoardBlockEntity;isItemCarvingBoard:Z"))
    private void fdPatch$showCarvedTool(ItemStack tool, CallbackInfoReturnable<Boolean> cir) {
        if (this.fdPatch$model != null) {
            this.fdPatch$model.setItem(this.inventory.getStackInSlot(0), true);
        }
    }

    @Override
    public void onListenerUpdate(WorldChunk chunk) {
        var attachment = BlockAwareAttachment.get(chunk, this.pos);
        if (attachment != null && attachment.holder() instanceof CuttingBoardModel model) {
            this.fdPatch$model = model;
            this.fdPatch$syncModel();
        }
    }
}
