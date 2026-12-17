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

package studio.mnohrato.mnohratoruble.money;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import studio.mnohrato.mnohratoruble.content.item.MoneyItem;
import studio.mnohrato.mnohratoruble.content.register.MRItems;

/**
 * The bridge between the pure banknote selection and the player's inventory.
 */
public final class MoneyWallet
{
	private MoneyWallet( )
	{
	}
	
	/**
	 * Counts all banknotes in the main inventory and prepares a payment plan. The plan is only a
	 * calculation; the inventory is not changed until {@link #take(Player, MoneySelection.Plan)} is
	 * called.
	 */
	@Nullable
	public static MoneySelection.Plan planPayment( @NotNull Player player, long amount )
	{
		int[] available = new int[ MoneySelection.DENOMINATIONS.length ];
		for( ItemStack stack : player.getInventory( ).items )
		{
			if( stack.isEmpty( ) || !( stack.getItem( ) instanceof MoneyItem money ) ) continue;
			
			int index = MoneySelection.indexOf( ( int )money.getValue( ) );
			if( index >= 0 ) available[ index ] += stack.getCount( );
		}
		return MoneySelection.plan( amount, available );
	}
	
	/**
	 * Removes the banknotes chosen by the plan from the main inventory. The caller is responsible
	 * for keeping an inventory snapshot if it needs to roll the payment back.
	 */
	public static void take( @NotNull Player player, @NotNull MoneySelection.Plan plan )
	{
		int[] remaining = plan.counts( ).clone( );
		for( ItemStack stack : player.getInventory( ).items )
		{
			if( stack.isEmpty( ) || !( stack.getItem( ) instanceof MoneyItem money ) ) continue;
			
			int index = MoneySelection.indexOf( ( int )money.getValue( ) );
			if( index < 0 || remaining[ index ] <= 0 ) continue;
			
			int take = Math.min( stack.getCount( ), remaining[ index ] );
			stack.shrink( take );
			remaining[ index ] -= take;
		}
		player.getInventory( ).setChanged( );
	}
	
	/**
	 * Gives money to the player, splitting it into the fewest possible banknotes. Banknotes that do
	 * not fit into the inventory are dropped next to the player.
	 */
	public static void giveMoney( @NotNull Player player, long amount )
	{
		for( int i = MoneySelection.DENOMINATIONS.length - 1; i >= 0 && amount > 0; i-- )
		{
			int denomination = MoneySelection.DENOMINATIONS[ i ];
			long count = amount / denomination;
			amount %= denomination;
			if( count <= 0 ) continue;
			
			MoneyItem.Denomination type = MoneyItem.Denomination.byValue( denomination );
			if( type == null ) continue;
			
			MoneyItem money = MRItems.MONEY.get( type ).get( );
			int maxStack = new ItemStack( money ).getMaxStackSize( );
			while( count > 0 )
			{
				int stackSize = ( int )Math.min( count, maxStack );
				ItemStack stack = new ItemStack( money, stackSize );
				if( !player.getInventory( ).add( stack ) ) player.drop( stack, false );
				count -= stackSize;
			}
		}
		player.getInventory( ).setChanged( );
	}
	
	public static int countItems( @NotNull Player player, @NotNull ItemStack prototype )
	{
		int total = 0;
		for( ItemStack stack : player.getInventory( ).items )
		{
			if( ItemStack.isSameItemSameTags( stack, prototype ) ) total += stack.getCount( );
		}
		return total;
	}
	
	/**
	 * Removes {@code amount} items matching {@code prototype} from the main inventory. The caller
	 * should have checked {@link #countItems(Player, ItemStack)} first.
	 */
	public static void removeItems( @NotNull Player player, @NotNull ItemStack prototype, int amount )
	{
		int remaining = amount;
		for( ItemStack stack : player.getInventory( ).items )
		{
			if( remaining <= 0 ) break;
			if( !ItemStack.isSameItemSameTags( stack, prototype ) ) continue;
			
			int take = Math.min( stack.getCount( ), remaining );
			stack.shrink( take );
			remaining -= take;
		}
		player.getInventory( ).setChanged( );
	}
}
