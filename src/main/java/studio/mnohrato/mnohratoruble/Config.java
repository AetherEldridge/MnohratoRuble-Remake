package studio.mnohrato.mnohratoruble;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(
	modid = Mnohratoruble.MOD_ID,
	bus = Mod.EventBusSubscriber.Bus.MOD
)
public class Config
{
	private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder( );
	
	private static final ForgeConfigSpec SPEC = BUILDER.build( );
	
	public static ForgeConfigSpec spec( )
	{
		return SPEC;
	}
	
	@SubscribeEvent
	static void onLoad( ModConfigEvent event )
	{ }
}
