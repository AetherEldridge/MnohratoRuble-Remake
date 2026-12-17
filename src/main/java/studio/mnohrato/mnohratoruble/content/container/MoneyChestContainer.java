package studio.mnohrato.mnohratoruble.content.container;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;
import studio.mnohrato.mnohratoruble.content.item.MoneyChestItem;
import studio.mnohrato.mnohratoruble.content.item.MoneyItem;
import studio.mnohrato.mnohratoruble.content.register.MRContainers;

public class MoneyChestContainer extends AbstractContainerMenu
{
	private final IItemHandler itemHandler;
	private final ItemStack moneyChestStack;
	private static final int CHEST_SIZE = 27;
	
	// Client
	public MoneyChestContainer( int containerId, Inventory playerInventory, FriendlyByteBuf extraData )
	{
		this( containerId, playerInventory, playerInventory.player.getMainHandItem( ) );
	}
	
	// Server
	public MoneyChestContainer( int containerId, Inventory playerInventory, @NotNull ItemStack chestStack )
	{
		super( MRContainers.MONEY_CHEST.get( ), containerId );
		
		this.moneyChestStack = chestStack;
		
		this.itemHandler = chestStack.getCapability( ForgeCapabilities.ITEM_HANDLER ).orElseGet( ( ) -> new ItemStackHandler( CHEST_SIZE )
		{
			@Override
			public boolean isItemValid( int slot, @NotNull ItemStack stack )
			{
				return stack.getItem( ) instanceof MoneyItem;
			}
		} );
		
		for( int row = 0; row < 3; row++ )
		{
			for( int col = 0; col < 9; col++ )
			{
				this.addSlot( new SlotItemHandler( itemHandler, col + row * 9, 8 + col * 18, 18 + row * 18 )
				{
					@Override
					public boolean mayPlace( @NotNull ItemStack stack )
					{
						return stack.getItem( ) instanceof MoneyItem;
					}
					
					@Override
					public void setChanged( )
					{
						super.setChanged( ); if( itemHandler instanceof ItemStackHandler handler ) chestStack.getOrCreateTag( ).put( "Inventory", handler.serializeNBT( ) );
					}
				} );
			}
		}
		
		for( int row = 0; row < 3; row++ )
			for( int col = 0; col < 9; col++ )
				this.addSlot( new Slot( playerInventory, col + row * 9 + 9, 8 + col * 18, 86 + row * 18 ) );
		
		for( int col = 0; col < 9; col++ ) this.addSlot( new Slot( playerInventory, col, 8 + col * 18, 144 ) );
	}
	
	@NotNull
	@Override
	public ItemStack quickMoveStack( @NotNull Player player, int index )
	{
		ItemStack itemstack = ItemStack.EMPTY; Slot slot = this.slots.get( index );
		
		if( slot != null && slot.hasItem( ) )
		{
			ItemStack itemstack1 = slot.getItem( ); itemstack = itemstack1.copy( );
			
			if( index < CHEST_SIZE )
			{
				if( !this.moveItemStackTo( itemstack1, CHEST_SIZE, this.slots.size( ), true ) ) return ItemStack.EMPTY;
			}
			else
			{
				if( itemstack1.getItem( ) instanceof MoneyItem )
				{
					if( !this.moveItemStackTo( itemstack1, 0, CHEST_SIZE, false ) ) return ItemStack.EMPTY;
				}
				else return ItemStack.EMPTY;
			}
			
			if( itemstack1.isEmpty( ) ) slot.set( ItemStack.EMPTY );
			else slot.setChanged( );
		}
		
		return itemstack;
	}
	
	@Override
	public boolean stillValid( @NotNull Player player )
	{
		// 检查玩家手持的物品是否还是钱箱
		ItemStack mainHand = player.getMainHandItem( ); ItemStack offHand = player.getOffhandItem( );
		
		return ( mainHand.getItem( ) instanceof MoneyChestItem && mainHand.getCount( ) > 0 && mainHand == moneyChestStack ) ||
		       ( offHand.getItem( ) instanceof MoneyChestItem && offHand.getCount( ) > 0 && offHand == moneyChestStack );
	}
	
	// 添加一个方法来获取物品处理器
	public IItemHandler getItemHandler( )
	{
		return itemHandler;
	}
}