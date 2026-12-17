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

import net.minecraftforge.fml.loading.FMLPaths;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import studio.mnohrato.minecraftgroovyconfig.api.GroovyConfigDocument;
import studio.mnohrato.minecraftgroovyconfig.api.GroovyConfigSpec;
import studio.mnohrato.minecraftgroovyconfig.cfgio.Action;
import studio.mnohrato.mnohratoruble.MnohratoRuble;

import java.nio.file.Path;

public class MRGroovyConfig
{
	public static final Path PATH = FMLPaths.CONFIGDIR.get( ).resolve( MnohratoRuble.MOD_ID ).resolve( "functions.cfg.groovy" );
	
	private static final GroovyConfigSpec SPEC;
	
	private static volatile GroovyConfigDocument config;
	
	static
	{
		GroovyConfigSpec.Builder builder = new GroovyConfigSpec.Builder( );
		// Write the function using the DSL's action { ... } form so reading the file back yields an
		// Action that still remembers its source code (and can therefore be written back).
		builder.defineRaw( "priceModel", Action.of( PriceModelDefaults.SOURCE ), "action " + PriceModelDefaults.SOURCE );
		SPEC = builder.build( );
		SPEC.ensureFile( PATH );
		reload( );
	}
	
	public static synchronized void reload( )
	{
		try
		{
			config = SPEC.load( PATH );
		}
		catch( RuntimeException ex )
		{
			MnohratoRuble.LOGGER.error( "Failed to load the Groovy function config {}", PATH, ex );
		}
	}
	
	public static GroovyConfigDocument getConfig( )
	{
		return config;
	}
	
	@Nullable
	public static < T > T get( String property, @NotNull Class< T > clazz )
	{
		Object value = get( property );
		if( value == null ) return null;
		
		try
		{
			return clazz.cast( value );
		}
		catch( ClassCastException ccEx )
		{
			return null;
		}
	}
	
	@Nullable
	public static Object get( String property )
	{
		GroovyConfigDocument document = config;
		if( document == null ) return null;
		
		return document.get( property );
	}
	
	@Nullable
	public static Action getPriceModel( )
	{
		Object value = get( "priceModel" );
		return value instanceof Action action ? action : null;
	}
}
