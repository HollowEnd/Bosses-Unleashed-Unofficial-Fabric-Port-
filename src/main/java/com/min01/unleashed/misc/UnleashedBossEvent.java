package com.min01.unleashed.misc;

import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateBossBarPacket;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.registries.BuiltInRegistries;

public class UnleashedBossEvent extends ServerBossEvent
{
	private final Entity entity;
	
	public UnleashedBossEvent(Component component, Entity entity)
	{
		super(component, colorFor(entity), overlayFor(entity));
		this.entity = entity;
	}

	private static BossEvent.BossBarColor colorFor(Entity entity)
	{
		return isLumberjack(entity) ? BossEvent.BossBarColor.GREEN : BossEvent.BossBarColor.BLUE;
	}

	private static BossEvent.BossBarOverlay overlayFor(Entity entity)
	{
		// These otherwise-unused combinations survive in vanilla's boss packet and
		// provide a reliable client marker when HUD mods disrupt auxiliary packets.
		return isLumberjack(entity) ? BossEvent.BossBarOverlay.NOTCHED_12 : BossEvent.BossBarOverlay.NOTCHED_10;
	}

	private static boolean isLumberjack(Entity entity)
	{
		return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath().equals("mad_lumberjack");
	}
	
	@Override
    public void addPlayer(ServerPlayer serverPlayer) 
    {
        super.addPlayer(serverPlayer);
		UnleashedNetwork.sendNonLocal(new UpdateBossBarPacket(this.getId(), BuiltInRegistries.ENTITY_TYPE.getKey(this.entity.getType()), false), serverPlayer);
    }

    @Override
    public void removePlayer(ServerPlayer serverPlayer) 
    {
        super.removePlayer(serverPlayer);
		UnleashedNetwork.sendNonLocal(new UpdateBossBarPacket(this.getId(), BuiltInRegistries.ENTITY_TYPE.getKey(this.entity.getType()), true), serverPlayer);
    }
}
