package io.github.startsmercury.simply_no_shading.mixin.client.shading.block.bedrockify;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.startsmercury.simply_no_shading.impl.client.ComputedConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "me.juancarloscp52.bedrockify.client.features.bedrockShading.BedrockBlockShading", remap = false)
@Pseudo
public class BedrockBlockShadingMixin {
    private BedrockBlockShadingMixin() {
    }

    @ModifyReturnValue(
        method = {
            "getBlockShade(Lnet/minecraft/core/Direction;)F",
            "getLiquidShade(Lnet/minecraft/core/Direction;Z)F"
        },
        at = @At("RETURN")
    )
    private float modifyShade(final float original) {
        if (ComputedConfig.blockShadingEnabled) {
            return original;
        } else {
            return Math.max(1.0f, original);
        }
    }
}
