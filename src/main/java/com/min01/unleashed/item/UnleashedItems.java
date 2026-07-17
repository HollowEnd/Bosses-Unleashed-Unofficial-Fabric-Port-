package com.min01.unleashed.item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.registry.RegistryEntry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;

public final class UnleashedItems
{
    private static final List<RegistryEntry<Item>> MUTABLE_ITEMS = new ArrayList<>();
    public static final List<RegistryEntry<Item>> ITEMS = Collections.unmodifiableList(MUTABLE_ITEMS);

    public static final RegistryEntry<Item> CELESTIAL_CORE = register("celestial_core", () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryEntry<Item> CELESTIAL_JELLY = register("celestial_jelly", CelestialJellyItem::new);
    public static final RegistryEntry<Item> CELESTIAL_JELLYFISH_UMBRELLA = register("celestial_jellyfish_umbrella", CelestialJellyfishUmbrellaItem::new);
    public static final RegistryEntry<Item> CELESTIAL_JELLYFISH_MASK = register("celestial_jellyfish_mask", () -> new CelestialJellyfishArmorItem(Type.HELMET));
    public static final RegistryEntry<Item> CELESTIAL_JELLYFISH_CHESTPLATE = register("celestial_jellyfish_chestplate", () -> new CelestialJellyfishArmorItem(Type.CHESTPLATE));
    public static final RegistryEntry<Item> CELESTIAL_JELLYFISH_LEGGINGS = register("celestial_jellyfish_leggings", () -> new CelestialJellyfishArmorItem(Type.LEGGINGS));
    public static final RegistryEntry<Item> CELESTIAL_JELLYFISH_BOOTS = register("celestial_jellyfish_boots", () -> new CelestialJellyfishArmorItem(Type.BOOTS));
    public static final RegistryEntry<Item> CELESTIAL_JELLYFISH_SPAWN_EGG = registerSpawnEgg("celestial_jellyfish_spawn_egg", UnleashedEntities.CELESTIAL_JELLYFISH, 9757695, 10841311);
    public static final RegistryEntry<Item> GIANT_AXE_HEAD = register("giant_axe_head", () -> new Item(new Item.Properties()));
    public static final RegistryEntry<Item> HEAVY_GUN_BARREL = register("heavy_gun_barrel", () -> new Item(new Item.Properties()));
    public static final RegistryEntry<Item> OLD_LOG = register("old_log", () -> new Item(new Item.Properties()));
    public static final RegistryEntry<Item> RUSTY_BEAR_TRAP_PART = register("rusty_bear_trap_part", () -> new Item(new Item.Properties()));
    public static final RegistryEntry<Item> SOAKED_CLOTH = register("soaked_cloth", () -> new Item(new Item.Properties()));
    public static final RegistryEntry<Item> MAD_LUMBERJACK_SPAWN_EGG = registerSpawnEgg("the_mad_lumberjack_spawn_egg", UnleashedEntities.MAD_LUMBERJACK, 6496538, 3804425);

    private UnleashedItems() {}

    public static void init() {}

    public static RegistryEntry<Item> registerBlockItem(String name, Supplier<Block> block, Item.Properties properties)
    {
        return register(name, () -> new BlockItem(block.get(), properties));
    }

    private static <T extends Mob> RegistryEntry<Item> registerSpawnEgg(String name, Supplier<EntityType<T>> entity, int primary, int secondary)
    {
        return register(name, () -> new SpawnEggItem(entity.get(), primary, secondary, new Item.Properties()));
    }

    private static RegistryEntry<Item> register(String name, Supplier<? extends Item> supplier)
    {
        ResourceLocation id = new ResourceLocation(BossesUnleashed.MODID, name);
        RegistryEntry<Item> entry = new RegistryEntry<>(Registry.register(BuiltInRegistries.ITEM, id, supplier.get()));
        MUTABLE_ITEMS.add(entry);
        return entry;
    }
}
