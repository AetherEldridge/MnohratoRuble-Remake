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

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import studio.mnohrato.mnohratoruble.MnohratoRuble;
import studio.mnohrato.mnohratoruble.content.container.TradingTableContainer;
import studio.mnohrato.mnohratoruble.market.TradeOffer;
import studio.mnohrato.mnohratoruble.network.MRNetwork;
import studio.mnohrato.mnohratoruble.network.TradeRequestPacket;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TradingTableScreen extends AbstractContainerScreen< TradingTableContainer >
{
	private static final ResourceLocation TEXTURE = MnohratoRuble.rl( "textures/gui/trading_table.png" );
	
	private final List< Integer > filteredOffers = new ArrayList<>( );
	
	private EditBox searchBox;
	private Button decreaseButton;
	private Button increaseButton;
	private Button buyButton;
	private Button sellButton;
	
	private int selectedOffer = -1;
	private int quantity = 1;
	private int scrollOffset = 0;
	private int maxScroll = 0;
	
	public TradingTableScreen( TradingTableContainer container, Inventory inventory, Component title )
	{
		super( container, inventory, title );
		this.imageWidth = 256;
		this.imageHeight = 226;
		this.inventoryLabelY = 130;
	}
	
	@Override
	protected void init( )
	{
		super.init( );
		
		this.searchBox = new EditBox(
			this.font,
			this.leftPos + Consts.CONTENT_X,
			this.topPos + Consts.SEARCH_Y,
			Consts.CONTENT_WIDTH,
			16,
			Component.translatable( "gui.mnohratoruble.search" )
		);
		this.searchBox.setMaxLength( 50 );
		this.searchBox.setHint( Component.translatable( "gui.mnohratoruble.search" ) );
		this.searchBox.setResponder( text -> this.refreshFilter( ) );
		this.addRenderableWidget( this.searchBox );
		
		this.decreaseButton = Button
			.builder( Component.literal( "-" ), button -> this.changeQuantity( -1 ) )
			.bounds( this.leftPos + Consts.CONTENT_X, this.topPos + Consts.QUANTITY_Y, 16, 16 )
			.build( );
		this.increaseButton = Button
			.builder( Component.literal( "+" ), button -> this.changeQuantity( 1 ) )
			.bounds( this.leftPos + Consts.CONTENT_X + Consts.CONTENT_WIDTH - 16, this.topPos + Consts.QUANTITY_Y, 16, 16 )
			.build( );
		this.addRenderableWidget( this.decreaseButton );
		this.addRenderableWidget( this.increaseButton );
		
		int half = ( Consts.CONTENT_WIDTH - 4 ) / 2;
		this.buyButton = Button
			.builder( Component.translatable( "gui.mnohratoruble.buy" ), button -> this.sendTrade( true ) )
			.bounds( this.leftPos + Consts.CONTENT_X, this.topPos + Consts.BUTTON_Y, half, Consts.BUTTON_HEIGHT )
			.build( );
		this.sellButton = Button
			.builder( Component.translatable( "gui.mnohratoruble.sell" ), button -> this.sendTrade( false ) )
			.bounds( this.leftPos + Consts.CONTENT_X + half + 4, this.topPos + Consts.BUTTON_Y, half, Consts.BUTTON_HEIGHT )
			.build( );
		this.addRenderableWidget( this.buyButton );
		this.addRenderableWidget( this.sellButton );
		
		this.refreshFilter( );
	}
	
	private void refreshFilter( )
	{
		String query = this.searchBox == null ? "" : this.searchBox.getValue( ).trim( ).toLowerCase( Locale.ROOT );
		List< TradeOffer > offers = this.menu.getOffers( );
		
		this.filteredOffers.clear( );
		for( int i = 0; i < offers.size( ); i++ )
			if( this.matches( offers.get( i ), query ) )
				this.filteredOffers.add( i );
		
		this.maxScroll = Math.max( 0, this.filteredOffers.size( ) - Consts.VISIBLE_ENTRIES );
		this.scrollOffset = Math.max( 0, Math.min( this.scrollOffset, this.maxScroll ) );
		if( this.selectedOffer >= 0 && !this.filteredOffers.contains( this.selectedOffer ) ) this.selectedOffer = -1;
	}
	
	private boolean matches( @NotNull TradeOffer offer, @NotNull String query )
	{
		if( query.isEmpty( ) ) return true;
		
		String name = offer.stack( ).getHoverName( ).getString( ).toLowerCase( Locale.ROOT );
		ResourceLocation key = ForgeRegistries.ITEMS.getKey( offer.stack( ).getItem( ) );
		return name.contains( query ) || key != null && key.toString( ).toLowerCase( Locale.ROOT ).contains( query );
	}
	
	private void changeQuantity( int delta )
	{
		this.quantity = Math.max( 1, Math.min( 64, this.quantity + delta ) );
	}
	
	private void sendTrade( boolean buy )
	{
		List< TradeOffer > offers = this.menu.getOffers( );
		if( this.selectedOffer < 0 || this.selectedOffer >= offers.size( ) ) return;
		
		TradeOffer offer = offers.get( this.selectedOffer );
		if( buy ? !offer.canBuy( ) : !offer.canSell( ) ) return;
		
		MRNetwork.sendToServer( new TradeRequestPacket( offer.id( ), this.quantity, buy ) );
	}
	
	private void updateButtons( )
	{
		List< TradeOffer > offers = this.menu.getOffers( );
		boolean hasSelection = this.selectedOffer >= 0 && this.selectedOffer < offers.size( );
		TradeOffer offer = hasSelection ? offers.get( this.selectedOffer ) : null;
		
		this.buyButton.active = offer != null && offer.canBuy( );
		this.sellButton.active = offer != null && offer.canSell( );
		this.decreaseButton.active = this.quantity > 1;
		this.increaseButton.active = this.quantity < 64;
	}
	
	@Override
	protected void renderBg( @NotNull GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY )
	{
		RenderSystem.setShader( GameRenderer::getPositionTexShader );
		RenderSystem.setShaderColor( 1.0F, 1.0F, 1.0F, 1.0F );
		RenderSystem.setShaderTexture( 0, TEXTURE );
		guiGraphics.blit( TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight );
	}
	
	@Override
	public void render( @NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick )
	{
		this.updateButtons( );
		this.renderBackground( guiGraphics );
		super.render( guiGraphics, mouseX, mouseY, partialTick );
		
		this.renderEntries( guiGraphics, mouseX, mouseY );
		this.renderInfo( guiGraphics );
		
		int hoveredOffer = this.getOfferAt( mouseX, mouseY );
		if( hoveredOffer >= 0 ) this.renderOfferTooltip( guiGraphics, hoveredOffer, mouseX, mouseY );
		
		this.renderTooltip( guiGraphics, mouseX, mouseY );
	}
	
	private void renderEntries( @NotNull GuiGraphics guiGraphics, int mouseX, int mouseY )
	{
		int listX = this.leftPos + Consts.LIST_X;
		int listY = this.topPos + Consts.LIST_Y;
		int hoveredOffer = this.getOfferAt( mouseX, mouseY );
		List< TradeOffer > offers = this.menu.getOffers( );
		
		if( this.filteredOffers.isEmpty( ) )
		{
			Component empty = Component.translatable( "gui.mnohratoruble.empty" );
			guiGraphics.drawString( this.font, empty, listX + ( Consts.LIST_WIDTH - this.font.width( empty ) ) / 2, listY + 44, Colors.MUTED, false );
		}
		
		for( int row = 0; row < Consts.VISIBLE_ENTRIES; row++ )
		{
			int position = this.scrollOffset + row;
			if( position >= this.filteredOffers.size( ) ) break;
			
			int offerIndex = this.filteredOffers.get( position );
			TradeOffer offer = offers.get( offerIndex );
			int rowY = listY + row * Consts.ENTRY_STEP;
			
			int background = offerIndex == this.selectedOffer ? Colors.ROW_SELECTED : offerIndex == hoveredOffer ? Colors.ROW_HOVER : Colors.ROW_BG;
			guiGraphics.fill( listX, rowY, listX + Consts.LIST_WIDTH, rowY + Consts.ENTRY_HEIGHT, background );
			
			if( offerIndex == this.selectedOffer )
			{
				guiGraphics.fill( listX, rowY, listX + Consts.LIST_WIDTH, rowY + 1, Colors.BORDER );
				guiGraphics.fill( listX, rowY + Consts.ENTRY_HEIGHT - 1, listX + Consts.LIST_WIDTH, rowY + Consts.ENTRY_HEIGHT, Colors.BORDER );
				guiGraphics.fill( listX, rowY, listX + 1, rowY + Consts.ENTRY_HEIGHT, Colors.BORDER );
				guiGraphics.fill( listX + Consts.LIST_WIDTH - 1, rowY, listX + Consts.LIST_WIDTH, rowY + Consts.ENTRY_HEIGHT, Colors.BORDER );
			}
			
			ItemStack item = offer.stack( );
			if( !item.isEmpty( ) )
			{
				BakedModel bakedmodel = this.minecraft.getItemRenderer( ).getModel( item, minecraft.level, minecraft.player, 0 );
				guiGraphics.pose( ).pushPose( );
				guiGraphics.pose( ).translate( listX + 10f, rowY + 8f, 150f );
				try
				{
					guiGraphics.pose( ).mulPoseMatrix( ( new Matrix4f( ) ).scaling( 1f, -1f, 1f ) );
					guiGraphics.pose( ).scale( 12f, 12f, 12f );
					
					boolean flag = !bakedmodel.usesBlockLight( );
					if( flag ) Lighting.setupForFlatItems( );
					
					this.minecraft
						.getItemRenderer( )
						.render( item, ItemDisplayContext.GUI, false, guiGraphics.pose( ), guiGraphics.bufferSource( ), 15728880, OverlayTexture.NO_OVERLAY, bakedmodel );
					guiGraphics.flush( );
					if( flag ) Lighting.setupFor3DItems( );
				}
				catch( Throwable throwable )
				{
					CrashReport crashreport = CrashReport.forThrowable( throwable, "Rendering item" );
					CrashReportCategory crashreportcategory = crashreport.addCategory( "Item being rendered" );
					crashreportcategory.setDetail( "Item Type", ( ) -> String.valueOf( item.getItem( ) ) );
					crashreportcategory.setDetail( "Registry Name", ( ) -> String.valueOf( ForgeRegistries.ITEMS.getKey( item.getItem( ) ) ) );
					crashreportcategory.setDetail( "Item Damage", ( ) -> String.valueOf( item.getDamageValue( ) ) );
					crashreportcategory.setDetail( "Item NBT", ( ) -> String.valueOf( item.getTag( ) ) );
					crashreportcategory.setDetail( "Item Foil", ( ) -> String.valueOf( item.hasFoil( ) ) );
					throw new ReportedException( crashreport );
				}
				guiGraphics.pose( ).popPose( );
			}
			
			String name = this.font.plainSubstrByWidth( offer.stack( ).getHoverName( ).getString( ), Consts.LIST_WIDTH - 24 );
			guiGraphics.drawString( this.font, name, listX + 20, rowY + 4, Colors.TEXT, false );
		}
		
		int trackX = this.leftPos + Consts.SCROLLBAR_X;
		int trackHeight = Consts.VISIBLE_ENTRIES * Consts.ENTRY_STEP - Consts.ENTRY_SPACING;
		guiGraphics.fill( trackX, listY, trackX + Consts.SCROLLBAR_WIDTH, listY + trackHeight, Colors.SCROLL_TRACK );
		
		if( this.maxScroll > 0 )
		{
			int thumbHeight = Math.max( 16, trackHeight * Consts.VISIBLE_ENTRIES / this.filteredOffers.size( ) );
			int thumbY = listY + ( trackHeight - thumbHeight ) * this.scrollOffset / this.maxScroll;
			guiGraphics.fill( trackX, thumbY, trackX + Consts.SCROLLBAR_WIDTH, thumbY + thumbHeight, Colors.SCROLL_THUMB );
		}
	}
	
	
	private void renderInfo( @NotNull GuiGraphics guiGraphics )
	{
		String quantityText = Integer.toString( this.quantity );
		int quantityX = this.leftPos + Consts.CONTENT_X + ( Consts.CONTENT_WIDTH - this.font.width( quantityText ) ) / 2;
		guiGraphics.drawString( this.font, quantityText, quantityX, this.topPos + Consts.QUANTITY_Y + 4, Colors.TEXT, true );
		
		int centerX = this.leftPos + Consts.CONTENT_X + Consts.CONTENT_WIDTH / 2;
		List< TradeOffer > offers = this.menu.getOffers( );
		if( this.selectedOffer >= 0 && this.selectedOffer < offers.size( ) )
		{
			int unitPrice = this.menu.getPrice( this.selectedOffer );
			Component unitText = Component.translatable( "gui.mnohratoruble.unit_price", formatPrice( unitPrice ) );
			Component totalText = Component.translatable( "gui.mnohratoruble.total_price", formatPrice( ( long )unitPrice * this.quantity ) );
			
			guiGraphics.drawString( this.font, unitText, centerX - this.font.width( unitText ) / 2, this.topPos + Consts.PRICE_Y, Colors.PRICE, false );
			guiGraphics.drawString( this.font, totalText, centerX - this.font.width( totalText ) / 2, this.topPos + Consts.TOTAL_Y, Colors.PRICE, false );
		}
		else
		{
			Component noSelection = Component.translatable( "gui.mnohratoruble.no_selection" );
			guiGraphics.drawString( this.font, noSelection, centerX - this.font.width( noSelection ) / 2, this.topPos + Consts.PRICE_Y, Colors.MUTED, false );
		}
	}
	
	private void renderOfferTooltip( @NotNull GuiGraphics guiGraphics, int offerIndex, int mouseX, int mouseY )
	{
		guiGraphics.renderTooltip( this.font, this.menu.getOffers( ).get( offerIndex ).stack( ), mouseX, mouseY );
	}
	
	private int getOfferAt( double mouseX, double mouseY )
	{
		int listX = this.leftPos + Consts.LIST_X;
		int listY = this.topPos + Consts.LIST_Y;
		
		double localX = mouseX - listX;
		double localY = mouseY - listY;
		if( localX < 0 || localX >= Consts.LIST_WIDTH || localY < 0 ) return -1;
		
		int row = ( int )( localY / Consts.ENTRY_STEP );
		if( row < 0 || row >= Consts.VISIBLE_ENTRIES ) return -1;
		if( localY - row * Consts.ENTRY_STEP >= Consts.ENTRY_HEIGHT ) return -1;
		
		int position = this.scrollOffset + row;
		if( position >= this.filteredOffers.size( ) ) return -1;
		return this.filteredOffers.get( position );
	}
	
	@Override
	public boolean mouseClicked( double mouseX, double mouseY, int button )
	{
		if( button == GLFW.GLFW_MOUSE_BUTTON_LEFT )
		{
			int offerIndex = this.getOfferAt( mouseX, mouseY );
			if( offerIndex >= 0 )
			{
				if( this.selectedOffer != offerIndex )
				{
					this.selectedOffer = offerIndex;
					this.quantity = 1;
				}
				if( this.searchBox != null ) this.searchBox.setFocused( false );
				return true;
			}
			if( this.searchBox != null && !this.searchBox.isMouseOver( mouseX, mouseY ) ) this.searchBox.setFocused( false );
		}
		return super.mouseClicked( mouseX, mouseY, button );
	}
	
	@Override
	public boolean mouseScrolled( double mouseX, double mouseY, double delta )
	{
		int listX = this.leftPos + Consts.LIST_X;
		int listY = this.topPos + Consts.LIST_Y;
		int listHeight = Consts.VISIBLE_ENTRIES * Consts.ENTRY_STEP - Consts.ENTRY_SPACING;
		
		if( mouseX >= listX && mouseX < listX + Consts.LIST_WIDTH && mouseY >= listY && mouseY < listY + listHeight )
		{
			int step = ( int )Math.signum( delta );
			if( step != 0 ) this.scrollOffset = Math.max( 0, Math.min( this.maxScroll, this.scrollOffset - step ) );
			return true;
		}
		return super.mouseScrolled( mouseX, mouseY, delta );
	}
	
	@Override
	public boolean keyPressed( int keyCode, int scanCode, int modifiers )
	{
		if( this.searchBox != null && this.searchBox.isFocused( ) )
		{
			if( keyCode == GLFW.GLFW_KEY_ESCAPE )
			{
				this.searchBox.setFocused( false );
				return true;
			}
			if( this.searchBox.keyPressed( keyCode, scanCode, modifiers ) ) return true;
			return true;
		}
		return super.keyPressed( keyCode, scanCode, modifiers );
	}
	
	@NotNull
	private static String formatPrice( long price )
	{
		return String.format( Locale.ROOT, "%,d", price );
	}
	
	public static class Colors
	{
		public static final int TEXT = 0xFFFFFF;
		public static final int MUTED = 0xA0A0A0;
		public static final int PRICE = 0xFFFF80;
		public static final int BORDER = 0xFFFFFFFF;
		public static final int ROW_BG = 0x40000000;
		public static final int ROW_HOVER = 0x60FFFFFF;
		public static final int ROW_SELECTED = 0x806666FF;
		public static final int SCROLL_TRACK = 0x80333333;
		public static final int SCROLL_THUMB = 0xFFAAAAAA;
	}
	
	public static class Consts
	{
		public static final int VISIBLE_ENTRIES = 6;
		
		public static final int ENTRY_HEIGHT = 17;
		public static final int ENTRY_SPACING = 1;
		public static final int ENTRY_STEP = 18;
		
		public static final int LIST_X = 5;
		public static final int LIST_Y = 15;
		public static final int LIST_WIDTH = 102;
		
		public static final int SCROLLBAR_X = 112;
		public static final int SCROLLBAR_WIDTH = 8;
		public static final int CONTENT_X = 144;
		public static final int CONTENT_WIDTH = 104;
		public static final int SEARCH_Y = 14;
		public static final int QUANTITY_Y = 38;
		public static final int PRICE_Y = 62;
		public static final int TOTAL_Y = 74;
		public static final int BUTTON_Y = 92;
		public static final int BUTTON_HEIGHT = 18;
	}
}
