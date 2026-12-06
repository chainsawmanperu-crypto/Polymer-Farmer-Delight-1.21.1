package eu.pb4.farmersdelightpatch.impl;

import eu.pb4.polymer.rsm.api.RegistrySyncUtils;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import java.util.Map;
import java.util.TreeMap;

/**
 * Hides everything Farmer's Delight registers from Fabric's registry sync.
 * <p>
 * Players that run Fabric (with Fabric API) but not Farmer's Delight would otherwise be disconnected with
 * "Received N registry entries that are unknown to this client". Polymer already hides the objects it knows about
 * (blocks, items, entity types...), this covers every other registry entry in the {@code farmersdelight} namespace
 * (for example the canvas sign block entity types, which are deliberately not registered as Polymer block entities).
 */
public final class RegistryHiding {
    private static final String NAMESPACE = "farmersdelight";

    private RegistryHiding() {
    }

    /**
     * Marks one freshly created entry as server side only. Must be called before the registries are frozen.
     */
    @SuppressWarnings("unchecked")
    public static void hide(Registry<?> registry, Object entry) {
        if (entry != null) {
            RegistrySyncUtils.setServerEntry((Registry<Object>) registry, entry);
        }
    }

    /**
     * Safety net for registrations that did not go through Farmer's Delight's registration helper.
     */
    @SuppressWarnings("unchecked")
    public static void hideRemaining() {
        Map<String, Integer> hidden = new TreeMap<>();

        for (Registry<?> raw : Registries.REGISTRIES) {
            var registry = (Registry<Object>) raw;
            try {
                for (var id : registry.getIds()) {
                    if (!NAMESPACE.equals(id.getNamespace())) {
                        continue;
                    }
                    var entry = registry.get(id);
                    if (entry != null && !RegistrySyncUtils.isServerEntry(registry, entry)) {
                        RegistrySyncUtils.setServerEntry(registry, entry);
                        hidden.merge(registry.getKey().getValue().toString(), 1, Integer::sum);
                    }
                }
            } catch (RuntimeException e) {
                FarmersDelightPolymerPatch.LOGGER.warn("Could not hide Farmer's Delight entries of registry {}", registry.getKey().getValue(), e);
            }
        }

        if (!hidden.isEmpty()) {
            FarmersDelightPolymerPatch.LOGGER.info("Hid extra Farmer's Delight registry entries from Fabric's registry sync: {}", hidden);
        }
    }
}
