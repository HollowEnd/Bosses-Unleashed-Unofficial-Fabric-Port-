package com.min01.unleashed.mixin;

import com.mojang.serialization.Lifecycle;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * The Celestial Field is a built-in mod dimension, but vanilla treats every
 * data-driven custom dimension as experimental and prompts on every load.
 */
@Mixin(WorldOpenFlows.class)
public abstract class MixinWorldOpenFlows
{
    @ModifyVariable(method = "confirmWorldCreation", at = @At("HEAD"), argsOnly = true)
    private static Lifecycle bossesUnleashed$acceptBuiltInDimension(Lifecycle lifecycle)
    {
        return Lifecycle.stable();
    }
}
