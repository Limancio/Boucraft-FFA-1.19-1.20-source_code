package editor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class magic_stick {
	public static String MAGIC_STICK_NAME = ChatColor.GOLD + "Editor Stick";
	
	public static enum stick_mode {
			SET_JOIN_LOCATION,
	
			// @NOTE(Liman1): Important this order must match with region_type.
			SET_RESPAWN_HILLS_REGION_LOCATION,
			SET_RESPAWN_TOWER_REGION_LOCATION, 
			SET_RESPAWN_PLAINS_REGION_LOCATION,
			SET_RESPAWN_CAVE_REGION_LOCATION,
			
			// @NOTE(Liman1): Important this order must match with arena_kit_type.
			SET_BLUE_KIT_LOCATION,
			SET_GRAY_KIT_LOCATION,
			SET_GREEN_KIT_LOCATION,
			SET_PURPLE_KIT_LOCATION,
			SET_AQUA_KIT_LOCATION,
			SET_YELLOW_KIT_LOCATION,
			SET_RANDOM_KIT_LOCATION,

			// @NOTE(Liman1): Important this order must match with arena_region_type.
			SET_HILLS_REGION_LOCATION,
			SET_TOWER_REGION_LOCATION,
			SET_PLAINS_REGION_LOCATION,
			SET_CAVE_REGION_LOCATION,

			SET_LOOT_JAR_LOCATION,
			
			SET_NPC_STADISTICS_LOCATION,
			SET_PLAYER_STADISTICS_LOCATION,
			SET_ARENA_WINNER_LOCATION,
			SET_ARENA_SECOND_LOCATION,
			SET_ARENA_THIRD_LOCATION,
			SET_ARENA_ALMOST_LOCATION,
			SET_ARENA_SCOREBOARD_LOCATION,
			SET_ARENA_NO_WINNER_LOCATION,
			
			SET_ARENA_TOP_FIRST_LOCATION,
			SET_ARENA_TOP_SECOND_LOCATION,
			SET_ARENA_TOP_THIRD_LOCATION,
			SET_ARENA_TOP_ALMOST_LOCATION,
			
			SET_ARENA_TOP_BLUE_KIT_LOCATION,
			SET_ARENA_TOP_GRAY_KIT_LOCATION,
			SET_ARENA_TOP_GREEN_KIT_LOCATION,
			SET_ARENA_TOP_PURPLE_KIT_LOCATION,
			SET_ARENA_TOP_AQUA_KIT_LOCATION,
			SET_ARENA_TOP_YELLOW_KIT_LOCATION,
			SET_ARENA_TOP_RANDOM_KIT_LOCATION,
	}
	
	public static final String[] stick_mode_name_table = {
			"Player Join",

			"Spawn Colinas",
			"Spawn Construcciones",
			"Spawn Llanuras",
			"Spawn Cuevas",

			"Kit Sword",
			"Kit Shield",
			"Kit Bow",
			"Kit Potion",
			"Kit Trident",
			"Kit Hunter",
			"Kit Random",
			
			"Portal Hills",
			"Portal Tower",
			"Portal Plains",
			"Portal Cave",

			"Loot Jar",

			"NPC Stats",
			"Player Stats",
			"Player Winner",
			"Player Second",
			"Player Third",
			"Player Almost",
			"Arena Scoreboard",
			"Player No Winner",

			"Top First",
			"Top Second",
			"Top Third",
			"Top Almost",
			"Top Blue Kit",
			"Top Gray Kit",
			"Top Green Kit",
			"Top Purple Kit",
			"Top Aqua Kit",
			"Top Yellow Kit",
			"Top Random Kit",
	};
	
	public static final ChatColor[] stick_mode_color_table = {
			ChatColor.BLACK,

			ChatColor.DARK_GREEN,
			ChatColor.GRAY,
			ChatColor.GREEN,
			ChatColor.DARK_GRAY,

			ChatColor.BLUE,
			ChatColor.GRAY,
			ChatColor.GREEN,
			ChatColor.DARK_PURPLE,
			ChatColor.AQUA,
			ChatColor.YELLOW,
			ChatColor.WHITE,
			
			ChatColor.DARK_GREEN,
			ChatColor.GRAY,
			ChatColor.GREEN,
			ChatColor.DARK_GRAY,

			ChatColor.GOLD,
			
			ChatColor.BLUE,
			ChatColor.BLUE,
			ChatColor.GOLD,
			ChatColor.WHITE,
			ChatColor.GRAY,
			ChatColor.DARK_RED,
			ChatColor.GOLD,
			ChatColor.BOLD,

			ChatColor.GOLD,
			ChatColor.GRAY,
			ChatColor.YELLOW,
			ChatColor.DARK_GRAY,
			ChatColor.BLUE,
			ChatColor.GRAY,
			ChatColor.GREEN,
			ChatColor.DARK_PURPLE,
			ChatColor.AQUA,
			ChatColor.YELLOW,
			ChatColor.WHITE,
	};

	public static stick_mode get_stick_mode(ItemStack item) {
		stick_mode mode;
		
		ItemMeta meta = item.getItemMeta();
		@SuppressWarnings("unchecked")
		Entry<Enchantment, Integer> entry = (Entry<Enchantment, Integer>) meta.getEnchants().entrySet().toArray()[0];
		
		int mode_index = entry.getValue();
		mode = stick_mode.values()[mode_index];
		
		return(mode);
	}
	
	public static void update_stick_mode(ItemStack item, int count) {
		if(is_current_item_a_magic_stick(item)) {
			ItemMeta   meta = item.getItemMeta();
			stick_mode mode = get_stick_mode(item);
			
			int mode_index = mode.ordinal();
			int next_mode  = (mode_index + count);
			
			if(next_mode < 0) next_mode = stick_mode.values().length - 1;
			else 			  next_mode = next_mode % stick_mode.values().length;
			
			List<String> lore_list = new ArrayList<>();
			lore_list.add(ChatColor.GRAY + "Shift+RClick UP - Shift+LClick DOWN.");
			lore_list.add(" ");
			
			for(stick_mode it : stick_mode.values()) {
				if(it.ordinal() == next_mode) {
					lore_list.add(ChatColor.GOLD + "  >> " + stick_mode_color_table[next_mode] + "§l" + stick_mode_name_table[next_mode]);
				} else {
					lore_list.add(ChatColor.GRAY + "     " + "§o" + stick_mode_name_table[it.ordinal()]);
				}
			}
			
			meta.setLore(lore_list);
			meta.addEnchant(Enchantment.DURABILITY, next_mode, true);
			
			item.setItemMeta(meta);
		}
	}
	
	public static ItemStack get_magic_stick() {
		ItemStack item = new ItemStack(Material.STICK, 1);
		ItemMeta meta = item.getItemMeta();
		
		meta.setDisplayName(MAGIC_STICK_NAME);

		meta.addEnchant(Enchantment.DURABILITY, 1, true);
		meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
		item.setItemMeta(meta);
		
		update_stick_mode(item, 0);
		return(item);
	}

	public static boolean is_current_item_a_magic_stick(ItemStack item) {
		boolean result = false;
		if(item.hasItemMeta() && item.getItemMeta().getDisplayName().equals(MAGIC_STICK_NAME)) {
			result = true;
		}
		
		return(result);
	}
	
	public static boolean is_holding_magic_stick(Player player) {
		boolean result = false;
		if(player.isOp() && player.getEquipment().getItemInMainHand() != null) {
			ItemStack item_in_hand = player.getEquipment().getItemInMainHand();
			result = is_current_item_a_magic_stick(item_in_hand);
		}

		return(result);
	}

}
