package eu.pb4.farmersdelightpatch.impl.res;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import eu.pb4.farmersdelightpatch.impl.FarmersDelightPolymerPatch;
import eu.pb4.polymer.resourcepack.api.AssetPaths;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import eu.pb4.polymer.resourcepack.api.ResourcePackBuilder;
import net.minecraft.util.DyeColor;

import java.nio.charset.StandardCharsets;

import static eu.pb4.farmersdelightpatch.impl.FarmersDelightPolymerPatch.id;

/**
 * Generates everything that is not simply copied from the mods' assets:
 * the canvas sign models/atlas entries and patches to some of the original models.
 * <p>
 * The original patch used {@code polymer-resource-pack-extras} (typed asset classes), which does not exist for
 * 1.21.1, so plain Gson is used here.
 */
public class ResourcePackGenerator {
    private static final double SIGN_EXTENSION = 0.04;
    private static final double SAFETY_NET_OFFSET_Y = 7;

    public static void setup() {
        PolymerResourcePackUtils.RESOURCE_PACK_CREATION_EVENT.register(ResourcePackGenerator::build);
        UiResourceCreator.setup();
    }

    private static void build(ResourcePackBuilder builder) {
        builder.addWriteConverter((path, bytes) -> {
            try {
                if (path.equals("assets/farmersdelight/models/item/skillet.json")) {
                    // The skillet model uses a "cooking" predicate that only exists in the mod; drop it.
                    var json = parse(bytes);
                    json.remove("overrides");
                    return write(json);
                } else if (path.equals("assets/farmersdelight/models/item/skillet_cooking.json")) {
                    // builtin/entity can not be rendered without the mod, so show the plain skillet.
                    var json = new JsonObject();
                    json.addProperty("parent", "farmersdelight:item/skillet");
                    return write(json);
                } else if (path.startsWith("assets/farmers-delight-patch/models/block/template_")) {
                    return write(growElements(parse(bytes), SIGN_EXTENSION));
                } else if (path.equals("assets/farmersdelight/models/block/safety_net.json")) {
                    return write(offsetElements(parse(bytes), 0, SAFETY_NET_OFFSET_Y, 0));
                }
            } catch (Throwable e) {
                FarmersDelightPolymerPatch.LOGGER.error("Failed to patch resource {}", path, e);
            }
            return bytes;
        });

        var atlas = new JsonArray();
        {
            var directory = new JsonObject();
            directory.addProperty("type", "directory");
            directory.addProperty("source", "sgui/elements");
            directory.addProperty("prefix", "sgui/elements/");
            atlas.add(directory);
        }

        createCanvasModel(builder, "", "", atlas);
        for (var color : DyeColor.values()) {
            createCanvasModel(builder, "_" + color.getName(), color.getName() + "_", atlas);
        }

        var root = new JsonObject();
        root.add("sources", atlas);
        builder.addData("assets/minecraft/atlases/blocks.json", write(root));
    }

    private static void createCanvasModel(ResourcePackBuilder builder, String suffix, String prefix, JsonArray atlas) {
        var textureRegular = "farmersdelight:entity/signs/canvas" + suffix;
        var textureHanging = "farmersdelight:entity/signs/hanging/canvas" + suffix;

        atlas.add(single(textureRegular));
        atlas.add(single(textureHanging));

        builder.addData(AssetPaths.blockModel(id(prefix + "canvas_sign")), signModel("template_sign", textureRegular));
        builder.addData(AssetPaths.blockModel(id(prefix + "canvas_wall_sign")), signModel("template_wall_sign", textureRegular));
        builder.addData(AssetPaths.blockModel(id(prefix + "hanging_canvas_sign")), signModel("template_hanging_sign", textureHanging));
        builder.addData(AssetPaths.blockModel(id(prefix + "wall_hanging_canvas_sign")), signModel("template_wall_hanging_sign", textureHanging));
    }

    private static JsonObject single(String resource) {
        var source = new JsonObject();
        source.addProperty("type", "single");
        source.addProperty("resource", resource);
        return source;
    }

    private static byte[] signModel(String template, String texture) {
        var model = new JsonObject();
        model.addProperty("parent", id("block/" + template).toString());
        var textures = new JsonObject();
        textures.addProperty("sign", texture);
        model.add("textures", textures);
        return write(model);
    }

    private static JsonObject growElements(JsonObject model, double amount) {
        if (model.has("elements")) {
            for (JsonElement e : model.getAsJsonArray("elements")) {
                var element = e.getAsJsonObject();
                shift(element.getAsJsonArray("from"), -amount, -amount, -amount);
                shift(element.getAsJsonArray("to"), amount, amount, amount);
            }
        }
        return model;
    }

    private static JsonObject offsetElements(JsonObject model, double x, double y, double z) {
        if (model.has("elements")) {
            for (JsonElement e : model.getAsJsonArray("elements")) {
                var element = e.getAsJsonObject();
                shift(element.getAsJsonArray("from"), x, y, z);
                shift(element.getAsJsonArray("to"), x, y, z);
            }
        }
        return model;
    }

    private static void shift(JsonArray array, double x, double y, double z) {
        var values = new double[]{x, y, z};
        for (int i = 0; i < 3; i++) {
            array.set(i, new com.google.gson.JsonPrimitive(array.get(i).getAsDouble() + values[i]));
        }
    }

    private static JsonObject parse(byte[] bytes) {
        return JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static byte[] write(JsonObject json) {
        return json.toString().getBytes(StandardCharsets.UTF_8);
    }
}
