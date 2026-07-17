package com.min01.unleashed.sound;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.registry.RegistryEntry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class UnleashedSounds
{
    public static final RegistryEntry<SoundEvent> CELESTIAL_JELLYFISH_HURT = registerSound("celestial_jellyfish_hurt");
    public static final RegistryEntry<SoundEvent> CELESTIAL_JELLYFISH_DASH = registerSound("celestial_jellyfish_dash");
    public static final RegistryEntry<SoundEvent> CELESTIAL_JELLYFISH_TRANSFORM = registerSound("celestial_jellyfish_transform");
    public static final RegistryEntry<SoundEvent> CELESTIAL_JELLYFISH_EXPLOSION = registerSound("celestial_jellyfish_explosion");
    public static final RegistryEntry<SoundEvent> CELESTIAL_JELLYFISH_REWIND = registerSound("celestial_jellyfish_rewind");

    private UnleashedSounds() {}

    public static void init() {}

    private static RegistryEntry<SoundEvent> registerSound(String name)
    {
        ResourceLocation id = new ResourceLocation(BossesUnleashed.MODID, name);
        return new RegistryEntry<>(Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id)));
    }
}
