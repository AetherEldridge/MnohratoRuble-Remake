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

package studio.mnohrato.mnohratoruble.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import studio.mnohrato.mnohratoruble.content.container.TradingTableContainer;
import studio.mnohrato.mnohratoruble.market.TradeService;

import java.util.function.Supplier;

/**
 * Sent by the client when the player presses Buy or Sell. The server validates everything again
 * before changing the inventory.
 */
public record TradeRequestPacket( String tradeId, int amount, boolean buy )
{
	public static void encode( @NotNull TradeRequestPacket packet, @NotNull FriendlyByteBuf buffer )
	{
		buffer.writeUtf( packet.tradeId );
		buffer.writeVarInt( packet.amount );
		buffer.writeBoolean( packet.buy );
	}
	
	@NotNull
	public static TradeRequestPacket decode( @NotNull FriendlyByteBuf buffer )
	{
		return new TradeRequestPacket( buffer.readUtf( ), buffer.readVarInt( ), buffer.readBoolean( ) );
	}
	
	public static void handle( TradeRequestPacket packet, @NotNull Supplier< NetworkEvent.Context > contextSupplier )
	{
		NetworkEvent.Context context = contextSupplier.get( );
		context.enqueueWork( ( ) -> {
			ServerPlayer player = context.getSender( );
			if( player == null ) return;
			if( !( player.containerMenu instanceof TradingTableContainer menu ) || !menu.stillValid( player ) ) return;
			
			TradeService.Result result = TradeService.execute( player, packet.tradeId, packet.amount, packet.buy );
			player.displayClientMessage( result.getMessage( ), true );
		} );
		context.setPacketHandled( true );
	}
}
