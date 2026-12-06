package eu.pb4.farmersdelightpatch.impl.model.generic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import eu.pb4.farmersdelightpatch.impl.FarmersDelightPolymerPatch;
import eu.pb4.farmersdelightpatch.impl.model.ModelItems;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Reads the block state JSON files of the original mod (variants and multipart) and maps every
 * server side block state to the list of models that should be displayed for it.
 * <p>
 * Reimplementation of the original patch's manager without {@code BlockStatePredicate}/Codec helpers whose
 * names differ between versions; it only uses Gson and the public {@link Property} API.
 */
public class BlockStateModelManager {
    private static final Map<BlockState, List<ModelGetter>> MAP = new HashMap<>();

    public static List<ModelGetter> get(BlockState state) {
        return MAP.getOrDefault(state, List.of());
    }

    public static void addBlock(Identifier identifier, Block block) {
        try {
            var container = FabricLoader.getInstance().getModContainer("farmersdelight").orElseThrow();
            var path = container.findPath("assets/" + identifier.getNamespace() + "/blockstates/" + identifier.getPath() + ".json").orElseThrow();
            var root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();

            if (root.has("variants")) {
                for (var entry : root.getAsJsonObject("variants").entrySet()) {
                    var predicate = parseVariantKey(block, entry.getKey());
                    if (predicate == null) {
                        continue;
                    }
                    var models = parseApply(entry.getValue());
                    for (var state : block.getStateManager().getStates()) {
                        if (predicate.test(state)) {
                            MAP.put(state, List.of(ModelGetter.of(models)));
                        }
                    }
                }
            }

            if (root.has("multipart")) {
                for (var partElement : root.getAsJsonArray("multipart")) {
                    var part = partElement.getAsJsonObject();
                    var predicate = part.has("when") ? parseWhen(block, part.getAsJsonObject("when")) : (Predicate<BlockState>) s -> true;
                    var getter = ModelGetter.of(parseApply(part.get("apply")));
                    for (var state : block.getStateManager().getStates()) {
                        if (predicate.test(state)) {
                            var list = new ArrayList<>(MAP.getOrDefault(state, List.of()));
                            list.add(getter);
                            MAP.put(state, list);
                        }
                    }
                }
            }
        } catch (Throwable e) {
            FarmersDelightPolymerPatch.LOGGER.warn("Failed to decode block state models for {}", identifier, e);
        }
    }

    private static Predicate<BlockState> parseVariantKey(Block block, String key) {
        Predicate<BlockState> out = s -> true;
        if (key.isEmpty() || key.equals("normal")) {
            return out;
        }
        for (var pair : key.split(",")) {
            var split = pair.split("=", 2);
            if (split.length != 2) {
                continue;
            }
            var prop = block.getStateManager().getProperty(split[0]);
            if (prop == null) {
                return null;
            }
            out = out.and(propertyMatches(prop, Set.of(split[1])));
        }
        return out;
    }

    private static Predicate<BlockState> parseWhen(Block block, JsonObject when) {
        if (when.has("OR")) {
            Predicate<BlockState> out = s -> false;
            for (var e : when.getAsJsonArray("OR")) {
                out = out.or(parseCondition(block, e.getAsJsonObject()));
            }
            return out;
        } else if (when.has("AND")) {
            Predicate<BlockState> out = s -> true;
            for (var e : when.getAsJsonArray("AND")) {
                out = out.and(parseCondition(block, e.getAsJsonObject()));
            }
            return out;
        }
        return parseCondition(block, when);
    }

    private static Predicate<BlockState> parseCondition(Block block, JsonObject condition) {
        Predicate<BlockState> out = s -> true;
        for (var entry : condition.entrySet()) {
            var prop = block.getStateManager().getProperty(entry.getKey());
            if (prop == null) {
                continue;
            }
            out = out.and(propertyMatches(prop, Set.of(entry.getValue().getAsString().split("\\|"))));
        }
        return out;
    }

    private static <T extends Comparable<T>> Predicate<BlockState> propertyMatches(Property<T> property, Set<String> accepted) {
        return state -> accepted.contains(property.name(state.get(property)));
    }

    private static List<ModelData> parseApply(JsonElement element) {
        var out = new ArrayList<ModelData>();
        if (element.isJsonArray()) {
            for (var e : (JsonArray) element) {
                out.add(parseVariant(e.getAsJsonObject()));
            }
        } else {
            out.add(parseVariant(element.getAsJsonObject()));
        }
        return out;
    }

    private static ModelData parseVariant(JsonObject object) {
        var model = Identifier.of(object.get("model").getAsString());
        int x = object.has("x") ? object.get("x").getAsInt() : 0;
        int y = object.has("y") ? object.get("y").getAsInt() : 0;
        int weight = object.has("weight") ? object.get("weight").getAsInt() : 1;
        return new ModelData(ModelItems.getModel(model), new Quaternionf()
                .rotateY(-MathHelper.RADIANS_PER_DEGREE * y)
                .rotateX(MathHelper.RADIANS_PER_DEGREE * x), Math.max(weight, 1));
    }

    public interface ModelGetter {
        ModelData getModel(Random random);

        static ModelGetter of(List<ModelData> data) {
            if (data.size() == 1) {
                var single = data.get(0);
                return random -> single;
            }
            int total = 0;
            for (var d : data) {
                total += d.weight();
            }
            final int sum = total;
            return random -> {
                int pick = Math.floorMod((int) random.nextLong(), sum);
                for (var d : data) {
                    pick -= d.weight();
                    if (pick < 0) {
                        return d;
                    }
                }
                return data.get(0);
            };
        }
    }

    public record ModelData(ItemStack stack, Quaternionfc rotation, int weight) {
    }
}
