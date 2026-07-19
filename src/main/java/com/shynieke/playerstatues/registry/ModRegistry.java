package com.shynieke.playerstatues.registry;

import com.shynieke.playerstatues.PlayerStatuesMod;
import com.shynieke.playerstatues.block.PlayerStatueBlock;
import com.shynieke.playerstatues.blockentity.PlayerBlockEntity;
import com.shynieke.playerstatues.item.PlayerDollItem;
import com.shynieke.playerstatues.item.PlayerStatueBlockItem;
import com.shynieke.playerstatues.item.PlayerStatueSpawnItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class ModRegistry {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(PlayerStatuesMod.MOD_ID);
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PlayerStatuesMod.MOD_ID);
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, PlayerStatuesMod.MOD_ID);
	public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PlayerStatuesMod.MOD_ID);

	public static final DeferredBlock<Block> PLAYER_STATUE = registerPlayerStatue("player_statue", PlayerStatueBlock::new, ModRegistry::blockBuilder, ModRegistry::itemBuilder);

	public static final DeferredItem<Item> PLAYER_STATUE_SPAWN_EGG = ITEMS.registerItem("player_statue_spawn_egg", PlayerStatueSpawnItem::new, ModRegistry::itemBuilder);
	public static final DeferredItem<Item> PLAYER_DOLL = ITEMS.registerItem("player_doll", PlayerDollItem::new, () -> itemBuilder().stacksTo(1));
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlayerBlockEntity>> PLAYER = BLOCK_ENTITIES.register("player", () -> new BlockEntityType<>(PlayerBlockEntity::new,
			ModRegistry.PLAYER_STATUE.get()));

	public static <B extends Block> DeferredBlock<B> registerPlayerStatue(String name, Function<BlockBehaviour.Properties, ? extends B> func, Supplier<BlockBehaviour.Properties> blockProperties, Supplier<Item.Properties> itemProperties) {
		DeferredBlock<B> block = ModRegistry.BLOCKS.registerBlock(name, func, blockProperties);
		ITEMS.registerItem(name, (properties) -> new PlayerStatueBlockItem(block.get(), properties.useBlockDescriptionPrefix()), itemProperties);
		return block;
	}

	private static Block.Properties blockBuilder() {
		return Block.Properties.of().mapColor(MapColor.COLOR_PURPLE);
	}

	private static Item.Properties itemBuilder() {
		return new Item.Properties();
	}

	public static final Supplier<CreativeModeTab> STATUES_ITEMS = CREATIVE_MODE_TABS.register("items", () -> CreativeModeTab.builder()
			.icon(() -> new ItemStack(ModRegistry.PLAYER_DOLL.get()))
			.withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
			.title(Component.translatable("itemGroup.playerstatues"))
			.displayItems((displayParameters, output) -> {
				List<ItemStack> stacks = ModRegistry.ITEMS.getEntries().stream()
						.map(reg -> new ItemStack(reg.get())).toList();
				output.acceptAll(stacks);
			}).build());
}
