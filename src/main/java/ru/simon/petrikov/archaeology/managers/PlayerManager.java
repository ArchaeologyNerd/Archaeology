package ru.simon.petrikov.archaeology.managers;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;

public class PlayerManager {
   private final Map<UUID, Double> chances = new HashMap();

   public void deserialize(UUID uuid) {
      double chance = Double.MAX_VALUE;
      Player player = Bukkit.getPlayer(uuid);
      if (player != null) {
         Iterator var5 = player.getEffectivePermissions().iterator();

         while(var5.hasNext()) {
            PermissionAttachmentInfo permissionAttachmentInfo = (PermissionAttachmentInfo)var5.next();
            String permission = permissionAttachmentInfo.getPermission();
            if (permission.startsWith("archaeology.chance.")) {
               String[] split = permission.split("\\.");
               double newChance = Double.parseDouble(split[2]);
               if (newChance < chance) {
                  chance = newChance;
                  this.chances.put(uuid, newChance == 0.0D ? 1000.0D : newChance);
               }
            }
         }

      }
   }

   public void serialize(UUID uuid) {
      this.chances.remove(uuid);
   }

   public double getChance(UUID uuid) {
      return (Double)this.chances.get(uuid);
   }
}
