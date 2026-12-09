/*
 * This file is part of the Quadra Gen project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026  Fallen_Breath and contributors
 *
 * Quadra Gen is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Quadra Gen is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Quadra Gen.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.fallenbreath.quadragen.mixins.worldgen.biome;

import me.fallenbreath.quadragen.core.FlatGenerationPlan;
import me.fallenbreath.quadragen.core.QuadrantPlan;
import me.fallenbreath.quadragen.runtime.LevelContext;
import me.fallenbreath.quadragen.runtime.access.ServerLevelContextAccess;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

//#if MC >= 26.4
//$$ import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
//$$ import net.minecraft.world.level.biome.NoiseBiomeResolver;
//#else
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#endif

//#if MC >= 1.18.2 && MC < 26.4
import net.minecraft.core.Holder;
//#endif

/**
 * mc >= 1.15.2: subproject 26.2 (main project)
 * mc <  1.15.2: subproject 1.14.4
 * <p>
 * Apply the quadrant at the noise sample chosen by BiomeManager. Since 26.4, ServerLevel.getUncachedBiome
 * receives block coordinates before that selection, so wrap only its noise biome resolver.
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevel_UncachedBiomeMixin
{
	//#if MC >= 26.4
	//$$ @ModifyExpressionValue(
	//$$ 		method = "<init>",
	//$$ 		at = @At(
	//$$ 				value = "INVOKE",
	//$$ 				target = "Lnet/minecraft/world/level/biome/BiomeSource;createUncachedResolver(Lnet/minecraft/world/level/levelgen/RandomState;)Lnet/minecraft/world/level/biome/NoiseBiomeResolver;"
	//$$ 		)
	//$$ )
	//$$ private NoiseBiomeResolver useQuadrantBiome(NoiseBiomeResolver original)
	//$$ {
	//$$ 	return (quartX, quartY, quartZ) ->
	//$$ 	{
	//$$ 		// LevelBootstrap installs the context at the end of the ServerLevel constructor.
	//$$ 		FlatGenerationPlan flat = this.getFlatPlan$quadragen(quartX, quartZ);
	//$$ 		return flat != null ? flat.getBiome() : original.getNoiseBiome(quartX, quartY, quartZ);
	//$$ 	};
	//$$ }
	//#else
	@Inject(method = "getUncachedNoiseBiome", at = @At("HEAD"), cancellable = true)
	private void useQuadrantBiome(int quartX, int quartY, int quartZ,
			//#if MC >= 1.18.2
			CallbackInfoReturnable<Holder<Biome>> cir
			//#else
			//$$ CallbackInfoReturnable<Biome> cir
			//#endif
	)
	{
		FlatGenerationPlan flat = this.getFlatPlan$quadragen(quartX, quartZ);
		if (flat != null)
		{
			cir.setReturnValue(flat.getBiome());
		}
	}
	//#endif

	@Unique
	private FlatGenerationPlan getFlatPlan$quadragen(int quartX, int quartZ)
	{
		LevelContext context = ((ServerLevelContextAccess)this).getLevelContext$quadragen();
		if (context == null)
		{
			return null;
		}
		QuadrantPlan plan = context.getPlanAt(quartX << 2, quartZ << 2);
		return plan.isFlat() ? plan.getFlat() : null;
	}
}
