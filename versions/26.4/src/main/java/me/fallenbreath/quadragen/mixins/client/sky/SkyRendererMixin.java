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

package me.fallenbreath.quadragen.mixins.client.sky;

import me.fallenbreath.quadragen.utils.compat.DummyClass;
import org.spongepowered.asm.mixin.Mixin;

/**
 * mc >= 26.4: subproject 26.4  <--------
 * mc <  26.4: subproject 26.2 (main project)
 * <p>
 * SkyRenderer.isBelowMinY uses the dimension minimum Y for both flat and noise terrain.
 */
@Mixin(DummyClass.class)
public abstract class SkyRendererMixin
{
}
