package ru.simon.petrikov.archaeology.managers;

import ru.simon.petrikov.archaeology.utilities.storage.DataHandler;
import ru.simon.petrikov.archaeology.utilities.storage.data.Config;
import ru.simon.petrikov.archaeology.utilities.storage.data.Message;
import ru.simon.petrikov.archaeology.utilities.storage.types.YamlStorage;
import org.bukkit.plugin.Plugin;

public class DataManager {
   private final YamlStorage configStorage = new YamlStorage("config.yml");
   private final YamlStorage messageStorage = new YamlStorage("message.yml");

   public void deserialize(Plugin plugin) {
      DataHandler.Setup(this.configStorage.createNewFile(plugin), Config.class);
      DataHandler.Deserialize(this.configStorage.getConfig(), Config.class);
      DataHandler.Setup(this.messageStorage.createNewFile(plugin), Message.class);
      DataHandler.Deserialize(this.messageStorage.getConfig(), Message.class);
   }
}
