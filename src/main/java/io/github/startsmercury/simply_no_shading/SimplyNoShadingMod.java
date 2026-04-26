package io.github.startsmercury.simply_no_shading;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/**
 * Simply No Shading — always-on NeoForge client mod.
 *
 * Disables block face directional lighting and entity lighting via Mixin.
 * No configuration, no keybinds — it just works.
 */
@Mod(value = "simply_no_shading", dist = Dist.CLIENT)
public final class SimplyNoShadingMod {
    public SimplyNoShadingMod() {
        // Nothing to initialise — shading is disabled unconditionally via Mixin.
    }
}
