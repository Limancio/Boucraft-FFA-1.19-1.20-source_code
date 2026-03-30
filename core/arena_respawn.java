package core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import core.arena_region.region_type;
import plugin.main_ffa;

public class arena_respawn {
	public Location location;
	public region_type region_type;
	
	public static void send_player_to_respawn(Player player, arena_respawn respawn, player_data data) {
		Location fixed_location = new Location(respawn.location.getWorld(), respawn.location.getX(), respawn.location.getY(), respawn.location.getZ(), player.getLocation().getYaw(), 0.0f);
		
		player.setFallDistance(0);
		player.teleport(fixed_location);

		if(data.stats.current_stats.playing == false) {
			data.stats.current_stats.playing = true;
		}

		data.death_respawn_timer = main_ffa.instance.arena_handler.elapsed_ticks;
		main_ffa.instance.advancement_handler.handle_first_play_advancement(player);
	}
	
	public static void send_player_to_respawn_by_type(Player player, ArrayList<arena_respawn> respawn_list, player_data data) {
		region_type type = data.first_spawn_region_type;
		
		List<arena_respawn> respawn_type_array = new ArrayList<arena_respawn>();
		double max_near_distance = 5.0;

		if(type.equals(arena_region.region_type.UNDEFINED_REGION) == false) {
			
		@SuppressWarnings("unchecked")
		ArrayList<arena_respawn> respawn_random_list = (ArrayList<arena_respawn>) respawn_list.clone();
		Collections.shuffle(respawn_random_list, main_ffa.instance.rand);
		
		for(arena_respawn it : respawn_random_list) {
			if(it.region_type.equals(type)) {
				boolean obstructed_location = false;
				
				for(Player p : Bukkit.getOnlinePlayers()) {
					if(it.location.distance(p.getLocation()) < max_near_distance) {
						obstructed_location = true;
						break;
					}
				}
				
				if(obstructed_location == false) {
					respawn_type_array.add(it);
				}
			}
		}
		
		}
		
		arena_respawn respawn;
		if(!respawn_type_array.isEmpty()) {
			int random_index = main_ffa.instance.rand.nextInt(respawn_type_array.size());
			respawn = respawn_type_array.get(random_index);
		} else {
			int random_index = main_ffa.instance.rand.nextInt(respawn_list.size());
			respawn = respawn_list.get(random_index);
		}
		
		send_player_to_respawn(player, respawn, data);
	}

	public static void send_player_to_respawn_by_closest_player(Player player, ArrayList<arena_respawn> respawn_list, player_data data) {
		List<arena_respawn> respawn_type_array = new ArrayList<arena_respawn>();

		double max_near_distance = 5.0;
		double max_far_distance  = 25.0;

		@SuppressWarnings("unchecked")
		ArrayList<arena_respawn> respawn_random_list = (ArrayList<arena_respawn>) respawn_list.clone();
		Collections.shuffle(respawn_random_list, main_ffa.instance.rand);
		
		for(arena_respawn it : respawn_random_list) {
			boolean ignore_location = false;
			
			for(Player p : Bukkit.getOnlinePlayers()) {
				if(p.isInvulnerable() == false) {
					if(it.location.distance(p.getLocation()) < max_near_distance || it.location.distance(p.getLocation()) > max_far_distance) {
						ignore_location = true;
						break;
					}
				}
			}
			
			if(ignore_location == false) {
				respawn_type_array.add(it);
			}
		}
		
		arena_respawn respawn;
		if(!respawn_type_array.isEmpty()) {
			int random_index = main_ffa.instance.rand.nextInt(respawn_type_array.size());
			respawn = respawn_type_array.get(random_index);
		} else {
			int random_index = main_ffa.instance.rand.nextInt(respawn_list.size());
			respawn = respawn_list.get(random_index);
		}
		
		send_player_to_respawn(player, respawn, data);
	}
}
