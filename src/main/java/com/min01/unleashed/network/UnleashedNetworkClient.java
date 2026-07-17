package com.min01.unleashed.network;

import com.min01.unleashed.capabilities.DashCapabilityImpl;
import com.min01.unleashed.capabilities.DashHolder;
import com.min01.unleashed.entity.IAnimatable;
import com.min01.unleashed.event.ClientEventHandlerForge;
import com.min01.unleashed.misc.UnleashedBossBar;
import com.min01.unleashed.shader.UnleashedShaderEffects;
import com.min01.unleashed.shader.UnleashedShaderEffects.ShaderEffect;
import com.min01.unleashed.util.UnleashedUtil;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public final class UnleashedNetworkClient
{
    private UnleashedNetworkClient() {}

    public static void registerReceivers()
    {
        ClientPlayNetworking.registerGlobalReceiver(UnleashedNetwork.UPDATE_POS_ARRAY, (client, handler, buf, responseSender) -> {
            UpdatePosArrayPacket packet = UpdatePosArrayPacket.read(buf);
            client.execute(() -> {
                Entity entity = find(packet.entityUUID());
                if (entity instanceof IAnimatable animatable && packet.array() >= 0 && packet.array() < animatable.getPosArray().length)
                {
                    animatable.getPosArray()[packet.array()] = packet.pos();
                }
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(UnleashedNetwork.ADD_SHADER_EFFECT, (client, handler, buf, responseSender) -> {
            AddShaderEffectPacket packet = AddShaderEffectPacket.read(buf);
            client.execute(() -> UnleashedShaderEffects.EFFECTS.add(new ShaderEffect(packet.dimension(), packet.name(), packet.pos(), packet.lifeTime(), packet.scale())));
        });
        ClientPlayNetworking.registerGlobalReceiver(UnleashedNetwork.UPDATE_BOSS_BAR, (client, handler, buf, responseSender) -> {
            UpdateBossBarPacket packet = UpdateBossBarPacket.read(buf);
            client.execute(() -> {
                if (packet.remove()) UnleashedBossBar.BOSS_MAP.remove(packet.bossID());
                else UnleashedBossBar.BOSS_MAP.put(packet.bossID(), packet.name());
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(UnleashedNetwork.UPDATE_DASH, (client, handler, buf, responseSender) -> {
            UpdateDashCapabilityPacket packet = UpdateDashCapabilityPacket.read(buf);
            client.execute(() -> {
                Entity entity = find(packet.entityUUID());
                if (entity instanceof DashHolder holder && holder.unleashed$getDashCapability() instanceof DashCapabilityImpl dash)
                {
                    dash.setDashTickFromNetwork(packet.dashTick());
                }
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(UnleashedNetwork.UPDATE_STARFIELD, (client, handler, buf, responseSender) -> {
            UpdateStarfieldPacket packet = UpdateStarfieldPacket.read(buf);
            client.execute(() -> ClientEventHandlerForge.STARFIELD.set(packet.isStarfield()));
        });
    }

    private static Entity find(java.util.UUID uuid)
    {
        return Minecraft.getInstance().level == null ? null : UnleashedUtil.getEntityByUUID(Minecraft.getInstance().level, uuid);
    }
}
