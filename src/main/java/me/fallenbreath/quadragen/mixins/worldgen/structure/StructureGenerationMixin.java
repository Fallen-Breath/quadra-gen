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

package me.fallenbreath.quadragen.mixins.worldgen.structure;

import com.llamalad7.mixinextras.sugar.Local;
import me.fallenbreath.quadragen.core.QuadrantPlan;
import me.fallenbreath.quadragen.runtime.LevelContext;
import me.fallenbreath.quadragen.runtime.access.GeneratorContextAccess;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

//#if MC >= 26.4
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//$$ import java.util.concurrent.CompletableFuture;
//#else
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#endif

@Mixin(ChunkGenerator.class)
public abstract class StructureGenerationMixin
{
	@Inject(method = "createStructures", at = @At("HEAD"), cancellable = true)
	private void createStructures(
			//#if MC >= 26.4
			//$$ CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir,
			//#else
			CallbackInfo ci,
			//#endif
			@Local(argsOnly = true) ChunkAccess centerChunk)
	{
		LevelContext context = ((GeneratorContextAccess)this).getLevelContext$quadragen();
		if (context != null
				//#if MC >= 1.18.2
				&& !centerChunk.isUpgrading()
				//#endif
		)
		{
			QuadrantPlan plan = context.getPlanAt(centerChunk.getPos());
			if (plan.isFlat())
			{
				//#if MC >= 26.4
				//$$ cir.setReturnValue(CompletableFuture.completedFuture(centerChunk));
				//#else
				ci.cancel();
				//#endif
			}
		}
	}
}
