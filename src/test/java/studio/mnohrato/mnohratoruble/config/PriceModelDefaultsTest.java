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

import org.junit.jupiter.api.Test;
import studio.mnohrato.minecraftgroovyconfig.api.GroovyConfigDocument;
import studio.mnohrato.minecraftgroovyconfig.api.GroovyConfigSpec;
import studio.mnohrato.minecraftgroovyconfig.cfgio.Action;
import studio.mnohrato.mnohratoruble.market.MarketManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PriceModelDefaultsTest
{
	@Test
	public void defaultPriceModelCanBeReadBackAndCalled( ) throws IOException
	{
		GroovyConfigSpec.Builder builder = new GroovyConfigSpec.Builder( );
		builder.defineRaw( "priceModel", Action.of( PriceModelDefaults.SOURCE ), "action " + PriceModelDefaults.SOURCE );
		GroovyConfigSpec spec = builder.build( );
		
		Path file = Files.createTempFile( "mnohratoruble-functions-", ".cfg.groovy" );
		Files.deleteIfExists( file );
		try
		{
			assertTrue( spec.ensureFile( file ) );
			
			GroovyConfigDocument document = spec.load( file );
			Object value = document.get( "priceModel" );
			assertTrue( value instanceof Action, "value is " + value + " of type " + ( value == null ? "null" : value.getClass( ).getName( ) ) );
			assertInstanceOf( Action.class, value );
			
			Action action = ( Action )value;
			MarketManager.PriceUpdateContext context = new MarketManager.PriceUpdateContext( "test", 100.0D, 100.0D, 0.0025D, 0.05D, 1.0D, 1.0D, new Random( 42L ) );
			Object result = action.call( context );
			
			assertInstanceOf( Number.class, result );
			double price = ( ( Number )result ).doubleValue( );
			assertTrue( Double.isFinite( price ) );
			assertTrue( price >= 1.0D );
		}
		finally
		{
			Files.deleteIfExists( file );
		}
	}
}
