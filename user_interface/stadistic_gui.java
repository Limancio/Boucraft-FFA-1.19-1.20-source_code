package user_interface;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import core.arena_kit;
import core.player_data;
import core.player_data.player_stadistics;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import plugin.main_ffa;
import utils.item_utils;

public class stadistic_gui {
	public static final String inventory_name = ChatColor.DARK_GRAY + "Estadísticas - %player_name%";

	public ItemStack background_cyan_item;
	public ItemStack background_blue_item;
	
	public stadistic_gui() {
		background_cyan_item = item_utils.get_item(Material.CYAN_STAINED_GLASS_PANE, 1, " ", null, null, null);
		background_blue_item = item_utils.get_item(Material.BLUE_STAINED_GLASS_PANE, 1, " ", null, null, null);
	}
	
	@SuppressWarnings("deprecation")
	public static void
	share_player_stadistic(Player player, player_data player_data) {
		TextComponent component = new TextComponent(main_ffa.BROADCAST_MESSAGE_PREFIX + ChatColor.WHITE + player.getName() + ChatColor.GRAY + " Ha compartido sus estadísticas. Has clic para ver.");
		component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(ChatColor.GREEN + "Has clic para ver las estadisticas del Jugador.").create()));
		component.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/estadisticas " + player.getName()));
		
		for(Player p : Bukkit.getOnlinePlayers()) {
			p.spigot().sendMessage(component);
		}
	}
	
	public void
	show_player_stadistic_gui(Player player, player_data player_data) {
		int inventory_size = 9 * 6;
		Inventory inventory = main_ffa.instance.getServer().createInventory(new stadistic_inventory_holder(), inventory_size, inventory_name.replace("%player_name%", player_data.name));

		for(byte i = 0; i < inventory_size; i++) {
			inventory.setItem(i, background_cyan_item);
		}

		inventory.setItem(0,  background_blue_item);
		inventory.setItem(8,  background_blue_item);
		inventory.setItem(45, background_blue_item);
		inventory.setItem(53, background_blue_item);
		
		player_stadistics stats = player_data.stats;
		float stat_kd_ratio = (stats.global_death_count > 0) ? (float) (stats.global_kill_count) / (float) (stats.global_death_count) : stats.global_kill_count;
		
		inventory.setItem(13, item_utils.get_item(Material.GOLD_BLOCK,   1, ChatColor.GOLD      + "1er Puesto: " + ChatColor.WHITE + stats.global_arena_end_first_count, null, null, null));
		inventory.setItem(23, item_utils.get_item(Material.IRON_BLOCK,   1, ChatColor.WHITE     + "2do Puesto: " + ChatColor.WHITE + stats.global_arena_end_second_count, null, null, null));
		inventory.setItem(21, item_utils.get_item(Material.COPPER_BLOCK, 1, ChatColor.GRAY      + "3er Puesto: " + ChatColor.WHITE + stats.global_arena_end_third_count, null, null, null));
		inventory.setItem(22, item_utils.get_item(Material.COAL_BLOCK,   1, ChatColor.DARK_GRAY + "4to Puesto: " + ChatColor.WHITE + stats.global_arena_end_almost_count, null, null, null));
		
		inventory.setItem(10, item_utils.get_item(Material.WOODEN_SWORD, 1, ChatColor.GRAY + "Arenas Jugadas: " + ChatColor.WHITE + stats.global_arena_played_count, null, null, null));
		inventory.setItem(19, item_utils.get_item(Material.EMERALD,      1, ChatColor.GRAY + "Puntos Ganados: " + ChatColor.WHITE + stats.global_arena_point_count, null, null, null));

		inventory.setItem(16, item_utils.get_item(Material.WARPED_SIGN,  1, ChatColor.GRAY + "Global K/D/A: "   + ChatColor.WHITE + stats.global_kill_count + "/" + stats.global_death_count + "/" + stats.global_assist_count, null, null, null));
		inventory.setItem(25, item_utils.get_item(Material.CRIMSON_SIGN, 1, ChatColor.GRAY + "K/D Ratio: " + ((stat_kd_ratio > 1.0) ? ChatColor.DARK_GREEN : ChatColor.WHITE) + String.format("%.2f", stat_kd_ratio), null, null, null));

		inventory.setItem(37, item_utils.get_item(Material.IRON_SWORD, 1, arena_kit.arena_kit_name_table[0] + " K/D/A: " + 
				ChatColor.WHITE + stats.blue_kit_stats.kill_count + "/" + stats.blue_kit_stats.death_count + "/" + stats.blue_kit_stats.assist_count, null, null, null));
		
		inventory.setItem(38, item_utils.get_item(Material.BOW, 1, arena_kit.arena_kit_name_table[1] + " K/D/A: " + 
				ChatColor.WHITE + stats.green_kit_stats.kill_count + "/" + stats.green_kit_stats.death_count + "/" + stats.green_kit_stats.assist_count, null, null, null));
		
		inventory.setItem(39, item_utils.get_item(Material.SHIELD, 1, arena_kit.arena_kit_name_table[2] + " K/D/A: " + 
				ChatColor.WHITE + stats.gray_kit_stats.kill_count + "/" + stats.gray_kit_stats.death_count + "/" + stats.gray_kit_stats.assist_count, null, null, null));
		
		inventory.setItem(40, item_utils.get_item(Material.SPLASH_POTION, 	 1, arena_kit.arena_kit_name_table[3] + " K/D/A: " + 
				ChatColor.WHITE + stats.purple_kit_stats.kill_count + "/" + stats.purple_kit_stats.death_count + "/" + stats.purple_kit_stats.assist_count, null, null, null));
		
		inventory.setItem(41, item_utils.get_item(Material.TRIDENT, 		 1, arena_kit.arena_kit_name_table[4] + " K/D/A: " + 
				ChatColor.WHITE + stats.aqua_kit_stats.kill_count + "/" + stats.aqua_kit_stats.death_count + "/" + stats.aqua_kit_stats.assist_count, null, null, null));
		
		inventory.setItem(42, item_utils.get_item(Material.CROSSBOW, 		 1, arena_kit.arena_kit_name_table[5] + " K/D/A: " + 
				ChatColor.WHITE + stats.yellow_kit_stats.kill_count + "/" + stats.yellow_kit_stats.death_count + "/" + stats.yellow_kit_stats.assist_count, null, null, null));
		
		inventory.setItem(43, item_utils.get_item(Material.TOTEM_OF_UNDYING, 1, ChatColor.GRAY + "Mayor Racha de Eliminaciones: " + ChatColor.WHITE + stats.global_arena_highest_streak_count, null, null, null));

		if(player.getName().equals(player_data.name)) {
			inventory.setItem(49, item_utils.get_item(Material.OAK_SIGN, 1, ChatColor.YELLOW + "¡Compartir Estadísticas en el Chat!", null, null, null));
		}
		
		player.openInventory(inventory);
	}
	
}
