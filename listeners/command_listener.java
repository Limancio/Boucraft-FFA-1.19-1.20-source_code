package listeners;

import java.util.Map.Entry;
import java.util.UUID;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import core.arena_handler;
import core.player_data;
import editor.magic_stick;
import plugin.config_handler;
import plugin.main_ffa;

public class command_listener implements CommandExecutor {

	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
		if(sender instanceof Player) {
			Player player = (Player) sender;
			if(label.equalsIgnoreCase("editor")) {
				if(args.length > 0) {
					if(args[0].equalsIgnoreCase("stick")) {
						player.getInventory().addItem(magic_stick.get_magic_stick());
						return true;
					} else if(args[0].equalsIgnoreCase("debug")) {
						main_ffa.instance.arena_handler.state 			   = arena_handler.arena_state.ARENA_WARMING_UP;
						main_ffa.instance.arena_handler.next_stage_timer   = 20.0;
						main_ffa.instance.arena_handler.current_stage_time = 20.0;
					} else if(args[0].equalsIgnoreCase("finalize")) {
						main_ffa.instance.arena_handler.state 			   = arena_handler.arena_state.ARENA_ENDING;
						main_ffa.instance.arena_handler.next_stage_timer   = 5.0;
						main_ffa.instance.arena_handler.current_stage_time = 5.0;
					} else if(args[0].equalsIgnoreCase("clear_respawn_array")) {
						main_ffa.instance.arena_handler.player_respawn_location_list.clear();
					} else if(args[0].equalsIgnoreCase("save_config")) {
						 config_handler.save_config();
					} else if(args[0].equalsIgnoreCase("changelog")) {
						 if(player.getInventory().getItemInMainHand() != null && player.getInventory().getItemInMainHand().getType().equals(Material.WRITTEN_BOOK)) {
							 ItemStack item = player.getInventory().getItemInMainHand();
							 BookMeta meta = (BookMeta) item.getItemMeta();
							 
							 config_handler.save_list_changelog(meta.getTitle(), item);
							 main_ffa.changelog_item_list.add(item);
						 }
					}
				} else {
					player.sendMessage(ChatColor.AQUA + "Not yet implemented.");
					return true;
				}
			} else if(label.equalsIgnoreCase("lobby") || label.equalsIgnoreCase("hub") || label.equalsIgnoreCase("home") || label.equalsIgnoreCase("spawn")) {
				player_data data = main_ffa.instance.cache.get(player.getUniqueId());
				player_data.try_to_send_player_to_lobby(player, data);
			} else if(label.equalsIgnoreCase("estadisticas") || label.equalsIgnoreCase("stats") || label.equalsIgnoreCase("stat") || label.equalsIgnoreCase("playerstats")) {
				if(args.length == 0) {
					player_data data = main_ffa.instance.cache.get(player.getUniqueId());
					main_ffa.instance.stadistic_gui.show_player_stadistic_gui(player, data);
				} else {
					String player_name = args[0];
					
					player_data data = null;
					for(Entry<UUID, player_data> it : main_ffa.instance.cache.entrySet()) {
						if(it.getValue().name.equals(player_name)) {
							data = it.getValue();
						}
					}
					
					if(data == null) {
						player_data.load_player_stats(main_ffa.instance.player_data_folder, player_name, data);
					}
					
					if(data != null) {
						main_ffa.instance.stadistic_gui.show_player_stadistic_gui(player, data);
					}
				}
			} else if(label.equalsIgnoreCase("kit") || label.equalsIgnoreCase("kits") || label.equalsIgnoreCase("k") || label.equalsIgnoreCase("editar")) {
				player_data data = main_ffa.instance.cache.get(player.getUniqueId());
				
				main_ffa.instance.kit_selector_gui.show_player_kit_selector_gui(player, data);
			}
		}
		
		return false;
	}

}
