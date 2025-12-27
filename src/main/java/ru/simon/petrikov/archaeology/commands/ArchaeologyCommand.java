package ru.simon.petrikov.archaeology.commands;

import ru.simon.petrikov.archaeology.Archaeology;
import ru.simon.petrikov.archaeology.data.Artifact;
import ru.simon.petrikov.archaeology.managers.ArtifactManager;
import ru.simon.petrikov.archaeology.utilities.command.AbstractCommand;
import ru.simon.petrikov.archaeology.utilities.storage.data.Config;
import ru.simon.petrikov.archaeology.utilities.storage.data.Message;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginDescriptionFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ArchaeologyCommand extends AbstractCommand implements TabCompleter {
   private final Archaeology archaeology;
   private final ArtifactManager artifactManager;

   public ArchaeologyCommand(Archaeology archaeology) {
      super("archaeology");
      this.archaeology = archaeology;
      this.artifactManager = archaeology.getArtifactManager();
   }

   public void execute(Player player, String[] args) {
      if (args[0].equalsIgnoreCase("version")) {
         PluginDescriptionFile descriptionFile = this.archaeology.getDescription();
         player.sendMessage(Message.PREFIX.toString());
         player.sendMessage("Author(s): " + descriptionFile.getAuthors());
         player.sendMessage("Version: " + descriptionFile.getVersion());
      } else if (args[0].equalsIgnoreCase("reload")) {
         this.artifactManager.deserialize();
         this.archaeology.reloadConfig();
         this.archaeology.getDataManager().deserialize(this.archaeology);
         player.sendMessage(Message.PREFIX.toString() + Message.RELOAD.toString());
      } else {
         if (args[0].equalsIgnoreCase("give") && args.length == 3) {
            Player target = this.archaeology.getServer().getPlayer(args[1]);
            if (target == null) {
               player.sendMessage(Message.PREFIX.toString() + Message.OFFLINE.toString().replace("{player}", args[2]));
               return;
            }

            Artifact artifact = this.artifactManager.getArtifact(args[2]);
            if (artifact == null) {
               player.sendMessage(Message.PREFIX.toString() + Message.NON_EXISTENT.toString().replace("{name}", args[1]));
               return;
            }

            target.getInventory().addItem(new ItemStack[]{this.artifactManager.artifactItem(artifact)});
            target.sendMessage(Message.PREFIX.toString() + Message.RECEIVED.toString().replace("{name}", artifact.toString()));
            player.sendMessage(Message.PREFIX.toString() + Message.SENT.toString().replace("{name}", artifact.toString()).replace("{player}", target.getName()));
         }

         if (args[0].equalsIgnoreCase("redeem") && this.artifactManager.redeem(player)) {
            String[] strings = (String[])Config.MESSAGES;
            if (strings.length <= 0) {
               return;
            }

            player.sendMessage(Message.NPC_NAME.toString() + strings[(new Random()).nextInt(strings.length)]);
         }

      }
   }

   @Nullable
   public List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
      if (strings.length == 1) {
         return Arrays.asList("reload", "redeem", "version", "give");
      } else {
         return strings.length == 3 ? (List)this.artifactManager.getArtifacts().stream().map(Artifact::getName).collect(Collectors.toList()) : null;
      }
   }
}
