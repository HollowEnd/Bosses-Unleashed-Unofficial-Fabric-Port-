package com.min01.unleashed.mixin;

import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.CameraShakeEntity;
import com.mojang.math.Axis;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class MixinCamera
{
    @Shadow private float xRot;
    @Shadow private float yRot;
    @Shadow private Quaternionf rotation;
    @Shadow protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "setup", at = @At("TAIL"))
    private void unleashed$applyCameraShake(BlockGetter level, Entity cameraEntity, boolean detached,
        boolean mirror, float partialTick, CallbackInfo ci)
    {
        if (!(cameraEntity instanceof Player player) || !UnleashedConfig.cameraShakes.get())
        {
            return;
        }
        float amplitude = 0.0F;
        for (CameraShakeEntity shake : player.level.getEntitiesOfClass(CameraShakeEntity.class, player.getBoundingBox().inflate(100.0F)))
        {
            if (shake.distanceTo(player) < shake.getRadius())
            {
                amplitude += shake.getShakeAmount(player, partialTick);
            }
        }
        amplitude = Math.min(amplitude, 1.0F);
        if (amplitude <= 0.0F)
        {
            return;
        }
        float time = player.tickCount + partialTick;
        float pitch = amplitude * (float) Math.cos(time * 3.0F + 2.0F) * 25.0F;
        float yaw = amplitude * (float) Math.cos(time * 5.0F + 1.0F) * 25.0F;
        float roll = amplitude * (float) Math.cos(time * 4.0F) * 25.0F;
        this.setRotation(this.yRot + yaw, this.xRot + pitch);
        this.rotation.mul(Axis.ZP.rotationDegrees(roll));
    }
}
