package eu.pb4.farmersdelightpatch.impl.overlay;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Describes how a (server side only) item is represented on a vanilla client.
 * <p>
 * Polymer 0.9.19 has no "overlay" registration API (it was added much later), so this is our own replacement:
 * instances are stored in {@link Overlays} and queried by {@link OverlayItem}, which is injected into the
 * Farmer's Delight item classes through Mixin.
 */
public interface ItemOverlay {
    /**
     * Vanilla item used on the client.
     */
    Item clientItem(ItemStack stack, @Nullable ServerPlayerEntity player);

    /**
     * Custom model data value that selects the generated model, or -1.
     */
    int customModelData(ItemStack stack, @Nullable ServerPlayerEntity player);

    /**
     * Last chance to tweak the stack that is sent to the client.
     */
    default ItemStack modifyClientStack(ItemStack clientStack, ItemStack serverStack, @Nullable ServerPlayerEntity player) {
        return clientStack;
    }
}
