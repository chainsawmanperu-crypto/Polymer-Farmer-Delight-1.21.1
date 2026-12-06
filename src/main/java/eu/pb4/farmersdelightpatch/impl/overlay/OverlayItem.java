package eu.pb4.farmersdelightpatch.impl.overlay;

import eu.pb4.polymer.core.api.item.PolymerItem;
import eu.pb4.polymer.core.api.item.PolymerItemUtils;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Interface that is added to every Farmer's Delight item class (by Mixin, see {@code ItemOverlayMixin}) and to our own
 * {@code Plain*} item subclasses. All behaviour is delegated to the {@link ItemOverlay} registered in {@link Overlays}.
 */
public interface OverlayItem extends PolymerItem {
    @Override
    default Item getPolymerItem(ItemStack itemStack, @Nullable ServerPlayerEntity player) {
        return Overlays.item((Item) this).clientItem(itemStack, player);
    }

    @Override
    default int getPolymerCustomModelData(ItemStack itemStack, @Nullable ServerPlayerEntity player) {
        return Overlays.item((Item) this).customModelData(itemStack, player);
    }

    @Override
    default ItemStack getPolymerItemStack(ItemStack itemStack, TooltipType tooltipType, RegistryWrapper.WrapperLookup lookup, @Nullable ServerPlayerEntity player) {
        var out = PolymerItemUtils.createItemStack(itemStack, tooltipType, lookup, player);
        return Overlays.item((Item) this).modifyClientStack(out, itemStack, player);
    }
}
