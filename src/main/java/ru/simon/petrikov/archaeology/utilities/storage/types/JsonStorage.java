package ru.simon.petrikov.archaeology.utilities.storage.types;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.bukkit.plugin.Plugin;

public class JsonStorage {
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();

   public static void write(Plugin plugin, String fileName, Object object) {
      Path path = Paths.get(plugin.getDataFolder() + "/" + fileName);

      try {
         if (!Files.exists(path, new LinkOption[0])) {
            Files.createDirectories(path.getParent());
            Files.createFile(path);
         }
      } catch (IOException var8) {
         var8.printStackTrace();
      }

      try {
         BufferedWriter bufferedWriter = Files.newBufferedWriter(path, StandardCharsets.UTF_8);

         try {
            GSON.toJson(object, bufferedWriter);
         } catch (Throwable var9) {
            if (bufferedWriter != null) {
               try {
                  bufferedWriter.close();
               } catch (Throwable var7) {
                  var9.addSuppressed(var7);
               }
            }

            throw var9;
         }

         if (bufferedWriter != null) {
            bufferedWriter.close();
         }
      } catch (IOException var10) {
         var10.printStackTrace();
      }

   }

   public static <C> C read(Plugin plugin, String fileName, Type type) {
      Path path = Paths.get(plugin.getDataFolder() + "/" + fileName);
      boolean resources = false;

      try {
         if (!Files.exists(path, new LinkOption[0])) {
            Files.createDirectories(path.getParent());
            Files.createFile(path);
            resources = true;
         }
      } catch (IOException var8) {
         var8.printStackTrace();
      }

      BufferedReader bufferedReader;
      if (resources) {
         InputStream inputStream = plugin.getResource("artifacts.json");
         if (inputStream == null) {
            return null;
         }

         bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
         write(plugin, fileName, GSON.fromJson(bufferedReader, type));
      }

      try {
         bufferedReader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
         return GSON.fromJson(bufferedReader, type);
      } catch (IOException var7) {
         return null;
      }
   }
}
