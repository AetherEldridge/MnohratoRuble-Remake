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

package studio.mnohrato.mnohratoruble.screen;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.NotNull;
import studio.mnohrato.mnohratoruble.MnohratoRuble;
import studio.mnohrato.mnohratoruble.content.register.MRContainers;

@Mod.EventBusSubscriber(
	modid = MnohratoRuble.MOD_ID,
	bus = Mod.EventBusSubscriber.Bus.MOD,
	value = Dist.CLIENT
)
public class MRScreenEvents
{
	@SubscribeEvent
	public static void clientSetup( @NotNull FMLClientSetupEvent event )
	{
		event.enqueueWork( ( ) -> {
			// Screens register
			MenuScreens.register( MRContainers.MONEY_CHEST.get( ), MoneyChestScreen::new );
			MenuScreens.register( MRContainers.TRADING_TABLE.get( ), TradingTableScreen::new );
		} );
	}
}
