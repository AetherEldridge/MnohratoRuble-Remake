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

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraftforge.fml.common.Mod;
import studio.mnohrato.mnohratoruble.MnohratoRuble;

import java.nio.file.Path;

@Mod.EventBusSubscriber(
	modid = MnohratoRuble.MOD_ID,
	bus = Mod.EventBusSubscriber.Bus.MOD
)
public class MRJSONConfig
{
	private static final Path PATH = Path.of( "%s/entries.json".formatted( MnohratoRuble.MOD_ID ) );
	
	private static final Codec< MRJSONConfig > JSON_CONFIG_CODEC = RecordCodecBuilder.create( intance -> intance.group(
		Codec.STRING.fieldOf( "placeholder" ).forGetter( i -> i.placeholder )
	).apply( intance, MRJSONConfig::new ) );
	
	public MRJSONConfig( String placeholder )
	{
		this.placeholder = placeholder;
	}
	
	private String placeholder = "Meaningless placeholder, just to prevent compilation errors for now";
}
