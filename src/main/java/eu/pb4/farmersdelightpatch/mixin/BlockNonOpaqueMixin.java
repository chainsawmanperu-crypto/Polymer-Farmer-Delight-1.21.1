package eu.pb4.farmersdelightpatch.mixin;

import eu.pb4.farmersdelightpatch.impl.overlay.OverlayBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public abstract class BlockNonOpaqueMixin {
    /**
     * Farmer's Delight blocks are shown to the client as other blocks / virtual entities. If the server thought they
     * are opaque, it would calculate no light inside them and the models would render black. This runs right
     * before the block states (which copy the "opaque" flag) are created.
     */
    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/state/StateManager$Builder;build(Ljava/util/function/Function;Lnet/minecraft/state/StateManager$Factory;)Lnet/minecraft/state/StateManager;"))
    private void fdPatch$nonOpaque(AbstractBlock.Settings settings, CallbackInfo ci) {
        if ((Object) this instanceof OverlayBlock) {
            settings.nonOpaque();
        }
    }
}
