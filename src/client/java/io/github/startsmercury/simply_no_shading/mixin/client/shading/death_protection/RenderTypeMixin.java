package io.github.startsmercury.simply_no_shading.mixin.client.shading.death_protection;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.startsmercury.simply_no_shading.impl.client.death_protection.SnsRenderStateShards;
import io.github.startsmercury.simply_no_shading.impl.client.SnsConstants;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Function;

/**
 * Intercepts RenderType factory calls that use our mod's namespace, swapping in
 * the death-protection custom shader shards.
 *
 * In MC 1.21.1 the factory methods (entitySolid, entityCutout, …) delegate to
 * a static Function/BiFunction field whose body is a private lambda$static$N
 * method. We cannot use @Share across that boundary, so we use a ThreadLocal.
 *
 * Step 1: @WrapOperation in each public factory method detects our namespace,
 *         strips it, sets the ThreadLocal, and calls the delegate.
 * Step 2: @ModifyExpressionValue inside each lambda body checks the ThreadLocal
 *         and returns our custom ShaderStateShard when set.
 *
 * Lambda numbers for NeoForge 1.21.1 build 21.1.228 / neoform 20240808.144430:
 *   lambda$static$1  -> entitySolid
 *   lambda$static$2  -> entityCutout
 *   lambda$static$3  -> entityCutoutNoCull (boolean overload)
 *   lambda$static$4  -> entityCutoutNoCullZOffset (boolean overload)
 *   lambda$static$5  -> itemEntityTranslucentCull
 *   lambda$static$6  -> entityTranslucentCull
 *   lambda$static$12 -> entityNoOutline
 */
@Mixin(RenderType.class)
public class RenderTypeMixin {

    /** Set to true while we are constructing a "simply_no_shading" render type. */
    private static final ThreadLocal<Boolean> SNS_CUSTOM =
        ThreadLocal.withInitial(() -> Boolean.FALSE);

    // -------------------------------------------------------------------------
    // Step 1 – intercept the public factory methods
    // -------------------------------------------------------------------------

    @WrapOperation(
        method = "entitySolid(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At(value = "INVOKE", target = "Ljava/util/function/Function;apply:(Ljava/lang/Object;)Ljava/lang/Object;")
    )
    @SuppressWarnings("unchecked")
    private static Object wrapEntitySolid(
        Function<Object, Object> fn, Object rl, Operation<Object> op
    ) {
        return wrapFunctionApply(fn, rl, op);
    }

    @WrapOperation(
        method = "entityCutout(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At(value = "INVOKE", target = "Ljava/util/function/Function;apply:(Ljava/lang/Object;)Ljava/lang/Object;")
    )
    @SuppressWarnings("unchecked")
    private static Object wrapEntityCutout(
        Function<Object, Object> fn, Object rl, Operation<Object> op
    ) {
        return wrapFunctionApply(fn, rl, op);
    }

    /**
     * entityCutoutNoCull(rl) delegates to entityCutoutNoCull(rl, true).
     * We intercept the static call so the ThreadLocal is set before the
     * BiFunction.apply() / lambda runs.
     */
    @WrapOperation(
        method = "entityCutoutNoCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;entityCutoutNoCull(Lnet/minecraft/resources/ResourceLocation;Z)Lnet/minecraft/client/renderer/RenderType;")
    )
    private static RenderType wrapEntityCutoutNoCull(
        ResourceLocation rl, boolean z, Operation<RenderType> op
    ) {
        return wrapBooleanOverload(rl, z, op);
    }

    /**
     * entityCutoutNoCullZOffset(rl) delegates to entityCutoutNoCullZOffset(rl, true).
     */
    @WrapOperation(
        method = "entityCutoutNoCullZOffset(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;entityCutoutNoCullZOffset(Lnet/minecraft/resources/ResourceLocation;Z)Lnet/minecraft/client/renderer/RenderType;")
    )
    private static RenderType wrapEntityCutoutNoCullZOffset(
        ResourceLocation rl, boolean z, Operation<RenderType> op
    ) {
        return wrapBooleanOverload(rl, z, op);
    }

    @WrapOperation(
        method = "itemEntityTranslucentCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At(value = "INVOKE", target = "Ljava/util/function/Function;apply:(Ljava/lang/Object;)Ljava/lang/Object;")
    )
    @SuppressWarnings("unchecked")
    private static Object wrapItemEntityTranslucentCull(
        Function<Object, Object> fn, Object rl, Operation<Object> op
    ) {
        return wrapFunctionApply(fn, rl, op);
    }

    @WrapOperation(
        method = "entityTranslucentCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At(value = "INVOKE", target = "Ljava/util/function/Function;apply:(Ljava/lang/Object;)Ljava/lang/Object;")
    )
    @SuppressWarnings("unchecked")
    private static Object wrapEntityTranslucentCull(
        Function<Object, Object> fn, Object rl, Operation<Object> op
    ) {
        return wrapFunctionApply(fn, rl, op);
    }

    @WrapOperation(
        method = "entityNoOutline(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At(value = "INVOKE", target = "Ljava/util/function/Function;apply:(Ljava/lang/Object;)Ljava/lang/Object;")
    )
    @SuppressWarnings("unchecked")
    private static Object wrapEntityNoOutline(
        Function<Object, Object> fn, Object rl, Operation<Object> op
    ) {
        return wrapFunctionApply(fn, rl, op);
    }

    // -------------------------------------------------------------------------
    // Step 2 – swap the shader shard inside the lambda bodies
    // Lambda names are stable for NeoForge 1.21.1 / neoform 20240808.144430.
    // require = 0 so that a lambda rename only silently disables the feature
    // rather than crashing the game.
    // -------------------------------------------------------------------------

    @ModifyExpressionValue(
        method = "lambda$static$1",
        require = 0,
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderType;RENDERTYPE_ENTITY_SOLID_SHADER:Lnet/minecraft/client/renderer/RenderStateShard$ShaderStateShard;")
    )
    private static RenderStateShard.ShaderStateShard lambdaEntitySolidShader(
        RenderStateShard.ShaderStateShard original
    ) {
        return SNS_CUSTOM.get() ? SnsRenderStateShards.RENDERTYPE_ENTITY_SOLID_SHADER : original;
    }

    @ModifyExpressionValue(
        method = "lambda$static$2",
        require = 0,
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderType;RENDERTYPE_ENTITY_CUTOUT_SHADER:Lnet/minecraft/client/renderer/RenderStateShard$ShaderStateShard;")
    )
    private static RenderStateShard.ShaderStateShard lambdaEntityCutoutShader(
        RenderStateShard.ShaderStateShard original
    ) {
        return SNS_CUSTOM.get() ? SnsRenderStateShards.RENDERTYPE_ENTITY_CUTOUT_SHADER : original;
    }

    @ModifyExpressionValue(
        method = "lambda$static$3",
        require = 0,
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderType;RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER:Lnet/minecraft/client/renderer/RenderStateShard$ShaderStateShard;")
    )
    private static RenderStateShard.ShaderStateShard lambdaEntityCutoutNoCullShader(
        RenderStateShard.ShaderStateShard original
    ) {
        return SNS_CUSTOM.get() ? SnsRenderStateShards.RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER : original;
    }

    @ModifyExpressionValue(
        method = "lambda$static$4",
        require = 0,
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderType;RENDERTYPE_ENTITY_CUTOUT_NO_CULL_Z_OFFSET_SHADER:Lnet/minecraft/client/renderer/RenderStateShard$ShaderStateShard;")
    )
    private static RenderStateShard.ShaderStateShard lambdaEntityCutoutNoCullZOffsetShader(
        RenderStateShard.ShaderStateShard original
    ) {
        return SNS_CUSTOM.get() ? SnsRenderStateShards.RENDERTYPE_ENTITY_CUTOUT_NO_CULL_Z_OFFSET_SHADER : original;
    }

    @ModifyExpressionValue(
        method = "lambda$static$5",
        require = 0,
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderType;RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL_SHADER:Lnet/minecraft/client/renderer/RenderStateShard$ShaderStateShard;")
    )
    private static RenderStateShard.ShaderStateShard lambdaItemEntityTranslucentCullShader(
        RenderStateShard.ShaderStateShard original
    ) {
        return SNS_CUSTOM.get() ? SnsRenderStateShards.RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL_SHADER : original;
    }

    @ModifyExpressionValue(
        method = "lambda$static$6",
        require = 0,
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderType;RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER:Lnet/minecraft/client/renderer/RenderStateShard$ShaderStateShard;")
    )
    private static RenderStateShard.ShaderStateShard lambdaEntityTranslucentCullShader(
        RenderStateShard.ShaderStateShard original
    ) {
        return SNS_CUSTOM.get() ? SnsRenderStateShards.RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER : original;
    }

    @ModifyExpressionValue(
        method = "lambda$static$12",
        require = 0,
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderType;RENDERTYPE_ENTITY_NO_OUTLINE_SHADER:Lnet/minecraft/client/renderer/RenderStateShard$ShaderStateShard;")
    )
    private static RenderStateShard.ShaderStateShard lambdaEntityNoOutlineShader(
        RenderStateShard.ShaderStateShard original
    ) {
        return SNS_CUSTOM.get() ? SnsRenderStateShards.RENDERTYPE_ENTITY_NO_OUTLINE_SHADER : original;
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static Object wrapFunctionApply(
        Function<Object, Object> fn, Object rl, Operation<Object> op
    ) {
        ResourceLocation loc = (ResourceLocation) rl;
        if (SnsConstants.MODID.equals(loc.getNamespace())) {
            SNS_CUSTOM.set(Boolean.TRUE);
            try {
                return op.call(fn, ResourceLocation.withDefaultNamespace(loc.getPath()));
            } finally {
                SNS_CUSTOM.set(Boolean.FALSE);
            }
        }
        return op.call(fn, rl);
    }

    private static RenderType wrapBooleanOverload(
        ResourceLocation rl, boolean z, Operation<RenderType> op
    ) {
        if (SnsConstants.MODID.equals(rl.getNamespace())) {
            SNS_CUSTOM.set(Boolean.TRUE);
            try {
                return op.call(ResourceLocation.withDefaultNamespace(rl.getPath()), z);
            } finally {
                SNS_CUSTOM.set(Boolean.FALSE);
            }
        }
        return op.call(rl, z);
    }
}
