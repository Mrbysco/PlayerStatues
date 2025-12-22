package com.shynieke.playerstatues.registry;

import com.shynieke.playerstatues.PlayerStatuesMod;
import com.shynieke.playerstatues.entity.PlayerStatue;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
	public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, PlayerStatuesMod.MOD_ID);

	public static final DeferredHolder<EntityType<?>, EntityType<PlayerStatue>> PLAYER_STATUE_ENTITY = ENTITY_TYPES.register("player_statue",
			() -> EntityType.Builder.<PlayerStatue>of(PlayerStatue::new, MobCategory.MISC)
					.sized(0.6F, 1.8F).clientTrackingRange(10).build("player_statue"));

	public static void registerEntityAttributes(EntityAttributeCreationEvent event) {
		event.put(ModEntities.PLAYER_STATUE_ENTITY.get(), PlayerStatue.createAttributes().build());
	}
}
