package eu.pb4.farmersdelightpatch.impl.overlay;

import eu.pb4.polymer.core.api.entity.PolymerEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Added by Mixin to Farmer's Delight entities (only the thrown rotten tomato exists). Vanilla clients see a snowball,
 * the carried item stack is converted by {@link OverlayItem}, so the snowball renders the tomato model.
 */
public interface OverlayEntity extends PolymerEntity {
    @Override
    default EntityType<?> getPolymerEntityType(ServerPlayerEntity player) {
        return EntityType.SNOWBALL;
    }
}
