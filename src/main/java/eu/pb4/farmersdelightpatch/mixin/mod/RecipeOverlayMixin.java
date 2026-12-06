package eu.pb4.farmersdelightpatch.mixin.mod;

import eu.pb4.polymer.core.api.item.PolymerRecipe;
import org.spongepowered.asm.mixin.Mixin;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.crafting.DoughRecipe;
import vectorwing.farmersdelight.common.crafting.FoodServingRecipe;

/**
 * All four recipe types of Farmer's Delight use serializers a vanilla client does not know. Polymer drops
 * {@link PolymerRecipe}s (the default replacement is {@code null}) from the recipe synchronisation packet, so the
 * client never has to decode them. The recipes keep working on the server.
 */
@Mixin({CookingPotRecipe.class, CuttingBoardRecipe.class, DoughRecipe.class, FoodServingRecipe.class})
public abstract class RecipeOverlayMixin implements PolymerRecipe {
}
