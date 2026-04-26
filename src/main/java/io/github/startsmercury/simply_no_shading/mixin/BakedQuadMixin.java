package io.github.startsmercury.simply_no_shading.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.startsmercury.simply_no_shading.SimplyNoShadingMod;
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

    private static boolean loggedOnce = false;

    @ModifyReturnValue(method = "isShade()Z", at = @At("RETURN"))
    private boolean disableShade(final boolean original) {
        if (!loggedOnce && original) {
            SimplyNoShadingMod.LOGGER.info("[BakedQuadMixin] isShade() intercepted — returning false (was {})", original);
            loggedOnce = true;
        }
        return false;
    }
}
