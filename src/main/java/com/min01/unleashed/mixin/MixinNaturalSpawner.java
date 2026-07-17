package com.min01.unleashed.mixin;

import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.WormholeEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(NaturalSpawner.class)
public abstract class MixinNaturalSpawner
{
    @Redirect(method = "spawnCategoryForPosition(Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/NaturalSpawner$SpawnPredicate;Lnet/minecraft/world/level/NaturalSpawner$AfterSpawnCallback;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntityWithPassengers(Lnet/minecraft/world/entity/Entity;)V"))
    private static void unleashed$replaceNaturalEnderman(ServerLevel level, Entity entity)
    {
        String entityPath = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
        if (level.dimension() == Level.END && entityPath.contains("enderman")
            && level.random.nextDouble() <= UnleashedConfig.wormholeSpawnChance.get() / 100.0D)
        {
            WormholeEntity wormhole = new WormholeEntity(UnleashedEntities.WORMHOLE.get(), level);
            wormhole.setPos(entity.position());
            level.addFreshEntity(wormhole);
            System.out.println("[Bosses Unleashed] Spawned a wormhole in place of "
                + BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()) + " at " + entity.blockPosition());
            return;
        }

        level.addFreshEntityWithPassengers(entity);
    }
}
