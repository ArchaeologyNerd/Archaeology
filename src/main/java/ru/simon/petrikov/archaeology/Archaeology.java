package ru.simon.petrikov.archaeology;

import ru.simon.petrikov.archaeology.commands.ArchaeologyCommand;
import ru.simon.petrikov.archaeology.listeners.BlockBreakListener;
import ru.simon.petrikov.archaeology.listeners.NPCListener;
import ru.simon.petrikov.archaeology.listeners.PlayerListener;
import ru.simon.petrikov.archaeology.managers.ArtifactManager;
import ru.simon.petrikov.archaeology.managers.DataManager;
import ru.simon.petrikov.archaeology.managers.PlayerManager;
import ru.simon.petrikov.archaeology.utilities.command.Command;
import java.util.Arrays;
import java.util.Iterator;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class Archaeology extends JavaPlugin {
   private Economy economy = null;
   private final NamespacedKey namespacedKey = new NamespacedKey(this, "Artifact");
   private final ArtifactManager artifactManager = new ArtifactManager(this);
   private final DataManager dataManager = new DataManager();
   private final PlayerManager playerManager = new PlayerManager();

   public void onEnable() {
      if (this.registerDependencies()) {
         this.artifactManager.deserialize();
         this.dataManager.deserialize(this);
         this.registerCommands(new ArchaeologyCommand(this));
         this.registerListener(new BlockBreakListener(this), new NPCListener(this.artifactManager), new PlayerListener(this));
         Iterator var1 = this.getServer().getOnlinePlayers().iterator();

         while(var1.hasNext()) {
            Player player = (Player)var1.next();
            this.playerManager.deserialize(player.getUniqueId());
         }
      } else {
         this.getLogger().warning("You need to install both vault and citizens for plugin to work...");
         this.getServer().getPluginManager().disablePlugin(this);
      }

   }

   public void onDisable() {
      this.artifactManager.serialize();
   }

   private void registerCommands(Command... commands) {
      Arrays.asList(commands).forEach((command) -> {
         PluginCommand pluginCommand = this.getCommand(command.name());
         if (pluginCommand != null) {
            pluginCommand.setExecutor(command.commandExecutor());
         }

      });
   }

   private void registerListener(Listener... listeners) {
      Arrays.asList(listeners).forEach((listener) -> {
         this.getServer().getPluginManager().registerEvents(listener, this);
      });
   }

   private boolean registerDependencies() {
      if (this.getServer().getPluginManager().getPlugin("Citizens") == null) {
         return false;
      } else if (this.getServer().getPluginManager().getPlugin("Vault") == null) {
         return false;
      } else {
         RegisteredServiceProvider<Economy> rsp = this.getServer().getServicesManager().getRegistration(Economy.class);
         if (rsp == null) {
            return false;
         } else {
            this.economy = (Economy)rsp.getProvider();
            return true;
         }
      }
   }

   public NamespacedKey getKey() {
      return this.namespacedKey;
   }

   public ArtifactManager getArtifactManager() {
      return this.artifactManager;
   }

   public DataManager getDataManager() {
      return this.dataManager;
   }

   public PlayerManager getPlayerManager() {
      return this.playerManager;
   }

   public Economy getEconomy() {
      return this.economy;
   }
}
