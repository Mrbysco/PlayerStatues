package com.shynieke.playerstatues.compat.curios.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shynieke.playerstatues.item.PlayerItem;
import com.shynieke.playerstatues.registry.ModRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class StatueCurioRenderer implements ICurioRenderer {
	public static void setupRenderer(FMLClientSetupEvent event) {
		for (DeferredHolder<Item, ? extends Item> holder : ModRegistry.ITEMS.getEntries()) {
			if (holder.isBound() && holder.get() instanceof PlayerItem) {
				ICurioRenderer.register(holder.get(), StatueCurioRenderer::new);
			}
		}
	}

	private final ItemStackRenderState statueRenderState = new ItemStackRenderState();

	@Override
	public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(ItemStack stack,
	                                                                                         SlotContext slotContext,
	                                                                                         PoseStack poseStack,
	                                                                                         SubmitNodeCollector nodeCollector,
	                                                                                         int packedLight, S renderState,
	                                                                                         RenderLayerParent<S, M> renderLayerParent,
	                                                                                         EntityRendererProvider.Context context,
	                                                                                         float yRotation, float xRotation) {
		poseStack.pushPose();

		Minecraft mc = Minecraft.getInstance();
		AvatarRenderer<?> playerrenderer = (AvatarRenderer) mc.getEntityRenderDispatcher().<AbstractClientPlayer>getRenderer(mc.player);
		playerrenderer.getModel().getHead().translateAndRotate(poseStack);

		context.getItemModelResolver()
				.updateForTopItem(statueRenderState, stack, ItemDisplayContext.HEAD, null, null, 0);

		poseStack.pushPose();
		String slotId = slotContext.identifier();
		switch (slotId) {
			case "body" -> {
				playerrenderer.getModel().body.translateAndRotate(poseStack);
				poseStack.translate(0.0D, 0.125D, -0.125D);
				poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
				poseStack.scale(0.25F, -0.25F, -0.25F);
			}
			case "belt" -> {
				playerrenderer.getModel().body.translateAndRotate(poseStack);
				poseStack.translate(0.25D, 0.625D, -0.125D);
				poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
				poseStack.scale(0.25F, -0.25F, -0.25F);
			}
			case "feet" -> {
				playerrenderer.getModel().leftLeg.translateAndRotate(poseStack);
				poseStack.translate(0.1875D, 0.375D, 0.0D);
				poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
				poseStack.scale(0.25F, -0.25F, -0.25F);
			}
			default -> {
				playerrenderer.getModel().getHead().translateAndRotate(poseStack);
				poseStack.translate(0.0D, -0.25D, 0.0D);
				poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
				poseStack.scale(0.65F, -0.65F, -0.65F);

			}
		}
		statueRenderState.submit(poseStack, nodeCollector, packedLight, OverlayTexture.NO_OVERLAY, renderState.outlineColor);

		poseStack.popPose();
	}
}
