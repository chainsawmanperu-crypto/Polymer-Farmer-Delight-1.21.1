package eu.pb4.farmersdelightpatch.mixin.mod;

import eu.pb4.farmersdelightpatch.impl.util.ServerParticles;
import net.minecraft.block.BlockState;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;

@Mixin(CookingPotBlockEntity.class)
public abstract class CookingPotBlockEntityMixin {
    @Shadow
    public static void animationTick(World level, BlockPos pos, BlockState state, CookingPotBlockEntity cookingPot) {
    }

    /**
     * The animation (bubbles, steam) is a client only ticker, so it is run by the server ticker instead.
     */
    @Inject(method = "cookingTick", at = @At("HEAD"))
    private static void fdPatch$animateOnServer(World level, BlockPos pos, BlockState state, CookingPotBlockEntity cookingPot, CallbackInfo ci) {
        animationTick(level, pos, state, cookingPot);
    }

    @Redirect(method = "animationTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V"))
    private static void fdPatch$serverParticles(World world, ParticleEffect effect, double x, double y, double z, double vx, double vy, double vz) {
        ServerParticles.spawn(world, effect, x, y, z, vx, vy, vz);
    }
}
