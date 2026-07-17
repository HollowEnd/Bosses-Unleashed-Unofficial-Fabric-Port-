package com.min01.unleashed.mixin;

import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.misc.UnleashedTags;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public abstract class MixinItemEntity
{
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void unleashed$protectCelestialDrops(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir)
    {
        ItemEntity item = (ItemEntity) (Object) this;
        if (source.getEntity() instanceof CelestialJellyfishEntity && item.getItem().is(UnleashedTags.UnleashedItems.EXPLOSION_IMMUNE))
        {
            cir.setReturnValue(false);
        }
    }
}
