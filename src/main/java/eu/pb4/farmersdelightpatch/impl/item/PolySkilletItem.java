package eu.pb4.farmersdelightpatch.impl.item;

import eu.pb4.farmersdelightpatch.impl.overlay.ItemOverlay;
import eu.pb4.polymer.resourcepack.api.PolymerModelData;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.registry.ModDataComponents;

/**
 * The skillet shows the cooking progress through the durability bar while it is being used. The original
 * (newer version) swapped to a special item model, which is not possible with the models of 1.21.1.
 */
public record PolySkilletItem(PolymerModelData model) implements ItemOverlay {
    @Override
    public Item clientItem(ItemStack stack, @Nullable ServerPlayerEntity player) {
        return PolyBaseItem.BASE_ITEM;
    }

    @Override
    public int customModelData(ItemStack stack, @Nullable ServerPlayerEntity player) {
        return this.model.value();
    }

    @Override
    public ItemStack modifyClientStack(ItemStack clientStack, ItemStack serverStack, @Nullable ServerPlayerEntity player) {
        if (player != null && serverStack.contains(ModDataComponents.COOKING_TIME_LENGTH.get()) && player.isUsingItem()) {
            int used = player.getItemUseTime();
            int max = used + player.getItemUseTimeLeft();
            clientStack.set(DataComponentTypes.MAX_DAMAGE, Math.max(max, 1));
            clientStack.set(DataComponentTypes.DAMAGE, Math.min(used, Math.max(max, 1)));
        }
        return clientStack;
    }
}
