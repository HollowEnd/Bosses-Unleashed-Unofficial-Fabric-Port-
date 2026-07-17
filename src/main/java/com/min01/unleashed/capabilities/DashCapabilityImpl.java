package com.min01.unleashed.capabilities;

import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateDashCapabilityPacket;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class DashCapabilityImpl implements IDashCapability
{
    private int dashTick;
    private final Entity entity;

    public DashCapabilityImpl(Entity entity)
    {
        this.entity = entity;
    }

    @Override
    public CompoundTag serializeNBT()
    {
        CompoundTag nbt = new CompoundTag();
        nbt.putInt("DashTick", this.dashTick);
        return nbt;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt)
    {
        this.setDashTickInternal(Math.max(0, nbt.getInt("DashTick")), false);
    }

    @Override
    public void tick(LivingEntity entity)
    {
        if (this.dashTick > 0)
        {
            this.setDashTick(this.dashTick - 1);
        }
    }

    @Override
    public boolean isDash()
    {
        return this.dashTick > 0;
    }

    @Override
    public void setDashTick(int tick)
    {
        this.setDashTickInternal(Math.max(0, tick), true);
    }

    public void setDashTickFromNetwork(int tick)
    {
        this.setDashTickInternal(Math.max(0, tick), false);
    }

    private void setDashTickInternal(int tick, boolean synchronize)
    {
        if (this.dashTick == tick)
        {
            return;
        }
        this.dashTick = tick;
        if (synchronize && !this.entity.level.isClientSide)
        {
            UnleashedNetwork.sendTrackingAndSelf(this.entity, new UpdateDashCapabilityPacket(this.entity.getUUID(), this.dashTick));
        }
    }

    @Override
    public int getDashTick()
    {
        return this.dashTick;
    }
}
