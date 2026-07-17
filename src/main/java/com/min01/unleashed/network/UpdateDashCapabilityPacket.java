package com.min01.unleashed.network;

import java.util.UUID;

import net.minecraft.network.FriendlyByteBuf;

public record UpdateDashCapabilityPacket(UUID entityUUID, int dashTick)
{
    public static UpdateDashCapabilityPacket read(FriendlyByteBuf buf)
    {
        return new UpdateDashCapabilityPacket(buf.readUUID(), buf.readInt());
    }

    public void write(FriendlyByteBuf buf)
    {
        buf.writeUUID(this.entityUUID);
        buf.writeInt(this.dashTick);
    }
}
