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

package studio.mnohrato.mnohratoruble.command;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import studio.mnohrato.mnohratoruble.MnohratoRuble;
import studio.mnohrato.mnohratoruble.config.MRJSONConfig;
import studio.mnohrato.mnohratoruble.market.MarketManager;

import java.util.Locale;

/**
 * In-game administration commands for the trade table and the price state.
 * <p>
 * All trade table changes are written back to {@code entries.json} immediately, so they survive a
 * restart. The TOML and Groovy configs are deliberately left alone: the price model must stay
 * identical for the whole lifetime of a world.
 */
@Mod.EventBusSubscriber(
	modid = MnohratoRuble.MOD_ID
)
public class MRCommand
{
	private static final SuggestionProvider< CommandSourceStack > TRADE_ID_SUGGESTIONS = ( context, builder ) ->
		SharedSuggestionProvider.suggest( MRJSONConfig.getEntries( ).keySet( ), builder );
	
	private static final SuggestionProvider< CommandSourceStack > ITEM_ID_SUGGESTIONS = ( context, builder ) ->
		SharedSuggestionProvider.suggest( ForgeRegistries.ITEMS.getKeys( ).stream( ).map( ResourceLocation::toString ).toList( ), builder );
	
	@SubscribeEvent
	public static void onRegisterCommand( @NotNull RegisterCommandsEvent event )
	{
		LiteralArgumentBuilder< CommandSourceStack > root = Commands.literal( "mnohratoruble" )
			.requires( src -> src.hasPermission( 2 ) );
		
		RequiredArgumentBuilder< CommandSourceStack, String > addNbt = Commands.argument( "nbt", StringArgumentType.greedyString( ) );
		addNbt.executes( context -> addTrade(
			context,
			BoolArgumentType.getBool( context, "canBuy" ),
			BoolArgumentType.getBool( context, "canSell" ),
			StringArgumentType.getString( context, "nbt" )
		) );
		
		RequiredArgumentBuilder< CommandSourceStack, Boolean > addCanSell = Commands.argument( "canSell", BoolArgumentType.bool( ) );
		addCanSell.executes( context -> addTrade(
			context,
			BoolArgumentType.getBool( context, "canBuy" ),
			BoolArgumentType.getBool( context, "canSell" ),
			null
		) );
		addCanSell.then( addNbt );
		
		RequiredArgumentBuilder< CommandSourceStack, Boolean > addCanBuy = Commands.argument( "canBuy", BoolArgumentType.bool( ) );
		addCanBuy.then( addCanSell );
		
		RequiredArgumentBuilder< CommandSourceStack, Double > addPrice = Commands.argument( "basePrice", DoubleArgumentType.doubleArg( 0.0D ) );
		addPrice.executes( context -> addTrade( context, true, true, null ) );
		addPrice.then( addCanBuy );
		
		RequiredArgumentBuilder< CommandSourceStack, ResourceLocation > addItem = Commands.argument( "item", ResourceLocationArgument.id( ) )
			.suggests( ITEM_ID_SUGGESTIONS );
		addItem.then( addPrice );
		
		RequiredArgumentBuilder< CommandSourceStack, String > addId = Commands.argument( "id", StringArgumentType.word( ) );
		addId.then( addItem );
		
		LiteralArgumentBuilder< CommandSourceStack > add = Commands.literal( "add" );
		add.then( addId );
		
		LiteralArgumentBuilder< CommandSourceStack > remove = Commands.literal( "remove" );
		remove.then( Commands.argument( "id", StringArgumentType.word( ) )
			.suggests( TRADE_ID_SUGGESTIONS )
			.executes( MRCommand::removeTrade ) );
		
		LiteralArgumentBuilder< CommandSourceStack > set = Commands.literal( "set" );
		RequiredArgumentBuilder< CommandSourceStack, String > setId = Commands.argument( "id", StringArgumentType.word( ) )
			.suggests( TRADE_ID_SUGGESTIONS );
		
		LiteralArgumentBuilder< CommandSourceStack > setItem = Commands.literal( "item" );
		setItem.then( Commands.argument( "item", ResourceLocationArgument.id( ) )
			.suggests( ITEM_ID_SUGGESTIONS )
			.executes( MRCommand::setItem ) );
		setId.then( setItem );
		
		LiteralArgumentBuilder< CommandSourceStack > setPrice = Commands.literal( "price" );
		setPrice.then( Commands.argument( "basePrice", DoubleArgumentType.doubleArg( 0.0D ) )
			.executes( MRCommand::setBasePrice ) );
		setId.then( setPrice );
		
		LiteralArgumentBuilder< CommandSourceStack > setBuy = Commands.literal( "buy" );
		setBuy.then( Commands.argument( "value", BoolArgumentType.bool( ) )
			.executes( context -> setBuyable( context, true ) ) );
		setId.then( setBuy );
		
		LiteralArgumentBuilder< CommandSourceStack > setSell = Commands.literal( "sell" );
		setSell.then( Commands.argument( "value", BoolArgumentType.bool( ) )
			.executes( context -> setBuyable( context, false ) ) );
		setId.then( setSell );
		
		LiteralArgumentBuilder< CommandSourceStack > setNbt = Commands.literal( "nbt" );
		setNbt.then( Commands.argument( "nbt", StringArgumentType.greedyString( ) )
			.executes( MRCommand::setNbt ) );
		setId.then( setNbt );
		
		LiteralArgumentBuilder< CommandSourceStack > clearNbt = Commands.literal( "clear_nbt" );
		clearNbt.executes( MRCommand::clearNbt );
		setId.then( clearNbt );
		
		set.then( setId );
		
		LiteralArgumentBuilder< CommandSourceStack > list = Commands.literal( "list" );
		list.executes( MRCommand::listTrades );
		list.then( Commands.argument( "id", StringArgumentType.word( ) )
			.suggests( TRADE_ID_SUGGESTIONS )
			.executes( MRCommand::listTrade ) );
		
		LiteralArgumentBuilder< CommandSourceStack > reload = Commands.literal( "reload" );
		reload.executes( MRCommand::reload );
		
		LiteralArgumentBuilder< CommandSourceStack > trade = Commands.literal( "trade" );
		trade.then( add );
		trade.then( remove );
		trade.then( set );
		trade.then( list );
		trade.then( reload );
		
		LiteralArgumentBuilder< CommandSourceStack > prices = Commands.literal( "prices" );
		LiteralArgumentBuilder< CommandSourceStack > reset = Commands.literal( "reset" );
		reset.executes( MRCommand::resetAllPrices );
		reset.then( Commands.argument( "id", StringArgumentType.word( ) )
			.suggests( TRADE_ID_SUGGESTIONS )
			.executes( MRCommand::resetOnePrice ) );
		LiteralArgumentBuilder< CommandSourceStack > update = Commands.literal( "update" );
		update.executes( MRCommand::updatePrices );
		prices.then( reset );
		prices.then( update );
		
		root.then( trade );
		root.then( prices );
		
		event.getDispatcher( ).register( root );
	}
	
	private static int addTrade(
		@NotNull CommandContext< CommandSourceStack > context,
		boolean canBuy,
		boolean canSell,
		@Nullable String rawNbt
	)
	{
		CommandSourceStack source = context.getSource( );
		String id = StringArgumentType.getString( context, "id" );
		
		if( MRJSONConfig.hasEntry( id ) )
		{
			return fail( source, "command.mnohratoruble.trade.already_exists", id );
		}
		
		ResourceLocation itemId = ResourceLocationArgument.getId( context, "item" );
		if( !isValidItem( itemId ) )
		{
			return fail( source, "command.mnohratoruble.trade.invalid_item", itemId.toString( ) );
		}
		
		if( !isValidNbt( rawNbt ) )
		{
			return fail( source, "command.mnohratoruble.trade.invalid_nbt", id );
		}
		
		double basePrice = DoubleArgumentType.getDouble( context, "basePrice" );
		if( !Double.isFinite( basePrice ) || basePrice < 0.0D )
		{
			return fail( source, "command.mnohratoruble.trade.invalid_price", Double.toString( basePrice ) );
		}
		String nbt = normalizeNbt( rawNbt );
		MRJSONConfig.TradeEntry entry = new MRJSONConfig.TradeEntry( id, itemId.toString( ), nbt, basePrice, canBuy, canSell );
		
		MRJSONConfig.putEntry( entry );
		MarketManager.onEntryAdded( entry );
		
		if( !MRJSONConfig.save( ) ) return saveFailed( source );
		
		source.sendSuccess(
			( ) -> Component.translatable(
				"command.mnohratoruble.trade.added",
				id,
				itemId.toString( ),
				formatPrice( basePrice )
			), true
		);
		return 1;
	}
	
	private static int removeTrade( @NotNull CommandContext< CommandSourceStack > context )
	{
		CommandSourceStack source = context.getSource( );
		String id = StringArgumentType.getString( context, "id" );
		
		if( !MRJSONConfig.hasEntry( id ) ) return fail( source, "command.mnohratoruble.trade.not_found", id );
		
		MRJSONConfig.removeEntry( id );
		MarketManager.onEntryRemoved( id );
		
		if( !MRJSONConfig.save( ) ) return saveFailed( source );
		
		source.sendSuccess( ( ) -> Component.translatable( "command.mnohratoruble.trade.removed", id ), true );
		return 1;
	}
	
	private static int setItem( @NotNull CommandContext< CommandSourceStack > context )
	{
		CommandSourceStack source = context.getSource( );
		String id = StringArgumentType.getString( context, "id" );
		MRJSONConfig.TradeEntry existing = MRJSONConfig.getEntry( id );
		if( existing == null ) return fail( source, "command.mnohratoruble.trade.not_found", id );
		
		ResourceLocation itemId = ResourceLocationArgument.getId( context, "item" );
		if( !isValidItem( itemId ) ) return fail( source, "command.mnohratoruble.trade.invalid_item", itemId.toString( ) );
		
		MRJSONConfig.TradeEntry updated = new MRJSONConfig.TradeEntry(
			existing.id( ),
			itemId.toString( ),
			existing.nbt( ),
			existing.basePrice( ),
			existing.canBuy( ),
			existing.canSell( )
		);
		return commitUpdate( source, updated );
	}
	
	private static int setBasePrice( @NotNull CommandContext< CommandSourceStack > context )
	{
		CommandSourceStack source = context.getSource( );
		String id = StringArgumentType.getString( context, "id" );
		MRJSONConfig.TradeEntry existing = MRJSONConfig.getEntry( id );
		if( existing == null ) return fail( source, "command.mnohratoruble.trade.not_found", id );
		
		double basePrice = DoubleArgumentType.getDouble( context, "basePrice" );
		if( !Double.isFinite( basePrice ) || basePrice < 0.0D )
		{
			return fail( source, "command.mnohratoruble.trade.invalid_price", Double.toString( basePrice ) );
		}
		MRJSONConfig.TradeEntry updated = new MRJSONConfig.TradeEntry(
			existing.id( ),
			existing.item( ),
			existing.nbt( ),
			basePrice,
			existing.canBuy( ),
			existing.canSell( )
		);
		
		MRJSONConfig.putEntry( updated );
		MarketManager.onBasePriceChanged( updated );
		
		if( !MRJSONConfig.save( ) ) return saveFailed( source );
		
		source.sendSuccess(
			( ) -> Component.translatable(
				"command.mnohratoruble.trade.price_updated",
				id,
				formatPrice( basePrice )
			), true
		);
		return 1;
	}
	
	private static int setBuyable( @NotNull CommandContext< CommandSourceStack > context, boolean buy )
	{
		CommandSourceStack source = context.getSource( );
		String id = StringArgumentType.getString( context, "id" );
		MRJSONConfig.TradeEntry existing = MRJSONConfig.getEntry( id );
		if( existing == null ) return fail( source, "command.mnohratoruble.trade.not_found", id );
		
		boolean value = BoolArgumentType.getBool( context, "value" );
		MRJSONConfig.TradeEntry updated = new MRJSONConfig.TradeEntry(
			existing.id( ),
			existing.item( ),
			existing.nbt( ),
			existing.basePrice( ),
			buy ? value : existing.canBuy( ),
			buy ? existing.canSell( ) : value
		);
		return commitUpdate( source, updated );
	}
	
	private static int setNbt( @NotNull CommandContext< CommandSourceStack > context )
	{
		CommandSourceStack source = context.getSource( );
		String id = StringArgumentType.getString( context, "id" );
		MRJSONConfig.TradeEntry existing = MRJSONConfig.getEntry( id );
		if( existing == null ) return fail( source, "command.mnohratoruble.trade.not_found", id );
		
		String rawNbt = StringArgumentType.getString( context, "nbt" );
		if( !isValidNbt( rawNbt ) ) return fail( source, "command.mnohratoruble.trade.invalid_nbt", id );
		
		MRJSONConfig.TradeEntry updated = new MRJSONConfig.TradeEntry(
			existing.id( ),
			existing.item( ),
			normalizeNbt( rawNbt ),
			existing.basePrice( ),
			existing.canBuy( ),
			existing.canSell( )
		);
		return commitUpdate( source, updated );
	}
	
	private static int clearNbt( @NotNull CommandContext< CommandSourceStack > context )
	{
		CommandSourceStack source = context.getSource( );
		String id = StringArgumentType.getString( context, "id" );
		MRJSONConfig.TradeEntry existing = MRJSONConfig.getEntry( id );
		if( existing == null ) return fail( source, "command.mnohratoruble.trade.not_found", id );
		if( existing.nbt( ) == null ) return fail( source, "command.mnohratoruble.trade.no_nbt", id );
		
		MRJSONConfig.TradeEntry updated = new MRJSONConfig.TradeEntry(
			existing.id( ),
			existing.item( ),
			null,
			existing.basePrice( ),
			existing.canBuy( ),
			existing.canSell( )
		);
		return commitUpdate( source, updated );
	}
	
	private static int commitUpdate( @NotNull CommandSourceStack source, @NotNull MRJSONConfig.TradeEntry updated )
	{
		MRJSONConfig.putEntry( updated );
		if( !MRJSONConfig.save( ) ) return saveFailed( source );
		
		source.sendSuccess( ( ) -> Component.translatable( "command.mnohratoruble.trade.updated", updated.id( ) ), true );
		return 1;
	}
	
	private static int listTrades( @NotNull CommandContext< CommandSourceStack > context )
	{
		CommandSourceStack source = context.getSource( );
		int count = 0;
		for( MRJSONConfig.TradeEntry entry : MRJSONConfig.getEntries( ).values( ) )
		{
			sendTradeLine( source, entry );
			count++;
		}
		
		if( count == 0 )
		{
			source.sendSuccess( ( ) -> Component.translatable( "command.mnohratoruble.trade.list_empty" ), false );
		}
		return count;
	}
	
	private static int listTrade( @NotNull CommandContext< CommandSourceStack > context )
	{
		CommandSourceStack source = context.getSource( );
		String id = StringArgumentType.getString( context, "id" );
		MRJSONConfig.TradeEntry entry = MRJSONConfig.getEntry( id );
		if( entry == null ) return fail( source, "command.mnohratoruble.trade.not_found", id );
		
		sendTradeLine( source, entry );
		return 1;
	}
	
	private static void sendTradeLine( @NotNull CommandSourceStack source, @NotNull MRJSONConfig.TradeEntry entry )
	{
		String nbt = entry.nbt( ) == null ? "-" : entry.nbt( );
		source.sendSuccess(
			( ) -> Component.translatable(
				"command.mnohratoruble.trade.line",
				entry.id( ),
				entry.item( ),
				formatPrice( entry.basePrice( ) ),
				entry.canBuy( ) ? Component.translatable( "command.mnohratoruble.yes" ) : Component.translatable( "command.mnohratoruble.no" ),
				entry.canSell( ) ? Component.translatable( "command.mnohratoruble.yes" ) : Component.translatable( "command.mnohratoruble.no" ),
				nbt
			), false
		);
	}
	
	private static int reload( @NotNull CommandContext< CommandSourceStack > context )
	{
		CommandSourceStack source = context.getSource( );
		
		MRJSONConfig.reload( );
		MarketManager.syncEntries( );
		
		int count = MRJSONConfig.getEntries( ).size( );
		source.sendSuccess( ( ) -> Component.translatable( "command.mnohratoruble.reload.success", count ), true );
		return count;
	}
	
	private static int resetAllPrices( @NotNull CommandContext< CommandSourceStack > context )
	{
		CommandSourceStack source = context.getSource( );
		int count = MarketManager.resetAllPrices( );
		if( count == 0 )
		{
			return fail( source, "command.mnohratoruble.prices.unavailable" );
		}
		
		source.sendSuccess( ( ) -> Component.translatable( "command.mnohratoruble.prices.reset_all", count ), true );
		return count;
	}
	
	private static int resetOnePrice( @NotNull CommandContext< CommandSourceStack > context )
	{
		CommandSourceStack source = context.getSource( );
		String id = StringArgumentType.getString( context, "id" );
		
		if( !MRJSONConfig.hasEntry( id ) ) return fail( source, "command.mnohratoruble.trade.not_found", id );
		if( !MarketManager.resetPrice( id ) ) return fail( source, "command.mnohratoruble.prices.unavailable" );
		
		source.sendSuccess( ( ) -> Component.translatable( "command.mnohratoruble.prices.reset_one", id ), true );
		return 1;
	}
	
	private static int updatePrices( @NotNull CommandContext< CommandSourceStack > context )
	{
		CommandSourceStack source = context.getSource( );
		int count = MarketManager.forceUpdate( );
		if( count == 0 )
		{
			return fail( source, "command.mnohratoruble.prices.unavailable" );
		}
		
		source.sendSuccess( ( ) -> Component.translatable( "command.mnohratoruble.prices.updated", count ), true );
		return count;
	}
	
	private static int fail( @NotNull CommandSourceStack source, @NotNull String key, Object... args )
	{
		source.sendFailure( Component.translatable( key, args ) );
		return 0;
	}
	
	private static int saveFailed( @NotNull CommandSourceStack source )
	{
		source.sendFailure( Component.translatable( "command.mnohratoruble.save_failed" ) );
		return 0;
	}
	
	private static boolean isValidItem( @NotNull ResourceLocation itemId )
	{
		return ForgeRegistries.ITEMS.containsKey( itemId );
	}
	
	private static boolean isValidNbt( @Nullable String rawNbt )
	{
		if( rawNbt == null || rawNbt.isBlank( ) ) return true;
		
		try
		{
			TagParser.parseTag( rawNbt.trim( ) );
			return true;
		}
		catch( CommandSyntaxException ex )
		{
			return false;
		}
	}
	
	@Nullable
	private static String normalizeNbt( @Nullable String rawNbt )
	{
		if( rawNbt == null ) return null;
		
		String trimmed = rawNbt.trim( );
		return trimmed.isEmpty( ) ? null : trimmed;
	}
	
	@NotNull
	private static String formatPrice( double price )
	{
		return String.format( Locale.ROOT, "%.2f", price );
	}
}
