package eu.pb4.farmersdelightpatch.mixin.mod;

import eu.pb4.farmersdelightpatch.impl.overlay.OverlayBlock;
import org.spongepowered.asm.mixin.Mixin;
import vectorwing.farmersdelight.common.block.*;

/**
 * Adds {@link OverlayBlock} to every Farmer's Delight block class that directly extends a vanilla class.
 * Subclasses inherit the interface. Blocks created with {@code new Block(...)} / {@code new SlabBlock(...)}
 * are replaced by {@code PlainBlock} / {@code PlainSlabBlock} by the bytecode rewriter (see PatchMixinPlugin).
 */
@Mixin({
        AbstractStoveBlock.class,
        BasketBlock.class,
        BuddingBushBlock.class,
        CabbageBlock.class,
        CabinetBlock.class,
        CanvasRugBlock.class,
        CeilingHangingCanvasSignBlock.class,
        CookingPotBlock.class,
        CuttingBoardBlock.class,
        FeastBlock.class,
        MushroomColonyBlock.class,
        OnionBlock.class,
        OrganicCompostBlock.class,
        PieBlock.class,
        RiceBaleBlock.class,
        RiceBlock.class,
        RicePaniclesBlock.class,
        RichSoilBlock.class,
        RichSoilFarmlandBlock.class,
        RopeBlock.class,
        RopeFenceBlock.class,
        RopeFenceGateBlock.class,
        SafetyNetBlock.class,
        SandyShrubBlock.class,
        SkilletBlock.class,
        StandingCanvasSignBlock.class,
        StrawBaleBlock.class,
        TatamiBlock.class,
        TatamiHalfMatBlock.class,
        TatamiMatBlock.class,
        TomatoBlock.class,
        WallCanvasSignBlock.class,
        WallHangingCanvasSignBlock.class,
        WildCropBlock.class,
        WildRiceBlock.class
})
public abstract class BlockOverlayMixin implements OverlayBlock {
}
