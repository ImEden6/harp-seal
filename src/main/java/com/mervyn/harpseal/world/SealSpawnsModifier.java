package com.mervyn.harpseal.world;

import com.mervyn.harpseal.HarpSeal;
import com.mervyn.harpseal.config.HarpSealConfig;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

// like neoforge:add_spawns, but the weight and group size come from config/harpseal.json
public record SealSpawnsModifier(HolderSet<Biome> biomes) implements BiomeModifier {
	public static final MapCodec<SealSpawnsModifier> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Biome.LIST_CODEC.fieldOf("biomes").forGetter(SealSpawnsModifier::biomes)
	).apply(i, SealSpawnsModifier::new));

	@Override
	public void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
		HarpSealConfig config = HarpSealConfig.get();
		if (phase == Phase.ADD && config.spawnWeight > 0 && this.biomes.contains(biome)) {
			builder.getMobSpawnSettings().addSpawn(HarpSeal.HARP_SEAL.get(), config.spawnWeight, UniformInt.of(config.spawnMinGroup, config.spawnMaxGroup));
		}
	}

	@Override
	public MapCodec<? extends BiomeModifier> codec() {
		return CODEC;
	}
}
