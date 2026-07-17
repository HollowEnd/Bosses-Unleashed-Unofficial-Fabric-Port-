package com.min01.unleashed.network;

import net.minecraft.network.FriendlyByteBuf;

public record UpdateStarfieldPacket(boolean isStarfield)
{
    public static UpdateStarfieldPacket read(FriendlyByteBuf buf)
    {
        return new UpdateStarfieldPacket(buf.readBoolean());
    }

    public void write(FriendlyByteBuf buf)
    {
        buf.writeBoolean(this.isStarfield);
    }
}
