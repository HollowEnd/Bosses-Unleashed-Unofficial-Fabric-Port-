package com.min01.unleashed.entity;

import com.google.common.collect.ImmutableSet;
import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.living.MadLumberjackEntity;
import com.min01.unleashed.entity.projectile.BearTrapEntity;
import com.min01.unleashed.entity.projectile.CelestialBeamEntity;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.registry.RegistryEntry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.flag.FeatureFlags;

public final class UnleashedEntities
{
    public static final RegistryEntry<EntityType<CameraShakeEntity>> CAMERA_SHAKE = registerEntity("camera_shake", CameraShakeEntity::new, MobCategory.MISC, 0.0F, 0.0F, false, 5, 3);
    public static final RegistryEntry<EntityType<CelestialJellyfishEntity>> CELESTIAL_JELLYFISH = registerEntity("celestial_jellyfish", CelestialJellyfishEntity::new, MobCategory.MONSTER, 0.875F, 0.5F, true, 100, 3);
    public static final RegistryEntry<EntityType<CelestialOrbEntity>> CELESTIAL_ORB = registerEntity("celestial_orb", CelestialOrbEntity::new, MobCategory.MISC, 1.25F, 1.25F, true, 100, 3);
    public static final RegistryEntry<EntityType<CelestialBeamEntity>> CELESTIAL_BEAM = registerEntity("celestial_beam", CelestialBeamEntity::new, MobCategory.MISC, 0.1F, 0.1F, false, 5, 1);
    public static final RegistryEntry<EntityType<WormholeEntity>> WORMHOLE = registerEntity("wormhole", WormholeEntity::new, MobCategory.MISC, 3.0F, 3.0F, false, 100, 3);
    public static final RegistryEntry<EntityType<BlackholeEntity>> BLACKHOLE = registerEntity("blackhole", BlackholeEntity::new, MobCategory.MISC, 5.0F, 5.0F, false, 100, 3);
    public static final RegistryEntry<EntityType<MadLumberjackEntity>> MAD_LUMBERJACK = registerEntity("the_mad_lumberjack", MadLumberjackEntity::new, MobCategory.MONSTER, 2.75F, 4.875F, false, 5, 3);
    public static final RegistryEntry<EntityType<BearTrapEntity>> BEAR_TRAP = registerEntity("bear_trap", BearTrapEntity::new, MobCategory.MISC, 2.875F, 0.25F, false, 5, 3);

    private UnleashedEntities() {}

    public static void init() {}

    private static <T extends Entity> RegistryEntry<EntityType<T>> registerEntity(String name,
        EntityType.EntityFactory<T> factory, MobCategory category, float width, float height,
        boolean fireImmune, int trackingRange, int updateInterval)
    {
        ResourceLocation id = new ResourceLocation(BossesUnleashed.MODID, name);
        EntityType<T> type = new EntityType<>(
            factory,
            category,
            true,
            true,
            fireImmune,
            category == MobCategory.CREATURE || category == MobCategory.MISC,
            ImmutableSet.of(),
            EntityDimensions.scalable(width, height),
            trackingRange,
            updateInterval,
            FeatureFlags.VANILLA_SET
        );
        return new RegistryEntry<>(Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type));
    }
}
