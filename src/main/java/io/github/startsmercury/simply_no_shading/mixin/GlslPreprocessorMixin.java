package io.github.startsmercury.simply_no_shading.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import io.github.startsmercury.simply_no_shading.ShaderPreprocessor;
import io.github.startsmercury.simply_no_shading.SimplyNoShadingMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Intercepts the resolution of {@code #moj_import <light.glsl>} inside
 * Minecraft's GLSL pre-processor and rewrites the shader source so that
 * {@code minecraft_mix_light} returns its {@code color} argument unchanged,
 * effectively disabling entity and block-entity directional lighting.
 */
@Mixin(GlslPreprocessor.class)
public class GlslPreprocessorMixin {

    @WrapOperation(
        method = "processImports",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/preprocessor/GlslPreprocessor;" +
                "applyImport(ZLjava/lang/String;)Ljava/lang/String;"
        )
    )
    private String patchLightShader(
        final GlslPreprocessor self,
        final boolean quotesUsed,
        final String file,
        final Operation<String> operation,
        // The outer source that contains the #moj_import directive.
        @Local(ordinal = 0, argsOnly = true) final String outerSource
    ) {
        final var resolved = operation.call(self, quotesUsed, file);

        // Log every import so we can see what's being resolved.
        SimplyNoShadingMod.LOGGER.info("[GlslPreprocessorMixin] applyImport called — quotesUsed={}, file='{}'", quotesUsed, file);

        // Only act on system imports (angle-bracket syntax) of light.glsl.
        if (quotesUsed || !ShaderPreprocessor.TARGET_FILE.equals(file)) {
            return resolved;
        }

        SimplyNoShadingMod.LOGGER.info("[GlslPreprocessorMixin] Patching light.glsl — resolved source length={}", resolved == null ? "null" : resolved.length());

        final var patched = ShaderPreprocessor.process(resolved);

        final boolean success = patched != resolved; // reference inequality means we actually changed something
        SimplyNoShadingMod.LOGGER.info("[GlslPreprocessorMixin] Patch applied={}, patched length={}", success, patched.length());

        return patched;
    }
}
