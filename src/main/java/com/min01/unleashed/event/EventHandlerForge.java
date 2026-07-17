package com.min01.unleashed.event;

import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateStarfieldPacket;
import com.min01.unleashed.util.UnleashedUtil;
import com.min01.unleashed.world.UnleashedSavedData;
import com.min01.unleashed.world.UnleashedWorlds;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public final class EventHandlerForge
{
    private EventHandlerForge() {}

    public static void register()
    {
        ServerTickEvents.START_SERVER_TICK.register(server -> tickPlayers(server.getPlayerList().getPlayers()));
        ServerTickEvents.END_SERVER_TICK.register(server -> tickPlayers(server.getPlayerList().getPlayers()));

        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (level.dimension() == UnleashedWorlds.CELESTIAL_FIELD && !player.getAbilities().instabuild
                && player.getItemInHand(hand).getItem() instanceof BlockItem)
            {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer player && player.level.dimension() == UnleashedWorlds.CELESTIAL_FIELD)
            {
                UnleashedSavedData data = UnleashedSavedData.get(player.level);
                if (data != null && data.isJellyfishSpawned() && source.getEntity() instanceof CelestialJellyfishEntity)
                {
                    player.setRespawnPosition(UnleashedWorlds.CELESTIAL_FIELD, player.blockPosition(), player.getRespawnAngle(), player.isRespawnForced(), false);
                }
            }
        });

        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> onPlayerEnteredWorld(player));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> onPlayerEnteredWorld(handler.player)));
    }

    private static void tickPlayers(Iterable<ServerPlayer> players)
    {
        for (ServerPlayer player : players)
        {
            UnleashedUtil.tickDash(player);
            if (UnleashedUtil.isDash(player) && UnleashedUtil.getDashTick(player) % 2 == 0)
            {
                CelestialOrbEntity orb = new CelestialOrbEntity(UnleashedEntities.CELESTIAL_ORB.get(), player.level);
                orb.setPos(player.position());
                orb.setOwner(player);
                player.level.addFreshEntity(orb);
            }
        }
    }

    private static void onPlayerEnteredWorld(Player player)
    {
        if (player.level.isClientSide || player.level.dimension() != UnleashedWorlds.CELESTIAL_FIELD)
        {
            return;
        }
        UnleashedSavedData data = UnleashedSavedData.get(player.level);
        if (data == null)
        {
            return;
        }
        if (player instanceof ServerPlayer serverPlayer)
        {
            UnleashedNetwork.sendNonLocal(new UpdateStarfieldPacket(data.isStarfield()), serverPlayer);
        }
        if (UnleashedConfig.spawnJellyfish.get() && !data.isJellyfishSpawned())
        {
            CelestialJellyfishEntity jellyfish = new CelestialJellyfishEntity(UnleashedEntities.CELESTIAL_JELLYFISH.get(), player.level);
            float yRot = player.getRandom().nextFloat() * 360.0F;
            Vec3 position = UnleashedUtil.getLookPos(new Vec2(0.0F, player.getYHeadRot() + yRot), player.position(), 0, 4.5F, player.getRandom().nextInt(10, 20));
            jellyfish.setPos(position);
            player.level.addFreshEntity(jellyfish);
            data.setJellyfishSpawned(true);
        }
    }
}
