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

package me.fallenbreath.quadragen.runtime;

import me.fallenbreath.quadragen.core.Quadrant;
import me.fallenbreath.quadragen.network.ClientSyncState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

//#if MC < 26.4
import net.minecraft.client.multiplayer.ClientLevel;
//#endif

/**
 * Position-aware queries for the client-side vanilla assumptions represented by
 * {@link net.minecraft.client.multiplayer.ClientLevel.ClientLevelData}.
 */
public final class ClientSyncQuery
{
	private ClientSyncQuery()
	{
	}

	//#if MC < 26.4
	/**
	 * Mirrors {@link net.minecraft.client.multiplayer.ClientLevel.ClientLevelData#getHorizonHeight(net.minecraft.world.level.LevelHeightAccessor)}
	 * while selecting the generator type from the queried position.
	 */
	public static double getHorizonHeight(ClientLevel level, double original, double x, double z)
	{
		ClientSyncState.State state = ClientSyncState.getState();
		if (!state.isActive())
		{
			return original;
		}
		//#if MC >= 1.17.1
		return isFlat(state, x, z) ? level.getMinY() : 63.0D;
		//#else
		//$$ return isFlat(state, x, z) ? 0.0D : 63.0D;
		//#endif
	}
	//#endif

	/**
	 * Mirrors {@link net.minecraft.client.multiplayer.ClientLevel.ClientLevelData#voidDarknessOnsetRange()} for one position.
	 */
	public static float getVoidDarknessOnsetRange(float original, double x, double z)
	{
		ClientSyncState.State state = ClientSyncState.getState();
		if (!state.isActive())
		{
			return original;
		}

		// Vanilla 1.21.8+: {@link net.minecraft.client.multiplayer.ClientLevel.ClientLevelData#voidDarknessOnsetRange()}
		// returns 1.0F for Flat and 32.0F for Noise.
		return isFlat(state, x, z) ? 1.0F : 32.0F;
	}

	//#if MC < 1.16.5
	/** Selects the vanilla Flat/Noise clear-color scale for one position; vanilla source: {@link net.minecraft.world.level.dimension.Dimension#getClearColorScale()}. */
	//#elseif MC < 1.21.8
	/** Selects the vanilla Flat/Noise clear-color scale for one position; vanilla source: {@link net.minecraft.client.multiplayer.ClientLevel.ClientLevelData#getClearColorScale()}. */
	//#else
	/** Selects the vanilla Flat/Noise clear-color scale for one position; corresponding vanilla source: {@link net.minecraft.client.multiplayer.ClientLevel.ClientLevelData#voidDarknessOnsetRange()}. */
	//#endif
	//#if MC >= 1.16.5
	public static float getClearColorScale(float original, double x, double z)
	//#else
	//$$ public static double getClearColorScale(double original, double x, double z)
	//#endif
	{
		ClientSyncState.State state = ClientSyncState.getState();
		if (!state.isActive())
		{
			return original;
		}
		//#if MC >= 1.16.5
		// Vanilla 1.16.5-1.21.5: {@link net.minecraft.client.multiplayer.ClientLevel.ClientLevelData#getClearColorScale()}
		// returns 1.0 for Flat and 0.03125 (1/32) for Noise.
		return isFlat(state, x, z) ? 1.0F : 0.03125F;
		//#else
		//$$ // Vanilla 1.14.4-1.15.2: {@link net.minecraft.world.level.dimension.Dimension#getClearColorScale()}
		//$$ // returns 1.0D for Flat and 0.03125D (1/32) for Noise.
		//$$ return isFlat(state, x, z) ? 1.0D : 0.03125D;
		//#endif
	}

	/**
	 * Selects the Flat sea level for a client precipitation query. Noise and inactive states retain the vanilla value.
	 */
	public static int getSeaLevelAt(BlockPos pos, int original)
	{
		ClientSyncState.State state = ClientSyncState.getState();
		if (!state.isActive())
		{
			return original;
		}

		Quadrant quadrant = Quadrant.fromCoordinates(pos.getX(), pos.getZ());
		if (!state.isFlat(quadrant))
		{
			return original;
		}
		return state.getSeaLevel(quadrant);
	}

	private static boolean isFlat(ClientSyncState.State state, double x, double z)
	{
		return state.isFlat(Quadrant.fromCoordinates(Mth.floor(x), Mth.floor(z)));
	}
}
