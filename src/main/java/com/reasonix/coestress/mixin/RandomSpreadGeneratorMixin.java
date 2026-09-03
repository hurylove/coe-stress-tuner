package com.reasonix.coestress.mixin;

import java.util.function.Predicate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ChunkPos;

import com.mojang.datafixers.util.Pair;

import com.reasonix.coestress.TunerConfig;
import com.tom.createores.OreData;
import com.tom.createores.OreDataAttachment;
import com.tom.createores.recipe.VeinRecipe;
import com.tom.createores.util.RandomSpreadGenerator;

/**
 * In GUARANTEED_3X3 / NO_EMPTY_CHUNKS density modes all vein placements are
 * clamped to tiny spacing values.  The candidate position inside each grid
 * cell becomes deterministic and every vein's candidate grid collapses onto
 * the same lattice, so the placement-based locate() (used by /coe locate and
 * the vein finder's long-range scan) can only ever report the first recipe in
 * the sorted order (coal in the Overworld, glowstone in the Nether).
 * <p>
 * While {@link TunerConfig.Density#useFallback()} is active, both locate()
 * overloads are redirected to scan the actual chunk data assignments instead
 * of the collapsed placement grid.
 */
@Mixin(RandomSpreadGenerator.class)
public abstract class RandomSpreadGeneratorMixin {

	@Inject(method = "locate(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/core/BlockPos;Lnet/minecraft/server/level/ServerLevel;I)Lnet/minecraft/core/BlockPos;",
			at = @At("HEAD"), cancellable = true, require = 1)
	private void coeStressTuner$locateById(ResourceLocation id, BlockPos pPos, ServerLevel level, int radius,
			CallbackInfoReturnable<BlockPos> cir) {
		if (!TunerConfig.density().useFallback()) {
			return;
		}
		ChunkPos center = new ChunkPos(pPos);
		Pair<ChunkPos, RecipeHolder<VeinRecipe>> found = coeStressTuner$scan(level, center, radius, r -> id.equals(r.id()), pPos);
		cir.setReturnValue(found == null ? null : found.getFirst().getMiddleBlockPosition(0));
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Inject(method = "locate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/server/level/ServerLevel;ILjava/util/function/Predicate;)Lcom/mojang/datafixers/util/Pair;",
			at = @At("HEAD"), cancellable = true, require = 1)
	private void coeStressTuner$locateByFilter(BlockPos pPos, ServerLevel level, int radius,
			Predicate<RecipeHolder<VeinRecipe>> filter,
			CallbackInfoReturnable<Pair<BlockPos, RecipeHolder<VeinRecipe>>> cir) {
		if (!TunerConfig.density().useFallback()) {
			return;
		}
		ChunkPos center = new ChunkPos(pPos);
		Pair<ChunkPos, RecipeHolder<VeinRecipe>> found = coeStressTuner$scan(level, center, radius, filter, pPos);
		cir.setReturnValue(found == null ? null : Pair.of(found.getFirst().getMiddleBlockPosition(0), found.getSecond()));
	}

	/**
	 * Ring-scans loaded chunks around the center and returns the match closest
	 * to the source position, mirroring the original ring-order behaviour.
	 * Unloaded chunks are skipped: in fallback modes veins are densely
	 * assigned, so the nearest match is always found within a few chunks.
	 */
	private static Pair<ChunkPos, RecipeHolder<VeinRecipe>> coeStressTuner$scan(ServerLevel level, ChunkPos center, int radius,
			Predicate<RecipeHolder<VeinRecipe>> matcher, BlockPos from) {
		for (int k = 0; k <= radius; k++) {
			ChunkPos bestPos = null;
			RecipeHolder<VeinRecipe> bestRecipe = null;
			float bestDist = Float.MAX_VALUE;
			for (int dz = -k; dz <= k; dz++) {
				boolean edgeZ = dz == -k || dz == k;
				for (int dx = -k; dx <= k; dx++) {
					if (!edgeZ && dx != -k && dx != k) {
						continue;
					}
					ChunkPos cp = new ChunkPos(center.x + dx, center.z + dz);
					if (!level.hasChunk(cp.x, cp.z)) {
						continue;
					}
					OreData data = OreDataAttachment.getData(level.getChunk(cp.x, cp.z));
					RecipeHolder<VeinRecipe> r = data.getRecipe(level.getRecipeManager());
					if (r == null || !matcher.test(r)) {
						continue;
					}
					BlockPos mid = cp.getMiddleBlockPosition(0);
					float d = RandomSpreadGenerator.distance2d(mid, from);
					if (bestPos == null || d < bestDist) {
						bestPos = cp;
						bestRecipe = r;
						bestDist = d;
					}
				}
			}
			if (bestPos != null) {
				return Pair.of(bestPos, bestRecipe);
			}
		}
		return null;
	}
}