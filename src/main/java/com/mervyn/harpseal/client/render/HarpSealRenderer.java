package com.mervyn.harpseal.client.render;

import com.mervyn.harpseal.HarpSeal;
import com.mervyn.harpseal.client.model.HarpSealModel;
import com.mervyn.harpseal.entity.HarpSealEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.color.ColorLerper;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class HarpSealRenderer extends MobRenderer<HarpSealEntity, HarpSealRenderState, HarpSealModel> {
	private static final Identifier[] ADULT_TEXTURES = new Identifier[HarpSealEntity.ADULT_VARIANTS];
	private static final Identifier PUP_TEXTURE = HarpSeal.id("textures/entity/harp_seal/whitecoat.png");
	private static final Identifier MOLTING_TEXTURE = HarpSeal.id("textures/entity/harp_seal/molting.png");
	// young seals (bedlamers) wear the grey spotted coat before settling into an adult coat
	private static final Identifier YOUNG_TEXTURE = HarpSeal.id("textures/entity/harp_seal/2.png");

	static {
		for (int i = 0; i < ADULT_TEXTURES.length; i++) {
			ADULT_TEXTURES[i] = HarpSeal.id("textures/entity/harp_seal/" + i + ".png");
		}
	}

	public HarpSealRenderer(EntityRendererProvider.Context context) {
		super(context, new HarpSealModel(context.bakeLayer(HarpSealModel.LAYER_LOCATION)), 0.6F);
	}

	@Override
	public HarpSealRenderState createRenderState() {
		return new HarpSealRenderState(HarpSealModel.ANIMATION_COUNT);
	}

	@Override
	public void extractRenderState(HarpSealEntity seal, HarpSealRenderState state, float partialTick) {
		super.extractRenderState(seal, state, partialTick);
		for (int i = 0; i < state.animations.length; i++) {
			state.animations[i].copyFrom(seal.animations[i]);
		}
		state.texture = textureFor(seal);
		state.restState = seal.getRestState();
		state.cosmetic = seal.getCosmetic();
		state.rainbow = seal.isRainbow();
		state.id = seal.getId();
	}

	private static Identifier textureFor(HarpSealEntity seal) {
		// a seal named Snowball keeps its whitecoat for life
		if (seal.isSnowball()) {
			return PUP_TEXTURE;
		}
		if (seal.isBaby()) {
			return switch (seal.getPupStage()) {
				case HarpSealEntity.STAGE_MOLTING -> MOLTING_TEXTURE;
				case HarpSealEntity.STAGE_YOUNG -> YOUNG_TEXTURE;
				default -> PUP_TEXTURE;
			};
		}
		return ADULT_TEXTURES[seal.getVariant()];
	}

	@Override
	public Identifier getTextureLocation(HarpSealRenderState state) {
		return state.texture;
	}

	// same color cycle as jeb_ sheep
	@Override
	protected int getModelTint(HarpSealRenderState state) {
		return state.rainbow ? ColorLerper.getLerpedColor(ColorLerper.Type.SHEEP, state.ageInTicks + state.id) : super.getModelTint(state);
	}

	@Override
	protected void scale(HarpSealRenderState state, PoseStack poseStack) {
		if (state.isBaby) {
			poseStack.scale(0.6F, 0.6F, 0.6F);
		}
	}
}
