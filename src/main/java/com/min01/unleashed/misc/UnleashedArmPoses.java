package com.min01.unleashed.misc;

import com.min01.unleashed.item.CelestialJellyfishUmbrellaItem;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class UnleashedArmPoses
{
    private UnleashedArmPoses() {}

    public static void applyUmbrellaPose(HumanoidModel<?> model, LivingEntity entity)
    {
        apply(model, entity, HumanoidArm.RIGHT);
        apply(model, entity, HumanoidArm.LEFT);
    }

    private static void apply(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm)
    {
        ItemStack stack = entity.getItemInHand(arm == HumanoidArm.LEFT ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (stack.getItem() instanceof CelestialJellyfishUmbrellaItem && entity.getDeltaMovement().y < -0.1F
            && CelestialJellyfishUmbrellaItem.isUnfolded(stack))
        {
            ModelPart armPart = arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
            armPart.xRot += Math.toRadians(-80.0F);
        }
    }
}
