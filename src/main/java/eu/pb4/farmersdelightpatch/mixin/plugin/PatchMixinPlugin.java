package eu.pb4.farmersdelightpatch.mixin.plugin;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Farmer's Delight creates most of its blocks and items with {@code new Block(...)}, {@code new BlockItem(...)},
 * {@code new Item(...)} and a few other vanilla constructors. Those objects can not be made Polymer aware (making
 * vanilla classes implement Polymer interfaces would affect every other mod), so the constructor calls inside
 * {@code ModBlocks} and {@code ModItems} are redirected to our own trivial subclasses ({@code Plain*}), which do
 * implement the overlay interfaces.
 * <p>
 * The vanilla class names are <b>not</b> hard coded: they are read from the {@code Plain*} classes themselves
 * (their super class), which keeps the rewrite correct in every mapping environment (named dev, intermediary
 * production). The constructor descriptors of the {@code Plain*} classes must be identical to the vanilla ones;
 * this is verified here and a mismatch fails loudly at startup.
 */
public final class PatchMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger("farmers-delight-polymer-patch/rewrite");
    private static final String IMPL = "eu/pb4/farmersdelightpatch/impl/";

    private static final String[] PLAIN_CLASSES = {
            IMPL + "block/PlainBlock",
            IMPL + "block/PlainSlabBlock",
            IMPL + "item/PlainItem",
            IMPL + "item/PlainBlockItem",
            IMPL + "item/PlainSignItem",
            IMPL + "item/PlainHangingSignItem",
            IMPL + "item/PlainAliasedBlockItem",
            IMPL + "item/PlainTallBlockItem",
    };

    /**
     * Classes (binary names) in which constructor calls are rewritten.
     */
    private static final Set<String> REWRITE_TARGETS = Set.of(
            "vectorwing.farmersdelight.common.registry.ModBlocks",
            "vectorwing.farmersdelight.common.registry.ModItems"
    );

    private record Replacement(String plainName, Set<String> constructorDescriptors) {
    }

    /**
     * Internal name of the vanilla class to the replacement.
     */
    private final Map<String, Replacement> replacements = new HashMap<>();
    private final Set<String> alreadyRewritten = new HashSet<>();

    @Override
    public void onLoad(String mixinPackage) {
        var loader = PatchMixinPlugin.class.getClassLoader();
        for (var plain : PLAIN_CLASSES) {
            try (InputStream stream = loader.getResourceAsStream(plain + ".class")) {
                if (stream == null) {
                    throw new IllegalStateException("Missing class file for " + plain);
                }
                var node = new ClassNode();
                new ClassReader(stream).accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);

                Set<String> descriptors = new HashSet<>();
                for (MethodNode method : node.methods) {
                    if (method.name.equals("<init>")) {
                        descriptors.add(method.desc);
                    }
                }
                this.replacements.put(node.superName, new Replacement(node.name, descriptors));
            } catch (IOException e) {
                throw new IllegalStateException("Could not read " + plain, e);
            }
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (!REWRITE_TARGETS.contains(targetClassName) || !this.alreadyRewritten.add(targetClassName)) {
            return;
        }

        int rewritten = 0;
        List<String> problems = new ArrayList<>();

        for (MethodNode method : targetClass.methods) {
            for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                if (insn instanceof TypeInsnNode type && type.getOpcode() == Opcodes.NEW) {
                    var replacement = this.replacements.get(type.desc);
                    if (replacement != null) {
                        type.desc = replacement.plainName();
                        rewritten++;
                    }
                } else if (insn instanceof MethodInsnNode call
                        && call.getOpcode() == Opcodes.INVOKESPECIAL
                        && call.name.equals("<init>")) {
                    var replacement = this.replacements.get(call.owner);
                    if (replacement != null) {
                        if (!replacement.constructorDescriptors().contains(call.desc)) {
                            problems.add(call.owner + call.desc + " (in " + method.name + ") -> "
                                    + replacement.plainName() + " has " + replacement.constructorDescriptors());
                        }
                        call.owner = replacement.plainName();
                    }
                }
            }
        }

        if (!problems.isEmpty()) {
            throw new IllegalStateException("Farmer's Delight Polymer Patch: constructor mismatch while rewriting "
                    + targetClassName + ": " + problems);
        }
        LOGGER.info("Rewrote {} vanilla constructor calls in {}", rewritten, targetClassName);
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
