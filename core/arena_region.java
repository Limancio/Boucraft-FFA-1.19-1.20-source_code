package core;

import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;

public class arena_region {
	public Location location;
	public String name;
	public region_type type;
	
	public static enum region_type {
		HILLS_REGION,
		TOWER_REGION,
		PLAINS_REGION,
		CAVE_REGION,
		
		UNDEFINED_REGION,
	}

	public static Color arena_region_color_table[] = {
    		Color.AQUA,
    		Color.GRAY,
    		Color.GREEN,
    		Color.MAROON,

    		Color.WHITE,
    };
	
	public static String arena_region_editor_name_table[] = {
		ChatColor.DARK_GREEN + "⊼ Hills",
		ChatColor.GRAY 		 + "◇ Tower",
		ChatColor.GREEN 	 + "⊽ Plains",
		ChatColor.DARK_GRAY  + "⊻ Cave",
    };
	
	public static String arena_region_name_table[] = {
		ChatColor.DARK_GREEN + "⊼",
		ChatColor.GRAY 		 + "◇", 
		ChatColor.GREEN 	 + "⊽",
		ChatColor.DARK_GRAY  + "⊻",

		ChatColor.WHITE  + "✥", 
    };
}
