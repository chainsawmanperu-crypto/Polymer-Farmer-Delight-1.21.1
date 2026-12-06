package eu.pb4.farmersdelightpatch.impl.model;

import eu.pb4.factorytools.api.resourcepack.BaseItemProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Creates (and caches) item stacks that render a given model file on a vanilla client,
 * using the "custom model data" mechanism that Polymer 0.9.19 supports.
 * <p>
 * Replaces {@code ItemDisplayElementUtil.getModel(Identifier)} from newer FactoryTools versions.
 */
public final class ModelItems {
    private static final Map<Identifier, ItemStack> CACHE = new HashMap<>();

    private ModelItems() {
    }

    public static synchronized ItemStack getModel(Identifier modelId) {
        return CACHE.computeIfAbsent(modelId, BaseItemProvider::requestModel);
    }
}
