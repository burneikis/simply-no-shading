package io.github.startsmercury.simply_no_shading.mixin.client.compat.iris;

import io.github.startsmercury.simply_no_shading.impl.client.SimplyNoShadingImpl;
import io.github.startsmercury.simply_no_shading.impl.client.extension.SimplyNoShadingAware;
import net.minecraft.client.Minecraft;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.irisshaders.iris.config.IrisConfig", remap = false)
@Pseudo
public class IrisConfigMixin {
    @Shadow(remap = false)
    private boolean enableShaders;

    @Inject(method = "setShadersEnabled(Z)V", at = @At("RETURN"), remap = false)
    private void onSetShadersEnabled(final boolean enabled, final CallbackInfo callback) {
        final var simplyNoShading = (SimplyNoShadingImpl) ((SimplyNoShadingAware)(Object)Minecraft.getInstance()).getSimplyNoShading();
        simplyNoShading.context().setShadersEnabled(enabled);
    }

    @Inject(
        method = "load()V",
        at = @At(
            value = "FIELD",
            shift = At.Shift.AFTER,
            target = "Lnet/irisshaders/iris/config/IrisConfig;enableShaders:Z",
            opcode = Opcodes.PUTFIELD
        ),
        remap = false
    )
    private void onLoadShadersEnabled(final CallbackInfo callback) {
        final var simplyNoShading = (SimplyNoShadingImpl) ((SimplyNoShadingAware)(Object)Minecraft.getInstance()).getSimplyNoShading();
        simplyNoShading.context().setShadersEnabled(this.enableShaders);
    }
}
