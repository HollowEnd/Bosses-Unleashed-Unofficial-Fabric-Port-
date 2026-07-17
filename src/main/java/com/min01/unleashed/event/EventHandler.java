package com.min01.unleashed.event;

import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.living.MadLumberjackEntity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

public final class EventHandler
{
    private EventHandler() {}

    public static void register()
    {
        FabricDefaultAttributeRegistry.register(UnleashedEntities.CELESTIAL_JELLYFISH.get(), CelestialJellyfishEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(UnleashedEntities.MAD_LUMBERJACK.get(), MadLumberjackEntity.createAttributes());
    }
}
