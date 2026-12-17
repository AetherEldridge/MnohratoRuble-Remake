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

package studio.mnohrato.mnohratoruble.market;

import java.util.Random;

/**
 * The inputs passed to the {@code priceModel} closure in {@code functions.cfg.groovy}. The getters
 * are intentionally simple so the closure can read them as Groovy properties, for example
 * {@code context.currentPrice}.
 */
public class PriceUpdateContext
{
	private final String tradeId;
	private final double currentPrice;
	private final double meanPrice;
	private final double variance;
	private final double meanReversion;
	private final double deltaTime;
	private final double minimumPrice;
	private final Random random;
	
	public PriceUpdateContext(
		String tradeId,
		double currentPrice,
		double meanPrice,
		double variance,
		double meanReversion,
		double deltaTime,
		double minimumPrice,
		Random random
	)
	{
		this.tradeId = tradeId;
		this.currentPrice = currentPrice;
		this.meanPrice = meanPrice;
		this.variance = variance;
		this.meanReversion = meanReversion;
		this.deltaTime = deltaTime;
		this.minimumPrice = minimumPrice;
		this.random = random;
	}
	
	public String getTradeId( )
	{
		return tradeId;
	}
	
	public double getCurrentPrice( )
	{
		return currentPrice;
	}
	
	/** The base price from entries.json. */
	public double getMeanPrice( )
	{
		return meanPrice;
	}
	
	/** Per-update variance, relative to the current price for the default model. */
	public double getVariance( )
	{
		return variance;
	}
	
	/** Fraction of the gap to the mean price that should be closed by one update. */
	public double getMeanReversion( )
	{
		return meanReversion;
	}
	
	/** 1.0 for a normal update; larger when several intervals were skipped. */
	public double getDeltaTime( )
	{
		return deltaTime;
	}
	
	public double getMinimumPrice( )
	{
		return minimumPrice;
	}
	
	public Random getRandom( )
	{
		return random;
	}
}
