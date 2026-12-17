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

package studio.mnohrato.mnohratoruble.content.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import studio.mnohrato.minecraftgroovyconfig.api.GroovyConfigDocument;
import studio.mnohrato.mnohratoruble.config.MRGroovyConfig;

import java.util.List;

public class MoneyItem extends Item
{
	private final int value;
	
	public MoneyItem( int value )
	{
		super( new Properties( ).stacksTo( 50 ) );
		this.value = value;
	}
	
	public double getValue( )
	{
		return value;
	}
	
	@NotNull
	@Override
	public Component getName( @NotNull ItemStack stack )
	{
		if( value == ( double )value ) return Component.translatable( "item.mnohratoruble.money", String.format( "%d", value ) );
		else return Component.translatable( "item.mnohratoruble.money", String.format( "%d", value ) );
	}
	
	@Override
	public void appendHoverText( @NotNull ItemStack stack, @Nullable Level level, @NotNull List< Component > tooltip, @NotNull TooltipFlag flag )
	{
		super.appendHoverText( stack, level, tooltip, flag );
		if( !( Boolean )( ( GroovyConfigDocument )MRGroovyConfig.getConfig( ).getProperty( "tooltip" ) ).getProperty( "showOnMoney" ) ) return;
		tooltip.add( Component.translatable( "tooltip.mnohratoruble.value", String.format( "%d", value * stack.getCount( ) ) ) );
	}
	
	public enum Denomination
	{
		_1,
		_2,
		_5,
		_10,
		_20,
		_50,
		_100,
		_200,
		_500,
		_1000,
		_2000,
		_5000;
		
		public final int value = Integer.parseInt( name( ).substring( 1 ) );
	}
}