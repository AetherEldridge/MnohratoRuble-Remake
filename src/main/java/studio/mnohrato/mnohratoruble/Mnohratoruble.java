package studio.mnohrato.mnohratoruble;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

@Mod(
	value = Mnohratoruble.MOD_ID
)
public class Mnohratoruble
{
	public static final String MOD_ID = "mnohratoruble";
	private static final Logger LOGGER = LogUtils.getLogger( );
	
	public Mnohratoruble( @NotNull FMLJavaModLoadingContext ctx )
	{
		IEventBus modEventBus = ctx.getModEventBus( );
		ctx.registerConfig( ModConfig.Type.COMMON, Config.spec( ) );
	}
}
