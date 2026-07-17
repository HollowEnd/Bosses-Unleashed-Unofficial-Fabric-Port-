package com.min01.unleashed.mixin;

import com.min01.unleashed.misc.UnleashedBossBar;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.world.BossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossHealthOverlay.class)
public abstract class MixinBossHealthOverlay
{
    /**
     * Replace only the bar texture draw. Vanilla remains responsible for
     * iteration, positioning, labels, and compatibility with other HUD mods.
     */
    @Inject(
        method = "drawBar(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/world/BossEvent;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void unleashed$drawCustomBar(GuiGraphics graphics, int x, int y, BossEvent event, CallbackInfo ci)
    {
        UnleashedBossBar custom = UnleashedBossBar.resolve(event.getId(), event);
        if (custom != null)
        {
            custom.draw(graphics, x, y, event);
            ci.cancel();
        }
    }
}
