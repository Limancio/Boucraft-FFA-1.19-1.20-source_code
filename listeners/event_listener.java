package listeners;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.DecoratedPot;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityAirChangeEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerRiptideEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerTakeLecternBookEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupArrowEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.util.Vector;

import core.arena_kit;
import core.arena_kit.arena_kit_type;
import core.arena_region;
import core.arena_region.region_type;
import core.arena_respawn;
import core.damager_log_info;
import core.player_data;
import editor.magic_stick;
import editor.magic_stick.stick_mode;
import plugin.main_ffa;
import user_interface.kit_selector_inventory_holder;
import user_interface.stadistic_gui;
import user_interface.stadistic_inventory_holder;
import utils.item_utils;
import utils.message_utils;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static core.arena_handler.arena_state.ARENA_ENDED;
import static core.arena_handler.arena_state.ARENA_ENDING;

public class event_listener implements Listener {

	//
	// @NOTE: Player join/quit Handlers
	//
	public static final List<UUID> doublePointsByPlayerName = new ArrayList<>();

	@EventHandler
	public void PlayerJoinEvent(PlayerJoinEvent e) {
		Player player = e.getPlayer();
		player_data.handle_player_first_join(player);

		// only add points if arena isn't finished
		if (main_ffa.instance.arena_handler.state != ARENA_ENDING && main_ffa.instance.arena_handler.state != ARENA_ENDED){
			Bukkit.getScheduler().runTaskAsynchronously(main_ffa.instance, new Runnable() {
				@Override
				public void run() {
					int doublePoints = extraPointsApi.PlayerExtraPointsAPI.getFFAExtraAmount(player.getUniqueId());

					if (doublePoints > 0){
						Bukkit.getScheduler().runTask(main_ffa.instance, new Runnable() {
							@Override
							public void run() {
								synchronized(doublePointsByPlayerName) {
									doublePointsByPlayerName.add(player.getUniqueId());
								}
							}
						});
					}
				}
			});
		}
	}
	
	@EventHandler
	public void PlayerQuitEvent(PlayerQuitEvent e) {
		main_ffa.instance.global_interface.unshow(e.getPlayer());
	}
	
	//
	// @NOTE: Simple Handlers
	//
	
	@EventHandler
	public void PlayerTakeLecternBookEvent(PlayerTakeLecternBookEvent e) {
		e.setCancelled(true);
	}
	
	@SuppressWarnings("deprecation")
	@EventHandler
	public void PlayerPickupArrowEvent(PlayerPickupArrowEvent e) {
		Player player = e.getPlayer();
		if(player.isInvisible()) {
			e.setCancelled(true);
		}
	}
	
	@EventHandler (priority = EventPriority.HIGHEST)
	public void InventoryClickEvent(InventoryClickEvent e) {
		if(e.getWhoClicked().getOpenInventory() != null && e.getWhoClicked().getOpenInventory().getTopInventory() != null) {
			Inventory inventory = e.getWhoClicked().getOpenInventory().getTopInventory();
			
			if(inventory.getHolder() != null && inventory.getHolder() instanceof stadistic_inventory_holder) {
				e.setCancelled(true);
				
				switch(e.getClick()) {
				case LEFT:
				case SHIFT_LEFT: {
					if(e.getCurrentItem() != null && e.getCurrentItem().getType().equals(Material.OAK_SIGN)) {
						Player player = (Player) e.getWhoClicked();
						player_data player_data = main_ffa.instance.cache.get(player.getUniqueId());
						
						stadistic_gui.share_player_stadistic(player, player_data);
						player.closeInventory();
					}
				} break;
				case CONTROL_DROP:
				case CREATIVE:
				case DOUBLE_CLICK:
				case DROP:
				case MIDDLE:
				case NUMBER_KEY:
				case RIGHT:
				case SHIFT_RIGHT:
				case SWAP_OFFHAND:
				case UNKNOWN:
				case WINDOW_BORDER_LEFT:
				case WINDOW_BORDER_RIGHT:
					break;
				}
			} else if(inventory.getHolder() != null && e.getCurrentItem() != null && inventory.getHolder() instanceof kit_selector_inventory_holder) {
				Material current_item_type = e.getCurrentItem().getType();
				switch(e.getClick()) {
				case LEFT:
				case SHIFT_LEFT: {
					Player player = (Player) e.getWhoClicked();
					player_data player_data = main_ffa.instance.cache.get(player.getUniqueId());
				
					for(int i = 0; i < main_ffa.instance.arena_handler.arena_kit_array.length; i++) {
						arena_kit kit = main_ffa.instance.arena_handler.arena_kit_array[i];

						if(current_item_type.equals(kit.editor_kit_icon.getType())) {
							boolean is_player_in_lobby =  (main_ffa.instance.arena_handler.player_join_location.distance(player.getLocation()) < 50.0); // @NOTE: Temporary.
							if(player_data.stats.current_stats.playing == false || player_data.change_kit_active == true || is_player_in_lobby) {
								player_data.kit_type = kit.type;
								
								arena_kit.set_kit_to_player(player, player_data);
								player.sendMessage(ChatColor.GRAY+""+ChatColor.ITALIC+"[Arena FFA]: ¡Has elegido tu nuevo Kit!");
								
								player.closeInventory();
							} else {
								player_data.kit_type = kit.type;
								player.sendMessage(ChatColor.GRAY+""+ChatColor.ITALIC+"[Arena FFA]: Kit elegido para la proxima reaparición.");
								
								player.closeInventory();
							}
						}
					}
				
					if(current_item_type.equals(Material.SPRUCE_DOOR)) {
						core.player_data.try_to_send_player_to_lobby(player, player_data);
						player.closeInventory();
					}
				} break;
				case CONTROL_DROP:
				case CREATIVE:
				case DOUBLE_CLICK:
				case DROP:
				case MIDDLE:
				case NUMBER_KEY:
				case RIGHT:
				case SHIFT_RIGHT:
				case SWAP_OFFHAND:
				case UNKNOWN:
				case WINDOW_BORDER_LEFT:
				case WINDOW_BORDER_RIGHT:
					break;
				}
				
				e.setCancelled(true);
			}
		}
	}
	
	@EventHandler
	public void PlayerInteractEntityEvent(PlayerInteractEntityEvent e) {
		if(e.isCancelled() == false) {
			Player player = e.getPlayer();
			
			if(e.getRightClicked() != null && main_ffa.instance.arena_handler.npc_stadistics != null && e.getRightClicked().getUniqueId().equals(main_ffa.instance.arena_handler.npc_stadistics.getEntity().getUniqueId())) { // @NOTE(Liman1): Temporary handling by name...
				player_data data = main_ffa.instance.cache.get(player.getUniqueId());
				main_ffa.instance.stadistic_gui.show_player_stadistic_gui(player, data);
			}
		}
	}
	
	@EventHandler
	public void EntityChangeBlockEvent(EntityChangeBlockEvent  e) {
		if(e.getBlock().getType().equals(Material.BIG_DRIPLEAF)) {
			e.setCancelled(true);
		}
	}

	@EventHandler
	public void EntityDropItemEvent(EntityDropItemEvent e) {
		e.setCancelled(true);
	}
	
	@EventHandler
	public void ProjectileLaunchEvent(ProjectileLaunchEvent e) {
		if(e.getEntity() instanceof Arrow) {
			e.getEntity().setTicksLived(1200 - (10 * 20));
		}
	}
	
	@EventHandler
	public void PlayerDropItemEvent(PlayerDropItemEvent e) {
		if(e.getItemDrop().getItemStack() != null) {
			if(e.getItemDrop().getItemStack().containsEnchantment(Enchantment.BINDING_CURSE)) {
				e.setCancelled(true);
				return;
			}
		}
		
		e.getItemDrop().setOwner(e.getPlayer().getUniqueId());
		e.getItemDrop().setCustomNameVisible(true);
		e.getItemDrop().setCustomName(ChatColor.GRAY + e.getPlayer().getName());
		e.getItemDrop().setTicksLived(6000 - (10 * 20));
	}

	//
	// @NOTE: Player damage/hurt/death interaction handlers.
	//

	@EventHandler (priority = EventPriority.HIGHEST)
	public void PlayerDeathEvent(PlayerDeathEvent e) {
		Player player = e.getEntity();
		e.getDrops().clear();
		e.setDroppedExp(0);
		
		player.spigot().respawn();
		player_data.handle_player_death(player, player.getName(), null, 0, false);
		
		// @NOTE(Liman1): Players should not death. Log information.
		Bukkit.getLogger().warning("Death of " + player.getName() + ". This should not happen.");
	}

	@EventHandler (priority = EventPriority.HIGHEST)
	public void EntityDamageByBlockEvent(EntityDamageByBlockEvent e) {
		if(e.getEntity() instanceof Player) {
			Player player = (Player) e.getEntity();

			if(player_data.player_should_be_death(player, e.getFinalDamage())) {
				e.setCancelled(true);
				player_data.handle_player_death(player, e.getCause().name().toLowerCase(), null, 0, false);
			}
		}
	}

	@EventHandler (priority = EventPriority.HIGHEST)
	public void EntityDamageEvent(EntityDamageEvent e) {
		if(e.getEntity() instanceof Player) {
			Player player = (Player) e.getEntity();
			String cause = e.getCause().name().toLowerCase();
			
			switch(e.getCause()) {
			case KILL:
			case BLOCK_EXPLOSION:
			case CONTACT:
			case CRAMMING:
			case CUSTOM:
			case DRAGON_BREATH:
			case DROWNING:
			case DRYOUT:
			case ENTITY_EXPLOSION:
			case FALL:
			case FIRE:
			case FIRE_TICK:
			case FLY_INTO_WALL:
			case FREEZE:
			case HOT_FLOOR:
			case LAVA:
			case LIGHTNING:
			case MELTING:
			case SONIC_BOOM:
			case STARVATION:
			case SUFFOCATION:
			case THORNS:
			case WITHER:
			case FALLING_BLOCK: {
				if(player_data.player_should_be_death(player, e.getFinalDamage())) {
					e.setCancelled(true);
					
					boolean death_by_fall = (e.getCause().equals(DamageCause.FALL));
					
					player_data.handle_player_death(player, cause, null, 0, death_by_fall);
				}
			} break;
			case VOID:
			case MAGIC:
			case ENTITY_ATTACK:
			case ENTITY_SWEEP_ATTACK:
			case POISON:
			case PROJECTILE: {
				if(player_data.player_should_be_death(player, e.getFinalDamage())) {
					// @NOTE: Ignored handled in EntityDamageByEntityEvent.
					e.setCancelled(true);
				}
			} break;
			case SUICIDE: {
				e.setCancelled(true);
				
				player_data.handle_player_death(player, cause, null, 0, false);
			} break;
			}
		}
	}
	
	@EventHandler (priority = EventPriority.HIGHEST)
	public void EntityDamageByEntityEvent(EntityDamageByEntityEvent e) {
		if(e.getEntity() instanceof Player) {
			Player player = (Player) e.getEntity();
			
			boolean ignore_hit = false;
			if(e.getDamager() instanceof Player) {
				Player damager = (Player) e.getDamager();
				
				if(damager.isInvisible()) {
					ignore_hit = true;
					e.setCancelled(true);
				}
			}
			
			if(ignore_hit == false) {
		        // @NOTE(Liman1): variables used for advancement.
				EntityType damage_deal_by = null;
				
				Player damager = null;
				double attack_distance = 0.0;
				String cause   = e.getCause().name().toLowerCase();
				
				if(e.getDamager() instanceof Player) {
					damage_deal_by = EntityType.PLAYER;
					
					damager = (Player) e.getDamager();
					attack_distance = player.getLocation().distance(damager.getLocation());
				} else if(e.getDamager() instanceof ThrownPotion) {
					damage_deal_by = EntityType.SPLASH_POTION;
					
					ThrownPotion potion = (ThrownPotion) e.getDamager();
					if(potion.getShooter() instanceof Player) {
						damager = (Player) potion.getShooter();
						attack_distance = potion.getLocation().distance(damager.getLocation());
					}
				} else if(e.getDamager() instanceof EnderPearl) {
					damage_deal_by = EntityType.SPLASH_POTION;
					
					EnderPearl potion = (EnderPearl) e.getDamager();
					if(potion.getShooter() instanceof Player) {
						damager = (Player) potion.getShooter();
						attack_distance = potion.getLocation().distance(damager.getLocation());
					}
				} else if(e.getDamager() instanceof Projectile) {
					damage_deal_by = EntityType.ARROW;
					
					Projectile projectile = (Projectile) e.getDamager();
					if(projectile.getShooter() instanceof Player) {
						damager = (Player) projectile.getShooter();
						attack_distance = projectile.getLocation().distance(damager.getLocation());

				        // @NOTE(Liman1): advancement data handle
			        	player_data damager_data = main_ffa.instance.cache.get(damager.getUniqueId());
		        		main_ffa.instance.advancement_handler.handle_green_fire_arrow_advancement(damager, damager_data, projectile.getFireTicks());
					}
					
					projectile.remove();
				} else if(e.getDamager() instanceof AreaEffectCloud) {
					damage_deal_by = EntityType.AREA_EFFECT_CLOUD;
					
					AreaEffectCloud cloud = (AreaEffectCloud) e.getDamager();
					if(cloud.getSource() instanceof Player) {
						damager = (Player) cloud.getSource();
						attack_distance = cloud.getLocation().distance(damager.getLocation());
					}
				}

				double inflicted_damage = e.getFinalDamage();
				
				if(damager != null) {
					cause = damager.getName();
					player_data victim_data = main_ffa.instance.cache.get(player.getUniqueId());
					
					boolean add_new_damager = true;
					for(damager_log_info it : victim_data.assist_array) {
						if(it.player_id != null && it.player_id.equals(damager.getUniqueId())) {
							it.last_damage_time = main_ffa.instance.arena_handler.elapsed_ticks;
							it.damage_count    += e.getFinalDamage();
							
							add_new_damager = false;
							break;
						}
					}
					
					// @NOTE: Shield nerf.
					@SuppressWarnings("deprecation")
					double blocking_damage = e.getDamage(DamageModifier.BLOCKING);
					if(blocking_damage != 0) {
						inflicted_damage = Math.abs(blocking_damage / 3);
						e.setDamage(inflicted_damage);
						e.setDamage(DamageModifier.BLOCKING, 0);
					}
					// Bukkit.broadcastMessage(e.getFinalDamage() + " - " + blocking_damage + " - " + inflicted_damage);
					
					if(add_new_damager) {
						boolean replace_damager = true;
						
						for(damager_log_info it : victim_data.assist_array) {
							if(it.player_id == null) {
								it.player_id        = damager.getUniqueId();
								it.damage_count     = inflicted_damage;
								it.last_damage_time = main_ffa.instance.arena_handler.elapsed_ticks;
								
								replace_damager = false;
								break;
							}
						}
						
						if(replace_damager) {
							int  replace_index = 0;
							long replace_last_damage_time = victim_data.assist_array[0].last_damage_time;
							
							for(int i = 1; i < victim_data.assist_array.length; i++) {
								damager_log_info it = victim_data.assist_array[i];
								
								if(replace_last_damage_time < it.last_damage_time) {
									replace_last_damage_time = it.last_damage_time;
									replace_index = i;
								}
							}
							
							damager_log_info replace = victim_data.assist_array[replace_index];
							replace.player_id        = damager.getUniqueId();
							replace.last_damage_time = main_ffa.instance.arena_handler.elapsed_ticks;
							replace.damage_count     = inflicted_damage;
						}
					}

					for(int i = 0; i < victim_data.assist_array.length-1; i++) {
						damager_log_info it 	 = victim_data.assist_array[i];
						damager_log_info next_it = victim_data.assist_array[i+1];
						
						if(it.player_id != null && next_it != null) {
							if(it.last_damage_time < next_it.last_damage_time) {
								damager_log_info aux = new damager_log_info();
								
								aux.player_id = it.player_id;
								aux.damage_count = it.damage_count;
								aux.last_damage_time = it.last_damage_time;
								
								victim_data.assist_array[i] = next_it;
								victim_data.assist_array[i+1] = aux;
							}
						}
					}
					
				}
				
				if(player_data.player_should_be_death(player, inflicted_damage)) {
					e.setCancelled(true);

			        // @NOTE(Liman1): advancement kill handlers...
					if(damage_deal_by != null && damager != null) {
			        	player_data damager_data = main_ffa.instance.cache.get(damager.getUniqueId());
				        if(damage_deal_by == EntityType.PLAYER) {
			        		ItemStack damager_weapon = damager.getEquipment().getItemInMainHand();
							
				        	if(damager_data.final_kit_type.equals(arena_kit_type.GREEN_KIT)) main_ffa.instance.advancement_handler.handle_green_kit_sword_kill_advancement(damager, damager_data, damager_weapon);
				        } else if(damage_deal_by == EntityType.ARROW) {
				        	if(damager_data.final_kit_type.equals(arena_kit_type.GREEN_KIT)) main_ffa.instance.advancement_handler.handle_green_kit_far_kill_advancement(damager, attack_distance);
				        } else if(damage_deal_by == EntityType.SPLASH_POTION) {
							if(damager_data.final_kit_type.equals(arena_kit_type.PURPLE_KIT)) main_ffa.instance.advancement_handler.handle_purple_kit_potion_kill_advancement(damager, attack_distance);
				        }
					}
			        
					player_data.handle_player_death(player, cause, damager, attack_distance, false);
				}
			}
		}
	}

	//
	// @NOTE: Arena death on fall and kit selection on move handlers.
	//
	
	@EventHandler
	public void PlayerMoveEvent(PlayerMoveEvent e) {
		Player player = e.getPlayer();
		
		if(player.getGameMode().equals(GameMode.SURVIVAL) && !player.isFlying() && player.getLocation().getY() < 0.0) {
			player_data data = main_ffa.instance.cache.get(player.getUniqueId()); // @NOTE: Temporary
			
			if(data.stats.current_stats.playing) {
				if(!player.isInvulnerable()) {
					if(!player.hasPotionEffect(PotionEffectType.SLOW_FALLING)) {
						player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 20 * 10, 0));
					}
					player_data.handle_player_death(player, player.getName(), null, 0, true);
				}
			} else {
				player.setFallDistance(0);
				player.teleport(main_ffa.instance.arena_handler.player_join_location);
			}
		}
		
		for(int i = 0; i < main_ffa.instance.arena_handler.arena_kit_array.length; i++) {
			arena_kit_type type = arena_kit_type.values()[i];
			arena_kit kit = main_ffa.instance.arena_handler.arena_kit_array[i];

			if(kit.npc_entity != null) { // @NOTE(Liman1): Temporary if.
				double distance_to_npc = kit.npc_entity.getLocation().distance(player.getLocation());
				if(distance_to_npc < 2.5) {
					player_data data = main_ffa.instance.cache.get(player.getUniqueId()); // @NOTE: Temporary
					
					if(data != null) { // @NOTE(Liman1): Temporary if.
						if(type != data.kit_type) {
							data.kit_type = type;
							arena_kit.set_kit_to_player(player, data);
							break;
						}
					}
				}
			}
		}
	}
	
	//
	// @NOTE: Arena Gameplay handlers.
	//
	
	@EventHandler
	public void PlayerRiptideEvent(PlayerRiptideEvent e) {
		Player player    = e.getPlayer();
		player_data data = main_ffa.instance.cache.get(player.getUniqueId()); 
		
		if(data.final_kit_type.equals(arena_kit_type.AQUA_KIT)) {
			player.setCooldown(Material.TRIDENT, 5 * 20);
		}
	}
	
	@EventHandler
	public void BlockBreakEvent(BlockBreakEvent e) {
		if(e.getBlock().getType().equals(Material.DECORATED_POT)) {
			e.setCancelled(true);
			if(e.getPlayer().isInvulnerable()) {
				return;
			}
			
			DecoratedPot block_pot = (DecoratedPot) e.getBlock().getState();
			e.getBlock().setType(Material.AIR);
			
			Material shard = block_pot.getShards().get(0);
			Location fixed_location = e.getBlock().getLocation().add(0.5, 0.25, 0.5);
			player_data.drop_jar_items(shard, fixed_location);
		}
	}
	
	@EventHandler
	public void ProjectileHitEvent(ProjectileHitEvent e) {
		if(e.getEntity().getShooter() != null && e.getEntity().getShooter() instanceof Player && e.getHitBlock() != null) {
			
			if(e.getHitBlock().getType().equals(Material.DECORATED_POT)) {
				Block hit_block = e.getHitBlock();
				DecoratedPot block_pot = (DecoratedPot) hit_block.getState();

				Material shard = block_pot.getShards().get(0);
				Location fixed_location = hit_block.getLocation().add(0.5, 0.25, 0.5);
				
				if(shard == Material.BURN_POTTERY_SHERD) {
					hit_block.getWorld().createExplosion(fixed_location.getX(), fixed_location.getY(), fixed_location.getZ(), 1.25f, false, false);
					hit_block.getWorld().spawnParticle(Particle.LAVA, fixed_location.getX(), fixed_location.getY(), fixed_location.getZ(), 50, 0.2, 1, 0.2, 0.1);
					hit_block.getWorld().spawnParticle(Particle.CAMPFIRE_SIGNAL_SMOKE, fixed_location.getX(), fixed_location.getY(), fixed_location.getZ(), 5, 1, 0.1, 1, 0);
				} else {
					player_data.drop_jar_items(shard, fixed_location);
				}
				
				hit_block.getWorld().playSound(fixed_location, Sound.BLOCK_DECORATED_POT_BREAK, 1.0f, 1.0f);
				hit_block.setType(Material.AIR);
				hit_block.getWorld().spawnParticle(Particle.BLOCK_CRACK, fixed_location, 75, 0.25, 0.5, 0.25, Material.DECORATED_POT.createBlockData());
				e.getEntity().remove();
				return;
			}
			
			if(e.getEntity().getCustomName() != null && !e.getEntity().getCustomName().isEmpty()) {
				return;
			}
			
			Player player = (Player) e.getEntity().getShooter();
			player_data data = main_ffa.instance.cache.get(player.getUniqueId()); 
			
			if(data.final_kit_type.equals(arena_kit_type.YELLOW_KIT) && e.getEntity() instanceof Arrow) {
				Location loc = e.getEntity().getLocation();
				Vector   dir = e.getEntity().getVelocity();
				float  speed = (float) dir.length() * 0.5f;
				
				Vector plane = e.getHitBlockFace().getDirection();
				double dot   = dir.dot(plane);
	
				dir.setX(dir.getX() - 2 * dot * plane.getX());
				dir.setY(dir.getY() - 2 * dot * plane.getY());
				dir.setZ(dir.getZ() - 2 * dot * plane.getZ());

				Arrow new_arrow = e.getEntity().getWorld().spawnArrow(loc, dir, speed, 0);
				Arrow current_arrow = (Arrow) e.getEntity();
				if(current_arrow.getBasePotionData() != null && !current_arrow.getBasePotionData().getType().equals(PotionType.UNCRAFTABLE)) {
					new_arrow.setBasePotionData(current_arrow.getBasePotionData());
				}
				e.getEntity().remove();
				
				new_arrow.setCritical(true);
				new_arrow.setTicksLived(1200 - (10 * 20));
				new_arrow.setShooter(player);
				new_arrow.setCustomName(player.getName());
			}
		}
	}

	@EventHandler
	public void PlayerTeleportEvent(PlayerTeleportEvent e) {
		if (e.getCause().equals(PlayerTeleportEvent.TeleportCause.CHORUS_FRUIT)) {
			Player player = (Player) e.getPlayer();
			player_data data = main_ffa.instance.cache.get(player.getUniqueId()); 
			
			if(data.stats.current_stats.playing && main_ffa.instance.arena_handler.player_join_location.distance(player.getLocation()) > 50.0) { // @NOTE(Liman1): temporary. We ignore this if the player is close the lobby. 
        		int random_index = main_ffa.instance.rand.nextInt(main_ffa.instance.arena_handler.player_respawn_location_list.size());
    			Location tp_to = main_ffa.instance.arena_handler.player_respawn_location_list.get(random_index).location;
    			
    			player.playSound(tp_to, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
    			player.spawnParticle(Particle.PORTAL, tp_to, 25, 1, 1, 1);
    			player.setFallDistance(0);
        		e.setTo(tp_to);
        	}
        }
	}
	
	@EventHandler
	public void PlayerPortalEvent(PlayerPortalEvent e) {
        if (e.getCause().equals(PlayerTeleportEvent.TeleportCause.END_PORTAL)) {
			int random_index = main_ffa.instance.rand.nextInt(main_ffa.instance.arena_handler.player_respawn_location_list.size());
			Location tp_to = main_ffa.instance.arena_handler.player_respawn_location_list.get(random_index).location;
			
			e.getPlayer().setFallDistance(0);
    		e.setTo(tp_to);
        }
	}
	
	@EventHandler
	public void EntityPotionEffectEvent(EntityPotionEffectEvent e) {
		if(e.getCause().equals(EntityPotionEffectEvent.Cause.TOTEM) && e.getEntity() instanceof Player) {
			Player player = (Player) e.getEntity();
			player_data data = main_ffa.instance.cache.get(player.getUniqueId()); 
			
			boolean ignore_totem = data.final_kit_type.equals(arena_kit_type.AQUA_KIT);
			
			/* @NOTE: INCOMPLETE INCOMPLETE INCOMPLETE INCOMPLETE INCOMPLETE
			if(player.getInventory().getItemInMainHand().getType().equals(Material.TOTEM_OF_UNDYING)) {
				ItemStack item = player.getInventory().getItemInMainHand();
				ignore_totem = (item.getEnchantments().containsKey(Enchantment.VANISHING_CURSE));
			}
			if(player.getInventory().getItemInOffHand().getType().equals(Material.TOTEM_OF_UNDYING)) {
				ItemStack item = player.getInventory().getItemInOffHand();
				ignore_totem = (item.getEnchantments().containsKey(Enchantment.VANISHING_CURSE));
			}
			*/
			
			if(ignore_totem) {
				e.setCancelled(true);
			}
		}
	}

	@EventHandler
	public void PlayerItemConsumeEvent(PlayerItemConsumeEvent e) {
		ItemStack item = e.getItem();
		
		if(e.getItem() != null) {
			Player player = (Player) e.getPlayer();

			boolean ignore_food = true;
			for(int i = 0; i < main_ffa.instance.arena_handler.arena_kit_array.length - 1; i++) {
				arena_kit kit = main_ffa.instance.arena_handler.arena_kit_array[i];
			
				if(kit.food_item.getType().equals(item.getType())) {
					ignore_food = false;
					break;
				}
			}

			if(ignore_food == true) {
				player_data data = main_ffa.instance.cache.get(player.getUniqueId()); 
				
				if(data.final_kit_type.equals(arena_kit_type.GRAY_KIT)) {
					if(item.getType().equals(Material.ENCHANTED_GOLDEN_APPLE)) {
						main_ffa.instance.advancement_handler.handle_gray_gapple_advancement(player);
					} else if(item.getType().equals(Material.GOLDEN_APPLE)) {
						if(!player_data.player_contains_item(player, Material.SHIELD)) {
							ignore_food = false;
							player.setCooldown(Material.GOLDEN_APPLE, 3 * 20);
						}
					}
				}
			}
			
			if(ignore_food == false) {
				int slot_index = player.getInventory().first(item);
				
				// @NOTE(Liman1): A solution...
	            Bukkit.getServer().getScheduler().runTaskLater(main_ffa.instance, new Runnable() {
	                public void run() {
	        			item.setAmount(1);
	        			if(slot_index != -1) {
	        				player.getInventory().setItem(slot_index, item);
	        			} else {
	        				player.getEquipment().setItemInOffHand(item);
	        			}
	                }
	            }, 1L);
	            
			}
		}
	}
	
	@EventHandler
	public void EntityPickupItemEvent(EntityPickupItemEvent e) {
		if(e.getEntity() instanceof Player) {
			Player player = (Player) e.getEntity();
			if(player.isInvisible()) {
				e.setCancelled(true);
			} else {
				player_data data = main_ffa.instance.cache.get(player.getUniqueId()); 

				if(e.getItem().getItemStack().getType().equals(Material.DIAMOND)) {
					if (event_listener.doublePointsByPlayerName.contains(player.getUniqueId())){
						Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "points give " + data.name + " " + 2);
					} else {
						Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "points give " + data.name + " " + 1);
					}

					// @NOTE(Liman1): replace for variable.
					player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
					
					e.getItem().remove();
					e.setCancelled(true);
				}
				else if(data.final_kit_type.equals(arena_kit_type.YELLOW_KIT) && e.getItem().getItemStack().getType().equals(Material.RABBIT_FOOT)) {
					player_data.handle_hunter_bonus(player, data, e.getItem().getItemStack().getAmount());
					
					e.getItem().remove();
					e.setCancelled(true);
				} else if(data.final_kit_type.equals(arena_kit_type.YELLOW_KIT) && e.getItem().getItemStack().getType().equals(Material.FEATHER)) {
					player.getInventory().addItem(new ItemStack(Material.ARROW, main_ffa.instance.rand.nextInt(16)+8));
					
					e.getItem().remove();
					e.setCancelled(true);
				}
			}
		}
	}

	static final int REGEN_AIR_BY_SPLASH_VALUE        	  = 1000;
	static final double REGEN_GOLD_HEARTS_BY_SPLASH_VALUE = 6.0;
	
	@EventHandler
	public void PotionSplashEvent(PotionSplashEvent e) {
		if(e.getPotion() != null && !e.getPotion().getEffects().isEmpty()) {
			boolean ignore_potion = true;
			
			for(PotionEffect effect : e.getPotion().getEffects()) {
				if(effect.getType().equals(PotionEffectType.WATER_BREATHING)) {
					ignore_potion = false;
					break;
				}
			}
			
			if(ignore_potion == false) {
				for(LivingEntity entity : e.getAffectedEntities()) {
					if(entity instanceof Player) {
						Player player = (Player) entity;
						player_data data = main_ffa.instance.cache.get(player.getUniqueId()); 
						
						if(data.final_kit_type.equals(arena_kit_type.AQUA_KIT)) {
							double potion_intensity = e.getIntensity(player);
							int new_amount = (int) (player.getMaximumAir() * potion_intensity);
							
							if(player.getRemainingAir() < new_amount) {
								player.setRemainingAir(REGEN_AIR_BY_SPLASH_VALUE + new_amount);
							}

							player.setAbsorptionAmount(player.getAbsorptionAmount() + REGEN_GOLD_HEARTS_BY_SPLASH_VALUE * potion_intensity);
							if(player.getAbsorptionAmount() > 20.0) {
								player.setAbsorptionAmount(20.0);
							}
						}
					}
				}
			}
		}
	}
	
	@EventHandler
	public void EntityAirChangeEvent(EntityAirChangeEvent e) {
		if(e.getEntity() instanceof Player) {
			Player player = (Player) e.getEntity();
			
			if(player.getGameMode().equals(GameMode.SURVIVAL) && player.isInvisible() == false && player.isInvulnerable() == false) {
				if(e.getAmount() > REGEN_AIR_BY_SPLASH_VALUE) {
					int new_amount = e.getAmount() - REGEN_AIR_BY_SPLASH_VALUE;
					e.setAmount(new_amount);
				} else if(player.isInWater() == false) {
					player_data data = main_ffa.instance.cache.get(player.getUniqueId()); 
					
					if(data.final_kit_type.equals(arena_kit_type.AQUA_KIT)) {
						boolean do_increment = (player.getRemainingAir() < e.getAmount());
						
						if(e.getAmount() <= -20 && do_increment == false) {
							Location loc = player.getEyeLocation();
							
		                    float f0 = main_ffa.instance.rand.nextFloat() - main_ffa.instance.rand.nextFloat();
		                    float f1 = main_ffa.instance.rand.nextFloat() - main_ffa.instance.rand.nextFloat();
		                    float f2 = main_ffa.instance.rand.nextFloat() - main_ffa.instance.rand.nextFloat();
		                    
		                    player.getWorld().spawnParticle(Particle.WATER_BUBBLE, 
		                    		loc.getX() + (double) f0, 
		                    		loc.getY() + (double) f1, 
		                    		loc.getZ() + (double) f2,
		                    		10, 0.25, 0.25f, 0.25);
			                
		                    player.playSound(player, Sound.ENTITY_PLAYER_HURT_DROWN, 1.0f, 1.0f);
							player.damage(1.0);
							
							e.setAmount(0);
						} else if(player.getRemainingAir() > -20 && do_increment) {
							e.setCancelled(true);
						}
					}
				}
			}
			
		}
	}
	
	@EventHandler
	public void EntityDeathEvent(EntityDeathEvent e) {
		if(e.getEntity().getType().equals(EntityType.RABBIT)) {
			if(e.getEntity().getKiller() != null) {
				Player player = e.getEntity().getKiller();
				player_data data = main_ffa.instance.cache.get(player.getUniqueId()); 
				
				if(data.final_kit_type.equals(arena_kit_type.YELLOW_KIT)) {
					Item drop_bow_item = player.getLocation().getWorld().dropItem(e.getEntity().getLocation(), new ItemStack(Material.RABBIT_FOOT, 1));
					item_utils.set_item_owner(drop_bow_item, player, 10);
				}
			}
		} else if(e.getEntity().getType().equals(EntityType.CHICKEN)) {
			if(e.getEntity().getKiller() != null) {
				Player player = e.getEntity().getKiller();
				player_data data = main_ffa.instance.cache.get(player.getUniqueId()); 

				if(data.final_kit_type.equals(arena_kit_type.YELLOW_KIT)) {
					Item drop_bow_item = player.getLocation().getWorld().dropItem(e.getEntity().getLocation(), new ItemStack(Material.FEATHER, 1));
					item_utils.set_item_owner(drop_bow_item, player, 10);
				}
			}
		}
	}

	//
	// @NOTE(Liman1): Change player kit on interact. And OP editor handlers.
	//
	@EventHandler
	public void PlayerInteractAtEntityEvent(PlayerInteractAtEntityEvent e) {
		Player player = e.getPlayer();
		if(magic_stick.is_holding_magic_stick(player)) {
			// @NOTE(Liman1): Editor change npc direction.
			for(arena_kit kit : main_ffa.instance.arena_handler.arena_kit_array) {
				if(e.getRightClicked() != null && kit.npc_entity != null && e.getRightClicked().getUniqueId().toString().equals(kit.npc_entity.getUniqueId().toString())) {
					kit.location.setDirection(player.getLocation().toVector().subtract(kit.location.toVector()));
					kit.npc_entity.teleport(kit.location);
					break;
				}
			}
		} else {
			// @NOTE(Liman1): Set kit to player when interact to npcs
			for(int i = 0; i < main_ffa.instance.arena_handler.arena_kit_array.length; i++) {
				arena_kit_type type = arena_kit_type.values()[i];
				arena_kit kit = main_ffa.instance.arena_handler.arena_kit_array[i];
				
				if(e.getRightClicked() != null && kit.npc_entity != null && e.getRightClicked().getUniqueId().toString().equals(kit.npc_entity.getUniqueId().toString())) {
					player_data data = main_ffa.instance.cache.get(player.getUniqueId());
					if(data != null) { // @NOTE(Liman1): Temporary if.
						if(type != data.kit_type) {
							data.kit_type = type;
							arena_kit.set_kit_to_player(player, data);
							break;
						}
					}
				}
			}
		}
	}
	
	@EventHandler
	public void PlayerInteractEvent(PlayerInteractEvent e) {
		Player player = e.getPlayer();
		
		if(e.getClickedBlock() != null && e.getClickedBlock().getType().equals(Material.LECTERN)) {
			e.setCancelled(true);
			if(!main_ffa.changelog_item_list.isEmpty()) {
				player.openBook(main_ffa.changelog_item_list.get(0));
			}
		}
		
		if(magic_stick.is_holding_magic_stick(player)) {
			ItemStack item = player.getEquipment().getItemInMainHand();
			switch(e.getAction()) {
				case LEFT_CLICK_BLOCK: {
					Block block = e.getClickedBlock();
					Location fixed_location = block.getLocation().add(0, 1, 0);
					int x = fixed_location.getBlockX();
					int y = fixed_location.getBlockY();
					int z = fixed_location.getBlockZ();
					
					stick_mode stick_mode = magic_stick.get_stick_mode(item);
					switch (stick_mode) {
						case SET_JOIN_LOCATION: {
							main_ffa.instance.arena_handler.player_join_location = fixed_location;
							
							String message_content = ChatColor.GRAY + "Join Location on " + ChatColor.WHITE + "["+ x + ", " + y + ", " + z +"]" + ChatColor.DARK_GREEN + " set.";
							message_utils.send_hotbar_message(player, message_content);
						} break;
						case SET_NPC_STADISTICS_LOCATION: {
							fixed_location = player.getLocation();
							main_ffa.instance.arena_handler.NPC_stadistics_location = fixed_location;
							
							String message_content = ChatColor.GRAY + "NPC Stats Location on your position set.";
							message_utils.send_hotbar_message(player, message_content);
						} break;
						case SET_PLAYER_STADISTICS_LOCATION: {
							fixed_location = block.getLocation().add(0.5, 0, 0.5);
							main_ffa.instance.arena_handler.player_stadistics_location = fixed_location;
							
							String message_content = ChatColor.GRAY + "Stats Location on " + ChatColor.WHITE + "["+ x + ", " + y + ", " + z +"]" + ChatColor.DARK_GREEN + " set.";
							message_utils.send_hotbar_message(player, message_content);
						} break;
						case SET_ARENA_WINNER_LOCATION: {
							fixed_location = player.getLocation();
							main_ffa.instance.arena_handler.player_first_place_location = fixed_location;
							
							String message_content = ChatColor.GRAY + "Winner Location on your position set.";
							message_utils.send_hotbar_message(player, message_content);
						} break;
						case SET_ARENA_SECOND_LOCATION: {
							fixed_location = player.getLocation();
							main_ffa.instance.arena_handler.player_second_place_location = fixed_location;
							
							String message_content = ChatColor.GRAY + "Second Location on your position set.";
							message_utils.send_hotbar_message(player, message_content);
						} break;
						case SET_ARENA_THIRD_LOCATION: {
							fixed_location = player.getLocation();
							main_ffa.instance.arena_handler.player_third_place_location = fixed_location;
							
							String message_content = ChatColor.GRAY + "Third Location on your position set.";
							message_utils.send_hotbar_message(player, message_content);
						} break;
						case SET_ARENA_ALMOST_LOCATION: {
							fixed_location = player.getLocation();
							main_ffa.instance.arena_handler.player_almost_place_location = fixed_location;
							
							String message_content = ChatColor.GRAY + "Almost Location on your position set.";
							message_utils.send_hotbar_message(player, message_content);
						} break;
						case SET_ARENA_SCOREBOARD_LOCATION: {
							main_ffa.instance.arena_handler.end_game_scoreboard_location = fixed_location;
							
							String message_content = ChatColor.GRAY + "Scoreboard Location on your position set.";
							message_utils.send_hotbar_message(player, message_content);
						} break;
						case SET_ARENA_NO_WINNER_LOCATION: {
							main_ffa.instance.arena_handler.player_not_winner_place_location = fixed_location;
							
							String message_content = ChatColor.GRAY + "NoWinner Location on " + ChatColor.WHITE + "["+ x + ", " + y + ", " + z +"]" + ChatColor.DARK_GREEN + " set.";
							message_utils.send_hotbar_message(player, message_content);
						} break;
						case SET_RESPAWN_HILLS_REGION_LOCATION:
						case SET_RESPAWN_TOWER_REGION_LOCATION:
						case SET_RESPAWN_PLAINS_REGION_LOCATION:
						case SET_RESPAWN_CAVE_REGION_LOCATION: {
							// @NOTE(Liman1): Obtaining region_index for current stick_mode set.
							int region_index  = stick_mode.ordinal() - magic_stick.stick_mode.SET_RESPAWN_HILLS_REGION_LOCATION.ordinal();
							
							int region_array_index = -1;
							for(int i = 0; i < main_ffa.instance.arena_handler.player_respawn_location_list.size(); i++) {
								arena_respawn it = main_ffa.instance.arena_handler.player_respawn_location_list.get(i);
								if(it.location.equals(fixed_location)) {
									region_array_index = i;
									break;
								}
							}
							
							boolean already_exists = (region_array_index != -1); 
							boolean try_remove 	   = player.isSneaking();
							
							String message_content;
							if(already_exists) {
								if(try_remove) {
									main_ffa.instance.arena_handler.player_respawn_location_list.remove(region_array_index);
									message_content = ChatColor.GRAY + "Respawn Location on " + ChatColor.WHITE + "["+ x + ", " + y + ", " + z +"]" + ChatColor.RED + " unset.";
								} else {
									message_content = ChatColor.GRAY + "Respawn Location on " + ChatColor.WHITE + "["+ x + ", " + y + ", " + z +"]" + ChatColor.GRAY + " exists.";
								}
							} else {
								arena_respawn respawn = new arena_respawn();
								respawn.location      = fixed_location;
								respawn.region_type   = region_type.values()[region_index];
								
								main_ffa.instance.arena_handler.player_respawn_location_list.add(respawn);
								message_content = ChatColor.GRAY + "Respawn Location on " + ChatColor.WHITE + "["+ x + ", " + y + ", " + z +"]" + ChatColor.DARK_GREEN + " set.";
							}
							
							message_utils.send_hotbar_message(player, message_content);
						} break;
						case SET_LOOT_JAR_LOCATION: {
							fixed_location = block.getLocation();
							
							int loot_array_index = -1;
							for(int i = 0; i < main_ffa.instance.arena_handler.loot_pots_location_list.size(); i++) {
								Location it = main_ffa.instance.arena_handler.loot_pots_location_list.get(i);
								if(it.equals(fixed_location)) {
									loot_array_index = i;
									break;
								}
							}
							
							boolean already_exists = (loot_array_index != -1); 
							boolean try_remove 	   = player.isSneaking();
							
							String message_content;
							if(already_exists) {
								if(try_remove) {
									main_ffa.instance.arena_handler.player_respawn_location_list.remove(loot_array_index);
									message_content = ChatColor.GRAY + "Loot Jar Location on " + ChatColor.WHITE + "["+ x + ", " + y + ", " + z +"]" + ChatColor.RED + " unset.";
								} else {
									message_content = ChatColor.GRAY + "Loot Jar Location on " + ChatColor.WHITE + "["+ x + ", " + y + ", " + z +"]" + ChatColor.GRAY + " exists.";
								}
							} else {
								main_ffa.instance.arena_handler.loot_pots_location_list.add(fixed_location);
								message_content = ChatColor.GRAY + "Loot Jar Location on " + ChatColor.WHITE + "["+ x + ", " + y + ", " + z +"]" + ChatColor.DARK_GREEN + " set.";
							}
							
							message_utils.send_hotbar_message(player, message_content);
						} break;
						case SET_ARENA_TOP_BLUE_KIT_LOCATION: 
						case SET_ARENA_TOP_GREEN_KIT_LOCATION: 
						case SET_ARENA_TOP_GRAY_KIT_LOCATION: 
						case SET_ARENA_TOP_PURPLE_KIT_LOCATION: 
						case SET_ARENA_TOP_YELLOW_KIT_LOCATION: 
						case SET_ARENA_TOP_AQUA_KIT_LOCATION:
						case SET_ARENA_TOP_RANDOM_KIT_LOCATION: {
							fixed_location = player.getLocation();

							// @NOTE(Liman1): Obtaining kit_index for current stick_mode set.
							int kit_index  = stick_mode.ordinal() - magic_stick.stick_mode.SET_ARENA_TOP_BLUE_KIT_LOCATION.ordinal();
							
							arena_kit kit = main_ffa.instance.arena_handler.arena_kit_array[kit_index];
							kit.top_location  = fixed_location; 
							
							if(kit.npc_top_entity == null || kit.npc_top_entity.isDead()) kit.spawn_npc_entity(arena_kit_type.values()[kit_index]);
							else kit.npc_top_entity.teleport(fixed_location);
							
							String message_content = ChatColor.GRAY + arena_kit.arena_kit_editor_name_table[kit_index] + " Location on your position set.";
							message_utils.send_hotbar_message(player, message_content);
						} break;
						case SET_BLUE_KIT_LOCATION: 
						case SET_GRAY_KIT_LOCATION: 
						case SET_GREEN_KIT_LOCATION: 
						case SET_PURPLE_KIT_LOCATION:
						case SET_YELLOW_KIT_LOCATION:
						case SET_AQUA_KIT_LOCATION:
						case SET_RANDOM_KIT_LOCATION: {
							fixed_location = fixed_location.add(0.5, 0, 0.5);
							
							// @NOTE(Liman1): Obtaining kit_index for current stick_mode set.
							int kit_index  = stick_mode.ordinal() - magic_stick.stick_mode.SET_BLUE_KIT_LOCATION.ordinal();
							
							arena_kit kit = main_ffa.instance.arena_handler.arena_kit_array[kit_index];
							kit.location  = fixed_location; 
							
							if(kit.npc_entity == null || kit.npc_entity.isDead()) kit.spawn_npc_entity(arena_kit_type.values()[kit_index]);
							else kit.npc_entity.teleport(fixed_location);
							
							String message_content = ChatColor.GRAY + arena_kit.arena_kit_editor_name_table[kit_index] + " Location on " + ChatColor.WHITE + "["+ x + ", " + y + ", " + z +"]" + ChatColor.DARK_GREEN + " set.";
							message_utils.send_hotbar_message(player, message_content);
						} break;
						case SET_HILLS_REGION_LOCATION:
						case SET_TOWER_REGION_LOCATION:
						case SET_PLAINS_REGION_LOCATION:
						case SET_CAVE_REGION_LOCATION: {
							fixed_location   = fixed_location.add(0.5, 0, 0.5);

							// @NOTE(Liman1): Obtaining region_index for current stick_mode set.
							int region_index = stick_mode.ordinal() - magic_stick.stick_mode.SET_HILLS_REGION_LOCATION.ordinal();
							
							arena_region region = main_ffa.instance.arena_handler.arena_region_array[region_index];
							region.name 	= arena_region.arena_region_name_table[region_index];
							region.type 	= region_type.values()[region_index];
							region.location = fixed_location;
							
							String message_content = ChatColor.GRAY + arena_region.arena_region_editor_name_table[region_index] + "Location on " + ChatColor.WHITE 
									+ "["+ x + ", " + y + ", " + z +"]" + ChatColor.DARK_GREEN + " set.";
							message_utils.send_hotbar_message(player, message_content);
						} break;
					case SET_ARENA_TOP_FIRST_LOCATION:{
						fixed_location = player.getLocation();
						main_ffa.instance.arena_handler.arena_top_first_location = fixed_location;
						
						String message_content = ChatColor.GRAY + "Top first Location on your position set.";
						message_utils.send_hotbar_message(player, message_content);
					} break;
					case SET_ARENA_TOP_SECOND_LOCATION: {
						fixed_location = player.getLocation();
						main_ffa.instance.arena_handler.arena_top_second_location = fixed_location;
						
						String message_content = ChatColor.GRAY + "Top second Location on your position set.";
						message_utils.send_hotbar_message(player, message_content);
					} break; 
					case SET_ARENA_TOP_THIRD_LOCATION: {
						fixed_location = player.getLocation();
						main_ffa.instance.arena_handler.arena_top_third_location = fixed_location;
						
						String message_content = ChatColor.GRAY + "Top third Location on your position set.";
						message_utils.send_hotbar_message(player, message_content);
					} break;
					case SET_ARENA_TOP_ALMOST_LOCATION: {
						fixed_location = player.getLocation();
						main_ffa.instance.arena_handler.arena_top_almost_location = fixed_location;
						
						String message_content = ChatColor.GRAY + "Top almost Location on your position set.";
						message_utils.send_hotbar_message(player, message_content);
					} break;
				}
			} break;
				case LEFT_CLICK_AIR: 
				case RIGHT_CLICK_AIR:
				case RIGHT_CLICK_BLOCK: {
					if(player.isSneaking()) {
						int value = (e.getAction().equals(Action.LEFT_CLICK_AIR)) ? -1 : 1;
						final int stick_mode_values_count = stick_mode.values().length;
						
						magic_stick.update_stick_mode(item, value);
						int mode_index = magic_stick.get_stick_mode(item).ordinal();
						int next_index = (mode_index + 1) % stick_mode_values_count;
						int prev_index = (mode_index - 1) % stick_mode_values_count;
						
						if(prev_index < 0) prev_index = stick_mode_values_count - 1;
						if(next_index >= stick_mode.values().length) next_index = stick_mode_values_count - 1;
						
						message_utils.send_hotbar_message(player, 
								ChatColor.GRAY + "§o" + magic_stick.stick_mode_name_table[prev_index] + 
								" • " + magic_stick.stick_mode_color_table[mode_index] + magic_stick.stick_mode_name_table[mode_index] + " • " +
								ChatColor.GRAY + "§o" + magic_stick.stick_mode_name_table[next_index]);
					}
				} break;
			case PHYSICAL:
				break;
			default:
				break;
			}
			
			e.setCancelled(true);
		} else {
			if(player.isInvulnerable()) {
				player_data data = main_ffa.instance.cache.get(player.getUniqueId());
				
				if(data.change_kit_active && data.change_kit_player_direction != null) {
					Vector view_rotation = player.getLocation().getDirection().normalize();
					view_rotation.setY(0.0f);
					view_rotation.multiply(1.25);

					int item_display_count = 4; // ARENA_KIT_COUNT main_ffa.instance.arena_handler.arena_kit_array.length - 1;
					double rotation_step   = 160.0 / ((double) item_display_count);
					
					Vector item_rotation = new Vector(data.change_kit_player_direction.getX(), data.change_kit_player_direction.getY(), data.change_kit_player_direction.getZ());
					item_rotation.rotateAroundY(Math.toRadians(rotation_step * ((double) item_display_count / 2.0) * -1.0));
					
					for(int i = 0; i < item_display_count; i++) {
						if(view_rotation.isInSphere(item_rotation, 0.5)) {
							player_data.close_client_menu(player, data);
							
							data.kit_type = arena_kit_type.values()[i];
							arena_kit.set_kit_to_player(player, data);
							
							break;
						}
						
						item_rotation.rotateAroundY(Math.toRadians(rotation_step));
					}
				}
			}
		}
	}
	
}
