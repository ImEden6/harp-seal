package com.mervyn.harpseal.client.render;

import com.mervyn.harpseal.HarpSeal;
import com.mervyn.harpseal.client.model.HarpSealModel;
import com.mervyn.harpseal.entity.HarpSealEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class HarpSealRenderer extends MobRenderer<HarpSealEntity, HarpSealModel> {
	private static final ResourceLocation[] ADULT_TEXTURES = new ResourceLocation[HarpSealEntity.ADULT_VARIANTS];
	private static final ResourceLocation PUP_TEXTURE = HarpSeal.id("textures/entity/harp_seal/whitecoat.png");
	private static final ResourceLocation MOLTING_TEXTURE = HarpSeal.id("textures/entity/harp_seal/molting.png");
	// young seals (bedlamers) wear the grey spotted coat before settling into an adult coat
	private static final ResourceLocation YOUNG_TEXTURE = HarpSeal.id("textures/entity/harp_seal/2.png");

	static {
		for (int i = 0; i < ADULT_TEXTURES.length; i++) {
			ADULT_TEXTURES[i] = HarpSeal.id("textures/entity/harp_seal/" + i + ".png");
		}
	}

	public HarpSealRenderer(EntityRendererProvider.Context context) {
		super(context, new HarpSealModel(context.bakeLayer(HarpSealModel.LAYER_LOCATION)), 0.6F);
	}

	@Override
	public ResourceLocation getTextureLocation(HarpSealEntity seal) {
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
	protected void scale(HarpSealEntity seal, PoseStack poseStack, float partialTick) {
		if (seal.isBaby()) {
			poseStack.scale(0.6F, 0.6F, 0.6F);
		}
	}
}
