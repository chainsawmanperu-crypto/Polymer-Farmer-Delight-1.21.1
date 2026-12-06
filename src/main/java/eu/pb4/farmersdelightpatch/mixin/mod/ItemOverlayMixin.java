package eu.pb4.farmersdelightpatch.mixin.mod;

import eu.pb4.farmersdelightpatch.impl.overlay.OverlayItem;
import org.spongepowered.asm.mixin.Mixin;
import vectorwing.farmersdelight.common.item.*;

/**
 * Adds {@link OverlayItem} to every Farmer's Delight item class that directly extends a vanilla class.
 * The anonymous items in ModItems are handled by {@link AnonymousItemOverlayMixin}.
 */
@Mixin({
        ConsumableItem.class,
        CookingPotItem.class,
        FoodItem.class,
        FuelBlockItem.class,
        FuelItem.class,
        HandCookedItem.class,
        HorseFeedItem.class,
        KnifeItem.class,
        MushroomColonyItem.class,
        PlaceableItem.class,
        RiceItem.class,
        RopeItem.class,
        RottenTomatoItem.class,
        SkilletItem.class
})
public abstract class ItemOverlayMixin implements OverlayItem {
}
