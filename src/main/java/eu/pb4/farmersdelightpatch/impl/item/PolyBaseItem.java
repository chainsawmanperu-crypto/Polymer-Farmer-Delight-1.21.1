package eu.pb4.farmersdelightpatch.impl.item;

import eu.pb4.farmersdelightpatch.impl.overlay.ItemOverlay;
import eu.pb4.polymer.resourcepack.api.PolymerModelData;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Default look of every Farmer's Delight item: a trial key with a custom model data value
 * that selects the original item model from the generated resource pack.
 */
public record PolyBaseItem(PolymerModelData model) implements ItemOverlay {
    public static final Item BASE_ITEM = Items.TRIAL_KEY;

    @Override
    public Item clientItem(ItemStack stack, @Nullable ServerPlayerEntity player) {
        return BASE_ITEM;
    }

    @Override
    public int customModelData(ItemStack stack, @Nullable ServerPlayerEntity player) {
        return this.model.value();
    }
}
