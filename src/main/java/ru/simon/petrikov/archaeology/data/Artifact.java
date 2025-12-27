package ru.simon.petrikov.archaeology.data;

import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang.WordUtils;
import org.bukkit.ChatColor;
import org.bukkit.Material;

public class Artifact {
   private final String name;
   private final String type;
   private final String description;
   private final Material material;
   private List<String> commands;
   private final ChatColor color;
   private final double price;
   private final double chance;

   public Artifact(String name, String type, String description, Material material, List<String> commands, ChatColor color, double price, double chance) {
      this.name = name;
      this.type = type;
      this.description = description;
      this.material = material;
      this.commands = commands;
      this.color = color;
      this.price = price;
      this.chance = chance;
   }

   public String getName() {
      return this.name;
   }

   public String getType() {
      return this.type;
   }

   public String getDescription() {
      return this.description;
   }

   public Material getMaterial() {
      return this.material;
   }

   public List<String> getCommands() {
      if (this.commands == null) {
         this.commands = new ArrayList();
      }

      return this.commands;
   }

   public ChatColor getColor() {
      return this.color;
   }

   public double getPrice() {
      return this.price;
   }

   public double getChance() {
      return this.chance;
   }

   public String toString() {
      return WordUtils.capitalize(this.name.toLowerCase().replace("_", " "));
   }
}
