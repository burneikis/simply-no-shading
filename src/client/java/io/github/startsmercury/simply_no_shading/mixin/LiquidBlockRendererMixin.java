package io.github.startsmercury.simply_no_shading.mixin;

import io.github.startsmercury.simply_no_shading.impl.client.ComputedConfig;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Disables directional shading on fluid surfaces by forcing the
 * {@code shade} argument of {@code BlockAndTintGetter#getShade} to
 * {@code false} inside {@link LiquidBlockRenderer#tesselate}.
 */
@OnlyIn(Dist.CLIENT)
@Mixin(value = LiquidBlockRenderer.class, priority = 999)
public class LiquidBlockRendererMixin {

    @ModifyArg(
        method = "tesselate(" +
            "Lnet/minecraft/world/level/BlockAndTintGetter;" +
            "Lnet/minecraft/core/BlockPos;" +
            "Lcom/mojang/blaze3d/vertex/VertexConsumer;" +
            "Lnet/minecraft/world/level/block/state/BlockState;" +
            "Lnet/minecraft/world/level/material/FluidState;" +
            ")V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/BlockAndTintGetter;getShade(" +
                "Lnet/minecraft/core/Direction;" +
                "Z" +
                ")F"
        ),
        index = 1
    )
    private boolean disableShade(final boolean shade) {
        // If block shading is disabled in config, always return false
        if (!ComputedConfig.blockShadingEnabled) {
            return false;
        }
        return shade;
    }
}