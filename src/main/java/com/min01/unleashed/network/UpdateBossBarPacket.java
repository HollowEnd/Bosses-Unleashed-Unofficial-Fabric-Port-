package com.min01.unleashed.network;

import java.util.UUID;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record UpdateBossBarPacket(UUID bossID, ResourceLocation name, boolean remove)
{
    public static UpdateBossBarPacket read(FriendlyByteBuf buf)
    {
        return new UpdateBossBarPacket(buf.readUUID(), buf.readResourceLocation(), buf.readBoolean());
    }

    public void write(FriendlyByteBuf buf)
    {
        buf.writeUUID(this.bossID);
        buf.writeResourceLocation(this.name);
        buf.writeBoolean(this.remove);
    }
}
