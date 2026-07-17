package com.min01.unleashed.entity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.min01.unleashed.util.UnleashedUtil;
import com.min01.unleashed.world.UnleashedSavedData;
import com.min01.unleashed.world.UnleashedWorlds;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class WormholeEntity extends Entity implements IShaderEffect
{
	public static final EntityDataAccessor<Boolean> CAN_DISAPPEAR = SynchedEntityData.defineId(WormholeEntity.class, EntityDataSerializers.BOOLEAN);
	private static final Map<UUID, Long> TELEPORT_COOLDOWNS = new HashMap<>();
	private static final int TELEPORT_COOLDOWN_TICKS = 240;
	
	public int disapperTick;
	
	public WormholeEntity(EntityType<?> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
		this.noCulling = true;
	}

	@Override
	protected void defineSynchedData() 
	{
		this.entityData.define(CAN_DISAPPEAR, false);
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag pCompound) 
	{
		this.setDisappear(pCompound.getBoolean("CanDisappear"));
		this.disapperTick = pCompound.getInt("DisappearTick");
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag pCompound) 
	{
		pCompound.putBoolean("CanDisappear", this.canDisappear());
		pCompound.putInt("DisappearTick", this.disapperTick);
	}
	
	@Override
	public void tick() 
	{
		super.tick();
		if(this.canDisappear())
		{
			this.disapperTick++;
			if(this.disapperTick >= 200)
			{
				this.discard();
			}
		}
		if(!this.level.isClientSide)
		{
			long gameTime = this.getServer().overworld().getGameTime();
			TELEPORT_COOLDOWNS.entrySet().removeIf(entry -> entry.getValue() <= gameTime);
			List<Player> players = this.level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(1.5F), player -> !this.isTeleportingOnCooldown(player, gameTime));
			List<Player> players1 = this.level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(5.0F));
			players.forEach(t ->
			{
				if(t instanceof ServerPlayer serverPlayer)
				{
					// The destination can be the same block as the still-active entry wormhole.
					// Keep a cross-dimension cooldown longer than that wormhole's disappearance
					// timer; ServerPlayer teleportation does not reliably retain vanilla portal
					// cooldown state across this custom dimension transfer.
					TELEPORT_COOLDOWNS.put(serverPlayer.getUUID(), gameTime + TELEPORT_COOLDOWN_TICKS);
					serverPlayer.setPortalCooldown();
					UnleashedSavedData data = UnleashedSavedData.get(this.getServer().getLevel(Level.OVERWORLD));
					if(this.level.dimension() == UnleashedWorlds.CELESTIAL_FIELD)
					{
						UnleashedUtil.teleportEntityToDimension(t, this.getServer().getLevel(data.getPrevDimension(serverPlayer.getUUID())), data.getPrevPos(serverPlayer.getUUID()).equals(BlockPos.ZERO) ? serverPlayer.level.getSharedSpawnPos() : data.getPrevPos(serverPlayer.getUUID()));
						serverPlayer.setRespawnPosition(data.getRespawnDimension(serverPlayer.getUUID()), data.getRespawnPos(serverPlayer.getUUID()).equals(BlockPos.ZERO) ? null : data.getRespawnPos(serverPlayer.getUUID()), serverPlayer.getRespawnAngle(), serverPlayer.isRespawnForced(), false);
					}
					else
					{
						data.setPrevPos(serverPlayer.getUUID(), serverPlayer.blockPosition());
						data.setPrevDimension(serverPlayer.getUUID(), serverPlayer.level.dimension());
						data.setRespawnDimension(serverPlayer.getUUID(), serverPlayer.getRespawnDimension());
						if(serverPlayer.getRespawnPosition() != null)
						{
							data.setRespawnPos(serverPlayer.getUUID(), serverPlayer.getRespawnPosition());
						}
						BlockPos blockPos = BlockPos.containing(0, 64, 0);
						UnleashedUtil.teleportEntityToDimension(t, this.getServer().getLevel(UnleashedWorlds.CELESTIAL_FIELD), blockPos);
						serverPlayer.setRespawnPosition(UnleashedWorlds.CELESTIAL_FIELD, blockPos, serverPlayer.getRespawnAngle(), serverPlayer.isRespawnForced(), false);
					}
					if(players1.isEmpty())
					{
						this.discard();
					}
					else
					{
						this.setDisappear(true);
					}
				}
			});
		}
	}

	private boolean isTeleportingOnCooldown(Player player, long gameTime)
	{
		return player.isOnPortalCooldown() || TELEPORT_COOLDOWNS.getOrDefault(player.getUUID(), 0L) > gameTime;
	}
	
	@Override
	public String getEffetName() 
	{
		return "Wormhole";
	}
	
	@Override
	public float getOffset() 
	{
		return this.getEyeHeight() - 0.25F;
	}
	
	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket()
	{
		return new ClientboundAddEntityPacket(this);
	}
	
	public void setDisappear(boolean value)
	{
		this.entityData.set(CAN_DISAPPEAR, value);
	}
	
	public boolean canDisappear()
	{
		return this.entityData.get(CAN_DISAPPEAR);
	}
}
