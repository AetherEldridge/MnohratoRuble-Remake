package studio.mnohrato.mnohratoruble.content.item;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import studio.mnohrato.minecraftgroovyconfig.api.GroovyConfigDocument;
import studio.mnohrato.mnohratoruble.config.MRGroovyConfig;
import studio.mnohrato.mnohratoruble.content.container.MoneyChestContainer;

import java.util.List;
import java.util.stream.IntStream;

public class MoneyChestItem extends Item
{
	private static final Component CHEST_TITLE = Component.translatable( "container.mnohratoruble.money_chest" );
	private static final int INVENTORY_SIZE = 27;
	
	public MoneyChestItem( )
	{
		super( new Properties( ).stacksTo( 1 ) );
	}
	
	@NotNull
	@Override
	public InteractionResultHolder< ItemStack > use( @NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand )
	{
		ItemStack itemstack = player.getItemInHand( hand );
		
		if( !level.isClientSide && hand == InteractionHand.MAIN_HAND )
		{
			// 将物品堆栈传递给容器构造方法
			player.openMenu( new SimpleMenuProvider(
				( containerId, playerInventory, player1 ) -> new MoneyChestContainer( containerId, playerInventory, itemstack ),
				CHEST_TITLE
			) );
		}
		
		return InteractionResultHolder.sidedSuccess( itemstack, level.isClientSide( ) );
	}
	
	@Nullable
	@Override
	public ICapabilityProvider initCapabilities( ItemStack stack, @Nullable CompoundTag nbt )
	{
		return new MoneyChestCapabilityProvider( stack );
	}
	
	private static class MoneyChestCapabilityProvider implements ICapabilityProvider
	{
		private final ItemStackHandler itemHandler;
		private final LazyOptional< ItemStackHandler > lazyOptional;
		
		public MoneyChestCapabilityProvider( @NotNull ItemStack stack )
		{
			this.itemHandler = new ItemStackHandler( INVENTORY_SIZE )
			{
				@Override
				public boolean isItemValid( int slot, @NotNull ItemStack stack )
				{
					return stack.getItem( ) instanceof MoneyItem;
				}
				
				@Override
				protected void onContentsChanged( int slot )
				{
					super.onContentsChanged( slot );
					saveToStack( stack );
				}
			};
			
			this.lazyOptional = LazyOptional.of( ( ) -> itemHandler );
			
			// 从NBT加载数据
			if( stack.hasTag( ) && stack.getTag( ).contains( "Inventory" ) ) itemHandler.deserializeNBT( stack.getTag( ).getCompound( "Inventory" ) );
		}
		
		private void saveToStack( @NotNull ItemStack stack )
		{
			CompoundTag tag = stack.getOrCreateTag( );
			tag.put( "Inventory", itemHandler.serializeNBT( ) );
		}
		
		@NotNull
		@Override
		public < T > LazyOptional< T > getCapability( @NotNull net.minecraftforge.common.capabilities.Capability< T > cap, @Nullable Direction side )
		{
			if( cap == ForgeCapabilities.ITEM_HANDLER ) return lazyOptional.cast( );
			return LazyOptional.empty( );
		}
	}
	
	@Override
	public void appendHoverText( @NotNull ItemStack stack, @Nullable Level level, @NotNull List< Component > tooltip, @NotNull TooltipFlag flag )
	{
		super.appendHoverText( stack, level, tooltip, flag );
		if( !( Boolean )( ( GroovyConfigDocument )MRGroovyConfig.getConfig( ).getProperty( "tooltip" ) ).getProperty( "showOnMoneyChest" ) ) return;
		int total = ( int )getTotalValue( stack );
		tooltip.add( Component.translatable( "item.mnohratoruble.money_chest" ) );
		if( total > 0 ) tooltip.add( Component.translatable( "tooltip.mnohratoruble.chest_total", String.format( "%d", total ) ) );
	}
	
	public static double getTotalValue( @NotNull ItemStack stack )
	{
		return stack.getCapability( ForgeCapabilities.ITEM_HANDLER )
			.map( handler -> IntStream.range( 0, handler.getSlots( ) )
				.mapToObj( handler::getStackInSlot )
				.filter( item -> item.getItem( ) instanceof MoneyItem )
				.mapToDouble( item -> ( ( MoneyItem )item.getItem( ) ).getValue( ) * item.getCount( ) )
				.sum( ) )
			.orElse( 0.0 );
	}
}