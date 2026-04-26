package io.github.startsmercury.simply_no_shading.mixin.client.shading.death_protection;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.github.startsmercury.simply_no_shading.impl.client.death_protection.SnsRenderStateShards;
import io.github.startsmercury.simply_no_shading.impl.client.SnsConstants;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderType.class)
public class RenderTypeMixin {
    @Inject(
        method = {
            "entityCutoutNoCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
            "entitySolid(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
            "entityCutout(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
            "entityCutoutNoCullZOffset(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
            "itemEntityTranslucentCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
            "entityTranslucentCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
            "entityNoOutline(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        },
        at = @At("HEAD")
    )
    private static void detectCustom(
        final CallbackInfoReturnable<RenderType> callback,
        final @Local(ordinal = 0, argsOnly = true) LocalRef<ResourceLocation> resourceLocationRef,
        final @Share("custom") LocalBooleanRef custom
    ) {
        final var resourceLocation = resourceLocationRef.get();
        if (SnsConstants.MODID.equals(resourceLocation.getNamespace())) {
            resourceLocationRef.set(
                ResourceLocation.withDefaultNamespace(resourceLocation.getPath())
            );
            custom.set(true);
        }
    }

    @ModifyExpressionValue(
        method = "entitySolid(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderType;RENDERTYPE_ENTITY_SOLID_SHADER:Lnet/minecraft/client/renderer/RenderStateShard$ShaderStateShard;")
    )
    private static RenderStateShard.ShaderStateShard createCustomEntitySolidProvider(
        final RenderStateShard.ShaderStateShard original,
        final @Share("custom") LocalBooleanRef custom
    ) {
        return custom.get() ? SnsRenderStateShards.RENDERTYPE_ENTITY_SOLID_SHADER : original;
    }

    @ModifyExpressionValue(
        method = "entityCutout(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderType;RENDERTYPE_ENTITY_CUTOUT_SHADER:Lnet/minecraft/client/renderer/RenderStateShard$ShaderStateShard;")
    )
    private static RenderStateShard.ShaderStateShard createCustomEntityCutoutProvider(
        final RenderStateShard.ShaderStateShard original,
        final @Share("custom") LocalBooleanRef custom
    ) {
        return custom.get() ? SnsRenderStateShards.RENDERTYPE_ENTITY_CUTOUT_SHADER : original;
    }

    @ModifyExpressionValue(
        method = "entityCutoutNoCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderType;RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER:Lnet/minecraft/client/renderer/RenderStateShard$ShaderStateShard;")
    )
    private static RenderStateShard.ShaderStateShard createCustomEntityCutoutNoCullProvider(
        final RenderStateShard.ShaderStateShard original,
        final @Share("custom") LocalBooleanRef custom
    ) {
        return custom.get() ? SnsRenderStateShards.RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER : original;
    }

    @ModifyExpressionValue(
        method = "entityCutoutNoCullZOffset(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderType;RENDERTYPE_ENTITY_CUTOUT_NO_CULL_Z_OFFSET_SHADER:Lnet/minecraft/client/renderer/RenderStateShard$ShaderStateShard;")
    )
    private static RenderStateShard.ShaderStateShard createCustomEntityCutoutNoCullZOffsetProvider(
        final RenderStateShard.ShaderStateShard original,
        final @Share("custom") LocalBooleanRef custom
    ) {
        return custom.get() ? SnsRenderStateShards.RENDERTYPE_ENTITY_CUTOUT_NO_CULL_Z_OFFSET_SHADER : original;
    }

    @ModifyExpressionValue(
        method = "itemEntityTranslucentCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderType;RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL_SHADER:Lnet/minecraft/client/renderer/RenderStateShard$ShaderStateShard;")
    )
    private static RenderStateShard.ShaderStateShard createCustomItemEntityTranslucentCullProvider(
        final RenderStateShard.ShaderStateShard original,
        final @Share("custom") LocalBooleanRef custom
    ) {
        return custom.get() ? SnsRenderStateShards.RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL_SHADER : original;
    }

    @ModifyExpressionValue(
        method = "entityTranslucentCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderType;RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER:Lnet/minecraft/client/renderer/RenderStateShard$ShaderStateShard;")
    )
    private static RenderStateShard.ShaderStateShard createCustomEntityTranslucentCullProvider(
        final RenderStateShard.ShaderStateShard original,
        final @Share("custom") LocalBooleanRef custom
    ) {
        return custom.get() ? SnsRenderStateShards.RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER : original;
    }

    @ModifyExpressionValue(
        method = "entityNoOutline(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderType;RENDERTYPE_ENTITY_NO_OUTLINE_SHADER:Lnet/minecraft/client/renderer/RenderStateShard$ShaderStateShard;")
    )
    private static RenderStateShard.ShaderStateShard createCustomEntityNoOutlineProvider(
        final RenderStateShard.ShaderStateShard original,
        final @Share("custom") LocalBooleanRef custom
    ) {
        return custom.get() ? SnsRenderStateShards.RENDERTYPE_ENTITY_NO_OUTLINE_SHADER : original;
    }
}
