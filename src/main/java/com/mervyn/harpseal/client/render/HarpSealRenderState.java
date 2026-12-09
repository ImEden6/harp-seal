package com.mervyn.harpseal.client.render;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;
import org.jspecify.annotations.Nullable;

public class HarpSealRenderState extends LivingEntityRenderState {
	public final AnimationState[] animations;
	public Identifier texture;
	public int restState;
	@Nullable
	public String cosmetic;
	public boolean rainbow;
	public int id;

	public HarpSealRenderState(int animationCount) {
		this.animations = new AnimationState[animationCount];
		for (int i = 0; i < animationCount; i++) {
			this.animations[i] = new AnimationState();
		}
	}
}
