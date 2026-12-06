package eu.pb4.farmersdelightpatch.mixin.mod;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import eu.pb4.farmersdelightpatch.impl.RegistryHiding;
import eu.pb4.farmersdelightpatch.impl.overlay.Overlays;
import eu.pb4.polymer.core.api.block.PolymerBlockUtils;
import eu.pb4.polymer.core.api.entity.PolymerEntityUtils;
import eu.pb4.polymer.core.api.item.PolymerItemGroupUtils;
import eu.pb4.polymer.core.api.other.PolymerComponent;
import eu.pb4.polymer.core.api.other.PolymerSoundEvent;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.component.ComponentType;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.refabricated.RegUtils;

import java.util.function.Supplier;

/**
 * Every registration of Farmer's Delight goes through {@code RegUtils.register(name, supplier, registry)}.
 * This single hook is where the mod's objects are turned into things a vanilla client can cope with:
 * <ul>
 *     <li>items / blocks get their overlay strategy ({@link Overlays}),</li>
 *     <li>sounds become {@link PolymerSoundEvent}s (played through the resource pack),</li>
 *     <li>entity types, block entity types and data components are marked as server side only,</li>
 *     <li>particles are replaced with vanilla ones, menus are never registered (the UI is made with sgui),</li>
 *     <li>the creative tab becomes a Polymer item group.</li>
 *     <li>and every registered object is hidden from Fabric's registry sync ({@link RegistryHiding}).</li>
 * </ul>
 */
@Mixin(value = RegUtils.class, remap = false)
public abstract class RegUtilsMixin {
    /**
     * Registrations that must not reach the registry at all.
     */
    @Inject(method = "register", at = @At("HEAD"), cancellable = true)
    private static void fdPatch$skipRegistration(String name, Supplier<?> supplier, Registry<?> registry, CallbackInfoReturnable<Supplier<?>> cir) {
        if (registry == Registries.PARTICLE_TYPE) {
            // Vanilla clients know no custom particles, the closest vanilla ones are used instead.
            var particle = name.equals("star") ? ParticleTypes.FIREWORK : ParticleTypes.POOF;
            cir.setReturnValue(() -> particle);
        } else if (registry == Registries.SCREEN_HANDLER) {
            // The cooking pot menu is only used as a slot container for the sgui based UI.
            var menu = supplier.get();
            cir.setReturnValue(() -> menu);
        } else if (registry == Registries.ITEM_GROUP) {
            var group = (ItemGroup) supplier.get();
            PolymerItemGroupUtils.registerPolymerItemGroup(FarmersDelight.res(name), group);
            cir.setReturnValue(() -> group);
        }
    }

    /**
     * Prepares the freshly created object before it is added to the registry.
     */
    @WrapOperation(method = "register", at = @At(value = "INVOKE", target = "Ljava/util/function/Supplier;get()Ljava/lang/Object;"))
    private static Object fdPatch$prepare(Supplier<?> supplier, Operation<Object> original,
                                         @Local(argsOnly = true) String name,
                                         @Local(argsOnly = true) Registry<?> registry) {
        var value = original.call(supplier);

        if (registry == Registries.ITEM) {
            Overlays.registerItem(name, (Item) value);
        } else if (registry == Registries.BLOCK) {
            Overlays.registerBlock(name, (Block) value);
        } else if (registry == Registries.ENTITY_TYPE) {
            PolymerEntityUtils.registerType((EntityType<?>) value);
        } else if (registry == Registries.BLOCK_ENTITY_TYPE) {
            // The canvas signs must keep sending their data to the client (as vanilla sign block entities, see
            // BlockEntityDataMixin / the canvas sign block entity mixins), so Polymer must not hide them.
            if (!name.equals("canvas_sign") && !name.equals("hanging_canvas_sign")) {
                PolymerBlockUtils.registerBlockEntity((BlockEntityType<?>) value);
            }
        } else if (registry == Registries.DATA_COMPONENT_TYPE) {
            PolymerComponent.registerDataComponent((ComponentType<?>) value);
        } else if (registry == Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE) {
            PolymerComponent.registerEnchantmentEffectComponent((ComponentType<?>) value);
        } else if (registry == Registries.SOUND_EVENT) {
            value = PolymerSoundEvent.of(((SoundEvent) value).getId(), null);
        }

        // Nothing of Farmer's Delight may show up in Fabric's registry sync, clients that do not have the mod
        // would refuse to join ("Received N registry entries that are unknown to this client").
        RegistryHiding.hide(registry, value);
        return value;
    }
}
