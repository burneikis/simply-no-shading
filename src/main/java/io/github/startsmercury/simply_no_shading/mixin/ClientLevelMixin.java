package io.github.startsmercury.simply_no_shading.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Forces the {@code shade} parameter of {@link ClientLevel#getShade} to
 * {@code false} so that the method always returns 1.0 (no directional
 * attenuation), disabling block face lighting for all callers — including
 * paths in the block renderer that pass a hardcoded {@code true} rather than
 * reading it from {@code BakedQuad.isShade()}.
 */
@OnlyIn(Dist.CLIENT)
@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {

    @ModifyVariable(
        method = "getShade(Lnet/minecraft/core/Direction;Z)F",
        at = @At("HEAD"),
        argsOnly = true
    )
    private boolean disableShade(final boolean shade) {
        return false;
    }
}
