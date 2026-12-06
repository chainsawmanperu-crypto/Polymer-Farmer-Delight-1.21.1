package eu.pb4.farmersdelightpatch.impl.res;

import eu.pb4.farmersdelightpatch.impl.FarmersDelightPolymerPatch;
import eu.pb4.polymer.common.api.PolymerCommonUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Helpers to read assets from the loaded mods (and from the vanilla client jar, if available).
 */
public class ResourceUtils {

    public static BufferedImage getTexture(Identifier identifier) {
        try (var stream = getJarStream("assets/" + identifier.getNamespace() + "/textures/" + identifier.getPath() + ".png")) {
            if (stream == null) {
                throw new IOException("Texture not found");
            }
            return ImageIO.read(stream);
        } catch (Throwable e) {
            FarmersDelightPolymerPatch.LOGGER.error("Failed to load texture '{}'", identifier, e);
            return new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        }
    }

    public static InputStream getJarStream(String jarPath) throws IOException {
        var path = findAsset(jarPath);
        return path != null ? Files.newInputStream(path) : null;
    }

    public static Path findAsset(String jarPath) {
        for (var mod : FabricLoader.getInstance().getAllMods()) {
            for (var basePath : mod.getRootPaths()) {
                var path = basePath.resolve(jarPath);
                if (Files.exists(path)) {
                    return path;
                }
            }
        }
        try {
            var root = PolymerCommonUtils.getClientJarRoot();
            if (root != null) {
                var path = root.resolve(jarPath);
                if (Files.exists(path)) {
                    return path;
                }
            }
        } catch (Throwable ignored) {
            // The client jar can not be downloaded without network access; only vanilla assets are affected.
        }
        return null;
    }
}
