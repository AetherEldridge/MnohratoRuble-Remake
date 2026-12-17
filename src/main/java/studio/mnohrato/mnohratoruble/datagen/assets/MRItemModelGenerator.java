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

package studio.mnohrato.mnohratoruble.datagen.assets;

import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import studio.mnohrato.mnohratoruble.MnohratoRuble;
import studio.mnohrato.mnohratoruble.content.register.MRItems;

public class MRItemModelGenerator extends ItemModelProvider
{
	private final ModelFile generated;
	
	public MRItemModelGenerator( PackOutput output, ExistingFileHelper exFileHelper )
	{
		super( output, MnohratoRuble.MOD_ID, exFileHelper );
		generated = getExistingFile( mcLoc( "item/generated" ) );
	}
	
	@Override
	protected void registerModels( )
	{
		MRItems.ITEMS.getEntries( ).forEach( registry -> {
			// Block items use the block model from src/main/resources instead of a flat item texture.
			if( registry.get( ) instanceof BlockItem ) return;
			this.addTranslucent( registry );
		} );
	}
	
	@SuppressWarnings(
		value = "UnusedReturnValue"
	)
	private ItemModelBuilder addTranslucent( RegistryObject< Item > item )
	{
		return itemModel( item, generated ).renderType( "translucent" );
	}
	
	@SuppressWarnings(
		value = "DataFlowIssue"
	)
	public ItemModelBuilder itemModel( @NotNull RegistryObject< ? > item, ModelFile modelFile )
	{
		return getBuilder( item.getId( ).getPath( ) ).parent( modelFile ).texture( "layer0", "item/" + item.getId( ).getPath( ) );
	}
}
