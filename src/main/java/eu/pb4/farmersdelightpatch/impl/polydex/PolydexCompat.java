package eu.pb4.farmersdelightpatch.impl.polydex;

import eu.pb4.sgui.api.elements.GuiElement;
import net.minecraft.recipe.RecipeType;

/**
 * Placeholder for the optional Polydex integration of the original patch.
 * <p>
 * The recipe pages of the original are written against a much newer Polydex and Farmer's Delight recipe API
 * (recipes as plain data records). They are intentionally NOT ported in this first iteration instead of
 * guessing at the 1.21.1 Polydex API; the cooking pot UI simply shows no recipe button.
 */
public class PolydexCompat {
    public static void register() {
    }

    public static GuiElement getButton(RecipeType<?> type) {
        return GuiElement.EMPTY;
    }
}
