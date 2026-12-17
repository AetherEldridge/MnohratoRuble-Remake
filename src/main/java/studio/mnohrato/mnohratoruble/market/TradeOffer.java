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

import net.minecraft.world.item.ItemStack;

/**
 * A trade entry as displayed in the GUI. The stack is a prototype with count one; the current price
 * is not part of the offer because it lives in {@link MarketData} on the server and is synchronized
 * separately through the menu data slots.
 */
public record TradeOffer( String id, ItemStack stack, double basePrice, boolean canBuy, boolean canSell )
{
	public TradeOffer
	{
		stack = stack.copy( );
	}
}
