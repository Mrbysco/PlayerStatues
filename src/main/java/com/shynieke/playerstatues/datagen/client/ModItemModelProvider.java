package com.shynieke.playerstatues.datagen.client;

import com.shynieke.playerstatues.PlayerStatuesMod;
import com.shynieke.playerstatues.item.PlayerDollItem;
import com.shynieke.playerstatues.registry.ModRegistry;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModItemModelProvider extends ItemModelProvider {
	public ModItemModelProvider(PackOutput packOutput, ExistingFileHelper helper) {
		super(packOutput, PlayerStatuesMod.MOD_ID, helper);
	}

	@Override
	protected void registerModels() {
		for (DeferredHolder<Item, ? extends Item> holder : ModRegistry.ITEMS.getEntries()) {
			if (holder.get() instanceof BlockItem) {
				withBlockParent(holder.getId());
			} else if (holder.get() instanceof PlayerDollItem) {
				playerDoll(holder.getId());
			} else {
				generatedItem(holder.getId());
			}
		}
	}

	private void playerDoll(ResourceLocation location) {
		withExistingParent(location.getPath(), modLoc("block/player_statue"));
	}

	private void withBlockParent(ResourceLocation location) {
		withExistingParent(location.getPath(), modLoc("block/" + location.getPath()));
	}

	private void generatedItem(ResourceLocation location) {
		singleTexture(location.getPath(), ResourceLocation.withDefaultNamespace("item/generated"),
				"layer0", modLoc("item/" + location.getPath()));
	}
}
