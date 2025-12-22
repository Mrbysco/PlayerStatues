package com.shynieke.playerstatues.datagen.server;

import com.shynieke.playerstatues.registry.ModEntities;
import com.shynieke.playerstatues.registry.ModRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.WritableRegistry;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class ModLootProvider extends LootTableProvider {
	public ModLootProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
		super(packOutput, Set.of(), List.of(
				new SubProviderEntry(ModBLockLoot::new, LootContextParamSets.BLOCK),
				new SubProviderEntry(ModEntityLoot::new, LootContextParamSets.ENTITY)
		), registries);
	}

	@Override
	protected void validate(WritableRegistry<LootTable> writableregistry, ValidationContext validationcontext, ProblemReporter.Collector problemreporter$collector) {
		super.validate(writableregistry, validationcontext, problemreporter$collector);
	}

	private static class ModBLockLoot extends BlockLootSubProvider {

		protected ModBLockLoot(HolderLookup.Provider provider) {
			super(Set.of(), FeatureFlags.REGISTRY.allFlags(), provider);
		}

		@Override
		protected void generate() {
			this.add(ModRegistry.PLAYER_STATUE.get(), createNameableBlockEntityTable(ModRegistry.PLAYER_STATUE.get()));
		}

		@NotNull
		@Override
		protected Iterable<Block> getKnownBlocks() {
			return (Iterable<Block>) ModRegistry.BLOCKS.getEntries().stream().map(holder -> (Block) holder.get())::iterator;
		}
	}

	private static class ModEntityLoot extends EntityLootSubProvider {
		protected ModEntityLoot(HolderLookup.Provider provider) {
			super(FeatureFlags.REGISTRY.allFlags(), provider);
		}

		@Override
		public void generate() {
			this.add(ModEntities.PLAYER_STATUE_ENTITY.get(), LootTable.lootTable());
		}

		@Override
		protected boolean canHaveLootTable(@NotNull EntityType<?> entitytype) {
			return true;
		}

		@NotNull
		@Override
		protected Stream<EntityType<?>> getKnownEntityTypes() {
			return ModEntities.ENTITY_TYPES.getEntries().stream().map(DeferredHolder::get);
		}
	}
}
