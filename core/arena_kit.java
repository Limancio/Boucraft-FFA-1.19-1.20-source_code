	package core;

import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.ArmorStand.LockType;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.util.EulerAngle;

import me.filoghost.holographicdisplays.api.hologram.Hologram;
import net.md_5.bungee.api.ChatColor;
import plugin.main_ffa;
import utils.item_utils;

public class arena_kit {
	public Location location;
	public Location top_location;
	
	public Hologram top_hologram;
	public arena_kit_type type;
	
	public String 	  npc_name;
	public ArmorStand npc_entity;
	public ArmorStand npc_top_entity;
	
	public static enum arena_kit_type {
		BLUE_KIT,
		GRAY_KIT,
		GREEN_KIT,
		PURPLE_KIT,
		AQUA_KIT,
		YELLOW_KIT,
		
		UNDEFINED_KIT,
	};

	// @NOTE(Liman1): Used in advancements.
	public static int arena_kit_flags[] = {
    	0x01,
    	0x02,
    	0x04,
    	0x08,
    	0x10,
    	0x20,
    	
    	0x40,
    };

	public static String arena_kit_editor_name_table[] = {
    	"Sword Kit",
    	"Shield Kit",
    	"Bow Kit",
    	"Potion Kit",
    	"Trident Kit",
    	"Crossbow Kit",
    	
    	"Random Kit",
    };

	public static String arena_kit_name_table[] = {
		ChatColor.BLUE 		  + "♠",
		ChatColor.GRAY 		  + "₪",
		ChatColor.GREEN 	  + "↑",
		ChatColor.DARK_PURPLE + "★",
		ChatColor.AQUA 		  + "Ξ",
		ChatColor.YELLOW 	  + "☄",

		ChatColor.RESET + "∞", 
    };

	public static String arena_kit_selector_table[] = {
		arena_kit_name_table[0] + " Kit Espada",
		arena_kit_name_table[1] + " Kit Escudo",
		arena_kit_name_table[2] + " Kit Flecha",
		arena_kit_name_table[3] + " Kit Alquimía",
		arena_kit_name_table[4] + " Kit Tortuga",
		arena_kit_name_table[5] + " Kit Cazador",

		arena_kit_name_table[6] + " Kit Aleatorio", 
    };

	public static ChatColor arena_kit_name_color_table[] = {
		ChatColor.BLUE,
		ChatColor.GRAY,
		ChatColor.GREEN,
		ChatColor.DARK_PURPLE,
		ChatColor.AQUA,
		ChatColor.YELLOW,

		ChatColor.WHITE,
    };

	// @NOTE(Liman1): Used in Particles
	public static Color arena_kit_color_table[] = {
		Color.BLUE,
		Color.GRAY,
		Color.GREEN,
		Color.PURPLE,
		Color.AQUA,
		Color.YELLOW,

		Color.WHITE,
    };
    
	public static Sound sound_equipment_table[] = {
		Sound.ITEM_ARMOR_EQUIP_DIAMOND, 
		Sound.ITEM_ARMOR_EQUIP_IRON, 
		Sound.ITEM_ARMOR_EQUIP_LEATHER,
		Sound.ITEM_ARMOR_EQUIP_CHAIN, 
		Sound.ITEM_ARMOR_EQUIP_TURTLE,
		Sound.ITEM_CROSSBOW_LOADING_MIDDLE, 
		
		Sound.ITEM_ARMOR_EQUIP_GENERIC, 
    };

	public ItemStack editor_kit_icon;
	public ItemStack npc_main_hand;
	public ItemStack npc_off_hand;
	
	public ItemStack primary_weapon;
	public ItemStack secondary_weapon;
	public ItemStack food_item;
	public ItemStack heal_item;

	public ItemStack armor_contents[];
	public ItemStack some_things[];
	
	public EulerAngle head_pose;
	public EulerAngle body_pose;
	public EulerAngle left_arm_pose;
	public EulerAngle right_arm_pose;
	public EulerAngle left_leg_pose;
	public EulerAngle right_leg_pose;
	public float rotation;
	
	public ArmorStand spawn_armorstand_at(Location location) {
		ArmorStand entity = (ArmorStand) location.getWorld().spawnEntity(location, EntityType.ARMOR_STAND);
		
		entity.setCustomName(npc_name);
		entity.setCustomNameVisible(true);
		
		entity.setArms(true);
		entity.setInvulnerable(true);
		entity.setGravity(false);
		
		entity.setHeadPose(head_pose);
		entity.setBodyPose(body_pose);
		entity.setLeftArmPose(left_arm_pose);
		entity.setRightArmPose(right_arm_pose);
		entity.setLeftLegPose(left_leg_pose);
		entity.setRightLegPose(right_leg_pose);
		entity.setRotation(rotation, 0);
		entity.setBasePlate(false);
		entity.setSilent(true);
		
		if(armor_contents != null) {
			entity.getEquipment().setHelmet(armor_contents[3]);
			entity.getEquipment().setChestplate(armor_contents[2]);
			entity.getEquipment().setLeggings(armor_contents[1]);
			entity.getEquipment().setBoots(armor_contents[0]);
		}
		
		entity.getEquipment().setItemInMainHand(npc_main_hand);
		entity.getEquipment().setItemInOffHand(npc_off_hand);
		
		entity.addEquipmentLock(EquipmentSlot.HEAD,  	LockType.REMOVING_OR_CHANGING);
		entity.addEquipmentLock(EquipmentSlot.CHEST, 	LockType.REMOVING_OR_CHANGING);
		entity.addEquipmentLock(EquipmentSlot.LEGS,  	LockType.REMOVING_OR_CHANGING);
		entity.addEquipmentLock(EquipmentSlot.FEET,  	LockType.REMOVING_OR_CHANGING);
		entity.addEquipmentLock(EquipmentSlot.HAND, 	LockType.REMOVING_OR_CHANGING);
		entity.addEquipmentLock(EquipmentSlot.OFF_HAND, LockType.REMOVING_OR_CHANGING);
		entity.teleport(location);
		
		return(entity);
	}
	
	public void spawn_npc_entity(arena_kit_type kit_type) {
		if(npc_entity == null) {
			switch(kit_type) {
			case BLUE_KIT:
				init_blue_kit();
				break;
			case GRAY_KIT:
				init_gray_kit();
				break;
			case GREEN_KIT:
				init_green_kit();
				break;
			case PURPLE_KIT:
				init_purple_kit();
				break;
			case AQUA_KIT:
				init_aqua_kit();
				break;
			case YELLOW_KIT:
				init_yellow_kit();
				break;
			case UNDEFINED_KIT:
				init_random_kit();
				break;
			}
		}
		
		if(location != null) 	 npc_entity     = spawn_armorstand_at(location);
		if(top_location != null) npc_top_entity = spawn_armorstand_at(top_location);
	}

	public static void set_kit_to_player(Player player, player_data data) {
		arena_kit kit = main_ffa.instance.arena_handler.arena_kit_array[data.kit_type.ordinal()];
		
		if(data.kit_type.equals(arena_kit_type.UNDEFINED_KIT)) {
			int random_kit_index = main_ffa.instance.rand.nextInt(arena_kit_type.values().length-1);
			arena_kit random_kit = main_ffa.instance.arena_handler.arena_kit_array[random_kit_index];
			
			data.final_kit_type = random_kit.type;
			kit = random_kit;
		} else {
			data.final_kit_type = data.kit_type;
		}

		player.setItemOnCursor(null);
		player.getInventory().setExtraContents(null);
		if(player.getOpenInventory() != null) player.getOpenInventory().getTopInventory().clear();
		
		player.setAbsorptionAmount(0);
		player.setFallDistance(0);
		player.setLevel(0);
		player.setFireTicks(0);
		player.setArrowsInBody(0);
		player.setHealth(20);
		player.setFoodLevel(20);
		player.getInventory().clear();
		player.getEquipment().clear();
		player.setGameMode(GameMode.SURVIVAL);
        
	    for (PotionEffect effect : player.getActivePotionEffects()) {
	        player.removePotionEffect(effect.getType());
	    }
	    
	    player.playSound(player.getLocation(), sound_equipment_table[data.kit_type.ordinal()], 1.0f, 1.0f);
		
		player.getEquipment().setArmorContents(kit.armor_contents);
		player.getInventory().setHeldItemSlot(0);
		player.getInventory().setItem(0, kit.primary_weapon);
		player.getEquipment().setItemInMainHand(kit.primary_weapon);

		// @NOTE(Liman1): Used for advancements...
		int kit_index = data.final_kit_type.ordinal();
		data.stats.current_stats.global_kit_type_used |= arena_kit_flags[kit_index];
		main_ffa.instance.advancement_handler.handle_first_kit_use_advancement(player, data);
		
		switch (data.final_kit_type) {
		case BLUE_KIT:
			player.getInventory().addItem(kit.food_item);
			player.getInventory().addItem(kit.secondary_weapon);
			break;
		case GRAY_KIT:
			player.getEquipment().setItemInOffHand(kit.secondary_weapon);
			player.getInventory().addItem(kit.food_item);
			break;
		case GREEN_KIT:
			player.getInventory().addItem(kit.food_item);
			player.getInventory().addItem(kit.secondary_weapon);
			break;
		case PURPLE_KIT:
			player.getInventory().addItem(kit.food_item);
			player.getInventory().addItem(kit.secondary_weapon);
			break;
		case AQUA_KIT:
			player.getInventory().addItem(kit.food_item);
			player.getEquipment().setItemInOffHand(kit.secondary_weapon);
			break;
		case YELLOW_KIT:
			player.getInventory().addItem(kit.food_item);
			player.getInventory().addItem(kit.secondary_weapon);
			
			// @NOTE(Liman1): Temporary extra initialization.
			player_data.handle_hunter_bonus(player, data, 1);
			break;
		case UNDEFINED_KIT:
			player.getInventory().addItem(kit.food_item);
			player.getInventory().addItem(kit.secondary_weapon);
			break;
		}
		
		if(kit.some_things != null) {
			for(int i = 0; i < kit.some_things.length; i++) {
				if(kit.some_things[i] != null) {
					player.getInventory().addItem(kit.some_things[i]);
				}
			}
		}

		if(data.kit_type.equals(arena_kit_type.UNDEFINED_KIT)) {
			player.getInventory().addItem(main_ffa.instance.arena_handler.arena_kit_array[arena_kit_type.UNDEFINED_KIT.ordinal()].primary_weapon);
		}
		
	}
	
	public void init_blue_kit() {
		this.type = arena_kit_type.BLUE_KIT;
		this.npc_name = arena_kit_name_table[this.type.ordinal()]; 
		
		this.left_leg_pose  = new EulerAngle(Math.toRadians( 351.0), Math.toRadians( 18.0f), Math.toRadians(0.0f));
		this.left_arm_pose  = new EulerAngle(Math.toRadians( 36.0f), Math.toRadians( 26.0f), Math.toRadians(347.0f));
		this.right_leg_pose = new EulerAngle(Math.toRadians( 22.0f), Math.toRadians( 10.0f), Math.toRadians(0.0f));
		this.right_arm_pose = new EulerAngle(Math.toRadians(311.0f), Math.toRadians(  0.0f), Math.toRadians(0.0f));
		this.head_pose      = new EulerAngle(Math.toRadians(  3.0f), Math.toRadians(  0.0f), Math.toRadians(0.0f));
		this.body_pose      = new EulerAngle(Math.toRadians(  0.0f), Math.toRadians( 14.0f), Math.toRadians(0.0f));
		this.rotation 	    = 15.0f;
		
		this.primary_weapon   = item_utils.get_item_unbreakable(Material.IRON_SWORD, 1, null, null, new Enchantment[] {Enchantment.DURABILITY}, new int[] {1});
		this.secondary_weapon = item_utils.get_item(Material.GOLDEN_AXE, 1, null, null, new Enchantment[] {Enchantment.DURABILITY}, new int[] {3});
		this.food_item 		  = item_utils.get_item(Material.COOKED_BEEF, 1, null, null, new Enchantment[] {Enchantment.ARROW_INFINITE}, new int[] {1});
		this.heal_item		  = item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.INSTANT_HEAL, false, true); 
		
		this.npc_main_hand = this.primary_weapon;
		this.npc_off_hand  = this.heal_item;
		
		this.armor_contents    = new ItemStack[4];
		this.armor_contents[3] = item_utils.get_armor_item(Material.IRON_HELMET, 	 TrimMaterial.LAPIS, TrimPattern.SNOUT, 1, null, null, null, null);
		this.armor_contents[2] = item_utils.get_armor_item(Material.IRON_CHESTPLATE, TrimMaterial.LAPIS, TrimPattern.SNOUT, 1, null, null, null, null);
		this.armor_contents[1] = item_utils.get_armor_item(Material.IRON_LEGGINGS, 	 TrimMaterial.LAPIS, TrimPattern.SNOUT, 1, null, null, null, null);
		this.armor_contents[0] = item_utils.get_armor_item(Material.IRON_BOOTS, 	 TrimMaterial.LAPIS, TrimPattern.SNOUT, 1, null, null, null, null);
		
		this.some_things = new ItemStack[4];
		
		this.some_things[0] = this.heal_item;
		this.some_things[1] = this.heal_item;
		this.some_things[2] = item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.SPEED, true, false); 
		this.some_things[3] = item_utils.get_default_potion(Material.POTION, PotionType.REGEN, true, false); 
	
		this.editor_kit_icon = item_utils.get_item(Material.IRON_SWORD, 1, arena_kit_name_table[this.type.ordinal()], null, null, null);
	}

	public void init_gray_kit() {
		this.type = arena_kit_type.GRAY_KIT;
		this.npc_name = arena_kit_name_table[this.type.ordinal()]; 
		
		this.left_leg_pose  = new EulerAngle(Math.toRadians(341.0f), Math.toRadians(339.0f), Math.toRadians(  0.0f));
		this.left_arm_pose  = new EulerAngle(Math.toRadians(326.0f), Math.toRadians( 42.0f), Math.toRadians(  0.0f));
		this.right_leg_pose = new EulerAngle(Math.toRadians(  8.0f), Math.toRadians(309.0f), Math.toRadians(  0.0f));
		this.right_arm_pose = new EulerAngle(Math.toRadians( 49.0f), Math.toRadians(  0.0f), Math.toRadians( 40.0f));
		this.head_pose      = new EulerAngle(Math.toRadians(  3.0f), Math.toRadians(  0.0f), Math.toRadians(  0.0f));
		this.body_pose      = new EulerAngle(Math.toRadians(  0.0f), Math.toRadians(  0.0f), Math.toRadians(  0.0f));
		this.rotation 	    = 15.0f;
		
		this.primary_weapon   = item_utils.get_item_unbreakable(Material.DIAMOND_AXE, 1, null, null, new Enchantment[] {Enchantment.DURABILITY}, new int[] {1});
		this.secondary_weapon = item_utils.get_item(Material.SHIELD, 1, ChatColor.WHITE + "Escudo Lijero", 
				new String[] {ChatColor.GRAY + "• Al utilizarse reduce un 66.6% el daño recibido."}, null, null); 
		this.heal_item		  = item_utils.get_item(Material.GOLDEN_APPLE, 1);
		this.food_item 		  = item_utils.get_item(Material.GOLDEN_CARROT, 1, null, null, new Enchantment[] {Enchantment.ARROW_INFINITE}, new int[] {1});

		this.npc_main_hand = this.primary_weapon;
		this.npc_off_hand  = this.secondary_weapon;

		this.armor_contents = new ItemStack[4];
		this.armor_contents[3] = item_utils.get_armor_item(Material.IRON_HELMET, 	 TrimMaterial.IRON, TrimPattern.TIDE, 1, null, null, null, null);
		this.armor_contents[2] = item_utils.get_armor_item(Material.IRON_CHESTPLATE, TrimMaterial.IRON, TrimPattern.TIDE, 1, null, null, null, null);
		this.armor_contents[1] = item_utils.get_armor_item(Material.IRON_LEGGINGS, 	 TrimMaterial.IRON, TrimPattern.TIDE, 1, null, null, null, null);
		this.armor_contents[0] = item_utils.get_armor_item(Material.IRON_BOOTS, 	 TrimMaterial.IRON, TrimPattern.TIDE, 1, null, null, null, null);
		
		this.some_things    = new ItemStack[2];	
		this.some_things[0] = this.heal_item;
		
		this.some_things[1] = item_utils.get_item(Material.WILD_ARMOR_TRIM_SMITHING_TEMPLATE, 1, ChatColor.GOLD + "Runa de la Lujuria", 
				new String[] {ChatColor.GRAY + "Kit Escudo activo",
							  " "  +
							  ChatColor.WHITE + "  • Si el portador de esta runa no poseé un escudo",
							  ChatColor.WHITE + "     obtendrá infinidad en sus objetos consumibles.",
							  ChatColor.WHITE + "     Al eliminar un jugador obtendrá una Poción de Salud.",
							  }, new Enchantment[] { Enchantment.BINDING_CURSE }, new int[] {1}, ItemFlag.values()); 
		
		this.editor_kit_icon = item_utils.get_item(Material.SHIELD, 1, arena_kit_name_table[this.type.ordinal()], null, null, null);
	}

	public void init_green_kit() {
		this.type = arena_kit_type.GREEN_KIT;
		this.npc_name  = arena_kit_name_table[this.type.ordinal()]; 
		
		this.left_leg_pose  = new EulerAngle(Math.toRadians( 54.0f), Math.toRadians( 16.0f), Math.toRadians(  0.0f));
		this.left_arm_pose  = new EulerAngle(Math.toRadians( 94.0f), Math.toRadians(193.0f), Math.toRadians(  0.0f));
		this.right_leg_pose = new EulerAngle(Math.toRadians( 84.0f), Math.toRadians(  0.0f), Math.toRadians(  0.0f));
		this.right_arm_pose = new EulerAngle(Math.toRadians( 94.0f), Math.toRadians(168.0f), Math.toRadians(  0.0f));
		this.head_pose      = new EulerAngle(Math.toRadians(  0.0f), Math.toRadians(  0.0f), Math.toRadians(  0.0f));
		this.body_pose      = new EulerAngle(Math.toRadians( 13.0f), Math.toRadians(  0.0f), Math.toRadians(  0.0f));
		this.rotation 	   = 15.0f;
		
		this.primary_weapon   = item_utils.get_item(Material.BOW, 1, null, null, new Enchantment[] {Enchantment.ARROW_INFINITE, Enchantment.ARROW_DAMAGE, Enchantment.KNOCKBACK}, new int[] {1, 1, 1});
		this.secondary_weapon = item_utils.get_item(Material.STONE_SWORD, 1, null, null, new Enchantment[] {Enchantment.DURABILITY}, new int[] {1});
		this.food_item 		  = item_utils.get_soup(new PotionEffectType[] {PotionEffectType.REGENERATION}, new int [] {20 * 10}, new int[] {0});
		this.heal_item		  = null;

		this.armor_contents = new ItemStack[4];
		this.armor_contents[3] = item_utils.get_armor_item(Material.IRON_HELMET, 	 TrimMaterial.EMERALD, TrimPattern.SILENCE, 1, null, null, null, null);
		this.armor_contents[2] = item_utils.get_armor_item(Material.IRON_CHESTPLATE, TrimMaterial.EMERALD, TrimPattern.SILENCE, 1, null, null, null, null);
		this.armor_contents[1] = item_utils.get_armor_item(Material.IRON_LEGGINGS, 	 TrimMaterial.EMERALD, TrimPattern.SILENCE, 1, null, null, null, null);
		this.armor_contents[0] = item_utils.get_armor_item(Material.IRON_BOOTS, 	 TrimMaterial.EMERALD, TrimPattern.SILENCE, 1, null, null, null, null);

		this.some_things = new ItemStack[4];

		this.some_things[0] = item_utils.get_item(Material.ARROW, 1);
		this.some_things[1] = item_utils.get_tipped_arrow(PotionType.INSTANT_DAMAGE, false, true, 3); 	
		this.some_things[2] = item_utils.get_tipped_arrow(PotionType.SLOWNESS, false, false, 5); 	
		this.some_things[3] = item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.SPEED, true, false); 

		this.npc_main_hand = this.primary_weapon;
		this.npc_off_hand  = null;

		this.editor_kit_icon = item_utils.get_item(Material.BOW, 1, arena_kit_name_table[this.type.ordinal()], null, null, null);
	}
	
	public void init_purple_kit() {
		this.type = arena_kit_type.PURPLE_KIT;
		this.npc_name  = arena_kit_name_table[this.type.ordinal()]; 
		
		this.left_leg_pose  = new EulerAngle(Math.toRadians(  0.0f), Math.toRadians( 16.0f), Math.toRadians(  0.0f));
		this.left_arm_pose  = new EulerAngle(Math.toRadians(  0.0f), Math.toRadians(122.0f), Math.toRadians(110.0f));
		this.right_leg_pose = new EulerAngle(Math.toRadians(336.0f), Math.toRadians(  0.0f), Math.toRadians(  0.0f));
		this.right_arm_pose = new EulerAngle(Math.toRadians(240.0f), Math.toRadians(  0.0f), Math.toRadians( 35.0f));
		this.head_pose      = new EulerAngle(Math.toRadians(316.0f), Math.toRadians(  0.0f), Math.toRadians(  0.0f));
		this.body_pose      = new EulerAngle(Math.toRadians( 13.0f), Math.toRadians(  0.0f), Math.toRadians(  0.0f));
		this.rotation 	    = 15.0f;
		
		this.primary_weapon   = item_utils.get_item_unbreakable(Material.IRON_SWORD, 1, null, null, new Enchantment[] {Enchantment.DURABILITY}, new int[] {1});
		this.secondary_weapon = item_utils.get_item(Material.CHORUS_FRUIT, 3, null, null, new Enchantment[] {Enchantment.ARROW_DAMAGE}, new int[] {5}); 
		this.food_item 		  = item_utils.get_soup(new PotionEffectType[] {PotionEffectType.SATURATION}, new int [] {20 * 2}, new int[] {0});
		this.heal_item		  = null; 

		this.armor_contents = new ItemStack[4];
		this.armor_contents[3] = item_utils.get_armor_item(Material.IRON_HELMET, 	 TrimMaterial.AMETHYST, TrimPattern.EYE, 1, null, null, null, null);
		this.armor_contents[2] = item_utils.get_armor_item(Material.IRON_CHESTPLATE, TrimMaterial.AMETHYST, TrimPattern.EYE, 1, null, null, null, null);
		this.armor_contents[1] = item_utils.get_armor_item(Material.IRON_LEGGINGS, 	 TrimMaterial.AMETHYST, TrimPattern.EYE, 1, null, null, null, null);
		this.armor_contents[0] = item_utils.get_armor_item(Material.IRON_BOOTS, 	 TrimMaterial.AMETHYST, TrimPattern.EYE, 1, null, null, null, null);

		this.some_things = new ItemStack[4];
		
		this.some_things[0] = item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.INSTANT_DAMAGE, false, false);
		this.some_things[1] = item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.INSTANT_DAMAGE, false, false); 
		this.some_things[2] = item_utils.get_default_potion(Material.LINGERING_POTION, PotionType.INSTANT_DAMAGE, false, true);
		
		this.some_things[3] = item_utils.get_default_potion(Material.LINGERING_POTION, PotionType.INSTANT_HEAL, false, true);

		this.npc_main_hand = item_utils.get_item(Material.POTION, 1);
		this.npc_off_hand  = item_utils.get_item(Material.BLAZE_POWDER, 1);

		this.editor_kit_icon = item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.INSTANT_DAMAGE, false, true);
	}

	public void init_aqua_kit() {
		this.type = arena_kit_type.AQUA_KIT;
		this.npc_name  = arena_kit_name_table[this.type.ordinal()]; 
		
		this.left_leg_pose  = new EulerAngle(Math.toRadians( 54.0f), Math.toRadians(344.0f), Math.toRadians(  0.0f));
		this.left_arm_pose  = new EulerAngle(Math.toRadians( 49.0f), Math.toRadians(  0.0f), Math.toRadians(327.0f));
		this.right_leg_pose = new EulerAngle(Math.toRadians( 33.0f), Math.toRadians(349.0f), Math.toRadians(  0.0f));
		this.right_arm_pose = new EulerAngle(Math.toRadians(139.0f), Math.toRadians(178.0f), Math.toRadians(347.0f));
		this.head_pose      = new EulerAngle(Math.toRadians(  3.0f), Math.toRadians(  0.0f), Math.toRadians(  0.0f));
		this.body_pose      = new EulerAngle(Math.toRadians(  8.0f), Math.toRadians(  0.0f), Math.toRadians(  0.0f));
		this.rotation 	    = 15.0f;
		
		this.primary_weapon   = item_utils.get_item(Material.TRIDENT, 1, null, null, new Enchantment[] {Enchantment.RIPTIDE}, new int[] {1});
		this.secondary_weapon = item_utils.get_item(Material.TOTEM_OF_UNDYING, 1, null, 
				new String[] {ChatColor.GRAY + "" + ChatColor.ITALIC + "...este Tótem ha perdido sus efectos..."}, 
				new Enchantment[] {Enchantment.VANISHING_CURSE}, new int[] {1}, ItemFlag.values());
		this.food_item 		  = item_utils.get_item(Material.PUMPKIN_PIE, 1, null, null, new Enchantment[] {Enchantment.ARROW_INFINITE}, new int[] {1});
		this.heal_item		  = null; // @NOTE: Gives regeneration standing in water.
		
		this.armor_contents = new ItemStack[4];
		this.armor_contents[3] = item_utils.get_item(Material.TURTLE_HELMET, 1);
		this.armor_contents[2] = item_utils.get_armor_item(Material.CHAINMAIL_CHESTPLATE, TrimMaterial.DIAMOND, TrimPattern.DUNE, 1, null, null, null, null);
		this.armor_contents[1] = item_utils.get_armor_item(Material.CHAINMAIL_LEGGINGS,   TrimMaterial.DIAMOND, TrimPattern.DUNE, 1, null, null, null, null);
		this.armor_contents[0] = item_utils.get_armor_item(Material.CHAINMAIL_BOOTS, 	  TrimMaterial.DIAMOND, TrimPattern.DUNE, 1, null, null, null, null);
		
		this.some_things = new ItemStack[2];
		
		this.some_things[0] = item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.WATER_BREATHING, false, false);
		// this.some_things[1] = item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.WATER_BREATHING, false, false);
		// this.some_things[2] = item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.REGEN, false, false);
		this.some_things[1] = item_utils.get_item(Material.COAST_ARMOR_TRIM_SMITHING_TEMPLATE, 1, ChatColor.AQUA + "Amuleto del Océano", 
				new String[] {ChatColor.GRAY + "Kit Tortuga activo",
							  " " +
							  ChatColor.GRAY   + "  El portador recupera oxígeno dentro del agua.",
							  ChatColor.WHITE   + "    • Las pociones de respiración recuperan oxígeno y otorgan vida extra.",
							  ChatColor.WHITE   + "    • Si no recibe daño obtendrá regeneración dentro del agua.",
							  ChatColor.WHITE   + "    • Recibes daño al permanecer mucho tiempo fuera del agua.",
							  }, new Enchantment[] { Enchantment.BINDING_CURSE }, new int[] {1}, ItemFlag.values()); 

		this.npc_main_hand = item_utils.get_item(Material.TRIDENT, 1);
		this.npc_off_hand  = item_utils.get_item(Material.TOTEM_OF_UNDYING, 1);

		this.editor_kit_icon = item_utils.get_item(Material.TRIDENT, 1, arena_kit_name_table[this.type.ordinal()], null, null, null);
	}

	public void init_yellow_kit() {
		this.type = arena_kit_type.YELLOW_KIT;
		this.npc_name  = arena_kit_name_table[this.type.ordinal()]; 
		
		this.left_leg_pose  = new EulerAngle(Math.toRadians(  8.0f), Math.toRadians(  0.0f), Math.toRadians(  0.0f));
		this.left_arm_pose  = new EulerAngle(Math.toRadians(  0.0f), Math.toRadians(  0.0f), Math.toRadians(  0.0f));
		this.right_leg_pose = new EulerAngle(Math.toRadians(  0.0f), Math.toRadians(339.0f), Math.toRadians(  0.0f));
		this.right_arm_pose = new EulerAngle(Math.toRadians(270.0f), Math.toRadians( 37.0f), Math.toRadians( 35.0f));
		this.head_pose      = new EulerAngle(Math.toRadians(346.0f), Math.toRadians(  6.0f), Math.toRadians(  0.0f));
		this.body_pose      = new EulerAngle(Math.toRadians(  0.0f), Math.toRadians(344.0f), Math.toRadians(  0.0f));
		this.rotation 	    = 15.0f;
		
		this.primary_weapon   = item_utils.get_item(Material.CROSSBOW, 1, null, null, new Enchantment[] {Enchantment.QUICK_CHARGE, Enchantment.KNOCKBACK}, new int[] {2, 1});
		this.secondary_weapon = item_utils.get_item(Material.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE, 1, ChatColor.YELLOW + "Amuleto del Cazador", 
				new String[] {ChatColor.GRAY + "Kit Cazadór activo",
							  " " +
							  ChatColor.GRAY   + "  Tus flechas rebotan una vez al impactar sobre bloques.",
							  ChatColor.GRAY   + "   Obtienes recompensas adicionales al eliminar:",
							  ChatColor.WHITE  + "     • Jugadores - Encantamientos.",
							  ChatColor.WHITE  + "     • Conejos    - Vida Adicional.",
							  ChatColor.WHITE  + "     • Gallinas     - Flechas.",
							  }, new Enchantment[] { Enchantment.BINDING_CURSE }, new int[] {1}, ItemFlag.values()); 
		
		this.food_item 		  = item_utils.get_item(Material.COOKED_RABBIT, 1, null, null, new Enchantment[] {Enchantment.ARROW_INFINITE}, new int[] {1});
		this.heal_item		  = null; // @NOTE: Gives Golden hearts with each rabbit foot in inventory.
		
		this.armor_contents = new ItemStack[4];
		this.armor_contents[3] = item_utils.get_armor_item(Material.IRON_HELMET, 	 TrimMaterial.GOLD, TrimPattern.SENTRY, 1, null, null, null, null);
		this.armor_contents[2] = item_utils.get_armor_item(Material.IRON_CHESTPLATE, TrimMaterial.GOLD, TrimPattern.SENTRY, 1, null, null, null, null);
		this.armor_contents[1] = item_utils.get_armor_item(Material.IRON_LEGGINGS, 	 TrimMaterial.GOLD, TrimPattern.SENTRY, 1, null, null, null, null);
		this.armor_contents[0] = item_utils.get_armor_item(Material.IRON_BOOTS, 	 TrimMaterial.GOLD, TrimPattern.SENTRY, 1, null, null, null, null);
		
		this.some_things = new ItemStack[5];
		
		this.some_things[0] = item_utils.get_item(Material.ARROW, 36); 
		this.some_things[1] = item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.SPEED, true, false);
		this.some_things[2] = item_utils.get_default_potion(Material.SPLASH_POTION, PotionType.JUMP, false, true);
		this.some_things[3] = item_utils.get_default_potion(Material.LINGERING_POTION, PotionType.SLOW_FALLING, false, false);
		this.some_things[4] = item_utils.get_item(Material.NETHERITE_HOE, 1, null, null, new Enchantment[] {Enchantment.DAMAGE_ALL}, new int[] {5}); 
		
		this.npc_main_hand = item_utils.get_item(Material.CROSSBOW, 1);
		this.npc_off_hand  = null;

		this.editor_kit_icon = item_utils.get_item(Material.CROSSBOW, 1, arena_kit_name_table[this.type.ordinal()], null, null, null);
	}

	public void init_random_kit() {
		this.type = arena_kit_type.UNDEFINED_KIT;
		this.npc_name  = arena_kit_name_table[this.type.ordinal()]; 
		
		this.left_leg_pose  = new EulerAngle(Math.toRadians( 351.0), Math.toRadians( 18.0f), Math.toRadians(0.0f));
		this.left_arm_pose  = new EulerAngle(Math.toRadians( 36.0f), Math.toRadians( 26.0f), Math.toRadians(347.0f));
		this.right_leg_pose = new EulerAngle(Math.toRadians( 22.0f), Math.toRadians( 10.0f), Math.toRadians(0.0f));
		this.right_arm_pose = new EulerAngle(Math.toRadians(311.0f), Math.toRadians(  0.0f), Math.toRadians(0.0f));
		this.head_pose      = new EulerAngle(Math.toRadians(  3.0f), Math.toRadians(  0.0f), Math.toRadians(0.0f));
		this.body_pose      = new EulerAngle(Math.toRadians(  0.0f), Math.toRadians( 14.0f), Math.toRadians(0.0f));
		this.rotation 	   = 15.0f;

		this.primary_weapon = item_utils.get_item(Material.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE, 1, ChatColor.LIGHT_PURPLE + "Runa de la Incertidumbre", 
				new String[] {ChatColor.GRAY + "Kit Aleatorio activo",
							  " "  +
							  ChatColor.WHITE + "  • El portador de esta runa obtendrá",
							  ChatColor.WHITE + "     recompensas aleatorias por cada eliminación.",
							  }, new Enchantment[] { Enchantment.BINDING_CURSE }, new int[] {1}, ItemFlag.values()); 
		this.secondary_weapon = null;
		this.food_item 		  = null;
		this.heal_item		  = null;

		this.armor_contents = null; 

		this.some_things = null; 

		this.npc_main_hand = null;
		this.npc_off_hand  = null;
		
		this.editor_kit_icon = item_utils.get_item(Material.ARMOR_STAND, 1, arena_kit_name_table[this.type.ordinal()], null, null, null);
	}
}
