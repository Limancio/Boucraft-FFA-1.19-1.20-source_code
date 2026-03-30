package utils;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import core.arena_kit;
import core.arena_region.region_type;
import core.arena_respawn;

public class server_utils {

	public static float get_angle(float x1, float y1, float x2, float y2) {
	    float angle = (float) Math.toDegrees(Math.atan2(y2 - y1, x2 - x1));

	    if(angle < 0){
	        angle += 360;
	    }

	    return angle;
	}
	
	public static String location_to_string(Location loc) {
		return(loc.getWorld().getUID().toString() + ";"  + loc.getX() + ";" + loc.getY() + ";" + loc.getZ() +  ";" + loc.getYaw() +  ";" + loc.getPitch());
	}
	
	public static Location location_from_string(String data) {
		String[] split_data = data.split(";");
		UUID uid = UUID.fromString(split_data[0]);
		float x = Float.parseFloat(split_data[1]);
		float y = Float.parseFloat(split_data[2]);
		float z = Float.parseFloat(split_data[3]);
		float yaw   = Float.parseFloat(split_data[4]);
		float pitch = Float.parseFloat(split_data[5]);
		
		Location location = new Location(Bukkit.getWorld(uid), x, y, z, yaw, pitch);
		
		return(location);
	}
	
	public static void send_player_to_server(JavaPlugin plugin, Player player, String server_address) {
		ByteArrayOutputStream b = new ByteArrayOutputStream();
		DataOutputStream out = new DataOutputStream(b);
		
		try {
			out.writeUTF("Connect");
			out.writeUTF(server_address);

			player.sendPluginMessage(plugin, "BungeeCord", b.toByteArray());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static String respawn_to_string(arena_respawn respawn) {
		Location loc = respawn.location;
		return(loc.getWorld().getUID().toString() + ";"  + loc.getX() + ";" + loc.getY() + ";" + loc.getZ() +  ";" + loc.getYaw() +  ";" + loc.getPitch() + ";" + respawn.region_type.ordinal());
	}

	public static arena_respawn respawn_from_string(String data) {
		arena_respawn respawn = new arena_respawn();
		
		String[] split_data = data.split(";");
		UUID uid = UUID.fromString(split_data[0]);
		float x = Float.parseFloat(split_data[1]);
		float y = Float.parseFloat(split_data[2]);
		float z = Float.parseFloat(split_data[3]);
		float yaw   = Float.parseFloat(split_data[4]);
		float pitch = Float.parseFloat(split_data[5]);
		int region_index = Integer.parseInt(split_data[6]);
		
		respawn.location = new Location(Bukkit.getWorld(uid), x, y, z, yaw, pitch);
		respawn.region_type = region_type.values()[region_index];
		
		return(respawn);
	}

	public static String kit_to_string(arena_kit kit) {
		String data = "";
		if(kit.location != null) {
			data += location_to_string(kit.location);
			
			if(kit.top_location != null) {
				data += ":";
				data += location_to_string(kit.top_location);
			}
			data += ":" + kit.type.ordinal();
		}
		return(data);
	}

	public static arena_kit kit_from_string(String data) {
		arena_kit kit = new arena_kit();
		
		String[] split_data = data.split(":");
		if(split_data.length > 0) {
			kit.location = location_from_string(split_data[0]);
			if(split_data.length > 1) {
				kit.top_location = location_from_string(split_data[1]);
			}
		}
		// Integer.parseInt(split_data[2]);
		
		return(kit);
	}
}
