package core;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import core.arena_kit.arena_kit_type;
import plugin.main_ffa;

public class advancement_handler {
	public Advancement root_advancement;
	
	public Advancement play_root_advancement;
	public Advancement kit_root_advancement;
	public Advancement streak_root_advancement;

	public Advancement play_again_advancement;
	public Advancement play_almost_on_top_advancement;
	public Advancement play_on_top_of_the_world_advancement;
	public Advancement play_end_on_top_advancement;
	
	public Advancement streak_lose_advancement;
	public Advancement streak_5_advancement;
	public Advancement streak_10_advancement;
	public Advancement streak_15_advancement;
	public Advancement streak_20_advancement;
	public Advancement streak_25_advancement;
	public Advancement streak_30_advancement;
	public Advancement streak_35_advancement;
	public Advancement streak_40_advancement;
	public Advancement streak_45_advancement;
	public Advancement streak_50_advancement;
	
	public Advancement kit_blue_advancement;
	public Advancement kit_blue_full_skin_advancement;
	public Advancement kit_blue_nopot_pvp_advancement;
	
	public Advancement kit_gray_advancement;
	public Advancement kit_gray_gapple_advancement;
	public Advancement kit_gray_no_shield_advancement;
	
	public Advancement kit_green_advancement;
	public Advancement kit_green_fire_arrow_advancement;
	public Advancement kit_green_far_kill_advancement;
	public Advancement kit_green_knife_kill_advancement;
	
	public Advancement kit_purple_advancement;
	public Advancement kit_purple_arrow_potion_advancement;
	public Advancement kit_purple_turtle_kill_advancement; // @NOTE(Liman1): Incomplete
	
	public Advancement kit_yellow_advancement;
	public Advancement kit_aqua_advancement;
	
	public advancement_handler(JavaPlugin plugin) {
		root_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/root"));
		
		play_root_advancement   = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/play_root"));
		kit_root_advancement    = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_root"));
		streak_root_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/streak_root"));
		
		play_again_advancement   			 = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/play_again"));
		play_almost_on_top_advancement   	 = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/play_almost_on_top"));
		play_end_on_top_advancement   		 = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/play_end_on_top"));
		play_on_top_of_the_world_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/play_on_top_of_the_world"));
		
		streak_lose_advancement  = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/streak_lose"));
		streak_5_advancement  = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/streak_5"));
		streak_10_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/streak_10"));
		streak_15_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/streak_15"));
		streak_20_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/streak_20"));
		streak_25_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/streak_25"));
		streak_30_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/streak_30"));
		streak_35_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/streak_35"));
		streak_40_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/streak_40"));
		streak_45_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/streak_45"));
		streak_50_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/streak_50"));
		
		kit_blue_advancement 		   = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_blue"));
		kit_blue_full_skin_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_blue_full_skin"));
		kit_blue_nopot_pvp_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_blue_nopot_pvp"));
		
		kit_gray_advancement 		   = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_gray"));
		kit_gray_gapple_advancement    = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_gray_gapple"));
		kit_gray_no_shield_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_gray_no_shield"));
		
		kit_green_advancement 			 = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_green"));
		kit_green_fire_arrow_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_green_fire_arrow"));
		kit_green_far_kill_advancement   = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_green_far_kill"));
		kit_green_knife_kill_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_green_knife_kill"));
		
		kit_purple_advancement 	 			= Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_purple"));
		kit_purple_arrow_potion_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_purple_arrow_potion"));
		kit_purple_turtle_kill_advancement  = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_purple_turtle_kill"));
		
		kit_yellow_advancement = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_yellow"));
		kit_aqua_advancement   = Bukkit.getAdvancement(new NamespacedKey(plugin, "ffa/kit_aqua"));
	}

	public void handle_play_again_advancement(Player player, player_data data) {
		AdvancementProgress progress = player.getAdvancementProgress(this.play_root_advancement);
		
		if(progress.isDone() && data.stats.global_arena_played_count >= 5) {
			AdvancementProgress play_again_advancement = player.getAdvancementProgress(this.play_again_advancement);
			play_again_advancement.awardCriteria("play_again_criteria");
		}
	}

	public void handle_play_almost_on_top_advancement(Player player) {
		AdvancementProgress progress = player.getAdvancementProgress(this.play_root_advancement);
		
		if(progress.isDone()) {
			AdvancementProgress play_again_advancement = player.getAdvancementProgress(this.play_almost_on_top_advancement);
			play_again_advancement.awardCriteria("almost_on_top_criteria");
		}
	}

	public void handle_play_end_on_top_advancement(Player player) {
		AdvancementProgress progress = player.getAdvancementProgress(this.play_root_advancement);
		
		if(progress.isDone()) {
			AdvancementProgress play_again_advancement = player.getAdvancementProgress(this.play_end_on_top_advancement);
			play_again_advancement.awardCriteria("end_on_top_criteria");
		}
	}

	public void handle_play_on_top_of_the_world_advancement(Player player) {
		AdvancementProgress progress = player.getAdvancementProgress(this.play_root_advancement);
		
		if(progress.isDone()) {
			AdvancementProgress play_again_advancement = player.getAdvancementProgress(this.play_on_top_of_the_world_advancement);
			play_again_advancement.awardCriteria("winner_winner_chicken_dinner_criteria");
		}
	}

	public void handle_blue_kit_kill_advancement(Player player, player_data data) {
		AdvancementProgress progress = player.getAdvancementProgress(this.kit_blue_advancement);
		
		if(!progress.isDone() && data.stats.blue_kit_stats.kill_count == 10) {
			progress.awardCriteria("blue_kit_criteria");
		}
		
		if(progress.isDone()) {
			AdvancementProgress nopot_pvp_progress = player.getAdvancementProgress(this.kit_blue_nopot_pvp_advancement);
			
			if(nopot_pvp_progress.isDone() == false) {
				// @NOTE(Liman1): If you heal yourself and later you earn a Potion you will obtain the advancement anyway.
				if(data.stats.current_stats.kill_streak == 3) {
					int potion_count = 0;
					for(int i = 0; i < player.getInventory().getContents().length; i++) {
						ItemStack it = player.getInventory().getContents()[i];
						
						if(it != null && it.getType().equals(Material.SPLASH_POTION)) {
							potion_count += 1;
						}
					}
					
					if(player.getEquipment().getItemInMainHand() != null && player.getEquipment().getItemInMainHand().getType().equals(Material.SPLASH_POTION)) {
						potion_count += 1;
					}
					if(player.getEquipment().getItemInOffHand() != null && player.getEquipment().getItemInOffHand().getType().equals(Material.SPLASH_POTION)) {
						potion_count += 1;
					}
					
					if(potion_count >= 2) {
						nopot_pvp_progress.awardCriteria("blue_kit_criteria");
					}
				}
			}

			AdvancementProgress full_skin_pvp_progress = player.getAdvancementProgress(this.kit_blue_full_skin_advancement);
			if(full_skin_pvp_progress.isDone() == false) {
				if(player.isInvulnerable() == false  && player.isInvisible() == false// @NOTE(Liman1): if is invulnerable is dead.
						&& player.getEquipment().getHelmet() == null 
						&& player.getEquipment().getChestplate() == null
						&& player.getEquipment().getLeggings() == null
						&& player.getEquipment().getBoots() == null) {
					full_skin_pvp_progress.awardCriteria("blue_kit_criteria");
				}
			}
		}
	}

	public void handle_gray_kit_kill_advancement(Player player, player_data data) {
		AdvancementProgress progress = player.getAdvancementProgress(this.kit_gray_advancement);
		
		if(!progress.isDone() && data.stats.gray_kit_stats.kill_count >= 10) {
			progress.awardCriteria("gray_kit_criteria");
		}
		
		if(progress.isDone()) {
			AdvancementProgress no_shield_progress = player.getAdvancementProgress(this.kit_gray_no_shield_advancement);
			
			if(no_shield_progress.isDone() == false) {
				if(data.stats.current_stats.advancement_no_shield_kills >= 3) {
					no_shield_progress.awardCriteria("gray_kit_criteria");
				}
			}
		}
	}

	public void handle_green_kit_kill_advancement(Player player, player_data data) {
		AdvancementProgress progress = player.getAdvancementProgress(this.kit_green_advancement);
		
		if(!progress.isDone() && data.stats.green_kit_stats.kill_count >= 10) {
			progress.awardCriteria("green_kit_criteria");
		}
	}

	public void handle_purple_kit_kill_advancement(Player player, player_data data) {
		AdvancementProgress progress = player.getAdvancementProgress(this.kit_purple_advancement);
		
		if(!progress.isDone() && data.stats.purple_kit_stats.kill_count >= 10) {
			progress.awardCriteria("purple_kit_criteria");
		}

		if(progress.isDone()) {
			AdvancementProgress turtle_kill_progress = player.getAdvancementProgress(this.kit_purple_turtle_kill_advancement);
			
			if(turtle_kill_progress.isDone() == false && data.stats.current_stats.advancement_turtle_kills >= 2) {
				turtle_kill_progress.awardCriteria("purple_kit_criteria");
			}
		}
	}

	public void handle_yellow_kit_kill_advancement(Player player, player_data data) {
		AdvancementProgress progress = player.getAdvancementProgress(this.kit_yellow_advancement);
		
		if(!progress.isDone() && data.stats.yellow_kit_stats.kill_count >= 10) {
			progress.awardCriteria("yellow_kit_criteria");
		}
	}

	public void handle_aqua_kit_kill_advancement(Player player, player_data data) {
		AdvancementProgress progress = player.getAdvancementProgress(this.kit_aqua_advancement);
		
		if(!progress.isDone() && data.stats.aqua_kit_stats.kill_count >= 10) {
			progress.awardCriteria("aqua_kit_criteria");
		}
	}
	
	public void handle_gray_gapple_advancement(Player player) {
		AdvancementProgress root_progress = player.getAdvancementProgress(this.kit_gray_advancement);
		
		if(root_progress.isDone()) {
			AdvancementProgress progress = player.getAdvancementProgress(this.kit_gray_gapple_advancement);
			
			if(!progress.isDone()) {
				progress.awardCriteria("gray_kit_criteria");
			}
		}
	}

	public void handle_green_kit_sword_kill_advancement(Player player, player_data data, ItemStack damager_weapon) {
		AdvancementProgress root_progress = player.getAdvancementProgress(this.kit_green_advancement);

		if(root_progress.isDone()) {
			AdvancementProgress progress = player.getAdvancementProgress(this.kit_green_knife_kill_advancement);
			Material kit_weapon_type = main_ffa.instance.arena_handler.arena_kit_array[arena_kit_type.GREEN_KIT.ordinal()].secondary_weapon.getType();
			
    		if(damager_weapon != null && damager_weapon.getType().equals(kit_weapon_type)) {
    			data.stats.current_stats.advancement_sword_kills += 1;
    		}
    		
			if(!progress.isDone() && data.stats.current_stats.advancement_sword_kills >= 5) {
				progress.awardCriteria("green_kit_criteria");
			}
		}
	}

	public void handle_green_fire_arrow_advancement(Player player, player_data data, int arrow_fire_ticks) {
		AdvancementProgress root_progress = player.getAdvancementProgress(this.kit_green_advancement);

		if(root_progress.isDone()) {
			AdvancementProgress progress = player.getAdvancementProgress(this.kit_green_fire_arrow_advancement);
			
        	if(!progress.isDone() && data.final_kit_type.equals(arena_kit_type.GREEN_KIT) && arrow_fire_ticks > 0) {
    			progress.awardCriteria("green_kit_criteria");
    		}
		}
	}

	public void handle_green_kit_far_kill_advancement(Player player, double kill_distance) {
		AdvancementProgress root_progress = player.getAdvancementProgress(this.kit_green_advancement);
		
		if(root_progress.isDone()) {
			AdvancementProgress progress = player.getAdvancementProgress(this.kit_green_far_kill_advancement);
			
			if(!progress.isDone() && kill_distance >= 45.0) {
				progress.awardCriteria("green_kit_criteria");
			}
		}
	}

	public void handle_purple_kit_potion_kill_advancement(Player player, double kill_distance) {
		AdvancementProgress progress = player.getAdvancementProgress(this.kit_purple_advancement);

		if(progress.isDone()) {
			AdvancementProgress potion_progress = player.getAdvancementProgress(this.kit_purple_arrow_potion_advancement);
			
			if(!potion_progress.isDone() && kill_distance >= 10.0) {
				potion_progress.awardCriteria("purple_kit_criteria");
			}
		}
	}

	public void handle_join_advancement(Player player) {
		AdvancementProgress advancement = player.getAdvancementProgress(this.root_advancement);
		
		if(!advancement.isDone()) {
			advancement.awardCriteria("first_join");
		}
	}

	public void handle_first_play_advancement(Player player) {
		AdvancementProgress advancement = player.getAdvancementProgress(this.play_root_advancement);
		
		if(!advancement.isDone()) {
			advancement.awardCriteria("first_play");
		}
	}

	public void handle_play_again_advancement(Player player, int play_count) {
		AdvancementProgress advancement = player.getAdvancementProgress(this.play_root_advancement);
		
		if(!advancement.isDone() && play_count >= 5) {
			advancement.awardCriteria("first_play");
		}
	}

	public void handle_first_kit_use_advancement(Player player, player_data data) {
		AdvancementProgress advancement = player.getAdvancementProgress(this.kit_root_advancement);
		
		if(!advancement.isDone()) {
			if((data.stats.current_stats.global_kit_type_used & arena_kit.arena_kit_flags[arena_kit_type.BLUE_KIT.ordinal()]) == arena_kit.arena_kit_flags[arena_kit_type.BLUE_KIT.ordinal()]
					&& (data.stats.current_stats.global_kit_type_used & arena_kit.arena_kit_flags[arena_kit_type.GRAY_KIT.ordinal()]) == arena_kit.arena_kit_flags[arena_kit_type.GRAY_KIT.ordinal()]
					&& (data.stats.current_stats.global_kit_type_used & arena_kit.arena_kit_flags[arena_kit_type.GREEN_KIT.ordinal()]) == arena_kit.arena_kit_flags[arena_kit_type.GREEN_KIT.ordinal()]
					&& (data.stats.current_stats.global_kit_type_used & arena_kit.arena_kit_flags[arena_kit_type.PURPLE_KIT.ordinal()]) == arena_kit.arena_kit_flags[arena_kit_type.PURPLE_KIT.ordinal()]) {
				advancement.awardCriteria("first_kit_use");
			}
		}
	}

	public void handle_streak_lose_advancement(Player player, int streak_lose_count) {
		AdvancementProgress advancement = player.getAdvancementProgress(this.streak_lose_advancement);
		
		if(!advancement.isDone() && streak_lose_count >= 15) {
			advancement.awardCriteria("streak_criteria");
		}
	}

	public void handle_streak_advancement(Player player, player_data data) {
		AdvancementProgress progress = player.getAdvancementProgress(this.streak_root_advancement);
		
		{
			if(!progress.isDone() && data.stats.current_stats.kill_streak >= 3) progress.awardCriteria("streak_criteria");
			
			if(progress.isDone()) progress = player.getAdvancementProgress(this.streak_5_advancement);
			else return;
		}

		{
			if(!progress.isDone() && data.stats.current_stats.kill_streak >= 5) progress.awardCriteria("streak_criteria");
			
			if(progress.isDone()) progress = player.getAdvancementProgress(this.streak_10_advancement);
			else return;
		}

		{
			if(!progress.isDone() && data.stats.current_stats.kill_streak >= 10) progress.awardCriteria("streak_criteria");
			
			if(progress.isDone()) progress = player.getAdvancementProgress(this.streak_15_advancement);
			else return;
		}

		{
			if(!progress.isDone() && data.stats.current_stats.kill_streak >= 15) progress.awardCriteria("streak_criteria");
			
			if(progress.isDone()) progress = player.getAdvancementProgress(this.streak_20_advancement);
			else return;
		}

		{
			if(!progress.isDone() && data.stats.current_stats.kill_streak >= 20) progress.awardCriteria("streak_criteria");
			
			if(progress.isDone()) progress = player.getAdvancementProgress(this.streak_25_advancement);
			else return;
		}
		
		{
			if(!progress.isDone() && data.stats.current_stats.kill_streak >= 25) progress.awardCriteria("streak_criteria");
			
			if(progress.isDone()) progress = player.getAdvancementProgress(this.streak_30_advancement);
			else return;
		}

		{
			if(!progress.isDone() && data.stats.current_stats.kill_streak >= 30) progress.awardCriteria("streak_criteria");
			
			if(progress.isDone()) progress = player.getAdvancementProgress(this.streak_35_advancement);
			else return;
		}

		{
			if(!progress.isDone() && data.stats.current_stats.kill_streak >= 35) progress.awardCriteria("streak_criteria");
			
			if(progress.isDone()) progress = player.getAdvancementProgress(this.streak_40_advancement);
			else return;
		}

		{
			if(!progress.isDone() && data.stats.current_stats.kill_streak >= 40) progress.awardCriteria("streak_criteria");
			
			if(progress.isDone()) progress = player.getAdvancementProgress(this.streak_45_advancement);
			else return;
		}

		{
			if(!progress.isDone() && data.stats.current_stats.kill_streak >= 45) progress.awardCriteria("streak_criteria");
			
			if(progress.isDone()) progress = player.getAdvancementProgress(this.streak_50_advancement);
			else return;
		}

		if(!progress.isDone() && data.stats.current_stats.kill_streak >= 50) {
			progress.awardCriteria("streak_criteria");
		}
	}
	
}
