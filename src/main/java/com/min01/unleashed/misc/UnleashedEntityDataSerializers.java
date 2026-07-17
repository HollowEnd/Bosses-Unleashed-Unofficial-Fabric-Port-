package com.min01.unleashed.misc;

import com.min01.unleashed.registry.RegistryEntry;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.phys.Vec3;

public final class UnleashedEntityDataSerializers
{
    public static final RegistryEntry<EntityDataSerializer<Vec3>> VEC3 = new RegistryEntry<>(
        EntityDataSerializer.simple(UnleashedEntityDataSerializers::writeVec3, UnleashedEntityDataSerializers::readVec3));
    private static boolean registered;

    private UnleashedEntityDataSerializers() {}

    public static synchronized void init()
    {
        if (!registered)
        {
            EntityDataSerializers.registerSerializer(VEC3.get());
            registered = true;
        }
    }

    public static ByteBuf writeVec3(FriendlyByteBuf buf, Vec3 vec3)
    {
        buf.writeDouble(vec3.x);
        buf.writeDouble(vec3.y);
        buf.writeDouble(vec3.z);
        return buf;
    }

    public static Vec3 readVec3(ByteBuf buf)
    {
        return new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }
}
