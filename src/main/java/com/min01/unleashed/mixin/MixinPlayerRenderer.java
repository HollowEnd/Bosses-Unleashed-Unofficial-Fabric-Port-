package com.min01.unleashed.mixin;

import com.min01.unleashed.item.CelestialJellyfishArmorItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class MixinPlayerRenderer
{
    @Unique private boolean unleashed$hatVisible;
    @Unique private boolean unleashed$jacketVisible;
    @Unique private boolean unleashed$leftSleeveVisible;
    @Unique private boolean unleashed$rightSleeveVisible;
    @Unique private boolean unleashed$leftPantsVisible;
    @Unique private boolean unleashed$rightPantsVisible;

    @Inject(
        method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/player/PlayerRenderer;setModelProperties(Lnet/minecraft/client/player/AbstractClientPlayer;)V", shift = At.Shift.AFTER)
    )
    private void unleashed$hideCoveredSkinLayers(AbstractClientPlayer player, float yaw, float partialTick,
        PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci)
    {
        PlayerModel<AbstractClientPlayer> model = ((PlayerRenderer) (Object) this).getModel();
        this.unleashed$hatVisible = model.hat.visible;
        this.unleashed$jacketVisible = model.jacket.visible;
        this.unleashed$leftSleeveVisible = model.leftSleeve.visible;
        this.unleashed$rightSleeveVisible = model.rightSleeve.visible;
        this.unleashed$leftPantsVisible = model.leftPants.visible;
        this.unleashed$rightPantsVisible = model.rightPants.visible;

        if (player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof CelestialJellyfishArmorItem)
        {
            model.hat.visible = false;
        }
        if (player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof CelestialJellyfishArmorItem)
        {
            model.jacket.visible = false;
            model.leftSleeve.visible = false;
            model.rightSleeve.visible = false;
        }
        if (player.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof CelestialJellyfishArmorItem
            || player.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof CelestialJellyfishArmorItem)
        {
            model.leftPants.visible = false;
            model.rightPants.visible = false;
        }
    }

    @Inject(
        method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At("TAIL")
    )
    private void unleashed$restoreSkinLayers(AbstractClientPlayer player, float yaw, float partialTick,
        PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci)
    {
        PlayerModel<AbstractClientPlayer> model = ((PlayerRenderer) (Object) this).getModel();
        model.hat.visible = this.unleashed$hatVisible;
        model.jacket.visible = this.unleashed$jacketVisible;
        model.leftSleeve.visible = this.unleashed$leftSleeveVisible;
        model.rightSleeve.visible = this.unleashed$rightSleeveVisible;
        model.leftPants.visible = this.unleashed$leftPantsVisible;
        model.rightPants.visible = this.unleashed$rightPantsVisible;
    }
}
