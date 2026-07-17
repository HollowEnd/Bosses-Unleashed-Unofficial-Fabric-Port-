package com.min01.unleashed.item.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.item.CelestialJellyfishUmbrellaItem;
import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class CelestialUmbrellaRenderer implements BuiltinItemRendererRegistry.DynamicItemRenderer
{
    public static final ResourceLocation OPEN_INVENTORY = id("item/celestial_jellyfish_umbrella_inventory");
    public static final ResourceLocation OPEN_IN_HAND = id("item/celestial_jellyfish_umbrella_in_hand");
    public static final ResourceLocation FOLDED_INVENTORY = id("item/celestial_jellyfish_umbrella_folded_inventory");
    public static final ResourceLocation FOLDED_IN_HAND = id("item/celestial_jellyfish_umbrella_folded_in_hand");

    public static void registerModels()
    {
        ModelLoadingPlugin.register(context -> context.addModels(OPEN_INVENTORY, OPEN_IN_HAND, FOLDED_INVENTORY, FOLDED_IN_HAND));
    }

    @Override
    public void render(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
        MultiBufferSource buffers, int light, int overlay)
    {
        boolean inventory = context == ItemDisplayContext.GUI || context == ItemDisplayContext.GROUND || context == ItemDisplayContext.FIXED;
        boolean folded = !CelestialJellyfishUmbrellaItem.isUnfolded(stack);
        ResourceLocation modelId = folded
            ? (inventory ? FOLDED_INVENTORY : FOLDED_IN_HAND)
            : (inventory ? OPEN_INVENTORY : OPEN_IN_HAND);
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel model = minecraft.getModelManager().getModel(modelId);
        boolean leftHand = context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
            || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;

        // ItemRenderer has already applied the builtin/entity model's -0.5 origin
        // translation before Fabric invokes this renderer. The delegated baked model
        // applies that translation itself, so undo the outer one to avoid shifting the
        // inventory icon outside its slot and hanging the hand model below the grip.
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        minecraft.getItemRenderer().render(stack, context, leftHand, poseStack, buffers, light, overlay, model);
        poseStack.popPose();
    }

    private static ResourceLocation id(String path)
    {
        return new ResourceLocation(BossesUnleashed.MODID, path);
    }
}
