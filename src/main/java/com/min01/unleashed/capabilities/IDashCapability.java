package com.min01.unleashed.capabilities;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

public interface IDashCapability
{
    void tick(LivingEntity entity);
    boolean isDash();
    void setDashTick(int tick);
    int getDashTick();
    CompoundTag serializeNBT();
    void deserializeNBT(CompoundTag nbt);
}
