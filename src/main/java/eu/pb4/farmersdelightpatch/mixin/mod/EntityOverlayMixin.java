package eu.pb4.farmersdelightpatch.mixin.mod;

import eu.pb4.farmersdelightpatch.impl.overlay.OverlayEntity;
import org.spongepowered.asm.mixin.Mixin;
import vectorwing.farmersdelight.common.entity.RottenTomatoEntity;

@Mixin(RottenTomatoEntity.class)
public abstract class EntityOverlayMixin implements OverlayEntity {
}
