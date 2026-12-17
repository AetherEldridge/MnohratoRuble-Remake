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
import studio.mnohrato.mnohratoruble.MnohratoRuble;

import java.nio.file.Path;

@Mod.EventBusSubscriber(
	modid = MnohratoRuble.MOD_ID,
	bus = Mod.EventBusSubscriber.Bus.MOD
)
public class MRTOMLConfig
{
	public static final Path PATH = Path.of( "%s/basic.toml".formatted( MnohratoRuble.MOD_ID ) );
	
	private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder( );
	
	private static final ForgeConfigSpec SPEC = BUILDER.build( );
	
	public static ForgeConfigSpec spec( )
	{
		return SPEC;
	}
	
	@SubscribeEvent
	static void onLoad( ModConfigEvent event )
	{
		MRGroovyConfig.reload( );
	}
}
