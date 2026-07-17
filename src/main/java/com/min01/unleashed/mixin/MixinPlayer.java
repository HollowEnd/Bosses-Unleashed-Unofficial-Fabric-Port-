package com.min01.unleashed.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.min01.unleashed.world.UnleashedWorlds;
import com.min01.unleashed.capabilities.DashCapabilityImpl;
import com.min01.unleashed.capabilities.DashHolder;
import com.min01.unleashed.capabilities.IDashCapability;
import com.min01.unleashed.item.CelestialJellyfishUmbrellaItem;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

@Mixin(Player.class)
public abstract class MixinPlayer implements DashHolder
{
	private DashCapabilityImpl unleashed$dash;

	@Redirect(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getItem()Lnet/minecraft/world/item/Item;"))
	private Item unleashed$disableUmbrellaSweep(ItemStack stack)
	{
		Item item = stack.getItem();
		return item instanceof CelestialJellyfishUmbrellaItem ? Items.STICK : item;
	}

	@Override
	public IDashCapability unleashed$getDashCapability()
	{
		if (this.unleashed$dash == null)
		{
			this.unleashed$dash = new DashCapabilityImpl((Player) (Object) this);
		}
		return this.unleashed$dash;
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void unleashed$saveDash(CompoundTag tag, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci)
	{
		tag.put("BossesUnleashedDash", this.unleashed$getDashCapability().serializeNBT());
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void unleashed$loadDash(CompoundTag tag, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci)
	{
		if (tag.contains("BossesUnleashedDash", Tag.TAG_COMPOUND))
		{
			this.unleashed$getDashCapability().deserializeNBT(tag.getCompound("BossesUnleashedDash"));
		}
	}

    @Inject(method = "findRespawnPositionAndUseSpawnBlock", at = @At("HEAD"), cancellable = true)
    private static void findRespawnPositionAndUseSpawnBlock(ServerLevel pServerLevel, BlockPos pSpawnBlockPos, float pPlayerOrientation, boolean pIsRespawnForced, boolean pRespawnAfterWinningTheGame, CallbackInfoReturnable<Optional<Vec3>> cir)
    {
    	if(pServerLevel.dimension() == UnleashedWorlds.CELESTIAL_FIELD)
    	{
    		cir.setReturnValue(Optional.of(new Vec3((double)pSpawnBlockPos.getX() + 0.5D, (double)pSpawnBlockPos.getY() + 0.1D, (double)pSpawnBlockPos.getZ() + 0.5D)));
    	}
    }
}
