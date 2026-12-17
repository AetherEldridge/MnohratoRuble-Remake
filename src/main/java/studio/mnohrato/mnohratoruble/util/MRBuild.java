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

package studio.mnohrato.mnohratoruble.util;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import org.jetbrains.annotations.NotNull;
import studio.mnohrato.mnohratoruble.MnohratoRuble;

public class MRBuild
{
	@NotNull
	public static ResourceLocation rl( String path )
	{
		return ResourceLocation.fromNamespaceAndPath( MnohratoRuble.MOD_ID, path );
	}
	
	@NotNull
	public static < B > DeferredRegister< B > dr( IForgeRegistry< B > reg )
	{
		return DeferredRegister.create( reg, MnohratoRuble.MOD_ID );
	}
	
	@NotNull
	public static < S > DeferredRegister< S > dr( ResourceKey< Registry< S > > registry )
	{
		return DeferredRegister.create( registry, MnohratoRuble.MOD_ID );
	}
	
	@NotNull
	public static < K > ResourceKey< K > rk( ResourceKey< Registry< K > > type, String name )
	{
		return ResourceKey.create( type, rl( name ) );
	}
	
	@NotNull
	public static < K > TagKey< K > tk( ResourceKey< Registry< K > > type, String name )
	{
		return TagKey.create( type, rl( name ) );
	}
}
