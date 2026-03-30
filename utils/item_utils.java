package utils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.FireworkEffect.Builder;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SuspiciousStewMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import plugin.main_ffa;

public abstract class item_utils {

	/**
     * 
     * A method to serialize an {@link ItemStack} array to Base64 String.
     * 
     * <p />
     * 
     * Based off of {@link #toBase64(Inventory)}.
     * 
     * @param items to turn into a Base64 String.
     * @return Base64 string of the items.
     * @throws IllegalStateException
     */
    public static String itemStackToBase64(ItemStack item) throws IllegalStateException {
    	try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);
            
            dataOutput.writeObject(item);
            
            dataOutput.close();
            return java.util.Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception e) {
            throw new IllegalStateException("Unable to save item stacks.", e);
        }
    }
    
    /**
     * Gets an array of ItemStacks from Base64 string.
     * 
     * <p />
     * 
     * Base off of {@link #fromBase64(String)}.
     * 
     * @param data Base64 string to convert to ItemStack array.
     * @return ItemStack array created from the Base64 string.
     * @throws IOException
     */
    public static ItemStack itemStackFromBase64(String data) throws IOException {
    	ItemStack item = null;
    	try {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(java.util.Base64.getDecoder().decode(data));
            BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream);
    
            item = (ItemStack) dataInput.readObject();
            
            dataInput.close();
        } catch (ClassNotFoundException e) {
            throw new IOException("Unable to decode class type.", e);
        }
        return item;
    }

	public static ItemStack update_item_name(ItemStack item, String new_name) {
		ItemStack result = new ItemStack(item);
		
		if(!result.hasItemMeta()) {
			return(result);
		}
		
		ItemMeta temp_meta = result.getItemMeta();
		temp_meta.setDisplayName(new_name);
		result.setItemMeta(temp_meta);
		
		return(result);
	}

	public static ItemStack copy_item_name(ItemStack copy_item, String new_name) {
		if(!copy_item.hasItemMeta()) {
			return null;
		}
		
		ItemStack new_item = new ItemStack(copy_item);
		
		ItemMeta temp_meta = new_item.getItemMeta();
		temp_meta.setDisplayName(new_name);
		new_item.setItemMeta(temp_meta);
		
		return(new_item);
	}

	public static ItemStack copy_item_lore(ItemStack copy_item, String[] lines, byte[] indices) {
		if(!copy_item.hasItemMeta()) {
			return null;
		}
		
		ItemStack new_item = new ItemStack(copy_item);
		
		ItemMeta temp_meta = new_item.getItemMeta();
		if(!temp_meta.hasLore()) { 
			temp_meta.setLore(new ArrayList<>());
		}
		
		List<String> lore = temp_meta.getLore();
		for(byte i = 0; i < lines.length; i++) {
			if(lore.size() < i) lore.set(indices[i], lines[i]);
			else lore.add(indices[i], lines[i]);
		}
		
		temp_meta.setLore(lore);
		new_item.setItemMeta(temp_meta);
		
		return(new_item);
	}
	
	public static void update_item_lore(ItemStack item, String[] lines, byte[] indices) {
		if(!item.hasItemMeta()) {
			return;
		}
		
		ItemMeta temp_meta = item.getItemMeta();
		List<String> lore = temp_meta.getLore();
		for(byte i = 0; i < lines.length; i++) {
			lore.set(indices[i], lines[i]);
		}
		
		temp_meta.setLore(lore);
		item.setItemMeta(temp_meta);
	}
	
	public static ItemStack get_item(Material material, int count) {
		return new ItemStack(material, count);
	}

	public static ItemStack get_armor_item(Material material, TrimMaterial trim_material, TrimPattern trim_pattern, int count, String name, String[] lore, Enchantment[] enchant_array, int[] level_array) {
		
		ItemStack item = new ItemStack(material, count);
		ArmorMeta meta = (ArmorMeta) item.getItemMeta();
		
		meta.setTrim(new ArmorTrim(trim_material, trim_pattern));
		
		if(name != null) {
			meta.setDisplayName(name);
		}
		
		if (lore != null) {
			meta.setLore(Arrays.asList(lore));
		}
		
		// meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES);
		item.setItemMeta(meta);
		
		if(enchant_array != null) {
			for (int i = 0; i < enchant_array.length; i++) {
				item.addUnsafeEnchantment(enchant_array[i], level_array[i]);
			}
		}
		
		return(item);
	}
	
	public static ItemStack get_item(Material material, int count, String name, String[] lore, Enchantment[] enchant_array, int[] level_array, ItemFlag... item_flags) {
		ItemStack item = new ItemStack(material, count);
		ItemMeta meta = item.getItemMeta();
		
		if(name != null) {
			meta.setDisplayName(name);
		}
		
		if (lore != null) {
			meta.setLore(Arrays.asList(lore));
		}
		
		if(item_flags.length > 0) {
			meta.addItemFlags(item_flags);
		}
		item.setItemMeta(meta);
		
		if(enchant_array != null) {
			for (int i = 0; i < enchant_array.length; i++) {
				item.addUnsafeEnchantment(enchant_array[i], level_array[i]);
			}
		}
		
		return(item);
	}
	
	public static ItemStack get_item_unbreakable(Material material, int count, String name, String[] lore, Enchantment[] enchant_array, int[] level_array) {
		ItemStack item = new ItemStack(material, count);
		ItemMeta meta = item.getItemMeta();
		
		if(name != null) {
			meta.setDisplayName(name);
		}
		
		if (lore != null) {
			meta.setLore(Arrays.asList(lore));
		}
		
		meta.setUnbreakable(true);
		item.setItemMeta(meta);
		
		if(enchant_array != null) {
			for (int i = 0; i < enchant_array.length; i++) {
				item.addUnsafeEnchantment(enchant_array[i], level_array[i]);
			}
		}
		
		return(item);
	}
	
	
	public static ItemStack get_enchant_leather_armor(final Material material, final Color color, final Enchantment[] enchant_array,final int[] level_array) {
		ItemStack item = new ItemStack(material);
		LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
		
		for (int i = 0; i < enchant_array.length; i++) {
			meta.addEnchant(enchant_array[i], level_array[i], true);
		}
		
		meta.setColor(color);
		item.setItemMeta(meta);
		return(item);
	}
	
	public static ItemStack get_potion_lingering(PotionType visible_type, PotionEffectType type, int duration, int level) {
		ItemStack potion = new ItemStack(Material.LINGERING_POTION);
		PotionMeta meta = (PotionMeta) potion.getItemMeta();

		meta.setBasePotionData(new PotionData(visible_type));
		
		meta.addCustomEffect(new PotionEffect(type, duration, level), true);
		meta.setColor(type.getColor());
		potion.setItemMeta(meta);
		
		return(potion);
	}

	public static ItemStack get_potion_splash(PotionType visible_type, PotionEffectType type, int duration, int level) {
		ItemStack potion = new ItemStack(Material.SPLASH_POTION);
		PotionMeta meta = (PotionMeta) potion.getItemMeta();

		meta.setBasePotionData(new PotionData(visible_type));
		
		meta.addCustomEffect(new PotionEffect(type, duration, level), true);
		meta.setColor(type.getColor());
		potion.setItemMeta(meta);
		
		return(potion);
	}
	
	public static ItemStack get_potion(PotionType visible_type, PotionEffectType type_array[], int duration_array[], int level_array[]) {
		ItemStack potion = new ItemStack(Material.POTION);
		PotionMeta meta = (PotionMeta) potion.getItemMeta();

		if(type_array.length > 0) {
			meta.setBasePotionData(new PotionData(PotionType.WATER, false, false));
			meta.setColor(type_array[0].getColor());
		}
		
		for(int i = 0; i < type_array.length; i++) {
			meta.addCustomEffect(new PotionEffect(type_array[i], duration_array[i], level_array[i]), true);
		}
		
		potion.setItemMeta(meta);
		
		return(potion);
	}

	public static ItemStack get_default_potion(Material potion_material, PotionType data_type, boolean extended, boolean upgraded) {
		ItemStack potion = new ItemStack(potion_material);
		PotionMeta meta = (PotionMeta) potion.getItemMeta();
		
		meta.setBasePotionData(new PotionData(data_type, extended, upgraded));
		potion.setItemMeta(meta);
		
		return(potion);
	}

	public static ItemStack get_soup(PotionEffectType type_array[], int duration_array[], int level_array[]) {
		ItemStack soup = new ItemStack(Material.SUSPICIOUS_STEW);
		SuspiciousStewMeta meta = (SuspiciousStewMeta) soup.getItemMeta();

		for(int i = 0; i < type_array.length; i++) {
			meta.addCustomEffect(new PotionEffect(type_array[i], duration_array[i], level_array[i]), true);
		}
		
		soup.setItemMeta(meta);
		soup.addUnsafeEnchantment(Enchantment.ARROW_INFINITE, 1);
		
		return(soup);
	}

	public static ItemStack get_tipped_arrow(PotionType data_type, boolean extended, boolean upgraded, int count) {
		ItemStack arrow = new ItemStack(Material.TIPPED_ARROW, count);
		PotionMeta meta = (PotionMeta) arrow.getItemMeta();
		
		meta.setBasePotionData(new PotionData(data_type, extended, upgraded));
		arrow.setItemMeta(meta);
		
		return(arrow);
	}
	
	public static ItemStack get_firework(int count, Color color) {
		ItemStack rocket = new ItemStack(Material.FIREWORK_ROCKET, count);
		FireworkMeta meta = (FireworkMeta) rocket.getItemMeta();
		
		meta.setPower(1);
		meta.addEffect(FireworkEffect.builder().with(Type.BALL).with(Type.BALL).with(Type.BALL).with(Type.BALL).withColor(color).build());
		rocket.setItemMeta(meta);
		
		return(rocket);
	}

	public static ItemStack get_win_firework(int count) {
		ItemStack rocket = new ItemStack(Material.FIREWORK_ROCKET, count);
		FireworkMeta meta = (FireworkMeta) rocket.getItemMeta();
		
		int power = main_ffa.instance.rand.nextInt(3) + 1;
		meta.setPower(power);
		
		Builder effects = FireworkEffect.builder();
		
		int effect = main_ffa.instance.rand.nextInt(Type.values().length);
		Type effect_type = Type.values()[effect];
		
		effects.with(effect_type);
		
		boolean do_flick = main_ffa.instance.rand.nextBoolean();
		effects.flicker(do_flick);

		boolean do_trail = main_ffa.instance.rand.nextBoolean();
		effects.trail(do_trail);
		
		int fade_color_count = main_ffa.instance.rand.nextInt(2) + 1;
		for(int i = 0; i< fade_color_count; i++) {
			int r = (int) (main_ffa.instance.rand.nextFloat() * 255.0f);
			int g = (int) (main_ffa.instance.rand.nextFloat() * 255.0f);
			int b = (int) (main_ffa.instance.rand.nextFloat() * 255.0f);
			int a = (int) (main_ffa.instance.rand.nextFloat() * 255.0f);
			effects.withFade(Color.fromARGB(a, r, g, b));
		}

		int color_count = main_ffa.instance.rand.nextInt(3) + 1;
		for(int i = 0; i< color_count; i++) {
			int r = (int) (main_ffa.instance.rand.nextFloat() * 255.0f);
			int g = (int) (main_ffa.instance.rand.nextFloat() * 255.0f);
			int b = (int) (main_ffa.instance.rand.nextFloat() * 255.0f);
			int a = (int) (main_ffa.instance.rand.nextFloat() * 255.0f);
			effects.withColor(Color.fromARGB(a, r, g, b));
		}
		
		meta.addEffect(effects.build());
		rocket.setItemMeta(meta);
		
		return(rocket);
	}

	public static ItemStack get_leather_armor(Material material, Color color) {
		ItemStack armor = new ItemStack(material, 1);
		LeatherArmorMeta meta = (LeatherArmorMeta) armor.getItemMeta();
		
		meta.setColor(color);
		
		armor.setItemMeta(meta);
		
		return(armor);
	}
	public static void set_item_owner(Item drop_item, Player player, int live_ticks) {
		drop_item.setOwner(player.getUniqueId());
		drop_item.setCustomNameVisible(true);
		drop_item.setCustomName(ChatColor.GRAY + player.getName());
		drop_item.setTicksLived(6000 - (live_ticks * 20));
	}
}
