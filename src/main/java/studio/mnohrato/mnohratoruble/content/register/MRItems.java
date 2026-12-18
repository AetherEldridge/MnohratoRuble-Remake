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

package studio.mnohrato.mnohratoruble.content.register;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import studio.mnohrato.mnohratoruble.MnohratoRuble;
import studio.mnohrato.mnohratoruble.content.item.MoneyChestItem;
import studio.mnohrato.mnohratoruble.content.item.MoneyItem;

import java.util.HashMap;
import java.util.Map;

public class MRItems
{
	public static final DeferredRegister< Item > ITEMS = MnohratoRuble.dr( ForgeRegistries.ITEMS );
	
	public static final Map< MoneyItem.Denomination, RegistryObject< MoneyItem > > MONEY = regMoney( );
	public static final RegistryObject< MoneyChestItem > MONEY_CHEST = ITEMS.register( "money_chest", MoneyChestItem::new );
	public static final RegistryObject< BlockItem > TRADING_TABLE = ITEMS.register(
		"trading_table",
		( ) -> new BlockItem( MRBlocks.TRADING_TABLE.get( ), new Item.Properties( ) )
	);
	
	@NotNull
	public static Map< MoneyItem.Denomination, RegistryObject< MoneyItem > > regMoney( )
	{
		Map< MoneyItem.Denomination, RegistryObject< MoneyItem > > denom = new HashMap<>( );
		for( MoneyItem.Denomination d : MoneyItem.Denomination.values( ) )
		{
			RegistryObject< MoneyItem > object = ITEMS.register( "ruble_%s".formatted( d.value ), ( ) -> new MoneyItem( d.value ) );
			denom.put( d, object );
		}
		return denom;
	}
}
