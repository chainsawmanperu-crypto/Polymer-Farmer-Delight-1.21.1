package eu.pb4.farmersdelightpatch.impl;

import eu.pb4.farmersdelightpatch.impl.polydex.PolydexCompat;
import eu.pb4.farmersdelightpatch.impl.res.GuiTextures;
import eu.pb4.farmersdelightpatch.impl.res.ResourcePackGenerator;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Backport of "Polymer Patch for Farmer's Delight" for Minecraft 1.21.1 / Polymer 0.9.19.
 * <p>
 * Original work: Copyright (C) Patbox, licensed under LGPL-3.0.
 * Farmer's Delight (Refabricated) is licensed under the MIT license by its authors.
 */
public class FarmersDelightPolymerPatch implements ModInitializer {
    public static final String MOD_ID = "farmers-delight-polymer-patch";
    /**
     * Namespace of the assets bundled by this mod (kept identical to the original patch).
     */
    public static final String ASSET_NAMESPACE = "farmers-delight-patch";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        // Both the original mod's assets (models, textures, sounds, lang) and ours are shipped in the generated pack.
        PolymerResourcePackUtils.addModAssets("farmersdelight");
        PolymerResourcePackUtils.addModAssets(MOD_ID);

        ResourcePackGenerator.setup();
        GuiTextures.register();
        PolydexCompat.register();

        AutoHostSetup.run();

        // Farmer's Delight is initialised before this mod (it is a dependency), so everything is registered by now.
        RegistryHiding.hideRemaining();
    }

    public static Identifier id(String path) {
        return Identifier.of(ASSET_NAMESPACE, path);
    }
}
