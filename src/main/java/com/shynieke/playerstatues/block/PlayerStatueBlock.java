package com.shynieke.playerstatues.block;

import com.shynieke.playerstatues.PlayerStatuesMod;
import com.shynieke.playerstatues.blockentity.PlayerBlockEntity;
import com.shynieke.playerstatues.entity.PlayerStatue;
import com.shynieke.playerstatues.item.PlayerStatueSpawnItem;
import com.shynieke.playerstatues.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PostSpawnProcessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayerStatueBlock extends AbstractBaseBlock {

	private static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 16.0D, 12.0D);

	public PlayerStatueBlock(Properties builder) {
		super(builder.sound(SoundType.STONE));
		this.registerDefaultState(this.defaultBlockState()
				.setValue(FACING, Direction.NORTH)
				.setValue(WATERLOGGED, Boolean.FALSE));
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new PlayerBlockEntity(pos, state);
	}

	private PlayerBlockEntity getBE(Level level, BlockPos pos) {
		return (PlayerBlockEntity) level.getBlockEntity(pos);
	}

	@NotNull
	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Override
	public void playerDestroy(@NotNull Level level, @NotNull Player player, @NotNull BlockPos pos,
	                          @NotNull BlockState state, BlockEntity be, @NotNull ItemStack stack) {
		if (be instanceof PlayerBlockEntity playerBlockEntity && ((Nameable) be).hasCustomName()) {
			player.causeFoodExhaustion(0.005F);

			if (level.isClientSide())
				return;

			if (this == Blocks.AIR)
				return;

			ItemStack itemstack = new ItemStack(this);
			itemstack.set(DataComponents.CUSTOM_NAME, ((Nameable) playerBlockEntity).getName());

			playerBlockEntity.saveToItem(itemstack, level.registryAccess());

			popResource(level, pos, itemstack);
		} else {
			super.playerDestroy(level, player, pos, state, null, stack);
		}
	}

	@NotNull
	@Override
	public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, Player player) {
		ItemStack stack = super.getCloneItemStack(level, pos, state, includeData, player);
		if (level.getBlockEntity(pos) instanceof PlayerBlockEntity playerBlockEntity) {
			playerBlockEntity.saveToItem(stack, level.registryAccess());
		}
		return stack;
	}

	@Override
	public boolean shouldCheckWeakPower(BlockState state, SignalGetter level, BlockPos pos, Direction side) {
		return false;
	}

	@NotNull
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player playerIn, InteractionHand hand, BlockHitResult result) {
		ResolvableProfile tileProfile = getBE(level, pos).getPlayerProfile();
		PlayerBlockEntity playerBlockEntity = getBE(level, pos);
		if (!level.isClientSide() && playerBlockEntity != null && tileProfile != null) {
			if (playerIn.isShiftKeyDown()) {
				return InteractionResult.SUCCESS;
			} else {
				if (stack.is(PlayerStatuesMod.UPGRADE_ITEM)) {
					if (level instanceof ServerLevel serverLevel) {
						PostSpawnProcessor<PlayerStatue> spawnProcessor = EntityType.appendCustomEntityStackConfig((statue) -> {
						}, serverLevel, stack, playerIn);
						PlayerStatue playerStatueEntity = ModEntities.PLAYER_STATUE_ENTITY.get().create(serverLevel, spawnProcessor, pos, EntitySpawnReason.SPAWN_ITEM_USE, true, true);
						if (playerStatueEntity == null) {
							return InteractionResult.FAIL;
						}

						serverLevel.addFreshEntityWithPassengers(playerStatueEntity);
						float f = (float) Mth.floor((Mth.wrapDegrees(playerIn.getYRot() - 180.0F) + 22.5F) / 45.0F) * 45.0F;
						playerStatueEntity.setResolvableProfile(playerBlockEntity.getPlayerProfile());
						playerStatueEntity.snapTo(playerStatueEntity.getX(), playerStatueEntity.getY(), playerStatueEntity.getZ(), f, 0.0F);
						PlayerStatueSpawnItem.applyRandomRotations(playerStatueEntity, level.getRandom());
						level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
						level.addFreshEntity(playerStatueEntity);
						level.playSound((Player) null, playerStatueEntity.getX(), playerStatueEntity.getY(), playerStatueEntity.getZ(), SoundEvents.ARMOR_STAND_PLACE, SoundSource.BLOCKS, 0.75F, 0.8F);

						if (!playerIn.getAbilities().instabuild) {
							ItemStack usedItem = stack.split(1);
							playerStatueEntity.setUsedUpgradeStack(usedItem);
						}
					}
				}
			}
		}
		return InteractionResult.PASS;
	}

	@NotNull
	@Override
	public BlockState rotate(BlockState state, Rotation rot) {
		return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
	}

	@NotNull
	@Override
	public BlockState mirror(BlockState state, Mirror mirrorIn) {
		return state.rotate(mirrorIn.getRotation(state.getValue(FACING)));
	}

	@NotNull
	@Override
	public VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos,
	                           @NotNull CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected VoxelShape getOcclusionShape(BlockState state) {
		return Shapes.empty();
	}

	@Override
	protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
		return false;
	}
}