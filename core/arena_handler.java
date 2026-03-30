package core;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Map.Entry;
import java.util.UUID;

import listeners.event_listener;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;

import core.arena_kit.arena_kit_type;
import core.arena_region.region_type;
import editor.magic_stick;
import me.filoghost.holographicdisplays.api.hologram.Hologram;
import me.filoghost.holographicdisplays.api.hologram.VisibilitySettings;
import me.filoghost.holographicdisplays.api.hologram.VisibilitySettings.Visibility;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.npc.NPCRegistry;
import net.citizensnpcs.trait.LookClose;
import plugin.main_ffa;
import user_interface.global_interface;
import utils.item_utils;
import utils.message_utils;

public class arena_handler extends BukkitRunnable {
	// @NOTE(Liman1): Serialized data.
	public Location player_join_location 	     = null;
	public Location NPC_stadistics_location 	 = null;
	
	public Location player_stadistics_location 	 = null;
	public Location player_first_place_location  = null;
	public Location player_second_place_location = null;
	public Location player_third_place_location  = null;
	public Location player_almost_place_location = null;
	public Location player_not_winner_place_location = null;

	public Location arena_top_first_location  = null;
	public Location arena_top_second_location = null;
	public Location arena_top_third_location  = null;
	public Location arena_top_almost_location = null;
	public Location end_game_scoreboard_location = null;

	public ArrayList<arena_respawn> player_respawn_location_list = null;
	public ArrayList<Location> 		loot_pots_location_list = null;
	
	public arena_top_data arena_top_data_array[] = null;
	public arena_region   arena_region_array[] = null;

	public boolean top_npc_already_spawned = false;
	public arena_state   state    = arena_state.ARENA_NOT_SET;
	public gamemode_type gamemode = gamemode_type.ARENA_DEFAULT;
	
	// @NOTE(Liman1): Store all kit information.
	public arena_kit arena_kit_array[] = null;
	public final int ARENA_KIT_COUNT = arena_kit_type.values().length;

	// @NOTE(Liman1): Utility
	public Clipboard block_decoration_pot_data_array[] = null;
	public enum block_decoration_pot_type {
			HEAL_DECORATION_POT,
			HARM_DECORATION_POT,
			BUFF_DECORATION_POT,
			ARROW_DECORATION_POT,
			POINT_DECORATION_POT,
			REWARD_DECORATION_POT,
			EXPLOSION_DECORATION_POT,
			// SWORD_DECORATION_POT,
	};
	
	public NPC npc_stadistics = null;
	
	public long elapsed_ticks = 0;
	public double next_stage_timer   = 0; 
	public double current_stage_time = 0; 

	public static final double WARMING_UP_TIME = 60;
	public static final double STARTING_TIME   = 10;
	public static final double ARENA_PLAY_TIME = 60 * 15;

	public static final int MAX_RABBIT_PER_CHUNK  = 1;
	public static final int MAX_CHICKEN_PER_CHUNK = 1;
	
	// @NOTE(Liman1): Specific and private stuff.
	List<UUID> leaderboard;
	Date date;
	Calendar calendar;
	long last_time;
	
	// @NOTE(Liman1): Used in UNDEFINED_KIT visualization.
	public int kit_random_visualizer_index = 0;
	public ItemStack kit_armor_contents_array[];
	
	public enum arena_state {
		ARENA_NOT_SET,
		ARENA_WARMING_UP,
		ARENA_STARTING,
		
		ARENA_PLAYING,

		ARENA_ENDING,
		ARENA_ENDED,
	}
	
	public enum gamemode_type {
		ARENA_DEFAULT
	};
	
	public arena_handler() {
		player_respawn_location_list = new ArrayList<arena_respawn>();
		loot_pots_location_list		 = new ArrayList<Location>();
		
		// @NOTE(Liman1): Temporary creation of region arrays...
		arena_region_array = new arena_region[5];
		for(int i = 0; i < arena_region_array.length; i++) {
			arena_region_array[i] = new arena_region();
			
			arena_region_array[i].name     = arena_region.arena_region_name_table[i];
			arena_region_array[i].type 	   = region_type.values()[i];
			arena_region_array[i].location = null;
		}
		
		// @NOTE(Liman1): Temporary create kit npcs... 
		arena_kit_array = new arena_kit[arena_kit_type.values().length];
		for(int i = 0; i < arena_kit_array.length; i++) {
			arena_kit_array[i] = new arena_kit();
		}
		
		arena_top_data_array = new arena_top_data[4]; // @NOTE(Liman1): Temporary use for arena leaderboard...
		for(int i = 0; i < arena_top_data_array.length; i++) {
			arena_top_data_array[i] = new arena_top_data();
		}
		
		block_decoration_pot_data_array = new Clipboard[block_decoration_pot_type.values().length];
		
		leaderboard = new ArrayList<>();
		last_time = System.currentTimeMillis();
	}
	
	public void
	clear_arena_entities() {
		if(arena_top_first_location != null) arena_top_first_location.getChunk().load();
		if(NPC_stadistics_location != null)  NPC_stadistics_location.getChunk().load();
		
		CitizensAPI.getNPCRegistry().deregisterAll();
		for(NPCRegistry it : CitizensAPI.getNPCRegistries()) {
			it.deregisterAll();
		}
		
		for(arena_respawn it : player_respawn_location_list) {
			if(it.location.getChunk() != null) {
				it.location.getChunk().load();
				
				for(Entity e : it.location.getChunk().getEntities()) {
					if(e != null && e.getType().equals(EntityType.ARMOR_STAND) || e.getType().equals(EntityType.CHICKEN) || e.getType().equals(EntityType.RABBIT)) {
						e.remove();
					}
				}
			}
		}
		
		if(main_ffa.instance.world != null) {
			for(Entity e : main_ffa.instance.world.getEntities()) {
				if(e != null && e.getType().equals(EntityType.ARMOR_STAND) || e.getType().equals(EntityType.CHICKEN) || e.getType().equals(EntityType.RABBIT)) {
					e.remove();
				}
			}
		}
	}
	
	public void
	spawn_citizens_npc() {
		if(arena_top_first_location != null) arena_top_first_location.getChunk().load();
		if(NPC_stadistics_location != null)  NPC_stadistics_location.getChunk().load();
		CitizensAPI.getNPCRegistry().deregisterAll();
		
		if(NPC_stadistics_location != null) {
			NPC_stadistics_location.getChunk().load();
			
			main_ffa.instance.arena_handler.npc_stadistics = CitizensAPI.getNPCRegistry().createNPC(EntityType.PLAYER, "stoystoy_ponpon"); 
			main_ffa.instance.arena_handler.npc_stadistics.addTrait(LookClose.class);
			main_ffa.instance.arena_handler.npc_stadistics.spawn(NPC_stadistics_location);
			main_ffa.instance.arena_handler.npc_stadistics.setName(ChatColor.GOLD + "Ver Estadísticas");
		}
		
		update_arena_top_leaderboards();
	}
	
	public void
	refill_loot_jars() {
		@SuppressWarnings("unchecked")
		ArrayList<Location> respawn_random_list = (ArrayList<Location>) loot_pots_location_list.clone();
		Collections.shuffle(respawn_random_list, main_ffa.instance.rand);
		
		for(Location loc : loot_pots_location_list) {
			boolean ignore_pot = false;
			for(Player p : Bukkit.getOnlinePlayers()) {
				if(loc.distance(p.getLocation()) < 5.0) {
					ignore_pot = true;
					continue;
				}
			}
			
			if(ignore_pot == false) {
				Block jar_block = loc.getBlock();
				
				if(jar_block.getType().equals(Material.DECORATED_POT) == false) {
					jar_block.setType(Material.DECORATED_POT);
					
					try (EditSession editSession = WorldEdit.getInstance().newEditSession(BukkitAdapter.adapt(loc.getWorld()))) {
					    Operation operation = new ClipboardHolder(block_decoration_pot_data_array[main_ffa.instance.rand.nextInt(block_decoration_pot_data_array.length)])
					            .createPaste(editSession)
					            .to(BlockVector3.at(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ()))
					            .build();
					    
					    Operations.complete(operation);
					} catch (WorldEditException e) {
						e.printStackTrace();
					}
				}
			}
		}
	}

    @Override
    public void run() {
    	//
    	// @NOTE(Liman1): This runnable is sync, we are able to change player and world data.
    	//
    	
        long current_time = System.currentTimeMillis();
    	BossBar display_bossbar = main_ffa.instance.global_interface.display_bossbar;
    	
    	// @NOTE(Liman1): Temporary...
		date 		= new Date();
		calendar 	= GregorianCalendar.getInstance(); 
		calendar.setTime(date);
		
		if(state != arena_state.ARENA_NOT_SET && state != arena_state.ARENA_ENDED) {
			double delta_time = ((1000.0 / (current_time - last_time)) / 20.0) / 20.0; // @NOTE(Liman1): Temporary.
			
			next_stage_timer -= delta_time;
			if(next_stage_timer > 0) {
				display_bossbar.setProgress(next_stage_timer / current_stage_time);
			}
		}
	
		// @NOTE(Liman1): Get updated each tick.
		switch(state) {
			case ARENA_NOT_SET: {
				display_bossbar.setProgress(1.0);
				display_bossbar.setVisible(true);
				display_bossbar.setTitle(global_interface.PREFIX_BOSSBAR + ChatColor.GRAY + " - "+ ChatColor.WHITE +"¡Preparate!");

				int hour   = calendar.get(Calendar.HOUR_OF_DAY); 
				int minute = calendar.get(Calendar.MINUTE);
				
				if((hour % 2 == 0) && minute == 0) {
					Bukkit.setWhitelist(false);
					
					state = arena_state.ARENA_WARMING_UP;
					next_stage_timer   = WARMING_UP_TIME;
					current_stage_time = WARMING_UP_TIME;
				}
				
			} break;
			case ARENA_WARMING_UP: {
				if(next_stage_timer > STARTING_TIME) {
					int int_timer = (int) Math.floor(next_stage_timer);
					String title = global_interface.PREFIX_BOSSBAR + ChatColor.GRAY + " - "+ ChatColor.WHITE 
							+ "Comenzará en " + int_timer;
					
					display_bossbar.setTitle(title);
				} else {
					display_bossbar.setProgress(1.0);
					display_bossbar.setStyle(BarStyle.SEGMENTED_10);

					state = arena_state.ARENA_STARTING;
					next_stage_timer   = STARTING_TIME;
					current_stage_time = STARTING_TIME;
				}
			} break;
			case ARENA_STARTING: {
				if(next_stage_timer > 0) {
					String title     = "";
					int int_timer    = (int) Math.floor(next_stage_timer);
					String r32_timer = String.format("%.1f", next_stage_timer);
					
					switch(int_timer) {
						case 10: {
							title = "§f         §f" + "ARENA FFA" + "§f         ";
						} break;
						case 9: {
							title = "§f►►►      §f" + r32_timer + "§f      ◄◄◄";
						} break;
						case 8: {
							title = "§f►►►     §f" + r32_timer + "§f     ◄◄◄";
						} break;
						case 7: {
							title = "§f►►►    §f" + r32_timer + "§f    ◄◄◄";
						} break;
						case 6: {
							title = "§f►►►   §f" + r32_timer + "§f   ◄◄◄";
						} break;
						case 5: {
							title = "§f►►►  §f"  + r32_timer + "§f  ◄◄◄";
						} break;
						case 4: {
							title = "§f►►► §e"  + r32_timer + "§f ◄◄◄";
						}break;
						case 3: {
							title = "§f►► §e"  + r32_timer + "§f ◄◄";
						}break;
						case 2: {
							title = "§f► §6§l" + r32_timer + "§r§f ◄";
						}break;
						case 1: {
							title = "§f §6§l" + r32_timer + "§r§f ";
						}break;
						case 0: {
							title = "§e◄ §f§l"  + "¡Comenzando FFA!"   + "§r§e ►";
						}break;
					}
					
					display_bossbar.setTitle(title);
				} else {
					display_bossbar.setProgress(1.0);
					display_bossbar.setStyle(BarStyle.SEGMENTED_20);
					
					state = arena_state.ARENA_PLAYING;
					next_stage_timer   = ARENA_PLAY_TIME;
					current_stage_time = ARENA_PLAY_TIME;

					// @NOTE(Liman1): Start arena FFA.

					main_ffa.instance.world.setPVP(true);
					
					for(Entry<UUID, player_data> e : main_ffa.instance.cache.entrySet()) {
						Player player = Bukkit.getPlayer(e.getKey());
						
						if(player != null) {
							player_data data = e.getValue();
							
							// if(data.stats.current_stats.playing) @NOTE(Liman1): Should add this feature?
							arena_respawn.send_player_to_respawn_by_type(player, main_ffa.instance.arena_handler.player_respawn_location_list, data);
							arena_kit.set_kit_to_player(player, data);
						}
					}

					if(main_ffa.instance.world != null) {
						for(Entity e : main_ffa.instance.world.getEntities()) {
							if(e.getType().equals(EntityType.CHICKEN) || e.getType().equals(EntityType.RABBIT)) {
								e.remove();
							}
						}
					}
				}
			} break;
			case ARENA_PLAYING: {
				if(next_stage_timer > 60.0) {
					int minutes = (int) Math.floor(next_stage_timer / 60.0);
					int seconds = (int) (next_stage_timer - (minutes * 60));
					
					String r32_timer = String.format("%02d:%02d", minutes, seconds);
					
					String title = global_interface.PREFIX_BOSSBAR + ChatColor.GRAY + " - "+ ChatColor.WHITE 
							+ "En Juego [" + r32_timer + "]";
					
					display_bossbar.setTitle(title);
				} else {
					display_bossbar.setProgress(1.0);
					display_bossbar.setStyle(BarStyle.SEGMENTED_10);

					next_stage_timer   = 60.0;
					current_stage_time = 60.0;
					state = arena_state.ARENA_ENDING;
				}
			} break;
			case ARENA_ENDING: {
				if(next_stage_timer > 0) {
					int seconds = (int) (next_stage_timer);
					String r32_timer = String.format("%02d", seconds);
					
					String title = global_interface.PREFIX_BOSSBAR + ChatColor.GRAY + " - "+ ChatColor.RED 
							+ "Tiempo Restante [" + r32_timer + "]";
					
					display_bossbar.setTitle(title);
				} else if (next_stage_timer > -10){
					String title = global_interface.PREFIX_BOSSBAR + ChatColor.GRAY + " - "+ ChatColor.WHITE 
							+ "Arena Finalizada";
					display_bossbar.setTitle(title);
					
					display_bossbar.setProgress(1.0);
					display_bossbar.setStyle(BarStyle.SEGMENTED_6);

					next_stage_timer   = -20.0;
					main_ffa.instance.world.setPVP(false);
					
					// @NOTE(Liman1): Creating leaderboard again...
					leaderboard.clear();
					
					for(Entry<UUID, player_data> entry : main_ffa.instance.cache.entrySet()) {
						player_data player_data = entry.getValue();
						
						if(leaderboard.isEmpty()) {
							leaderboard.add(entry.getKey());
						} else {
							int add_index = leaderboard.size();
							
							for(int i = 0; i < leaderboard.size(); i++) {
								player_data top_data = main_ffa.instance.cache.get(leaderboard.get(i));
								if(top_data.stats.current_stats.point_count < player_data.stats.current_stats.point_count) {
									add_index = i;
									break;
								}
							}
							leaderboard.add(add_index, entry.getKey());
						}
					}
					
					for(Entry<UUID, player_data> e : main_ffa.instance.cache.entrySet()) {
						Player player = Bukkit.getPlayer(e.getKey());
						
						if(player != null) {
							player_data data = e.getValue();
							if(data.stats.current_stats.playing) {
								data.stats.current_stats.playing = false;
								
								if(player.isInvulnerable()) {
									data.death_timer = -1;
									player_data.close_client_menu(player, data);
								}
								
								if(leaderboard.contains(e.getKey())) {
									int posicion = leaderboard.indexOf(e.getKey()) + 1;
									player.sendTitle(ChatColor.GRAY + "¡Arena Finalizada!", ChatColor.YELLOW + "" + posicion + "º Posición", 20, 20*6, 20);
								}
							}
						}
					}
				} else {
					state = arena_state.ARENA_ENDED;
					display_bossbar.setProgress(1.0);
					display_bossbar.setStyle(BarStyle.SEGMENTED_6);

					Bukkit.setWhitelist(true);

					// @NOTE(Liman1): Make current game scoreboard
					Hologram scoreboard_hd = main_ffa.hd_api.createHologram(end_game_scoreboard_location);
					scoreboard_hd.getLines().appendText(ChatColor.YELLOW + "Resultados Arena FFA" + ChatColor.GRAY + " - " + ChatColor.WHITE + "Jugadores: " + leaderboard.size());
					scoreboard_hd.getLines().appendText("");
					
					int position = 1;
					for(UUID it : leaderboard) {
						Player player    = Bukkit.getPlayer(it);
						player_data data = main_ffa.instance.cache.get(it);
						
						if(player != null && data != null) {
							player.setLevel(position);
							player.setFireTicks(0);
							player.setArrowsInBody(0);
							player.setAbsorptionAmount(0);
							player.setHealth(20);
							player.setFoodLevel(20);
							player.getInventory().clear();
							player.getEquipment().clear();
							
							player.setInvulnerable(false);
							player.setInvisible(false);
							player.setGameMode(GameMode.SURVIVAL);
							
							switch(position) {
							case 1: {
								if(main_ffa.instance.arena_handler.player_first_place_location != null) {
									player.teleport(main_ffa.instance.arena_handler.player_first_place_location);
								} else {
									player.teleport(main_ffa.instance.arena_handler.player_join_location);
								}
								player.getEquipment().setItemInOffHand(item_utils.get_item(Material.GOLD_BLOCK, 1, ChatColor.GOLD + "¡Ganador de la Arena!", null, new Enchantment[] {Enchantment.DURABILITY}, new int[] {1}));
								player.getInventory().addItem(
										item_utils.get_item(Material.COOKED_CHICKEN, 1),
										item_utils.get_win_firework(6),
										item_utils.get_win_firework(3),
										item_utils.get_win_firework(5),
										item_utils.get_win_firework(4),
										item_utils.get_item(Material.EXPERIENCE_BOTTLE, 48),
										item_utils.get_item(Material.SNOWBALL, 16),
										item_utils.get_item(Material.GOAT_HORN, 1),
										item_utils.get_item(Material.CROSSBOW, 1),
										item_utils.get_item(Material.EGG, 16),
										item_utils.get_item(Material.MILK_BUCKET, 1),
										item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.JUMP, false, true),
										item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.JUMP, false, true),
										item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.JUMP, false, true));
								
								data.stats.global_arena_end_first_count += 1;
								main_ffa.instance.advancement_handler.handle_play_on_top_of_the_world_advancement(player);
								main_ffa.instance.advancement_handler.handle_play_end_on_top_advancement(player);
							} break;
							case 2: {
								if(main_ffa.instance.arena_handler.player_second_place_location != null) {
									player.teleport(main_ffa.instance.arena_handler.player_second_place_location);
								} else {
									player.teleport(main_ffa.instance.arena_handler.player_join_location);
								}
								
								player.getEquipment().setItemInOffHand(item_utils.get_item(Material.IRON_BLOCK, 1, ChatColor.WHITE + "¡Segundo Lugar!", null, new Enchantment[] {Enchantment.DURABILITY}, new int[] {1}));
								player.getInventory().addItem(
										item_utils.get_item(Material.EXPERIENCE_BOTTLE, 32),
										item_utils.get_win_firework(2),
										item_utils.get_win_firework(3),
										item_utils.get_win_firework(1),
										item_utils.get_win_firework(4),
										item_utils.get_item(Material.SNOWBALL, 8),
										item_utils.get_item(Material.GOAT_HORN, 1),
										item_utils.get_item(Material.EGG, 8),
										item_utils.get_item(Material.MILK_BUCKET, 1),
										item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.JUMP, false, true),
										item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.LUCK, false, false));

								data.stats.global_arena_end_second_count += 1;
								main_ffa.instance.advancement_handler.handle_play_end_on_top_advancement(player);
 							} break;
							case 3: {
								if(main_ffa.instance.arena_handler.player_third_place_location != null) {
									player.teleport(main_ffa.instance.arena_handler.player_third_place_location);
								} else {
									player.teleport(main_ffa.instance.arena_handler.player_join_location);
								}
								
								player.getEquipment().setItemInOffHand(item_utils.get_item(Material.COPPER_BLOCK, 1, ChatColor.GRAY + "¡Tercer Lugar!", null, new Enchantment[] {Enchantment.DURABILITY}, new int[] {1}));
								player.getInventory().addItem(
										item_utils.get_item(Material.EXPERIENCE_BOTTLE, 16),
										item_utils.get_win_firework(2),
										item_utils.get_win_firework(3),
										item_utils.get_win_firework(1),
										item_utils.get_win_firework(2),
										item_utils.get_item(Material.SNOWBALL, 4),
										item_utils.get_item(Material.GOAT_HORN, 1),
										item_utils.get_item(Material.EGG, 4),
										item_utils.get_item(Material.MILK_BUCKET, 1),
										item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.LUCK, false, false),
										item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.LUCK, false, false),
										item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.LUCK, false, false));

								data.stats.global_arena_end_third_count += 1;
								main_ffa.instance.advancement_handler.handle_play_end_on_top_advancement(player);
							} break;
							case 4: {
								if(main_ffa.instance.arena_handler.player_almost_place_location != null) {
									player.teleport(main_ffa.instance.arena_handler.player_almost_place_location);
								} else {
									player.teleport(main_ffa.instance.arena_handler.player_join_location);
								}
								
								player.getEquipment().setItemInOffHand(item_utils.get_item(Material.CHARCOAL, 1, ChatColor.GRAY + "¡Cuarto Lugar!", null, new Enchantment[] {Enchantment.DURABILITY}, new int[] {1}));
								player.getInventory().addItem(
										item_utils.get_item(Material.EXPERIENCE_BOTTLE, 8),
										item_utils.get_firework(2, Color.GRAY),
										item_utils.get_firework(3, Color.WHITE),
										item_utils.get_firework(1, Color.BLACK),
										item_utils.get_firework(2, Color.SILVER));

								data.stats.global_arena_end_almost_count += 1;
								main_ffa.instance.advancement_handler.handle_play_almost_on_top_advancement(player);
							} break;
							default:
								player.teleport(main_ffa.instance.arena_handler.player_not_winner_place_location);
							}
							
							player_data.update_player_stats_display(player, data);
							
							if(position <= 25) {
								String center_name    = StringUtils.center(ChatColor.GOLD   + "• " + position + " " + arena_kit.arena_kit_name_table[data.kit_type.ordinal()] + ChatColor.RESET + data.name, 16);
								String center_point   = StringUtils.center(ChatColor.YELLOW + " ★ " + data.stats.current_stats.point_count , 5);
								String center_streak  = StringUtils.center(ChatColor.GOLD   + "(" + data.stats.current_stats.highest_kill_streak + ")", 5);
								String center_kda     = StringUtils.center(ChatColor.GRAY   + " - " + ChatColor.WHITE + data.stats.current_stats.kill_count + "/" + data.stats.current_stats.death_count + "/" + data.stats.current_stats.assist_count, 5);
								String center_kdratio = StringUtils.center(" (" + String.format("%.1f", player_data.get_player_current_kdratio(data)) + ")", 5);
								
								String board_line = center_name + center_point + center_streak + center_kda + center_kdratio;
								scoreboard_hd.getLines().appendText(board_line);
							}
							/*
							if(position >= 1) {
								float width_distance = 5.0f;
								Position score_position = scoreboard_hd.getPosition();
								Location first_panel = new Location(end_game_scoreboard_location.getWorld(), score_position.getX() + width_distance, score_position.getY(), score_position.getZ());
								scoreboard_hd.setPosition(first_panel);
								
								Location second_panel = new Location(end_game_scoreboard_location.getWorld(), score_position.getX() - width_distance, score_position.getY(), score_position.getZ());
								scoreboard_hd = main_ffa.hd_api.createHologram(second_panel);
								scoreboard_hd.getLines().appendText("");
								scoreboard_hd.getLines().appendText("");
							}
							*/
							
							position += 1;
						}
					}
					
					// @NOTE(Liman1): Temporary we write all player data to a config.
					for(Entry<UUID, player_data> e : main_ffa.instance.cache.entrySet()) {
						player_data.save_player_stats(main_ffa.instance.player_data_folder, e.getValue());
					}
					
					// Remove from DB double points pvp
					for (UUID uuid : event_listener.doublePointsByPlayerName){
						extraPointsApi.PlayerExtraPointsAPI.takeFFAExtraAmount(uuid, 1);
					}
					
					update_arena_top_leaderboards();
				}
			} break;
			case ARENA_ENDED: {
				int hour   = calendar.get(Calendar.HOUR_OF_DAY); 
				int minute = calendar.get(Calendar.MINUTE);
				
				if((hour % 2 == 0) && minute == 55) {
					Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "stop");
				}
			} break;
		default:
			break;
		}
		
		// @NOTE(Liman1): Creation leaderboard every time.
		UUID top_array[] = new UUID[3];
		
		for(int i = 0; i < top_array.length; i++) {
			for(Entry<UUID, player_data> entry : main_ffa.instance.cache.entrySet()) {
				player_data player_data = entry.getValue();
				boolean ignore_player   = false;
				
				for(int j = 0; j < top_array.length; j++) {
					if(top_array[j] != null && top_array[j].equals(entry.getKey())) {
						ignore_player = true;
						break;
					}
				}
				
				if(ignore_player == false) {
					if(top_array[i] == null) {
						top_array[i] = entry.getKey();
					} else {
						player_data top_data = main_ffa.instance.cache.get(top_array[i]);
						
						if(top_data.stats.current_stats.point_count < player_data.stats.current_stats.point_count) {
							top_array[i] = entry.getKey();
						}
					}
				}
			}
		}

		// @NOTE(Liman1): Player updates.
		for(Entry<UUID, player_data> e : main_ffa.instance.cache.entrySet()) {
			Player player = Bukkit.getPlayer(e.getKey());
			
			if(player != null) {
				player_data data = e.getValue();

				// @NOTE(Liman1): Check performance. Updated scoreboard 1 time per second.
				if(elapsed_ticks % 20L == 0) {
					switch(state) {
						case ARENA_NOT_SET:
						case ARENA_STARTING:
						case ARENA_WARMING_UP: {
							// player_data.update_player_lobby_scoreboard(player, data);
						} break;
						case ARENA_PLAYING:
						case ARENA_ENDING: {
							player_data.update_player_scoreboard(player, data, top_array);
						} break;
						case ARENA_ENDED: {
							// player_data.update_player_end_scoreboard(player, data);
						} break;
					}
				}
				
				// @NOTE(Liman1): Remove player damage assists.
				for(int i = 0; i < data.assist_array.length; i++) {
					if(data.assist_array[i].player_id != null) {
						if(elapsed_ticks - data.assist_array[i].last_damage_time > 150L) { // 7.5 Seconds in ticks. 
							data.assist_array[i].player_id = null;
						}
					}
				}
				
				if(data.death_timer > 0.0) {
					if((elapsed_ticks - data.death_timer) > 50L) { // @NOTE(Liman1): Temporary use death_time variable. 2.5 Seconds in ticks. 
						data.death_timer = -1;

						arena_respawn.send_player_to_respawn_by_closest_player(player, main_ffa.instance.arena_handler.player_respawn_location_list, data);
						
						// @NOTE(Liman1): respawn player and show gui
						player.setGameMode(GameMode.SURVIVAL);
						player.setHealth(20);
						player.getInventory().clear();
						player.getEquipment().clear();
						
						data.change_kit_player_location = player.getLocation();
						data.change_kit_active          = true;
						data.change_kit_timer = elapsed_ticks;
					}
				}

				// @NOTE(Liman1): /lobby handlers
				if(data.back_to_lobby_timer > 0L) {
					long elapsed_back_to_lobby_ticks = elapsed_ticks - data.back_to_lobby_timer;
					if(elapsed_back_to_lobby_ticks > 20L * 3L) {
						data.back_to_lobby_timer = 0;
						
						if(player.isInvulnerable()) {
							data.death_timer = -1;
							player_data.close_client_menu(player, data);
						}
						
						data.death_respawn_timer = 0L;
						arena_kit.set_kit_to_player(player, data);
						player_data.update_player_stats_display(player, data);
						player.teleport(main_ffa.instance.arena_handler.player_join_location);
					} else {
						player.sendTitle("", ChatColor.GRAY + "Regresando..." + (3 - (elapsed_back_to_lobby_ticks / 20L)), 0, 20, 20);

						double distance_to_respawn_area = data.back_to_lobby_initial_location.distance(player.getLocation());
						if(distance_to_respawn_area > 1.5) {
							data.back_to_lobby_timer = 0;
							player.sendTitle("", ChatColor.GRAY + "Regreso Cancelado.", 0, 20, 10);
						}
					}
				}
				
				
				// @NOTE(Liman1): Region updates every tick.
				for(int i = 0; i < main_ffa.instance.arena_handler.arena_region_array.length; i++) {
					arena_region it = main_ffa.instance.arena_handler.arena_region_array[i];
					Location loc    = it.location;
					
					if(loc != null) {
						// @NOTE(Liman1): If player is inside region show titles.
						double distance_to_region = loc.distance(player.getLocation());
						
						if(distance_to_region < 2.5) {
							if(state.equals(arena_state.ARENA_PLAYING)) {
								data.first_spawn_region_type = it.type;
								
								// @NOTE(Liman1): Send player to arena.
								data.first_spawn_region_type = it.type;
								data.select_region_timer 	 = elapsed_ticks;
								
								player.sendTitle(arena_region.arena_region_name_table[data.first_spawn_region_type.ordinal()], arena_kit.arena_kit_name_table[data.kit_type.ordinal()], 0, 20, 20);
								
								boolean first_play = data.stats.current_stats.playing == false;
								if(first_play) arena_respawn.send_player_to_respawn_by_closest_player(player, main_ffa.instance.arena_handler.player_respawn_location_list, data);
								else 		   arena_respawn.send_player_to_respawn_by_type(player, main_ffa.instance.arena_handler.player_respawn_location_list, data);
								
								arena_kit.set_kit_to_player(player, data);
							} else if(state.equals(arena_state.ARENA_STARTING) || state.equals(arena_state.ARENA_WARMING_UP)){
								// @NOTE(Liman1): Show title
								if(data.first_spawn_region_type == null || !data.first_spawn_region_type.equals(it.type)) {
									data.first_spawn_region_type = it.type;
									data.select_region_timer 	 = elapsed_ticks;

									player.sendTitle(arena_region.arena_region_name_table[i], "§o§7" + "preparado", 0, 20, 20);
								} else if((elapsed_ticks - data.select_region_timer) > 20) {
									String r32_timer = String.format("%.1f", next_stage_timer); // @NOTE(Liman1): Temporary.
									player.sendTitle(arena_region.arena_region_name_table[i], "§o§7" + r32_timer, 0, 20, 20);
								}
							}
						}

						// @NOTE(Liman1): Show particles for first spawn region locations.
						if(distance_to_region < 25) {
							float radius = main_ffa.instance.rand.nextFloat(0.5f) + 0.75f;
			                
			                Location particle_location = new Location(loc.getWorld(), loc.getX(), loc.getY() + 1.0, loc.getZ());
			                particle_location.setX(loc.getX() + Math.cos(this.last_time) * radius);
			                particle_location.setZ(loc.getZ() + Math.sin(this.last_time) * radius);
			                
			                player.spawnParticle(Particle.PORTAL, particle_location, main_ffa.instance.rand.nextInt(5) + 5, 0.1, 0.1, 0.1);
						}
					}
	            }

				// @NOTE(Liman1): Special kits (YELLOW_KIT)
				if(elapsed_ticks % 5L == 0L) {
					if(data.final_kit_type.equals(arena_kit_type.AQUA_KIT)) {
						if(main_ffa.instance.arena_handler.player_join_location.distance(player.getLocation()) > 50.0) { // @NOTE(Liman1): temporary. We ignore this if the player is close the lobby. 
							if(player.isInWater()) {
								boolean is_player_in_combat = false;
								
								for(int i = 0; i < data.assist_array.length; i++) {
									damager_log_info jdamager_info = data.assist_array[i];
									if(jdamager_info.player_id != null) {
										is_player_in_combat = true;
										break;
									}
								}
								
								if(is_player_in_combat == false) {
									player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 5, 0));
								}
								
								if(player.getRemainingAir() < player.getMaximumAir()) {
									player.setRemainingAir(player.getRemainingAir() + 15);
								}
							} else {
								if(player.getRemainingAir() > - 35.0) {
									player.setRemainingAir(player.getRemainingAir() - 3);
								}
							}
						}
					}
				}
				
				// @NOTE(Liman1): Hotbar message information
				if(elapsed_ticks % 20L == 0) {
					if(!magic_stick.is_holding_magic_stick(player)) { // @NOTE(Liman1): Temporary if. used for OP players.
						
						if(data.change_kit_active) {
							message_utils.send_hotbar_message(player, ChatColor.GRAY + "Escribe " + ChatColor.WHITE + "/lobby" + ChatColor.GRAY + " para volver al inicio.");
						} else {
							message_utils.send_hotbar_message(player, arena_kit.arena_kit_name_table[data.kit_type.ordinal()] + ChatColor.GRAY + " ⋅ " + arena_region.arena_region_name_table[data.first_spawn_region_type.ordinal()]);
						}
					}
				}

				if(elapsed_ticks % 3L == 0) {
					// @NOTE(Liman1): Show kit changer UI. Temporary use HolographicsDisplay.
					if(data.change_kit_active) {
						double distance_to_menu = data.change_kit_player_location.distance(player.getLocation());
						if(distance_to_menu > 1.0 || (elapsed_ticks - data.change_kit_timer) > 20L * 10) { // @NOTE(Liman1): Use variable. e.g. menu_active_time.
							player_data.close_client_menu(player, data);
						}
					}
					
					if(data.change_kit_active) {
						Vector item_rotation = player.getLocation().getDirection().normalize();
						item_rotation.setY(0.0f);
						item_rotation.multiply(1.25);
						
						int item_display_count = 4;
						double rotation_step = 160.0 / (double) 4; // ARENA_KIT_COUNT
						
						if(data.change_kit_player_direction == null) {
							data.change_kit_player_direction = new Vector(item_rotation.getX(), item_rotation.getY(), item_rotation.getZ());
						} else {
							if(item_rotation.distance(data.change_kit_player_direction) > 2.0) {
								data.change_kit_player_direction = new Vector(item_rotation.getX(), item_rotation.getY(), item_rotation.getZ());
							} else {
								item_rotation = new Vector(data.change_kit_player_direction.getX(), data.change_kit_player_direction.getY(), data.change_kit_player_direction.getZ());
							}
						}
						
						item_rotation.rotateAroundY(Math.toRadians(rotation_step * ((double) item_display_count / 2.0) * -1.0));
						
						for(int i = 0; i < item_display_count; i++) {
							String kit_name    = arena_kit.arena_kit_name_table[i];
							ItemStack kit_item = main_ffa.instance.arena_handler.arena_kit_array[i].editor_kit_icon;
							
							Location item_position = player.getEyeLocation();
							item_position.add(item_rotation);
							item_position.add(0, 0.25, 0);
							
							if(data.change_kit_item_hologram[i] == null) {
								Hologram item_hologram = main_ffa.hd_api.createHologram(player.getEyeLocation());
								item_hologram.getLines().appendText(kit_name);
								item_hologram.getLines().appendItem(kit_item);

								VisibilitySettings visibility_settings = item_hologram.getVisibilitySettings();
								
								visibility_settings.setGlobalVisibility(Visibility.HIDDEN);
								visibility_settings.setIndividualVisibility(player, Visibility.VISIBLE);
								
								data.change_kit_item_hologram[i] = item_hologram;
							} else {
								data.change_kit_item_hologram[i].setPosition(item_position);
							}
							
							item_rotation.rotateAroundY(Math.toRadians(rotation_step));
						} 
					}

					// @NOTE(Liman1): Show per player particles for equiped kit.
					for(int i = 0; i < main_ffa.instance.arena_handler.arena_kit_array.length; i++) {
						arena_kit kit = main_ffa.instance.arena_handler.arena_kit_array[i];
						arena_kit_type kit_type = arena_kit_type.values()[i];
						
						if(player != null &&  kit.npc_entity != null && kit_type.equals(e.getValue().kit_type)) {
							float radius = 1.0f;
			                
			                Location particle_location = new Location(kit.location.getWorld(), kit.location.getX(), kit.location.getY() + 0.15, kit.location.getZ());
			                particle_location.setX(kit.location.getX() + Math.cos(this.last_time) * radius);
			                particle_location.setZ(kit.location.getZ() + Math.sin(this.last_time) * radius);
			                
			                player.spawnParticle(Particle.REDSTONE, particle_location, 1, new Particle.DustOptions(arena_kit.arena_kit_color_table[i], 1));
			            }
					}
				}
			}
		}

		// @NOTE(Liman1): Refills jars
		if(state.equals(arena_state.ARENA_PLAYING) && elapsed_ticks % (20L * 30L) == 0 && main_ffa.instance.world != null) {
			refill_loot_jars();
		}
		
		// @NOTE(Liman1): Spawn rabbits and chickens for Hunter kit.
		if(state.equals(arena_state.ARENA_PLAYING) && elapsed_ticks % 100L == 0 && main_ffa.instance.world != null) {
			for(arena_respawn it : player_respawn_location_list) {
				
				if(Bukkit.getOnlinePlayers().size() == 0 || it.location.getChunk() == null || !it.location.getChunk().isLoaded() || !it.location.getChunk().isEntitiesLoaded()) {
					continue;
				}
				
				BoundingBox bounding_box = new BoundingBox(it.location.getX() - 25.0, it.location.getY() - 25.0, it.location.getZ() - 25.0, 
												  		   it.location.getX() + 25.0, it.location.getY() + 25.0, it.location.getZ() + 25.0);
				
				int rabbit_count  = 0;
				int chicken_count = 0;
				
				for(Entity entity : main_ffa.instance.world.getNearbyEntities(bounding_box)) {
					if(entity != null) {
						if(entity.getType().equals(EntityType.RABBIT)) {
							rabbit_count += 1;
						} else if(entity.getType().equals(EntityType.CHICKEN)) {
							chicken_count += 1;
						}
					}
				}
				
				if(chicken_count < MAX_CHICKEN_PER_CHUNK) {
					double x1 = 2.5 - main_ffa.instance.rand.nextDouble() * 5.0;
					double z1 = 2.5 - main_ffa.instance.rand.nextDouble() * 5.0;
				
					Location new_location = new Location(it.location.getWorld(), it.location.getX() + x1, it.location.getY(), it.location.getZ() + z1);
					Block block = main_ffa.instance.world.getHighestBlockAt(new_location);
					
					if(block != null) {
						main_ffa.instance.world.spawnEntity(block.getLocation().add(0, 1, 0), EntityType.CHICKEN);
					}
				}
				
				if(rabbit_count < MAX_RABBIT_PER_CHUNK) {
					double x1 = 2.5 - main_ffa.instance.rand.nextDouble() * 5.0;
					double z1 = 2.5 - main_ffa.instance.rand.nextDouble() * 5.0;

					Location new_location = new Location(it.location.getWorld(), it.location.getX() + x1, it.location.getY(), it.location.getZ() + z1);
					Block block = main_ffa.instance.world.getHighestBlockAt(new_location);
					
					if(block != null) {
						main_ffa.instance.world.spawnEntity(block.getLocation().add(0, 1, 0), EntityType.RABBIT);
					}
				}
			}
		}
		
		// @NOTE(Liman1): Update random kit npc equipment. This code needs rewrite.
		boolean step_by_step = false;
		long step_speed      = 8L; 
		
		if(elapsed_ticks % step_speed == 0) {
			final int VISUALIZE_KIT_COUNT = ARENA_KIT_COUNT - 1; // @NOTE(Liman1): random_kit is ignored.
			
			arena_kit_type kit_type = arena_kit_type.UNDEFINED_KIT;
			arena_kit kit 	        = main_ffa.instance.arena_handler.arena_kit_array[kit_type.ordinal()];
			
			if(kit_type.equals(arena_kit_type.UNDEFINED_KIT) && kit.npc_entity != null) {
				ArmorStand npc_entity = kit.npc_entity;
				int kit_index  	   = kit_random_visualizer_index / VISUALIZE_KIT_COUNT;
				int next_kit_index = (kit_index + 1 == VISUALIZE_KIT_COUNT) ? 0 : (kit_index+1);

				arena_kit next_kit  = main_ffa.instance.arena_handler.arena_kit_array[next_kit_index];
				int slot_item_index = kit_random_visualizer_index % VISUALIZE_KIT_COUNT;

				ItemStack temporary_array[] = npc_entity.getEquipment().getArmorContents();
				if(step_by_step) {
					int next_item_index = next_kit_index * 4;
					temporary_array[slot_item_index] = kit_armor_contents_array[next_item_index + slot_item_index];
					
					switch(slot_item_index) {
					case 0: {
					} break;
					case 1: {
						npc_entity.setLeftLegPose(next_kit.left_leg_pose);
						npc_entity.setRightLegPose(next_kit.right_leg_pose);
					} break;
					case 2: {
						npc_entity.setBodyPose(next_kit.body_pose);
						
						npc_entity.setLeftArmPose(next_kit.left_arm_pose);
						npc_entity.setRightArmPose(next_kit.right_arm_pose);
						
						npc_entity.getEquipment().setItemInMainHand(next_kit.npc_main_hand);
						npc_entity.getEquipment().setItemInOffHand(next_kit.npc_off_hand);
					} break;
					case 3: {
						npc_entity.setHeadPose(next_kit.head_pose);
					} break;
					}
				} else {
					temporary_array[0] = next_kit.armor_contents[0];
					temporary_array[1] = next_kit.armor_contents[1];
					temporary_array[2] = next_kit.armor_contents[2];
					temporary_array[3] = next_kit.armor_contents[3];

					kit.npc_top_entity.getEquipment().setItemInMainHand(next_kit.npc_main_hand);
					kit.npc_top_entity.getEquipment().setItemInOffHand(next_kit.npc_off_hand);
					npc_entity.getEquipment().setItemInMainHand(next_kit.npc_main_hand);
					npc_entity.getEquipment().setItemInOffHand(next_kit.npc_off_hand);
				}

				kit.npc_top_entity.setCustomName(arena_kit.arena_kit_name_color_table[next_kit_index] + arena_kit.arena_kit_name_table[arena_kit_type.UNDEFINED_KIT.ordinal()]);
				kit.npc_top_entity.getEquipment().setArmorContents(temporary_array);
				
				npc_entity.setCustomName(arena_kit.arena_kit_name_color_table[next_kit_index] + arena_kit.arena_kit_name_table[arena_kit_type.UNDEFINED_KIT.ordinal()]);
				npc_entity.getEquipment().setArmorContents(temporary_array);
				
				int max_kit_random_visualizer_index = (VISUALIZE_KIT_COUNT * VISUALIZE_KIT_COUNT) - 1;
				kit_random_visualizer_index += 1;
				if(kit_random_visualizer_index > max_kit_random_visualizer_index) {
					kit_random_visualizer_index = 0;
				}
			}
		}
		
    	elapsed_ticks += 1;
    	last_time = current_time;
    }

	public void startup() {
		main_ffa.instance.arena_handler.clear_arena_entities();
		
		for(int i = 0; i < arena_kit_type.values().length; i++) {
			arena_kit_array[i].spawn_npc_entity(arena_kit_type.values()[i]);
		}

		// @NOTE(Liman1): Temporary this needs to have all kits initialized.
		kit_armor_contents_array = new ItemStack[ARENA_KIT_COUNT*ARENA_KIT_COUNT];
		int index = 0;
		for(int i = 0; i < ARENA_KIT_COUNT-1; i++) { // @NOTE(Liman1): random_kit is ignored.
			arena_kit kit = arena_kit_array[i];
			if(kit != null) {
				for(ItemStack item : kit.armor_contents) {
					kit_armor_contents_array[index++] = item;
				}
			}
		}
		
		arena_top_data_array[0].location = arena_top_first_location;
		arena_top_data_array[1].location = arena_top_second_location;
		arena_top_data_array[2].location = arena_top_third_location;
		arena_top_data_array[3].location = arena_top_almost_location;

		for(Player p : Bukkit.getOnlinePlayers()) {
			main_ffa.instance.global_interface.show(p);
		}
		
		// @NOTE(Liman1): arena_handler update loop.
		runTaskTimer(main_ffa.instance, 0, 1);
		

		for(Location loc : loot_pots_location_list) {
			loc.getBlock().setType(Material.AIR);
		}
		
		refill_loot_jars();
	}

	public void cleanup() {
		main_ffa.instance.arena_handler.clear_arena_entities();
		
		for(arena_kit it : arena_kit_array) {
			if(it.npc_entity != null) {
				it.npc_entity.remove();
			}
			if(it.npc_top_entity != null) {
				it.npc_top_entity.remove();
			}
		}
		
		for(arena_top_data it : arena_top_data_array) {
			if(it.hologram != null) {
				it.hologram.delete();
			}
			if(it.npc != null) {
				it.npc.despawn();
				it.npc.destroy();
			}
		}

		if(main_ffa.instance.world != null) {
			for(Entity e : main_ffa.instance.world.getEntities()) {
				if(e != null && (e.getType().equals(EntityType.ARMOR_STAND) || e.getType().equals(EntityType.CHICKEN) || e.getType().equals(EntityType.RABBIT))) {
					e.remove();
				}
			}
		}
	}

	public void update_arena_top_leaderboards() {
		class player_top_data {
			public String name;
			public int win_count;
			public int played_count;
			public int point_count;
			public int k,d,a;
		}
		
		List<player_top_data> top_win_players = new ArrayList<player_top_data>();
		player_top_data top_kit_players[] = new player_top_data[arena_kit_type.values().length]; 
		
		for(File file : main_ffa.instance.player_data_folder.listFiles()) {
			if(file != null && file.exists()) {

				FileConfiguration file_data = YamlConfiguration.loadConfiguration(file);
				player_top_data it = new player_top_data();

				// @NOTE(Liman1): Temporary, read config entries.
				it.name = file.getName().substring(0, file.getName().length() - 4);
				if(file_data.contains("global_arena_end_first_count")) 	it.win_count = file_data.getInt("global_arena_end_first_count"); 
				if(file_data.contains("global_arena_played_count")) 	it.played_count = file_data.getInt("global_arena_played_count"); 
				if(file_data.contains("global_arena_point_count"))  	it.point_count  = file_data.getInt("global_arena_point_count"); 
				if(file_data.contains("global_kill_count")) 	  	  	it.k = file_data.getInt("global_kill_count"); 
				if(file_data.contains("global_death_count")) 		  	it.d = file_data.getInt("global_death_count"); 
				if(file_data.contains("global_assist_count"))  	  		it.a = file_data.getInt("global_assist_count"); 
				
				if(top_win_players.isEmpty()) {
					top_win_players.add(it);
				} else {
					int add_index = top_win_players.size();
					
					for(int i = 0; i < top_win_players.size(); i++) {
						player_top_data top_data = top_win_players.get(i);
						
						int top_data_points = top_data.win_count * 10000 + (top_data.k * 10) + (top_data.a);
						int it_data_points  = it.win_count * 10000 + (it.k * 10) + (it.a);
						
						if(top_data_points < it_data_points) {
							add_index = i;
							break;
						}
					}
					
					top_win_players.add(add_index, it);
					if(top_win_players.size() == 5) {
						top_win_players.remove(4);
					}
				}

				for(int i = 0; i < arena_kit.arena_kit_type.values().length; i++) {
					arena_kit_type kit_type = arena_kit.arena_kit_type.values()[i];
					player_top_data kit_top = new player_top_data();
					kit_top.name 		 = it.name;
					kit_top.win_count 	 = it.win_count;
					kit_top.played_count = it.played_count;
					kit_top.point_count  = it.point_count;

					// @NOTE(Liman1): Temporary, read config kit entries.
					switch(kit_type) {
						case BLUE_KIT: {
							if(file_data.contains("blue_kill_count"))   kit_top.k = file_data.getInt("blue_kill_count"); 
							if(file_data.contains("blue_death_count"))  kit_top.d = file_data.getInt("blue_death_count"); 
							if(file_data.contains("blue_assist_count")) kit_top.a = file_data.getInt("blue_assist_count"); 
						} break;
						case GRAY_KIT: {
							if(file_data.contains("gray_kill_count"))   kit_top.k = file_data.getInt("gray_kill_count"); 
							if(file_data.contains("gray_death_count"))  kit_top.d = file_data.getInt("gray_death_count"); 
							if(file_data.contains("gray_assist_count")) kit_top.a = file_data.getInt("gray_assist_count"); 
						} break;
						case GREEN_KIT: {
							if(file_data.contains("green_kill_count"))   kit_top.k = file_data.getInt("green_kill_count"); 
							if(file_data.contains("green_death_count"))  kit_top.d = file_data.getInt("green_death_count"); 
							if(file_data.contains("green_assist_count")) kit_top.a = file_data.getInt("green_assist_count"); 
						} break;
						case PURPLE_KIT: {
							if(file_data.contains("purple_kill_count"))   kit_top.k = file_data.getInt("purple_kill_count"); 
							if(file_data.contains("purple_death_count"))  kit_top.d = file_data.getInt("purple_death_count"); 
							if(file_data.contains("purple_assist_count")) kit_top.a = file_data.getInt("purple_assist_count"); 
						} break;
						case AQUA_KIT: {
							if(file_data.contains("aqua_kill_count"))   kit_top.k = file_data.getInt("aqua_kill_count"); 
							if(file_data.contains("aqua_death_count"))  kit_top.d = file_data.getInt("aqua_death_count"); 
							if(file_data.contains("aqua_assist_count")) kit_top.a = file_data.getInt("aqua_assist_count"); 
						} break;
						case YELLOW_KIT: {
							if(file_data.contains("yellow_kill_count"))   kit_top.k = file_data.getInt("yellow_kill_count"); 
							if(file_data.contains("yellow_death_count"))  kit_top.d = file_data.getInt("yellow_death_count"); 
							if(file_data.contains("yellow_assist_count")) kit_top.a = file_data.getInt("yellow_assist_count"); 
						} break;
					case UNDEFINED_KIT: {
						if(file_data.contains("random_kill_count"))   kit_top.k = file_data.getInt("random_kill_count"); 
						if(file_data.contains("random_death_count"))  kit_top.d = file_data.getInt("random_death_count"); 
						if(file_data.contains("random_assist_count")) kit_top.a = file_data.getInt("random_assist_count"); 
					} break;
					}

					// @NOTE(Liman1): Calculating points earned, maybe add to the file.
					kit_top.point_count = (kit_top.k * player_data.REWARD_KILL_COUNT) + (kit_top.a * player_data.REWARD_ASSIST_COUNT);
					if(top_kit_players[i] == null) {
						top_kit_players[i] = kit_top;
					} else {
						if(top_kit_players[i].point_count < kit_top.point_count) {
							top_kit_players[i] = kit_top;
						}
					}
				}
				
			}
		}
		
		for(int i = 0; i < top_win_players.size(); i++) {
			if(arena_top_data_array[i].location == null) {
				continue;
			}
			
			player_top_data top_data = top_win_players.get(i);
		
			if(arena_top_data_array[i].npc == null) {
				arena_top_data_array[i].npc = CitizensAPI.getNPCRegistry().createNPC(EntityType.PLAYER, ChatColor.GOLD + top_data.name); 
				arena_top_data_array[i].npc.spawn(arena_top_data_array[i].location);
				arena_top_data_array[i].npc.addTrait(LookClose.class);
			} else {
				arena_top_data_array[i].npc.setName(ChatColor.GOLD + top_data.name);
			}
		
			Location info_location = new Location(arena_top_data_array[i].location.getWorld(), 
					arena_top_data_array[i].location.getX(), arena_top_data_array[i].location.getY() + 3.0, arena_top_data_array[i].location.getZ(), 
					arena_top_data_array[i].location.getYaw(), arena_top_data_array[i].location.getPitch());
			
			if(arena_top_data_array[i].hologram == null) {
				arena_top_data_array[i].hologram = main_ffa.hd_api.createHologram(info_location);
			} else {
				arena_top_data_array[i].hologram.getLines().clear();
			}

			float kd_ratio = (top_data.k > 0) ? (float) (top_data.k) / (float) (top_data.d) : top_data.k;
			arena_top_data_array[i].hologram.getLines().appendText(ChatColor.WHITE + "Victorias: " + ChatColor.YELLOW + top_data.win_count);
			arena_top_data_array[i].hologram.getLines().appendText(ChatColor.WHITE + "" + top_data.k + "/" + top_data.d + "/" + top_data.a + ChatColor.GRAY + " - K/D: " + String.format("%.1f", kd_ratio));
		}
		
		for(int i = 0; i < arena_kit.arena_kit_type.values().length; i++) { 
			arena_kit kit = main_ffa.instance.arena_handler.arena_kit_array[i];
			
			if(kit.top_location != null) {
				Location info_location = new Location(kit.top_location.getWorld(), kit.top_location.getX(), kit.top_location.getY() + 3.0, kit.top_location.getZ(), kit.top_location.getYaw(), kit.top_location.getPitch());
				
				if(kit.top_hologram == null) {
					kit.top_hologram = main_ffa.hd_api.createHologram(info_location);
				} else {
					kit.top_hologram.getLines().clear();
				}
				
				if(top_kit_players[i] != null) {
					kit.top_hologram.getLines().appendText(arena_kit.arena_kit_name_color_table[i] + top_kit_players[i].name);
					kit.top_hologram.getLines().appendText(top_kit_players[i].k + "/" + top_kit_players[i].d + "/" + top_kit_players[i].a);
				}
			}
		}
	}
}
