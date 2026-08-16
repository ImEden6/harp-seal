package com.mervyn.harpseal.advancement;

import com.google.gson.JsonObject;
import com.mervyn.harpseal.HarpSeal;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;

// fires harp seal milestones by name, e.g. {"trigger": "harpseal:seal_event", "conditions": {"event": "befriend"}}
public class SealEventTrigger extends SimpleCriterionTrigger<SealEventTrigger.Instance> {
	static final ResourceLocation ID = HarpSeal.id("seal_event");

	@Override
	public ResourceLocation getId() {
		return ID;
	}

	@Override
	protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
		return new Instance(player, GsonHelper.getAsString(json, "event"));
	}

	public void trigger(ServerPlayer player, String event) {
		this.trigger(player, instance -> instance.event.equals(event));
	}

	public static class Instance extends AbstractCriterionTriggerInstance {
		private final String event;

		public Instance(ContextAwarePredicate player, String event) {
			super(ID, player);
			this.event = event;
		}

		@Override
		public JsonObject serializeToJson(SerializationContext context) {
			JsonObject json = super.serializeToJson(context);
			json.addProperty("event", this.event);
			return json;
		}
	}
}
