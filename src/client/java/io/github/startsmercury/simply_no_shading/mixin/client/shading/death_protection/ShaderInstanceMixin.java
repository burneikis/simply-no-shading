package io.github.startsmercury.simply_no_shading.mixin.client.shading.death_protection;

import net.minecraft.client.renderer.ShaderInstance;
import org.spongepowered.asm.mixin.Mixin;

/**
 * TODO: Rewrite for MC 1.21.1 - ShaderInstance was refactored significantly.
 * The constructor now uses ResourceLocation instead of separate name/format parameters.
 */
@Mixin(ShaderInstance.class)
public class ShaderInstanceMixin {
    // Placeholder - needs rewrite for 1.21.1
    // Original code targetted the <init> method but signature changed
}