package core;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

import listeners.event_listener;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.util.Vector;

import core.arena_kit.arena_kit_type;
import core.arena_region.region_type;
import me.filoghost.holographicdisplays.api.hologram.Hologram;
import me.filoghost.holographicdisplays.api.hologram.VisibilitySettings;
import me.filoghost.holographicdisplays.api.hologram.VisibilitySettings.Visibility;
import plugin.main_ffa;
import utils.item_utils;
public class player_data {
	public class kit_stadistics {
		public int kill_count   = 0;
		public int assist_count = 0;
		public int death_count  = 0;
	}

	public class game_stadistics {
		public boolean playing  = false;
		public int global_kit_type_used = 0;
		
		public int kill_count	= 0;
		public int assist_count = 0;
		public int death_count  = 0;

		public int point_count = 0;
		public int kill_streak = 0;
		public int highest_kill_streak = 0;
		
		public int advancement_no_shield_kills = 0;
		public int advancement_sword_kills	   = 0;
		public int advancement_turtle_kills    = 0;
	}
	
	public class player_stadistics {
		public int global_kill_count   		 = 0;
		public int global_assist_count 		 = 0; 
		public int global_death_count  		 = 0;
		
		public int global_arena_played_count = 0;
		public int global_arena_point_count  = 0;
		
		public int global_arena_end_first_count  = 0;
		public int global_arena_end_second_count = 0;
		public int global_arena_end_third_count  = 0;
		public int global_arena_end_almost_count = 0;
		public int global_arena_highest_streak_count = 0;

		public game_stadistics current_stats = new game_stadistics();
		
		public kit_stadistics blue_kit_stats   = new kit_stadistics();
		public kit_stadistics gray_kit_stats   = new kit_stadistics();
		public kit_stadistics green_kit_stats  = new kit_stadistics();
		public kit_stadistics purple_kit_stats = new kit_stadistics();
		public kit_stadistics aqua_kit_stats   = new kit_stadistics();
		public kit_stadistics yellow_kit_stats = new kit_stadistics();
		
		public kit_stadistics random_kit_stats = new kit_stadistics();
	}
	
	public String name = null;
	public region_type first_spawn_region_type = region_type.UNDEFINED_REGION;
	public arena_kit_type kit_type 			   = arena_kit_type.UNDEFINED_KIT;
	public arena_kit_type final_kit_type       = arena_kit_type.UNDEFINED_KIT;
	
	public player_stadistics stats = null;
	public Hologram hologram  	   = null;

	public damager_log_info assist_array[] = new damager_log_info[3];
	public long change_kit_timer    = 0L;
	public long select_region_timer = 0L;
	public long death_timer		    = 0L;
	public long death_respawn_timer = 0L;

	public long back_to_lobby_timer = 0;
	public Location back_to_lobby_initial_location = null; 

	// @NOTE(Liman1): Used for item menu.
	public boolean    change_kit_active            = false;
	public Vector     change_kit_player_direction  = null;
	public Location   change_kit_player_location   = null;
	
	// public EntityItem change_kit_menu_item_array[] = new EntityItem[arena_kit.arena_kit_name_table.length];
	public Hologram change_kit_item_hologram[] = null;
	
	public player_data(String player_name) {
		this.name  = player_name;
		this.stats = new player_stadistics(); 
		
		for(int i = 0; i < assist_array.length; i++) {
			assist_array[i] = new damager_log_info();
		}
		
		change_kit_item_hologram = new Hologram[arena_kit.arena_kit_name_table.length];
	}

	// @NOTE(Liman1): Used in advancements and kills reward.
	public static final int INCREMENT_KILL_STAT   = 0x01;
	public static final int INCREMENT_ASSIST_STAT = 0x02;
	public static final int PLAYER_DEATH_STAT     = 0x04;
	
	public static final int REWARD_KILL_COUNT   = 2;
	public static final int REWARD_ASSIST_COUNT = 1;
	
	public static void try_to_send_player_to_lobby(Player player, player_data data) {
		boolean ignore_lobby = false;
		
		if(player.getFallDistance() > 1.0) {
			ignore_lobby = true;
		} else {
			for(int i = 0; i < data.assist_array.length; i++) {
				if(data.assist_array[i].player_id != null && (main_ffa.instance.arena_handler.elapsed_ticks - data.assist_array[i].last_damage_time) < 20 * 5) {
					ignore_lobby = true;
				}
			}
		}
		
		if(ignore_lobby == false) {
			if(player.isInvulnerable() == false 
					&& data.death_respawn_timer != 0 
					&& (main_ffa.instance.arena_handler.elapsed_ticks - data.death_respawn_timer) > 20 * 10) {
				player.sendMessage(ChatColor.GRAY+""+ChatColor.ITALIC+"[Arena FFA]: Volviendo a la zona inicial...");
				
				data.back_to_lobby_timer 			= main_ffa.instance.arena_handler.elapsed_ticks;
				data.back_to_lobby_initial_location = player.getLocation();
			} else {
				if(player.isInvulnerable()) {
					data.death_timer = -1;
					player_data.close_client_menu(player, data);
				}
				
				data.death_respawn_timer = 0L;
				arena_kit.set_kit_to_player(player, data);
				player_data.update_player_stats_display(player, data);

				player.sendMessage(ChatColor.GRAY+""+ChatColor.ITALIC+"[Arena FFA]: Has regresado al lobby.");
				player.teleport(main_ffa.instance.arena_handler.player_join_location);
			}
		} else {
			player.sendMessage(ChatColor.GRAY+""+ChatColor.ITALIC+"[Arena FFA]: No puedes ir a la zona inicial estando en combate.");
		}
	}
	
	public static float get_player_current_kdratio(player_data data) {
		float stat_kd_ratio = (data.stats.current_stats.death_count > 0) ? (float) (data.stats.current_stats.kill_count) / (float) (data.stats.current_stats.death_count) : data.stats.current_stats.kill_count;
		return(stat_kd_ratio);
	}
	
	public static void update_player_stats_display(Player player, player_data data) {
		if(main_ffa.instance.arena_handler.player_stadistics_location == null) {
			return;
		}
		
		if(data.hologram == null) {
			data.hologram = main_ffa.hd_api.createHologram(main_ffa.instance.arena_handler.player_stadistics_location);
			VisibilitySettings visibilitySettings = data.hologram.getVisibilitySettings();
			
			visibilitySettings.setGlobalVisibility(Visibility.HIDDEN);
			visibilitySettings.setIndividualVisibility(player, Visibility.VISIBLE);
		} else {
			data.hologram.getLines().clear();
		}
		
		float stat_kd_ratio = (data.stats.global_death_count > 0) ? (float) (data.stats.global_kill_count) / (float) (data.stats.global_death_count) : data.stats.global_kill_count;
		
		data.hologram.getLines().appendText("§n§6Estadísticas de " + "§e" +player.getName());
		data.hologram.getLines().appendText("");
		data.hologram.getLines().appendText("§e§nArena FFA");
		data.hologram.getLines().appendText("§7Jugadas: §f" + data.stats.global_arena_played_count);
		data.hologram.getLines().appendText("§7Victorias: §f" + data.stats.global_arena_end_first_count);
		data.hologram.getLines().appendText("§7Puntos Ganados: §f" + data.stats.global_arena_point_count);
		data.hologram.getLines().appendText("§7Global K/D/A: §f" + data.stats.global_kill_count + "/" + data.stats.global_death_count + "/" + data.stats.global_assist_count);
		data.hologram.getLines().appendText("§7K/D Ratio: §f" + String.format("%.1f", stat_kd_ratio));
		data.hologram.getLines().appendText("");
		data.hologram.getLines().appendText("§e§nKITS");
		
		for(int i = 0; i < arena_kit.arena_kit_type.values().length; i++) {
			kit_stadistics kit_stat = null;
			switch(arena_kit.arena_kit_type.values()[i]) {
			case BLUE_KIT:
				kit_stat = data.stats.blue_kit_stats;
				break;
			case GRAY_KIT:
				kit_stat = data.stats.gray_kit_stats;
				break;
			case GREEN_KIT:
				kit_stat = data.stats.green_kit_stats;
				break;
			case PURPLE_KIT:
				kit_stat = data.stats.purple_kit_stats;
				break;
			case AQUA_KIT:
				kit_stat = data.stats.aqua_kit_stats;
				break;
			case YELLOW_KIT:
				kit_stat = data.stats.yellow_kit_stats;
				break;
			case UNDEFINED_KIT:
				kit_stat = data.stats.random_kit_stats;
				break;
			}
			
			if(kit_stat != null) {
				data.hologram.getLines().appendText(arena_kit.arena_kit_name_table[i] + " K/D/A: " + kit_stat.kill_count + "/" + kit_stat.death_count + "/" + kit_stat.assist_count);
			}
		}
		
	}
	
	public static void update_player_stats(Player player, player_data data, int update_flags) {
		if((update_flags & INCREMENT_KILL_STAT) == INCREMENT_KILL_STAT) {
			data.stats.global_kill_count 	     += 1;
			data.stats.current_stats.kill_count  += 1;
			data.stats.current_stats.kill_streak += 1;
			
			data.stats.current_stats.point_count += REWARD_KILL_COUNT;
			data.stats.global_arena_point_count  += REWARD_KILL_COUNT;
			
			if(data.stats.current_stats.highest_kill_streak < data.stats.current_stats.kill_streak) {
				data.stats.current_stats.highest_kill_streak = data.stats.current_stats.kill_streak;
			}

			if(data.stats.global_arena_highest_streak_count < data.stats.current_stats.kill_streak) {
				data.stats.global_arena_highest_streak_count = data.stats.current_stats.kill_streak;
			}
			
			if(data.kit_type.equals(arena_kit_type.UNDEFINED_KIT)) {
				data.stats.random_kit_stats.kill_count += 1;
			}

			main_ffa.instance.advancement_handler.handle_streak_advancement(player, data);
			
			switch(data.final_kit_type) {
			case BLUE_KIT:
				data.stats.blue_kit_stats.kill_count += 1;
				main_ffa.instance.advancement_handler.handle_blue_kit_kill_advancement(player, data);
				break;
			case GRAY_KIT:
				data.stats.gray_kit_stats.kill_count += 1;
				
				// @NOTE(Liman1): Special case. Update no_shield advancement.
				{
					boolean contains_shield = false;
					for(int i = 0; i < player.getInventory().getContents().length; i++) {
						ItemStack it = player.getInventory().getContents()[i];
						
						if(it != null && it.getType().equals(Material.SHIELD)) {
							contains_shield = true;
							break;
						}
					}
					
					if(player.getEquipment().getItemInMainHand() != null && player.getEquipment().getItemInMainHand().getType().equals(Material.SHIELD)) {
						contains_shield = true;
					}
					if(player.getEquipment().getItemInOffHand() != null && player.getEquipment().getItemInOffHand().getType().equals(Material.SHIELD)) {
						contains_shield = true;
					}
					
					if(contains_shield) {
						data.stats.current_stats.advancement_no_shield_kills = 0;
					} else {
						data.stats.current_stats.advancement_no_shield_kills += 1;
					}
				}
				
				main_ffa.instance.advancement_handler.handle_gray_kit_kill_advancement(player, data);
				break;
			case GREEN_KIT:
				data.stats.green_kit_stats.kill_count += 1;
				main_ffa.instance.advancement_handler.handle_green_kit_kill_advancement(player, data);
				break;
			case PURPLE_KIT:
				data.stats.purple_kit_stats.kill_count += 1;
				main_ffa.instance.advancement_handler.handle_purple_kit_kill_advancement(player, data);
				break;
			case AQUA_KIT:
				data.stats.aqua_kit_stats.kill_count += 1;
				main_ffa.instance.advancement_handler.handle_aqua_kit_kill_advancement(player, data);
				break;
			case YELLOW_KIT:
				data.stats.yellow_kit_stats.kill_count += 1;
				main_ffa.instance.advancement_handler.handle_yellow_kit_kill_advancement(player, data);
				break;
			case UNDEFINED_KIT:
				// @NOTE(Liman1): Handled above.
				break;
			}
		}
		if((update_flags & INCREMENT_ASSIST_STAT) == INCREMENT_ASSIST_STAT) {
			data.stats.global_assist_count 		  += 1;
			data.stats.current_stats.assist_count += 1;
			
			data.stats.current_stats.point_count += REWARD_ASSIST_COUNT;
			data.stats.global_arena_point_count  += REWARD_ASSIST_COUNT;

			if(data.kit_type.equals(arena_kit_type.UNDEFINED_KIT)) {
				data.stats.random_kit_stats.assist_count += 1;
			}
			
			switch(data.final_kit_type) {
				case BLUE_KIT:
					data.stats.blue_kit_stats.assist_count += 1;
					break;
				case GRAY_KIT:
					data.stats.gray_kit_stats.assist_count += 1;
					break;
				case GREEN_KIT:
					data.stats.green_kit_stats.assist_count += 1;
					break;
				case PURPLE_KIT:
					data.stats.purple_kit_stats.assist_count += 1;
					break;
				case AQUA_KIT:
					data.stats.aqua_kit_stats.assist_count += 1;
					break;
				case YELLOW_KIT:
					data.stats.yellow_kit_stats.assist_count += 1;
					break;
				case UNDEFINED_KIT:
					// @NOTE(Liman1): Handled above.
					break;
			}
		}
		if((update_flags & PLAYER_DEATH_STAT) == PLAYER_DEATH_STAT) {
			if(data.stats.current_stats.highest_kill_streak < data.stats.current_stats.kill_streak) {
				data.stats.current_stats.highest_kill_streak = data.stats.current_stats.kill_streak;
			}

			main_ffa.instance.advancement_handler.handle_streak_lose_advancement(player, data.stats.current_stats.kill_streak);
			
			data.stats.current_stats.kill_streak = 0;
			data.stats.current_stats.death_count +=1;
			data.stats.global_death_count 		 += 1;

			if(data.kit_type.equals(arena_kit_type.UNDEFINED_KIT)) {
				data.stats.random_kit_stats.death_count += 1;
			}
			
			switch(data.final_kit_type) {
			case BLUE_KIT:
				data.stats.blue_kit_stats.death_count += 1;
				break;
			case GRAY_KIT:
				// @NOTE(Liman1): Special Case. Update no_shield advancement.
				data.stats.current_stats.advancement_no_shield_kills = 0;
				
				data.stats.gray_kit_stats.death_count += 1;
				break;
			case GREEN_KIT:
				data.stats.green_kit_stats.death_count += 1;
				break;
			case PURPLE_KIT:
				data.stats.purple_kit_stats.death_count += 1;
				break;
			case AQUA_KIT:
				data.stats.aqua_kit_stats.death_count += 1;
				break;
			case YELLOW_KIT:
				data.stats.yellow_kit_stats.death_count += 1;
				break;
			case UNDEFINED_KIT:
				// @NOTE(Liman1): Handled above.
				break;
				
			}
		}
	}

	public static boolean player_should_be_death(Player player, double incoming_damage) {
		boolean result = false;
		if(player.getEquipment().getItemInMainHand().getType().equals(Material.TOTEM_OF_UNDYING) == false && player.getEquipment().getItemInOffHand(). getType().equals(Material.TOTEM_OF_UNDYING) == false) {
			if(player.getHealth() - incoming_damage <= 0.01) {
				result = true;
			}
		}
		
		return(result);
	}
	
	public static boolean player_contains_item(Player player, Material item_material) {
		return(player.getInventory().contains(item_material) || 
				player.getEquipment().getItemInMainHand().getType().equals(item_material) || 
				player.getEquipment().getItemInOffHand().getType().equals(item_material));
	}
	
	public static void handle_player_death(Player death_player, String cause, Player damager_player, double attack_distance, boolean death_by_fall) {
		if(main_ffa.instance.cache.containsKey(death_player.getUniqueId())) {
	        player_data data = main_ffa.instance.cache.get(death_player.getUniqueId());
	        int death_player_kill_streak = data.stats.current_stats.kill_streak;
			
			player_data.update_player_stats(death_player, data, PLAYER_DEATH_STAT);
			data.death_timer = main_ffa.instance.arena_handler.elapsed_ticks;
			
			death_player.setItemOnCursor(null);
			death_player.getInventory().setExtraContents(null);
			if(death_player.getOpenInventory() != null) death_player.getOpenInventory().getTopInventory().clear();
			
			death_player.setLevel(0);
			death_player.setFireTicks(0);
			death_player.setArrowsInBody(0);
			death_player.setAbsorptionAmount(0);
			death_player.setHealth(20);
			death_player.setFoodLevel(20);
			death_player.getInventory().clear();
			death_player.getEquipment().clear();
			
			death_player.setInvulnerable(true);
			death_player.setInvisible(true);
			death_player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 30, 0));
			death_player.setGameMode(GameMode.SPECTATOR);

			for(Entity it : main_ffa.instance.world.getEntities()) {
				if(it != null && it.getType().equals(EntityType.DROPPED_ITEM)) {
					Item item = (Item) it;
					if(item.getOwner() != null && item.getOwner().equals(death_player.getUniqueId())) {
						item.remove();
					}
				}
			}
			
			// @NOTE(Liman1): Build broadcast message.
			String kill_feed = "";
			
			boolean death_by_player = (damager_player != null); 
			
			if(death_by_player) {
				cause = damager_player.getName();
				
				player_data killer_data = main_ffa.instance.cache.get(damager_player.getUniqueId());
				kill_feed += arena_kit.arena_kit_name_table[killer_data.kit_type.ordinal()] + " " + killer_data.name;
				
				if(death_player.getUniqueId().equals(damager_player.getUniqueId()) == false) {
					if (Bukkit.getPlayer(killer_data.name) != null && event_listener.doublePointsByPlayerName.contains(Bukkit.getPlayer(killer_data.name).getUniqueId())){
						Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "points give " + killer_data.name + " " + REWARD_KILL_COUNT * 2);
					} else {
						Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "points give " + killer_data.name + " " + REWARD_KILL_COUNT);
					}

					player_data.update_player_stats(damager_player, killer_data, INCREMENT_KILL_STAT);

					drop_item_reward(damager_player, killer_data, death_player.getLocation(), attack_distance, death_by_fall);
				}
			} 
			
			for(int i = 0; i < data.assist_array.length; i++) {
				damager_log_info damager_info = data.assist_array[i];
				if(damager_info.player_id == null) continue;
				
				Player assist_player = Bukkit.getPlayer(damager_info.player_id);
				player_data assist_data = main_ffa.instance.cache.get(damager_info.player_id);
				
				if(death_by_player) {
					if(damager_player.getUniqueId().equals(assist_player.getUniqueId()) || death_player.getUniqueId().equals(assist_player.getUniqueId())) {
						continue;
					}
					
					kill_feed += ChatColor.GRAY + " + " + arena_kit.arena_kit_name_table[assist_data.kit_type.ordinal()] + " " + assist_player.getName();

					if (event_listener.doublePointsByPlayerName.contains(assist_player.getUniqueId())){
						Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "points give " + assist_player.getName() + " " + REWARD_ASSIST_COUNT * 2);
					} else {
						Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "points give " + assist_player.getName() + " " + REWARD_ASSIST_COUNT);
					}

					player_data.update_player_stats(assist_player, assist_data, INCREMENT_ASSIST_STAT);
				} else {
					if(i == 0) {
						kill_feed += arena_kit.arena_kit_name_table[assist_data.kit_type.ordinal()] + " " + assist_player.getName();

						if(death_player.getUniqueId().equals(assist_player.getUniqueId()) == false) {
							if (event_listener.doublePointsByPlayerName.contains(assist_player.getUniqueId())){
								Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "points give " + assist_player.getName() + " " + REWARD_KILL_COUNT * 2);
							} else {
								Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "points give " + assist_player.getName() + " " + REWARD_KILL_COUNT);
							}
							player_data.update_player_stats(assist_player, assist_data, INCREMENT_KILL_STAT);

							drop_item_reward(assist_player, assist_data, death_player.getLocation(), attack_distance, death_by_fall);
						}
					} else {
						kill_feed += ChatColor.GRAY + " + " + arena_kit.arena_kit_name_table[assist_data.kit_type.ordinal()] + " " + assist_player.getName();

						if(death_player.getUniqueId().equals(assist_player.getUniqueId()) == false) {
							if (event_listener.doublePointsByPlayerName.contains(assist_player.getUniqueId())){
								Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "points give " + assist_player.getName() + " " + REWARD_ASSIST_COUNT * 2);
							} else {
								Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "points give " + assist_player.getName() + " " + REWARD_ASSIST_COUNT);
							}

							player_data.update_player_stats(assist_player, assist_data, INCREMENT_ASSIST_STAT);
						}
					}
				}
			}
			
			for(int i = 0; i < data.assist_array.length; i++) {
				data.assist_array[i].player_id = null;
			}
			
			if(attack_distance > 10.0) { 
				kill_feed += ChatColor.RED + " >> (+"+String.format("%.1f", attack_distance)+"m) ☠  ";
			} else if(death_by_fall) { 
				kill_feed += ChatColor.RED + " >> §3☠  ";
			} else {
				kill_feed += ChatColor.RED + " >> ☠ ";
			}
			
			kill_feed += arena_kit.arena_kit_name_table[data.kit_type.ordinal()] + " " + death_player.getName();

			if(death_player_kill_streak >= 5) {
				ChatColor text_color   = ChatColor.GRAY;
				ChatColor number_color = ChatColor.WHITE;
				
				if(death_player_kill_streak >= 15) {
					text_color   = ChatColor.YELLOW;
					number_color = ChatColor.WHITE;
				} else if(death_player_kill_streak >= 25) {
					text_color   = ChatColor.RED;
					number_color = ChatColor.DARK_RED;
				}
				
				Bukkit.broadcastMessage(main_ffa.BROADCAST_MESSAGE_PREFIX + text_color + death_player.getName() + " perdió su racha " + number_color + death_player_kill_streak + text_color + " eliminaciones.");
			}
			
			Bukkit.broadcastMessage(kill_feed);
			death_player.sendTitle(ChatColor.RED + "☠", "§7§o" + cause, 0, 20, 20);
		}
	}
	
	public static void drop_item_reward(Player player, player_data data, Location drop_location, double drop_distance, boolean death_by_fall) {
		UUID player_id = player.getUniqueId();
		
		if(drop_distance > 10.0 || death_by_fall) {
			drop_location = player.getLocation();
			player.playSound(player, Sound.ENTITY_ENDER_EYE_DEATH, 1.0f, 1.0f);
		}
		
		ItemStack reward_array[] = {
				item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.INSTANT_HEAL, false, false),		 // 0 
				main_ffa.instance.arena_handler.arena_kit_array[arena_kit_type.BLUE_KIT.ordinal()].some_things[3],	 // 1
				new ItemStack(Material.GOLDEN_APPLE, 1),															 // 2
				main_ffa.instance.arena_handler.arena_kit_array[arena_kit_type.GREEN_KIT.ordinal()].some_things[1],  // 3
				main_ffa.instance.arena_handler.arena_kit_array[arena_kit_type.GREEN_KIT.ordinal()].some_things[2],  // 4
				main_ffa.instance.arena_handler.arena_kit_array[arena_kit_type.PURPLE_KIT.ordinal()].some_things[0], // 5
				item_utils.get_default_potion(Material.POTION, PotionType.TURTLE_MASTER, false, false), // 6
		};
		
		Item drop_item = null;
		switch(data.kit_type) {
			case BLUE_KIT: {
				if(player.getInventory().contains(reward_array[1]) == false) {
					int random_reward = main_ffa.instance.rand.nextInt(2);
					drop_item = main_ffa.instance.world.dropItem(drop_location, reward_array[random_reward]);
				} else {
					drop_item = main_ffa.instance.world.dropItem(drop_location, reward_array[0]);
				}
			} break;
			case GRAY_KIT: {
				if(player_data.player_contains_item(player, Material.SHIELD)) {
					drop_item = main_ffa.instance.world.dropItem(drop_location, reward_array[2]);
				} else {
					drop_item = main_ffa.instance.world.dropItem(drop_location, reward_array[0]);
				}
			} break;
			case GREEN_KIT: {
				int random_reward = 3 + main_ffa.instance.rand.nextInt(2);
				drop_item = main_ffa.instance.world.dropItem(drop_location, reward_array[random_reward]);
			} break;
			case PURPLE_KIT: {
				if(player.getInventory().contains(reward_array[6]) == false) {
					int random_reward = 5 + main_ffa.instance.rand.nextInt(2);
					drop_item = main_ffa.instance.world.dropItem(drop_location, reward_array[random_reward]);
				} else {
					drop_item = main_ffa.instance.world.dropItem(drop_location, reward_array[5]);
				}
			} break;
			case AQUA_KIT: { // @NOTE: This rewards are exclusive for this kit.
				drop_item = main_ffa.instance.world.dropItem(drop_location, main_ffa.instance.arena_handler.arena_kit_array[arena_kit_type.AQUA_KIT.ordinal()].some_things[0]);
			} break;
			case YELLOW_KIT: { // @NOTE: This rewards are exclusive for this kit.
				ItemStack crossbow = null;
				
				if(player.getInventory().contains(Material.CROSSBOW)) {
					for(int i = 0; i < player.getInventory().getContents().length; i++) {
						ItemStack item = player.getInventory().getContents()[i];
						
						if(item.getType().equals(Material.CROSSBOW)) {
							crossbow = item;
							break;
						}
					}
				} else if(player.getEquipment().getItemInMainHand().getType().equals(Material.CROSSBOW)) {
					crossbow = player.getEquipment().getItemInMainHand();
				} else if(player.getEquipment().getItemInOffHand().getType().equals(Material.CROSSBOW)) {
					crossbow = player.getEquipment().getItemInOffHand();
				}
				
				if(crossbow != null) {
					if(crossbow.containsEnchantment(Enchantment.PIERCING) == false || crossbow.getEnchantmentLevel(Enchantment.PIERCING) < 3) {
						player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.0f);
						
						if(crossbow.containsEnchantment(Enchantment.PIERCING)) {
							crossbow.addEnchantment(Enchantment.PIERCING, crossbow.getEnchantmentLevel(Enchantment.PIERCING) + 1);
						} else {
							crossbow.addEnchantment(Enchantment.PIERCING, 1);
						}
					} else if(crossbow.containsEnchantment(Enchantment.MULTISHOT) == false) {
						player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.0f);

						crossbow.addEnchantment(Enchantment.MULTISHOT, 1);
					} else if(crossbow.containsEnchantment(Enchantment.PIERCING) == false || crossbow.getEnchantmentLevel(Enchantment.QUICK_CHARGE) < 3) {
						player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.0f);
						crossbow.addEnchantment(Enchantment.PIERCING, crossbow.getEnchantmentLevel(Enchantment.QUICK_CHARGE) + 1);
					}
				}
				
				drop_item = main_ffa.instance.world.dropItem(drop_location, item_utils.get_firework(3, Color.RED));
			} break;
			case UNDEFINED_KIT: {
				// @NOTE(Liman1): Temporary drop random reward. We can easely switch to rewards for current kit_type.
				int random_reward = main_ffa.instance.rand.nextInt(reward_array.length);

				drop_item = main_ffa.instance.world.dropItem(drop_location, reward_array[random_reward]);
				
				if(random_reward == 3 || random_reward == 4) { // @NOTE(Liman1): Arrows indices...
					if((player_contains_item(player, Material.BOW) == false) && (player_contains_item(player, Material.CROSSBOW) == false)) {
						Item drop_bow_item = player.getLocation().getWorld().dropItem(drop_location, main_ffa.instance.arena_handler.arena_kit_array[arena_kit_type.GREEN_KIT.ordinal()].primary_weapon);
						
						drop_bow_item.setOwner(player_id);
						drop_bow_item.setCustomNameVisible(true);
						drop_bow_item.setCustomName(ChatColor.GRAY + player.getName());
						drop_bow_item.setTicksLived(6000 - (10 * 20));
					}
				}
				
			} break;
		}
		
		if(drop_item != null) {
			drop_item.setOwner(player_id);
			drop_item.setCustomNameVisible(true);
			drop_item.setCustomName(ChatColor.GRAY + player.getName());
			drop_item.setTicksLived(6000 - (10 * 20));
		}
		
		// @NOTE: Armor and weapon durability checking.

		if(player.isInvulnerable() == false && player.isInvisible() == false) {
			for(int i = 0; i < 4; i++) {
				ItemStack item_armor = player.getEquipment().getArmorContents()[i];
				
				if(item_armor == null) {
					item_armor = main_ffa.instance.arena_handler.arena_kit_array[data.final_kit_type.ordinal()].armor_contents[i];

					if(player.getInventory().contains(item_armor.getType()) == false) {
						drop_item = main_ffa.instance.world.dropItem(drop_location, item_armor);
						
						drop_item.setOwner(player_id);
						drop_item.setCustomNameVisible(true);
						drop_item.setCustomName(ChatColor.GRAY + player.getName());
						drop_item.setTicksLived(6000 - (10 * 20));
					}
				}
				
				if(item_armor != null && (player.getInventory().contains(item_armor.getType()) == false) && item_armor.hasItemMeta() && item_armor.getItemMeta() instanceof Damageable) {
					Damageable damage_meta = (Damageable) item_armor.getItemMeta();
					int min_durability = (int) (item_armor.getType().getMaxDurability() * 0.75f);
					
					if(damage_meta.getDamage() > min_durability) {
						ItemStack new_armor_item = new ItemStack(item_armor);
						Damageable new_damage_meta = (Damageable) new_armor_item.getItemMeta();
						new_damage_meta.setDamage(0);
						new_armor_item.setItemMeta(new_damage_meta);
						
						drop_item = main_ffa.instance.world.dropItem(drop_location, new_armor_item);
						
						drop_item.setOwner(player_id);
						drop_item.setCustomNameVisible(true);
						drop_item.setCustomName(ChatColor.GRAY + player.getName());
						drop_item.setTicksLived(6000 - (10 * 20));
					}
				}
			}
		}
		
		boolean broadcast_streak = false;

		if(data.stats.current_stats.kill_streak > 0 && data.stats.current_stats.kill_streak % 5 == 0) {
			broadcast_streak = true;
			
			drop_item = player.getLocation().getWorld().dropItem(drop_location, 
					item_utils.get_item(Material.TOTEM_OF_UNDYING, 1, null, 
							new String[] { ChatColor.GOLD + "Recompensa racha de " + ChatColor.YELLOW + 5 + ChatColor.GOLD + " eliminaciones." }, null, null));

			drop_item.setOwner(player_id);
			drop_item.setCustomNameVisible(true);
			drop_item.setCustomName(ChatColor.GRAY + player.getName());
			drop_item.setTicksLived(6000 - (10 * 20));
		}
		
		if(data.stats.current_stats.kill_streak > 0 && data.stats.current_stats.kill_streak % 10 == 0) {
			broadcast_streak = true;
			
			drop_item = player.getLocation().getWorld().dropItem(drop_location, 
					item_utils.get_item(Material.ENDER_PEARL, 1, null, 
							new String[] { ChatColor.GOLD + "Recompensa racha de " + ChatColor.YELLOW + 10 + ChatColor.GOLD + " eliminaciones." }, null, null));
		
			drop_item.setOwner(player_id);
			drop_item.setCustomNameVisible(true);
			drop_item.setCustomName(ChatColor.GRAY + player.getName());
			drop_item.setTicksLived(6000 - (10 * 20));
		}
		
		if(data.stats.current_stats.kill_streak > 20) {
			drop_item = player.getLocation().getWorld().dropItem(drop_location, item_utils.get_item(Material.FIREWORK_ROCKET, 1));

			drop_item.setOwner(player_id);
			drop_item.setCustomNameVisible(true);
			drop_item.setCustomName(ChatColor.GRAY + player.getName());
			drop_item.setTicksLived(6000 - (10 * 20));
		}
		
		drop_item = null;
		switch(data.stats.current_stats.kill_streak) {
			case 15: {
				broadcast_streak = true;
				
				drop_item = player.getLocation().getWorld().dropItem(drop_location, 
						item_utils.get_item(Material.ENCHANTED_GOLDEN_APPLE, 1, null, 
								new String[] { ChatColor.GOLD + "Recompensa racha de " + ChatColor.YELLOW + 15 + ChatColor.GOLD + " eliminaciones." }, null, null));
			} break;
			case 20: {
				broadcast_streak = true;
				
				drop_item = player.getLocation().getWorld().dropItem(drop_location, 
						item_utils.get_item(Material.ELYTRA, 1, null, 
								new String[] { ChatColor.GOLD + "Recompensa racha de " + ChatColor.YELLOW + 20 + ChatColor.GOLD + " eliminaciones." }, null, null));

				Item extra_drop = player.getLocation().getWorld().dropItem(drop_location, item_utils.get_item(Material.FIREWORK_ROCKET, 3));

				extra_drop.setOwner(player_id);
				extra_drop.setCustomNameVisible(true);
				extra_drop.setCustomName(ChatColor.GRAY + player.getName());
				extra_drop.setTicksLived(6000 - (10 * 20));
			} break;
			case 25: {
				broadcast_streak = true;
				
				drop_item = player.getLocation().getWorld().dropItem(drop_location, 
						item_utils.get_item(Material.NETHERITE_HELMET, 1, null, 
								new String[] { ChatColor.GOLD + "Recompensa racha de " + ChatColor.YELLOW + 25 + ChatColor.GOLD + " eliminaciones." }, null, null));
			} break;
			case 30: {
				broadcast_streak = true;
				
				drop_item = player.getLocation().getWorld().dropItem(drop_location, 
						item_utils.get_item(Material.NETHERITE_BOOTS, 1, null, 
								new String[] { ChatColor.GOLD + "Recompensa racha de " + ChatColor.YELLOW + 30 + ChatColor.GOLD + " eliminaciones." }, null, null));
			} break;
			case 35: {
				broadcast_streak = true;
				
				drop_item = player.getLocation().getWorld().dropItem(drop_location, 
						item_utils.get_item(Material.NETHERITE_LEGGINGS, 1, null, 
								new String[] { ChatColor.GOLD + "Recompensa racha de " + ChatColor.YELLOW + 35 + ChatColor.GOLD + " eliminaciones." }, null, null));
			} break;
			case 40: {
				broadcast_streak = true;
				
				drop_item = player.getLocation().getWorld().dropItem(drop_location, 
						item_utils.get_item(Material.NETHERITE_CHESTPLATE, 1, null, 
								new String[] { ChatColor.GOLD + "Recompensa racha de " + ChatColor.YELLOW + 40 + ChatColor.GOLD + " eliminaciones." }, null, null));
			} break;
			case 45: {
				broadcast_streak = true;
				
				drop_item = player.getLocation().getWorld().dropItem(drop_location, 
						item_utils.get_item(Material.DIAMOND_SWORD, 1, null, 
								new String[] { ChatColor.GOLD + "Recompensa racha de " + ChatColor.YELLOW + 45 + ChatColor.GOLD + " eliminaciones." }, null, null));
			} break;
			case 50: {
				Item special_final_drop = player.getLocation().getWorld().dropItem(drop_location, 
						item_utils.get_item(Material.GOLD_BLOCK, 1, ChatColor.GOLD + "¡" + player.getName() + " Gana la Arena!", 
								new String[] { ChatColor.GOLD + "Recompensa racha de " + ChatColor.YELLOW + 50 + ChatColor.GOLD + " eliminaciones." }, new Enchantment[] {Enchantment.DAMAGE_ALL}, new int[] {1}));

				special_final_drop.setOwner(player_id);
				special_final_drop.setCustomNameVisible(true);
				special_final_drop.setCustomName(ChatColor.GOLD + "¡" + player.getName() + " Gana la Arena!");

				main_ffa.instance.arena_handler.state 			   = arena_handler.arena_state.ARENA_ENDING;
				main_ffa.instance.arena_handler.next_stage_timer   = 5.0;
				main_ffa.instance.arena_handler.current_stage_time = 5.0;
			} break;
		}
		
		if(drop_item != null) {
			drop_item.setOwner(player_id);
			drop_item.setCustomNameVisible(true);
			drop_item.setCustomName(ChatColor.GRAY + player.getName());
			drop_item.setTicksLived(6000 - (10 * 20));
		}
		
		if(broadcast_streak) {
			player.playSound(player, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
			
			if(data.stats.current_stats.kill_streak <= 10) {
				Bukkit.broadcastMessage(main_ffa.BROADCAST_MESSAGE_PREFIX
						+ ChatColor.GRAY +  "¡" + player.getName() + " ha logrado " + ChatColor.WHITE + data.stats.current_stats.kill_streak + ChatColor.GRAY + " eliminaciones seguidas!");
			} else if(data.stats.current_stats.kill_streak <= 20) {
				Bukkit.broadcastMessage(main_ffa.BROADCAST_MESSAGE_PREFIX
						+ ChatColor.YELLOW + "¡" + player.getName() + " está en racha de " + ChatColor.WHITE + data.stats.current_stats.kill_streak + ChatColor.YELLOW + " eliminaciones sin morir!");
			} else if(data.stats.current_stats.kill_streak <= 30) {
				Bukkit.broadcastMessage(main_ffa.BROADCAST_MESSAGE_PREFIX
						+ ChatColor.GOLD + player.getName() + " sigue en racha, " + ChatColor.RED + " ¡Lleva " + ChatColor.DARK_RED + data.stats.current_stats.kill_streak + ChatColor.RED + " eliminaciones sin morir!");
			} else if(data.stats.current_stats.kill_streak <= 40) {
				Bukkit.broadcastMessage(main_ffa.BROADCAST_MESSAGE_PREFIX
						+ ChatColor.RED + player.getName() + " ha eliminado a " + ChatColor.DARK_RED + data.stats.current_stats.kill_streak + ChatColor.RED + " jugadores seguidos.");
			} 
		}
		
		if(data.stats.current_stats.kill_streak >= 45 && data.stats.current_stats.kill_streak < 50) {
			player.playSound(player, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
			
			Bukkit.broadcastMessage(main_ffa.BROADCAST_MESSAGE_PREFIX
					+ ChatColor.DARK_RED + player.getName() + " lleva " + data.stats.current_stats.kill_streak + "/50 eliminaciones seguidas para finalizar la arena.");
		}
		
		player.setLevel(player.getLevel() + 1);
		player.playSound(player, Sound.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
	}
	
	public static void close_client_menu(Player player, player_data data) {
		for(int i = 0; i < data.change_kit_item_hologram.length; i++) {
			Hologram it = data.change_kit_item_hologram[i];
			
			if(it != null) {
				// PlayerConnection connection = ((org.bukkit.craftbukkit.v1_19_R3.entity.CraftPlayer) player).getHandle().b;
				// PacketPlayOutEntityDestroy packet_quit_data = new PacketPlayOutEntityDestroy(it.af());
				// connection.a(packet_quit_data);
				
				it.delete();
				data.change_kit_item_hologram[i] = null;
			}
		}

		data.change_kit_player_direction = null;
		data.change_kit_player_location  = null;
		data.change_kit_active = false;
		
		player.setInvulnerable(false);
		player.setInvisible(false);
		
		arena_kit.set_kit_to_player(player, data);
	}

	public static void update_player_scoreboard(Player player, player_data data, UUID top_array[] ) {
		String tab_space  = "";
		int max_tab_count = 14;
		
		if(player.getName().length() < max_tab_count) {
			for(int i = 0; i < (max_tab_count - player.getName().length()); i++) {
				tab_space += " ";
			}
		}
		
		player.setPlayerListName(
				arena_kit.arena_kit_name_table[data.kit_type.ordinal()] + 
				" " + player.getName() + tab_space +
				ChatColor.GRAY   + data.stats.current_stats.kill_count + "/" + data.stats.current_stats.death_count + "/" + data.stats.current_stats.assist_count);
		
		Scoreboard scoreboard = player.getScoreboard();
		
		if(scoreboard != null) {
			Objective ob = scoreboard.getObjective(player.getName());
			if(ob == null) {
				ob = scoreboard.registerNewObjective(player.getName(), Criteria.DUMMY, "§7Bou§rCraft §8- §6Arena FFA"); 
				
				ob.setDisplaySlot(DisplaySlot.SIDEBAR);
			} else {
	        	for(String entry : scoreboard.getEntries()) {
	        		scoreboard.resetScores(entry);
	        	}
			}
			/*
			Objective health = scoreboard.getObjective(player.getName()+"_health");
			if(health == null) {
				health = scoreboard.registerNewObjective(player.getName()+"_health", Criteria.DUMMY, "health_bar"); 
				health.setDisplaySlot(DisplaySlot.BELOW_NAME);
				
				health.setDisplayName(ChatColor.DARK_RED + "❤" + ChatColor.WHITE + String.format("%.1f", player.getHealth()));
			} else {
				health.setDisplayName(ChatColor.DARK_RED + "❤" + ChatColor.WHITE + String.format("%.1f", player.getHealth()));
			}
			*/
			
			Score score;
			score = ob.getScore(" ");
			score.setScore(11);
			score = ob.getScore(" §e• §6 Racha: §f" + data.stats.current_stats.kill_streak + " §7(" +  data.stats.current_stats.highest_kill_streak+ ")");
			score.setScore(10);
			score = ob.getScore(" §e• §6 Eliminaciones: §f" + data.stats.current_stats.kill_count);
			score.setScore(9);
			score = ob.getScore(" §e• §6 Puntos Obtenidos: §f" + data.stats.current_stats.point_count);
			score.setScore(8);
			score = ob.getScore("  ");
			score.setScore(7);
			score = ob.getScore("        §e§nTabla de Puntos");
			score.setScore(6);
			score = ob.getScore("   ");
			score.setScore(5);
			int score_index = 4;

			boolean is_player_in_top = false;
			for(int i = 0; i < top_array.length; i++) {
				UUID it = top_array[i];
				if(it != null) {
					if(player.getUniqueId().equals(it)) {
						is_player_in_top = true;
					}
					
					player_data top_player = main_ffa.instance.cache.get(it);
					
					score = ob.getScore(" §e" + (i+1) + " • §7" + top_player.name + ": §r" + top_player.stats.current_stats.point_count);
					score.setScore(score_index);
					score_index -= 1;
				}
			}
			
			if(is_player_in_top == false) {
				score = ob.getScore("§r  >> " + player.getName() + " " + data.stats.current_stats.point_count);
				score.setScore(score_index);
			}

			if (event_listener.doublePointsByPlayerName.contains(player.getUniqueId())){
				score_index -= 1;
				score = ob.getScore("    ");
				score.setScore(score_index);
				score_index -= 1;
				score = ob.getScore("§e¡Tienes dobles Puntos PvP!");
				score.setScore(score_index);
			}
		}
	}
	
	public static void handle_hunter_bonus(Player player, player_data data, double extra_amount) {
		double absortion_amount = player.getAbsorptionAmount() + (extra_amount * 4.0);
		player.setAbsorptionAmount(absortion_amount);
	}

	public static void load_player_stats(File player_data_folder, String player_name, player_data data) {
		File player_file = new File(player_data_folder, File.separator + player_name + ".yml");
		if(player_file.exists()) {
			if(data == null) data = new player_data(player_name);
			
			FileConfiguration player_data = YamlConfiguration.loadConfiguration(player_file);
			player_stadistics stat = data.stats;
			
			if(player_data.contains("global_arena_played_count")) stat.global_arena_played_count = player_data.getInt("global_arena_played_count"); 
			if(player_data.contains("global_arena_point_count"))  stat.global_arena_point_count  = player_data.getInt("global_arena_point_count"); 
			if(player_data.contains("global_assist_count")) 	  stat.global_assist_count 		 = player_data.getInt("global_assist_count"); 
			if(player_data.contains("global_death_count")) 		  stat.global_death_count 		 = player_data.getInt("global_death_count"); 
			if(player_data.contains("global_kill_count")) 		  stat.global_kill_count 		 = player_data.getInt("global_kill_count"); 
			
			if(player_data.contains("global_arena_end_first_count")) 	  stat.global_arena_end_first_count 	 = player_data.getInt("global_arena_end_first_count"); 
			if(player_data.contains("global_arena_end_second_count")) 	  stat.global_arena_end_second_count 	 = player_data.getInt("global_arena_end_second_count"); 
			if(player_data.contains("global_arena_end_third_count")) 	  stat.global_arena_end_third_count 	 = player_data.getInt("global_arena_end_third_count"); 
			if(player_data.contains("global_arena_end_almost_count")) 	  stat.global_arena_end_almost_count 	 = player_data.getInt("global_arena_end_almost_count"); 
			if(player_data.contains("global_arena_highest_streak_count")) stat.global_arena_highest_streak_count = player_data.getInt("global_arena_highest_streak_count"); 
			
			if(player_data.contains("blue_assist_count")) stat.blue_kit_stats.assist_count = player_data.getInt("blue_assist_count"); 
			if(player_data.contains("blue_death_count"))  stat.blue_kit_stats.death_count  = player_data.getInt("blue_death_count"); 
			if(player_data.contains("blue_kill_count"))   stat.blue_kit_stats.kill_count   = player_data.getInt("blue_kill_count"); 

			if(player_data.contains("gray_assist_count")) stat.gray_kit_stats.assist_count = player_data.getInt("gray_assist_count"); 
			if(player_data.contains("gray_death_count"))  stat.gray_kit_stats.death_count  = player_data.getInt("gray_death_count"); 
			if(player_data.contains("gray_kill_count"))   stat.gray_kit_stats.kill_count   = player_data.getInt("gray_kill_count"); 

			if(player_data.contains("green_assist_count")) stat.green_kit_stats.assist_count = player_data.getInt("green_assist_count"); 
			if(player_data.contains("green_death_count"))  stat.green_kit_stats.death_count  = player_data.getInt("green_death_count"); 
			if(player_data.contains("green_kill_count"))   stat.green_kit_stats.kill_count   = player_data.getInt("green_kill_count"); 

			if(player_data.contains("purple_assist_count")) stat.purple_kit_stats.assist_count = player_data.getInt("purple_assist_count"); 
			if(player_data.contains("purple_death_count"))  stat.purple_kit_stats.death_count  = player_data.getInt("purple_death_count"); 
			if(player_data.contains("purple_kill_count"))   stat.purple_kit_stats.kill_count   = player_data.getInt("purple_kill_count"); 

			if(player_data.contains("yellow_assist_count")) stat.yellow_kit_stats.assist_count = player_data.getInt("yellow_assist_count"); 
			if(player_data.contains("yellow_death_count"))  stat.yellow_kit_stats.death_count  = player_data.getInt("yellow_death_count"); 
			if(player_data.contains("yellow_kill_count"))   stat.yellow_kit_stats.kill_count   = player_data.getInt("yellow_kill_count"); 

			if(player_data.contains("aqua_assist_count")) stat.aqua_kit_stats.assist_count = player_data.getInt("aqua_assist_count"); 
			if(player_data.contains("aqua_death_count"))  stat.aqua_kit_stats.death_count  = player_data.getInt("aqua_death_count"); 
			if(player_data.contains("aqua_kill_count"))   stat.aqua_kit_stats.kill_count   = player_data.getInt("aqua_kill_count"); 

			if(player_data.contains("random_assist_count")) stat.random_kit_stats.assist_count = player_data.getInt("random_assist_count"); 
			if(player_data.contains("random_death_count"))  stat.random_kit_stats.death_count  = player_data.getInt("random_death_count"); 
			if(player_data.contains("random_kill_count"))   stat.random_kit_stats.kill_count   = player_data.getInt("random_kill_count"); 
		}
	}
	
	public static void save_player_stats(File player_data_folder, player_data value) {
		File player_file = new File(player_data_folder, File.separator + value.name + ".yml");
		FileConfiguration player_data = YamlConfiguration.loadConfiguration(player_file);
		
		player_stadistics stat = value.stats;
		player_data.set("global_arena_played_count", stat.global_arena_played_count);
		player_data.set("global_arena_point_count",  stat.global_arena_point_count);
		player_data.set("global_assist_count", 		 stat.global_assist_count);
		player_data.set("global_death_count", 		 stat.global_death_count);
		player_data.set("global_kill_count", 	 	 stat.global_kill_count);

		player_data.set("global_arena_end_first_count", 	 stat.global_arena_end_first_count);
		player_data.set("global_arena_end_second_count", 	 stat.global_arena_end_second_count);
		player_data.set("global_arena_end_third_count", 	 stat.global_arena_end_third_count);
		player_data.set("global_arena_end_almost_count", 	 stat.global_arena_end_almost_count);
		player_data.set("global_arena_highest_streak_count", stat.global_arena_highest_streak_count);

		player_data.set("blue_kill_count",   stat.blue_kit_stats.kill_count);
		player_data.set("blue_death_count",  stat.blue_kit_stats.death_count);
		player_data.set("blue_assist_count", stat.blue_kit_stats.assist_count);
		
		player_data.set("gray_kill_count", 	 stat.gray_kit_stats.kill_count);
		player_data.set("gray_death_count",  stat.gray_kit_stats.death_count);
		player_data.set("gray_assist_count", stat.gray_kit_stats.assist_count);
		
		player_data.set("green_kill_count",   stat.green_kit_stats.kill_count);
		player_data.set("green_death_count",  stat.green_kit_stats.death_count);
		player_data.set("green_assist_count", stat.green_kit_stats.assist_count);
		
		player_data.set("purple_kill_count",   stat.purple_kit_stats.kill_count);
		player_data.set("purple_death_count",  stat.purple_kit_stats.death_count);
		player_data.set("purple_assist_count", stat.purple_kit_stats.assist_count);
		
		player_data.set("yellow_kill_count",   stat.yellow_kit_stats.kill_count);
		player_data.set("yellow_death_count",  stat.yellow_kit_stats.death_count);
		player_data.set("yellow_assist_count", stat.yellow_kit_stats.assist_count);
		
		player_data.set("aqua_kill_count",   stat.aqua_kit_stats.kill_count);
		player_data.set("aqua_death_count",  stat.aqua_kit_stats.death_count);
		player_data.set("aqua_assist_count", stat.aqua_kit_stats.assist_count);
		
		player_data.set("random_kill_count",   stat.random_kit_stats.kill_count);
		player_data.set("random_death_count",  stat.random_kit_stats.death_count);
		player_data.set("random_assist_count", stat.random_kit_stats.assist_count);
		
		try {
			player_data.save(player_file);
		} catch (IOException e1) {
			e1.printStackTrace();
		}
	}
	
	public static void handle_player_first_join(Player player) {
		player.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
		
		if(main_ffa.instance.arena_handler.top_npc_already_spawned == false) {
			main_ffa.instance.arena_handler.top_npc_already_spawned = true;
			main_ffa.instance.arena_handler.spawn_citizens_npc();
		}
		
		if(player.isInvisible() || player.isInvulnerable()) {
			player.setInvisible(false);
			player.setInvulnerable(false);
		}
		

		player_data data = null;		
		if(!main_ffa.instance.cache.containsKey(player.getUniqueId())) {
			main_ffa.instance.cache.put(player.getUniqueId(), new player_data(player.getName()));
			
			data = main_ffa.instance.cache.get(player.getUniqueId());
			player_data.load_player_stats(main_ffa.instance.player_data_folder, player.getName(), data);
			
			data.stats.global_arena_played_count += 1;
			main_ffa.instance.advancement_handler.handle_play_again_advancement(player, data.stats.global_arena_played_count);
		} else {
			data = main_ffa.instance.cache.get(player.getUniqueId());
		}
		
		main_ffa.instance.global_interface.show(player);
		player_data.update_player_stats_display(player, data);
		main_ffa.instance.advancement_handler.handle_join_advancement(player);
		main_ffa.instance.advancement_handler.handle_play_again_advancement(player, data);
		
		arena_kit.set_kit_to_player(player, data);
		player.teleport(main_ffa.instance.arena_handler.player_join_location);
	
	}
	
	public static void drop_jar_items(Material shard, Location drop_location) {
		Item drop_item = null;
		
		switch(shard) {
			case HEART_POTTERY_SHERD: {
				ItemStack reward_array[] = {
						item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.INSTANT_HEAL, false, false),
						main_ffa.instance.arena_handler.arena_kit_array[arena_kit_type.BLUE_KIT.ordinal()].some_things[3],
				};
				
				int random_reward = main_ffa.instance.rand.nextInt(reward_array.length);
				drop_item = main_ffa.instance.world.dropItem(drop_location, reward_array[random_reward]);
			} break;
			case HEARTBREAK_POTTERY_SHERD: {
				drop_item = main_ffa.instance.world.dropItem(drop_location, main_ffa.instance.arena_handler.arena_kit_array[arena_kit_type.PURPLE_KIT.ordinal()].some_things[0]);
			} break;
			case BREWER_POTTERY_SHERD: {
				ItemStack reward_array[] = {
						main_ffa.instance.arena_handler.arena_kit_array[arena_kit_type.BLUE_KIT.ordinal()].some_things[3],
						item_utils.get_default_potion(Material.POTION, PotionType.SPEED, false, true),
						item_utils.get_default_potion(Material.LINGERING_POTION, PotionType.INSTANT_HEAL, false, true),
						item_utils.get_default_potion(Material.POTION, PotionType.TURTLE_MASTER, false, false),
				};
				
				int random_reward = main_ffa.instance.rand.nextInt(reward_array.length);
				drop_item = main_ffa.instance.world.dropItem(drop_location, reward_array[random_reward]);
			} break;
			case ARCHER_POTTERY_SHERD: {
				ItemStack reward_array[] = {
						main_ffa.instance.arena_handler.arena_kit_array[arena_kit_type.GREEN_KIT.ordinal()].some_things[1],
						main_ffa.instance.arena_handler.arena_kit_array[arena_kit_type.GREEN_KIT.ordinal()].some_things[2],
						item_utils.get_tipped_arrow(PotionType.WEAKNESS, false, false, 5),
				};
				
				int random_reward = main_ffa.instance.rand.nextInt(reward_array.length);
				drop_item = main_ffa.instance.world.dropItem(drop_location, reward_array[random_reward]);
			} break;
			case PRIZE_POTTERY_SHERD: {
				drop_item = main_ffa.instance.world.dropItem(drop_location, item_utils.get_item(Material.DIAMOND, 1));
			} break;
			case PLENTY_POTTERY_SHERD: {
				ItemStack reward_array[] = {
						item_utils.get_item(Material.TOTEM_OF_UNDYING, 1),
						item_utils.get_item(Material.GOLDEN_APPLE, 1),
						item_utils.get_item(Material.ENDER_PEARL, 1),
						item_utils.get_item(Material.CHORUS_FRUIT, 3, null, null, new Enchantment[] {Enchantment.ARROW_DAMAGE}, new int[] {5}),
				};
				
				int random_reward = main_ffa.instance.rand.nextInt(reward_array.length);
				drop_item = main_ffa.instance.world.dropItem(drop_location, reward_array[random_reward]);
			} break;
			case BURN_POTTERY_SHERD: {
				drop_location.getWorld().createExplosion(drop_location.getX(), drop_location.getY(), drop_location.getZ(), 1.25f, false, false);
				drop_location.getWorld().spawnParticle(Particle.LAVA, drop_location.getX(), drop_location.getY(), drop_location.getZ(), 50, 0.2, 1, 0.2, 0.1);
				drop_location.getWorld().spawnParticle(Particle.CAMPFIRE_SIGNAL_SMOKE, drop_location.getX(), drop_location.getY(), drop_location.getZ(), 5, 1, 0.1, 1, 0);
			} break;
		default:
			// @NOTE: Ignore rest...
			break;
		}
		
		if(drop_item != null) {
			drop_item.setTicksLived(6000 - (10 * 20));
		}
	}
	
}
