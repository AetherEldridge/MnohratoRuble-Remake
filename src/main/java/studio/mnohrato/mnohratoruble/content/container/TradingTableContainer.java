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

package studio.mnohrato.mnohratoruble.content.container;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import studio.mnohrato.mnohratoruble.content.block.TradingTableBlock;
import studio.mnohrato.mnohratoruble.content.register.MRContainers;
import studio.mnohrato.mnohratoruble.market.MarketManager;
import studio.mnohrato.mnohratoruble.market.TradeOffer;

import java.util.ArrayList;
import java.util.List;

public class TradingTableContainer extends AbstractContainerMenu
{
	private final BlockPos pos;
	private final List< TradeOffer > offers;
	private final boolean clientSide;
	private final int[] syncedPrices;
	
	// Client
	public TradingTableContainer( int containerId, Inventory playerInventory, @NotNull FriendlyByteBuf extraData )
	{
		this( containerId, playerInventory, extraData.readBlockPos( ), readOffers( extraData ), true );
	}
	
	// Server
	public TradingTableContainer( int containerId, Inventory playerInventory, BlockPos pos, List< TradeOffer > offers )
	{
		this( containerId, playerInventory, pos, offers, false );
	}
	
	private TradingTableContainer( int containerId, Inventory playerInventory, BlockPos pos, List< TradeOffer > offers, boolean clientSide )
	{
		super( MRContainers.TRADING_TABLE.get( ), containerId );
		this.pos = pos;
		this.offers = List.copyOf( offers );
		this.clientSide = clientSide;
		this.syncedPrices = new int[ this.offers.size( ) ];
		
		for( int row = 0; row < 3; row++ )
		{
			for( int col = 0; col < 9; col++ )
			{
				this.addSlot( new Slot( playerInventory, col + row * 9 + 9, 8 + col * 18, 140 + row * 18 ) );
			}
		}
		for( int col = 0; col < 9; col++ )
		{
			this.addSlot( new Slot( playerInventory, col, 8 + col * 18, 198 ) );
		}
		
		for( int i = 0; i < this.offers.size( ); i++ )
		{
			String tradeId = this.offers.get( i ).id( );
			this.addDataSlot( new DataSlot( )
			{
				@Override
				public int get( )
				{
					return MarketManager.getTradePriceInt( tradeId );
				}
				
				@Override
				public void set( int value )
				{
				}
			} );
		}
	}
	
	public static void writeOffers( @NotNull FriendlyByteBuf buffer, @NotNull List< TradeOffer > offers )
	{
		buffer.writeVarInt( offers.size( ) );
		for( TradeOffer offer : offers )
		{
			buffer.writeUtf( offer.id( ) );
			buffer.writeItemStack( offer.stack( ), false );
			buffer.writeDouble( offer.basePrice( ) );
			buffer.writeBoolean( offer.canBuy( ) );
			buffer.writeBoolean( offer.canSell( ) );
		}
	}
	
	@NotNull
	private static List< TradeOffer > readOffers( @NotNull FriendlyByteBuf buffer )
	{
		int size = buffer.readVarInt( );
		List< TradeOffer > offers = new ArrayList<>( size );
		for( int i = 0; i < size; i++ )
		{
			String id = buffer.readUtf( );
			ItemStack stack = buffer.readItem( );
			double basePrice = buffer.readDouble( );
			boolean canBuy = buffer.readBoolean( );
			boolean canSell = buffer.readBoolean( );
			offers.add( new TradeOffer( id, stack, basePrice, canBuy, canSell ) );
		}
		return offers;
	}
	
	public List< TradeOffer > getOffers( )
	{
		return offers;
	}
	
	/**
	 * The floored price of an offer. On the server it is read from the live market data; on the
	 * client it comes from the data slots synchronized by the server.
	 */
	public int getPrice( int offerIndex )
	{
		if( clientSide ) return syncedPrices[ offerIndex ];
		return MarketManager.getTradePriceInt( offers.get( offerIndex ).id( ) );
	}
	
	@Override
	public void setData( int id, int value )
	{
		super.setData( id, value );
		if( clientSide && id >= 0 && id < syncedPrices.length ) syncedPrices[ id ] = value;
	}
	
	@NotNull
	@Override
	public ItemStack quickMoveStack( @NotNull Player player, int index )
	{
		return ItemStack.EMPTY;
	}
	
	@Override
	public boolean stillValid( @NotNull Player player )
	{
		return player.level( ).getBlockState( pos ).getBlock( ) instanceof TradingTableBlock
		       && player.distanceToSqr( pos.getX( ) + 0.5D, pos.getY( ) + 0.5D, pos.getZ( ) + 0.5D ) <= 64.0D;
	}
}
