package com.min01.unleashed.particle;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.registry.RegistryEntry;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;

public final class UnleashedParticles
{
    public static final RegistryEntry<SimpleParticleType> CELESTIAL_EXPLOSION = register("celestial_explosion", FabricParticleTypes.simple(false));

    private UnleashedParticles() {}

    public static void init() {}

    private static <T extends ParticleType<?>> RegistryEntry<T> register(String name, T type)
    {
        ResourceLocation id = new ResourceLocation(BossesUnleashed.MODID, name);
        return new RegistryEntry<>(Registry.register(BuiltInRegistries.PARTICLE_TYPE, id, type));
    }
}
