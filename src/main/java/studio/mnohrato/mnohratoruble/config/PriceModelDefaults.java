/*
 * Copyright (C) 2026 Aether Eldridge <https://github.com/AetherEldridge>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package studio.mnohrato.mnohratoruble.config;

/**
 * The default contents of functions.cfg.groovy, kept away from the config loader so it can be
 * tested without a Minecraft runtime.
 * <p>
 * The model is a mean-reverting random walk (Ornstein-Uhlenbeck process):
 * <ul>
 *     <li>short-term fluctuation comes from {@code context.variance}, relative to the current price;</li>
 *     <li>the {@code context.meanReversion} term pulls the price back towards {@code context.meanPrice}
 *     (the base price in entries.json), so prices stay stable in the long run;</li>
 *     <li>the result is clamped to {@code context.minimumPrice}.</li>
 * </ul>
 */
public final class PriceModelDefaults
{
	public static final String SOURCE = """
		{ context ->
			double sigma = context.currentPrice * Math.sqrt( context.variance )
			double drift = context.meanReversion * ( context.meanPrice - context.currentPrice ) * context.deltaTime
			double diffusion = sigma * Math.sqrt( context.deltaTime ) * context.random.nextGaussian( )
			return Math.max( context.minimumPrice, context.currentPrice + drift + diffusion )
		}""";
	
	private PriceModelDefaults( )
	{
	}
}
