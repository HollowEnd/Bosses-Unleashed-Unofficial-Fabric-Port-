package com.min01.unleashed.mixin;

import com.min01.unleashed.misc.UnleashedArmPoses;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class MixinHumanoidModel
{
    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void unleashed$applyUmbrellaPose(LivingEntity entity, float limbSwing, float limbSwingAmount,
        float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci)
    {
        UnleashedArmPoses.applyUmbrellaPose((HumanoidModel<?>) (Object) this, entity);
    }
}
