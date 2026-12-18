package studio.mnohrato.mnohratoruble.content.register;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import studio.mnohrato.mnohratoruble.MnohratoRuble;
import studio.mnohrato.mnohratoruble.content.container.MoneyChestContainer;
import studio.mnohrato.mnohratoruble.content.container.TradingTableContainer;

public class MRContainers
{
	public static final DeferredRegister< MenuType< ? > > CONTAINERS = MnohratoRuble.dr( ForgeRegistries.MENU_TYPES );
	
	public static final RegistryObject< MenuType< MoneyChestContainer > > MONEY_CHEST;
	public static final RegistryObject< MenuType< TradingTableContainer > > TRADING_TABLE;
	
	static
	{
		MONEY_CHEST = CONTAINERS.register( "money_chest", ( ) -> IForgeMenuType.create( MoneyChestContainer::new ) );
		TRADING_TABLE = CONTAINERS.register( "trading_table", ( ) -> IForgeMenuType.create( TradingTableContainer::new ) );
	}
}
