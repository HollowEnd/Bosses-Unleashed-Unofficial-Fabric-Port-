package com.min01.unleashed.world;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.registry.RegistryEntry;
import com.min01.unleashed.world.structure.LumberjackHutStructure;
import com.min01.unleashed.world.structure.LumberjackHutStructurePiece;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public final class UnleashedStructures
{
    public static final RegistryEntry<StructureType<LumberjackHutStructure>> LUMBERJACK_HUT = registerStructure("lumberjack_hut", () -> LumberjackHutStructure.CODEC);
    public static final RegistryEntry<StructurePieceType.StructureTemplateType> LUMBERJACK_HUT_PIECE = registerPiece("lumberjack_hut_piece", LumberjackHutStructurePiece::new);

    private UnleashedStructures() {}

    public static void init() {}

    private static <T extends net.minecraft.world.level.levelgen.structure.Structure> RegistryEntry<StructureType<T>> registerStructure(String name, StructureType<T> type)
    {
        ResourceLocation id = new ResourceLocation(BossesUnleashed.MODID, name);
        return new RegistryEntry<>(Registry.register(BuiltInRegistries.STRUCTURE_TYPE, id, type));
    }

    private static RegistryEntry<StructurePieceType.StructureTemplateType> registerPiece(String name, StructurePieceType.StructureTemplateType type)
    {
        ResourceLocation id = new ResourceLocation(BossesUnleashed.MODID, name);
        return new RegistryEntry<>(Registry.register(BuiltInRegistries.STRUCTURE_PIECE, id, type));
    }
}
