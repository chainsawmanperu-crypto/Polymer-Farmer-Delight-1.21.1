package eu.pb4.farmersdelightpatch.mixin.mod;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vectorwing.farmersdelight.common.Configuration;

@Mixin(value = Configuration.class, remap = false)
public abstract class ConfigurationMixin {
    /**
     * Polymer builds item tooltips on the server (to send them to vanilla clients), and Farmer's Delight reads its
     * client-only configuration while doing so. On a dedicated server that configuration would not exist (null),
     * so it is created as if the environment was a client.
     */
    @Redirect(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/fabricmc/loader/api/FabricLoader;getEnvironmentType()Lnet/fabricmc/api/EnvType;"))
    private static EnvType fdPatch$pretendClient(FabricLoader loader) {
        return EnvType.CLIENT;
    }
}
