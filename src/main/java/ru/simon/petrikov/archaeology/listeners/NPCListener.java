package ru.simon.petrikov.archaeology.listeners;

import ru.simon.petrikov.archaeology.managers.ArtifactManager;
import ru.simon.petrikov.archaeology.utilities.storage.data.Config;
import ru.simon.petrikov.archaeology.utilities.storage.data.Message;
import java.util.Arrays;
import java.util.Random;
import org.apache.commons.lang.WordUtils;
import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

public class NPCListener implements Listener {
   private final ArtifactManager artifactManager;

   public NPCListener(ArtifactManager artifactManager) {
      this.artifactManager = artifactManager;
   }

   @EventHandler
   public void onClick(PlayerInteractEntityEvent event) {
      Entity entity = event.getRightClicked();
      if (event.getHand().equals(EquipmentSlot.HAND)) {
         if (entity.hasMetadata("NPC")) {
            if (entity.getCustomName() != null) {
               String name = ChatColor.stripColor(WordUtils.capitalizeFully(entity.getCustomName().toLowerCase()));
               if (Arrays.asList((String[])Config.NAMES).contains(name.toLowerCase())) {
                  Player player = event.getPlayer();
                  if (this.artifactManager.redeem(player)) {
                     String[] strings = (String[])Config.MESSAGES;
                     if (strings.length <= 0) {
                        return;
                     }

                     player.sendMessage(Message.NPC_NAME.toString() + strings[(new Random()).nextInt(strings.length)]);
                  }
               }

            }
         }
      }
   }
}
