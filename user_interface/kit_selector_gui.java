package user_interface;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import core.arena_kit;
import core.player_data;
import core.arena_kit.arena_kit_type;
import plugin.main_ffa;
import utils.item_utils;

public class kit_selector_gui {
	public static final String inventory_name = ChatColor.DARK_GRAY + "Cambiar Kit - %player_name%";

	public ItemStack background_main_item;
	public ItemStack background_deco_item;
	
	public kit_selector_gui() {
		background_main_item = item_utils.get_item(Material.GRAY_STAINED_GLASS_PANE, 1, " ", null, null, null);
		background_deco_item = item_utils.get_item(Material.GREEN_STAINED_GLASS_PANE, 1, " ", null, null, null);
	}
	
	public void
	show_player_kit_selector_gui(Player player, player_data data) {
		int inventory_size = 9 * 6;
		Inventory inventory = main_ffa.instance.getServer().createInventory(new kit_selector_inventory_holder(), inventory_size, inventory_name.replace("%player_name%", data.name));

		for(byte i = 0; i < inventory_size; i++) {
			inventory.setItem(i, background_main_item);
		}

		inventory.setItem(0,  background_deco_item);
		inventory.setItem(1,  background_deco_item);
		inventory.setItem(9,  background_deco_item);

		inventory.setItem(7,  background_deco_item);
		inventory.setItem(8,  background_deco_item);
		inventory.setItem(19, background_deco_item);
		
		inventory.setItem(36, background_deco_item);
		inventory.setItem(45, background_deco_item);
		inventory.setItem(46, background_deco_item);

		inventory.setItem(44, background_deco_item);
		inventory.setItem(52, background_deco_item);
		inventory.setItem(53, background_deco_item);

		final String[] kit_selection_lore 		 = new String[] {ChatColor.GRAY + "Has clic para seleccionar este Kit."};
		final String[] kit_selected_lore 		 = new String[] {ChatColor.GOLD + "Tienes este Kit Seleccionado."};
		final Enchantment[] kit_selected_enchant = new Enchantment[] {Enchantment.ARROW_INFINITE};
		final int[] kit_selected_enchant_level 	 = new int[] { 1 };

		inventory.setItem(11, item_utils.get_item(main_ffa.instance.arena_handler.arena_kit_array[0].editor_kit_icon.getType(), 1, arena_kit.arena_kit_selector_table[0], 
				(data.final_kit_type.equals(arena_kit_type.BLUE_KIT)) ? kit_selected_lore : kit_selection_lore, 
				(data.final_kit_type.equals(arena_kit_type.BLUE_KIT)) ? kit_selected_enchant : null, 
				(data.final_kit_type.equals(arena_kit_type.BLUE_KIT)) ? kit_selected_enchant_level : null, ItemFlag.values()));

		inventory.setItem(15, item_utils.get_item(main_ffa.instance.arena_handler.arena_kit_array[1].editor_kit_icon.getType(), 1, arena_kit.arena_kit_selector_table[1], 
				(data.final_kit_type.equals(arena_kit_type.GRAY_KIT)) ? kit_selected_lore : kit_selection_lore, 
				(data.final_kit_type.equals(arena_kit_type.GRAY_KIT)) ? kit_selected_enchant : null, 
				(data.final_kit_type.equals(arena_kit_type.GRAY_KIT)) ? kit_selected_enchant_level : null, ItemFlag.values()));
		
		inventory.setItem(13, item_utils.get_item(main_ffa.instance.arena_handler.arena_kit_array[2].editor_kit_icon.getType(), 1, arena_kit.arena_kit_selector_table[2], 
				(data.final_kit_type.equals(arena_kit_type.GREEN_KIT)) ? kit_selected_lore : kit_selection_lore, 
				(data.final_kit_type.equals(arena_kit_type.GREEN_KIT)) ? kit_selected_enchant : null, 
				(data.final_kit_type.equals(arena_kit_type.GREEN_KIT)) ? kit_selected_enchant_level : null, ItemFlag.values()));

		inventory.setItem(28, item_utils.get_item(main_ffa.instance.arena_handler.arena_kit_array[3].editor_kit_icon.getType(), 1, arena_kit.arena_kit_selector_table[3], 
				(data.final_kit_type.equals(arena_kit_type.PURPLE_KIT)) ? kit_selected_lore : kit_selection_lore, 
				(data.final_kit_type.equals(arena_kit_type.PURPLE_KIT)) ? kit_selected_enchant : null, 
				(data.final_kit_type.equals(arena_kit_type.PURPLE_KIT)) ? kit_selected_enchant_level : null, ItemFlag.values()));

		inventory.setItem(30, item_utils.get_item(main_ffa.instance.arena_handler.arena_kit_array[4].editor_kit_icon.getType(), 1, arena_kit.arena_kit_selector_table[4], 
				(data.final_kit_type.equals(arena_kit_type.AQUA_KIT)) ? kit_selected_lore : kit_selection_lore, 
				(data.final_kit_type.equals(arena_kit_type.AQUA_KIT)) ? kit_selected_enchant : null, 
				(data.final_kit_type.equals(arena_kit_type.AQUA_KIT)) ? kit_selected_enchant_level : null, ItemFlag.values()));
		
		inventory.setItem(32, item_utils.get_item(main_ffa.instance.arena_handler.arena_kit_array[5].editor_kit_icon.getType(), 1, arena_kit.arena_kit_selector_table[5], 
				(data.final_kit_type.equals(arena_kit_type.YELLOW_KIT)) ? kit_selected_lore : kit_selection_lore, 
				(data.final_kit_type.equals(arena_kit_type.YELLOW_KIT)) ? kit_selected_enchant : null, 
				(data.final_kit_type.equals(arena_kit_type.YELLOW_KIT)) ? kit_selected_enchant_level : null, ItemFlag.values()));

		inventory.setItem(34, item_utils.get_item(Material.ARMOR_STAND,   1, arena_kit.arena_kit_selector_table[6], 
				(data.final_kit_type.equals(arena_kit_type.UNDEFINED_KIT)) ? kit_selected_lore : kit_selection_lore, 
				(data.final_kit_type.equals(arena_kit_type.UNDEFINED_KIT)) ? kit_selected_enchant : null, 
				(data.final_kit_type.equals(arena_kit_type.UNDEFINED_KIT)) ? kit_selected_enchant_level : null, ItemFlag.values()));

		inventory.setItem(49, item_utils.get_item(Material.SPRUCE_DOOR, 1, ChatColor.YELLOW + "Volver a la zona inicial", null, null, null));
		
		player.openInventory(inventory);
	}
	
}
