package com.serilum.bamboospreads.util;

import com.serilum.bamboospreads.config.ConfigHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Util {
	public static void spreadBamboo(Level level, BlockPos stalkPos, RandomSource random) {
		if (level.isClientSide()) {
			return;
		}

		if (random.nextDouble() >= ConfigHandler.newShootOnGrowthChance) {
			return;
		}

		BlockPos basePos = getBambooBasePos(level, stalkPos);

		BlockPos shootPos;
		if (random.nextDouble() < ConfigHandler.runningShootChance) {
			shootPos = getRunningShootPos(level, basePos, random);
		}
		else {
			shootPos = getClumpingShootPos(level, basePos, random);
		}

		if (shootPos == null) {
			return;
		}

		level.setBlockAndUpdate(shootPos, Blocks.BAMBOO_SAPLING.defaultBlockState());
	}

	public static BlockPos getBambooBasePos(Level level, BlockPos stalkPos) {
		BlockPos basePos = stalkPos;

		while (level.getBlockState(basePos.below()).is(Blocks.BAMBOO)) {
			basePos = basePos.below();
		}

		return basePos;
	}

	public static BlockPos getClumpingShootPos(Level level, BlockPos basePos, RandomSource random) {
		Set<BlockPos> bambooColumns = getBambooColumnsAround(level, basePos, 5);
		List<BlockPos> shootPositions = new ArrayList<>();

		for (BlockPos columnPos : BlockPos.betweenClosed(basePos.offset(-1, 0, -1), basePos.offset(1, 0, 1))) {
			BlockPos surfacePos = getSurfacePosNear(level, columnPos.immutable());
			if (surfacePos != null && canShootGrowAt(level, bambooColumns, surfacePos)) {
				shootPositions.add(surfacePos);
			}
		}

		if (shootPositions.isEmpty()) {
			return null;
		}

		return shootPositions.get(random.nextInt(shootPositions.size()));
	}

	public static BlockPos getRunningShootPos(Level level, BlockPos basePos, RandomSource random) {
		Direction runnerDirection = Direction.from2DDataValue(random.nextInt(4));
		int runnerDistance = 2 + random.nextInt(ConfigHandler.maximumRunnerDistance - 1);
		BlockPos runnerPos = basePos;

		for (int step = 0; step < runnerDistance; step++) {
			BlockPos nextPos = getSurfacePosNear(level, runnerPos.relative(runnerDirection));
			if (nextPos == null) {
				break;
			}

			runnerPos = nextPos;
		}

		if (runnerPos.equals(basePos)) {
			return null;
		}

		Set<BlockPos> bambooColumns = getBambooColumnsAround(level, runnerPos, 4);
		if (!canShootGrowAt(level, bambooColumns, runnerPos)) {
			return null;
		}

		return runnerPos;
	}

	public static boolean canShootGrowAt(Level level, Set<BlockPos> bambooColumns, BlockPos shootPos) {
		if (!isFreeForShoot(level.getBlockState(shootPos))) {
			return false;
		}

		return !wouldOvercrowdGrove(bambooColumns, shootPos);
	}

	public static boolean wouldOvercrowdGrove(Set<BlockPos> bambooColumns, BlockPos shootPos) {
		if (ConfigHandler.maximumBambooNearby == 0) {
			return false;
		}

		Set<BlockPos> columnsWithShoot = new HashSet<>(bambooColumns);
		columnsWithShoot.add(shootPos.atY(0));

		for (BlockPos areaCenterPos : BlockPos.betweenClosed(shootPos.offset(-2, 0, -2), shootPos.offset(2, 0, 2))) {
			if (countColumnsAround(columnsWithShoot, areaCenterPos) > ConfigHandler.maximumBambooNearby) {
				return true;
			}
		}

		return false;
	}

	public static int countColumnsAround(Set<BlockPos> columns, BlockPos centerPos) {
		int count = 0;

		for (BlockPos columnPos : BlockPos.betweenClosed(centerPos.offset(-2, 0, -2), centerPos.offset(2, 0, 2))) {
			if (columns.contains(columnPos.atY(0))) {
				count++;
			}
		}

		return count;
	}

	public static Set<BlockPos> getBambooColumnsAround(Level level, BlockPos centerPos, int radius) {
		Set<BlockPos> bambooColumns = new HashSet<>();

		for (BlockPos columnPos : BlockPos.betweenClosed(centerPos.offset(-radius, 0, -radius), centerPos.offset(radius, 0, radius))) {
			if (hasBambooInColumn(level, columnPos.immutable())) {
				bambooColumns.add(columnPos.atY(0));
			}
		}

		return bambooColumns;
	}

	public static boolean hasBambooInColumn(Level level, BlockPos columnPos) {
		for (int heightOffset = -2; heightOffset <= 2; heightOffset++) {
			if (isBamboo(level.getBlockState(columnPos.offset(0, heightOffset, 0)))) {
				return true;
			}
		}

		return false;
	}

	public static BlockPos getSurfacePosNear(Level level, BlockPos pos) {
		for (BlockPos surfacePos : List.of(pos, pos.above(), pos.below())) {
			if (isGroundSurface(level, surfacePos)) {
				return surfacePos;
			}
		}

		return null;
	}

	public static boolean isGroundSurface(Level level, BlockPos pos) {
		if (!isSoil(level, pos.below())) {
			return false;
		}

		BlockState state = level.getBlockState(pos);
		return isBamboo(state) || isFreeForShoot(state);
	}

	public static boolean isSoil(Level level, BlockPos pos) {
		if (isBamboo(level.getBlockState(pos))) {
			return false;
		}

		return Blocks.BAMBOO_SAPLING.defaultBlockState().canSurvive(level, pos.above());
	}

	public static boolean isFreeForShoot(BlockState state) {
		if (isBamboo(state)) {
			return false;
		}

		return state.canBeReplaced() && state.getFluidState().isEmpty();
	}

	public static boolean isBamboo(BlockState state) {
		return state.is(Blocks.BAMBOO) || state.is(Blocks.BAMBOO_SAPLING);
	}
}
