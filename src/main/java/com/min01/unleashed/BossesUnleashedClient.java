package com.min01.unleashed;

import com.min01.unleashed.event.ClientEventHandler;
import com.min01.unleashed.event.ClientEventHandlerForge;
import com.min01.unleashed.network.UnleashedNetworkClient;

import net.fabricmc.api.ClientModInitializer;

public final class BossesUnleashedClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        ClientEventHandler.register();
        ClientEventHandlerForge.register();
        UnleashedNetworkClient.registerReceivers();
    }
}
