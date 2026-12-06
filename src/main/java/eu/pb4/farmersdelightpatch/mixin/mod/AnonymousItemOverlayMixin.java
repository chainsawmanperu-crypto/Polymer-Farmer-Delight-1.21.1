package eu.pb4.farmersdelightpatch.mixin.mod;

import eu.pb4.farmersdelightpatch.impl.overlay.OverlayItem;
import org.spongepowered.asm.mixin.Mixin;

/**
 * {@code ModItems} creates two items as anonymous subclasses of vanilla item classes: the tomato seeds
 * ({@code ModItems$1}, a seed item that also maps the tomato crop blocks) and the hidden debug pumpkin pie
 * ({@code ModItems$2}). Their constructor calls can not be redirected to a {@code Plain*} class, so they get the
 * overlay interface directly.
 */
@Mixin(targets = {
        "vectorwing.farmersdelight.common.registry.ModItems$1",
        "vectorwing.farmersdelight.common.registry.ModItems$2"
})
public abstract class AnonymousItemOverlayMixin implements OverlayItem {
}
