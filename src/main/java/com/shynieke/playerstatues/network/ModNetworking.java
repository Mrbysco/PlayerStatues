package com.shynieke.playerstatues.network;

import com.shynieke.playerstatues.PlayerStatuesMod;
import com.shynieke.playerstatues.network.handler.ClientPayloadHandler;
import com.shynieke.playerstatues.network.handler.ServerPayloadHandler;
import com.shynieke.playerstatues.network.message.PlayerStatueScreenData;
import com.shynieke.playerstatues.network.message.PlayerStatueSyncData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber
public class ModNetworking {
	@SubscribeEvent
	public static void setupPackets(final RegisterPayloadHandlersEvent event) {
		final PayloadRegistrar registrar = event.registrar(PlayerStatuesMod.MOD_ID);

		registrar.playToClient(PlayerStatueScreenData.ID, PlayerStatueScreenData.CODEC, ClientPayloadHandler.getInstance()::handleData);
		registrar.playToServer(PlayerStatueSyncData.ID, PlayerStatueSyncData.CODEC, ServerPayloadHandler.getInstance()::handleSyncData);
	}
}
