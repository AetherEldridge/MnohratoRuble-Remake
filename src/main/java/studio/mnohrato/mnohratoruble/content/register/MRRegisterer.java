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

package studio.mnohrato.mnohratoruble.content.register;

import net.minecraftforge.eventbus.api.IEventBus;

public class MRRegisterer
{
	public static void register( IEventBus bus )
	{
		MRBlocks.BLOCKS.register( bus );
		
		MRItems.ITEMS.register( bus );
		
		MRContainers.CONTAINERS.register( bus );
		
		MRTabs.TABS.register( bus );
	}
}
