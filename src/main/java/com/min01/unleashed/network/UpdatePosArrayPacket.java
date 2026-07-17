package com.min01.unleashed.network;

import java.util.UUID;

import com.min01.unleashed.misc.UnleashedEntityDataSerializers;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

public record UpdatePosArrayPacket(UUID entityUUID, Vec3 pos, int array)
{
    public static UpdatePosArrayPacket read(FriendlyByteBuf buf)
    {
        return new UpdatePosArrayPacket(buf.readUUID(), UnleashedEntityDataSerializers.readVec3(buf), buf.readInt());
    }

    public void write(FriendlyByteBuf buf)
    {
        buf.writeUUID(this.entityUUID);
        UnleashedEntityDataSerializers.writeVec3(buf, this.pos);
        buf.writeInt(this.array);
    }
}
