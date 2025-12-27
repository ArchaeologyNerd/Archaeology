package ru.simon.petrikov.archaeology.utilities.general;

import org.bukkit.ChatColor;

public class Chat {
   public static String color(String string) {
      return ChatColor.translateAlternateColorCodes('&', string);
   }
}
