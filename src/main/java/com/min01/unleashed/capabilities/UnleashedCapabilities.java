package com.min01.unleashed.capabilities;

import net.minecraft.world.entity.player.Player;

public final class UnleashedCapabilities
{
    private UnleashedCapabilities() {}

    public static IDashCapability get(Player player)
    {
        return ((DashHolder) player).unleashed$getDashCapability();
    }
}
