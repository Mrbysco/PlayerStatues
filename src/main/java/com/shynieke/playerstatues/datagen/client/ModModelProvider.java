package com.shynieke.playerstatues.datagen.client;

import com.shynieke.playerstatues.PlayerStatuesMod;
import com.shynieke.playerstatues.client.renderer.PlayerSpecialRenderer;
import com.shynieke.playerstatues.registry.ModRegistry;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Blocks;

public class ModModelProvider extends ModelProvider {
	public ModModelProvider(PackOutput packOutput) {
		super(packOutput, PlayerStatuesMod.MOD_ID);
	}

	private static final ModelTemplate PLAYER_STATUE = ModelTemplates.create("playerstatues:player_statue", TextureSlot.PARTICLE).extend()
			.guiLight(UnbakedModel.GuiLight.FRONT)
			.transform(ItemDisplayContext.GUI, t -> {
				t.rotation(30.0F, 225.0F, 0.0F);
				t.translation(0.0F, 2.0F, 0.0F);
				t.scale(1.2F);
			})
			.transform(ItemDisplayContext.HEAD, t -> {
				t.translation(0.0F, 6.2608F, 0.0F);
			})
			.build();

	@Override
	protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
		// Player Statue
		blockModels.createParticleOnlyBlock(ModRegistry.PLAYER_STATUE.get(), Blocks.SOUL_SAND);
		Item item = ModRegistry.PLAYER_STATUE.asItem();
		Identifier identifier = PLAYER_STATUE.create(item, TextureMapping.particle(ModRegistry.PLAYER_STATUE.get()), blockModels.modelOutput);
		ItemModel.Unbaked itemmodel$unbaked = ItemModelUtils.specialModel(identifier, new PlayerSpecialRenderer.Unbaked());
		itemModels.itemModelOutput.accept(item, itemmodel$unbaked);

		// Player Doll
		itemModels.itemModelOutput.accept(ModRegistry.PLAYER_DOLL.get().asItem(), itemmodel$unbaked);

		// Player Statue Spawn Egg
		itemModels.generateFlatItem(ModRegistry.PLAYER_STATUE_SPAWN_EGG.get().asItem(), ModelTemplates.FLAT_ITEM);
	}
}
