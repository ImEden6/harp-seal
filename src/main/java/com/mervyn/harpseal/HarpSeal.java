package com.mervyn.harpseal;

import com.mervyn.harpseal.advancement.SealEventTrigger;
import com.mervyn.harpseal.block.HarpSealPlushBlock;
import com.mervyn.harpseal.config.HarpSealConfig;
import com.mervyn.harpseal.entity.HarpSealEntity;
import com.mervyn.harpseal.world.SealSpawnsModifier;
import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(HarpSeal.MOD_ID)
public class HarpSeal {
	public static final String MOD_ID = "harpseal";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final DeferredRegister.Entities ENTITY_TYPES = DeferredRegister.createEntities(MOD_ID);
	private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
	private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
	private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, MOD_ID);
	private static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, MOD_ID);
	private static final DeferredRegister<MapCodec<? extends BiomeModifier>> BIOME_MODIFIERS = DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, MOD_ID);

	public static final DeferredHolder<EntityType<?>, EntityType<HarpSealEntity>> HARP_SEAL = ENTITY_TYPES.registerEntityType(
			"harp_seal", HarpSealEntity::new, MobCategory.CREATURE, builder -> builder.sized(1.1F, 0.8F).clientTrackingRange(10));

	public static final DeferredHolder<CriterionTrigger<?>, SealEventTrigger> SEAL_EVENT = TRIGGERS.register("seal_event", SealEventTrigger::new);

	static {
		BIOME_MODIFIERS.register("seal_spawns", () -> SealSpawnsModifier.CODEC);
	}

	public static final DeferredHolder<SoundEvent, SoundEvent> IDLE_SOUND = sound("entity.harpseal.harp_seal.idle");
	public static final DeferredHolder<SoundEvent, SoundEvent> BABY_IDLE_SOUND = sound("entity.harpseal.harp_seal.baby_idle");
	public static final DeferredHolder<SoundEvent, SoundEvent> SLAP_SOUND = sound("entity.harpseal.harp_seal.slap");
	public static final DeferredHolder<SoundEvent, SoundEvent> BEG_SOUND = sound("entity.harpseal.harp_seal.beg");
	public static final DeferredHolder<SoundEvent, SoundEvent> HAPPY_SOUND = sound("entity.harpseal.harp_seal.happy");
	public static final DeferredHolder<SoundEvent, SoundEvent> HISS_SOUND = sound("entity.harpseal.harp_seal.hiss");
	public static final DeferredHolder<SoundEvent, SoundEvent> EAT_SOUND = sound("entity.harpseal.harp_seal.eat");
	public static final DeferredHolder<SoundEvent, SoundEvent> HURT_SOUND = sound("entity.harpseal.harp_seal.hurt");
	public static final DeferredHolder<SoundEvent, SoundEvent> DEATH_SOUND = sound("entity.harpseal.harp_seal.death");

	public static final DeferredItem<BlockItem> HARP_SEAL_PLUSH_ITEM = plush("harp_seal_plush");
	// one plush per coat, indexed like HarpSealEntity variants (0 to 3), then the molting pup
	public static final String[] PLUSH_VARIANTS = {"harp", "faded", "bedlamer", "silver", "molting"};
	@SuppressWarnings("unchecked")
	public static final DeferredItem<BlockItem>[] PLUSH_VARIANT_ITEMS = new DeferredItem[PLUSH_VARIANTS.length];

	static {
		for (int i = 0; i < PLUSH_VARIANTS.length; i++) {
			PLUSH_VARIANT_ITEMS[i] = plush("harp_seal_plush_" + PLUSH_VARIANTS[i]);
		}
	}

	public static final DeferredItem<MobBucketItem> HARP_SEAL_PUP_BUCKET = ITEMS.registerItem("harp_seal_pup_bucket",
			props -> new MobBucketItem(HARP_SEAL.get(), Fluids.WATER, SoundEvents.BUCKET_EMPTY_AXOLOTL, props), props -> props.stacksTo(1));

	public static final DeferredItem<SpawnEggItem> HARP_SEAL_SPAWN_EGG = ITEMS.registerItem("harp_seal_spawn_egg",
			SpawnEggItem::new, props -> props.spawns(HARP_SEAL.get()));

	public HarpSeal(IEventBus modBus) {
		HarpSealConfig.load();
		ENTITY_TYPES.register(modBus);
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		SOUNDS.register(modBus);
		TRIGGERS.register(modBus);
		BIOME_MODIFIERS.register(modBus);
		modBus.addListener(HarpSeal::createAttributes);
		modBus.addListener(HarpSeal::registerSpawnPlacements);
		modBus.addListener(HarpSeal::fillCreativeTabs);
	}

	private static void createAttributes(EntityAttributeCreationEvent event) {
		event.put(HARP_SEAL.get(), HarpSealEntity.createAttributes().build());
	}

	private static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
		event.register(HARP_SEAL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				HarpSealEntity::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
	}

	private static void fillCreativeTabs(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
			event.accept(HARP_SEAL_SPAWN_EGG);
		} else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			event.accept(HARP_SEAL_PUP_BUCKET);
		} else if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
			event.accept(HARP_SEAL_PLUSH_ITEM);
			for (DeferredItem<BlockItem> plush : PLUSH_VARIANT_ITEMS) {
				event.accept(plush);
			}
		}
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static DeferredItem<BlockItem> plush(String name) {
		DeferredBlock<HarpSealPlushBlock> block = BLOCKS.registerBlock(name, HarpSealPlushBlock::new,
				() -> BlockBehaviour.Properties.ofFullCopy(Blocks.WOOL.pick(DyeColor.WHITE)).strength(0.5F).noOcclusion());
		return ITEMS.registerSimpleBlockItem(block);
	}

	private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
		return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id(name)));
	}
}
