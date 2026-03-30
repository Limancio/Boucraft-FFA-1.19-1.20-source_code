package user_interface;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.ScoreboardManager;

public class global_interface {
	// @NOTE: Delete this file?
	
	public static final String PREFIX_BOSSBAR = ChatColor.GOLD + "Arena FFA";
	public BossBar display_bossbar;

	ScoreboardManager scoreboard_manager;
		
	public global_interface() {
		display_bossbar = Bukkit.createBossBar(PREFIX_BOSSBAR, BarColor.YELLOW, BarStyle.SEGMENTED_12);
		scoreboard_manager = Bukkit.getScoreboardManager();
	}
	
	public void show(Player player) {
		display_bossbar.addPlayer(player);
	}

	public void unshow(Player player) {
		display_bossbar.removePlayer(player);
		player.setScoreboard(scoreboard_manager.getNewScoreboard());
	}
}
