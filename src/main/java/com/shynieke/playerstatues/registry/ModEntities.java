package com.shynieke.playerstatues.registry;

import com.shynieke.playerstatues.PlayerStatuesMod;
import com.shynieke.playerstatues.entity.PlayerStatue;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModEntities {
	public static final DeferredRegister.Entities ENTITY_TYPES = DeferredRegister.createEntities(PlayerStatuesMod.MOD_ID);

	public static final Supplier<EntityType<PlayerStatue>> PLAYER_STATUE_ENTITY = ENTITY_TYPES.registerEntityType("player_statue",
			PlayerStatue::new,
			MobCategory.MISC,
			builder -> builder
					.sized(0.6F, 1.8F)
					.eyeHeight(1.62F)
					.vehicleAttachment(Player.DEFAULT_VEHICLE_ATTACHMENT)
					.clientTrackingRange(32)
					.updateInterval(2)
	);
	
	public static void registerEntityAttributes(EntityAttributeCreationEvent event) {
		event.put(ModEntities.PLAYER_STATUE_ENTITY.get(), PlayerStatue.createAttributes().build());
	}
}
