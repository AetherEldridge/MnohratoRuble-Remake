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

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import studio.mnohrato.minecraftgroovyconfig.cfgio.Action;
import studio.mnohrato.mnohratoruble.MnohratoRuble;
import studio.mnohrato.mnohratoruble.config.MRGroovyConfig;
import studio.mnohrato.mnohratoruble.config.MRJSONConfig;
import studio.mnohrato.mnohratoruble.config.MRTOMLConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Owns the server-side market state: keeps the saved prices in sync with entries.json and advances
 * every price once per configured interval using the Groovy price model.
 */
public final class MarketManager
{
	private static final String DATA_NAME = "mnohratoruble_market";
	
	private static final Random RANDOM = new Random( );
	
	private static MinecraftServer server;
	private static MarketData data;
	
	private MarketManager( )
	{
	}
	
	public static void start( @NotNull MinecraftServer server )
	{
		MarketManager.server = server;
		MRJSONConfig.reload( );
		MRGroovyConfig.reload( );
		
		data = server.overworld( ).getDataStorage( ).computeIfAbsent( MarketData::load, MarketData::new, DATA_NAME );
		
		boolean changed = false;
		long now = server.overworld( ).getGameTime( );
		for( MRJSONConfig.TradeEntry entry : MRJSONConfig.getEntries( ).values( ) )
		{
			if( !data.hasPrice( entry.id( ) ) )
			{
				data.setPrice( entry.id( ), entry.basePrice( ) );
				changed = true;
			}
		}
		if( data.getLastUpdateGameTime( ) < 0L )
		{
			data.setLastUpdateGameTime( now );
			changed = true;
		}
		if( changed ) data.setDirty( );
	}
	
	public static void stop( )
	{
		data = null;
		server = null;
	}
	
	public static void tick( )
	{
		if( server == null || data == null ) return;
		
		long now = server.overworld( ).getGameTime( );
		long lastUpdate = data.getLastUpdateGameTime( );
		long interval = MRTOMLConfig.getUpdateIntervalTicks( );
		
		if( lastUpdate < 0L )
		{
			data.setLastUpdateGameTime( now );
			data.setDirty( );
			return;
		}
		if( now - lastUpdate < interval ) return;
		
		double deltaTime = Math.max( 1.0D, ( double )( now - lastUpdate ) / interval );
		updatePrices( deltaTime );
		data.setLastUpdateGameTime( now );
		data.setDirty( );
	}
	
	private static void updatePrices( double deltaTime )
	{
		Action priceModel = MRGroovyConfig.getPriceModel( );
		double variance = MRTOMLConfig.getRelativeVariance( );
		double meanReversion = MRTOMLConfig.getMeanReversion( );
		double minimumPrice = MRTOMLConfig.getMinimumPrice( );
		
		for( MRJSONConfig.TradeEntry entry : MRJSONConfig.getEntries( ).values( ) )
		{
			double currentPrice = getPrice( entry.id( ) );
			double nextPrice = currentPrice;
			
			if( priceModel != null )
			{
				PriceUpdateContext context = new PriceUpdateContext(
					entry.id( ),
					currentPrice,
					entry.basePrice( ),
					variance,
					meanReversion,
					deltaTime,
					minimumPrice,
					RANDOM
				);
				
				try
				{
					Object result = priceModel.call( context );
					if( result instanceof Number number && Double.isFinite( number.doubleValue( ) ) )
					{
						nextPrice = number.doubleValue( );
					}
					else
					{
						MnohratoRuble.LOGGER.warn( "The price model returned an invalid value for '{}': {}", entry.id( ), result );
					}
				}
				catch( RuntimeException ex )
				{
					MnohratoRuble.LOGGER.error( "Failed to update the price of '{}'", entry.id( ), ex );
				}
			}
			
			data.setPrice( entry.id( ), Math.max( minimumPrice, nextPrice ) );
		}
	}
	
	/**
	 * The current price as a double. It falls back to the base price when no saved price exists yet,
	 * which also makes this safe to call before the market data was loaded.
	 */
	public static double getPrice( String id )
	{
		MRJSONConfig.TradeEntry entry = MRJSONConfig.getEntry( id );
		double basePrice = entry == null ? 0.0D : entry.basePrice( );
		
		MarketData current = data;
		if( current != null && current.hasPrice( id ) ) return current.getPrice( id, basePrice );
		return basePrice;
	}
	
	/**
	 * The price actually charged for one item: the stored double rounded down.
	 *
	 * @return the floored price, or -1 when it is too large to trade safely
	 */
	public static long getTradePrice( String id )
	{
		double price = getPrice( id );
		if( !Double.isFinite( price ) || price <= 0.0D ) return 0L;
		
		double floored = Math.floor( price );
		if( floored >= ( double )( Long.MAX_VALUE / TradeService.MAX_TRADE_AMOUNT ) ) return -1L;
		return ( long )floored;
	}
	
	public static int getTradePriceInt( String id )
	{
		double price = getPrice( id );
		if( !Double.isFinite( price ) || price <= 0.0D ) return 0;
		
		double floored = Math.floor( price );
		return floored >= Integer.MAX_VALUE ? Integer.MAX_VALUE : ( int )floored;
	}
	
	@NotNull
	public static List< TradeOffer > getOffers( )
	{
		List< TradeOffer > offers = new ArrayList<>( );
		for( MRJSONConfig.TradeEntry entry : MRJSONConfig.getEntries( ).values( ) )
		{
			ItemStack stack = entry.createStack( );
			if( stack.isEmpty( ) ) continue;
			
			stack.setCount( 1 );
			offers.add( new TradeOffer( entry.id( ), stack, entry.basePrice( ), entry.canBuy( ), entry.canSell( ) ) );
		}
		return offers;
	}
	
	@Nullable
	public static MRJSONConfig.TradeEntry getEntry( String id )
	{
		return MRJSONConfig.getEntry( id );
	}
}
