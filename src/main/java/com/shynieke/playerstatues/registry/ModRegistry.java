package com.shynieke.playerstatues.registry;

import com.shynieke.playerstatues.PlayerStatuesMod;
import com.shynieke.playerstatues.block.PlayerStatueBlock;
import com.shynieke.playerstatues.blockentity.PlayerBlockEntity;
import com.shynieke.playerstatues.item.PlayerDollItem;
import com.shynieke.playerstatues.item.PlayerStatueBlockItem;
import com.shynieke.playerstatues.item.PlayerStatueSpawnItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

public class ModRegistry {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(PlayerStatuesMod.MOD_ID);
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PlayerStatuesMod.MOD_ID);
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, PlayerStatuesMod.MOD_ID);

	public static final DeferredBlock<Block> PLAYER_STATUE = registerPlayerStatue("player_statue", PlayerStatueBlock::new, blockBuilder(), itemBuilder());

	public static final DeferredItem<Item> PLAYER_STATUE_SPAWN_EGG = ITEMS.register("player_statue_spawn_egg", () -> new PlayerStatueSpawnItem(itemBuilder()));
	public static final DeferredItem<Item> PLAYER_DOLL = ITEMS.register("player_doll", () -> new PlayerDollItem(itemBuilder().stacksTo(1)));
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlayerBlockEntity>> PLAYER = BLOCK_ENTITIES.register("player", () -> BlockEntityType.Builder.of(PlayerBlockEntity::new,
			ModRegistry.PLAYER_STATUE.get()).build(null));

	public static <B extends Block> DeferredBlock<B> registerPlayerStatue(String name, Function<BlockBehaviour.Properties, ? extends B> func, BlockBehaviour.Properties blockProperties, Item.Properties properties) {
		DeferredBlock<B> block = ModRegistry.BLOCKS.registerBlock(name, func, blockProperties);
		ITEMS.register(name, () -> new PlayerStatueBlockItem(block.get(), properties));
		return block;
	}

	private static Block.Properties blockBuilder() {
		return Block.Properties.of().mapColor(MapColor.COLOR_PURPLE);
	}

	private static Item.Properties itemBuilder() {
		return new Item.Properties();
	}
}
