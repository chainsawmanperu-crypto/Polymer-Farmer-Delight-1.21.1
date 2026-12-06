package eu.pb4.farmersdelightpatch.mixin.mod;

import eu.pb4.farmersdelightpatch.impl.overlay.OverlayEffect;
import org.spongepowered.asm.mixin.Mixin;
import vectorwing.farmersdelight.common.effect.ComfortEffect;
import vectorwing.farmersdelight.common.effect.NourishmentEffect;

@Mixin({ComfortEffect.class, NourishmentEffect.class})
public abstract class EffectOverlayMixin implements OverlayEffect {
}
