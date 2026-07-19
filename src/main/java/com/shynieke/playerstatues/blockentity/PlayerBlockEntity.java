package com.shynieke.playerstatues.blockentity;

import com.shynieke.playerstatues.PlayerStatuesMod;
import com.shynieke.playerstatues.registry.ModRegistry;
import com.shynieke.playerstatues.util.UsernameUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Nameable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Optional;

public class PlayerBlockEntity extends BlockEntity implements Nameable {
	@Nullable
	private ResolvableProfile playerProfile;

	public PlayerBlockEntity(BlockPos pos, BlockState state) {
		super(ModRegistry.PLAYER.get(), pos, state);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);

		Optional<ResolvableProfile> optionalProfile = input.read("profile", ResolvableProfile.CODEC);
		optionalProfile.ifPresent(this::setPlayerProfile);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		if (this.playerProfile != null)
			output.store("profile", ResolvableProfile.CODEC, this.playerProfile);

	}

	public void saveToItem(ItemStack stack, HolderLookup.Provider registries) {
		try (ProblemReporter.ScopedCollector problemreporter$scopedcollector = new ProblemReporter.ScopedCollector(PlayerStatuesMod.LOGGER)) {
			TagValueOutput output = TagValueOutput.createWithContext(problemreporter$scopedcollector, registries);
			saveCustomOnly(output);
			removeComponentsFromTag(output);

			BlockItem.setBlockEntityData(stack, this.getType(), output);
			stack.applyComponents(this.collectComponents());
		}
	}

	@Override
	protected void applyImplicitComponents(DataComponentGetter getter) {
		super.applyImplicitComponents(getter);
		this.setPlayerProfileFromName(getter.get(DataComponents.CUSTOM_NAME));
		if (getter.has(DataComponents.PROFILE))
			this.setPlayerProfile(getter.get(DataComponents.PROFILE));
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder builder) {
		super.collectImplicitComponents(builder);
		builder.set(DataComponents.CUSTOM_NAME, this.getName());
		builder.set(DataComponents.PROFILE, this.playerProfile);
	}

	@Override
	public void removeComponentsFromTag(ValueOutput output) {
		super.removeComponentsFromTag(output);
		output.discard("profile");
	}


	@Override
	public void onDataPacket(Connection net, ValueInput valueInput) {
		super.onDataPacket(net, valueInput);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider lookupProvider) {
		CompoundTag tag = new CompoundTag();
		try (ProblemReporter.ScopedCollector problemreporter$scopedcollector = new ProblemReporter.ScopedCollector(PlayerStatuesMod.LOGGER)) {
			TagValueOutput output = TagValueOutput.createWithContext(problemreporter$scopedcollector, lookupProvider);
			this.saveAdditional(output);
			tag.merge(output.buildResult());
		}
		return tag;
	}

	@Override
	public CompoundTag getPersistentData() {
		CompoundTag tag = new CompoundTag();
		try (ProblemReporter.ScopedCollector problemreporter$scopedcollector = new ProblemReporter.ScopedCollector(PlayerStatuesMod.LOGGER)) {
			HolderLookup.Provider lookupProvider = this.level != null ? this.level.registryAccess() : VanillaRegistries.createLookup();
			TagValueOutput output = TagValueOutput.createWithContext(problemreporter$scopedcollector, lookupProvider);
			this.saveAdditional(output);
			tag.merge(output.buildResult());
		}
		return tag;
	}

	@Nullable
	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public boolean hasCustomName() {
		return this.playerProfile != null && !this.playerProfile.name().isEmpty();
	}

	@Nullable
	public ResolvableProfile getPlayerProfile() {
		return this.playerProfile;
	}

	public void setPlayerProfile(@Nullable ResolvableProfile profile) {
		this.playerProfile = profile;
	}

	public void setPlayerProfileFromName(@Nullable Component component) {
		if (this.playerProfile != null) {
			return;
		}
		if (component != null) {
			String stackName = component.getString().toLowerCase(Locale.ROOT);
			boolean spaceFlag = stackName.contains(" ");
			boolean emptyFlag = stackName.isEmpty();

			if (!spaceFlag && !emptyFlag) {
				String safeName = UsernameUtil.getSafeUsername(stackName);
				this.setPlayerProfile(ResolvableProfile.createUnresolved(safeName));
			}
		} else {
			this.setPlayerProfile(ResolvableProfile.createUnresolved("steve"));
		}
	}

	@Override
	public Component getName() {
		return this.hasCustomName() ? Component.literal(this.playerProfile != null ?
				playerProfile.name().orElse("") : "") :
				Component.translatable("entity.player_statues.player_statue");
	}

	@Nullable
	@Override
	public Component getCustomName() {
		return null;
	}
}
