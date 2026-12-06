package eu.pb4.farmersdelightpatch.mixin.mod;

import eu.pb4.factorytools.api.block.BlockEntityExtraListener;
import eu.pb4.farmersdelightpatch.impl.model.ModelSyncable;
import eu.pb4.farmersdelightpatch.impl.model.SkilletModel;
import eu.pb4.farmersdelightpatch.impl.util.ServerParticles;
import eu.pb4.polymer.virtualentity.api.attachment.BlockAwareAttachment;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.particle.ParticleEffect;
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
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.block.entity.SkilletBlockEntity;
import vectorwing.farmersdelight.common.block.entity.SyncedBlockEntity;
import vectorwing.farmersdelight.refabricated.inventory.ItemStackHandler;

@Mixin(SkilletBlockEntity.class)
public abstract class SkilletBlockEntityMixin extends SyncedBlockEntity implements BlockEntityExtraListener, ModelSyncable {
    @Shadow
    @Final
    private ItemStackHandler inventory;

    @Shadow
    public static void animationTick(World level, BlockPos pos, BlockState state, SkilletBlockEntity skillet) {
    }

    @Unique
    @Nullable
    private SkilletModel fdPatch$model = null;

    public SkilletBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
            this.fdPatch$model.setItem(this.inventory.getStackInSlot(0));
        }
    }

    @Override
    public void onListenerUpdate(WorldChunk chunk) {
        var attachment = BlockAwareAttachment.get(chunk, this.pos);
        if (attachment != null && attachment.holder() instanceof SkilletModel model) {
            this.fdPatch$model = model;
            this.fdPatch$syncModel();
        }
    }

    @Inject(method = "cookingTick", at = @At("HEAD"))
    private static void fdPatch$animateOnServer(World level, BlockPos pos, BlockState state, SkilletBlockEntity skillet, CallbackInfo ci) {
        animationTick(level, pos, state, skillet);
    }

    @Redirect(method = "animationTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V"))
    private static void fdPatch$serverParticles(World world, ParticleEffect effect, double x, double y, double z, double vx, double vy, double vz) {
        ServerParticles.spawn(world, effect, x, y, z, vx, vy, vz);
    }
}
