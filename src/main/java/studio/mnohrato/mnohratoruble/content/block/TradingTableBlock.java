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

package studio.mnohrato.mnohratoruble.content.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import studio.mnohrato.mnohratoruble.content.container.TradingTableContainer;
import studio.mnohrato.mnohratoruble.market.MarketManager;
import studio.mnohrato.mnohratoruble.market.TradeOffer;

import java.util.List;

public class TradingTableBlock extends Block
{
	private static final Component TITLE = Component.translatable( "container.mnohratoruble.trading_table" );
	
	public TradingTableBlock( Properties properties )
	{
		super( properties );
	}
	
	@NotNull
	@Override
	public InteractionResult use(
		@NotNull BlockState state,
		@NotNull Level level,
		@NotNull BlockPos pos,
		@NotNull Player player,
		@NotNull InteractionHand hand,
		@NotNull BlockHitResult hit
	)
	{
		if( !level.isClientSide && player instanceof ServerPlayer serverPlayer )
		{
			List< TradeOffer > offers = MarketManager.getOffers( );
			NetworkHooks.openScreen(
				serverPlayer,
				new SimpleMenuProvider(
					( containerId, inventory, ignored ) -> new TradingTableContainer( containerId, inventory, pos, offers ),
					TITLE
				),
				buffer -> {
					buffer.writeBlockPos( pos );
					TradingTableContainer.writeOffers( buffer, offers );
				}
			);
		}
		
		return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
	}
}
