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

package studio.mnohrato.mnohratoruble.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.jetbrains.annotations.NotNull;
import studio.mnohrato.mnohratoruble.MnohratoRuble;

import java.nio.file.Path;

@Mod.EventBusSubscriber(
	modid = MnohratoRuble.MOD_ID,
	bus = Mod.EventBusSubscriber.Bus.MOD
)
public class MRTOMLConfig
{
	public static final String PATH = "%s/basic.toml".formatted( MnohratoRuble.MOD_ID );
	
	private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder( );
	
	private static final ForgeConfigSpec.IntValue UPDATE_INTERVAL_TICKS;
	private static final ForgeConfigSpec.DoubleValue RELATIVE_VARIANCE;
	private static final ForgeConfigSpec.DoubleValue MEAN_REVERSION;
	private static final ForgeConfigSpec.DoubleValue MINIMUM_PRICE;
	
	private static final ForgeConfigSpec SPEC;
	
	static
	{
		BUILDER.comment( "Market settings" ).push( "market" );
		
		UPDATE_INTERVAL_TICKS = BUILDER
			.comment( "How many ticks pass between two price updates. 20 ticks = 1 second." )
			.defineInRange( "updateIntervalTicks", 2400, 1, Integer.MAX_VALUE );
		
		RELATIVE_VARIANCE = BUILDER
			.comment( "Variance of one price update relative to the current price. The default Groovy model uses currentPrice * sqrt(relativeVariance) as the standard deviation of one update." )
			.defineInRange( "relativeVariance", 0.0025D, 0.0D, 100.0D );
		
		MEAN_REVERSION = BUILDER
			.comment( "Fraction of the gap between the current price and the base price that is closed by one update. 0 means no long-term pull, 1 means an immediate return to the base price." )
			.defineInRange( "meanReversion", 0.05D, 0.0D, 1.0D );
		
		MINIMUM_PRICE = BUILDER
			.comment( "The lowest price the default Groovy price model may produce. This is also enforced after the model returns." )
			.defineInRange( "minimumPrice", 1.0D, 0.0D, 1.0E12D );
		
		BUILDER.pop( );
		
		SPEC = BUILDER.build( );
	}
	
	public static ForgeConfigSpec spec( )
	{
		return SPEC;
	}
	
	public static int getUpdateIntervalTicks( )
	{
		return UPDATE_INTERVAL_TICKS.get( );
	}
	
	public static double getRelativeVariance( )
	{
		return RELATIVE_VARIANCE.get( );
	}
	
	public static double getMeanReversion( )
	{
		return MEAN_REVERSION.get( );
	}
	
	public static double getMinimumPrice( )
	{
		return MINIMUM_PRICE.get( );
	}
	
	@SubscribeEvent
	static void onLoad( @NotNull ModConfigEvent event )
	{
		if( !MnohratoRuble.MOD_ID.equals( event.getConfig( ).getModId( ) ) ) return;
		
		MRGroovyConfig.reload( );
		MRJSONConfig.reload( );
	}
}
