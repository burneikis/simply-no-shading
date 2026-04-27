package io.github.startsmercury.simply_no_shading.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.startsmercury.simply_no_shading.impl.client.ComputedConfig;
import net.minecraft.client.renderer.LevelRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Modifies cloud rendering to disable cloud shading when configured,
 * making clouds appear fully bright instead of being darkened based
 * on ambient occlusion.
 */
@OnlyIn(Dist.CLIENT)
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    private LevelRendererMixin() {
    }

    @ModifyExpressionValue(
        method = """
            buildClouds(
                Lcom/mojang/blaze3d/vertex/Tesselator;
                DDDLnet/minecraft/world/phys/Vec3;
            )Lcom/mojang/blaze3d/vertex/MeshData;
        """,
        at = {
            @At(value = "CONSTANT", args = "floatValue=0.9", ordinal = 0),
            @At(value = "CONSTANT", args = "floatValue=0.9", ordinal = 1),
            @At(value = "CONSTANT", args = "floatValue=0.9", ordinal = 2),
            @At(value = "CONSTANT", args = "floatValue=0.7", ordinal = 0),
            @At(value = "CONSTANT", args = "floatValue=0.7", ordinal = 1),
            @At(value = "CONSTANT", args = "floatValue=0.7", ordinal = 2),
            @At(value = "CONSTANT", args = "floatValue=0.8", ordinal = 0),
            @At(value = "CONSTANT", args = "floatValue=0.8", ordinal = 1),
            @At(value = "CONSTANT", args = "floatValue=0.8", ordinal = 2),
        }
    )
    private float changeCloudBrightness(final float constantValue) {
        if (ComputedConfig.cloudShadingEnabled) {
            return constantValue;
        } else {
            return 1.0f;
        }
    }
}