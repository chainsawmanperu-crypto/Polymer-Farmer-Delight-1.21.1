package eu.pb4.farmersdelightpatch.impl;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Polymer's resource pack auto host ships <b>disabled</b> (outside of development environments), so a vanilla client
 * is never offered the resource pack and sees plain placeholder blocks. Without the pack this patch is useless, so
 * it turns the auto host on at startup.
 * <p>
 * Opt out with {@code "enable_polymer_autohost": false} in {@code config/farmers-delight-polymer-patch.json}.
 */
public final class AutoHostSetup {
    private static final String OWN_CONFIG = "farmers-delight-polymer-patch.json";
    private static final String OPTION = "enable_polymer_autohost";

    private AutoHostSetup() {
    }

    public static void run() {
        try {
            var loader = FabricLoader.getInstance();
            var gson = new GsonBuilder().setPrettyPrinting().create();
            var configDir = loader.getConfigDir();

            // Our own (tiny) config, created on first start so people can find the switch.
            var ownPath = configDir.resolve(OWN_CONFIG);
            var own = read(ownPath);
            if (!own.has(OPTION)) {
                own.addProperty("_c1", "true: turn on Polymer's resource pack auto host (it is off by default). Vanilla players need the pack to see Farmer's Delight.");
                own.addProperty(OPTION, true);
                write(ownPath, gson.toJson(own));
            }
            if (!own.get(OPTION).getAsBoolean()) {
                return;
            }

            if (!loader.isModLoaded("polymer-autohost")) {
                FarmersDelightPolymerPatch.LOGGER.warn("polymer-autohost is not installed: players will NOT be offered the resource pack. "
                        + "Install the full 'polymer' mod (it bundles autohost) or host the pack yourself.");
                return;
            }

            var hostPath = configDir.resolve("polymer").resolve("auto-host.json");
            var host = read(hostPath);
            if (host.has("enabled") && host.get("enabled").getAsBoolean()) {
                return;
            }
            host.addProperty("enabled", true);
            write(hostPath, gson.toJson(host));
            FarmersDelightPolymerPatch.LOGGER.info("Enabled Polymer's resource pack auto host ({}). "
                    + "Set \"{}\": false in config/{} to keep it off.", hostPath.getFileName(), OPTION, OWN_CONFIG);
        } catch (Exception e) {
            FarmersDelightPolymerPatch.LOGGER.warn("Could not check/enable Polymer's resource pack auto host. "
                    + "Set \"enabled\": true in config/polymer/auto-host.json yourself.", e);
        }
    }

    private static JsonObject read(Path path) {
        try {
            if (Files.isRegularFile(path)) {
                var element = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8));
                if (element.isJsonObject()) {
                    return element.getAsJsonObject();
                }
            }
        } catch (Exception e) {
            FarmersDelightPolymerPatch.LOGGER.warn("Could not read {}", path, e);
        }
        return new JsonObject();
    }

    private static void write(Path path, String json) throws java.io.IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(path, json, StandardCharsets.UTF_8);
    }
}
