package com.min01.unleashed.item;

import com.min01.unleashed.misc.UnleashedArmorMaterials;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class CelestialJellyfishArmorItem extends ArmorItem implements IGlowingArmor
{
	public CelestialJellyfishArmorItem(ArmorItem.Type type)
	{
		super(UnleashedArmorMaterials.CELESTIAL_JELLYFISH, type, new Item.Properties().rarity(Rarity.EPIC));
	}

}
