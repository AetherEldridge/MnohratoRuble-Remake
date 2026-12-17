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

import studio.mnohrato.minecraftgroovyconfig.api.GroovyConfigDocument;
import studio.mnohrato.minecraftgroovyconfig.api.GroovyConfigSpec;
import studio.mnohrato.mnohratoruble.MnohratoRuble;

import java.nio.file.Path;

public class MRGroovyConfig
{
	private static final Path PATH = Path.of( "%s.cfg.groovy".formatted( MnohratoRuble.MOD_ID ) );
	
	private static final GroovyConfigSpec.Builder BUILDER;
	private static final GroovyConfigSpec SPEC;
	private static GroovyConfigDocument config;
	
	static
	{
		BUILDER = new GroovyConfigSpec.Builder( );
		
		BUILDER.push( "tooltip" );
		BUILDER.define( "showOnMoney", true );
		BUILDER.define( "showOnMoneyChest", true );
		BUILDER.pop( );
		
		SPEC = BUILDER.build( );
		SPEC.ensureFile( PATH );
		config = SPEC.load( PATH );
	}
	
	public static void reload( )
	{
		config = SPEC.load( PATH );
	}
	
	public static GroovyConfigDocument getConfig( )
	{
		return config;
	}
}
