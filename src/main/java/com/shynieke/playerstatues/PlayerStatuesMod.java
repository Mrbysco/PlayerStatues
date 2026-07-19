package com.shynieke.playerstatues;

import com.mojang.logging.LogUtils;
import com.shynieke.playerstatues.config.PlayerStatuesConfig;
import com.shynieke.playerstatues.item.PlayerItem;
import com.shynieke.playerstatues.registry.ModEntities;
import com.shynieke.playerstatues.registry.ModRegistry;
import com.shynieke.playerstatues.registry.ModSerializers;
import com.shynieke.playerstatues.util.UsernameUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.slf4j.Logger;

import java.util.Locale;

@Mod(PlayerStatuesMod.MOD_ID)
public class PlayerStatuesMod {
	public static final String MOD_ID = "player_statues";
	public static final Logger LOGGER = LogUtils.getLogger();

	public static final TagKey<Item> UPGRADE_ITEM = ItemTags.create(modLoc("upgrade_item"));

	public PlayerStatuesMod(IEventBus eventBus, Dist dist, ModContainer container) {
		container.registerConfig(ModConfig.Type.CLIENT, PlayerStatuesConfig.clientSpec);
		eventBus.register(PlayerStatuesConfig.class);

		ModSerializers.ENTITY_DATA_SERIALIZER.register(eventBus);
		ModEntities.ENTITY_TYPES.register(eventBus);
		ModRegistry.BLOCKS.register(eventBus);
		ModRegistry.ITEMS.register(eventBus);
		ModRegistry.BLOCK_ENTITIES.register(eventBus);
		ModRegistry.CREATIVE_MODE_TABS.register(eventBus);

		eventBus.addListener(ModEntities::registerEntityAttributes);
		eventBus.addListener(this::addTabContents);
		NeoForge.EVENT_BUS.addListener(this::onAnvilRepair);

		if (dist.isClient()) {
			container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
		}
	}

	public static Identifier modLoc(String name) {
		return Identifier.fromNamespaceAndPath(MOD_ID, name);
	}

	public void onAnvilRepair(final AnvilUpdateEvent event) {
		ItemStack result = event.getOutput().copy();
		if (result.getItem() instanceof PlayerItem && result.has(DataComponents.CUSTOM_NAME)) {
			String stackName = result.getHoverName().getString().toLowerCase(Locale.ROOT);
			boolean validFlag = !stackName.isEmpty() && !stackName.contains(" ");
			if (validFlag) {
				String safeUsername = UsernameUtil.getSafeUsername(stackName);
				result.set(DataComponents.PROFILE, ResolvableProfile.createUnresolved(safeUsername));
				event.setOutput(result);
			}
		}
	}

	private void addTabContents(final BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
			event.accept(ModRegistry.PLAYER_STATUE_SPAWN_EGG.get());
		}
		if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
			event.accept(ModRegistry.PLAYER_STATUE.get());
		}
		if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			event.accept(ModRegistry.PLAYER_DOLL.get());
		}
	}
}
