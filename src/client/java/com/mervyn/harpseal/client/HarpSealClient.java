package com.mervyn.harpseal.client;

import com.mervyn.harpseal.HarpSeal;
import com.mervyn.harpseal.client.model.HarpSealModel;
import com.mervyn.harpseal.client.render.HarpSealRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.world.item.SpawnEggItem;

public class HarpSealClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(HarpSealModel.LAYER_LOCATION, HarpSealModel::createBodyLayer);
		EntityRendererRegistry.register(HarpSeal.HARP_SEAL, HarpSealRenderer::new);
		SpawnEggItem egg = (SpawnEggItem) HarpSeal.HARP_SEAL_SPAWN_EGG;
		ColorProviderRegistry.ITEM.register((stack, layer) -> egg.getColor(layer), egg);
	}
}
