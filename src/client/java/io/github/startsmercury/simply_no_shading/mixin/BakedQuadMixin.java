package io.github.startsmercury.simply_no_shading.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.startsmercury.simply_no_shading.impl.client.ComputedConfig;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Makes every {@link BakedQuad} report that it should not be shaded,
 * disabling directional face-lighting on blocks.
 */
@OnlyIn(Dist.CLIENT)
@Mixin(BakedQuad.class)
public abstract class BakedQuadMixin {

    @ModifyReturnValue(method = "isShade()Z", at = @At("RETURN"))
    private boolean disableShade(final boolean original) {
        // If block shading is disabled in config, always return false
        if (!ComputedConfig.blockShadingEnabled) {
            return false;
        }
        return original;
    }
}