package eu.pb4.farmersdelightpatch.mixin.mod;

import org.spongepowered.asm.mixin.Mixin;

/**
 * Intentionally empty: it only makes {@code ModItems} a Mixin target so that the
 * {@link eu.pb4.farmersdelightpatch.mixin.plugin.PatchMixinPlugin} gets to rewrite its constructor calls.
 */
@Mixin(targets = "vectorwing.farmersdelight.common.registry.ModItems")
public abstract class ModItemsMixin {
}
