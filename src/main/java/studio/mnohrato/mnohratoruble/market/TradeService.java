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

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import studio.mnohrato.mnohratoruble.config.MRJSONConfig;
import studio.mnohrato.mnohratoruble.money.MoneySelection;
import studio.mnohrato.mnohratoruble.money.MoneyWallet;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-side transaction logic. A request is fully re-validated here; the client only sends which
 * offer, how many, and whether it wants to buy or sell.
 */
public final class TradeService
{
	public static final int MAX_TRADE_AMOUNT = 64;
	
	public enum Result
	{
		PURCHASE_SUCCESS( "message.mnohratoruble.trade.purchase_success" ),
		SALE_SUCCESS( "message.mnohratoruble.trade.sell_success" ),
		UNAVAILABLE( "message.mnohratoruble.trade.unavailable" ),
		INVALID( "message.mnohratoruble.trade.invalid" ),
		NOT_ENOUGH_MONEY( "message.mnohratoruble.trade.not_enough_money" ),
		INVENTORY_FULL( "message.mnohratoruble.trade.inventory_full" ),
		NOT_ENOUGH_ITEMS( "message.mnohratoruble.trade.not_enough_items" );
		
		private final String translationKey;
		
		Result( String translationKey )
		{
			this.translationKey = translationKey;
		}
		
		@NotNull
		public Component getMessage( )
		{
			return Component.translatable( translationKey );
		}
	}
	
	private TradeService( )
	{
	}
	
	public static Result execute( @NotNull Player player, String tradeId, int amount, boolean buy )
	{
		if( amount < 1 || amount > MAX_TRADE_AMOUNT ) return Result.INVALID;
		
		MRJSONConfig.TradeEntry entry = MRJSONConfig.getEntry( tradeId );
		if( entry == null ) return Result.INVALID;
		
		return buy ? buy( player, entry, amount ) : sell( player, entry, amount );
	}
	
	private static Result buy( @NotNull Player player, @NotNull MRJSONConfig.TradeEntry entry, int amount )
	{
		if( !entry.canBuy( ) ) return Result.UNAVAILABLE;
		
		long unitPrice = MarketManager.getTradePrice( entry.id( ) );
		if( unitPrice < 0L ) return Result.INVALID;
		
		long totalPrice;
		try
		{
			totalPrice = Math.multiplyExact( unitPrice, ( long )amount );
		}
		catch( ArithmeticException ex )
		{
			return Result.INVALID;
		}
		
		ItemStack prototype = entry.createStack( );
		if( prototype.isEmpty( ) ) return Result.INVALID;
		
		MoneySelection.Plan plan = MoneyWallet.planPayment( player, totalPrice );
		if( plan == null ) return Result.NOT_ENOUGH_MONEY;
		
		Inventory inventory = player.getInventory( );
		List< ItemStack > snapshot = new ArrayList<>( inventory.getContainerSize( ) );
		for( int i = 0; i < inventory.getContainerSize( ); i++ ) snapshot.add( inventory.getItem( i ).copy( ) );
		
		MoneyWallet.take( player, plan );
		
		ItemStack toGive = prototype.copyWithCount( amount );
		if( !inventory.add( toGive ) )
		{
			for( int i = 0; i < snapshot.size( ); i++ ) inventory.setItem( i, snapshot.get( i ) );
			inventory.setChanged( );
			return Result.INVENTORY_FULL;
		}
		
		if( plan.change( ) > 0L ) MoneyWallet.giveMoney( player, plan.change( ) );
		inventory.setChanged( );
		return Result.PURCHASE_SUCCESS;
	}
	
	private static Result sell( @NotNull Player player, @NotNull MRJSONConfig.TradeEntry entry, int amount )
	{
		if( !entry.canSell( ) ) return Result.UNAVAILABLE;
		
		long unitPrice = MarketManager.getTradePrice( entry.id( ) );
		if( unitPrice < 0L ) return Result.INVALID;
		
		long totalPrice;
		try
		{
			totalPrice = Math.multiplyExact( unitPrice, ( long )amount );
		}
		catch( ArithmeticException ex )
		{
			return Result.INVALID;
		}
		
		ItemStack prototype = entry.createStack( );
		if( prototype.isEmpty( ) ) return Result.INVALID;
		
		if( MoneyWallet.countItems( player, prototype ) < amount ) return Result.NOT_ENOUGH_ITEMS;
		
		MoneyWallet.removeItems( player, prototype, amount );
		MoneyWallet.giveMoney( player, totalPrice );
		return Result.SALE_SUCCESS;
	}
}
