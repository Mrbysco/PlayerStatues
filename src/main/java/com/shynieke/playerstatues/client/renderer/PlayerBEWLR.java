package com.shynieke.playerstatues.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.shynieke.playerstatues.client.ClientHandler;
import com.shynieke.playerstatues.client.model.StatuePlayerTileModel;
import com.shynieke.playerstatues.util.SkinUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

public class PlayerBEWLR extends BlockEntityWithoutLevelRenderer {
	private final SkinManager skinmanager;
	private final StatuePlayerTileModel model;
	private final StatuePlayerTileModel slimModel;
	public boolean isSlim = false;

	public PlayerBEWLR(BlockEntityRendererProvider.Context context) {
		super(context.getBlockEntityRenderDispatcher(), context.getModelSet());
		this.model = new StatuePlayerTileModel(context.bakeLayer(ClientHandler.PLAYER_STATUE), false);
		this.slimModel = new StatuePlayerTileModel(context.bakeLayer(ClientHandler.PLAYER_STATUE_SLIM), false);
		this.skinmanager = Minecraft.getInstance().getSkinManager();
	}

	@Override
	public void renderByItem(ItemStack stack, ItemDisplayContext transformType, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay) {
		renderPlayerItem(stack, poseStack, bufferSource, combinedLight);
	}

	public void renderPlayerItem(ItemStack stack, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight) {
		poseStack.pushPose();
		if (stack != null) {
			ResolvableProfile resolvableprofile = stack.get(DataComponents.PROFILE);
			if (resolvableprofile != null && !resolvableprofile.isResolved()) {
				stack.remove(DataComponents.PROFILE);
				SkinUtil.resolve(resolvableprofile).thenAcceptAsync((profile) ->
						stack.set(DataComponents.PROFILE, profile), Minecraft.getInstance());
				resolvableprofile = null;
			}

			poseStack.translate(0.5D, 1.4D, 0.5D);
			poseStack.scale(-1.0F, -1.0F, 1.0F);
			renderItem(resolvableprofile, poseStack, bufferSource, combinedLight);
		}
		poseStack.popPose();
	}

	public void renderItem(ResolvableProfile resolvableProfile, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight) {
		if (resolvableProfile != null && isSlim != this.skinmanager.getInsecureSkin(resolvableProfile.gameProfile()).model().id().equals("slim"))
			isSlim = !isSlim;

		VertexConsumer vertexConsumer = bufferSource.getBuffer(PlayerBER.getRenderType(resolvableProfile));
		if (resolvableProfile != null) {
			final String s = ChatFormatting.stripFormatting(resolvableProfile.name().orElse("Steve"));
			if ("Dinnerbone".equalsIgnoreCase(s) || "Grumm".equalsIgnoreCase(s)) {
				poseStack.translate(0.0D, 1.85D, 0.0D);
				poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
			}
		}

		if (isSlim) {
			if (slimModel != null) {
				slimModel.renderToBuffer(poseStack, vertexConsumer, combinedLight, OverlayTexture.NO_OVERLAY);
			}
		} else {
			if (model != null) {
				model.renderToBuffer(poseStack, vertexConsumer, combinedLight, OverlayTexture.NO_OVERLAY);
			}
		}
	}
}