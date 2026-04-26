package io.github.startsmercury.simply_no_shading.mixin.client.shading.death_protection;

import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;

/**
 * TODO: Rewrite for MC 1.21.1 - RenderType was heavily refactored.
 * The factory methods (entitySolid, entityCutout, etc.) no longer exist as before.
 * This mixin needs to be completely rewritten.
 */
@Mixin(RenderType.class)
public class RenderTypeMixin {
    // Placeholder - needs complete rewrite for 1.21.1
}