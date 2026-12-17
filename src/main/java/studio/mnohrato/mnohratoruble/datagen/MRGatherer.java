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

package studio.mnohrato.mnohratoruble.datagen;

import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import studio.mnohrato.mnohratoruble.MnohratoRuble;
import studio.mnohrato.mnohratoruble.datagen.assets.MRItemModelGenerator;

@Mod.EventBusSubscriber(
	modid = MnohratoRuble.MOD_ID,
	bus = Mod.EventBusSubscriber.Bus.MOD
)
public class MRGatherer
{
	@SubscribeEvent
	public static void onGather( @NotNull GatherDataEvent event )
	{
		DataGenerator generator = event.getGenerator( );
		PackOutput output = generator.getPackOutput( );
		ExistingFileHelper helper = event.getExistingFileHelper( );
		
		boolean server = event.includeServer( );
		boolean client = event.includeClient( );
		
		generator.addProvider( client, new MRItemModelGenerator( output, helper ) );
	}
}
