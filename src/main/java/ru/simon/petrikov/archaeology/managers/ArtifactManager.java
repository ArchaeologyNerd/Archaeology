package ru.simon.petrikov.archaeology.managers;

import com.google.common.util.concurrent.AtomicDouble;
import com.google.gson.reflect.TypeToken;
import ru.simon.petrikov.archaeology.Archaeology;
import ru.simon.petrikov.archaeology.data.Artifact;
import ru.simon.petrikov.archaeology.utilities.general.Chat;
import ru.simon.petrikov.archaeology.utilities.storage.data.Message;
import ru.simon.petrikov.archaeology.utilities.storage.types.JsonStorage;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class ArtifactManager {
   private Set<Artifact> artifacts = new HashSet();
   private final Archaeology archaeology;

   public ArtifactManager(Archaeology archaeology) {
      this.archaeology = archaeology;
   }

   public void deserialize() {
      Type type = (new TypeToken<Set<Artifact>>() {
      }).getType();
      this.artifacts = (Set)JsonStorage.read(this.archaeology, "artifacts.json", type);
      this.archaeology.getLogger().info(this.artifacts.size() + " Artifacts loaded.");
   }

   public void serialize() {
      JsonStorage.write(this.archaeology, "artifacts.json", this.artifacts);
      this.archaeology.getLogger().info("Saved " + this.artifacts.size() + " Artifacts.");
   }

   public boolean redeem(Player player) {
      ItemStack itemStack = player.getInventory().getItemInMainHand();
      if (itemStack.getType() == Material.AIR) {
         return true;
      } else {
         ItemMeta itemMeta = itemStack.getItemMeta();
         if (itemMeta == null) {
            return true;
         } else {
            PersistentDataContainer container = itemStack.getItemMeta().getPersistentDataContainer();
            String string = (String)container.get(this.archaeology.getKey(), PersistentDataType.STRING);
            if (string == null) {
               return true;
            } else {
               Artifact artifact = this.archaeology.getArtifactManager().getArtifact(string);
               if (artifact == null) {
                  return true;
               } else {
                  artifact.getCommands().forEach((command) -> {
                     Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("{player}", player.getName()));
                  });
                  player.getInventory().getItemInMainHand().setAmount(itemStack.getAmount() - 1);
                  EconomyResponse economyResponse = this.archaeology.getEconomy().depositPlayer(player, artifact.getPrice());
                  if (economyResponse.transactionSuccess()) {
                     player.sendMessage(Message.PREFIX.toString() + Message.REDEEM.toString().replace("{price}", String.valueOf(artifact.getPrice())));
                  }

                  return false;
               }
            }
         }
      }
   }

   public ItemStack artifactItem(Artifact artifact) {
      ItemStack itemStack = new ItemStack(artifact.getMaterial());
      ItemMeta itemMeta = itemStack.getItemMeta();
      String displayName = Message.ARTIFACT_NAME.toString().replace("{color}", "&" + artifact.getColor().getChar()).replace("{type}", artifact.getType() != null ? artifact.getType() : "Artifact").replace("{name}", artifact.toString());
      List<String> strings = new ArrayList(Arrays.asList((String[])Message.ARTIFACT_LORE));
      String[] lore = new String[strings.size()];

      for(int i = 0; i < strings.size(); ++i) {
         strings.set(i, ((String)strings.get(i)).replace("{type}", artifact.getType() != null ? artifact.getType() : "Artifact"));
         strings.set(i, ((String)strings.get(i)).replace("{description}", artifact.getDescription()));
         strings.set(i, ((String)strings.get(i)).replace("{chance}", String.valueOf(artifact.getChance())));
         strings.set(i, ((String)strings.get(i)).replace("{color}", "&" + artifact.getColor().getChar()));
         lore[i] = (String)strings.get(i);
      }

      if (itemMeta == null) {
         return itemStack;
      } else {
         itemMeta.getPersistentDataContainer().set(this.archaeology.getKey(), PersistentDataType.STRING, artifact.getName());
         itemMeta.setDisplayName(Chat.color(displayName));
         itemMeta.setLore((List)Arrays.stream(lore).map(Chat::color).collect(Collectors.toList()));
         itemStack.setItemMeta(itemMeta);
         return itemStack;
      }
   }

   public Artifact getWeightedArtifact() {
      Map<Integer, Double> weights = new HashMap();
      List<Artifact> artifacts = new ArrayList(this.artifacts);

      for(int i = 0; i < artifacts.size(); ++i) {
         weights.put(i, ((Artifact)artifacts.get(i)).getChance());
      }

      double chance = Math.random() * (Double)weights.values().stream().reduce(0.0D, Double::sum);
      AtomicDouble needle = new AtomicDouble();
      Optional var10000 = weights.entrySet().stream().filter((entry) -> {
         return needle.addAndGet((Double)entry.getValue()) >= chance;
      }).findFirst().map(Entry::getKey);
      Objects.requireNonNull(artifacts);
      return (Artifact)var10000.map(artifacts::get).orElse((Object)null);
   }

   public Artifact getArtifact(String name) {
      return (Artifact)this.artifacts.stream().filter((artifact) -> {
         return artifact.getName().equalsIgnoreCase(name);
      }).findFirst().orElse((Object)null);
   }

   public Set<Artifact> getArtifacts() {
      return Collections.unmodifiableSet(this.artifacts);
   }
}
