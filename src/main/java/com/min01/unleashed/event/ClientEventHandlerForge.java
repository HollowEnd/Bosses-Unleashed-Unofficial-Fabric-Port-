package com.min01.unleashed.event;

import java.util.concurrent.atomic.AtomicBoolean;

import com.min01.unleashed.shader.UnleashedShaderEffects;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class ClientEventHandlerForge
{
    public static final AtomicBoolean STARFIELD = new AtomicBoolean();

    private ClientEventHandlerForge() {}

    public static void register()
    {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player != null && client.level != null)
            {
                if (!client.isPaused())
                {
                    UnleashedShaderEffects.EFFECTS.removeIf(effect -> !effect.isAlive());
                }
            }
            else
            {
                STARFIELD.set(false);
            }
        });
    }
}
