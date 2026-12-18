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

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import studio.mnohrato.mnohratoruble.MnohratoRuble;
import studio.mnohrato.mnohratoruble.content.item.MoneyItem;

import java.util.function.Consumer;

public class MRTabs
{
	public static final DeferredRegister< CreativeModeTab > TABS = MnohratoRuble.dr( Registries.CREATIVE_MODE_TAB );
	
	public static final RegistryObject< CreativeModeTab > MNOHRATO_RUBLE_TAB = TABS.register(
		"mnohrato_ruble_tab",
		( ) -> CreativeModeTab
			.builder( )
			.icon( ( ) -> new ItemStack( MRItems.MONEY.get( MoneyItem.Denomination._5000 ).get( ) ) )
			.displayItems( MnohratoRubleTabDisplay.INSTANCE )
			.title( Component.translatable( "itemGroup.mnohratoruble.tab.main" ) )
			.build( )
	);
	
	private enum MnohratoRubleTabDisplay implements CreativeModeTab.DisplayItemsGenerator
	{
		INSTANCE;
		
		@Override
		public void accept( @NotNull CreativeModeTab.ItemDisplayParameters ignored, @NotNull CreativeModeTab.Output output )
		{
			Consumer< RegistryObject< Item > > putInTab = registry -> output.accept( registry.get( ) );
			
			MRItems.ITEMS.getEntries( ).forEach( putInTab );
		}
	}
}
