package ru.simon.petrikov.archaeology.utilities.storage;

import ru.simon.petrikov.archaeology.utilities.general.Chat;
import ru.simon.petrikov.archaeology.utilities.storage.types.YamlStorage;
import java.lang.reflect.Field;
import org.bukkit.configuration.file.FileConfiguration;

public class DataHandler {
   public static void Setup(YamlStorage yamlStorage, Class<?> clazz) {
      Field[] var2 = clazz.getDeclaredFields();
      int var3 = var2.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         Field field = var2[var4];
         field.setAccessible(true);
         String name = field.getName().toLowerCase().replace("_", "-");

         try {
            yamlStorage.getConfig().addDefault(name, field.get((Object)null));
         } catch (IllegalAccessException var8) {
            var8.printStackTrace();
         }

         field.setAccessible(false);
      }

      yamlStorage.getConfig().options().copyDefaults(true);
      yamlStorage.saveConfig();
   }

   public static void Deserialize(FileConfiguration configuration, Class<?> clazz) {
      Field[] var2 = clazz.getDeclaredFields();
      int var3 = var2.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         Field field = var2[var4];
         field.setAccessible(true);
         String name = field.getName().toLowerCase().replace("_", "-");

         try {
            if (field.get((Object)null) instanceof String[]) {
               field.set((Object)null, configuration.getStringList(name).stream().map(Chat::color).toArray((x$0) -> {
                  return new String[x$0];
               }));
            }

            if (field.get((Object)null) instanceof String) {
               field.set((Object)null, Chat.color(configuration.getString(name)));
            }

            if (field.get((Object)null) instanceof Boolean) {
               field.set((Object)null, configuration.getBoolean(name));
            }

            field.setAccessible(false);
         } catch (IllegalAccessException var8) {
            var8.printStackTrace();
         }
      }

   }
}
