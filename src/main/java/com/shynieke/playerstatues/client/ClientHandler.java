package com.shynieke.playerstatues.client;

import com.shynieke.playerstatues.PlayerStatuesMod;
import com.shynieke.playerstatues.client.model.PlayerStatueModel;
import com.shynieke.playerstatues.client.renderer.PlayerBlockRenderer;
import com.shynieke.playerstatues.client.renderer.PlayerSpecialRenderer;
import com.shynieke.playerstatues.client.renderer.PlayerStatueRenderer;
import com.shynieke.playerstatues.registry.ModEntities;
import com.shynieke.playerstatues.registry.ModRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;

@EventBusSubscriber(Dist.CLIENT)
public class ClientHandler {
	public static final ModelLayerLocation PLAYER_STATUE = new ModelLayerLocation(PlayerStatuesMod.modLoc("player_statue"), "main");
	public static final ModelLayerLocation PLAYER_STATUE_SLIM = new ModelLayerLocation(PlayerStatuesMod.modLoc("player_statue"), "slim");

	@SubscribeEvent
	public static void doClientStuff(final FMLClientSetupEvent event) {
		if (ModList.get().isLoaded("curios")) {
			com.shynieke.playerstatues.compat.curios.client.StatueCurioRenderer.setupRenderer(event);
		}
	}

	@SubscribeEvent
	public static void registerEntityRenders(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(ModRegistry.PLAYER.get(), PlayerBlockRenderer::new);

		event.registerEntityRenderer(ModEntities.PLAYER_STATUE_ENTITY.get(), PlayerStatueRenderer::new);
	}

	@SubscribeEvent
	public static void registerSpecialModelRenderers(RegisterSpecialModelRendererEvent event) {
		event.register(PlayerStatuesMod.modLoc("player"), PlayerSpecialRenderer.Unbaked.MAP_CODEC);
	}

	@SubscribeEvent
	public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(PLAYER_STATUE, () -> LayerDefinition.create(PlayerStatueModel.createStatueMesh(CubeDeformation.NONE, false), 64, 64));
		event.registerLayerDefinition(PLAYER_STATUE_SLIM, () -> LayerDefinition.create(PlayerStatueModel.createStatueMesh(CubeDeformation.NONE, true), 64, 64));
	}
}
