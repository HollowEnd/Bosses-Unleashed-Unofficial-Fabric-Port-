package com.min01.unleashed.item.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.item.model.CelestialJellyfishArmorModel;
import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class CelestialArmorRenderer implements ArmorRenderer
{
    private static final ResourceLocation TEXTURE = new ResourceLocation(BossesUnleashed.MODID, "textures/armor/celestial_jellyfish_armor.png");
    private CelestialJellyfishArmorModel<LivingEntity> model;

    @Override
    @SuppressWarnings("unchecked")
    public void render(PoseStack poseStack, MultiBufferSource buffers, ItemStack stack, LivingEntity entity,
        EquipmentSlot slot, int light, HumanoidModel<LivingEntity> contextModel)
    {
        if (this.model == null)
        {
            this.model = new CelestialJellyfishArmorModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(CelestialJellyfishArmorModel.LAYER_LOCATION));
        }
        contextModel.copyPropertiesTo(this.model);
        setVisible(this.model, slot);
        // The old renderer drew the same geometry once normally and once as a
        // full-bright additive layer, causing depth flicker. A single emissive
        // pass preserves the glow without overlapping surfaces.
        this.model.renderToBuffer(poseStack, buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE)), LightTexture.FULL_BLOCK,
            OverlayTexture.NO_OVERLAY, 0.8F, 0.8F, 0.8F, 1.0F);
        if (stack.hasFoil())
        {
            this.model.renderToBuffer(poseStack, buffers.getBuffer(RenderType.armorEntityGlint()), light,
                OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private static void setVisible(CelestialJellyfishArmorModel<?> model, EquipmentSlot slot)
    {
        model.helmet.visible = slot == EquipmentSlot.HEAD;
        model.chestplate.visible = slot == EquipmentSlot.CHEST;
        model.right_arm.visible = slot == EquipmentSlot.CHEST;
        model.left_arm.visible = slot == EquipmentSlot.CHEST;
        model.leggings.visible = slot == EquipmentSlot.LEGS;
        model.r_leg.visible = slot == EquipmentSlot.LEGS;
        model.l_leg.visible = slot == EquipmentSlot.LEGS;
        model.right_feet.visible = slot == EquipmentSlot.FEET;
        model.left_feet.visible = slot == EquipmentSlot.FEET;
    }
}
