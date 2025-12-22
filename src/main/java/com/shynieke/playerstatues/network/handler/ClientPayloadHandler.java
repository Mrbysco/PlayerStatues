package com.shynieke.playerstatues.network.handler;

import com.shynieke.playerstatues.entity.PlayerStatue;
import com.shynieke.playerstatues.network.message.PlayerStatueScreenData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientPayloadHandler {
	private static final ClientPayloadHandler INSTANCE = new ClientPayloadHandler();

	public static ClientPayloadHandler getInstance() {
		return INSTANCE;
	}

	public void handleData(final PlayerStatueScreenData data, final IPayloadContext context) {
		context.enqueueWork(() -> {
					//Open Captcha Screen
					Minecraft mc = Minecraft.getInstance();
					Entity entity = mc.level.getEntity(data.entityID());
					if (entity instanceof PlayerStatue playerStatue) {
						com.shynieke.playerstatues.client.screen.PlayerPoseScreen.openScreen(playerStatue);
					}
				})
				.exceptionally(e -> {
					// Handle exception
					context.disconnect(Component.translatable("playerstatues.networking.player_statue_screen.failed", e.getMessage()));
					return null;
				});
	}
}
