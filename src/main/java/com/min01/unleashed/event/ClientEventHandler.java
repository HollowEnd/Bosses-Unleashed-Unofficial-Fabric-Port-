package com.min01.unleashed.event;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.model.BearTrapModel;
import com.min01.unleashed.entity.model.CelestialJellyfishModel;
import com.min01.unleashed.entity.model.CelestialOrbModel;
import com.min01.unleashed.entity.model.JellyfishModel;
import com.min01.unleashed.entity.model.MadLumberjackModel;
import com.min01.unleashed.entity.renderer.BearTrapRenderer;
import com.min01.unleashed.entity.renderer.CelestialBeamRenderer;
import com.min01.unleashed.entity.renderer.CelestialJellyfishRenderer;
import com.min01.unleashed.entity.renderer.CelestialOrbRenderer;
import com.min01.unleashed.entity.renderer.MadLumberjackRenderer;
import com.min01.unleashed.entity.renderer.NoneRenderer;
import com.min01.unleashed.item.CelestialJellyfishUmbrellaItem;
import com.min01.unleashed.item.UnleashedItems;
import com.min01.unleashed.item.model.CelestialJellyfishArmorModel;
import com.min01.unleashed.item.renderer.CelestialArmorRenderer;
import com.min01.unleashed.item.renderer.CelestialUmbrellaRenderer;
import com.min01.unleashed.particle.CelestialExplosionParticle;
import com.min01.unleashed.particle.UnleashedParticles;
import com.min01.unleashed.shader.UnleashedShaders;
import com.min01.unleashed.world.effects.CelestialFieldDimensionSpecialEffects;
import com.min01.unleashed.world.UnleashedWorlds;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;

public final class ClientEventHandler
{
    private ClientEventHandler() {}

    public static void register()
    {
        CelestialUmbrellaRenderer.registerModels();
        BuiltinItemRendererRegistry.INSTANCE.register(UnleashedItems.CELESTIAL_JELLYFISH_UMBRELLA.get(), new CelestialUmbrellaRenderer());
        ItemProperties.register(UnleashedItems.CELESTIAL_JELLYFISH_UMBRELLA.get(), new ResourceLocation("folded"),
            (stack, level, entity, seed) -> CelestialJellyfishUmbrellaItem.isUnfolded(stack) ? 0.0F : 1.0F);

        CelestialFieldDimensionSpecialEffects skyEffects = new CelestialFieldDimensionSpecialEffects();
        DimensionRenderingRegistry.registerDimensionEffects(new ResourceLocation(BossesUnleashed.MODID, "celestial_field"), skyEffects);
        DimensionRenderingRegistry.registerSkyRenderer(UnleashedWorlds.CELESTIAL_FIELD, context ->
            skyEffects.renderSky(context.world(), (int) context.world().getDayTime(), context.tickDelta(), context.matrixStack(),
                context.camera(), context.projectionMatrix(), false, () -> {}));
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new UnleashedShaders());
        ParticleFactoryRegistry.getInstance().register(UnleashedParticles.CELESTIAL_EXPLOSION.get(), CelestialExplosionParticle.Provider::new);

        EntityModelLayerRegistry.registerModelLayer(JellyfishModel.LAYER_LOCATION, JellyfishModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(CelestialJellyfishModel.LAYER_LOCATION, CelestialJellyfishModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(CelestialOrbModel.LAYER_LOCATION, CelestialOrbModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(CelestialJellyfishArmorModel.LAYER_LOCATION, CelestialJellyfishArmorModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MadLumberjackModel.LAYER_LOCATION, MadLumberjackModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(BearTrapModel.LAYER_LOCATION, BearTrapModel::createBodyLayer);

        EntityRendererRegistry.register(UnleashedEntities.CAMERA_SHAKE.get(), NoneRenderer::new);
        EntityRendererRegistry.register(UnleashedEntities.CELESTIAL_JELLYFISH.get(), CelestialJellyfishRenderer::new);
        EntityRendererRegistry.register(UnleashedEntities.CELESTIAL_ORB.get(), CelestialOrbRenderer::new);
        EntityRendererRegistry.register(UnleashedEntities.CELESTIAL_BEAM.get(), CelestialBeamRenderer::new);
        EntityRendererRegistry.register(UnleashedEntities.WORMHOLE.get(), NoneRenderer::new);
        EntityRendererRegistry.register(UnleashedEntities.BLACKHOLE.get(), NoneRenderer::new);
        EntityRendererRegistry.register(UnleashedEntities.MAD_LUMBERJACK.get(), MadLumberjackRenderer::new);
        EntityRendererRegistry.register(UnleashedEntities.BEAR_TRAP.get(), BearTrapRenderer::new);

        ArmorRenderer.register(new CelestialArmorRenderer(),
            UnleashedItems.CELESTIAL_JELLYFISH_MASK.get(),
            UnleashedItems.CELESTIAL_JELLYFISH_CHESTPLATE.get(),
            UnleashedItems.CELESTIAL_JELLYFISH_LEGGINGS.get(),
            UnleashedItems.CELESTIAL_JELLYFISH_BOOTS.get());
    }
}
