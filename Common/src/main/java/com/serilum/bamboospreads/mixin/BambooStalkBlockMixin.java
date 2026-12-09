package com.serilum.bamboospreads.mixin;

import com.serilum.bamboospreads.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BambooStalkBlock.class, priority = 1001)
public class BambooStalkBlockMixin {
	@Inject(method = "growBamboo", at = @At(value = "TAIL"))
	private void growBamboo(BlockState state, Level level, BlockPos pos, RandomSource random, int height, CallbackInfo ci) {
		Util.spreadBamboo(level, pos, random);
	}
}
