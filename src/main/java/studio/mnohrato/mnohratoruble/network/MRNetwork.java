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

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import studio.mnohrato.mnohratoruble.MnohratoRuble;

public class MRNetwork
{
	private static final String PROTOCOL_VERSION = "1";
	
	private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
		ResourceLocation.fromNamespaceAndPath( MnohratoRuble.MOD_ID, "main" ),
		( ) -> PROTOCOL_VERSION,
		PROTOCOL_VERSION::equals,
		PROTOCOL_VERSION::equals
	);
	
	private static int messageId = 0;
	
	public static void register( )
	{
		CHANNEL.registerMessage(
			messageId++,
			TradeRequestPacket.class,
			TradeRequestPacket::encode,
			TradeRequestPacket::decode,
			TradeRequestPacket::handle
		);
	}
	
	public static void sendToServer( Object packet )
	{
		CHANNEL.sendToServer( packet );
	}
}
