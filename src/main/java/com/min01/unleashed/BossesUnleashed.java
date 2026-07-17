package com.min01.unleashed;

import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.event.EventHandler;
import com.min01.unleashed.event.EventHandlerForge;
import com.min01.unleashed.item.UnleashedItems;
import com.min01.unleashed.misc.UnleashedCreativeTabs;
import com.min01.unleashed.misc.UnleashedEntityDataSerializers;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.particle.UnleashedParticles;
import com.min01.unleashed.sound.UnleashedSounds;
import com.min01.unleashed.world.UnleashedStructures;
import com.min01.unleashed.world.RocksCompatibility;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class BossesUnleashed implements ModInitializer
{
    public static final String MODID = "bossesunleashed";

    @Override
    public void onInitialize()
    {
        UnleashedConfig.load();
        UnleashedEntityDataSerializers.init();
        UnleashedEntities.init();
        UnleashedItems.init();
        UnleashedCreativeTabs.init();
        UnleashedParticles.init();
        UnleashedSounds.init();
        UnleashedStructures.init();
        RocksCompatibility.register();

        EventHandler.register();
        EventHandlerForge.register();
        UnleashedNetwork.registerServerReceivers();
        ServerLifecycleEvents.SERVER_STARTED.register(UnleashedNetwork::setServer);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> UnleashedNetwork.setServer(null));
    }
}
