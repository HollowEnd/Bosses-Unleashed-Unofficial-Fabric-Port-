package com.min01.unleashed.misc;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.item.UnleashedItems;
import com.min01.unleashed.registry.RegistryEntry;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class UnleashedCreativeTabs
{
    public static final RegistryEntry<CreativeModeTab> BOSSES_UNLEASHED = register();

    private UnleashedCreativeTabs() {}

    public static void init() {}

    private static RegistryEntry<CreativeModeTab> register()
    {
        ResourceLocation id = new ResourceLocation(BossesUnleashed.MODID, "unleashed");
        CreativeModeTab tab = FabricItemGroup.builder()
            .title(Component.translatable("itemGroup.unleashed"))
            .icon(() -> new ItemStack(UnleashedItems.CELESTIAL_CORE.get()))
            .displayItems((enabledFeatures, output) -> {
                for (RegistryEntry<Item> item : UnleashedItems.ITEMS)
                {
                    output.accept(item.get());
                }
            })
            .build();
        return new RegistryEntry<>(Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, tab));
    }
}
