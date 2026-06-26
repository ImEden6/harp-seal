package com.mervyn.harpseal;

import com.mervyn.harpseal.advancement.SealEventTrigger;
import com.mervyn.harpseal.block.HarpSealPlushBlock;
import com.mervyn.harpseal.config.HarpSealConfig;
import com.mervyn.harpseal.entity.HarpSealEntity;
import com.mervyn.harpseal.mixin.SpawnPlacementsInvoker;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;

public class HarpSeal implements ModInitializer {
	public static final String MOD_ID = "harpseal";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final EntityType<HarpSealEntity> HARP_SEAL = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			id("harp_seal"),
			EntityType.Builder.of(HarpSealEntity::new, MobCategory.CREATURE).sized(1.1F, 0.8F).clientTrackingRange(10).build("harp_seal")
	);

	public static final SealEventTrigger SEAL_EVENT = CriteriaTriggers.register(new SealEventTrigger());

	public static final SoundEvent IDLE_SOUND = sound("entity.harpseal.harp_seal.idle");
	public static final SoundEvent BABY_IDLE_SOUND = sound("entity.harpseal.harp_seal.baby_idle");
	public static final SoundEvent SLAP_SOUND = sound("entity.harpseal.harp_seal.slap");
	public static final SoundEvent BEG_SOUND = sound("entity.harpseal.harp_seal.beg");
	public static final SoundEvent HAPPY_SOUND = sound("entity.harpseal.harp_seal.happy");
	public static final SoundEvent HISS_SOUND = sound("entity.harpseal.harp_seal.hiss");
	public static final SoundEvent EAT_SOUND = sound("entity.harpseal.harp_seal.eat");
	public static final SoundEvent HURT_SOUND = sound("entity.harpseal.harp_seal.hurt");
	public static final SoundEvent DEATH_SOUND = sound("entity.harpseal.harp_seal.death");

	public static final Block HARP_SEAL_PLUSH = Registry.register(
			BuiltInRegistries.BLOCK,
			id("harp_seal_plush"),
			new HarpSealPlushBlock(BlockBehaviour.Properties.copy(Blocks.WHITE_WOOL).strength(0.5F).noOcclusion())
	);
	public static final Item HARP_SEAL_PLUSH_ITEM = Registry.register(
			BuiltInRegistries.ITEM,
			id("harp_seal_plush"),
			new BlockItem(HARP_SEAL_PLUSH, new Item.Properties())
	);
	// one plush per coat, indexed like HarpSealEntity variants (0 to 3), then the molting pup
	public static final String[] PLUSH_VARIANTS = {"harp", "faded", "bedlamer", "silver", "molting"};
	public static final Item[] PLUSH_VARIANT_ITEMS = new Item[PLUSH_VARIANTS.length];

	static {
		for (int i = 0; i < PLUSH_VARIANTS.length; i++) {
			String name = "harp_seal_plush_" + PLUSH_VARIANTS[i];
			Block block = Registry.register(BuiltInRegistries.BLOCK, id(name),
					new HarpSealPlushBlock(BlockBehaviour.Properties.copy(Blocks.WHITE_WOOL).strength(0.5F).noOcclusion()));
			PLUSH_VARIANT_ITEMS[i] = Registry.register(BuiltInRegistries.ITEM, id(name), new BlockItem(block, new Item.Properties()));
		}
	}

	public static final Item HARP_SEAL_PUP_BUCKET = Registry.register(
			BuiltInRegistries.ITEM,
			id("harp_seal_pup_bucket"),
			new MobBucketItem(HARP_SEAL, Fluids.WATER, SoundEvents.BUCKET_EMPTY_AXOLOTL, new Item.Properties().stacksTo(1))
	);

	// grayscale egg textures, tinted with these colors on the client
	public static final int EGG_BASE_COLOR = 0xE6E6DF;
	public static final int EGG_SPOT_COLOR = 0x2B2B31;
	public static final Item HARP_SEAL_SPAWN_EGG = Registry.register(
			BuiltInRegistries.ITEM,
			id("harp_seal_spawn_egg"),
			new SpawnEggItem(HARP_SEAL, EGG_BASE_COLOR, EGG_SPOT_COLOR, new Item.Properties())
	);

	@Override
	public void onInitialize() {
		HarpSealConfig.load();
		HarpSealConfig config = HarpSealConfig.get();
		FabricDefaultAttributeRegistry.register(HARP_SEAL, HarpSealEntity.createAttributes());
		SpawnPlacementsInvoker.harpseal$register(HARP_SEAL, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, HarpSealEntity::checkSpawnRules);
		BiomeModifications.addSpawn(
				BiomeSelectors.includeByKey(Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN, Biomes.FROZEN_RIVER, Biomes.SNOWY_BEACH, Biomes.ICE_SPIKES),
				MobCategory.CREATURE, HARP_SEAL, config.spawnWeight, config.spawnMinGroup, config.spawnMaxGroup
		);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> entries.accept(HARP_SEAL_SPAWN_EGG));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> entries.accept(HARP_SEAL_PUP_BUCKET));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
			entries.accept(HARP_SEAL_PLUSH_ITEM);
			for (Item plush : PLUSH_VARIANT_ITEMS) {
				entries.accept(plush);
			}
		});
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}

	private static SoundEvent sound(String name) {
		ResourceLocation id = id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}
}
