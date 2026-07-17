package com.min01.unleashed.misc;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.UnleashedEntities;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;

//https://github.com/BobMowzie/MowziesMobs-Public/blob/main/src/main/java/com/bobmowzie/mowziesmobs/client/gui/CustomBossBar.java
public class UnleashedBossBar 
{
    public static final Map<UUID, ResourceLocation> BOSS_MAP = new HashMap<>();
    public static final Map<ResourceLocation, UnleashedBossBar> BOSS_BAR_MAP = new HashMap<>();
    
    static 
    {
		register(() -> UnleashedEntities.CELESTIAL_JELLYFISH.get(), "celestial_jellyfish_bossbar", "celestial_jellyfish_bossbar_frame", 140, 32, 15, 0, 7, 9, 126, ChatFormatting.AQUA);
		register(() -> UnleashedEntities.MAD_LUMBERJACK.get(), "lumberjack_bossbar", "lumberjack_bossbar_frame", 132, 49, 25, -10, 0, 2, 128, ChatFormatting.DARK_GREEN);
    }

    private final ResourceLocation baseTexture;
    private final ResourceLocation overlayTexture;

    private final int textureWidth;
    private final int textureHeight;
    
    private final int xOffset;
    private final int yOffset;

    private final int verticalIncrement;
	    private final int fillOffset;
	    private final int fillWidth;

    private final ChatFormatting textColor;

	    public UnleashedBossBar(ResourceLocation baseTexture, ResourceLocation overlayTexture, int textureWidth, int textureHeight, int xOffset, int yOffset, int verticalIncrement, int fillOffset, int fillWidth, ChatFormatting textColor)
    {
        this.baseTexture = baseTexture;
        this.overlayTexture = overlayTexture;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
        this.xOffset = xOffset;
        this.yOffset = yOffset;
        this.verticalIncrement = verticalIncrement;
	        this.fillOffset = fillOffset;
	        this.fillWidth = fillWidth;
        this.textColor = textColor;
    }
    
	    public static void register(Supplier<EntityType<?>> supplier, String baseTexture, String overlayTexture, int textureWidth, int textureHeight, int xOffset, int yOffset, int verticalIncrement, int fillOffset, int fillWidth, ChatFormatting textColor)
    {
		ResourceLocation base = new ResourceLocation(BossesUnleashed.MODID, "textures/gui/" + baseTexture + ".png");
		ResourceLocation overlay = new ResourceLocation(BossesUnleashed.MODID, "textures/gui/" + overlayTexture + ".png");
		BOSS_BAR_MAP.put(BuiltInRegistries.ENTITY_TYPE.getKey(supplier.get()), new UnleashedBossBar(base, overlay, textureWidth, textureHeight, xOffset, yOffset, verticalIncrement, fillOffset, fillWidth, textColor));
    }

    public void draw(GuiGraphics guiGraphics, int x, int y, BossEvent event)
    {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, this.baseTexture);
        this.drawBar(guiGraphics, x + 1 + this.xOffset, y + this.yOffset, event);
    }

    /**
     * Resolve from the synchronized UUID first, then from the boss entity's
     * translation key. The latter keeps custom bars working if another HUD mod
     * causes the auxiliary mapping packet to arrive late or be discarded.
     */
    public static UnleashedBossBar resolve(UUID bossId, BossEvent event)
    {
        ResourceLocation entityType = BOSS_MAP.get(bossId);
        if (entityType == null && event.getName().getContents() instanceof TranslatableContents contents)
        {
            String key = contents.getKey();
            String prefix = "entity." + BossesUnleashed.MODID + ".";
            if (key.startsWith(prefix))
            {
                entityType = new ResourceLocation(BossesUnleashed.MODID, key.substring(prefix.length()));
            }
        }

        if (entityType == null)
        {
            String displayedName = event.getName().getString();
            for (ResourceLocation candidate : BOSS_BAR_MAP.keySet())
            {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(candidate);
                if (type != null && type.getDescription().getString().equals(displayedName))
                {
                    entityType = candidate;
                    break;
                }
            }
        }

        if (entityType == null && event.getColor() == BossEvent.BossBarColor.BLUE
            && event.getOverlay() == BossEvent.BossBarOverlay.NOTCHED_10)
        {
            entityType = BuiltInRegistries.ENTITY_TYPE.getKey(UnleashedEntities.CELESTIAL_JELLYFISH.get());
        }
        else if (entityType == null && event.getColor() == BossEvent.BossBarColor.GREEN
            && event.getOverlay() == BossEvent.BossBarOverlay.NOTCHED_12)
        {
            entityType = BuiltInRegistries.ENTITY_TYPE.getKey(UnleashedEntities.MAD_LUMBERJACK.get());
        }
        return entityType == null ? null : BOSS_BAR_MAP.get(entityType);
    }

	    private void drawBar(GuiGraphics guiGraphics, int x, int y, BossEvent event)
	    {
	        // These frame textures contain the empty bar background, so the health
	        // fill must be drawn over them rather than underneath them.
	        guiGraphics.blit(this.overlayTexture, x, y, 0, 0, this.textureWidth, this.textureHeight, this.textureWidth, this.textureHeight);
	        int visibleWidth = Mth.ceil(Mth.clamp(event.getProgress(), 0.0F, 1.0F) * this.fillWidth);
	        if(visibleWidth > 0)
	        {
	            guiGraphics.blit(this.baseTexture, x + this.fillOffset, y, this.fillOffset, 0, visibleWidth, this.textureHeight, this.textureWidth, this.textureHeight);
	        }
	    }
}
