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

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;
import studio.mnohrato.mnohratoruble.MnohratoRuble;
import studio.mnohrato.mnohratoruble.content.container.MoneyChestContainer;

public class MoneyChestScreen extends AbstractContainerScreen< MoneyChestContainer >
{
	private static final ResourceLocation TEXTURE = MnohratoRuble.rl( "textures/gui/money_chest.png" );
	
	public MoneyChestScreen( MoneyChestContainer container, Inventory inventory, Component title )
	{
		super( container, inventory, title );
		this.imageHeight = 168;
		this.inventoryLabelY = this.imageHeight - 94;
	}
	
	@Override
	protected void renderBg( @NotNull GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY )
	{
		RenderSystem.setShader( GameRenderer::getPositionTexShader );
		RenderSystem.setShaderColor( 1.0F, 1.0F, 1.0F, 1.0F );
		RenderSystem.setShaderTexture( 0, TEXTURE );
		
		int x = ( this.width - this.imageWidth ) / 2;
		int y = ( this.height - this.imageHeight ) / 2;
		guiGraphics.blit( TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight );
	}
	
	@Override
	public void render( @NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float delta )
	{
		this.renderBackground( guiGraphics );
		super.render( guiGraphics, mouseX, mouseY, delta );
		this.renderTooltip( guiGraphics, mouseX, mouseY );
	}
}