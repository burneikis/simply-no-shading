package io.github.startsmercury.simply_no_shading.impl.client.entrypoint;

import io.github.startsmercury.simply_no_shading.SimplyNoShadingMod;
import io.github.startsmercury.simply_no_shading.impl.client.KeyMapping;
import io.github.startsmercury.simply_no_shading.impl.client.ShadingTarget;
import io.github.startsmercury.simply_no_shading.impl.client.SimplyNoShadingImpl;
import io.github.startsmercury.simply_no_shading.impl.client.SnsConstants;
import io.github.startsmercury.simply_no_shading.impl.client.extension.SimplyNoShadingAware;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * NeoForge mod entrypoint for Simply No Shading.
 *
 * <p>Key mappings are initialised in {@link RegisterKeyMappingsEvent} (which fires
 * during FML mod loading, before {@link Minecraft} is constructed) so that the
 * {@code MinecraftMixin} field initialiser can safely reference the static fields below.
 */
@Mod(value = "simply_no_shading", dist = Dist.CLIENT)
public final class SimplyNoShadingNeoForge {

    // Static key mappings — populated in onRegisterKeyMappings() before Minecraft is created.
    public static KeyMapping keyOpenConfigScreen;
    public static KeyMapping keyReloadConfig;
    public static List<KeyMapping> keyShadingToggles;

    public SimplyNoShadingNeoForge(final IEventBus modEventBus) {
        modEventBus.addListener(SimplyNoShadingNeoForge::onRegisterKeyMappings);
        modEventBus.addListener(SimplyNoShadingNeoForge::onAddPackFinders);
        NeoForge.EVENT_BUS.addListener(SimplyNoShadingNeoForge::onClientTickEnd);
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(final RegisterKeyMappingsEvent event) {
        SimplyNoShadingMod.LOGGER.info("[KeyMappings] Registering key mappings");
        keyOpenConfigScreen = SimplyNoShadingImpl.createKeyMapping("openConfigScreen");
        keyReloadConfig = SimplyNoShadingImpl.createKeyMapping("reloadConfig");
        keyShadingToggles = ShadingTarget.valueList()
            .stream()
            .map(ShadingTarget::toggleKey)
            .map(SimplyNoShadingImpl::createKeyMapping)
            .toList();
        SimplyNoShadingMod.LOGGER.info("[KeyMappings] keyOpenConfigScreen={}", keyOpenConfigScreen);

        event.register(keyOpenConfigScreen);
        event.register(keyReloadConfig);
        keyShadingToggles.forEach(event::register);
    }

    @SubscribeEvent
    public static void onClientTickEnd(final ClientTickEvent.Post event) {
        final var minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.level == null) {
            return;
        }

        SimplyNoShadingMod.LOGGER.info("[Tick] Client tick end - minecraft={}, level={}", minecraft, minecraft.level);

        final var simplyNoShading =
            (SimplyNoShadingImpl) ((SimplyNoShadingAware) (Object) minecraft).getSimplyNoShading();

        // Call onInitialize exactly once, on the first tick after the world is available.
        if (!simplyNoShading.context().initialized()) {
            simplyNoShading.onInitialize();
        }

        simplyNoShading.onClientTickEnd(minecraft);
    }

    @SubscribeEvent
    public static void onAddPackFinders(final AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }

        final var modFile = ModList.get()
            .getModFileById(SnsConstants.MODID)
            .getFile();

        final var packPath = modFile.findResource(
            "resourcepacks/" + SnsConstants.EXPERIMENTAL_ENTITY_SHADING_ID
        );

        final var locationInfo = new PackLocationInfo(
            SnsConstants.MODID + ":" + SnsConstants.EXPERIMENTAL_ENTITY_SHADING_ID,
            Component.literal("Simply No Entity-like Shading"),
            PackSource.BUILT_IN,
            Optional.empty()
        );

        final Pack.ResourcesSupplier supplier = new PathPackResources.PathResourcesSupplier(packPath);

        final var selectionConfig = new PackSelectionConfig(
            false,
            Pack.Position.BOTTOM,
            false
        );

        event.addRepositorySource(packConsumer -> {
            final var pack = Pack.readMetaAndCreate(locationInfo, supplier, PackType.CLIENT_RESOURCES, selectionConfig);
            if (pack != null) {
                packConsumer.accept(pack);
            }
        });
    }
}