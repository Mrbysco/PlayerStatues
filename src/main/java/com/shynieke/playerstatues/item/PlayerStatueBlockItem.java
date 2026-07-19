package com.shynieke.playerstatues.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.Consumer;

public class PlayerStatueBlockItem extends BlockItem implements PlayerItem {

	public PlayerStatueBlockItem(Block blockIn, Properties builder) {
		super(blockIn, builder);
	}

	@Override
	public Component getName(ItemStack stack) {
		ResolvableProfile resolvableprofile = stack.get(DataComponents.PROFILE);
		return (Component) (resolvableprofile != null && resolvableprofile.name().isPresent()
				? Component.translatable(this.getDescriptionId() + ".named", resolvableprofile.name().get())
				: super.getName(stack));
	}

	@Nullable
	@Override
	public EquipmentSlot getEquipmentSlot(ItemStack stack) {
		return EquipmentSlot.HEAD;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
		if (flag.hasShiftDown()) {
			MutableComponent userComponent = Component.literal("Username: ").withStyle(ChatFormatting.GOLD);
			userComponent.append(stack.getHoverName().plainCopy().withStyle(ChatFormatting.WHITE));
			tooltipAdder.accept(userComponent);

			if (stack.has(DataComponents.PROFILE)) {
				ResolvableProfile profile = stack.get(DataComponents.PROFILE);
				UUID playerId = profile.partialProfile().id();
				if (playerId != null) {
					MutableComponent idComponent = Component.literal("UUID: ").withStyle(ChatFormatting.GOLD);
					idComponent.append(Component.literal(playerId.toString()).withStyle(ChatFormatting.WHITE));
					tooltipAdder.accept(idComponent);
				}
			}
		}
		super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
	}
}
