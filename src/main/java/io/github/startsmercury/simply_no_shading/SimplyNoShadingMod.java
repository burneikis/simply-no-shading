package io.github.startsmercury.simply_no_shading;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Simply No Shading — always-on NeoForge client mod.
 *
 * Disables block face directional lighting and entity lighting via Mixin.
 * No configuration, no keybinds — it just works.
 */
@Mod(value = "simply_no_shading", dist = Dist.CLIENT)
public final class SimplyNoShadingMod {
    public static final Logger LOGGER = LoggerFactory.getLogger("simply_no_shading");

    public SimplyNoShadingMod() {
        LOGGER.info("Simply No Shading loaded — block and entity shading disabled.");
    }
}
