package com.mervyn.harpseal.client;

import com.mervyn.harpseal.HarpSeal;
import com.mervyn.harpseal.client.model.HarpSealModel;
import com.mervyn.harpseal.client.render.HarpSealRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

@Mod(value = HarpSeal.MOD_ID, dist = Dist.CLIENT)
public class HarpSealClient {
	private static final DependentDeferredRegister.EntityRenderers RENDERERS = DependentDeferredRegister.createEntityRenderers(HarpSeal.MOD_ID);

	static {
		RENDERERS.registerRenderer(HarpSeal.HARP_SEAL, HarpSealRenderer::new);
	}

	public HarpSealClient(IEventBus modBus) {
		RENDERERS.register(modBus);
		modBus.addListener(EntityRenderersEvent.RegisterLayerDefinitions.class,
				event -> event.registerLayerDefinition(HarpSealModel.LAYER_LOCATION, HarpSealModel::createBodyLayer));
	}
}
