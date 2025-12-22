package com.shynieke.playerstatues.blockentity;

import com.mojang.authlib.GameProfile;
import com.shynieke.playerstatues.PlayerStatuesMod;
import com.shynieke.playerstatues.registry.ModRegistry;
import com.shynieke.playerstatues.util.SkinUtil;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Nameable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public class PlayerBlockEntity extends BlockEntity implements Nameable {
	@Nullable
	private ResolvableProfile playerProfile;

	public PlayerBlockEntity(BlockPos pos, BlockState state) {
		super(ModRegistry.PLAYER.get(), pos, state);
	}

	@Override
	public void loadAdditional(CompoundTag compound, HolderLookup.Provider lookupProvider) {
		super.loadAdditional(compound, lookupProvider);

		if (compound.contains("profile")) {
			ResolvableProfile.CODEC
					.parse(NbtOps.INSTANCE, compound.get("profile"))
					.resultOrPartial(error -> PlayerStatuesMod.LOGGER.error("Failed to load profile from player statue: {}", error))
					.ifPresent(this::setPlayerProfile);
		}
	}

	@Override
	public void saveAdditional(CompoundTag compound, HolderLookup.Provider lookupProvider) {
		super.saveAdditional(compound, lookupProvider);
		if (this.playerProfile != null) {
			compound.put("profile", ResolvableProfile.CODEC.encodeStart(NbtOps.INSTANCE, this.playerProfile).getOrThrow());
		}
	}

	@Override
	public void saveToItem(ItemStack stack, HolderLookup.Provider registries) {
		super.saveToItem(stack, registries);
	}

	@Override
	protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
		super.applyImplicitComponents(input);
		this.setPlayerProfileFromName(input.get(DataComponents.CUSTOM_NAME));
		this.setPlayerProfile(input.get(DataComponents.PROFILE));
	}

	@Override
	public void removeComponentsFromTag(CompoundTag tag) {
		super.removeComponentsFromTag(tag);
		tag.remove("profile");
	}

	@Override
	public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider) {
		CompoundTag compoundNBT = pkt.getTag();
		handleUpdateTag(compoundNBT, lookupProvider);
	}

	@Override
	public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider lookupProvider) {
		super.handleUpdateTag(tag, lookupProvider);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider lookupProvider) {
		CompoundTag nbt = new CompoundTag();
		this.saveAdditional(nbt, lookupProvider);
		return nbt;
	}

	@Override
	public CompoundTag getPersistentData() {
		CompoundTag nbt = new CompoundTag();
		this.saveAdditional(nbt, level != null ? level.registryAccess() : VanillaRegistries.createLookup());
		return nbt;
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
		synchronized (this) {
			this.playerProfile = profile;
		}

		this.updateOwnerProfile();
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
				GameProfile newProfile = new GameProfile(Util.NIL_UUID, stackName);
				this.setPlayerProfile(new ResolvableProfile(newProfile));
			}
		} else {
			this.setPlayerProfile(new ResolvableProfile(new GameProfile(Util.NIL_UUID, "steve")));
		}
	}

	private void updateOwnerProfile() {
		if (this.playerProfile != null && !this.playerProfile.isResolved()) {
			SkinUtil.resolve(this.playerProfile).thenAcceptAsync(profile -> {
				this.playerProfile = profile;
				this.setChanged();
			}, SkinUtil.CHECKED_MAIN_THREAD_EXECUTOR);
		} else {
			this.setChanged();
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
