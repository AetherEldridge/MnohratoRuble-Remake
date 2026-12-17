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

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Prices stored in the world save. Every price is written as a double; the floor applied to actual
 * transactions is deliberately not persisted so that the fractional part is kept for later updates.
 */
public class MarketData extends SavedData
{
	private final Map< String, Double > prices = new LinkedHashMap<>( );
	private long lastUpdateGameTime = -1L;
	
	@NotNull
	public static MarketData load( @NotNull CompoundTag tag )
	{
		MarketData data = new MarketData( );
		
		if( tag.contains( "prices", Tag.TAG_COMPOUND ) )
		{
			CompoundTag pricesTag = tag.getCompound( "prices" );
			for( String id : pricesTag.getAllKeys( ) ) data.prices.put( id, pricesTag.getDouble( id ) );
		}
		if( tag.contains( "lastUpdateGameTime", Tag.TAG_LONG ) ) data.lastUpdateGameTime = tag.getLong( "lastUpdateGameTime" );
		
		return data;
	}
	
	@NotNull
	@Override
	public CompoundTag save( @NotNull CompoundTag tag )
	{
		CompoundTag pricesTag = new CompoundTag( );
		prices.forEach( pricesTag::putDouble );
		tag.put( "prices", pricesTag );
		tag.putLong( "lastUpdateGameTime", lastUpdateGameTime );
		return tag;
	}
	
	public boolean hasPrice( String id )
	{
		return prices.containsKey( id );
	}
	
	public double getPrice( String id, double fallback )
	{
		Double price = prices.get( id );
		return price != null && Double.isFinite( price ) ? price : fallback;
	}
	
	public void setPrice( String id, double price )
	{
		prices.put( id, price );
	}
	
	public void removePrice( String id )
	{
		prices.remove( id );
	}
	
	public Set< String > getIds( )
	{
		return prices.keySet( );
	}
	
	public long getLastUpdateGameTime( )
	{
		return lastUpdateGameTime;
	}
	
	public void setLastUpdateGameTime( long lastUpdateGameTime )
	{
		this.lastUpdateGameTime = lastUpdateGameTime;
	}
}
