package com.mervyn.harpseal.entity;

import com.mervyn.harpseal.HarpSeal;
import com.mervyn.harpseal.config.HarpSealConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.Cod;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.animal.fish.Salmon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.AbstractChestBoat;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class HarpSealEntity extends TamableAnimal implements Bucketable {
	public static final int ADULT_VARIANTS = 4;
	private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(HarpSealEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(HarpSealEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> PUP_STAGE = SynchedEntityData.defineId(HarpSealEntity.class, EntityDataSerializers.INT);
	public static final int STAGE_WHITECOAT = 0;
	public static final int STAGE_MOLTING = 1;
	public static final int STAGE_YOUNG = 2;
	private static final EntityDataAccessor<Boolean> DANCING = SynchedEntityData.defineId(HarpSealEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> REST_STATE = SynchedEntityData.defineId(HarpSealEntity.class, EntityDataSerializers.INT);
	public static final int REST_NONE = 0;
	public static final int REST_SLEEPING = 1;
	public static final int REST_STANDING = 2;
	private static final byte EVENT_SLAP = 101;
	private static final byte EVENT_CALL = 102;
	private static final byte EVENT_EAT = 103;
	private static final byte EVENT_PANT = 104;
	private static final byte EVENT_BITE = 105;
	private static final byte EVENT_PET = 106;
	private static final byte EVENT_TRUST = 107;
	private static final byte EVENT_TRUST_FAIL = 108;
	private static final int HUNT_COOLDOWN_TICKS = 1200;
	private static final int SPAWN_CAP = 12;
	private static final double SPAWN_CAP_RANGE = 48.0;
	private int porpoiseCooldown;
	private static final Identifier SLIDE_SPEED_ID = HarpSeal.id("belly_slide");
	private static final AttributeModifier SLIDE_SPEED = new AttributeModifier(SLIDE_SPEED_ID, 0.8, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
	// name tag easter eggs
	public static final String DISCO_NAME = "disco";
	public static final String SNOWBALL_NAME = "snowball";
	// the dance follows the world clock so every seal near a jukebox moves in step: 8 intro bobs
	// (15 ticks each), then 2 belly spins (40 ticks each), with 0.5 s blends between moves; adult
	// seals named Disco swap the blend back to the bob for a flip-up, two 1 s headspins and a roll-down
	private static final int DANCE_INTRO_BEAT = 15;
	private static final int DANCE_LOOP_BEAT = 40;
	private static final int BREAKDANCE_BEAT = 20;
	private static final int WORM_BEAT = 20;
	private static final int DANCE_BLEND = 10;

	private record DanceStep(AnimationState move, int ticks, int beat) {
	}

	private static final int JUKEBOX_RANGE = 8;

	public final AnimationState breathing = new AnimationState();
	public final AnimationState walking = new AnimationState();
	public final AnimationState running = new AnimationState();
	public final AnimationState sliding = new AnimationState();
	public final AnimationState startWalking = new AnimationState();
	public final AnimationState stopWalking = new AnimationState();
	public final AnimationState wink = new AnimationState();
	public final AnimationState sniffing = new AnimationState();
	public final AnimationState rotateEyebrow1 = new AnimationState();
	public final AnimationState rotateEyebrow2 = new AnimationState();
	public final AnimationState moveLeftEyebrow = new AnimationState();
	public final AnimationState moveRightEyebrow = new AnimationState();
	public final AnimationState headLookLeft = new AnimationState();
	public final AnimationState headLookRight = new AnimationState();
	public final AnimationState headLookUp = new AnimationState();
	public final AnimationState makeSound = new AnimationState();
	public final AnimationState slap = new AnimationState();
	public final AnimationState danceIntro = new AnimationState();
	public final AnimationState danceLoop = new AnimationState();
	public final AnimationState flipperWave = new AnimationState();
	public final AnimationState worm = new AnimationState();
	public final AnimationState danceIntroToSpin = new AnimationState();
	public final AnimationState danceSpinToIntro = new AnimationState();
	public final AnimationState breakdance = new AnimationState();
	public final AnimationState breakdanceIn = new AnimationState();
	public final AnimationState breakdanceOut = new AnimationState();
	public final AnimationState toSleep = new AnimationState();
	public final AnimationState sleepLoop = new AnimationState();
	public final AnimationState fromSleep = new AnimationState();
	public final AnimationState toStand = new AnimationState();
	public final AnimationState standLoop = new AnimationState();
	public final AnimationState fromStand = new AnimationState();
	public final AnimationState standSlap = new AnimationState();
	public final AnimationState eat = new AnimationState();
	public final AnimationState panting = new AnimationState();
	public final AnimationState bite = new AnimationState();

	// every animation the model can play, in the order HarpSealModel lists them
	public final AnimationState[] animations = {breathing, wink, sniffing, rotateEyebrow1, rotateEyebrow2, moveLeftEyebrow, moveRightEyebrow,
			headLookLeft, headLookRight, headLookUp, makeSound, slap, startWalking, walking, running, sliding, stopWalking,
			danceIntro, danceLoop, flipperWave, worm, danceIntroToSpin, danceSpinToIntro, breakdance, breakdanceIn, breakdanceOut,
			toSleep, sleepLoop, fromSleep, toStand, standLoop, fromStand, standSlap, eat, panting, bite};

	private final AnimationState[] danceMoves = {danceIntro, flipperWave, danceIntroToSpin, danceLoop, worm, danceSpinToIntro, breakdanceIn, breakdance, breakdanceOut};
	// a beat of 0 marks a one-off blend that plays once from its start
	private final DanceStep[] danceSteps = {
			new DanceStep(danceIntro, DANCE_INTRO_BEAT * 8, DANCE_INTRO_BEAT),
			new DanceStep(flipperWave, DANCE_INTRO_BEAT * 4, DANCE_INTRO_BEAT),
			new DanceStep(danceIntroToSpin, DANCE_BLEND, 0),
			new DanceStep(danceLoop, DANCE_LOOP_BEAT * 2, DANCE_LOOP_BEAT),
			new DanceStep(worm, WORM_BEAT * 2, WORM_BEAT),
			new DanceStep(danceSpinToIntro, DANCE_BLEND, 0),
	};
	private final DanceStep[] discoSteps = {
			new DanceStep(danceIntro, DANCE_INTRO_BEAT * 8, DANCE_INTRO_BEAT),
			new DanceStep(flipperWave, DANCE_INTRO_BEAT * 4, DANCE_INTRO_BEAT),
			new DanceStep(danceIntroToSpin, DANCE_BLEND, 0),
			new DanceStep(danceLoop, DANCE_LOOP_BEAT * 2, DANCE_LOOP_BEAT),
			new DanceStep(worm, WORM_BEAT * 2, WORM_BEAT),
			new DanceStep(breakdanceIn, DANCE_BLEND, 0),
			new DanceStep(breakdance, BREAKDANCE_BEAT * 2, BREAKDANCE_BEAT),
			new DanceStep(breakdanceOut, DANCE_BLEND, 0),
	};

	// one-shot facial animations with their lengths in ticks
	private final AnimationState[] idleFidgets = {wink, sniffing, rotateEyebrow1, rotateEyebrow2, moveLeftEyebrow, moveRightEyebrow, headLookLeft, headLookRight, headLookUp};
	private static final int[] IDLE_FIDGET_TICKS = {14, 10, 50, 50, 40, 40, 50, 50, 50};
	private static final int CALL_TICKS = 26;
	private static final int SLAP_TICKS = 105;
	private static final int STAND_SLAP_TICKS = 100;
	private static final int EAT_TICKS = 60;
	private static final int PANT_TICKS = 90;
	private static final int BITE_TICKS = 17;
	// pant once the panic from being hurt has worn off
	private static final int PANT_DELAY_TICKS = 80;
	private static final int TO_SLEEP_TICKS = 15;
	private static final int TO_STAND_TICKS = 10;
	private static final int REST_EXIT_TICKS = 10;

	private final int[] fidgetEnd = new int[IDLE_FIDGET_TICKS.length];
	private int callEnd;
	private int slapEnd;
	private int shownRest = REST_NONE;
	private int restLoopAt = -1;
	private int restExitEnd = -1;
	private int restTimer;
	private int eatEnd;
	private int pantEnd;
	private int biteEnd;
	private int pantAt = -1;
	private int trustProgress;
	private int huntCooldown;
	@Nullable
	private UUID mother;
	private boolean wasMoving;
	private int gaitAt = -1;
	private int stopWalkEnd = -1;
	// start and stop transitions are 0.25s
	private static final int WALK_TRANSITION_TICKS = 5;
	// horizontal blocks per tick above which the seal gallops instead of walks
	private static final double RUN_SPEED = 0.12;
	@Nullable
	private BlockPos jukebox;
	private boolean partying;
	// the game only tells clients about nearby music, so the server looks for a playing jukebox itself
	private boolean jukeboxNearbyOnServer;
	// sleeping beside its owner's bed; wakes (and maybe leaves a gift) when the owner gets up
	private boolean sleepingByBed;
	private long lastGiftDay = -1;
	// snowball fight: who hit us, how many snowballs we still owe them, and when the next one flies
	@Nullable
	private UUID snowballTarget;
	private int snowballsOwed;
	private int nextSnowballTick;

	public HarpSealEntity(EntityType<? extends HarpSealEntity> type, Level level) {
		super(type, level);
		this.setPathfindingMalus(PathType.WATER, 0.0F);
		this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.1F, 0.5F, false);
		this.lookControl = new SmoothSwimmingLookControl(this, 20);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, HarpSealConfig.get().maxHealth)
				.add(Attributes.MOVEMENT_SPEED, HarpSealConfig.get().movementSpeed)
				.add(Attributes.ATTACK_DAMAGE, 2.0)
				.add(Attributes.STEP_HEIGHT, 1.0);
	}

	public static boolean checkSpawnRules(EntityType<HarpSealEntity> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		BlockState below = level.getBlockState(pos.below());
		boolean icy = isHaulOutSurface(below) || level.getBlockState(pos).is(Blocks.SNOW);
		if (!icy || level.getRawBrightness(pos, 0) <= 8) {
			return false;
		}
		if (reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION) {
			// herds prefer ice floes; shore spawns are rarer
			boolean floe = below.is(Blocks.ICE) || below.is(Blocks.PACKED_ICE) || below.is(Blocks.BLUE_ICE);
			if (!floe && random.nextInt(3) != 0) {
				return false;
			}
			// keep any one area from filling up
			return level.getEntitiesOfClass(HarpSealEntity.class, new AABB(pos).inflate(SPAWN_CAP_RANGE)).size() < SPAWN_CAP;
		}
		return true;
	}

	// ice floes and shore where seals come out of the water to rest
	public static boolean isHaulOutSurface(BlockState state) {
		return state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE)
				|| state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.SAND) || state.is(Blocks.GRAVEL) || state.is(Blocks.STONE);
	}

	private static boolean isHaulOutSpot(BlockGetter level, BlockPos pos) {
		return isHaulOutSurface(level.getBlockState(pos.below()))
				&& level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
				&& level.getFluidState(pos).isEmpty()
				&& level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty();
	}

	private boolean isHauledOut() {
		return this.onGround() && !this.isInWater() && isHaulOutSurface(this.level().getBlockState(this.blockPosition().below()));
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new PanicGoal(this, 1.6));
		this.goalSelector.addGoal(0, new FleeToWaterGoal());
		this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, PolarBear.class, 12.0F, 1.1, 1.5));
		this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 8.0F, 1.1, 1.5,
				entity -> entity instanceof Player player && player.isSprinting() && !this.trusts(player)));
		this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
		this.goalSelector.addGoal(1, new RestGoal());
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, true));
		this.goalSelector.addGoal(1, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(2, new TemptGoal(this, 1.1, this::isFood, false));
		this.goalSelector.addGoal(2, new GoToOwnerBedGoal());
		this.goalSelector.addGoal(3, new FollowOwnerGoal());
		this.goalSelector.addGoal(3, new HaulOutGoal());
		this.goalSelector.addGoal(3, new FollowMotherGoal());
		this.goalSelector.addGoal(4, new PupPlayGoal());
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(4, new StayWithHerdGoal());
		this.goalSelector.addGoal(4, new RandomSwimmingGoal(this, 1.0, 40));
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8, 120));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		// adults hunt wild fish in the water when hungry (never pufferfish or fish released from a bucket)
		this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, AbstractFish.class, 20, true, false,
				(fish, level) -> HarpSealConfig.get().huntFish && !(fish instanceof Pufferfish) && !((AbstractFish) fish).fromBucket() && fish.isInWater() && this.huntCooldown <= 0 && !this.isBaby() && !this.isResting()));
	}

	// a befriended seal is tamed: the player who won its trust is its owner
	public boolean trusts(Player player) {
		return this.isOwnedBy(player);
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		// fish are swallowed whole, so they leave no drops of their own
		if (target instanceof AbstractFish fish && fish.isAlive()) {
			this.level().broadcastEntityEvent(this, EVENT_BITE);
			fish.discard();
			this.onCatch(level, fish);
			return true;
		}
		boolean hit = super.doHurtTarget(level, target);
		if (hit) {
			this.level().broadcastEntityEvent(this, EVENT_BITE);
		}
		return hit;
	}

	private void onCatch(ServerLevel level, AbstractFish victim) {
		this.huntCooldown = HUNT_COOLDOWN_TICKS;
		this.heal(4.0F);
		this.setTarget(null);
		Player friend = this.getOwner() instanceof Player owner ? owner : null;
		// sometimes share the catch with a friend nearby
		if (friend != null && friend.distanceToSqr(this) < 16.0 * 16.0 && this.random.nextBoolean()) {
			Item catchItem = this.random.nextInt(20) == 0 ? this.plushForCoat()
					: victim instanceof Cod ? Items.COD : victim instanceof Salmon ? Items.SALMON : Items.TROPICAL_FISH;
			ItemEntity gift = new ItemEntity(level, this.getX(), this.getEyeY(), this.getZ(), new ItemStack(catchItem));
			gift.setDeltaMovement(friend.position().subtract(this.position()).normalize().scale(0.3).add(0.0, 0.25, 0.0));
			gift.setPickUpDelay(10);
			level.addFreshEntity(gift);
			if (friend instanceof ServerPlayer serverPlayer) {
				HarpSeal.SEAL_EVENT.get().trigger(serverPlayer, "fish_gift");
			}
			this.level().broadcastEntityEvent(this, EVENT_PET);
		}
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return new AmphibiousPathNavigation(this, level);
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean isPushedByFluid() {
		return false;
	}

	@Override
	public void travel(Vec3 input) {
		if (this.isLocalInstanceAuthoritative() && this.isInWater()) {
			this.moveRelative(this.getSpeed(), input);
			this.move(MoverType.SELF, this.getDeltaMovement());
			this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
		} else {
			super.travel(input);
		}
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(VARIANT, 0);
		builder.define(REST_STATE, REST_NONE);
		builder.define(FROM_BUCKET, false);
		builder.define(PUP_STAGE, STAGE_WHITECOAT);
		builder.define(DANCING, false);
	}

	public int getVariant() {
		return this.entityData.get(VARIANT);
	}

	public void setVariant(int variant) {
		this.entityData.set(VARIANT, Math.floorMod(variant, ADULT_VARIANTS));
	}

	public int getPupStage() {
		return this.entityData.get(PUP_STAGE);
	}

	private boolean isThreatened() {
		if (this.getLastHurtByMob() != null && this.tickCount - this.getLastHurtByMobTimestamp() < 100) {
			return true;
		}
		if (!this.level().getEntitiesOfClass(PolarBear.class, this.getBoundingBox().inflate(10.0)).isEmpty()) {
			return true;
		}
		return !this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(8.0),
				player -> player.isSprinting() && !player.isSpectator() && !this.trusts(player)).isEmpty();
	}

	public int getRestState() {
		return this.entityData.get(REST_STATE);
	}

	public boolean isResting() {
		return this.getRestState() != REST_NONE;
	}

	private void setRestState(int state, int ticks) {
		this.entityData.set(REST_STATE, state);
		this.restTimer = ticks;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if ((this.tickCount + this.getId()) % 20 == 0) {
			this.jukeboxNearbyOnServer = this.findPlayingJukebox();
		}
		this.entityData.set(DANCING, this.isPartying());
		if (this.huntCooldown > 0) {
			this.huntCooldown--;
		}
		if ((this.tickCount + this.getId()) % 80 == 0 && !this.isResting() && this.random.nextBoolean()) {
			Player player = this.level().getNearestPlayer(this, 6.0);
			if (player != null && (this.isFood(player.getMainHandItem()) || this.isFood(player.getOffhandItem()))) {
				this.playSound(HarpSeal.BEG_SOUND.get(), 1.0F, this.isBaby() ? 1.4F : this.getVoicePitch());
			}
		}
		if (this.isBaby() && (this.tickCount + this.getId()) % 20 == 0) {
			// pups start at -24000 age: whitecoat, then molting, then the young spotted coat
			int age = this.getAge();
			this.entityData.set(PUP_STAGE, age < -16000 ? STAGE_WHITECOAT : age < -8000 ? STAGE_MOLTING : STAGE_YOUNG);
		}
		this.tickSnowballFight();
		this.tickBoatRiding();
		if (this.tickBedSleep()) {
			return;
		}
		if (this.isOrderedToSit()) {
			if (this.getRestState() != REST_STANDING && this.onGround() && !this.isInWater()) {
				this.setRestState(REST_STANDING, Integer.MAX_VALUE);
			}
			return;
		}
		// a pet only dozes off while its owner is close, and wakes when they walk away
		LivingEntity owner = this.getOwner();
		boolean ownerNearby = owner == null || this.distanceToSqr(owner) < 12.0 * 12.0;
		boolean canRest = this.onGround() && !this.isInWater() && !this.isPartying() && !this.isInLove() && this.getTarget() == null && ownerNearby;
		if (this.isResting()) {
			boolean daybreak = this.getRestState() == REST_SLEEPING && this.level().isBrightOutside() && this.random.nextInt(400) == 0;
			if (--this.restTimer <= 0 || !canRest || daybreak) {
				this.setRestState(REST_NONE, 0);
			}
		} else if (canRest && this.getNavigation().isDone()) {
			int sleepChance = this.level().isDarkOutside() ? 300 : 6000;
			if (this.random.nextInt(this.isHauledOut() ? sleepChance : sleepChance * 5) == 0) {
				this.setRestState(REST_SLEEPING, 1200 + this.random.nextInt(3600));
			} else if (!this.isBaby() && this.random.nextInt(1500) == 0) {
				this.setRestState(REST_STANDING, 100 + this.random.nextInt(200));
			}
		}
	}

	private void tickSnowballFight() {
		if (this.snowballTarget == null) {
			// Santa seals on snowy ground sometimes start a snowball fight with a nearby player
			if ("santa".equals(this.getCosmetic()) && !this.isResting() && this.random.nextInt(1200) == 0
					&& this.level().getBiome(this.blockPosition()).value().coldEnoughToSnow(this.blockPosition(), this.level().getSeaLevel())) {
				Player player = this.level().getNearestPlayer(this, 10.0);
				if (player != null && !player.isSpectator() && !player.isCreative()) {
					this.snowballTarget = player.getUUID();
					this.snowballsOwed = 3;
					this.nextSnowballTick = this.tickCount + 20;
				}
			}
			return;
		}
		Player target = this.level().getPlayerByUUID(this.snowballTarget);
		if (target == null || !target.isAlive() || this.distanceToSqr(target) > 20.0 * 20.0 || this.snowballsOwed <= 0) {
			this.snowballTarget = null;
			this.snowballsOwed = 0;
			return;
		}
		this.getLookControl().setLookAt(target, 30.0F, 30.0F);
		if (this.tickCount < this.nextSnowballTick) {
			return;
		}
		// flick a snowball back, like a snow golem
		Snowball snowball = new Snowball(this.level(), this, new ItemStack(Items.SNOWBALL));
		double dx = target.getX() - this.getX();
		double dy = target.getY(0.33) - snowball.getY();
		double dz = target.getZ() - this.getZ();
		snowball.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2, dz, 1.4F, 8.0F);
		this.level().addFreshEntity(snowball);
		this.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F, 0.9F + this.random.nextFloat() * 0.3F);
		this.level().broadcastEntityEvent(this, EVENT_BITE);
		this.snowballsOwed--;
		this.nextSnowballTick = this.tickCount + 12 + this.random.nextInt(12);
	}

	// a tamed seal hops into its owner's boat when there's room, and hops out when they leave
	private void tickBoatRiding() {
		if ((this.tickCount + this.getId()) % 10 != 0 || !this.isTame() || this.isBaby()) {
			return;
		}
		LivingEntity owner = this.getOwner();
		Entity ownerBoat = owner == null ? null : owner.getVehicle();
		if (this.getVehicle() instanceof AbstractBoat myBoat) {
			if (ownerBoat != myBoat) {
				this.stopRiding();
			}
			return;
		}
		if (ownerBoat instanceof AbstractBoat boat && !this.isOrderedToSit() && this.distanceToSqr(boat) < 5.0 * 5.0
				&& boat.getPassengers().size() < (boat instanceof AbstractChestBoat ? 1 : 2)) {
			this.setRestState(REST_NONE, 0);
			this.startRiding(boat);
		}
	}

	@Nullable
	private Player sleepingOwner() {
		return this.getOwner() instanceof Player owner && owner.isSleeping() && owner.getSleepingPos().isPresent() ? owner : null;
	}

	// returns true while the seal is handling bedtime, so the normal rest logic is skipped
	private boolean tickBedSleep() {
		Player owner = this.sleepingOwner();
		if (this.sleepingByBed) {
			if (owner == null) {
				this.sleepingByBed = false;
				this.setRestState(REST_NONE, 0);
				this.leaveMorningGift();
				return false;
			}
			return true;
		}
		if (owner != null && !this.isOrderedToSit() && this.onGround() && !this.isInWater()
				&& this.distanceToSqr(Vec3.atCenterOf(owner.getSleepingPos().get())) < 3.0 * 3.0) {
			this.sleepingByBed = true;
			this.getNavigation().stop();
			this.setRestState(REST_SLEEPING, Integer.MAX_VALUE);
			return true;
		}
		if (owner != null && this.isResting() && !this.isOrderedToSit() && this.distanceToSqr(owner) <= 24.0 * 24.0) {
			// get up from a nap elsewhere and head over to the bed
			this.setRestState(REST_NONE, 0);
		}
		return false;
	}

	// a plush that looks like this seal
	private Item plushForCoat() {
		if (this.isSnowball() || (this.isBaby() && this.getPupStage() == STAGE_WHITECOAT)) {
			return HarpSeal.HARP_SEAL_PLUSH_ITEM.get();
		}
		if (this.isBaby()) {
			return HarpSeal.PLUSH_VARIANT_ITEMS[this.getPupStage() == STAGE_MOLTING ? 4 : 2].get();
		}
		return HarpSeal.PLUSH_VARIANT_ITEMS[this.getVariant()].get();
	}

	// like a cat, sometimes leaves a present by the bed in the morning
	private void leaveMorningGift() {
		// at most once a day, and only if the owner slept until morning (no bed hopping for fish)
		if (!(this.level() instanceof ServerLevel level) || !level.isBrightOutside()) {
			return;
		}
		long day = level.getDefaultClockTime() / 24000L;
		if (day == this.lastGiftDay) {
			return;
		}
		this.lastGiftDay = day;
		if (this.random.nextInt(3) != 0) {
			return;
		}
		ItemStack gift = this.random.nextInt(10) == 0 ? new ItemStack(this.plushForCoat())
				: new ItemStack(this.random.nextBoolean() ? Items.COD : Items.SALMON);
		level.addFreshEntity(new ItemEntity(level, this.getX(), this.getY() + 0.3, this.getZ(), gift));
		this.level().broadcastEntityEvent(this, EVENT_PET);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		// a snowball from a player starts a playful fight instead of counting as an attack
		if (source.getDirectEntity() instanceof Snowball) {
			if (source.getEntity() instanceof Player player && !player.isSpectator() && !this.isOrderedToSit()) {
				if (this.isResting()) {
					this.setRestState(REST_NONE, 0);
				}
				this.snowballTarget = player.getUUID();
				// Santa returns fire with a festive volley
				boolean santa = "santa".equals(this.getCosmetic());
				this.snowballsOwed = Math.min(this.snowballsOwed + (santa ? 3 : 1), santa ? 6 : 3);
				this.nextSnowballTick = this.tickCount + 10 + this.random.nextInt(15);
			}
			return false;
		}
		boolean hurt = super.hurtServer(level, source, amount);
		if (hurt) {
			if (this.isResting()) {
				this.setRestState(REST_NONE, 0);
			}
			this.sleepingByBed = false;
			this.setOrderedToSit(false);
			if (source.getEntity() instanceof Player && this.isAlive()) {
				this.level().broadcastEntityEvent(this, EVENT_BITE);
				this.playSound(HarpSeal.HISS_SOUND.get(), 1.0F, this.getVoicePitch());
			}
			this.pantAt = this.tickCount + PANT_DELAY_TICKS;
		}
		return hurt;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack tag = player.getItemInHand(hand);
		if (tag.is(Items.NAME_TAG) && tag.has(DataComponents.CUSTOM_NAME) && nameWords(tag.getHoverName().getString()).contains(DISCO_NAME)
				&& player instanceof ServerPlayer serverPlayer) {
			HarpSeal.SEAL_EVENT.get().trigger(serverPlayer, "disco");
		}
		if (this.isBaby()) {
			Optional<InteractionResult> bucketed = Bucketable.bucketMobPickup(player, hand, this);
			if (bucketed.isPresent()) {
				return bucketed.get();
			}
		}
		// owners sneak-click with an empty hand to make the seal sit or follow
		if (player.getItemInHand(hand).isEmpty() && player.isSecondaryUseActive() && this.isOwnedBy(player)) {
			if (!this.level().isClientSide()) {
				boolean sit = !this.isOrderedToSit();
				this.setOrderedToSit(sit);
				this.getNavigation().stop();
				this.setTarget(null);
				this.setRestState(sit && this.onGround() ? REST_STANDING : REST_NONE, Integer.MAX_VALUE);
			}
			return InteractionResult.SUCCESS;
		}
		if (player.getItemInHand(hand).isEmpty() && !player.isSecondaryUseActive()) {
			if (!this.level().isClientSide()) {
				if (this.isResting()) {
					this.setRestState(REST_NONE, 0);
				}
				this.level().broadcastEntityEvent(this, EVENT_PET);
				this.playSound(HarpSeal.HAPPY_SOUND.get(), 1.0F, this.isBaby() ? 1.4F : 1.0F);
			}
			return InteractionResult.SUCCESS;
		}
		ItemStack held = player.getItemInHand(hand);
		boolean food = this.isFood(held);
		// fish builds trust with a seal that has no friend yet; a seal ready to breed still breeds,
		// and a seal that already trusts someone only uses fish for breeding
		if (food && !this.isBaby() && !this.isTame()) {
			boolean breeds = this.getAge() == 0 && this.canFallInLove();
			InteractionResult result = breeds ? super.mobInteract(player, hand) : InteractionResult.SUCCESS;
			if (!this.level().isClientSide()) {
				if (!breeds && !player.getAbilities().instabuild) {
					held.shrink(1);
				}
				this.level().broadcastEntityEvent(this, EVENT_EAT);
				this.playSound(HarpSeal.EAT_SOUND.get(), 1.0F, this.getVoicePitch());
				this.trustProgress++;
				if (this.trustProgress >= HarpSealConfig.get().tameFeedings && this.random.nextInt(HarpSealConfig.get().tameChance) == 0) {
					this.tame(player);
					this.setOrderedToSit(false);
					if (player instanceof ServerPlayer serverPlayer) {
						HarpSeal.SEAL_EVENT.get().trigger(serverPlayer, "befriend");
					}
					this.trustProgress = 0;
					this.level().broadcastEntityEvent(this, EVENT_TRUST);
				} else {
					this.level().broadcastEntityEvent(this, EVENT_TRUST_FAIL);
				}
			}
			return result;
		}
		InteractionResult result = super.mobInteract(player, hand);
		if (food && result.consumesAction() && !this.level().isClientSide()) {
			this.level().broadcastEntityEvent(this, EVENT_EAT);
			this.playSound(HarpSeal.EAT_SOUND.get(), 1.0F, this.getVoicePitch());
		}
		return result;
	}

	@Override
	public boolean fromBucket() {
		return this.entityData.get(FROM_BUCKET);
	}

	@Override
	public void setFromBucket(boolean fromBucket) {
		this.entityData.set(FROM_BUCKET, fromBucket);
	}

	@Override
	public void saveToBucketTag(ItemStack stack) {
		Bucketable.saveDefaultDataToBucketTag(this, stack);
		CustomData.update(DataComponents.BUCKET_ENTITY_DATA, stack, tag -> {
			tag.putInt("Variant", this.getVariant());
			tag.putInt("Age", this.getAge());
		});
	}

	@Override
	public void loadFromBucketTag(CompoundTag tag) {
		Bucketable.loadDefaultDataFromBucketTag(this, tag);
		tag.getInt("Variant").ifPresent(this::setVariant);
		this.setAge(tag.getIntOr("Age", -24000));
	}

	@Override
	public ItemStack getBucketItemStack() {
		return new ItemStack(HarpSeal.HARP_SEAL_PUP_BUCKET.get());
	}

	@Override
	public SoundEvent getPickupSound() {
		return SoundEvents.BUCKET_FILL_AXOLOTL;
	}

	@Override
	public boolean requiresCustomPersistence() {
		return super.requiresCustomPersistence() || this.fromBucket() || this.isTame();
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("FromBucket", this.fromBucket());
		output.putInt("TrustProgress", this.trustProgress);
		output.putInt("HuntCooldown", this.huntCooldown);
		output.putLong("LastGiftDay", this.lastGiftDay);
		output.storeNullable("Mother", UUIDUtil.CODEC, this.mother);
		output.putInt("Variant", this.getVariant());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.setVariant(input.getIntOr("Variant", 0));
		this.setFromBucket(input.getBooleanOr("FromBucket", false));
		// seals befriended before taming existed stored their friend as "Trusted"
		if (!this.isTame()) {
			input.read("Trusted", UUIDUtil.CODEC).ifPresent(uuid -> {
				this.setOwnerReference(EntityReference.of(uuid));
				this.setTame(true, false);
			});
		}
		this.trustProgress = input.getIntOr("TrustProgress", 0);
		this.huntCooldown = input.getIntOr("HuntCooldown", 0);
		this.lastGiftDay = input.getLongOr("LastGiftDay", -1L);
		this.mother = input.read("Mother", UUIDUtil.CODEC).orElse(null);
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
		this.setVariant(this.random.nextInt(ADULT_VARIANTS));
		return super.finalizeSpawn(level, difficulty, reason, data);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH);
	}

	@Nullable
	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		HarpSealEntity baby = HarpSeal.HARP_SEAL.get().create(level, EntitySpawnReason.BREEDING);
		if (baby != null) {
			baby.setVariant(this.random.nextBoolean() ? this.getVariant() : ((HarpSealEntity) partner).getVariant());
			baby.mother = this.getUUID();
			if (this.isTame()) {
				baby.setOwnerReference(this.getOwnerReference());
				baby.setTame(true, false);
			}
		}
		return baby;
	}

	@Override
	public void aiStep() {
		// forget the jukebox once it stops, breaks, or we wander off
		if (this.jukebox == null || !this.jukebox.closerToCenterThan(this.position(), 5.0) || !this.level().getBlockState(this.jukebox).is(Blocks.JUKEBOX)) {
			this.partying = false;
			this.jukebox = null;
		}
		super.aiStep();
		if (this.level().isClientSide()) {
			this.spawnSwimBubbles();
		} else {
			this.tryPorpoise();
			this.updateSlideSpeed();
		}
	}

	// ice and snow are for tobogganing
	public boolean isOnSlideSurface() {
		if (!this.onGround() || this.isInWater()) {
			return false;
		}
		BlockState below = this.level().getBlockState(this.blockPosition().below());
		return below.is(Blocks.ICE) || below.is(Blocks.PACKED_ICE) || below.is(Blocks.BLUE_ICE)
				|| below.is(Blocks.SNOW_BLOCK) || this.level().getBlockState(this.blockPosition()).is(Blocks.SNOW);
	}

	private void updateSlideSpeed() {
		AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
		if (speed == null) {
			return;
		}
		boolean slide = this.isOnSlideSurface() && !this.isResting() && !this.getNavigation().isDone();
		if (slide && speed.getModifier(SLIDE_SPEED_ID) == null) {
			speed.addTransientModifier(SLIDE_SPEED);
		} else if (!slide && speed.getModifier(SLIDE_SPEED_ID) != null) {
			speed.removeModifier(SLIDE_SPEED_ID);
		}
	}

	// fast swimmers near the surface leap clear of the water now and then
	private void tryPorpoise() {
		if (this.porpoiseCooldown > 0) {
			this.porpoiseCooldown--;
			return;
		}
		if (!this.isInWater() || this.isBaby() || this.getNavigation().isDone()) {
			return;
		}
		Vec3 motion = this.getDeltaMovement();
		BlockPos head = BlockPos.containing(this.getX(), this.getEyeY(), this.getZ());
		boolean nearSurface = this.level().getFluidState(head).isEmpty() || this.level().getBlockState(head.above()).isAir();
		if (nearSurface && motion.horizontalDistanceSqr() > 0.004 && this.random.nextInt(30) == 0) {
			Vec3 forward = new Vec3(motion.x, 0.0, motion.z).normalize();
			this.setDeltaMovement(forward.scale(0.5).add(0.0, 0.55, 0.0));
			this.playSound(SoundEvents.DOLPHIN_JUMP, 0.8F, 0.9F);
			this.porpoiseCooldown = 60 + this.random.nextInt(60);
		}
	}

	private void spawnSwimBubbles() {
		if (this.isUnderWater() && this.random.nextInt(12) == 0) {
			Vec3 look = this.getLookAngle();
			this.level().addParticle(ParticleTypes.BUBBLE,
					this.getX() + look.x * 0.9, this.getEyeY() - 0.1, this.getZ() + look.z * 0.9,
					0.0, 0.08, 0.0);
		}
	}

	@Override
	protected SoundEvent getSwimSplashSound() {
		return SoundEvents.PLAYER_SPLASH;
	}

	@Override
	protected SoundEvent getSwimHighSpeedSplashSound() {
		return SoundEvents.PLAYER_SPLASH_HIGH_SPEED;
	}

	@Override
	public void setRecordPlayingNearby(BlockPos pos, boolean playing) {
		this.jukebox = pos;
		this.partying = playing;
	}

	public boolean isPartying() {
		if (!HarpSealConfig.get().dancing) {
			return false;
		}
		if (this.level().isClientSide()) {
			return this.entityData.get(DANCING) || this.partying;
		}
		return this.jukeboxNearbyOnServer || this.isDisco();
	}

	// only looks at block entities in already loaded chunks, instead of every block in range
	private boolean findPlayingJukebox() {
		if (!(this.level() instanceof ServerLevel level)) {
			return false;
		}
		BlockPos origin = this.blockPosition();
		double rangeSqr = (double) JUKEBOX_RANGE * JUKEBOX_RANGE;
		for (int cx = SectionPos.blockToSectionCoord(origin.getX() - JUKEBOX_RANGE); cx <= SectionPos.blockToSectionCoord(origin.getX() + JUKEBOX_RANGE); cx++) {
			for (int cz = SectionPos.blockToSectionCoord(origin.getZ() - JUKEBOX_RANGE); cz <= SectionPos.blockToSectionCoord(origin.getZ() + JUKEBOX_RANGE); cz++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
				if (chunk == null) {
					continue;
				}
				for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
					if (blockEntity instanceof JukeboxBlockEntity jukebox && jukebox.getSongPlayer().isPlaying()
							&& Math.abs(jukebox.getBlockPos().getY() - origin.getY()) <= 3
							&& jukebox.getBlockPos().distSqr(origin) <= rangeSqr + 9) {
						return true;
					}
				}
			}
		}
		return false;
	}

	// name tag accessories; COSMETIC_WORDS[i] lists the words that give COSMETICS[i]
	public static final String[] COSMETICS = {"santa", "party", "crown", "shades", "scarf", "bowtie", "flowers", "pirate"};
	private static final String[][] COSMETIC_WORDS = {
			{"santa", "christmas"},
			{"party"},
			{"crown", "king", "queen"},
			{"shades", "cool"},
			{"scarf"},
			{"bow", "bowtie", "tie", "fancy"},
			{"flower", "flowers", "spring", "blossom"},
			{"pirate", "captain", "arr"},
	};

	// name words are parsed once per name change, not every frame
	@Nullable
	private String parsedName;
	@Nullable
	private String cosmetic;
	private boolean rainbow;
	private boolean disco;
	private boolean snowball;

	private void parseName() {
		String name = this.hasCustomName() ? this.getCustomName().getString() : null;
		if (Objects.equals(name, this.parsedName)) {
			return;
		}
		this.parsedName = name;
		this.cosmetic = null;
		this.rainbow = false;
		this.disco = false;
		this.snowball = false;
		if (name == null) {
			return;
		}
		// whole words only, so "Viking" gets no crown and "Disco King" both dances and wears one
		List<String> words = nameWords(name);
		this.disco = words.contains(DISCO_NAME);
		this.snowball = words.contains(SNOWBALL_NAME);
		this.rainbow = words.contains("rainbow") || words.contains("jeb") || words.contains("jeb_");
		for (int i = 0; i < COSMETICS.length && this.cosmetic == null; i++) {
			for (String word : COSMETIC_WORDS[i]) {
				if (words.contains(word)) {
					this.cosmetic = COSMETICS[i];
					break;
				}
			}
		}
	}

	private static List<String> nameWords(String name) {
		return Arrays.asList(name.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}_]+"));
	}

	// a seal named Disco dances forever (and adults breakdance)
	public boolean isDisco() {
		this.parseName();
		return this.disco;
	}

	// a seal named Snowball keeps its whitecoat for life
	public boolean isSnowball() {
		this.parseName();
		return this.snowball;
	}

	@Nullable
	public String getCosmetic() {
		this.parseName();
		return this.cosmetic;
	}

	// a seal named Rainbow (or jeb) cycles through colors like jeb_ sheep
	public boolean isRainbow() {
		this.parseName();
		return this.rainbow;
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide() && this.pantAt >= 0 && this.tickCount >= this.pantAt) {
			this.pantAt = -1;
			if (this.isAlive() && !this.isInWater()) {
				this.level().broadcastEntityEvent(this, EVENT_PANT);
			}
		}
		if (this.level().isClientSide()) {
			this.tickAnimations();
		} else if (HarpSealConfig.get().slapping && !this.isBaby() && this.getRestState() != REST_SLEEPING && this.onGround() && !this.isInWater() && this.random.nextInt(this.getRestState() == REST_STANDING && !this.isOrderedToSit() ? 200 : 900) == 0) {
			this.level().broadcastEntityEvent(this, EVENT_SLAP);
			this.playSound(HarpSeal.SLAP_SOUND.get(), 1.0F, 1.0F);
		}
	}

	private void tickAnimations() {
		int t = this.tickCount;
		this.tickRestAnimations(t);
		stopAt(this.eat, this.eatEnd, t);
		stopAt(this.panting, this.pantEnd, t);
		stopAt(this.bite, this.biteEnd, t);

		if (this.isPartying() && !this.isResting()) {
			DanceStep[] steps = !this.isBaby() && this.isDisco() ? this.discoSteps : this.danceSteps;
			int cycle = 0;
			for (DanceStep step : steps) {
				cycle += step.ticks();
			}
			// find the current move and start it partway into its beat so every seal lines up
			int phase = (int) (this.level().getGameTime() % cycle);
			AnimationState move = steps[0].move();
			int offset = 0;
			for (DanceStep step : steps) {
				if (phase < step.ticks()) {
					move = step.move();
					offset = step.beat() > 0 ? phase % step.beat() : phase;
					break;
				}
				phase -= step.ticks();
			}
			for (AnimationState state : this.danceMoves) {
				if (state != move) {
					state.stop();
				}
			}
			if (!move.isStarted()) {
				move.start(t - offset);
			}
			this.breathing.stop();
			this.stopGait();
			return;
		}
		for (AnimationState state : this.danceMoves) {
			state.stop();
		}

		this.breathing.startIfStopped(t);
		stopAt(this.makeSound, this.callEnd, t);
		stopAt(this.slap, this.slapEnd, t);
		if (this.isResting()) {
			this.stopGait();
			if (this.getRestState() == REST_SLEEPING) {
				return;
			}
		}
		this.tickGait(t);

		for (int i = 0; i < this.idleFidgets.length; i++) {
			if (this.idleFidgets[i].isStarted() && t >= this.fidgetEnd[i]) {
				this.idleFidgets[i].stop();
			}
		}
		if (this.random.nextInt(80) == 0) {
			int i = this.random.nextInt(this.idleFidgets.length);
			if (!this.idleFidgets[i].isStarted()) {
				this.idleFidgets[i].start(t);
				this.fidgetEnd[i] = t + IDLE_FIDGET_TICKS[i];
			}
		}
	}

	private void tickGait(int t) {
		double speed = this.getDeltaMovement().horizontalDistance();
		boolean moving = speed > 0.003 && this.onGround() && !this.isInWater();
		if (moving && !this.wasMoving) {
			this.stopWalking.stop();
			this.startWalking.start(t);
			this.gaitAt = t + WALK_TRANSITION_TICKS;
		} else if (!moving && this.wasMoving) {
			this.stopGait();
			this.stopWalking.start(t);
			this.stopWalkEnd = t + WALK_TRANSITION_TICKS;
		}
		this.wasMoving = moving;
		if (moving && (this.gaitAt < 0 || t >= this.gaitAt)) {
			this.gaitAt = -1;
			this.startWalking.stop();
			boolean slide = this.isOnSlideSurface();
			boolean fast = !slide && speed > RUN_SPEED;
			this.sliding.animateWhen(slide, t);
			this.running.animateWhen(fast, t);
			this.walking.animateWhen(!slide && !fast, t);
		}
		stopAt(this.stopWalking, this.stopWalkEnd, t);
	}

	private void stopGait() {
		this.walking.stop();
		this.running.stop();
		this.sliding.stop();
		this.startWalking.stop();
		this.gaitAt = -1;
		this.wasMoving = false;
	}

	private static void stopAt(AnimationState state, int end, int t) {
		if (state.isStarted() && t >= end) {
			state.stop();
		}
	}

	private void tickRestAnimations(int t) {
		int state = this.getRestState();
		if (state != this.shownRest) {
			// leave the old pose with its exit transition, then enter the new one
			if (this.shownRest == REST_SLEEPING) {
				this.toSleep.stop();
				this.sleepLoop.stop();
				this.fromSleep.start(t);
				this.restExitEnd = t + REST_EXIT_TICKS;
			} else if (this.shownRest == REST_STANDING) {
				this.toStand.stop();
				this.standLoop.stop();
				this.standSlap.stop();
				this.fromStand.start(t);
				this.restExitEnd = t + REST_EXIT_TICKS;
			}
			if (state == REST_SLEEPING) {
				this.toSleep.start(t);
				this.restLoopAt = t + TO_SLEEP_TICKS;
			} else if (state == REST_STANDING) {
				this.toStand.start(t);
				this.restLoopAt = t + TO_STAND_TICKS;
			}
			if (state != REST_NONE) {
				this.fromSleep.stop();
				this.fromStand.stop();
			}
			this.shownRest = state;
		}
		if (this.restLoopAt >= 0 && t >= this.restLoopAt) {
			this.restLoopAt = -1;
			if (state == REST_SLEEPING) {
				this.toSleep.stop();
				this.sleepLoop.start(t);
			} else if (state == REST_STANDING) {
				this.toStand.stop();
				this.standLoop.start(t);
			}
		}
		if (this.restExitEnd >= 0 && t >= this.restExitEnd) {
			this.restExitEnd = -1;
			this.fromSleep.stop();
			this.fromStand.stop();
		}
		if (this.standSlap.isStarted() && t >= this.slapEnd) {
			this.standSlap.stop();
		}
	}

	@Override
	public void handleEntityEvent(byte event) {
		if (event == EVENT_SLAP && this.getRestState() == REST_STANDING) {
			this.standSlap.start(this.tickCount);
			this.slapEnd = this.tickCount + STAND_SLAP_TICKS;
		} else if (event == EVENT_SLAP) {
			this.slap.start(this.tickCount);
			this.slapEnd = this.tickCount + SLAP_TICKS;
		} else if (event == EVENT_PET) {
			this.wink.start(this.tickCount);
			this.fidgetEnd[0] = this.tickCount + IDLE_FIDGET_TICKS[0];
			for (int i = 0; i < 5; i++) {
				this.level().addParticle(ParticleTypes.HEART, this.getRandomX(0.8), this.getRandomY() + 0.4, this.getRandomZ(0.8),
						this.random.nextGaussian() * 0.02, this.random.nextGaussian() * 0.02, this.random.nextGaussian() * 0.02);
			}
		} else if (event == EVENT_TRUST || event == EVENT_TRUST_FAIL) {
			var particle = event == EVENT_TRUST ? ParticleTypes.HEART : ParticleTypes.SMOKE;
			for (int i = 0; i < 7; i++) {
				this.level().addParticle(particle, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0),
						this.random.nextGaussian() * 0.02, this.random.nextGaussian() * 0.02, this.random.nextGaussian() * 0.02);
			}
		} else if (event == EVENT_EAT) {
			this.eat.start(this.tickCount);
			this.eatEnd = this.tickCount + EAT_TICKS;
		} else if (event == EVENT_PANT) {
			this.panting.start(this.tickCount);
			this.pantEnd = this.tickCount + PANT_TICKS;
		} else if (event == EVENT_BITE) {
			this.bite.start(this.tickCount);
			this.biteEnd = this.tickCount + BITE_TICKS;
		} else if (event == EVENT_CALL) {
			this.makeSound.start(this.tickCount);
			this.callEnd = this.tickCount + CALL_TICKS;
		} else {
			super.handleEntityEvent(event);
		}
	}

	@Override
	public void playAmbientSound() {
		super.playAmbientSound();
		if (!this.level().isClientSide()) {
			this.level().broadcastEntityEvent(this, EVENT_CALL);
		}
	}

	@Override
	public int getAmbientSoundInterval() {
		return 200;
	}

	@Nullable
	@Override
	protected SoundEvent getAmbientSound() {
		if (this.getRestState() == REST_SLEEPING) {
			return null;
		}
		return this.isBaby() ? HarpSeal.BABY_IDLE_SOUND.get() : HarpSeal.IDLE_SOUND.get();
	}

	@Nullable
	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return HarpSeal.HURT_SOUND.get();
	}

	@Nullable
	@Override
	protected SoundEvent getDeathSound() {
		return HarpSeal.DEATH_SOUND.get();
	}

	@Override
	public float getVoicePitch() {
		return 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
	}

	// holds the seal still while it sleeps or sits up
	private class RestGoal extends Goal {
		RestGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			return HarpSealEntity.this.isResting();
		}

		@Override
		public void start() {
			HarpSealEntity.this.getNavigation().stop();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			HarpSealEntity.this.getNavigation().stop();
		}
	}

	private List<HarpSealEntity> nearbySeals(double range) {
		return this.level().getEntitiesOfClass(HarpSealEntity.class, this.getBoundingBox().inflate(range), seal -> seal != this && seal.isAlive());
	}

	// at night, swim to a nearby ice floe or shore to sleep there
	private class HaulOutGoal extends Goal {
		@Nullable
		private BlockPos spot;

		HaulOutGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			HarpSealEntity seal = HarpSealEntity.this;
			if (!seal.level().isDarkOutside() || seal.isResting() || seal.isHauledOut() || seal.getTarget() != null || seal.random.nextInt(60) != 0) {
				return false;
			}
			this.spot = this.findSpot();
			return this.spot != null;
		}

		@Nullable
		private BlockPos findSpot() {
			HarpSealEntity seal = HarpSealEntity.this;
			BlockPos origin = seal.blockPosition();
			BlockPos best = null;
			double bestDist = Double.MAX_VALUE;
			for (int i = 0; i < 40; i++) {
				BlockPos pos = origin.offset(seal.random.nextInt(33) - 16, seal.random.nextInt(9) - 4, seal.random.nextInt(33) - 16);
				if (seal.level().hasChunkAt(pos) && isHaulOutSpot(seal.level(), pos)) {
					double dist = pos.distSqr(origin);
					if (dist < bestDist) {
						best = pos;
						bestDist = dist;
					}
				}
			}
			return best;
		}

		@Override
		public void start() {
			HarpSealEntity.this.getNavigation().moveTo(this.spot.getX() + 0.5, this.spot.getY(), this.spot.getZ() + 0.5, 1.0);
		}

		@Override
		public boolean canContinueToUse() {
			return !HarpSealEntity.this.getNavigation().isDone() && !HarpSealEntity.this.isHauledOut() && HarpSealEntity.this.getTarget() == null;
		}
	}

	// pups stick close to the seal that bore them
	private class FollowMotherGoal extends Goal {
		@Nullable
		private HarpSealEntity mom;
		private int repath;

		FollowMotherGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			HarpSealEntity seal = HarpSealEntity.this;
			if (!seal.isBaby() || seal.mother == null) {
				return false;
			}
			this.mom = seal.nearbySeals(16.0).stream().filter(s -> s.getUUID().equals(seal.mother)).findFirst().orElse(null);
			return this.mom != null && seal.distanceToSqr(this.mom) > 9.0;
		}

		@Override
		public boolean canContinueToUse() {
			return this.mom != null && this.mom.isAlive() && HarpSealEntity.this.isBaby()
					&& HarpSealEntity.this.distanceToSqr(this.mom) > 4.0 && HarpSealEntity.this.distanceToSqr(this.mom) < 24.0 * 24.0;
		}

		@Override
		public void start() {
			this.repath = 0;
		}

		@Override
		public void stop() {
			this.mom = null;
		}

		@Override
		public void tick() {
			if (--this.repath <= 0) {
				this.repath = this.adjustedTickDelay(10);
				HarpSealEntity.this.getNavigation().moveTo(this.mom, 1.15);
			}
		}
	}

	// a seal that has drifted away from the others swims back toward the group
	private class StayWithHerdGoal extends Goal {
		@Nullable
		private HarpSealEntity target;
		private int repath;

		StayWithHerdGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			HarpSealEntity seal = HarpSealEntity.this;
			if (seal.isResting() || seal.random.nextInt(100) != 0) {
				return false;
			}
			List<HarpSealEntity> close = seal.nearbySeals(10.0);
			if (!close.isEmpty()) {
				return false;
			}
			this.target = seal.nearbySeals(32.0).stream()
					.min((a, b) -> Double.compare(a.distanceToSqr(seal), b.distanceToSqr(seal))).orElse(null);
			return this.target != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.target != null && this.target.isAlive() && !HarpSealEntity.this.isResting()
					&& HarpSealEntity.this.distanceToSqr(this.target) > 5.0 * 5.0;
		}

		@Override
		public void start() {
			this.repath = 0;
		}

		@Override
		public void stop() {
			this.target = null;
		}

		@Override
		public void tick() {
			if (--this.repath <= 0) {
				this.repath = this.adjustedTickDelay(20);
				HarpSealEntity.this.getNavigation().moveTo(this.target, 1.0);
			}
		}
	}

	// when danger shows up on land, dive into the nearest water instead of just running
	private class FleeToWaterGoal extends Goal {
		@Nullable
		private BlockPos water;
		// after a search finds no water, wait before scanning again
		private int nextSearch;

		FleeToWaterGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			HarpSealEntity seal = HarpSealEntity.this;
			if (seal.isInWater() || seal.tickCount < this.nextSearch || seal.tickCount % 5 != 0 || !seal.isThreatened()) {
				return false;
			}
			this.water = this.findWater();
			if (this.water == null) {
				this.nextSearch = seal.tickCount + 100;
			}
			return this.water != null;
		}

		@Nullable
		private BlockPos findWater() {
			HarpSealEntity seal = HarpSealEntity.this;
			BlockPos origin = seal.blockPosition();
			BlockPos best = null;
			double bestDist = Double.MAX_VALUE;
			for (int i = 0; i < 120; i++) {
				BlockPos pos = origin.offset(seal.random.nextInt(25) - 12, seal.random.nextInt(7) - 4, seal.random.nextInt(25) - 12);
				if (seal.level().hasChunkAt(pos) && seal.level().getFluidState(pos).is(FluidTags.WATER)) {
					double dist = pos.distSqr(origin);
					if (dist < bestDist) {
						best = pos;
						bestDist = dist;
					}
				}
			}
			return best;
		}

		@Override
		public void start() {
			if (HarpSealEntity.this.isResting()) {
				HarpSealEntity.this.setRestState(REST_NONE, 0);
			}
			HarpSealEntity.this.playSound(HarpSeal.HISS_SOUND.get(), 1.0F, HarpSealEntity.this.getVoicePitch());
			HarpSealEntity.this.getNavigation().moveTo(this.water.getX() + 0.5, this.water.getY(), this.water.getZ() + 0.5, 1.6);
		}

		@Override
		public boolean canContinueToUse() {
			return !HarpSealEntity.this.isInWater() && !HarpSealEntity.this.getNavigation().isDone();
		}
	}

	// walks and swims after its owner; vanilla FollowOwnerGoal only supports ground or flying navigation
	private class FollowOwnerGoal extends Goal {
		@Nullable
		private LivingEntity owner;
		private int repath;

		FollowOwnerGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			HarpSealEntity seal = HarpSealEntity.this;
			LivingEntity owner = seal.getOwner();
			if (owner == null || owner.isSpectator() || seal.isOrderedToSit() || seal.isResting() || seal.distanceToSqr(owner) < 8.0 * 8.0) {
				return false;
			}
			this.owner = owner;
			return true;
		}

		@Override
		public boolean canContinueToUse() {
			HarpSealEntity seal = HarpSealEntity.this;
			return this.owner != null && this.owner.isAlive() && !seal.isOrderedToSit() && seal.distanceToSqr(this.owner) > 3.0 * 3.0;
		}

		@Override
		public void start() {
			this.repath = 0;
		}

		@Override
		public void stop() {
			this.owner = null;
			HarpSealEntity.this.getNavigation().stop();
		}

		@Override
		public void tick() {
			HarpSealEntity.this.getLookControl().setLookAt(this.owner, 10.0F, HarpSealEntity.this.getMaxHeadXRot());
			if (--this.repath <= 0) {
				this.repath = this.adjustedTickDelay(10);
				HarpSealEntity.this.getNavigation().moveTo(this.owner, 1.2);
			}
		}
	}

	// when its owner goes to bed, a tamed seal comes and curls up beside it
	private class GoToOwnerBedGoal extends Goal {
		@Nullable
		private BlockPos bed;

		GoToOwnerBedGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			HarpSealEntity seal = HarpSealEntity.this;
			Player owner = seal.sleepingOwner();
			if (owner == null || seal.isOrderedToSit() || seal.sleepingByBed || seal.distanceToSqr(owner) > 24.0 * 24.0) {
				return false;
			}
			this.bed = owner.getSleepingPos().get();
			return seal.distanceToSqr(Vec3.atCenterOf(this.bed)) >= 3.0 * 3.0;
		}

		@Override
		public boolean canContinueToUse() {
			HarpSealEntity seal = HarpSealEntity.this;
			return !seal.sleepingByBed && seal.sleepingOwner() != null && !seal.getNavigation().isDone();
		}

		@Override
		public void start() {
			HarpSealEntity.this.getNavigation().moveTo(this.bed.getX() + 0.5, this.bed.getY(), this.bed.getZ() + 0.5, 1.0);
		}
	}

	// pups play: chase another pup and tag it (it scampers off), or bat a dropped item around the ice
	private class PupPlayGoal extends Goal {
		@Nullable
		private Entity toy;
		private int tags;
		private int timeLeft;
		private int repath;

		PupPlayGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			HarpSealEntity seal = HarpSealEntity.this;
			if (!seal.isBaby() || seal.isResting() || seal.isInWater() || seal.random.nextInt(200) != 0) {
				return false;
			}
			List<HarpSealEntity> pups = seal.level().getEntitiesOfClass(HarpSealEntity.class, seal.getBoundingBox().inflate(8.0),
					other -> other != seal && other.isBaby() && !other.isResting());
			if (!pups.isEmpty() && seal.random.nextBoolean()) {
				this.toy = pups.get(seal.random.nextInt(pups.size()));
				return true;
			}
			List<ItemEntity> items = seal.level().getEntitiesOfClass(ItemEntity.class, seal.getBoundingBox().inflate(6.0), Entity::onGround);
			if (!items.isEmpty()) {
				this.toy = items.get(seal.random.nextInt(items.size()));
				return true;
			}
			return false;
		}

		@Override
		public boolean canContinueToUse() {
			return this.toy != null && this.toy.isAlive() && this.timeLeft > 0 && this.tags < 4
					&& HarpSealEntity.this.isBaby() && !HarpSealEntity.this.isResting();
		}

		@Override
		public void start() {
			this.tags = 0;
			this.timeLeft = 200;
			this.repath = 0;
		}

		@Override
		public void stop() {
			this.toy = null;
			HarpSealEntity.this.getNavigation().stop();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			HarpSealEntity seal = HarpSealEntity.this;
			this.timeLeft--;
			seal.getLookControl().setLookAt(this.toy, 30.0F, 30.0F);
			if (seal.distanceToSqr(this.toy) < 1.6 * 1.6) {
				this.tags++;
				seal.level().broadcastEntityEvent(seal, EVENT_BITE);
				if (this.toy instanceof HarpSealEntity pup) {
					// tag! the other pup scampers away
					Vec3 away = DefaultRandomPos.getPosAway(pup, 6, 3, seal.position());
					if (away != null) {
						pup.getNavigation().moveTo(away.x, away.y, away.z, 1.4);
					}
					seal.playSound(HarpSeal.BABY_IDLE_SOUND.get(), 0.6F, 1.5F);
				} else {
					// nudge the item across the ground
					Vec3 push = this.toy.position().subtract(seal.position()).multiply(1.0, 0.0, 1.0).normalize().scale(0.3);
					this.toy.setDeltaMovement(push.x, 0.2, push.z);
					seal.playSound(HarpSeal.HAPPY_SOUND.get(), 0.5F, 1.5F);
				}
				this.repath = 10;
				return;
			}
			if (--this.repath <= 0) {
				this.repath = this.adjustedTickDelay(5);
				seal.getNavigation().moveTo(this.toy, 1.3);
			}
		}
	}
}
