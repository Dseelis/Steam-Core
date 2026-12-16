package com.steam.steamcore.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.steam.steamcore.Config;
import com.steam.steamcore.SteamCore;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ConfigurableRandomSpreadPlacement extends RandomSpreadStructurePlacement {
    private static final MapCodec<ConfigurableRandomSpreadPlacement> CODEC =
            RecordCodecBuilder.<ConfigurableRandomSpreadPlacement>mapCodec(instance -> {
                var base = placementCodec(instance);
                return instance.group(
                        base.t1(), base.t2(), base.t3(), base.t4(), base.t5(),
                        Codec.intRange(0, 4096).fieldOf("spacing").forGetter(RandomSpreadStructurePlacement::spacing),
                        Codec.intRange(0, 4096).fieldOf("separation").forGetter(RandomSpreadStructurePlacement::separation),
                        RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR)
                                .forGetter(RandomSpreadStructurePlacement::spreadType),
                        ResourceLocation.CODEC.fieldOf("structure").forGetter(placement -> placement.structureId)
                ).apply(instance, ConfigurableRandomSpreadPlacement::new);
            }).validate(placement -> placement.spacing() > placement.separation()
                    ? DataResult.success(placement)
                    : DataResult.error(() -> "Spacing has to be larger than separation"));

    public static final DeferredRegister<StructurePlacementType<?>> TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, SteamCore.MODID);
    private static final DeferredHolder<StructurePlacementType<?>, StructurePlacementType<ConfigurableRandomSpreadPlacement>> TYPE =
            TYPES.register("configurable_random_spread", () -> () -> CODEC);

    private final ResourceLocation structureId;

    private ConfigurableRandomSpreadPlacement(Vec3i locateOffset, FrequencyReductionMethod frequencyReductionMethod,
            float frequency, int salt, Optional<ExclusionZone> exclusionZone, int spacing, int separation,
            RandomSpreadType spreadType, ResourceLocation structureId) {
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone, spacing, separation, spreadType);
        this.structureId = structureId;
    }

    @Override
    protected boolean isPlacementChunk(ChunkGeneratorStructureState state, int x, int z) {
        return super.isPlacementChunk(state, x, z) && !Config.DISABLED_STRUCTURES.get().contains(structureId.toString());
    }

    @Override
    public StructurePlacementType<?> type() {
        return TYPE.get();
    }
}
