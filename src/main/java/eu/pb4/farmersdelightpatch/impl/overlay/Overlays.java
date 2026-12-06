package eu.pb4.farmersdelightpatch.impl.overlay;

import eu.pb4.factorytools.api.block.FactoryBlock;
import eu.pb4.farmersdelightpatch.impl.FarmersDelightPolymerPatch;
import eu.pb4.farmersdelightpatch.impl.block.BaseFactoryBlock;
import eu.pb4.farmersdelightpatch.impl.block.StateCopyFactoryBlock;
import eu.pb4.farmersdelightpatch.impl.block.WaterloggableFactoryBlock;
import eu.pb4.farmersdelightpatch.impl.item.PolyBaseItem;
import eu.pb4.farmersdelightpatch.impl.item.PolySkilletItem;
import eu.pb4.farmersdelightpatch.impl.model.CuttingBoardModel;
import eu.pb4.farmersdelightpatch.impl.model.SignModel;
import eu.pb4.farmersdelightpatch.impl.model.SkilletModel;
import eu.pb4.farmersdelightpatch.impl.model.StoveModel;
import eu.pb4.farmersdelightpatch.impl.model.generic.BlockStateModelManager;
import eu.pb4.farmersdelightpatch.impl.res.ResourceUtils;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import net.minecraft.block.Block;
import net.minecraft.block.Waterloggable;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EmptyBlockView;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.block.CuttingBoardBlock;
import vectorwing.farmersdelight.common.block.RiceBlock;
import vectorwing.farmersdelight.common.block.RopeBlock;
import vectorwing.farmersdelight.common.block.SafetyNetBlock;
import vectorwing.farmersdelight.common.block.SkilletBlock;
import vectorwing.farmersdelight.common.block.StoveBlock;
import vectorwing.farmersdelight.common.block.WildRiceBlock;
import vectorwing.farmersdelight.common.block.state.CanvasSign;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Storage of the "overlays": the strategy objects that describe how server side blocks and items are presented to
 * vanilla clients. Polymer 0.9.19 has no overlay registration, so the blocks/items implement {@link OverlayBlock}
 * / {@link OverlayItem} (through Mixin) and look their strategy up here.
 */
public final class Overlays {
    private static final Map<Block, FactoryBlock> BLOCKS = new IdentityHashMap<>();
    private static final Map<Item, ItemOverlay> ITEMS = new IdentityHashMap<>();

    /**
     * While true, {@link OverlayBlock} reports the block itself as its own "client" block. Polymer replaces the
     * collision / outline shape of every PolymerBlock with the one of its client block, but while a block is being
     * registered no overlay exists yet (so it would look like a barrier). {@link #registerBlock} needs the REAL shape.
     */
    private static final ThreadLocal<Boolean> RAW_SHAPES = ThreadLocal.withInitial(() -> false);

    private Overlays() {
    }

    public static boolean rawShapes() {
        return RAW_SHAPES.get();
    }

    private static boolean hasNoCollision(Block block) {
        RAW_SHAPES.set(true);
        try {
            return block.getDefaultState().getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).isEmpty();
        } finally {
            RAW_SHAPES.set(false);
        }
    }

    public static FactoryBlock block(Block block) {
        var overlay = BLOCKS.get(block);
        // Blocks that are constructed but never went through RegUtils.register fall back to a barrier look.
        return overlay != null ? overlay : WaterloggableFactoryBlock.BARRIER;
    }

    public static ItemOverlay item(Item item) {
        var overlay = ITEMS.get(item);
        if (overlay == null) {
            throw new IllegalStateException("No Polymer overlay was registered for item " + item
                    + ". It was probably created outside of Farmer's Delight's registration helper.");
        }
        return overlay;
    }

    public static void registerItem(String name, Item item) {
        var id = FarmersDelight.res(name);
        var modelId = Identifier.of(id.getNamespace(), "item/" + id.getPath());
        if (ResourceUtils.findAsset("assets/" + modelId.getNamespace() + "/models/" + modelId.getPath() + ".json") == null) {
            FarmersDelightPolymerPatch.LOGGER.warn("Item '{}' has no model file at {}, it will render as a missing model.", id, modelId);
        }
        var data = PolymerResourcePackUtils.requestModel(PolyBaseItem.BASE_ITEM, modelId);
        ITEMS.put(item, name.equals("skillet") ? new PolySkilletItem(data) : new PolyBaseItem(data));
    }

    public static void registerBlock(String name, Block block) {
        FactoryBlock overlay;

        if (name.equals("canvas_rug")) {
            overlay = BaseFactoryBlock.TRIPWIRE_FLAT;
        } else if (block instanceof CuttingBoardBlock) {
            overlay = BaseFactoryBlock.TRIPWIRE_FLAT.withModel(CuttingBoardModel::new);
        } else if (block instanceof SkilletBlock) {
            overlay = WaterloggableFactoryBlock.BOTTOM_TRAPDOOR.withModel(SkilletModel::new);
        } else if (block instanceof StoveBlock) {
            overlay = BaseFactoryBlock.BARRIER.withModel(StoveModel::new).withTick(true);
        } else if (name.equals("half_tatami_mat") || name.equals("full_tatami_mat")) {
            overlay = BaseFactoryBlock.TRIPWIRE;
        } else if (block instanceof CanvasSign canvasSign) {
            var dark = canvasSign.isDarkBackground();
            if (name.endsWith("wall_hanging_canvas_sign")) {
                overlay = dark ? StateCopyFactoryBlock.HANGING_WALL_SIGN_DARK : StateCopyFactoryBlock.HANGING_WALL_SIGN;
                SignModel.addBlock(name, block);
            } else if (name.endsWith("hanging_canvas_sign")) {
                overlay = dark ? StateCopyFactoryBlock.HANGING_SIGN_DARK : StateCopyFactoryBlock.HANGING_SIGN;
                SignModel.addBlock(name, block);
            } else if (name.endsWith("canvas_sign")) {
                overlay = dark ? StateCopyFactoryBlock.SIGN_DARK : StateCopyFactoryBlock.SIGN;
                SignModel.addBlock(name, block);
            } else if (name.endsWith("canvas_wall_sign")) {
                overlay = dark ? StateCopyFactoryBlock.WALL_SIGN_DARK : StateCopyFactoryBlock.WALL_SIGN;
                SignModel.addBlock(name, block);
            } else {
                overlay = BaseFactoryBlock.SAPLING;
            }
        } else if (block instanceof SafetyNetBlock) {
            overlay = WaterloggableFactoryBlock.TOP_TRAPDOOR;
        } else if (block instanceof WildRiceBlock) {
            overlay = WaterloggableFactoryBlock.PLANT;
        } else if (block instanceof RopeBlock) {
            overlay = BaseFactoryBlock.VINE;
        } else if (block instanceof RiceBlock) {
            overlay = BaseFactoryBlock.KELP;
        } else if (hasNoCollision(block)) {
            overlay = BaseFactoryBlock.SAPLING;
        } else {
            overlay = block instanceof Waterloggable ? WaterloggableFactoryBlock.BARRIER : BaseFactoryBlock.BARRIER;
        }

        BLOCKS.put(block, overlay);
        BlockStateModelManager.addBlock(FarmersDelight.res(name), block);
    }
}
