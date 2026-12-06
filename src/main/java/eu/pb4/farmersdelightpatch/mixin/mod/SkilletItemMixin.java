package eu.pb4.farmersdelightpatch.mixin.mod;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.item.SkilletItem;

@Mixin(SkilletItem.class)
public abstract class SkilletItemMixin {
    /**
     * The sizzle / flip sounds are only played when {@code level.isClientSide}, which is never true on a server.
     */
    @Redirect(method = "usageTick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/World;isClient:Z", opcode = Opcodes.GETFIELD))
    private boolean fdPatch$pretendClientSide(World world) {
        return true;
    }

    /**
     * The sound would normally be skipped for the player that triggered it (the client plays it itself), but this one
     * is played by the server, so every listener (including that player) has to receive it.
     */
    @Redirect(method = "usageTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundFromEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"))
    private void fdPatch$playForEveryone(World world, PlayerEntity source, Entity entity, SoundEvent sound, SoundCategory category, float volume, float pitch) {
        world.playSoundFromEntity(null, entity, sound, category, volume, pitch);
    }

    /**
     * The cooking progress bar of the held skillet is derived from the use time when the stack is sent to the client,
     * but the stack itself does not change, so the normal inventory synchronisation would never resend it.
     */
    @Inject(method = "usageTick", at = @At("HEAD"))
    private void fdPatch$refreshClientStack(World world, LivingEntity entity, ItemStack stack, int remainingUseTicks, CallbackInfo ci) {
        if (entity instanceof ServerPlayerEntity player) {
            int slot = player.getMainHandStack() == stack
                    ? PlayerScreenHandler.HOTBAR_START + player.getInventory().selectedSlot
                    : PlayerScreenHandler.OFFHAND_ID;
            player.networkHandler.sendPacket(new ScreenHandlerSlotUpdateS2CPacket(
                    player.playerScreenHandler.syncId, player.playerScreenHandler.nextRevision(), slot, stack.copy()));
        }
    }
}
