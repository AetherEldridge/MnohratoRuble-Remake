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

package studio.mnohrato.mnohratoruble;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import studio.mnohrato.mnohratoruble.config.MRTOMLConfig;
import studio.mnohrato.mnohratoruble.content.register.MRRegisterer;
import studio.mnohrato.mnohratoruble.network.MRNetwork;

@Mod(
	value = MnohratoRuble.MOD_ID
)
public class MnohratoRuble
{
	public static final String MOD_ID = "mnohratoruble";
	public static final Logger LOGGER = LogUtils.getLogger( );
	
	public MnohratoRuble( @NotNull FMLJavaModLoadingContext ctx )
	{
		IEventBus modEventBus = ctx.getModEventBus( );
		MRRegisterer.register( modEventBus );
		MRNetwork.register( );
		ctx.registerConfig( ModConfig.Type.COMMON, MRTOMLConfig.spec( ), MRTOMLConfig.PATH );
	}
}
