package com.min01.unleashed.network;

import java.util.Collection;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.IAnimatable;
import com.min01.unleashed.util.UnleashedUtil;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class UnleashedNetwork
{
    public static final ResourceLocation UPDATE_POS_ARRAY = id("update_pos_array");
    public static final ResourceLocation ADD_SHADER_EFFECT = id("add_shader_effect");
    public static final ResourceLocation UPDATE_BOSS_BAR = id("update_boss_bar");
    public static final ResourceLocation UPDATE_DASH = id("update_dash");
    public static final ResourceLocation UPDATE_STARFIELD = id("update_starfield");

    private static MinecraftServer server;

    private UnleashedNetwork() {}

    public static void setServer(MinecraftServer value)
    {
        server = value;
    }

    public static void registerServerReceivers()
    {
        ServerPlayNetworking.registerGlobalReceiver(UPDATE_POS_ARRAY, (minecraftServer, player, handler, buf, responseSender) -> {
            UpdatePosArrayPacket packet = UpdatePosArrayPacket.read(buf);
            minecraftServer.execute(() -> applyClientPositionUpdate(player, packet));
        });
    }

    private static void applyClientPositionUpdate(ServerPlayer player, UpdatePosArrayPacket packet)
    {
        if (packet.array() < 0 || packet.array() >= 3 || !isFinite(packet.pos()))
        {
            return;
        }
        Entity entity = UnleashedUtil.getEntityByUUID(player.level, packet.entityUUID());
        if (entity instanceof IAnimatable animatable && player.distanceToSqr(entity) <= 128.0D * 128.0D
            && packet.pos().distanceToSqr(entity.position()) <= 32.0D * 32.0D)
        {
            animatable.getPosArray()[packet.array()] = packet.pos();
        }
    }

    private static boolean isFinite(Vec3 pos)
    {
        return Double.isFinite(pos.x) && Double.isFinite(pos.y) && Double.isFinite(pos.z);
    }

    public static void sendToServer(Object message)
    {
        FriendlyByteBuf buf = encode(message);
        ServerboundSender.send(idFor(message), buf);
    }

    public static void sendNonLocal(Object message, ServerPlayer player)
    {
        ServerPlayNetworking.send(player, idFor(message), encode(message));
    }

    public static void sendToAll(Object message)
    {
        if (server == null)
        {
            return;
        }
        send(message, PlayerLookup.all(server));
    }

    public static void sendTrackingAndSelf(Entity entity, Object message)
    {
        Collection<ServerPlayer> players = new java.util.LinkedHashSet<>(PlayerLookup.tracking(entity));
        if (entity instanceof ServerPlayer player)
        {
            players.add(player);
        }
        send(message, players);
    }

    private static void send(Object message, Iterable<ServerPlayer> players)
    {
        ResourceLocation id = idFor(message);
        for (ServerPlayer player : players)
        {
            ServerPlayNetworking.send(player, id, encode(message));
        }
    }

    private static ResourceLocation idFor(Object message)
    {
        if (message instanceof UpdatePosArrayPacket) return UPDATE_POS_ARRAY;
        if (message instanceof AddShaderEffectPacket) return ADD_SHADER_EFFECT;
        if (message instanceof UpdateBossBarPacket) return UPDATE_BOSS_BAR;
        if (message instanceof UpdateDashCapabilityPacket) return UPDATE_DASH;
        if (message instanceof UpdateStarfieldPacket) return UPDATE_STARFIELD;
        throw new IllegalArgumentException("Unknown Bosses Unleashed packet: " + message.getClass().getName());
    }

    private static FriendlyByteBuf encode(Object message)
    {
        FriendlyByteBuf buf = PacketByteBufs.create();
        if (message instanceof UpdatePosArrayPacket packet) packet.write(buf);
        else if (message instanceof AddShaderEffectPacket packet) packet.write(buf);
        else if (message instanceof UpdateBossBarPacket packet) packet.write(buf);
        else if (message instanceof UpdateDashCapabilityPacket packet) packet.write(buf);
        else if (message instanceof UpdateStarfieldPacket packet) packet.write(buf);
        else throw new IllegalArgumentException("Unknown Bosses Unleashed packet: " + message.getClass().getName());
        return buf;
    }

    private static ResourceLocation id(String path)
    {
        return new ResourceLocation(BossesUnleashed.MODID, path);
    }

    /** Isolates the client networking class from dedicated-server class loading. */
    private static final class ServerboundSender
    {
        private static void send(ResourceLocation id, FriendlyByteBuf buf)
        {
            net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(id, buf);
        }
    }
}
