package com.shynieke.playerstatues.datagen.server;

import com.shynieke.playerstatues.PlayerStatuesMod;
import com.shynieke.playerstatues.registry.ModRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends ItemTagsProvider {

	public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
		super(output, lookupProvider, PlayerStatuesMod.MOD_ID);
	}

	@Override
	public void addTags(HolderLookup.@NotNull Provider lookupProvider) {
		this.tag(PlayerStatuesMod.UPGRADE_ITEM).add(Items.PHANTOM_MEMBRANE.builtInRegistryHolder().key());

		this.tag(curiosTag("feet")).add(ModRegistry.PLAYER_STATUE.get().asItem().builtInRegistryHolder().key(), ModRegistry.PLAYER_DOLL.getKey());
		this.tag(curiosTag("belt")).add(ModRegistry.PLAYER_STATUE.get().asItem().builtInRegistryHolder().key(), ModRegistry.PLAYER_DOLL.getKey());
		this.tag(curiosTag("body")).add(ModRegistry.PLAYER_STATUE.get().asItem().builtInRegistryHolder().key(), ModRegistry.PLAYER_DOLL.getKey());
		this.tag(curiosTag("head")).add(ModRegistry.PLAYER_STATUE.get().asItem().builtInRegistryHolder().key(), ModRegistry.PLAYER_DOLL.getKey());
	}

	private TagKey<Item> curiosTag(String name) {
		return ItemTags.create(Identifier.fromNamespaceAndPath("curios", name));
	}
}
