package com.min01.unleashed.network;

import com.min01.unleashed.misc.UnleashedEntityDataSerializers;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record AddShaderEffectPacket(ResourceKey<Level> dimension, String name, Vec3 pos, int lifeTime, float scale)
{
    public static AddShaderEffectPacket read(FriendlyByteBuf buf)
    {
        return new AddShaderEffectPacket(buf.readResourceKey(Registries.DIMENSION), buf.readUtf(), UnleashedEntityDataSerializers.readVec3(buf), buf.readInt(), buf.readFloat());
    }

    public void write(FriendlyByteBuf buf)
    {
        buf.writeResourceKey(this.dimension);
        buf.writeUtf(this.name);
        UnleashedEntityDataSerializers.writeVec3(buf, this.pos);
        buf.writeInt(this.lifeTime);
        buf.writeFloat(this.scale);
    }
}
