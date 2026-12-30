package ru.maksim.mymod.crafting;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import ru.maksim.mymod.MyMod;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Простая система рецептов 5x5 для умного верстака.
 * Базовые рецепты лежат в jar: data/mymod/custom_recipes.json
 * Переопределить/добавить без пересборки: config/mymod/custom_recipes.json (тот же формат)
 */
public final class CustomRecipeManager {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();

    private static final List<Recipe> RECIPES = new ArrayList<>();

    public static final class Recipe {
        public final ItemStack result;
        public final String[][] pattern; // 5x5, "" или id предмета
        public final int width, height;

        Recipe(ItemStack result, String[][] pattern, int width, int height) {
            this.result = result;
            this.pattern = pattern;
            this.width = width;
            this.height = height;
        }
    }

    private CustomRecipeManager() {}

    // ---------- загрузка ----------

    /** Базовые рецепты из jar */
    public static void loadFromJar() {
        parse(readAll(() -> MyMod.class.getResourceAsStream("/data/" + MyMod.MODID + "/custom_recipes.json")));
    }

    /** Рецепты из config (переопределяют jar) */
    public static void loadOverrideFromConfig() {
        Path override = FMLPaths.CONFIGDIR.get().resolve(MyMod.MODID).resolve("custom_recipes.json");
        if (Files.exists(override)) {
            try {
                parse(Files.readString(override));
                LOGGER.info("[mymod] Рецепты перезагружены из config override: {}", override);
            } catch (IOException e) {
                LOGGER.error("[mymod] Не удалось прочитать {}", override, e);
            }
        }
    }

    private static String readAll(java.util.function.Supplier<InputStream> supplier) {
        try (InputStream in = supplier.get()) {
            if (in == null) return "";
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("[mymod] Не удалось прочитать встроенные рецепты", e);
            return "";
        }
    }

    private static void parse(String json) {
        RECIPES.clear();
        if (json == null || json.isBlank()) return;
        JsonArray arr = GSON.fromJson(json, JsonArray.class);
        for (JsonElement el : arr) {
            JsonObject obj = el.getAsJsonObject();
            Item resultItem = item(obj.get("result").getAsString());
            if (resultItem == null) continue;
            int count = obj.has("count") ? obj.get("count").getAsInt() : 1;

            JsonArray patternArr = obj.getAsJsonArray("pattern");
            int height = patternArr.size();
            int width = patternArr.get(0).getAsString().length();
            String[][] pattern = new String[height][width];
            Map<String, String> key = new HashMap<>();
            if (obj.has("key")) {
                for (Map.Entry<String, JsonElement> e : obj.getAsJsonObject("key").entrySet()) {
                    key.put(e.getKey(), e.getValue().getAsString());
                }
            }
            for (int r = 0; r < height; r++) {
                String line = patternArr.get(r).getAsString();
                for (int c = 0; c < width && c < line.length(); c++) {
                    char ch = line.charAt(c);
                    if (ch == ' ') {
                        pattern[r][c] = "";
                    } else {
                        String id = key.get(String.valueOf(ch));
                        pattern[r][c] = id != null ? id : "";
                    }
                }
                for (int c = line.length(); c < width; c++) pattern[r][c] = "";
            }
            RECIPES.add(new Recipe(new ItemStack(resultItem, count), pattern, width, height));
        }
        LOGGER.info("[mymod] Загружено рецептов 5x5: {}", RECIPES.size());
    }

    private static Item item(String id) {
        try {
            return BuiltInRegistries.ITEM.get(new ResourceLocation(id));
        } catch (Exception e) {
            return null;
        }
    }

    // ---------- подбор ----------

    /** Подобрать рецепт по содержимому сетки; EMPTY если не совпало */
    public static ItemStack match(Container grid) {
        int minX = 5, minY = 5, maxX = -1, maxY = -1;
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                if (!grid.getItem(row * 5 + col).isEmpty()) {
                    minX = Math.min(minX, col);
                    minY = Math.min(minY, row);
                    maxX = Math.max(maxX, col);
                    maxY = Math.max(maxY, row);
                }
            }
        }
        if (maxX < 0) return ItemStack.EMPTY;

        int filledW = maxX - minX + 1;
        int filledH = maxY - minY + 1;

        outer:
        for (Recipe recipe : RECIPES) {
            if (recipe.width != filledW || recipe.height != filledH) continue;
            for (int r = 0; r < filledH; r++) {
                for (int c = 0; c < filledW; c++) {
                    String want = recipe.pattern[r][c];
                    ItemStack have = grid.getItem((minY + r) * 5 + (minX + c));
                    boolean haveEmpty = have.isEmpty();
                    if (want.isEmpty() != haveEmpty) continue outer;
                    if (!want.isEmpty()) {
                        Item wantItem = item(want);
                        if (wantItem == null || have.getItem() != wantItem) continue outer;
                    }
                }
            }
            return recipe.result.copy();
        }
        return ItemStack.EMPTY;
    }
}
