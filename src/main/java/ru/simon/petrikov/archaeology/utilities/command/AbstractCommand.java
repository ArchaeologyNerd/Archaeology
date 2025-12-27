package ru.simon.petrikov.archaeology.utilities.command;

import ru.simon.petrikov.archaeology.utilities.storage.data.Message;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractCommand implements CommandExecutor, Command {
   private final String name;

   protected AbstractCommand(String name) {
      this.name = name;
   }

   public boolean onCommand(@NotNull CommandSender commandSender, @NotNull org.bukkit.command.Command command, @NotNull String s, @NotNull String[] strings) {
      if (commandSender instanceof Player) {
         Player player = (Player)commandSender;
         if (player.hasPermission("archaeology." + this.name)) {
            this.execute(player, strings);
         } else {
            player.sendMessage(Message.PERMISSIONS.toString());
         }
      }

      return true;
   }

   public abstract void execute(Player var1, String[] var2);

   public String name() {
      return this.name;
   }

   public CommandExecutor commandExecutor() {
      return this;
   }
}
