package eu.pb4.farmersdelightpatch.impl.overlay;

import eu.pb4.polymer.core.api.other.PolymerStatusEffect;

/**
 * Added by Mixin to Farmer's Delight status effects. {@link PolymerStatusEffect#getPolymerReplacement} returns
 * {@code null} by default, which hides the effect from vanilla clients (it keeps working on the server).
 */
public interface OverlayEffect extends PolymerStatusEffect {
}
