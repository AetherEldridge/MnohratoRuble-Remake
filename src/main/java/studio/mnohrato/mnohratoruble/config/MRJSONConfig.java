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

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import studio.mnohrato.mnohratoruble.MnohratoRuble;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The trade table. Unlike the TOML config it contains the list of goods the player may trade,
 * so it is kept as JSON.
 */
public class MRJSONConfig
{
	public static final Path PATH = FMLPaths.CONFIGDIR.get( ).resolve( MnohratoRuble.MOD_ID ).resolve( "entries.json" );
	
	private static final Gson GSON = new GsonBuilder( ).setPrettyPrinting( ).disableHtmlEscaping( ).create( );
	
	private static volatile Map< String, TradeEntry > entries = Map.of( );
	
	static
	{
		reload( );
	}
	
	public static synchronized void reload( )
	{
		try
		{
			Path parent = PATH.getParent( );
			if( parent != null ) Files.createDirectories( parent );
			if( Files.notExists( PATH ) ) Files.writeString( PATH, GSON.toJson( createDefault( ) ), StandardCharsets.UTF_8 );
			
			String json = Files.readString( PATH, StandardCharsets.UTF_8 );
			FileConfig fileConfig = GSON.fromJson( json, FileConfig.class );
			
			Map< String, TradeEntry > loaded = new LinkedHashMap<>( );
			if( fileConfig != null && fileConfig.trades != null )
			{
				for( Map.Entry< String, EntryConfig > entry : fileConfig.trades.entrySet( ) )
				{
					String id = entry.getKey( );
					EntryConfig value = entry.getValue( );
					
					if( value == null || value.item == null || value.item.isBlank( ) )
					{
						MnohratoRuble.LOGGER.warn( "Skipping trade entry '{}': the item field is missing", id );
						continue;
					}
					
					if( ResourceLocation.tryParse( value.item ) == null )
					{
						MnohratoRuble.LOGGER.warn( "Skipping trade entry '{}': '{}' is not a valid item id", id, value.item );
						continue;
					}
					
					double basePrice = value.basePrice != null ? value.basePrice : 0.0D;
					if( !Double.isFinite( basePrice ) || basePrice < 0.0D )
					{
						MnohratoRuble.LOGGER.warn( "Skipping trade entry '{}': basePrice must be a finite non-negative number", id );
						continue;
					}
					
					boolean canBuy = value.canBuy == null || value.canBuy;
					boolean canSell = value.canSell == null || value.canSell;
					
					loaded.put( id, new TradeEntry( id, value.item, value.nbt, basePrice, canBuy, canSell ) );
				}
			}
			
			entries = Collections.unmodifiableMap( loaded );
		}
		catch( IOException | RuntimeException ex )
		{
			MnohratoRuble.LOGGER.error( "Failed to load the trade table from {}", PATH, ex );
		}
	}
	
	/**
	 * Writes the current in-memory table back to entries.json.
	 *
	 * @return true when the file was written successfully
	 */
	public static synchronized boolean save( )
	{
		try
		{
			Path parent = PATH.getParent( );
			if( parent != null ) Files.createDirectories( parent );
			
			FileConfig config = new FileConfig( );
			config.trades = new LinkedHashMap<>( );
			for( TradeEntry entry : entries.values( ) )
			{
				config.trades.put( entry.id( ), new EntryConfig( entry.item( ), entry.nbt( ), entry.basePrice( ), entry.canBuy( ), entry.canSell( ) ) );
			}
			
			Files.writeString( PATH, GSON.toJson( config ), StandardCharsets.UTF_8 );
			return true;
		}
		catch( IOException | RuntimeException ex )
		{
			MnohratoRuble.LOGGER.error( "Failed to save the trade table to {}", PATH, ex );
			return false;
		}
	}
	
	/**
	 * Adds or replaces a trade entry and makes the change visible to the market.
	 *
	 * @return the previous entry with the same id, or null when the id was unused
	 */
	@Nullable
	public static synchronized TradeEntry putEntry( @NotNull TradeEntry entry )
	{
		Map< String, TradeEntry > updated = new LinkedHashMap<>( entries );
		TradeEntry previous = updated.put( entry.id( ), entry );
		entries = Collections.unmodifiableMap( updated );
		return previous;
	}
	
	/**
	 * Removes a trade entry.
	 *
	 * @return the removed entry, or null when the id did not exist
	 */
	@Nullable
	public static synchronized TradeEntry removeEntry( String id )
	{
		if( !entries.containsKey( id ) ) return null;
		
		Map< String, TradeEntry > updated = new LinkedHashMap<>( entries );
		TradeEntry removed = updated.remove( id );
		entries = Collections.unmodifiableMap( updated );
		return removed;
	}
	
	public static boolean hasEntry( String id )
	{
		return entries.containsKey( id );
	}
	
	public static Map< String, TradeEntry > getEntries( )
	{
		return entries;
	}
	
	@Nullable
	public static TradeEntry getEntry( String id )
	{
		return entries.get( id );
	}
	
	@NotNull
	private static FileConfig createDefault( )
	{
		FileConfig config = new FileConfig( );
		config.trades = new LinkedHashMap<>( );
		
		config.trades.put( "diamond", new EntryConfig( "minecraft:diamond", null, 100.0D, true, true ) );
		config.trades.put( "emerald", new EntryConfig( "minecraft:emerald", null, 50.0D, true, true ) );
		config.trades.put( "gold_ingot", new EntryConfig( "minecraft:gold_ingot", null, 20.0D, true, true ) );
		config.trades.put( "iron_ingot", new EntryConfig( "minecraft:iron_ingot", null, 10.0D, true, true ) );
		config.trades.put( "netherite_ingot", new EntryConfig( "minecraft:netherite_ingot", null, 1000.0D, true, true ) );
		config.trades.put( "sharpness_book", new EntryConfig(
			"minecraft:enchanted_book",
			"{\"Enchantments\":[{\"id\":\"minecraft:sharpness\",\"lvl\":5s}]}",
			500.0D,
			true,
			true
		) );
		
		return config;
	}
	
	public record TradeEntry(
		String id,
		String item,
		@Nullable String nbt,
		double basePrice,
		boolean canBuy,
		boolean canSell
	)
	{
		@NotNull
		public ItemStack createStack( )
		{
			ResourceLocation location = ResourceLocation.tryParse( item );
			if( location == null ) return ItemStack.EMPTY;
			
			Item itemObject = ForgeRegistries.ITEMS.getValue( location );
			if( itemObject == null ) return ItemStack.EMPTY;
			
			ItemStack stack = new ItemStack( itemObject );
			if( nbt != null && !nbt.isBlank( ) )
			{
				try
				{
					stack.setTag( TagParser.parseTag( nbt ) );
				}
				catch( CommandSyntaxException ex )
				{
					MnohratoRuble.LOGGER.error( "Failed to parse the NBT of trade entry '{}': {}", id, nbt, ex );
					return ItemStack.EMPTY;
				}
			}
			return stack;
		}
	}
	
	private static class FileConfig
	{
		Map< String, EntryConfig > trades;
	}
	
	private static class EntryConfig
	{
		String item;
		String nbt;
		Double basePrice;
		Boolean canBuy;
		Boolean canSell;
		
		EntryConfig( String item, @Nullable String nbt, double basePrice, boolean canBuy, boolean canSell )
		{
			this.item = item;
			this.nbt = nbt;
			this.basePrice = basePrice;
			this.canBuy = canBuy;
			this.canSell = canSell;
		}
	}
}
