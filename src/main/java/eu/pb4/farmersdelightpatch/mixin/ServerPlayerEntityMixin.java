package eu.pb4.farmersdelightpatch.mixin;

import eu.pb4.farmersdelightpatch.impl.ui.CookingPotUi;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu;

import java.util.OptionalInt;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityMixin {
    /**
     * The real cooking pot menu can not be opened for a vanilla client (its screen handler type is not known to it).
     * The menu is still created, because it carries all the slots and their rules, and the sgui based screen
     * is opened on top of it instead.
     */
    @Inject(method = "openHandledScreen", at = @At("HEAD"), cancellable = true)
    private void fdPatch$openCustomCookingPotScreen(NamedScreenHandlerFactory factory, CallbackInfoReturnable<OptionalInt> cir) {
        if (factory instanceof CookingPotBlockEntity) {
            var player = (ServerPlayerEntity) (Object) this;
            if (factory.createMenu(0, player.getInventory(), player) instanceof CookingPotMenu menu) {
                new CookingPotUi(player, menu);
                cir.setReturnValue(OptionalInt.empty());
            }
        }
    }
}
