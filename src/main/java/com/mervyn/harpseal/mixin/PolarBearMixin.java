package com.mervyn.harpseal.mixin;

import com.mervyn.harpseal.config.HarpSealConfig;
import com.mervyn.harpseal.entity.HarpSealEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// adult polar bears hunt harp seals, their main prey, but only now and then:
// one seal per in-game day, and never from a group of fewer than three
@Mixin(PolarBear.class)
public abstract class PolarBearMixin extends Animal {
	@Unique
	private static final long HARPSEAL_FULL_TICKS = 24000L;
	@Unique
	private static final int HARPSEAL_MIN_GROUP = 3;
	@Unique
	private long harpseal$fullUntil;

	protected PolarBearMixin(EntityType<? extends Animal> type, Level level) {
		super(type, level);
	}

	@Inject(method = "registerGoals", at = @At("TAIL"))
	private void harpseal$huntSeals(CallbackInfo ci) {
		PolarBear bear = (PolarBear) (Object) this;
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(bear, HarpSealEntity.class, 200, true, false,
				(seal, level) -> HarpSealConfig.get().polarBearsHuntSeals && !bear.isBaby() && !seal.isInvisible()
						&& level.getGameTime() >= this.harpseal$fullUntil
						&& level.getEntitiesOfClass(HarpSealEntity.class, seal.getBoundingBox().inflate(16.0)).size() >= HARPSEAL_MIN_GROUP));
	}

	@Override
	public boolean killedEntity(ServerLevel level, LivingEntity victim, DamageSource source) {
		if (victim instanceof HarpSealEntity) {
			this.harpseal$fullUntil = level.getGameTime() + HARPSEAL_FULL_TICKS;
			this.setTarget(null);
		}
		return super.killedEntity(level, victim, source);
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void harpseal$save(ValueOutput output, CallbackInfo ci) {
		output.putLong("HarpSealFullUntil", this.harpseal$fullUntil);
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void harpseal$load(ValueInput input, CallbackInfo ci) {
		this.harpseal$fullUntil = input.getLongOr("HarpSealFullUntil", 0L);
	}
}
