package dev.morose.warpedlavafishing;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class CatchTable {

    private record Entry(Material material, int weight, int min, int max) {}

    private final List<Entry> entries = new ArrayList<>();
    private int totalWeight;

    public static CatchTable load(JavaPlugin plugin) {
        CatchTable table = new CatchTable();
        for (Map<?, ?> map : plugin.getConfig().getMapList("catches")) {
            Object materialName = map.get("material");
            if (materialName == null) {
                continue;
            }
            Material material = Material.matchMaterial(String.valueOf(materialName));
            if (material == null || !material.isItem()) {
                plugin.getLogger().warning("Skipping invalid catch material: " + materialName);
                continue;
            }
            int weight = Math.max(0, intOr(map, "weight", 1));
            if (weight == 0) {
                continue;
            }
            int min = Math.max(1, intOr(map, "min", 1));
            int max = Math.max(min, intOr(map, "max", min));
            table.entries.add(new Entry(material, weight, min, max));
            table.totalWeight += weight;
        }
        if (table.entries.isEmpty()) {
            plugin.getLogger().warning("No valid catches configured — defaulting to COD.");
            table.entries.add(new Entry(Material.COD, 1, 1, 1));
            table.totalWeight = 1;
        }
        return table;
    }

    public ItemStack roll() {
        int roll = ThreadLocalRandom.current().nextInt(totalWeight);
        for (Entry entry : entries) {
            roll -= entry.weight();
            if (roll < 0) {
                int amount = entry.min() == entry.max()
                        ? entry.min()
                        : ThreadLocalRandom.current().nextInt(entry.min(), entry.max() + 1);
                return new ItemStack(entry.material(), amount);
            }
        }
        Entry fallback = entries.get(0);
        return new ItemStack(fallback.material(), fallback.min());
    }

    private static int intOr(Map<?, ?> map, String key, int fallback) {
        Object value = map.get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String string) {
            try {
                return Integer.parseInt(string.trim());
            } catch (NumberFormatException ignored) {

            }
        }
        return fallback;
    }
}
